package tr.canugur.phone.feature.sync.ui

import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.dsl.module
import tr.canugur.phone.core.common.BaseViewModel
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.model.onError
import tr.canugur.phone.core.model.onSuccess
import tr.canugur.phone.feature.sync.domain.SyncRepository

class SyncViewModel(
    private val syncRepository: SyncRepository,
    dispatchers: DispatcherProvider,
) : BaseViewModel<SyncUiState, SyncIntent, SyncEffect>(
    initialState = SyncUiState(),
    dispatchers = dispatchers,
) {
    init {
        syncRepository.observePendingRecords()
            .onEach { list -> updateState { it.copy(pendingRecords = list.toImmutableList()) } }
            .launchIn(scope)
    }

    override fun onIntent(intent: SyncIntent) {
        when (intent) {
            is SyncIntent.AccessTokenChanged -> updateState { it.copy(accessToken = intent.value) }
            is SyncIntent.CalendarIdChanged -> updateState { it.copy(calendarId = intent.value) }
            is SyncIntent.SyncSingle -> launchSafe {
                updateState { it.copy(isSyncing = true) }
                syncRepository.syncRecord(
                    recordId = intent.recordId,
                    accessToken = currentState.accessToken,
                    calendarId = currentState.calendarId,
                )
                    .onSuccess { emitEffect(SyncEffect.ShowMessage("Synced ${it.phoneNumber}")) }
                    .onError { emitEffect(SyncEffect.ShowMessage(it.message)) }
                updateState { it.copy(isSyncing = false) }
            }
            SyncIntent.SyncAllPending -> launchSafe {
                updateState { it.copy(isSyncing = true) }
                syncRepository.syncAllPending(
                    accessToken = currentState.accessToken,
                    calendarId = currentState.calendarId,
                )
                    .onSuccess { count ->
                        updateState { it.copy(lastSyncedCount = count) }
                        emitEffect(SyncEffect.ShowMessage("Synced $count recording(s)"))
                    }
                    .onError { emitEffect(SyncEffect.ShowMessage(it.message)) }
                updateState { it.copy(isSyncing = false) }
            }
        }
    }
}

val syncUiModule = module {
    factory { SyncViewModel(get(), get()) }
}
