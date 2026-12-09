package tr.canugur.phone.feature.dialer.ui.components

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.GooglePhoneAvatar
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.cd_backspace
import tr.canugur.phone.core.designsystem.resources.cd_call
import tr.canugur.phone.core.designsystem.resources.ic_backspace
import tr.canugur.phone.core.designsystem.resources.ic_phone
import tr.canugur.phone.core.designsystem.resources.ic_voicemail
import tr.canugur.phone.feature.dialer.ui.DialerIntent
import tr.canugur.phone.feature.dialer.ui.DialerState
import tr.canugur.phone.feature.dialer.ui.KeypadKey

private val GoogleCallGreen = Color(0xFF1EA446)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialpadSheetContent(
    state: DialerState,
    onIntent: (DialerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val digitQuery = remember(state.dialedNumber) { state.dialedNumber.filter { it.isDigit() } }

    val matchedContacts = remember(digitQuery, state.contacts) {
        if (digitQuery.isEmpty()) emptyList()
        else state.contacts.filter { contact ->
            contact.phoneNumber.filter { it.isDigit() }.contains(digitQuery) ||
                toT9Digits(contact.displayName).contains(digitQuery)
        }.take(3)
    }

    val numberFontSize = when {
        state.dialedNumber.length <= 10 -> 36.sp
        state.dialedNumber.length <= 14 -> 30.sp
        else -> 24.sp
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Scrollable compact T9 suggestion rows with bold highlighted match
        if (matchedContacts.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 148.dp)
                    .padding(bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(matchedContacts, key = { it.id }) { contact ->
                    val highlightColor = MaterialTheme.colorScheme.primary
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .combinedClickable(
                                onClick = { onIntent(DialerIntent.QuickCallNumber(contact.phoneNumber)) },
                            ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GooglePhoneAvatar(name = contact.displayName, size = 36.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = highlightT9Match(contact.displayName, digitQuery, highlightColor),
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = highlightDigitMatch(contact.phoneNumber, digitQuery, highlightColor),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                            Icon(
                                painter = painterResource(Res.drawable.ic_phone),
                                contentDescription = stringResource(Res.string.cd_call),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        // Auto-sizing tabular number input bar + Backspace (tap/long-press)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(modifier = Modifier.width(44.dp))
            Text(
                text = state.dialedNumber.ifEmpty { " " },
                style = MaterialTheme.typography.displayMedium.copy(fontSize = numberFontSize),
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

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        Spacer(modifier = Modifier.height(14.dp))

        // 3x4 spring-animated dialpad matrix
        state.keypadKeys.chunked(3).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                row.forEach { key ->
                    DialpadKeyButton(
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
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Google Phone signature 72x56 rounded-pill Call button (#1EA446)
        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onIntent(DialerIntent.CallPressed)
            },
            enabled = state.dialedNumber.isNotBlank(),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoogleCallGreen,
                contentColor = Color.White,
            ),
            modifier = Modifier
                .width(72.dp)
                .height(56.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_phone),
                contentDescription = stringResource(Res.string.cd_call),
                modifier = Modifier.size(26.dp),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DialpadKeyButton(
    key: KeypadKey,
    onPress: () -> Unit,
    onLongPress: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
    )

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = Modifier
            .size(width = 76.dp, height = 60.dp)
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
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun highlightDigitMatch(number: String, query: String, color: Color): AnnotatedString {
    val idx = number.indexOf(query, ignoreCase = true)
    if (query.isEmpty() || idx < 0) return AnnotatedString(number)
    return buildAnnotatedString {
        append(number.substring(0, idx))
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = color)) {
            append(number.substring(idx, idx + query.length))
        }
        append(number.substring(idx + query.length))
    }
}

private fun highlightT9Match(name: String, query: String, color: Color): AnnotatedString {
    val t9 = toT9Digits(name)
    val idx = t9.indexOf(query)
    if (query.isEmpty() || idx < 0) return AnnotatedString(name)
    return buildAnnotatedString {
        var t9Pos = 0
        for (ch in name) {
            val isMapped = toT9Char(ch) != null
            val inMatch = isMapped && t9Pos in idx until (idx + query.length)
            if (inMatch) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = color)) { append(ch) }
            } else {
                append(ch)
            }
            if (isMapped) t9Pos++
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
