package tr.canugur.phone.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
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
import tr.canugur.phone.core.designsystem.resources.ic_people
import kotlin.math.abs

private val GooglePastelPairs = listOf(
    Color(0xFFD3E3FD) to Color(0xFF041E49),
    Color(0xFFC4EED0) to Color(0xFF072711),
    Color(0xFFF9DEDC) to Color(0xFF410E0B),
    Color(0xFFFEEFC3) to Color(0xFF3F2E00),
    Color(0xFFE8DEF8) to Color(0xFF21005D),
    Color(0xFFC2E7FF) to Color(0xFF001D35),
    Color(0xFFFFDCC1) to Color(0xFF2F1500),
)

/**
 * Deterministic Material 3 pastel tonal circular avatar matching Google Phone.
 */
@Composable
fun GooglePhoneAvatar(
    name: String,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val (bgColor, fgColor) = remember(name) {
        GooglePastelPairs[abs(name.hashCode()) % GooglePastelPairs.size]
    }
    val initialChar = name.trim().firstOrNull { it.isLetter() }?.uppercaseChar()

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
                fontWeight = FontWeight.Medium,
            )
        } else {
            Icon(
                painter = painterResource(Res.drawable.ic_people),
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(size * 0.52f),
            )
        }
    }
}
