package tr.canugur.phone.feature.dialer.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tr.canugur.phone.core.model.CallDirection
import tr.canugur.phone.feature.dialer.domain.ContactItem
import tr.canugur.phone.feature.dialer.domain.RecentCall
import kotlin.math.abs

private val GooglePhoneAvatarColors = listOf(
    Color(0xFF4285F4),
    Color(0xFF34A853),
    Color(0xFFEA4335),
    Color(0xFFFBBC04),
    Color(0xFF9334E6),
    Color(0xFF00ACC1),
    Color(0xFFF4511E),
)

private val GoogleCallGreen = Color(0xFF1E8E3E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GooglePhoneHomeScreen(
    viewModel: DialerViewModel,
    showContactsTab: Boolean,
    onRequestDefaultDialer: () -> Unit,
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

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Google Phone Search Pill Bar
            GoogleSearchBar(
                query = state.searchQuery,
                onQueryChange = { viewModel.onIntent(DialerIntent.SearchQueryChanged(it)) },
            )

            if (!state.isDefaultDialer) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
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
                            text = "Set Phone as default dialer",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "Set",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (showContactsTab) {
                ContactsList(
                    contacts = filteredContacts,
                    onCall = { viewModel.onIntent(DialerIntent.QuickCallNumber(it)) },
                )
            } else {
                RecentsList(
                    recents = filteredRecents,
                    onCall = { viewModel.onIntent(DialerIntent.QuickCallNumber(it)) },
                )
            }
        }

        // Google Phone Dialpad FAB
        FloatingActionButton(
            onClick = { viewModel.onIntent(DialerIntent.SetDialpadVisible(true)) },
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        ) {
            Text(text = "⋮⋮⋮", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }

    if (state.isDialpadVisible) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.onIntent(DialerIntent.SetDialpadVisible(false)) },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            GoogleDialpadSheetContent(
                state = state,
                onIntent = viewModel::onIntent,
            )
        }
    }
}

@Composable
private fun GoogleSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Search contacts & places") },
        singleLine = true,
        shape = RoundedCornerShape(999.dp),
        leadingIcon = { Text("🔍", fontSize = 16.sp) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                Text(
                    text = "✕",
                    modifier = Modifier
                        .clickable { onQueryChange("") }
                        .padding(8.dp),
                )
            }
        } else {
            null
        },
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun RecentsList(
    recents: List<RecentCall>,
    onCall: (String) -> Unit,
) {
    if (recents.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No recent calls yet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(recents, key = { it.id }) { call ->
            val title = call.contactName ?: call.phoneNumber.ifEmpty { "Unknown" }
            val directionSymbol = when (call.direction) {
                CallDirection.INCOMING -> "↙ Incoming"
                CallDirection.OUTGOING -> "↗ Outgoing"
                CallDirection.MISSED -> "✕ Missed"
            }
            val subtitleColor = if (call.direction == CallDirection.MISSED) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onCall(call.phoneNumber) }
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ContactAvatar(name = title)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$directionSymbol • ${formatDurationShort(call.durationSeconds)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = subtitleColor,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(42.dp)
                        .clickable { onCall(call.phoneNumber) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "📞", fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactsList(
    contacts: List<ContactItem>,
    onCall: (String) -> Unit,
) {
    if (contacts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No contacts found",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(contacts, key = { it.id }) { contact ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onCall(contact.phoneNumber) }
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ContactAvatar(name = contact.displayName)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = contact.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = contact.phoneNumber,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(42.dp)
                        .clickable { onCall(contact.phoneNumber) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "📞", fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun GoogleDialpadSheetContent(
    state: DialerState,
    onIntent: (DialerIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = state.dialedNumber.ifEmpty { " " },
                fontSize = 32.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.StartEllipsis,
                modifier = Modifier.weight(1f),
            )
            if (state.dialedNumber.isNotEmpty()) {
                Text(
                    text = "⌫",
                    fontSize = 24.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onIntent(DialerIntent.BackspacePressed) }
                        .padding(10.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        state.keypadKeys.chunked(3).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                row.forEach { key ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onIntent(DialerIntent.DigitPressed(key.digit)) },
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = key.digit,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            if (key.letters.isNotEmpty()) {
                                Text(
                                    text = key.letters,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onIntent(DialerIntent.CallPressed) },
            enabled = state.dialedNumber.isNotBlank(),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoogleCallGreen,
                contentColor = Color.White,
            ),
            modifier = Modifier
                .width(120.dp)
                .height(60.dp),
        ) {
            Text(text = "📞  Call", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
internal fun ContactAvatar(
    name: String,
    sizeDp: Int = 44,
) {
    val bgColor = remember(name) {
        GooglePhoneAvatarColors[abs(name.hashCode()) % GooglePhoneAvatarColors.size]
    }
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(bgColor.copy(alpha = 0.85f)),
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontSize = (sizeDp * 0.42f).sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun formatDurationShort(seconds: Long): String {
    if (seconds <= 0L) return "0s"
    val mins = seconds / 60
    val secs = seconds % 60
    return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
}
