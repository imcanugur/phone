package tr.canugur.phone.feature.dialer.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.ContactAvatar
import tr.canugur.phone.core.designsystem.DialerSearchBar
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.action_add
import tr.canugur.phone.core.designsystem.resources.action_set
import tr.canugur.phone.core.designsystem.resources.action_show_contacts
import tr.canugur.phone.core.designsystem.resources.call_type_mobile
import tr.canugur.phone.core.designsystem.resources.cd_call
import tr.canugur.phone.core.designsystem.resources.cd_open_dialpad
import tr.canugur.phone.core.designsystem.resources.empty_contacts
import tr.canugur.phone.core.designsystem.resources.empty_recent_calls
import tr.canugur.phone.core.designsystem.resources.filter_all
import tr.canugur.phone.core.designsystem.resources.filter_contacts
import tr.canugur.phone.core.designsystem.resources.filter_missed
import tr.canugur.phone.core.designsystem.resources.filter_recorded
import tr.canugur.phone.core.designsystem.resources.group_older
import tr.canugur.phone.core.designsystem.resources.group_today
import tr.canugur.phone.core.designsystem.resources.group_yesterday
import tr.canugur.phone.core.designsystem.resources.ic_dialpad
import tr.canugur.phone.core.designsystem.resources.ic_expand_less
import tr.canugur.phone.core.designsystem.resources.ic_expand_more
import tr.canugur.phone.core.designsystem.resources.ic_person_add
import tr.canugur.phone.core.designsystem.resources.ic_phone
import tr.canugur.phone.core.designsystem.resources.nav_contacts
import tr.canugur.phone.core.designsystem.resources.nav_favorites
import tr.canugur.phone.core.designsystem.resources.section_suggested
import tr.canugur.phone.core.designsystem.resources.set_default_dialer_prompt
import tr.canugur.phone.core.model.CallDirection
import tr.canugur.phone.feature.dialer.domain.CallDayBucket
import tr.canugur.phone.feature.dialer.domain.ContactItem
import tr.canugur.phone.feature.dialer.ui.components.CallLogCard
import tr.canugur.phone.feature.dialer.ui.components.groupedCardShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialerScreen(
    viewModel: DialerViewModel,
    onRequestDefaultDialer: () -> Unit,
    onOpenContactsTab: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()

    val filteredRecents = remember(state.recentCalls, state.activeFilter) {
        when (state.activeFilter) {
            RecentsFilter.ALL -> state.recentCalls
            RecentsFilter.MISSED -> state.recentCalls.filter { it.direction == CallDirection.MISSED }
            RecentsFilter.CONTACTS -> state.recentCalls.filter { it.contactName != null }
            RecentsFilter.RECORDED -> state.recentCalls.filter { it.recording != null }
        }
    }

    val favorites = remember(state.contacts) {
        state.contacts.filter { it.isStarred }
    }

    val searchContacts = remember(state.contacts, state.searchQuery) {
        val q = state.searchQuery.trim()
        if (q.isEmpty()) state.contacts.take(15)
        else state.contacts.filter {
            it.displayName.contains(q, ignoreCase = true) ||
                it.phoneNumber.contains(q, ignoreCase = true)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            DialerSearchBar(
                query = state.searchQuery,
                isSearchActive = state.isSearchActive,
                onQueryChange = { viewModel.onIntent(DialerIntent.SearchQueryChanged(it)) },
                onSearchActivate = { viewModel.onIntent(DialerIntent.SetSearchActive(true)) },
                onSearchClose = { viewModel.onIntent(DialerIntent.SetSearchActive(false)) },
                onVoiceSearchClick = { viewModel.onIntent(DialerIntent.SetSearchActive(true)) },
            )

            if (state.isSearchActive) {
                Spacer(modifier = Modifier.height(14.dp))
                SuggestedContactsList(
                    contacts = searchContacts,
                    onCall = { viewModel.onIntent(DialerIntent.QuickCallNumber(it)) },
                    modifier = Modifier.weight(1f),
                )
            } else {
                val grouped = remember(filteredRecents) {
                    listOf(CallDayBucket.TODAY, CallDayBucket.YESTERDAY, CallDayBucket.OLDER)
                        .mapNotNull { bucket ->
                            val items = filteredRecents.filter { it.dayBucket == bucket }
                            if (items.isEmpty()) null else bucket to items
                        }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(top = 10.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    item(key = "filter_chips") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 10.dp),
                        ) {
                            val filters = listOf(
                                RecentsFilter.ALL to Res.string.filter_all,
                                RecentsFilter.MISSED to Res.string.filter_missed,
                                RecentsFilter.CONTACTS to Res.string.filter_contacts,
                                RecentsFilter.RECORDED to Res.string.filter_recorded,
                            )
                            items(filters, key = { it.first.name }) { (filter, labelRes) ->
                                val selected = state.activeFilter == filter
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.onIntent(DialerIntent.SelectFilter(filter)) },
                                    label = { Text(stringResource(labelRes)) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = if (selected) {
                                        null
                                    } else {
                                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    ),
                                )
                            }
                        }
                    }

                    if (!state.isDefaultDialer) {
                        item(key = "default_dialer_prompt") {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(onClick = onRequestDefaultDialer),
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
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = stringResource(Res.string.action_set),
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }

                    item(key = "favorites_section") {
                        Column(modifier = Modifier.padding(bottom = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { viewModel.onIntent(DialerIntent.ToggleFavoritesExpanded) }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.nav_favorites),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                    Icon(
                                        painter = painterResource(
                                            if (state.isFavoritesExpanded) Res.drawable.ic_expand_less else Res.drawable.ic_expand_more,
                                        ),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable(onClick = onOpenContactsTab),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.action_show_contacts),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    )
                                }
                            }

                            AnimatedVisibility(visible = state.isFavoritesExpanded) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    contentPadding = PaddingValues(top = 10.dp, bottom = 4.dp, start = 4.dp, end = 4.dp),
                                ) {
                                    items(favorites, key = { it.id }) { contact ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .width(68.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    viewModel.onIntent(DialerIntent.QuickCallNumber(contact.phoneNumber))
                                                }
                                                .padding(vertical = 4.dp),
                                        ) {
                                            ContactAvatar(name = contact.displayName, size = 60.dp)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = contact.displayName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                    item(key = "add_favorite_btn") {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .width(68.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable(onClick = onOpenContactsTab)
                                                .padding(vertical = 4.dp),
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                modifier = Modifier.size(60.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        painter = painterResource(Res.drawable.ic_person_add),
                                                        contentDescription = stringResource(Res.string.action_add),
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(24.dp),
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = stringResource(Res.string.action_add),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (grouped.isEmpty()) {
                        item(key = "empty_recents") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(Res.string.empty_recent_calls),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        grouped.forEach { (bucket, calls) ->
                            item(key = "header_${bucket.name}") {
                                Text(
                                    text = stringResource(
                                        when (bucket) {
                                            CallDayBucket.TODAY -> Res.string.group_today
                                            CallDayBucket.YESTERDAY -> Res.string.group_yesterday
                                            CallDayBucket.OLDER -> Res.string.group_older
                                        },
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(start = 6.dp, top = 8.dp, bottom = 8.dp),
                                )
                            }

                            itemsIndexed(calls, key = { _, call -> call.id }) { index, call ->
                                CallLogCard(
                                    call = call,
                                    index = index,
                                    totalCount = calls.size,
                                    isExpanded = state.expandedCallId == call.id,
                                    inlinePlayback = state.inlinePlayback,
                                    onRowClick = { viewModel.onIntent(DialerIntent.ToggleExpandCall(call.id)) },
                                    onCall = { viewModel.onIntent(DialerIntent.QuickCallNumber(call.phoneNumber)) },
                                    onToggleInlinePlay = { viewModel.onIntent(DialerIntent.ToggleInlinePlay(it)) },
                                    onSeekInline = { viewModel.onIntent(DialerIntent.SeekInlinePlayback(it)) },
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!state.isSearchActive) {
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
    }

    if (state.isDialpadVisible) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.onIntent(DialerIntent.SetDialpadVisible(false)) },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            KeypadDeckContent(
                state = state,
                onIntent = viewModel::onIntent,
            )
        }
    }
}

@Composable
fun ContactsTabScreen(
    viewModel: DialerViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()
    val filteredContacts = remember(state.contacts, state.searchQuery) {
        val q = state.searchQuery.trim()
        if (q.isEmpty()) state.contacts
        else state.contacts.filter {
            it.displayName.contains(q, ignoreCase = true) ||
                it.phoneNumber.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        DialerSearchBar(
            query = state.searchQuery,
            isSearchActive = state.isSearchActive,
            onQueryChange = { viewModel.onIntent(DialerIntent.SearchQueryChanged(it)) },
            onSearchActivate = { viewModel.onIntent(DialerIntent.SetSearchActive(true)) },
            onSearchClose = { viewModel.onIntent(DialerIntent.SetSearchActive(false)) },
            onVoiceSearchClick = { viewModel.onIntent(DialerIntent.SetSearchActive(true)) },
        )

        Spacer(modifier = Modifier.height(14.dp))

        SuggestedContactsList(
            contacts = filteredContacts,
            onCall = { viewModel.onIntent(DialerIntent.QuickCallNumber(it)) },
            headerTitle = stringResource(Res.string.nav_contacts),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
internal fun SuggestedContactsList(
    contacts: List<ContactItem>,
    onCall: (String) -> Unit,
    modifier: Modifier = Modifier,
    showHeader: Boolean = true,
    headerTitle: String? = null,
) {
    if (contacts.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.empty_contacts),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    val title = headerTitle ?: stringResource(Res.string.section_suggested)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (showHeader) {
            item(key = "suggested_header") {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
                )
            }
        }
        itemsIndexed(contacts, key = { _, c -> c.id }) { index, contact ->
            val shape = groupedCardShape(index = index, totalCount = contacts.size)
            Surface(
                shape = shape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .clickable { onCall(contact.phoneNumber) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ContactAvatar(name = contact.displayName, size = 44.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = contact.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${stringResource(Res.string.call_type_mobile)} ${contact.phoneNumber}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    IconButton(onClick = { onCall(contact.phoneNumber) }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_phone),
                            contentDescription = stringResource(Res.string.cd_call),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}
