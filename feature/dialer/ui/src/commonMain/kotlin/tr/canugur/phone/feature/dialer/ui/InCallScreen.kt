package tr.canugur.phone.feature.dialer.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.GooglePhoneAvatar
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.call_status_dialing
import tr.canugur.phone.core.designsystem.resources.call_status_ended
import tr.canugur.phone.core.designsystem.resources.call_status_holding
import tr.canugur.phone.core.designsystem.resources.call_status_ringing
import tr.canugur.phone.core.designsystem.resources.ic_add_call
import tr.canugur.phone.core.designsystem.resources.ic_call_end
import tr.canugur.phone.core.designsystem.resources.ic_dialpad
import tr.canugur.phone.core.designsystem.resources.ic_mic
import tr.canugur.phone.core.designsystem.resources.ic_mic_off
import tr.canugur.phone.core.designsystem.resources.ic_pause
import tr.canugur.phone.core.designsystem.resources.ic_phone
import tr.canugur.phone.core.designsystem.resources.ic_record_dot
import tr.canugur.phone.core.designsystem.resources.ic_stop
import tr.canugur.phone.core.designsystem.resources.ic_volume_up
import tr.canugur.phone.core.designsystem.resources.incall_action_add_call
import tr.canugur.phone.core.designsystem.resources.incall_action_answer
import tr.canugur.phone.core.designsystem.resources.incall_action_decline
import tr.canugur.phone.core.designsystem.resources.incall_action_end
import tr.canugur.phone.core.designsystem.resources.incall_action_hide
import tr.canugur.phone.core.designsystem.resources.incall_action_hold
import tr.canugur.phone.core.designsystem.resources.incall_action_keypad
import tr.canugur.phone.core.designsystem.resources.incall_action_mute
import tr.canugur.phone.core.designsystem.resources.incall_action_record
import tr.canugur.phone.core.designsystem.resources.incall_action_recording
import tr.canugur.phone.core.designsystem.resources.incall_action_resume
import tr.canugur.phone.core.designsystem.resources.incall_action_speaker
import tr.canugur.phone.core.designsystem.resources.incall_badge_hd_audio
import tr.canugur.phone.core.designsystem.resources.incall_badge_recording
import tr.canugur.phone.core.designsystem.resources.incall_badge_shizuku_ready
import tr.canugur.phone.core.designsystem.resources.unknown_caller
import tr.canugur.phone.core.model.ShizukuStatus
import tr.canugur.phone.feature.dialer.domain.ActiveCall
import tr.canugur.phone.feature.dialer.domain.CallState

private val InCallBgTop = Color(0xFF131314)
private val InCallBgBottom = Color(0xFF1B2432)
private val InCallDeckSurface = Color(0xFF1E1F20)
private val InCallTileIdle = Color(0xFF282A2C)
private val GoogleEndRed = Color(0xFFDC362E)
private val GoogleAnswerGreen = Color(0xFF1EA446)

@Composable
fun GoogleInCallScreen(
    call: ActiveCall,
    shizukuStatus: ShizukuStatus,
    isKeypadVisible: Boolean,
    keypadKeys: ImmutableList<KeypadKey>,
    onIntent: (DialerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var elapsedSeconds by remember(call.startedAtEpochMs, call.state) { mutableLongStateOf(0L) }

    LaunchedEffect(call.state, call.startedAtEpochMs) {
        if (call.state == CallState.ACTIVE) {
            while (true) {
                delay(1_000L)
                elapsedSeconds += 1L
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition()
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.50f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )

    val statusText = when (call.state) {
        CallState.DIALING -> stringResource(Res.string.call_status_dialing)
        CallState.RINGING -> stringResource(Res.string.call_status_ringing)
        CallState.HOLDING -> stringResource(Res.string.call_status_holding)
        CallState.ACTIVE -> formatTimer(elapsedSeconds)
        CallState.DISCONNECTED -> stringResource(Res.string.call_status_ended)
    }

    val displayName = call.contactName ?: call.phoneNumber.ifEmpty { stringResource(Res.string.unknown_caller) }
    val shizukuActive = shizukuStatus == ShizukuStatus.BOUND_READY

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(InCallBgTop, InCallBgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top recording / HD security status pill
            Surface(
                shape = CircleShape,
                color = if (call.isRecording) {
                    GoogleEndRed.copy(alpha = 0.24f)
                } else {
                    Color.White.copy(alpha = 0.08f)
                },
                modifier = Modifier.padding(top = 6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    if (call.isRecording) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_record_dot),
                            contentDescription = stringResource(Res.string.incall_action_recording),
                            tint = Color(0xFFFF8A80),
                            modifier = Modifier
                                .size(10.dp)
                                .alpha(pulseAlpha),
                        )
                    }
                    Text(
                        text = when {
                            call.isRecording -> "${stringResource(Res.string.incall_action_recording)} • ${formatTimer(elapsedSeconds)}"
                            shizukuActive -> stringResource(Res.string.incall_badge_shizuku_ready)
                            else -> stringResource(Res.string.incall_badge_hd_audio)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (call.isRecording) Color(0xFFFFB4AB) else Color(0xFFC4C7C5),
                    )
                }
            }

            // Center 96dp circular avatar + headlineMedium caller name + number + live tabular timer
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                GooglePhoneAvatar(name = displayName, size = 96.dp)
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                if (call.contactName != null && call.phoneNumber.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = call.phoneNumber,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.72f),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    color = Color(0xFFA8C7FA),
                )
            }

            // Bottom 2x3 control grid + circular #DC362E End Call button
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                if (isKeypadVisible) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = InCallDeckSurface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            keypadKeys.chunked(3).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                ) {
                                    row.forEach { key ->
                                        Surface(
                                            shape = CircleShape,
                                            color = InCallTileIdle,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    key.digit.firstOrNull()?.let { d ->
                                                        onIntent(DialerIntent.DtmfPressed(d))
                                                    }
                                                },
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = key.digit,
                                                    color = Color.White,
                                                    fontSize = 22.sp,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (call.state != CallState.RINGING) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = InCallDeckSurface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                InCallControlTile(
                                    iconRes = if (call.isMuted) Res.drawable.ic_mic_off else Res.drawable.ic_mic,
                                    label = stringResource(Res.string.incall_action_mute),
                                    isChecked = call.isMuted,
                                    onClick = { onIntent(DialerIntent.ToggleMutePressed) },
                                )
                                InCallControlTile(
                                    iconRes = Res.drawable.ic_dialpad,
                                    label = stringResource(Res.string.incall_action_keypad),
                                    isChecked = isKeypadVisible,
                                    onClick = { onIntent(DialerIntent.ToggleInCallKeypad) },
                                )
                                InCallControlTile(
                                    iconRes = Res.drawable.ic_volume_up,
                                    label = stringResource(Res.string.incall_action_speaker),
                                    isChecked = call.isSpeakerOn,
                                    onClick = { onIntent(DialerIntent.ToggleSpeakerPressed) },
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                InCallControlTile(
                                    iconRes = if (call.isRecording) Res.drawable.ic_stop else Res.drawable.ic_record_dot,
                                    label = stringResource(
                                        if (call.isRecording) Res.string.incall_action_recording else Res.string.incall_action_record,
                                    ),
                                    isChecked = call.isRecording,
                                    checkedBgColor = GoogleEndRed,
                                    checkedIconTint = Color.White,
                                    pulseAlpha = if (call.isRecording) pulseAlpha else 1f,
                                    onClick = { onIntent(DialerIntent.ToggleRecordPressed) },
                                )
                                InCallControlTile(
                                    iconRes = Res.drawable.ic_add_call,
                                    label = stringResource(Res.string.incall_action_add_call),
                                    isChecked = false,
                                    onClick = { onIntent(DialerIntent.ToggleInCallKeypad) },
                                )
                                InCallControlTile(
                                    iconRes = Res.drawable.ic_pause,
                                    label = stringResource(
                                        if (call.isOnHold) Res.string.incall_action_resume else Res.string.incall_action_hold,
                                    ),
                                    isChecked = call.isOnHold,
                                    onClick = { onIntent(DialerIntent.ToggleHoldPressed) },
                                )
                            }
                        }
                    }
                }

                if (call.state == CallState.RINGING) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        Button(
                            onClick = { onIntent(DialerIntent.HangUpPressed) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = GoogleEndRed),
                            modifier = Modifier
                                .width(148.dp)
                                .height(64.dp),
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_call_end),
                                contentDescription = stringResource(Res.string.incall_action_decline),
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(Res.string.incall_action_decline),
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Button(
                            onClick = { onIntent(DialerIntent.AnswerPressed) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = GoogleAnswerGreen),
                            modifier = Modifier
                                .width(148.dp)
                                .height(64.dp),
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_phone),
                                contentDescription = stringResource(Res.string.incall_action_answer),
                                tint = Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(Res.string.incall_action_answer),
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isKeypadVisible) {
                            Button(
                                onClick = { onIntent(DialerIntent.ToggleInCallKeypad) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = InCallTileIdle),
                                modifier = Modifier.height(56.dp),
                            ) {
                                Text(text = stringResource(Res.string.incall_action_hide), color = Color.White)
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = GoogleEndRed,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onIntent(DialerIntent.HangUpPressed)
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_call_end),
                                    contentDescription = stringResource(Res.string.incall_action_end),
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InCallControlTile(
    iconRes: DrawableResource,
    label: String,
    isChecked: Boolean,
    checkedBgColor: Color = Color(0xFFE3E3E3),
    checkedIconTint: Color = Color(0xFF131314),
    pulseAlpha: Float = 1f,
    onClick: () -> Unit,
) {
    val bgColor = if (isChecked) checkedBgColor else InCallTileIdle
    val iconTint = if (isChecked) checkedIconTint else Color.White

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(92.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = bgColor,
            modifier = Modifier
                .size(72.dp)
                .alpha(pulseAlpha)
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onClick),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.88f),
        )
    }
}

private fun formatTimer(totalSeconds: Long): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    val m = mins.toString().padStart(2, '0')
    val s = secs.toString().padStart(2, '0')
    return "$m:$s"
}
