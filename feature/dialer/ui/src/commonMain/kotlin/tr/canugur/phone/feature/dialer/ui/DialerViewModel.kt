package tr.canugur.phone.feature.dialer.ui

import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.dsl.module
import tr.canugur.phone.core.common.BaseViewModel
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.model.onError
import tr.canugur.phone.core.model.onSuccess
import tr.canugur.phone.feature.dialer.domain.CallLogPort
import tr.canugur.phone.feature.dialer.domain.ContactsPort
import tr.canugur.phone.feature.dialer.domain.DialerPort
import tr.canugur.phone.feature.dialer.domain.InlineRecordingPlayerPort
import tr.canugur.phone.feature.dialer.domain.OemCompatibilityPort

class DialerViewModel(
    private val dialerPort: DialerPort,
    private val callLogPort: CallLogPort,
    private val contactsPort: ContactsPort,
    private val inlinePlayerPort: InlineRecordingPlayerPort,
    private val oemCompatibilityPort: OemCompatibilityPort,
    dispatchers: DispatcherProvider,
) : BaseViewModel<DialerState, DialerIntent, DialerEffect>(
    initialState = DialerState(isXiaomiDevice = oemCompatibilityPort.isXiaomiOrHyperOs()),
    dispatchers = dispatchers,
) {
    init {
        dialerPort.activeCall
            .onEach { call ->
                updateState {
                    it.copy(
                        activeCall = call,
                        isDialpadVisible = if (call != null) false else it.isDialpadVisible,
                        isInCallKeypadVisible = if (call == null) false else it.isInCallKeypadVisible,
                    )
                }
                if (call == null) {
                    loadCallLogAndContacts()
                }
            }
            .launchIn(scope)

        dialerPort.isDefaultDialer
            .onEach { isDefault -> updateState { it.copy(isDefaultDialer = isDefault) } }
            .launchIn(scope)

        dialerPort.shizukuStatus
            .onEach { status -> updateState { it.copy(shizukuStatus = status) } }
            .launchIn(scope)

        inlinePlayerPort.playbackState
            .onEach { playback -> updateState { it.copy(inlinePlayback = playback) } }
            .launchIn(scope)

        loadCallLogAndContacts()
    }

    override fun onIntent(intent: DialerIntent) {
        when (intent) {
            is DialerIntent.SearchQueryChanged -> updateState { it.copy(searchQuery = intent.query) }
            is DialerIntent.SetSearchActive -> updateState {
                it.copy(
                    isSearchActive = intent.active,
                    searchQuery = if (!intent.active) "" else it.searchQuery,
                )
            }
            is DialerIntent.SetDialpadVisible -> updateState {
                it.copy(isDialpadVisible = intent.visible)
            }
            is DialerIntent.SelectFilter -> updateState { it.copy(activeFilter = intent.filter) }
            DialerIntent.ToggleFavoritesExpanded -> updateState {
                it.copy(isFavoritesExpanded = !it.isFavoritesExpanded)
            }
            is DialerIntent.SetContactsVisible -> updateState {
                it.copy(isContactsVisible = intent.visible)
            }
            is DialerIntent.ToggleExpandCall -> updateState {
                it.copy(expandedCallId = if (it.expandedCallId == intent.callId) null else intent.callId)
            }
            is DialerIntent.ToggleInlinePlay -> launchSafe {
                inlinePlayerPort.togglePlayPause(intent.record)
                    .onError { emitEffect(DialerEffect.ShowMessage(it.message)) }
            }
            is DialerIntent.SeekInlinePlayback -> launchSafe {
                inlinePlayerPort.seekTo(intent.fraction)
            }
            DialerIntent.ToggleInCallKeypad -> updateState {
                it.copy(isInCallKeypadVisible = !it.isInCallKeypadVisible)
            }
            is DialerIntent.DigitPressed -> updateState {
                it.copy(dialedNumber = it.dialedNumber + intent.digit)
            }
            DialerIntent.BackspacePressed -> updateState {
                it.copy(dialedNumber = it.dialedNumber.dropLast(1))
            }
            DialerIntent.ClearDialedNumber -> updateState { it.copy(dialedNumber = "") }
            DialerIntent.CallPressed -> launchSafe {
                val number = currentState.dialedNumber
                dialerPort.placeCall(number)
                    .onSuccess { updateState { it.copy(isDialpadVisible = false, dialedNumber = "") } }
                    .onError { emitEffect(DialerEffect.ShowMessage(it.message)) }
            }
            is DialerIntent.QuickCallNumber -> launchSafe {
                dialerPort.placeCall(intent.phoneNumber)
                    .onError { emitEffect(DialerEffect.ShowMessage(it.message)) }
            }
            DialerIntent.AnswerPressed -> launchSafe {
                dialerPort.answerCall()
                    .onError { emitEffect(DialerEffect.ShowMessage(it.message)) }
            }
            DialerIntent.HangUpPressed -> launchSafe {
                dialerPort.hangUpCall()
                    .onError { emitEffect(DialerEffect.ShowMessage(it.message)) }
            }
            DialerIntent.ToggleMutePressed -> launchSafe { dialerPort.toggleMute() }
            DialerIntent.ToggleSpeakerPressed -> launchSafe { dialerPort.toggleSpeaker() }
            DialerIntent.ToggleHoldPressed -> launchSafe {
                dialerPort.toggleHold()
                    .onError { emitEffect(DialerEffect.ShowMessage(it.message)) }
            }
            DialerIntent.ToggleRecordPressed -> launchSafe {
                dialerPort.toggleRecording()
                    .onError { emitEffect(DialerEffect.ShowMessage(it.message)) }
            }
            is DialerIntent.DtmfPressed -> launchSafe {
                dialerPort.sendDtmf(intent.digit)
            }
            DialerIntent.OpenHyperOsAutoStart -> {
                oemCompatibilityPort.openAutoStartSettings()
                    .onError { emitEffect(DialerEffect.ShowMessage(it.message)) }
            }
            DialerIntent.OpenHyperOsBattery -> {
                oemCompatibilityPort.openBatteryOptimizationSettings()
                    .onError { emitEffect(DialerEffect.ShowMessage(it.message)) }
            }
            DialerIntent.OpenHyperOsNotifications -> {
                oemCompatibilityPort.openNotificationSettings()
                    .onError { emitEffect(DialerEffect.ShowMessage(it.message)) }
            }
            DialerIntent.DismissHyperOsBanner -> updateState {
                it.copy(isHyperOsBannerDismissed = true)
            }
            DialerIntent.RefreshAll -> launchSafe {
                dialerPort.refreshDefaultDialerStatus()
                loadCallLogAndContacts()
            }
        }
    }

    override fun onCleared() {
        launchSafe { inlinePlayerPort.stop() }
        super.onCleared()
    }

    private fun loadCallLogAndContacts() {
        launchSafe {
            callLogPort.loadRecentCalls().onSuccess { list ->
                updateState { it.copy(recentCalls = list.toImmutableList()) }
            }
            contactsPort.loadContacts().onSuccess { list ->
                updateState { it.copy(contacts = list.toImmutableList()) }
            }
        }
    }
}

val dialerUiModule = module {
    factory { DialerViewModel(get(), get(), get(), get(), get(), get()) }
}
