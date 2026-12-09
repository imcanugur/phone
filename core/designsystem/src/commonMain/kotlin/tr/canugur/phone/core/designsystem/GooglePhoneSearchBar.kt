package tr.canugur.phone.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.cd_clear
import tr.canugur.phone.core.designsystem.resources.cd_more_options
import tr.canugur.phone.core.designsystem.resources.cd_search
import tr.canugur.phone.core.designsystem.resources.cd_voice_search
import tr.canugur.phone.core.designsystem.resources.ic_close
import tr.canugur.phone.core.designsystem.resources.ic_mic
import tr.canugur.phone.core.designsystem.resources.ic_more_vert
import tr.canugur.phone.core.designsystem.resources.ic_search
import tr.canugur.phone.core.designsystem.resources.search_contacts_hint
import tr.canugur.phone.core.designsystem.resources.shizuku_badge_off
import tr.canugur.phone.core.designsystem.resources.shizuku_badge_on

/**
 * Exact Google Phone top pill search bar (CircleShape, 52dp, surfaceContainerHigh):
 * - Left: Search icon
 * - Center: Placeholder / query input
 * - Right: Shizuku status pill badge + Voice search mic + 3-dot overflow menu
 */
@Composable
fun GooglePhoneSearchBar(
    query: String,
    isShizukuReady: Boolean,
    onQueryChange: (String) -> Unit,
    onShizukuBadgeClick: () -> Unit,
    onVoiceSearchClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val badgeColor = if (isShizukuReady) Color(0xFF1EA446) else MaterialTheme.colorScheme.error

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 2.dp,
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_search),
                contentDescription = stringResource(Res.string.cd_search),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.search_contacts_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_close),
                        contentDescription = stringResource(Res.string.cd_clear),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = badgeColor.copy(alpha = 0.16f),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onShizukuBadgeClick),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(badgeColor),
                        )
                        Text(
                            text = stringResource(
                                if (isShizukuReady) Res.string.shizuku_badge_on else Res.string.shizuku_badge_off,
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = badgeColor,
                        )
                    }
                }

                IconButton(
                    onClick = onVoiceSearchClick,
                    modifier = Modifier.size(38.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_mic),
                        contentDescription = stringResource(Res.string.cd_voice_search),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }

                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.size(38.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_more_vert),
                        contentDescription = stringResource(Res.string.cd_more_options),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
