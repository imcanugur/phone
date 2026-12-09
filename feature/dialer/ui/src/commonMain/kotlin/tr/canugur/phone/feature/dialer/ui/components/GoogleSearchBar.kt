package tr.canugur.phone.feature.dialer.ui.components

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
import tr.canugur.phone.core.designsystem.resources.cd_cloud_sync
import tr.canugur.phone.core.designsystem.resources.cd_search
import tr.canugur.phone.core.designsystem.resources.ic_close
import tr.canugur.phone.core.designsystem.resources.ic_cloud_sync
import tr.canugur.phone.core.designsystem.resources.ic_search
import tr.canugur.phone.core.designsystem.resources.search_contacts_hint
import tr.canugur.phone.core.designsystem.resources.shizuku_badge_off
import tr.canugur.phone.core.designsystem.resources.shizuku_badge_on
import tr.canugur.phone.core.model.ShizukuStatus

@Composable
fun GoogleSearchBar(
    query: String,
    shizukuStatus: ShizukuStatus,
    onQueryChange: (String) -> Unit,
    onOpenSync: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shizukuReady = shizukuStatus == ShizukuStatus.BOUND_READY
    val statusDotColor = if (shizukuReady) Color(0xFF34A853) else Color(0xFFEA4335)

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 3.dp,
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                    color = statusDotColor.copy(alpha = 0.16f),
                    modifier = Modifier.clickable { onOpenSync() },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusDotColor),
                        )
                        Text(
                            text = stringResource(
                                if (shizukuReady) Res.string.shizuku_badge_on else Res.string.shizuku_badge_off,
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = statusDotColor,
                        )
                    }
                }

                IconButton(onClick = onOpenSync) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_cloud_sync),
                        contentDescription = stringResource(Res.string.cd_cloud_sync),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}
