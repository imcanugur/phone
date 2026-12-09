package tr.canugur.phone.debug

import android.net.Uri
import android.telecom.Connection
import android.telecom.ConnectionRequest
import android.telecom.ConnectionService
import android.telecom.DisconnectCause
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager

/**
 * Debug-only ConnectionService used to trigger real Android TelecomManager incoming calls via ADB.
 * Excluded automatically from release builds.
 */
class DebugTelecomConnectionService : ConnectionService() {

    override fun onCreateIncomingConnection(
        connectionManagerPhoneAccount: PhoneAccountHandle?,
        request: ConnectionRequest?,
    ): Connection {
        val number = request?.extras?.getString(EXTRA_NUMBER).orEmpty().ifEmpty { "+905551234567" }
        val name = request?.extras?.getString(EXTRA_NAME).orEmpty().ifEmpty { "ADB Test Caller" }
        return DebugCallConnection(number, name)
    }

    private class DebugCallConnection(
        number: String,
        callerName: String,
    ) : Connection() {
        init {
            setAddress(Uri.fromParts("tel", number, null), TelecomManager.PRESENTATION_ALLOWED)
            setCallerDisplayName(callerName, TelecomManager.PRESENTATION_ALLOWED)
            connectionCapabilities = CAPABILITY_HOLD or CAPABILITY_SUPPORT_HOLD or CAPABILITY_MUTE
            audioModeIsVoip = true
            setRinging()
        }

        override fun onAnswer() {
            setActive()
        }

        override fun onReject() {
            setDisconnected(DisconnectCause(DisconnectCause.REJECTED))
            destroy()
        }

        override fun onDisconnect() {
            setDisconnected(DisconnectCause(DisconnectCause.LOCAL))
            destroy()
        }

        override fun onHold() {
            setOnHold()
        }

        override fun onUnhold() {
            setActive()
        }
    }

    companion object {
        const val EXTRA_NUMBER = "number"
        const val EXTRA_NAME = "name"
    }
}
