package tr.canugur.phone.feature.recordings.ui

import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.dsl.module
import tr.canugur.phone.core.common.BaseViewModel
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.model.onError
import tr.canugur.phone.feature.recordings.domain.AudioPlayerPort
import tr.canugur.phone.feature.recordings.domain.RecordingsRepository
import tr.canugur.phone.feature.recordings.domain.ShizukuControlPort

class RecordingsViewModel(
    private val repository: RecordingsRepository,
    private val audioPlayer: AudioPlayerPort,
    private val shizukuControl: ShizukuControlPort,
    dispatchers: DispatcherProvider,
) : BaseViewModel<RecordingsState, RecordingsIntent, RecordingsEffect>(
    initialState = RecordingsState(),
    dispatchers = dispatchers,
) {
    init {
        repository.observeRecordings()
            .onEach { list -> updateState { it.copy(recordings = list.toImmutableList()) } }
            .launchIn(scope)

        audioPlayer.playingRecordId
            .onEach { id -> updateState { it.copy(playingRecordId = id) } }
            .launchIn(scope)

        shizukuControl.shizukuStatus
            .onEach { status -> updateState { it.copy(shizukuStatus = status) } }
            .launchIn(scope)

        shizukuControl.recorderState
            .onEach { recState -> updateState { it.copy(recorderState = recState) } }
            .launchIn(scope)
    }

    override fun onIntent(intent: RecordingsIntent) {
        when (intent) {
            RecordingsIntent.RefreshShizuku -> launchSafe { shizukuControl.refreshStatus() }
            RecordingsIntent.RequestShizukuPermission -> launchSafe {
                shizukuControl.requestPermission()
                    .onError { emitEffect(RecordingsEffect.ShowMessage(it.message)) }
            }
            RecordingsIntent.BindShizukuService -> launchSafe {
                shizukuControl.bindService()
                    .onError { emitEffect(RecordingsEffect.ShowMessage(it.message)) }
            }
            is RecordingsIntent.TogglePlay -> launchSafe {
                if (currentState.playingRecordId == intent.record.id) {
                    audioPlayer.stop()
                } else {
                    audioPlayer.play(intent.record)
                        .onError { emitEffect(RecordingsEffect.ShowMessage(it.message)) }
                }
            }
            is RecordingsIntent.DeleteRecord -> launchSafe {
                repository.deleteRecording(intent.id)
                    .onError { emitEffect(RecordingsEffect.ShowMessage(it.message)) }
            }
        }
    }
}

val recordingsUiModule = module {
    factory { RecordingsViewModel(get(), get(), get(), get()) }
}
