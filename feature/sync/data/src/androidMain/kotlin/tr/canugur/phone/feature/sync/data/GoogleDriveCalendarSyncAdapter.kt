package tr.canugur.phone.feature.sync.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.database.dao.CallRecordDao
import tr.canugur.phone.core.model.AppError
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.CallRecord
import tr.canugur.phone.core.model.SyncState
import tr.canugur.phone.feature.sync.data.dto.CalendarAttachmentDto
import tr.canugur.phone.feature.sync.data.dto.CalendarEventDateTimeDto
import tr.canugur.phone.feature.sync.data.dto.CalendarEventRequestDto
import tr.canugur.phone.feature.sync.data.dto.CalendarEventResponseDto
import tr.canugur.phone.feature.sync.data.dto.DriveFileResponseDto
import tr.canugur.phone.feature.sync.data.mapper.toDomain
import tr.canugur.phone.feature.sync.data.mapper.toSyncDomain
import tr.canugur.phone.feature.sync.domain.SyncRepository
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class GoogleDriveCalendarSyncAdapter(
    private val dao: CallRecordDao,
    private val httpClient: HttpClient,
    private val dispatchers: DispatcherProvider,
) : SyncRepository {

    override fun observePendingRecords(): Flow<List<CallRecord>> =
        dao.observeBySyncState(SyncState.PENDING.name).map { list -> list.map { it.toSyncDomain() } }

    override suspend fun syncRecord(
        recordId: String,
        accessToken: String,
        calendarId: String,
    ): AppResult<CallRecord> = withContext(dispatchers.io) {
        if (accessToken.isBlank()) {
            return@withContext AppResult.Error(AppError.PermissionDenied("Google OAuth token is empty"))
        }
        val entity = dao.getById(recordId)
            ?: return@withContext AppResult.Error(AppError.NotFound("Recording $recordId not found"))
        val audioFile = File(entity.localFilePath)
        if (!audioFile.exists()) {
            return@withContext AppResult.Error(AppError.NotFound("Local audio file missing: ${audioFile.name}"))
        }

        dao.updateSyncMetadata(
            id = entity.id,
            syncState = SyncState.SYNCING.name,
            driveFileId = entity.driveFileId,
            driveWebViewLink = entity.driveWebViewLink,
            calendarEventId = entity.calendarEventId,
        )

        try {
            // 1. Upload .m4a file to Google Drive v3
            val driveResponse = httpClient.post(
                "https://www.googleapis.com/upload/drive/v3/files?uploadType=media&fields=id,name,webViewLink",
            ) {
                bearerAuth(accessToken)
                contentType(ContentType.parse("audio/mp4"))
                setBody(audioFile.readBytes())
            }
            if (!driveResponse.status.isSuccess()) {
                markFailed(entity.id, entity.driveFileId, entity.driveWebViewLink, entity.calendarEventId)
                return@withContext AppResult.Error(
                    AppError.NetworkError(driveResponse.status.value, "Drive upload failed"),
                )
            }
            val driveResult = driveResponse.body<DriveFileResponseDto>().toDomain()

            // 2. Create Google Calendar v3 event with Drive recording attached
            val startIso = formatIso8601(entity.startedAtEpochMs)
            val endIso = formatIso8601(entity.startedAtEpochMs + (entity.durationSeconds * 1_000L))
            val eventRequest = CalendarEventRequestDto(
                summary = "Call: ${entity.contactName ?: entity.phoneNumber}",
                description = "Direction: ${entity.direction} | Duration: ${entity.durationSeconds}s | File: ${audioFile.name}",
                start = CalendarEventDateTimeDto(startIso),
                end = CalendarEventDateTimeDto(endIso),
                attachments = listOf(
                    CalendarAttachmentDto(
                        fileUrl = driveResult.webViewLink,
                        title = audioFile.name,
                        mimeType = "audio/mp4",
                    ),
                ),
            )

            val calendarResponse = httpClient.post(
                "https://www.googleapis.com/calendar/v3/calendars/$calendarId/events?supportsAttachments=true",
            ) {
                bearerAuth(accessToken)
                contentType(ContentType.Application.Json)
                setBody(eventRequest)
            }
            if (!calendarResponse.status.isSuccess()) {
                markFailed(entity.id, driveResult.fileId, driveResult.webViewLink, entity.calendarEventId)
                return@withContext AppResult.Error(
                    AppError.NetworkError(calendarResponse.status.value, "Calendar attachment event failed"),
                )
            }
            val calendarResult = calendarResponse.body<CalendarEventResponseDto>().toDomain()

            dao.updateSyncMetadata(
                id = entity.id,
                syncState = SyncState.SYNCED.name,
                driveFileId = driveResult.fileId,
                driveWebViewLink = driveResult.webViewLink,
                calendarEventId = calendarResult.eventId,
            )

            val updated = dao.getById(entity.id)?.toSyncDomain()
                ?: return@withContext AppResult.Error(AppError.NotFound("Updated record missing"))
            AppResult.Success(updated)
        } catch (t: Throwable) {
            markFailed(entity.id, entity.driveFileId, entity.driveWebViewLink, entity.calendarEventId)
            AppResult.Error(AppError.NetworkError(message = t.message ?: "Sync failed"))
        }
    }

    override suspend fun syncAllPending(
        accessToken: String,
        calendarId: String,
    ): AppResult<Int> = withContext(dispatchers.io) {
        val pending = observePendingRecords().first()
        var syncedCount = 0
        for (record in pending) {
            when (val res = syncRecord(record.id, accessToken, calendarId)) {
                is AppResult.Success -> syncedCount++
                is AppResult.Error -> return@withContext res
            }
        }
        AppResult.Success(syncedCount)
    }

    private suspend fun markFailed(
        id: String,
        driveFileId: String?,
        driveWebViewLink: String?,
        calendarEventId: String?,
    ) {
        dao.updateSyncMetadata(
            id = id,
            syncState = SyncState.FAILED.name,
            driveFileId = driveFileId,
            driveWebViewLink = driveWebViewLink,
            calendarEventId = calendarEventId,
        )
    }

    private fun formatIso8601(epochMs: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(epochMs))
    }
}

val syncDataModule = module {
    single {
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        encodeDefaults = true
                    },
                )
            }
        }
    }
    single<SyncRepository> { GoogleDriveCalendarSyncAdapter(get(), get(), get()) }
}
