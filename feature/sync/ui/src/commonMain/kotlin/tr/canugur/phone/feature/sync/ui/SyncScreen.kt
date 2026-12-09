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
import tr.canugur.phone.core.designsystem.ActionPillButton
import tr.canugur.phone.core.designsystem.SectionCard
import tr.canugur.phone.core.designsystem.StatusBadge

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
        Text(text = "Drive & Calendar Sync", style = MaterialTheme.typography.headlineSmall)

        SectionCard(
            title = "Google API Configuration",
            trailing = { StatusBadge(label = "${state.pendingRecords.size} pending") },
        ) {
            OutlinedTextField(
                value = state.accessToken,
                onValueChange = { viewModel.onIntent(SyncIntent.AccessTokenChanged(it)) },
                label = { Text("OAuth 2.0 Access Token") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.calendarId,
                onValueChange = { viewModel.onIntent(SyncIntent.CalendarIdChanged(it)) },
                label = { Text("Calendar ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            ActionPillButton(
                text = if (state.isSyncing) "Syncing..." else "Sync All Pending",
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
                        text = "Upload & Attach",
                        onClick = { viewModel.onIntent(SyncIntent.SyncSingle(record.id)) },
                        enabled = !state.isSyncing,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
