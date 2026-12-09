package tr.canugur.phone.feature.dialer.domain

import kotlinx.coroutines.flow.StateFlow
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.CallDirection
import tr.canugur.phone.core.model.CallRecord
import tr.canugur.phone.core.model.ShizukuStatus

enum class CallState {
    DIALING,
    RINGING,
    ACTIVE,
    HOLDING,
    DISCONNECTED,
}

data class ActiveCall(
    val phoneNumber: String,
    val contactName: String?,
    val direction: CallDirection,
    val state: CallState,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isOnHold: Boolean = false,
    val isRecording: Boolean = false,
    val startedAtEpochMs: Long = 0L,
)

enum class CallDayBucket {
    TODAY,
    YESTERDAY,
    OLDER,
}

data class RecentCall(
    val id: String,
    val phoneNumber: String,
    val contactName: String?,
    val direction: CallDirection,
    val timestampEpochMs: Long,
    val formattedTime: String,
    val dayBucket: CallDayBucket = CallDayBucket.TODAY,
    val durationSeconds: Long,
    val recording: CallRecord? = null,
)

data class ContactItem(
    val id: String,
    val displayName: String,
    val phoneNumber: String,
    val isStarred: Boolean = false,
)

data class InlinePlaybackState(
    val playingRecordId: String? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
)

interface DialerPort {
    val activeCall: StateFlow<ActiveCall?>
    val isDefaultDialer: StateFlow<Boolean>
    val shizukuStatus: StateFlow<ShizukuStatus>

    suspend fun refreshDefaultDialerStatus(): Boolean
    suspend fun placeCall(phoneNumber: String): AppResult<Unit>
    suspend fun answerCall(): AppResult<Unit>
    suspend fun hangUpCall(): AppResult<Unit>
    suspend fun toggleMute(): AppResult<Unit>
    suspend fun toggleSpeaker(): AppResult<Unit>
    suspend fun toggleHold(): AppResult<Unit>
    suspend fun toggleRecording(): AppResult<Unit>
    suspend fun sendDtmf(digit: Char): AppResult<Unit>
}

interface CallLogPort {
    suspend fun loadRecentCalls(limit: Int = 100): AppResult<List<RecentCall>>
}

interface ContactsPort {
    suspend fun loadContacts(limit: Int = 300): AppResult<List<ContactItem>>
}

interface InlineRecordingPlayerPort {
    val playbackState: StateFlow<InlinePlaybackState>
    suspend fun togglePlayPause(record: CallRecord): AppResult<Unit>
    suspend fun seekTo(fraction: Float): AppResult<Unit>
    suspend fun stop()
}

interface OemCompatibilityPort {
    fun isXiaomiOrHyperOs(): Boolean
    fun openAutoStartSettings(): AppResult<Unit>
    fun openBatteryOptimizationSettings(): AppResult<Unit>
    fun openNotificationSettings(): AppResult<Unit>
}
