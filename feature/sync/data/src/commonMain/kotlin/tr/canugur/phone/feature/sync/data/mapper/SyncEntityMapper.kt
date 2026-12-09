package tr.canugur.phone.feature.sync.data.mapper

import tr.canugur.phone.core.database.entity.CallRecordEntity
import tr.canugur.phone.core.model.CallDirection
import tr.canugur.phone.core.model.CallRecord
import tr.canugur.phone.core.model.SyncState
import tr.canugur.phone.feature.sync.data.dto.CalendarEventResponseDto
import tr.canugur.phone.feature.sync.data.dto.DriveFileResponseDto
import tr.canugur.phone.feature.sync.domain.CalendarAttachmentResult
import tr.canugur.phone.feature.sync.domain.DriveUploadResult

internal fun CallRecordEntity.toSyncDomain(): CallRecord = CallRecord(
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

internal fun DriveFileResponseDto.toDomain(): DriveUploadResult = DriveUploadResult(
    fileId = id,
    webViewLink = webViewLink.ifBlank { "https://drive.google.com/file/d/$id/view" },
    fileName = name,
)

internal fun CalendarEventResponseDto.toDomain(): CalendarAttachmentResult =
    CalendarAttachmentResult(eventId = id)
