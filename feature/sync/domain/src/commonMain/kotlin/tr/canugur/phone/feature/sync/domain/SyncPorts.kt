package tr.canugur.phone.feature.sync.domain

import kotlinx.coroutines.flow.Flow
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.CallRecord

data class DriveUploadResult(
    val fileId: String,
    val webViewLink: String,
    val fileName: String,
)

data class CalendarAttachmentResult(
    val eventId: String,
)

interface SyncRepository {
    fun observePendingRecords(): Flow<List<CallRecord>>
    suspend fun syncRecord(
        recordId: String,
        accessToken: String,
        calendarId: String = "primary",
    ): AppResult<CallRecord>

    suspend fun syncAllPending(
        accessToken: String,
        calendarId: String = "primary",
    ): AppResult<Int>
}
