package tr.canugur.phone.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.StatusBadge
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.action_set
import tr.canugur.phone.core.designsystem.resources.hyperos_action_autostart
import tr.canugur.phone.core.designsystem.resources.hyperos_action_battery
import tr.canugur.phone.core.designsystem.resources.hyperos_action_live_notif
import tr.canugur.phone.core.designsystem.resources.hyperos_card_subtitle
import tr.canugur.phone.core.designsystem.resources.hyperos_card_title
import tr.canugur.phone.core.designsystem.resources.ic_chevron_right
import tr.canugur.phone.core.designsystem.resources.ic_cloud_sync
import tr.canugur.phone.core.designsystem.resources.ic_graphic_eq
import tr.canugur.phone.core.designsystem.resources.ic_phone
import tr.canugur.phone.core.designsystem.resources.nav_recordings
import tr.canugur.phone.core.designsystem.resources.nav_settings
import tr.canugur.phone.core.designsystem.resources.set_default_dialer_prompt
import tr.canugur.phone.core.designsystem.resources.settings_default_dialer_active
import tr.canugur.phone.core.designsystem.resources.settings_default_dialer_title
import tr.canugur.phone.core.designsystem.resources.settings_recordings_subtitle
import tr.canugur.phone.core.designsystem.resources.settings_sync_subtitle
import tr.canugur.phone.core.designsystem.resources.shizuku_badge_off
import tr.canugur.phone.core.designsystem.resources.shizuku_badge_on
import tr.canugur.phone.core.designsystem.resources.sync_pending_badge
import tr.canugur.phone.core.designsystem.resources.sync_title
import tr.canugur.phone.core.model.ShizukuStatus
import tr.canugur.phone.feature.dialer.ui.DialerIntent
import tr.canugur.phone.feature.dialer.ui.DialerState
import tr.canugur.phone.feature.recordings.ui.RecordingsViewModel
import tr.canugur.phone.feature.sync.ui.SyncViewModel

@Composable
fun SettingsScreen(
    dialerState: DialerState,
    recordingsViewModel: RecordingsViewModel,
    syncViewModel: SyncViewModel,
    onOpenRecordings: () -> Unit,
    onOpenSync: () -> Unit,
    onRequestDefaultDialer: () -> Unit,
    onDialerIntent: (DialerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val recordingsState by recordingsViewModel.state.collectAsState()
    val syncState by syncViewModel.state.collectAsState()
    val isShizukuReady = dialerState.shizukuStatus == ShizukuStatus.BOUND_READY

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        item(key = "settings_title") {
            Text(
                text = stringResource(Res.string.nav_settings),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 6.dp, bottom = 14.dp),
            )
        }

        // 1. Call Recordings & Shizuku Engine
        item(key = "settings_recordings") {
            SettingsRowCard(
                iconRes = Res.drawable.ic_graphic_eq,
                title = stringResource(Res.string.nav_recordings),
                subtitle = stringResource(Res.string.settings_recordings_subtitle),
                badgeText = if (isShizukuReady) {
                    "${stringResource(Res.string.shizuku_badge_on)} • ${recordingsState.recordings.size}"
                } else {
                    stringResource(Res.string.shizuku_badge_off)
                },
                badgeTint = if (isShizukuReady) Color(0xFF1E8E3E) else MaterialTheme.colorScheme.error,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
                onClick = onOpenRecordings,
            )
        }

        // 2. Drive & Calendar Sync
        item(key = "settings_sync") {
            SettingsRowCard(
                iconRes = Res.drawable.ic_cloud_sync,
                title = stringResource(Res.string.sync_title),
                subtitle = stringResource(Res.string.settings_sync_subtitle),
                badgeText = stringResource(Res.string.sync_pending_badge, syncState.pendingRecords.size),
                badgeTint = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(4.dp),
                onClick = onOpenSync,
            )
        }

        // 3. Default Phone App
        item(key = "settings_default_dialer") {
            SettingsRowCard(
                iconRes = Res.drawable.ic_phone,
                title = stringResource(Res.string.settings_default_dialer_title),
                subtitle = stringResource(
                    if (dialerState.isDefaultDialer) {
                        Res.string.settings_default_dialer_active
                    } else {
                        Res.string.set_default_dialer_prompt
                    },
                ),
                badgeText = if (dialerState.isDefaultDialer) "OK" else stringResource(Res.string.action_set),
                badgeTint = if (dialerState.isDefaultDialer) Color(0xFF1E8E3E) else MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                onClick = onRequestDefaultDialer,
            )
        }

        // 4. HyperOS / MIUI Background Protection (Xiaomi devices)
        if (dialerState.isXiaomiDevice) {
            item(key = "settings_hyperos") {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.hyperos_card_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(Res.string.hyperos_card_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(
                                onClick = { onDialerIntent(DialerIntent.OpenHyperOsAutoStart) },
                                label = { Text(stringResource(Res.string.hyperos_action_autostart)) },
                            )
                            AssistChip(
                                onClick = { onDialerIntent(DialerIntent.OpenHyperOsBattery) },
                                label = { Text(stringResource(Res.string.hyperos_action_battery)) },
                            )
                            AssistChip(
                                onClick = { onDialerIntent(DialerIntent.OpenHyperOsNotifications) },
                                label = { Text(stringResource(Res.string.hyperos_action_live_notif)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRowCard(
    iconRes: DrawableResource,
    title: String,
    subtitle: String,
    badgeText: String,
    badgeTint: Color,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(42.dp),
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(10.dp),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadge(
                label = badgeText,
                containerColor = badgeTint.copy(alpha = 0.14f),
                contentColor = badgeTint,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
