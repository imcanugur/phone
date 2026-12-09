package tr.canugur.phone.feature.recordings.data

import kotlinx.coroutines.flow.StateFlow
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.RecorderState
import tr.canugur.phone.core.model.ShizukuStatus
import tr.canugur.phone.core.recorder.CallRecorderPort
import tr.canugur.phone.feature.recordings.domain.ShizukuControlPort

class ShizukuControlAdapter(
    private val recorderPort: CallRecorderPort,
) : ShizukuControlPort {
    override val shizukuStatus: StateFlow<ShizukuStatus> = recorderPort.shizukuStatus
    override val recorderState: StateFlow<RecorderState> = recorderPort.recorderState
    override suspend fun refreshStatus(): ShizukuStatus = recorderPort.refreshShizukuStatus()
    override suspend fun requestPermission(): AppResult<Unit> = recorderPort.requestShizukuPermission()
    override suspend fun bindService(): AppResult<Unit> = recorderPort.bindShizukuService()
}
