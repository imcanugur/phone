package tr.canugur.phone.core.recorder

import kotlinx.coroutines.flow.StateFlow
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.RecorderState
import tr.canugur.phone.core.model.ShizukuStatus

data class RecordingConfig(
    val fileName: String,
    val sampleRateHz: Int = 48_000,
    val bitRateBps: Int = 128_000,
    val preferredAudioSource: Int = AUDIO_SOURCE_VOICE_CALL,
) {
    companion object {
        const val AUDIO_SOURCE_MIC = 1
        const val AUDIO_SOURCE_VOICE_UPLINK = 2
        const val AUDIO_SOURCE_VOICE_DOWNLINK = 3
        const val AUDIO_SOURCE_VOICE_CALL = 4
        const val AUDIO_SOURCE_VOICE_COMMUNICATION = 7
    }
}

data class RecordingArtifact(
    val localFilePath: String,
    val durationSeconds: Long,
    val fileSizeBytes: Long,
)

interface CallRecorderPort {
    val recorderState: StateFlow<RecorderState>
    val shizukuStatus: StateFlow<ShizukuStatus>

    suspend fun refreshShizukuStatus(): ShizukuStatus
    suspend fun requestShizukuPermission(): AppResult<Unit>
    suspend fun bindShizukuService(): AppResult<Unit>
    suspend fun startRecording(config: RecordingConfig): AppResult<String>
    suspend fun pauseRecording(): AppResult<Unit>
    suspend fun resumeRecording(): AppResult<Unit>
    suspend fun stopRecording(timeoutMs: Long = 3_000L): AppResult<RecordingArtifact>
}
