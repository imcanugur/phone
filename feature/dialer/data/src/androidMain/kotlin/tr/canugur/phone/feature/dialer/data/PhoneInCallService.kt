package tr.canugur.phone.feature.dialer.data

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import android.telecom.VideoProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

/**
 * Default Phone InCallService bridge powered by ActiveCallNotificationManager
 * (Android 16 Live Updates + HyperOS Live Call Chip).
 */
class PhoneInCallService : InCallService() {

    private val notificationManager by lazy { ActiveCallNotificationManager(this) }

    private val callCallback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            CallBridge.onCallUpdated(call)
            postLiveCallNotification(call = call, state = state, isRecording = CallBridge.isRecording.value)
        }
    }

    override fun onBind(intent: Intent?) = super.onBind(intent).also {
        CallBridge.attachService(this)
        notificationManager.ensureChannels()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        clearLiveCallNotification()
        CallBridge.detachService()
        return super.onUnbind(intent)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_ANSWER_CALL -> CallBridge.currentCall.value?.answer(VideoProfile.STATE_AUDIO_ONLY)
            ACTION_DECLINE_CALL -> CallBridge.currentCall.value?.disconnect()
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        call.registerCallback(callCallback)
        CallBridge.onCallAdded(call)
        postLiveCallNotification(
            call = call,
            state = resolveCallState(call),
            isRecording = CallBridge.isRecording.value,
        )
        bringDialerToForeground()
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        call.unregisterCallback(callCallback)
        CallBridge.onCallRemoved(call)
        clearLiveCallNotification()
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

    internal fun refreshRecordingNotification(isRecording: Boolean) {
        val activeCall = CallBridge.currentCall.value ?: return
        postLiveCallNotification(
            call = activeCall,
            state = resolveCallState(activeCall),
            isRecording = isRecording,
        )
    }

    private fun resolveCallState(call: Call): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details.state
        } else {
            @Suppress("DEPRECATION")
            call.state
        }

    private fun postLiveCallNotification(call: Call, state: Int, isRecording: Boolean) {
        if (state == Call.STATE_DISCONNECTED || state == Call.STATE_DISCONNECTING) {
            clearLiveCallNotification()
            return
        }
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT,
            )
        } ?: return

        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            100,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val answerPendingIntent = PendingIntent.getService(
            this,
            101,
            Intent(this, PhoneInCallService::class.java).setAction(ACTION_ANSWER_CALL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val hangUpPendingIntent = PendingIntent.getService(
            this,
            102,
            Intent(this, PhoneInCallService::class.java).setAction(ACTION_DECLINE_CALL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val callerLabel = call.details?.callerDisplayName?.takeIf { it.isNotBlank() }
            ?: call.details?.handle?.schemeSpecificPart?.takeIf { it.isNotBlank() }
            ?: "Unknown"

        val notification = notificationManager.buildCallNotification(
            callerName = callerLabel,
            isIncomingRinging = state == Call.STATE_RINGING,
            isRecording = isRecording,
            startedAtEpochMs = call.details?.connectTimeMillis?.takeIf { it > 0L } ?: System.currentTimeMillis(),
            fullScreenPendingIntent = fullScreenPendingIntent,
            answerPendingIntent = answerPendingIntent,
            hangUpPendingIntent = hangUpPendingIntent,
        )

        try {
            startForeground(ActiveCallNotificationManager.CALL_NOTIFICATION_ID, notification)
        } catch (_: Throwable) {
            notificationManager.notify(notification)
        }
    }

    private fun clearLiveCallNotification() {
        try {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } catch (_: Throwable) {
        }
        notificationManager.cancel()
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

        private val _isRecording = MutableStateFlow(false)
        val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

        fun attachService(service: PhoneInCallService) {
            serviceRef = WeakReference(service)
        }

        fun detachService() {
            serviceRef = null
            _currentCall.value = null
            _isRecording.value = false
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
                _isRecording.value = false
            }
        }

        fun onAudioStateChanged(muted: Boolean, speakerOn: Boolean) {
            _isMuted.value = muted
            _isSpeakerOn.value = speakerOn
        }

        fun onRecordingStateChanged(recording: Boolean) {
            _isRecording.value = recording
            serviceRef?.get()?.refreshRecordingNotification(recording)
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

    companion object {
        private const val ACTION_ANSWER_CALL = "tr.canugur.phone.ACTION_ANSWER_CALL"
        private const val ACTION_DECLINE_CALL = "tr.canugur.phone.ACTION_DECLINE_CALL"
    }
}
