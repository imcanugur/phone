package tr.canugur.phone.feature.dialer.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.action_call
import tr.canugur.phone.core.designsystem.resources.cd_backspace
import tr.canugur.phone.core.designsystem.resources.cd_call
import tr.canugur.phone.core.designsystem.resources.ic_backspace
import tr.canugur.phone.core.designsystem.resources.ic_phone
import tr.canugur.phone.core.designsystem.resources.ic_voicemail

private val KeypadCallGreen = Color(0xFF1E8E3E)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeypadDeckContent(
    state: DialerState,
    onIntent: (DialerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val digitQuery = remember(state.dialedNumber) { state.dialedNumber.filter { it.isDigit() } }

    val matchedContacts = remember(digitQuery, state.contacts) {
        if (digitQuery.isEmpty()) {
            emptyList()
        } else {
            state.contacts.filter { contact ->
                contact.phoneNumber.filter { it.isDigit() }.contains(digitQuery) ||
                    toT9Digits(contact.displayName).contains(digitQuery)
            }.take(3)
        }
    }

    val numberFontSize = when {
        state.dialedNumber.length <= 10 -> 34.sp
        state.dialedNumber.length <= 14 -> 28.sp
        else -> 22.sp
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (matchedContacts.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 176.dp)
                    .padding(bottom = 8.dp),
            ) {
                SuggestedContactsList(
                    contacts = matchedContacts,
                    onCall = { onIntent(DialerIntent.QuickCallNumber(it)) },
                    showHeader = false,
                )
            }
        }

        // Number display + Backspace row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(modifier = Modifier.width(44.dp))
            Text(
                text = state.dialedNumber.ifEmpty { " " },
                style = MaterialTheme.typography.displayMedium.copy(fontSize = numberFontSize),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.StartEllipsis,
                modifier = Modifier.weight(1f),
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .combinedClickable(
                        enabled = state.dialedNumber.isNotEmpty(),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onIntent(DialerIntent.BackspacePressed)
                        },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onIntent(DialerIntent.ClearDialedNumber)
                        },
                    ),
            ) {
                if (state.dialedNumber.isNotEmpty()) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_backspace),
                        contentDescription = stringResource(Res.string.cd_backspace),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3x4 wide white pill buttons
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.keypadKeys.chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEach { key ->
                        KeypadPillButton(
                            key = key,
                            onPress = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onIntent(DialerIntent.DigitPressed(key.digit))
                            },
                            onLongPress = {
                                if (key.digit == "0") {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onIntent(DialerIntent.DigitPressed("+"))
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Wide green pill Call button with icon + "Call" label
        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onIntent(DialerIntent.CallPressed)
            },
            enabled = state.dialedNumber.isNotBlank(),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = KeypadCallGreen,
                contentColor = Color.White,
                disabledContainerColor = KeypadCallGreen.copy(alpha = 0.45f),
                disabledContentColor = Color.White.copy(alpha = 0.85f),
            ),
            modifier = Modifier
                .width(136.dp)
                .height(56.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_phone),
                contentDescription = stringResource(Res.string.cd_call),
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.action_call),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KeypadPillButton(
    key: KeypadKey,
    onPress: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
    )

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .height(62.dp)
            .scale(scale)
            .clip(CircleShape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onPress,
                onLongClick = onLongPress,
            ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = key.digit,
                fontSize = 26.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
            )
            when {
                key.digit == "1" -> Icon(
                    painter = painterResource(Res.drawable.ic_voicemail),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                key.letters.isNotEmpty() -> Text(
                    text = key.letters,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun toT9Digits(name: String): String = buildString(name.length) {
    for (ch in name) {
        toT9Char(ch)?.let(::append)
    }
}

private fun toT9Char(ch: Char): Char? = when (ch.uppercaseChar()) {
    in 'A'..'C' -> '2'
    in 'D'..'F' -> '3'
    in 'G'..'I' -> '4'
    in 'J'..'L' -> '5'
    in 'M'..'O' -> '6'
    in 'P'..'S' -> '7'
    in 'T'..'V' -> '8'
    in 'W'..'Z' -> '9'
    in '0'..'9' -> ch
    else -> null
}
