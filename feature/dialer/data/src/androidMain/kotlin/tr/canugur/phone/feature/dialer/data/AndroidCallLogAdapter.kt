package tr.canugur.phone.feature.dialer.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CallLog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.database.dao.CallRecordDao
import tr.canugur.phone.core.model.AppError
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.CallDirection
import tr.canugur.phone.core.model.CallRecord
import tr.canugur.phone.core.model.SyncState
import tr.canugur.phone.feature.dialer.domain.CallDayBucket
import tr.canugur.phone.feature.dialer.domain.CallLogPort
import tr.canugur.phone.feature.dialer.domain.RecentCall
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

class AndroidCallLogAdapter(
    private val context: Context,
    private val callRecordDao: CallRecordDao,
    private val dispatchers: DispatcherProvider,
) : CallLogPort {

    override suspend fun loadRecentCalls(limit: Int): AppResult<List<RecentCall>> = withContext(dispatchers.io) {
        if (context.checkSelfPermission(Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
            return@withContext AppResult.Error(AppError.PermissionDenied(Manifest.permission.READ_CALL_LOG))
        }
        try {
            val recordings = try {
                callRecordDao.observeAll().first().map { entity ->
                    CallRecord(
                        id = entity.id,
                        phoneNumber = entity.phoneNumber,
                        contactName = entity.contactName,
                        direction = runCatching { CallDirection.valueOf(entity.direction) }.getOrDefault(CallDirection.OUTGOING),
                        startedAtEpochMs = entity.startedAtEpochMs,
                        durationSeconds = entity.durationSeconds,
                        localFilePath = entity.localFilePath,
                        fileSizeBytes = entity.fileSizeBytes,
                        syncState = runCatching { SyncState.valueOf(entity.syncState) }.getOrDefault(SyncState.PENDING),
                        driveFileId = entity.driveFileId,
                        driveWebViewLink = entity.driveWebViewLink,
                        calendarEventId = entity.calendarEventId,
                    )
                }
            } catch (_: Throwable) {
                emptyList()
            }

            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val projection = arrayOf(
                CallLog.Calls._ID,
                CallLog.Calls.NUMBER,
                CallLog.Calls.CACHED_NAME,
                CallLog.Calls.TYPE,
                CallLog.Calls.DATE,
                CallLog.Calls.DURATION,
            )
            val results = mutableListOf<RecentCall>()
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                "${CallLog.Calls.DATE} DESC",
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(CallLog.Calls._ID)
                val numIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
                val nameIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)
                val typeIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE)
                val dateIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.DATE)
                val durIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION)
                while (cursor.moveToNext() && results.size < limit) {
                    val number = cursor.getString(numIdx).orEmpty()
                    val dateMs = cursor.getLong(dateIdx)
                    val direction = when (cursor.getInt(typeIdx)) {
                        CallLog.Calls.INCOMING_TYPE -> CallDirection.INCOMING
                        CallLog.Calls.OUTGOING_TYPE -> CallDirection.OUTGOING
                        else -> CallDirection.MISSED
                    }
                    val normalized = number.filter { it.isDigit() }.takeLast(7)
                    val matchedRecording = recordings.firstOrNull { rec ->
                        val recNorm = rec.phoneNumber.filter { it.isDigit() }.takeLast(7)
                        recNorm.isNotEmpty() &&
                            recNorm == normalized &&
                            abs(rec.startedAtEpochMs - dateMs) < 120_000L
                    }
                    results += RecentCall(
                        id = cursor.getString(idIdx).orEmpty(),
                        phoneNumber = number,
                        contactName = cursor.getString(nameIdx)?.takeIf { it.isNotBlank() },
                        direction = direction,
                        timestampEpochMs = dateMs,
                        formattedTime = timeFormat.format(Date(dateMs)),
                        dayBucket = computeDayBucket(dateMs),
                        durationSeconds = cursor.getLong(durIdx),
                        recording = matchedRecording,
                    )
                }
            }
            AppResult.Success(results)
        } catch (t: Throwable) {
            AppResult.Error(AppError.Unknown(t.message ?: "Failed to read call log"))
        }
    }

    private fun computeDayBucket(epochMs: Long): CallDayBucket {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = epochMs }
        val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
        val dayDiff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)
        return when {
            sameYear && dayDiff == 0 -> CallDayBucket.TODAY
            sameYear && dayDiff == 1 -> CallDayBucket.YESTERDAY
            else -> CallDayBucket.OLDER
        }
    }
}
