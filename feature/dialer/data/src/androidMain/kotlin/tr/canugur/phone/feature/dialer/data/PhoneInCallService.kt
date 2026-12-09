package tr.canugur.phone.feature.dialer.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Person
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
 * Default Phone InCallService bridge.
 * Posts a Google Phone style high-priority CallStyle + FullScreenIntent notification for incoming
 * and active calls, and streams live Telecom state to the domain layer.
 */
class PhoneInCallService : InCallService() {

    private val callCallback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            CallBridge.onCallUpdated(call)
            updateCallNotification(call, state)
        }
    }

    override fun onBind(intent: Intent?) = super.onBind(intent).also {
        CallBridge.attachService(this)
        ensureNotificationChannel()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        cancelCallNotification()
        CallBridge.detachService()
        return super.onUnbind(intent)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_ANSWER_CALL -> {
                CallBridge.currentCall.value?.answer(VideoProfile.STATE_AUDIO_ONLY)
            }
            ACTION_DECLINE_CALL -> {
                CallBridge.currentCall.value?.disconnect()
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        call.registerCallback(callCallback)
        CallBridge.onCallAdded(call)
        val state = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details.state
        } else {
            @Suppress("DEPRECATION")
            call.state
        }
        updateCallNotification(call, state)
        bringDialerToForeground()
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        call.unregisterCallback(callCallback)
        CallBridge.onCallRemoved(call)
        cancelCallNotification()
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

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CALL_CHANNEL_ID,
                "Incoming & Active Calls",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Full-screen incoming call alerts and ongoing call controls"
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun updateCallNotification(call: Call, state: Int) {
        if (state == Call.STATE_DISCONNECTED || state == Call.STATE_DISCONNECTING) {
            cancelCallNotification()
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

        val declinePendingIntent = PendingIntent.getService(
            this,
            102,
            Intent(this, PhoneInCallService::class.java).setAction(ACTION_DECLINE_CALL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val callerLabel = call.details?.callerDisplayName?.takeIf { it.isNotBlank() }
            ?: call.details?.handle?.schemeSpecificPart?.takeIf { it.isNotBlank() }
            ?: "Unknown caller"

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CALL_CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        builder
            .setSmallIcon(android.R.drawable.stat_sys_phone_call)
            .setContentTitle(callerLabel)
            .setContentText(if (state == Call.STATE_RINGING) "Incoming call" else "Ongoing call")
            .setCategory(Notification.CATEGORY_CALL)
            .setOngoing(true)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val caller = Person.Builder().setName(callerLabel).setImportant(true).build()
            val style = if (state == Call.STATE_RINGING) {
                Notification.CallStyle.forIncomingCall(caller, declinePendingIntent, answerPendingIntent)
            } else {
                Notification.CallStyle.forOngoingCall(caller, declinePendingIntent)
            }
            builder.setStyle(style)
        }

        try {
            startForeground(CALL_NOTIFICATION_ID, builder.build())
        } catch (_: Throwable) {
            try {
                getSystemService(NotificationManager::class.java)?.notify(CALL_NOTIFICATION_ID, builder.build())
            } catch (_: Throwable) {
            }
        }
    }

    private fun cancelCallNotification() {
        try {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } catch (_: Throwable) {
        }
        try {
            getSystemService(NotificationManager::class.java)?.cancel(CALL_NOTIFICATION_ID)
        } catch (_: Throwable) {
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
            // Background activity launch restrictions handled by FullScreenIntent notification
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

    companion object {
        private const val CALL_CHANNEL_ID = "phone_incoming_calls"
        private const val CALL_NOTIFICATION_ID = 7001
        private const val ACTION_ANSWER_CALL = "tr.canugur.phone.ACTION_ANSWER_CALL"
        private const val ACTION_DECLINE_CALL = "tr.canugur.phone.ACTION_DECLINE_CALL"
    }
}
