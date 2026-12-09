package tr.canugur.phone.feature.dialer.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.core.graphics.drawable.IconCompat
import kotlin.math.abs

/**
 * Rich Android 16 Live Updates (Promoted Ongoing + shortCriticalText) & HyperOS Live Call Chip manager:
 * - Caller avatar bitmap + resolved contact name + phone number subText
 * - Live mm:ss elapsed timer + "REC mm:ss" status-bar chip & recording icon when Shizuku capture is active
 * - Interactive quick actions right inside the notification: Mute, Speaker, Record/Stop, Hang Up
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
        phoneNumber: String,
        isIncomingRinging: Boolean,
        isOnHold: Boolean,
        isRecording: Boolean,
        isMuted: Boolean,
        isSpeakerOn: Boolean,
        startedAtEpochMs: Long,
        elapsedSeconds: Long,
        fullScreenPendingIntent: PendingIntent,
        answerPendingIntent: PendingIntent,
        hangUpPendingIntent: PendingIntent,
        mutePendingIntent: PendingIntent,
        speakerPendingIntent: PendingIntent,
        recordPendingIntent: PendingIntent,
    ): Notification {
        ensureChannels()
        val channelId = if (isIncomingRinging) INCOMING_CHANNEL_ID else ONGOING_CHANNEL_ID
        val displayTitle = callerName.ifBlank { phoneNumber.ifBlank { "Unknown" } }
        val avatarBitmap = createCallerAvatarBitmap(displayTitle)

        val callerPerson = Person.Builder()
            .setName(displayTitle)
            .setIcon(IconCompat.createWithBitmap(avatarBitmap))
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

        val timerText = formatTimer(elapsedSeconds)
        val statusParts = buildList {
            if (isIncomingRinging) {
                add("Incoming call")
            } else {
                if (isRecording) add("● REC")
                if (isOnHold) add("On hold") else add(timerText)
                if (isMuted) add("Muted")
                if (isSpeakerOn) add("Speaker")
            }
        }
        val contentText = statusParts.joinToString(" • ")

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.stat_sys_phone_call)
            .setLargeIcon(avatarBitmap)
            .setContentTitle(displayTitle)
            .setContentText(contentText)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(!isIncomingRinging)
            .setContentIntent(fullScreenPendingIntent)
            .setColor(if (isRecording) 0xFFDC362E.toInt() else 0xFF0B57D0.toInt())
            .setStyle(callStyle)

        if (phoneNumber.isNotBlank() && phoneNumber != displayTitle) {
            builder.setSubText(phoneNumber)
        }

        if (isIncomingRinging) {
            builder.setFullScreenIntent(fullScreenPendingIntent, true)
        } else {
            builder
                .setUsesChronometer(true)
                .setShowWhen(true)
                .setWhen(startedAtEpochMs.takeIf { it > 0L } ?: System.currentTimeMillis())

            // Interactive quick actions on the Live Notification
            builder.addAction(
                NotificationCompat.Action.Builder(
                    android.R.drawable.ic_btn_speak_now,
                    if (isRecording) "Stop REC" else "Record",
                    recordPendingIntent,
                ).build(),
            )
            builder.addAction(
                NotificationCompat.Action.Builder(
                    android.R.drawable.ic_lock_silent_mode,
                    if (isMuted) "Unmute" else "Mute",
                    mutePendingIntent,
                ).build(),
            )
            builder.addAction(
                NotificationCompat.Action.Builder(
                    android.R.drawable.ic_lock_silent_mode_off,
                    if (isSpeakerOn) "Earpiece" else "Speaker",
                    speakerPendingIntent,
                ).build(),
            )
        }

        // Android 16 (API 36+) Live Updates & HyperOS Live Call Chip (strict <=7 char shortCriticalText)
        if (Build.VERSION.SDK_INT >= 36) {
            builder.setRequestPromotedOngoing(true)
            val chipText = when {
                isIncomingRinging -> "IN"
                isRecording -> "● REC"
                isOnHold -> "HOLD"
                else -> timerText
            }
            builder.setShortCriticalText(chipText)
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

    private fun createCallerAvatarBitmap(name: String): Bitmap {
        val size = 128
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bgColors = intArrayOf(
            0xFF0B57D0.toInt(),
            0xFF1EA446.toInt(),
            0xFF9334E6.toInt(),
            0xFF00796B.toInt(),
            0xFFE65100.toInt(),
        )
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColors[abs(name.hashCode()) % bgColors.size]
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, bgPaint)

        val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 56f
            textAlign = Paint.Align.CENTER
        }
        val baseline = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText(initial, size / 2f, baseline, textPaint)
        return bitmap
    }

    private fun formatTimer(totalSeconds: Long): String {
        val mins = (totalSeconds.coerceAtLeast(0L) / 60).toString().padStart(2, '0')
        val secs = (totalSeconds.coerceAtLeast(0L) % 60).toString().padStart(2, '0')
        return "$mins:$secs"
    }

    companion object {
        const val ONGOING_CHANNEL_ID = "phone_live_ongoing_calls"
        const val INCOMING_CHANNEL_ID = "phone_incoming_calls_high"
        const val CALL_NOTIFICATION_ID = 7001
    }
}
