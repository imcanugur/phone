package tr.canugur.phone.feature.recordings.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.CallRecord
import tr.canugur.phone.core.model.RecorderState
import tr.canugur.phone.core.model.ShizukuStatus

interface RecordingsRepository {
    fun observeRecordings(): Flow<List<CallRecord>>
    suspend fun deleteRecording(id: String): AppResult<Unit>
}

interface AudioPlayerPort {
    val playingRecordId: StateFlow<String?>
    suspend fun play(record: CallRecord): AppResult<Unit>
    suspend fun stop(): AppResult<Unit>
}

interface ShizukuControlPort {
    val shizukuStatus: StateFlow<ShizukuStatus>
    val recorderState: StateFlow<RecorderState>
    suspend fun refreshStatus(): ShizukuStatus
    suspend fun requestPermission(): AppResult<Unit>
    suspend fun bindService(): AppResult<Unit>
}
