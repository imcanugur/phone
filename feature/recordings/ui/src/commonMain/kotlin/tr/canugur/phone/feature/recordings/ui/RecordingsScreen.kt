package tr.canugur.phone.feature.recordings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.ActionPillButton
import tr.canugur.phone.core.designsystem.SectionCard
import tr.canugur.phone.core.designsystem.StatusBadge
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.action_authorize_shizuku
import tr.canugur.phone.core.designsystem.resources.action_bind_shizuku
import tr.canugur.phone.core.designsystem.resources.action_delete
import tr.canugur.phone.core.designsystem.resources.action_play
import tr.canugur.phone.core.designsystem.resources.action_refresh
import tr.canugur.phone.core.designsystem.resources.action_stop
import tr.canugur.phone.core.designsystem.resources.ic_delete
import tr.canugur.phone.core.designsystem.resources.ic_play_arrow
import tr.canugur.phone.core.designsystem.resources.ic_refresh
import tr.canugur.phone.core.designsystem.resources.ic_stop
import tr.canugur.phone.core.designsystem.resources.recordings_title
import tr.canugur.phone.core.designsystem.resources.shizuku_engine_title
import tr.canugur.phone.core.designsystem.resources.shizuku_ready_subtitle
import tr.canugur.phone.core.model.ShizukuStatus

@Composable
fun RecordingsScreen(
    viewModel: RecordingsViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(Res.string.recordings_title),
            style = MaterialTheme.typography.headlineSmall,
        )

        SectionCard(
            title = stringResource(Res.string.shizuku_engine_title),
            trailing = { StatusBadge(label = state.shizukuStatus.name) },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalIconButton(
                    onClick = { viewModel.onIntent(RecordingsIntent.RefreshShizuku) },
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_refresh),
                        contentDescription = stringResource(Res.string.action_refresh),
                        modifier = Modifier.size(20.dp),
                    )
                }
                if (state.shizukuStatus == ShizukuStatus.PERMISSION_REQUIRED) {
                    ActionPillButton(
                        text = stringResource(Res.string.action_authorize_shizuku),
                        onClick = { viewModel.onIntent(RecordingsIntent.RequestShizukuPermission) },
                        modifier = Modifier.weight(1f),
                    )
                } else if (state.shizukuStatus != ShizukuStatus.BOUND_READY) {
                    ActionPillButton(
                        text = stringResource(Res.string.action_bind_shizuku),
                        onClick = { viewModel.onIntent(RecordingsIntent.BindShizukuService) },
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.shizuku_ready_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.recordings, key = { it.id }) { record ->
                val isPlaying = state.playingRecordId == record.id
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledTonalIconButton(
                            onClick = { viewModel.onIntent(RecordingsIntent.TogglePlay(record)) },
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (isPlaying) Res.drawable.ic_stop else Res.drawable.ic_play_arrow,
                                ),
                                contentDescription = stringResource(
                                    if (isPlaying) Res.string.action_stop else Res.string.action_play,
                                ),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = record.contactName ?: record.phoneNumber,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${record.direction.name} • ${record.durationSeconds}s • ${record.fileSizeBytes / 1024} KB",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        StatusBadge(label = record.syncState.name)
                        IconButton(
                            onClick = { viewModel.onIntent(RecordingsIntent.DeleteRecord(record.id)) },
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_delete),
                                contentDescription = stringResource(Res.string.action_delete),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
