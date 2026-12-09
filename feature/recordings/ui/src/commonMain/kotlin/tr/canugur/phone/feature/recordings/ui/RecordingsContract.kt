package tr.canugur.phone.feature.recordings.ui

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import tr.canugur.phone.core.model.CallRecord
import tr.canugur.phone.core.model.RecorderState
import tr.canugur.phone.core.model.ShizukuStatus

@Immutable
data class RecordingsState(
    val recordings: ImmutableList<CallRecord> = persistentListOf(),
    val playingRecordId: String? = null,
    val shizukuStatus: ShizukuStatus = ShizukuStatus.NOT_RUNNING,
    val recorderState: RecorderState = RecorderState.Idle,
)

sealed interface RecordingsIntent {
    data object RefreshShizuku : RecordingsIntent
    data object RequestShizukuPermission : RecordingsIntent
    data object BindShizukuService : RecordingsIntent
    data class TogglePlay(val record: CallRecord) : RecordingsIntent
    data class DeleteRecord(val id: String) : RecordingsIntent
}

sealed interface RecordingsEffect {
    data class ShowMessage(val message: String) : RecordingsEffect
}
