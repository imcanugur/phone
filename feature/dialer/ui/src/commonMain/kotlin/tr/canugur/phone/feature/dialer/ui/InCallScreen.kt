package tr.canugur.phone.feature.dialer.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.delay
import tr.canugur.phone.feature.dialer.domain.ActiveCall
import tr.canugur.phone.feature.dialer.domain.CallState

private val InCallGradientTop = Color(0xFF0E1726)
private val InCallGradientBottom = Color(0xFF1A2942)
private val InCallEndRed = Color(0xFFEA4335)
private val InCallAnswerGreen = Color(0xFF1E8E3E)
private val InCallRecordCrimson = Color(0xFFD93025)

/**
 * Full-screen Google Phone style In-Call UI.
 */
@Composable
fun GoogleInCallScreen(
    call: ActiveCall,
    isKeypadVisible: Boolean,
    keypadKeys: ImmutableList<KeypadKey>,
    onIntent: (DialerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var elapsedSeconds by remember(call.startedAtEpochMs, call.state) { mutableLongStateOf(0L) }

    LaunchedEffect(call.state, call.startedAtEpochMs) {
        if (call.state == CallState.ACTIVE) {
            while (true) {
                delay(1_000L)
                elapsedSeconds += 1L
            }
        }
    }

    val statusText = when (call.state) {
        CallState.DIALING -> "Calling…"
        CallState.RINGING -> "Incoming call…"
        CallState.HOLDING -> "On hold"
        CallState.ACTIVE -> formatTimer(elapsedSeconds)
        CallState.DISCONNECTED -> "Call ended"
    }

    val displayName = call.contactName ?: call.phoneNumber.ifEmpty { "Unknown" }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(InCallGradientTop, InCallGradientBottom),
                ),
            )
            .padding(horizontal = 24.dp, vertical = 40.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top caller info
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (call.isRecording) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = InCallRecordCrimson.copy(alpha = 0.25f),
                    ) {
                        Text(
                            text = "● REC  Shizuku Audio",
                            color = Color(0xFFFF8A80),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                ContactAvatar(name = displayName, sizeDp = 96)
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = displayName,
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Medium,
                )
                if (call.contactName != null && call.phoneNumber.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = call.phoneNumber,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 16.sp,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = statusText,
                    color = Color(0xFFA8C7FA),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            // Middle: Either DTMF keypad or 2x3 Google Phone Action Grid
            if (isKeypadVisible) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    keypadKeys.chunked(3).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            row.forEach { key ->
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            key.digit.firstOrNull()?.let { d ->
                                                onIntent(DialerIntent.DtmfPressed(d))
                                            }
                                        },
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = key.digit,
                                            color = Color.White,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (call.state != CallState.RINGING) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            InCallActionCircle(
                                icon = "⋮⋮⋮",
                                label = "Keypad",
                                active = isKeypadVisible,
                                onClick = { onIntent(DialerIntent.ToggleInCallKeypad) },
                            )
                            InCallActionCircle(
                                icon = if (call.isMuted) "🔇" else "🎙️",
                                label = "Mute",
                                active = call.isMuted,
                                onClick = { onIntent(DialerIntent.ToggleMutePressed) },
                            )
                            InCallActionCircle(
                                icon = "🔊",
                                label = "Speaker",
                                active = call.isSpeakerOn,
                                onClick = { onIntent(DialerIntent.ToggleSpeakerPressed) },
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            InCallActionCircle(
                                icon = if (call.isRecording) "⏹" else "⏺",
                                label = if (call.isRecording) "Stop Rec" else "Record",
                                active = call.isRecording,
                                activeColor = InCallRecordCrimson,
                                onClick = { onIntent(DialerIntent.ToggleRecordPressed) },
                            )
                            InCallActionCircle(
                                icon = "⏸",
                                label = if (call.isOnHold) "Resume" else "Hold",
                                active = call.isOnHold,
                                onClick = { onIntent(DialerIntent.ToggleHoldPressed) },
                            )
                        }
                    }
                }
            }

            // Bottom call control buttons
            if (call.state == CallState.RINGING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Button(
                        onClick = { onIntent(DialerIntent.HangUpPressed) },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InCallEndRed),
                        modifier = Modifier
                            .width(140.dp)
                            .height(64.dp),
                    ) {
                        Text("Decline", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { onIntent(DialerIntent.AnswerPressed) },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InCallAnswerGreen),
                        modifier = Modifier
                            .width(140.dp)
                            .height(64.dp),
                    ) {
                        Text("Answer", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isKeypadVisible) {
                        Button(
                            onClick = { onIntent(DialerIntent.ToggleInCallKeypad) },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier.height(60.dp),
                        ) {
                            Text("Hide", color = Color.White)
                        }
                    }
                    Button(
                        onClick = { onIntent(DialerIntent.HangUpPressed) },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InCallEndRed),
                        modifier = Modifier
                            .width(156.dp)
                            .height(64.dp),
                    ) {
                        Text("End Call", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun InCallActionCircle(
    icon: String,
    label: String,
    active: Boolean,
    activeColor: Color = Color.White,
    onClick: () -> Unit,
) {
    val bgColor = if (active) activeColor else Color.White.copy(alpha = 0.14f)
    val contentColor = if (active && activeColor == Color.White) Color(0xFF0E1726) else Color.White

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(84.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = bgColor,
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = icon, color = contentColor, fontSize = 22.sp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 13.sp,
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
