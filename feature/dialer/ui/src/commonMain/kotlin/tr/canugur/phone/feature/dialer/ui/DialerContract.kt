package tr.canugur.phone.feature.dialer.ui

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import tr.canugur.phone.feature.dialer.domain.ActiveCall
import tr.canugur.phone.feature.dialer.domain.ContactItem
import tr.canugur.phone.feature.dialer.domain.RecentCall

@Immutable
data class KeypadKey(
    val digit: String,
    val letters: String,
)

@Immutable
data class DialerState(
    val dialedNumber: String = "",
    val searchQuery: String = "",
    val isDialpadVisible: Boolean = false,
    val isInCallKeypadVisible: Boolean = false,
    val isDefaultDialer: Boolean = false,
    val activeCall: ActiveCall? = null,
    val recentCalls: ImmutableList<RecentCall> = persistentListOf(),
    val contacts: ImmutableList<ContactItem> = persistentListOf(),
    val keypadKeys: ImmutableList<KeypadKey> = persistentListOf(
        KeypadKey("1", ""),
        KeypadKey("2", "ABC"),
        KeypadKey("3", "DEF"),
        KeypadKey("4", "GHI"),
        KeypadKey("5", "JKL"),
        KeypadKey("6", "MNO"),
        KeypadKey("7", "PQRS"),
        KeypadKey("8", "TUV"),
        KeypadKey("9", "WXYZ"),
        KeypadKey("*", ""),
        KeypadKey("0", "+"),
        KeypadKey("#", ""),
    ),
)

sealed interface DialerIntent {
    data class SearchQueryChanged(val query: String) : DialerIntent
    data class SetDialpadVisible(val visible: Boolean) : DialerIntent
    data object ToggleInCallKeypad : DialerIntent
    data class DigitPressed(val digit: String) : DialerIntent
    data object BackspacePressed : DialerIntent
    data object ClearDialedNumber : DialerIntent
    data object CallPressed : DialerIntent
    data class QuickCallNumber(val phoneNumber: String) : DialerIntent
    data object AnswerPressed : DialerIntent
    data object HangUpPressed : DialerIntent
    data object ToggleMutePressed : DialerIntent
    data object ToggleSpeakerPressed : DialerIntent
    data object ToggleHoldPressed : DialerIntent
    data object ToggleRecordPressed : DialerIntent
    data class DtmfPressed(val digit: Char) : DialerIntent
    data object RefreshAll : DialerIntent
}

sealed interface DialerEffect {
    data class ShowMessage(val message: String) : DialerEffect
}
