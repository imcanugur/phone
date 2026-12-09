package tr.canugur.phone.feature.dialer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

private val AvatarPalette = listOf(
    Color(0xFF4285F4),
    Color(0xFF34A853),
    Color(0xFFEA4335),
    Color(0xFFFBBC04),
    Color(0xFF9334E6),
    Color(0xFF00ACC1),
    Color(0xFFF4511E),
)

@Composable
fun ContactAvatar(
    name: String,
    sizeDp: Int = 44,
    modifier: Modifier = Modifier,
) {
    val bgColor = remember(name) {
        AvatarPalette[abs(name.hashCode()) % AvatarPalette.size]
    }
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(bgColor.copy(alpha = 0.85f)),
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontSize = (sizeDp * 0.42f).sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
