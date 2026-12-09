package tr.canugur.phone.core.model

enum class CallDirection {
    INCOMING,
    OUTGOING,
    MISSED,
}

enum class SyncState {
    PENDING,
    SYNCING,
    SYNCED,
    FAILED,
}

data class CallRecord(
    val id: String,
    val phoneNumber: String,
    val contactName: String?,
    val direction: CallDirection,
    val startedAtEpochMs: Long,
    val durationSeconds: Long,
    val localFilePath: String,
    val fileSizeBytes: Long,
    val syncState: SyncState = SyncState.PENDING,
    val driveFileId: String? = null,
    val driveWebViewLink: String? = null,
    val calendarEventId: String? = null,
)

enum class ShizukuStatus {
    NOT_INSTALLED,
    NOT_RUNNING,
    PERMISSION_REQUIRED,
    BOUND_READY,
    BINDER_DEAD,
}

sealed interface RecorderState {
    data object Idle : RecorderState
    data class Recording(
        val filePath: String,
        val audioSource: Int,
        val startedAtEpochMs: Long,
        val isPaused: Boolean = false,
    ) : RecorderState
    data class Failed(val error: AppError) : RecorderState
}
