package tr.canugur.phone.feature.dialer.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.GooglePhoneSearchBar
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.action_set
import tr.canugur.phone.core.designsystem.resources.cd_open_dialpad
import tr.canugur.phone.core.designsystem.resources.ic_dialpad
import tr.canugur.phone.core.designsystem.resources.set_default_dialer_prompt
import tr.canugur.phone.core.model.ShizukuStatus
import tr.canugur.phone.feature.dialer.ui.components.ContactsList
import tr.canugur.phone.feature.dialer.ui.components.DialpadSheetContent
import tr.canugur.phone.feature.dialer.ui.components.FavoritesGrid
import tr.canugur.phone.feature.dialer.ui.components.RecentsList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GooglePhoneHomeScreen(
    viewModel: DialerViewModel,
    activeTab: DialerTab,
    onRequestDefaultDialer: () -> Unit,
    onOpenSync: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()

    val filteredRecents = remember(state.recentCalls, state.searchQuery) {
        val q = state.searchQuery.trim()
        if (q.isEmpty()) state.recentCalls
        else state.recentCalls.filter {
            it.phoneNumber.contains(q, ignoreCase = true) ||
                (it.contactName?.contains(q, ignoreCase = true) == true)
        }
    }

    val filteredContacts = remember(state.contacts, state.searchQuery) {
        val q = state.searchQuery.trim()
        if (q.isEmpty()) state.contacts
        else state.contacts.filter {
            it.displayName.contains(q, ignoreCase = true) ||
                it.phoneNumber.contains(q, ignoreCase = true)
        }
    }

    val filteredFavorites = remember(filteredContacts) {
        filteredContacts.filter { it.isStarred }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            GooglePhoneSearchBar(
                query = state.searchQuery,
                isShizukuReady = state.shizukuStatus == ShizukuStatus.BOUND_READY,
                onQueryChange = { viewModel.onIntent(DialerIntent.SearchQueryChanged(it)) },
                onShizukuBadgeClick = onOpenSync,
                onVoiceSearchClick = { viewModel.onIntent(DialerIntent.SetDialpadVisible(true)) },
                onMenuClick = onOpenSync,
            )

            if (!state.isDefaultDialer) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRequestDefaultDialer() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(Res.string.set_default_dialer_prompt),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = stringResource(Res.string.action_set),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (activeTab) {
                DialerTab.FAVORITES -> FavoritesGrid(
                    favorites = filteredFavorites,
                    onCall = { viewModel.onIntent(DialerIntent.QuickCallNumber(it)) },
                )
                DialerTab.RECENTS -> RecentsList(
                    recents = filteredRecents,
                    expandedCallId = state.expandedCallId,
                    inlinePlayback = state.inlinePlayback,
                    onRowClick = { viewModel.onIntent(DialerIntent.ToggleExpandCall(it)) },
                    onCall = { viewModel.onIntent(DialerIntent.QuickCallNumber(it)) },
                    onToggleInlinePlay = { viewModel.onIntent(DialerIntent.ToggleInlinePlay(it)) },
                    onSeekInline = { viewModel.onIntent(DialerIntent.SeekInlinePlayback(it)) },
                )
                DialerTab.CONTACTS -> ContactsList(
                    contacts = filteredContacts,
                    onCall = { viewModel.onIntent(DialerIntent.QuickCallNumber(it)) },
                )
            }
        }

        FloatingActionButton(
            onClick = { viewModel.onIntent(DialerIntent.SetDialpadVisible(true)) },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_dialpad),
                contentDescription = stringResource(Res.string.cd_open_dialpad),
                modifier = Modifier.size(26.dp),
            )
        }
    }

    if (state.isDialpadVisible) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.onIntent(DialerIntent.SetDialpadVisible(false)) },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            DialpadSheetContent(
                state = state,
                onIntent = viewModel::onIntent,
            )
        }
    }
}
