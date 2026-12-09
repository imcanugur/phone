package tr.canugur.phone.feature.recordings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tr.canugur.phone.core.designsystem.ActionPillButton
import tr.canugur.phone.core.designsystem.SectionCard
import tr.canugur.phone.core.designsystem.StatusBadge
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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "Recordings", style = MaterialTheme.typography.headlineSmall)

        SectionCard(
            title = "Shizuku Shell Engine (UID 2000)",
            trailing = { StatusBadge(label = state.shizukuStatus.name) },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActionPillButton(
                    text = "Refresh",
                    onClick = { viewModel.onIntent(RecordingsIntent.RefreshShizuku) },
                    modifier = Modifier.weight(1f),
                )
                if (state.shizukuStatus == ShizukuStatus.PERMISSION_REQUIRED) {
                    ActionPillButton(
                        text = "Authorize",
                        onClick = { viewModel.onIntent(RecordingsIntent.RequestShizukuPermission) },
                        modifier = Modifier.weight(1f),
                    )
                } else if (state.shizukuStatus != ShizukuStatus.BOUND_READY) {
                    ActionPillButton(
                        text = "Bind",
                        onClick = { viewModel.onIntent(RecordingsIntent.BindShizukuService) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.recordings, key = { it.id }) { record ->
                val isPlaying = state.playingRecordId == record.id
                SectionCard(
                    title = record.contactName ?: record.phoneNumber,
                    trailing = { StatusBadge(label = record.syncState.name) },
                ) {
                    Text(
                        text = "${record.direction.name} • ${record.durationSeconds}s • ${record.fileSizeBytes / 1024} KB",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ActionPillButton(
                            text = if (isPlaying) "Stop" else "Play",
                            onClick = { viewModel.onIntent(RecordingsIntent.TogglePlay(record)) },
                            modifier = Modifier.weight(1f),
                        )
                        ActionPillButton(
                            text = "Delete",
                            onClick = { viewModel.onIntent(RecordingsIntent.DeleteRecord(record.id)) },
                            isDestructive = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
