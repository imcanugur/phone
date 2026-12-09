package tr.canugur.phone.feature.dialer.data

import android.content.Intent
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

/**
 * Default Phone InCallService bridge.
 * Launches the app's In-Call UI when a call starts and streams live Telecom state.
 */
class PhoneInCallService : InCallService() {

    private val callCallback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            CallBridge.onCallUpdated(call)
        }
    }

    override fun onBind(intent: Intent?) = super.onBind(intent).also {
        CallBridge.attachService(this)
    }

    override fun onUnbind(intent: Intent?): Boolean {
        CallBridge.detachService()
        return super.onUnbind(intent)
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        call.registerCallback(callCallback)
        CallBridge.onCallAdded(call)
        bringDialerToForeground()
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        call.unregisterCallback(callCallback)
        CallBridge.onCallRemoved(call)
    }

    @Suppress("DEPRECATION")
    @Deprecated("Required for API 24-33 CallAudioState compatibility")
    override fun onCallAudioStateChanged(audioState: CallAudioState?) {
        super.onCallAudioStateChanged(audioState)
        if (audioState != null) {
            CallBridge.onAudioStateChanged(
                muted = audioState.isMuted,
                speakerOn = audioState.route == CallAudioState.ROUTE_SPEAKER,
            )
        }
    }

    private fun bringDialerToForeground() {
        try {
            val launchIntent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_REORDER_TO_FRONT,
                )
            }
            if (launchIntent != null) {
                startActivity(launchIntent)
            }
        } catch (_: Throwable) {
            // Background activity launch restrictions handled gracefully
        }
    }

    internal object CallBridge {
        @Volatile
        private var serviceRef: WeakReference<PhoneInCallService>? = null

        private val _currentCall = MutableStateFlow<Call?>(null)
        val currentCall: StateFlow<Call?> = _currentCall.asStateFlow()

        private val _isMuted = MutableStateFlow(false)
        val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

        private val _isSpeakerOn = MutableStateFlow(false)
        val isSpeakerOn: StateFlow<Boolean> = _isSpeakerOn.asStateFlow()

        fun attachService(service: PhoneInCallService) {
            serviceRef = WeakReference(service)
        }

        fun detachService() {
            serviceRef = null
            _currentCall.value = null
        }

        fun onCallAdded(call: Call) {
            _currentCall.value = call
        }

        fun onCallUpdated(call: Call) {
            if (_currentCall.value == call) {
                _currentCall.value = null
                _currentCall.value = call
            }
        }

        fun onCallRemoved(call: Call) {
            if (_currentCall.value == call) {
                _currentCall.value = null
            }
        }

        fun onAudioStateChanged(muted: Boolean, speakerOn: Boolean) {
            _isMuted.value = muted
            _isSpeakerOn.value = speakerOn
        }

        fun setMuted(muted: Boolean) {
            serviceRef?.get()?.setMuted(muted)
            _isMuted.value = muted
        }

        @Suppress("DEPRECATION")
        fun setSpeaker(enabled: Boolean) {
            val route = if (enabled) CallAudioState.ROUTE_SPEAKER else CallAudioState.ROUTE_EARPIECE
            serviceRef?.get()?.setAudioRoute(route)
            _isSpeakerOn.value = enabled
        }
    }
}
