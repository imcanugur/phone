package tr.canugur.phone.feature.recordings.data.mapper

import tr.canugur.phone.core.database.entity.CallRecordEntity
import tr.canugur.phone.core.model.CallDirection
import tr.canugur.phone.core.model.CallRecord
import tr.canugur.phone.core.model.SyncState

internal fun CallRecordEntity.toDomain(): CallRecord = CallRecord(
    id = id,
    phoneNumber = phoneNumber,
    contactName = contactName,
    direction = runCatching { CallDirection.valueOf(direction) }.getOrDefault(CallDirection.OUTGOING),
    startedAtEpochMs = startedAtEpochMs,
    durationSeconds = durationSeconds,
    localFilePath = localFilePath,
    fileSizeBytes = fileSizeBytes,
    syncState = runCatching { SyncState.valueOf(syncState) }.getOrDefault(SyncState.PENDING),
    driveFileId = driveFileId,
    driveWebViewLink = driveWebViewLink,
    calendarEventId = calendarEventId,
)
