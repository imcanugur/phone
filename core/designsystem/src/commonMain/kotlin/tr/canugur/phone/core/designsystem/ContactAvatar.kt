package tr.canugur.phone.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.ic_person
import kotlin.math.abs

private val AvatarPastelPairs = listOf(
    Color(0xFF92E39B) to Color(0xFF073B12),
    Color(0xFFD9B8FF) to Color(0xFF2B0A59),
    Color(0xFFF7A6C4) to Color(0xFF4E0A24),
    Color(0xFF7ED7F2) to Color(0xFF003547),
    Color(0xFFF6C84C) to Color(0xFF3E2B00),
    Color(0xFFA8C7FA) to Color(0xFF041E49),
    Color(0xFFFFBCA4) to Color(0xFF4A1700),
)

@Composable
fun ContactAvatar(
    name: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val initialChar = remember(name) {
        name.trim().firstOrNull { it.isLetter() }?.uppercaseChar()
    }
    val (bgColor, fgColor) = if (initialChar != null) {
        remember(name) {
            AvatarPastelPairs[abs(name.hashCode()) % AvatarPastelPairs.size]
        }
    } else {
        MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
    ) {
        if (initialChar != null) {
            Text(
                text = initialChar.toString(),
                color = fgColor,
                fontSize = (size.value * 0.44f).sp,
                fontWeight = FontWeight.Normal,
            )
        } else {
            Icon(
                painter = painterResource(Res.drawable.ic_person),
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(size * 0.56f),
            )
        }
    }
}
