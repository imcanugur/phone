package tr.canugur.phone.feature.dialer.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.Person

/**
 * Manages Android 16 Live Updates (Promoted Ongoing + shortCriticalText) and Xiaomi HyperOS
 * Live Call Chip notifications using NotificationCompat.CallStyle.
 */
class ActiveCallNotificationManager(
    private val context: Context,
) {
    private val notificationManager: NotificationManager? =
        context.getSystemService(NotificationManager::class.java)

    fun ensureChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = notificationManager ?: return

        val ongoingChannel = NotificationChannel(
            ONGOING_CHANNEL_ID,
            "Active Call Live Updates",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Status bar Live Call Chip and active call recording status"
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        val incomingChannel = NotificationChannel(
            INCOMING_CHANNEL_ID,
            "Incoming Calls",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Full-screen incoming call alerts"
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        manager.createNotificationChannel(ongoingChannel)
        manager.createNotificationChannel(incomingChannel)
    }

    fun buildCallNotification(
        callerName: String,
        isIncomingRinging: Boolean,
        isRecording: Boolean,
        startedAtEpochMs: Long,
        fullScreenPendingIntent: PendingIntent,
        answerPendingIntent: PendingIntent,
        hangUpPendingIntent: PendingIntent,
    ): Notification {
        ensureChannels()
        val channelId = if (isIncomingRinging) INCOMING_CHANNEL_ID else ONGOING_CHANNEL_ID

        val callerPerson = Person.Builder()
            .setName(callerName.ifBlank { "Unknown" })
            .setImportant(true)
            .build()

        val callStyle = if (isIncomingRinging) {
            NotificationCompat.CallStyle.forIncomingCall(
                callerPerson,
                hangUpPendingIntent,
                answerPendingIntent,
            )
        } else {
            NotificationCompat.CallStyle.forOngoingCall(
                callerPerson,
                hangUpPendingIntent,
            )
        }

        val contentText = when {
            isIncomingRinging -> "Incoming call"
            isRecording -> "REC • Shizuku VOICE_CALL"
            else -> "Ongoing call"
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.stat_sys_phone_call)
            .setContentTitle(callerName.ifBlank { "Unknown" })
            .setContentText(contentText)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(!isIncomingRinging)
            .setContentIntent(fullScreenPendingIntent)
            .setStyle(callStyle)

        if (isIncomingRinging) {
            builder.setFullScreenIntent(fullScreenPendingIntent, true)
        } else {
            builder
                .setUsesChronometer(true)
                .setWhen(startedAtEpochMs.takeIf { it > 0L } ?: System.currentTimeMillis())
        }

        // Android 16 (API 36+) Live Updates & HyperOS Live Call Chip promotion
        if (Build.VERSION.SDK_INT >= 36) {
            builder.setRequestPromotedOngoing(true)
            builder.setShortCriticalText(
                when {
                    isIncomingRinging -> "IN"
                    isRecording -> "REC"
                    else -> "CALL"
                },
            )
        }

        return builder.build()
    }

    fun notify(notification: Notification) {
        try {
            notificationManager?.notify(CALL_NOTIFICATION_ID, notification)
        } catch (_: Throwable) {
        }
    }

    fun cancel() {
        try {
            notificationManager?.cancel(CALL_NOTIFICATION_ID)
        } catch (_: Throwable) {
        }
    }

    companion object {
        const val ONGOING_CHANNEL_ID = "phone_live_ongoing_calls"
        const val INCOMING_CHANNEL_ID = "phone_incoming_calls_high"
        const val CALL_NOTIFICATION_ID = 7001
    }
}
