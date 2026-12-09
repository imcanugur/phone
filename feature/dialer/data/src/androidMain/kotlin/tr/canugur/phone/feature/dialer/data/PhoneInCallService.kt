package tr.canugur.phone.feature.dialer.data

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import android.telecom.VideoProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference

/**
 * Default Phone InCallService bridge powered by ActiveCallNotificationManager:
 * - Resolves contact name for live notifications
 * - Runs a 1-second live ticker while active so status bar chip shows live mm:ss / "REC mm:ss"
 * - Handles notification quick actions (Answer, Decline/HangUp, Mute, Speaker, Record/Stop)
 */
class PhoneInCallService : InCallService() {

    private val serviceScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
    private val notificationManager by lazy { ActiveCallNotificationManager(this) }
    private var liveTickerJob: Job? = null
    private var callStartedAtMs: Long = 0L
    private var isForegroundActive: Boolean = false

    private val callCallback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            CallBridge.onCallUpdated(call)
            if (state == Call.STATE_ACTIVE && callStartedAtMs == 0L) {
                callStartedAtMs = call.details?.connectTimeMillis?.takeIf { it > 0L } ?: System.currentTimeMillis()
                startLiveTicker()
            } else if (state == Call.STATE_DISCONNECTED || state == Call.STATE_DISCONNECTING) {
                stopLiveTicker()
            }
            postLiveCallNotification(call = call, state = state)
        }
    }

    override fun onBind(intent: Intent?) = super.onBind(intent).also {
        CallBridge.attachService(this)
        notificationManager.ensureChannels()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        stopLiveTicker()
        clearLiveCallNotification()
        CallBridge.detachService()
        serviceScope.cancel()
        return super.onUnbind(intent)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_ANSWER_CALL -> CallBridge.currentCall.value?.answer(VideoProfile.STATE_AUDIO_ONLY)
            ACTION_DECLINE_CALL -> CallBridge.currentCall.value?.disconnect()
            ACTION_TOGGLE_MUTE -> {
                CallBridge.setMuted(!CallBridge.isMuted.value)
                refreshCurrentNotification()
            }
            ACTION_TOGGLE_SPEAKER -> {
                CallBridge.setSpeaker(!CallBridge.isSpeakerOn.value)
                refreshCurrentNotification()
            }
            ACTION_TOGGLE_RECORD -> {
                CallBridge.onRecordToggleRequested?.invoke()
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        call.registerCallback(callCallback)
        CallBridge.onCallAdded(call)
        val state = resolveCallState(call)
        callStartedAtMs = if (state == Call.STATE_ACTIVE) {
            call.details?.connectTimeMillis?.takeIf { it > 0L } ?: System.currentTimeMillis()
        } else {
            0L
        }
        if (state == Call.STATE_ACTIVE) {
            startLiveTicker()
        }
        postLiveCallNotification(call = call, state = state)
        bringDialerToForeground()
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        call.unregisterCallback(callCallback)
        CallBridge.onCallRemoved(call)
        callStartedAtMs = 0L
        stopLiveTicker()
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
            refreshCurrentNotification()
        }
    }

    internal fun refreshCurrentNotification() {
        serviceScope.launch {
            val activeCall = CallBridge.currentCall.value ?: return@launch
            postLiveCallNotification(
                call = activeCall,
                state = resolveCallState(activeCall),
            )
        }
    }

    private fun startLiveTicker() {
        if (liveTickerJob?.isActive == true) return
        liveTickerJob = serviceScope.launch {
            while (isActive) {
                delay(1_000L)
                refreshCurrentNotification()
            }
        }
    }

    private fun stopLiveTicker() {
        liveTickerJob?.cancel()
        liveTickerJob = null
    }

    private fun resolveCallState(call: Call): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details.state
        } else {
            @Suppress("DEPRECATION")
            call.state
        }

    private fun resolveCallerName(call: Call, phoneNumber: String): String {
        call.details?.callerDisplayName?.takeIf { it.isNotBlank() }?.let { return it }
        if (phoneNumber.isBlank()) return "Unknown"
        if (checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            return phoneNumber
        }
        return try {
            val lookupUri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(phoneNumber),
            )
            contentResolver.query(
                lookupUri,
                arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(0)?.takeIf { it.isNotBlank() }
                } else {
                    null
                }
            } ?: phoneNumber
        } catch (_: Throwable) {
            phoneNumber
        }
    }

    private fun postLiveCallNotification(call: Call, state: Int) {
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
        val answerPendingIntent = serviceActionIntent(101, ACTION_ANSWER_CALL)
        val hangUpPendingIntent = serviceActionIntent(102, ACTION_DECLINE_CALL)
        val mutePendingIntent = serviceActionIntent(103, ACTION_TOGGLE_MUTE)
        val speakerPendingIntent = serviceActionIntent(104, ACTION_TOGGLE_SPEAKER)
        val recordPendingIntent = serviceActionIntent(105, ACTION_TOGGLE_RECORD)

        val phoneNumber = call.details?.handle?.schemeSpecificPart.orEmpty()
        val callerName = resolveCallerName(call, phoneNumber)
        val startedMs = callStartedAtMs.takeIf { it > 0L }
            ?: call.details?.connectTimeMillis?.takeIf { it > 0L }
            ?: System.currentTimeMillis()
        val elapsedSec = if (state == Call.STATE_ACTIVE && callStartedAtMs > 0L) {
            ((System.currentTimeMillis() - callStartedAtMs) / 1_000L).coerceAtLeast(0L)
        } else {
            0L
        }

        val notification = notificationManager.buildCallNotification(
            callerName = callerName,
            phoneNumber = phoneNumber,
            isIncomingRinging = state == Call.STATE_RINGING,
            isOnHold = state == Call.STATE_HOLDING,
            isRecording = CallBridge.isRecording.value,
            isMuted = CallBridge.isMuted.value,
            isSpeakerOn = CallBridge.isSpeakerOn.value,
            startedAtEpochMs = startedMs,
            elapsedSeconds = elapsedSec,
            fullScreenPendingIntent = fullScreenPendingIntent,
            answerPendingIntent = answerPendingIntent,
            hangUpPendingIntent = hangUpPendingIntent,
            mutePendingIntent = mutePendingIntent,
            speakerPendingIntent = speakerPendingIntent,
            recordPendingIntent = recordPendingIntent,
        )

        if (!isForegroundActive) {
            try {
                startForeground(ActiveCallNotificationManager.CALL_NOTIFICATION_ID, notification)
                isForegroundActive = true
            } catch (_: Throwable) {
                notificationManager.notify(notification)
            }
        } else {
            notificationManager.notify(notification)
        }
    }

    private fun serviceActionIntent(requestCode: Int, action: String): PendingIntent =
        PendingIntent.getService(
            this,
            requestCode,
            Intent(this, PhoneInCallService::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun clearLiveCallNotification() {
        isForegroundActive = false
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

        @Volatile
        var onRecordToggleRequested: (() -> Unit)? = null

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
            serviceRef?.get()?.refreshCurrentNotification()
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
        private const val ACTION_TOGGLE_MUTE = "tr.canugur.phone.ACTION_TOGGLE_MUTE"
        private const val ACTION_TOGGLE_SPEAKER = "tr.canugur.phone.ACTION_TOGGLE_SPEAKER"
        private const val ACTION_TOGGLE_RECORD = "tr.canugur.phone.ACTION_TOGGLE_RECORD"
    }
}
