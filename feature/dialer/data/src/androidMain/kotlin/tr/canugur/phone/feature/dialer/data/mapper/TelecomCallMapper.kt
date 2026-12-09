package tr.canugur.phone.feature.dialer.data.mapper

import android.os.Build
import android.telecom.Call
import tr.canugur.phone.core.model.CallDirection
import tr.canugur.phone.feature.dialer.domain.ActiveCall
import tr.canugur.phone.feature.dialer.domain.CallState

internal fun Call.toDomainActiveCall(
    isMuted: Boolean,
    isSpeakerOn: Boolean,
    isRecording: Boolean,
): ActiveCall {
    val handleNumber = details?.handle?.schemeSpecificPart.orEmpty()
    val displayName = details?.callerDisplayName?.takeIf { it.isNotBlank() }
    val rawState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        details.state
    } else {
        @Suppress("DEPRECATION")
        this.state
    }
    val state = when (rawState) {
        Call.STATE_RINGING -> CallState.RINGING
        Call.STATE_DIALING, Call.STATE_CONNECTING -> CallState.DIALING
        Call.STATE_ACTIVE -> CallState.ACTIVE
        Call.STATE_HOLDING -> CallState.HOLDING
        else -> CallState.DISCONNECTED
    }
    val direction = if (state == CallState.RINGING) CallDirection.INCOMING else CallDirection.OUTGOING
    return ActiveCall(
        phoneNumber = handleNumber,
        contactName = displayName,
        direction = direction,
        state = state,
        isMuted = isMuted,
        isSpeakerOn = isSpeakerOn,
        isOnHold = state == CallState.HOLDING,
        isRecording = isRecording,
        startedAtEpochMs = details?.connectTimeMillis?.takeIf { it > 0L } ?: System.currentTimeMillis(),
    )
}
