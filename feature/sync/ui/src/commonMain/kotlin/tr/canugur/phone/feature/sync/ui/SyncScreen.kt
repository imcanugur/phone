package tr.canugur.phone.feature.sync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.ActionPillButton
import tr.canugur.phone.core.designsystem.SectionCard
import tr.canugur.phone.core.designsystem.StatusBadge
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.sync_all_pending
import tr.canugur.phone.core.designsystem.resources.sync_calendar_id_label
import tr.canugur.phone.core.designsystem.resources.sync_config_title
import tr.canugur.phone.core.designsystem.resources.sync_in_progress
import tr.canugur.phone.core.designsystem.resources.sync_oauth_token_label
import tr.canugur.phone.core.designsystem.resources.sync_pending_badge
import tr.canugur.phone.core.designsystem.resources.sync_title
import tr.canugur.phone.core.designsystem.resources.sync_upload_attach

@Composable
fun SyncScreen(
    viewModel: SyncViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(Res.string.sync_title),
            style = MaterialTheme.typography.headlineSmall,
        )

        SectionCard(
            title = stringResource(Res.string.sync_config_title),
            trailing = {
                StatusBadge(label = stringResource(Res.string.sync_pending_badge, state.pendingRecords.size))
            },
        ) {
            OutlinedTextField(
                value = state.accessToken,
                onValueChange = { viewModel.onIntent(SyncIntent.AccessTokenChanged(it)) },
                label = { Text(stringResource(Res.string.sync_oauth_token_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.calendarId,
                onValueChange = { viewModel.onIntent(SyncIntent.CalendarIdChanged(it)) },
                label = { Text(stringResource(Res.string.sync_calendar_id_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            ActionPillButton(
                text = stringResource(
                    if (state.isSyncing) Res.string.sync_in_progress else Res.string.sync_all_pending,
                ),
                onClick = { viewModel.onIntent(SyncIntent.SyncAllPending) },
                enabled = !state.isSyncing && state.pendingRecords.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.pendingRecords, key = { it.id }) { record ->
                SectionCard(
                    title = record.contactName ?: record.phoneNumber,
                    trailing = { StatusBadge(label = record.syncState.name) },
                ) {
                    ActionPillButton(
                        text = stringResource(Res.string.sync_upload_attach),
                        onClick = { viewModel.onIntent(SyncIntent.SyncSingle(record.id)) },
                        enabled = !state.isSyncing,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
