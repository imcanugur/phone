package tr.canugur.phone.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.cd_back
import tr.canugur.phone.core.designsystem.resources.ic_arrow_back
import tr.canugur.phone.core.designsystem.resources.ic_people
import tr.canugur.phone.core.designsystem.resources.ic_phone
import tr.canugur.phone.core.designsystem.resources.ic_settings
import tr.canugur.phone.core.designsystem.resources.nav_calls
import tr.canugur.phone.core.designsystem.resources.nav_contacts
import tr.canugur.phone.core.designsystem.resources.nav_settings
import tr.canugur.phone.core.navigation.AppNavigator
import tr.canugur.phone.core.navigation.AppRoute
import tr.canugur.phone.feature.dialer.ui.ContactsTabScreen
import tr.canugur.phone.feature.dialer.ui.DialerEffect
import tr.canugur.phone.feature.dialer.ui.DialerScreen
import tr.canugur.phone.feature.dialer.ui.DialerViewModel
import tr.canugur.phone.feature.dialer.ui.InCallScreen
import tr.canugur.phone.feature.recordings.ui.RecordingsEffect
import tr.canugur.phone.feature.recordings.ui.RecordingsScreen
import tr.canugur.phone.feature.recordings.ui.RecordingsViewModel
import tr.canugur.phone.feature.sync.ui.SyncEffect
import tr.canugur.phone.feature.sync.ui.SyncScreen
import tr.canugur.phone.feature.sync.ui.SyncViewModel

@Composable
fun PhoneAppRoot(
    navigator: AppNavigator,
    dialerViewModel: DialerViewModel,
    recordingsViewModel: RecordingsViewModel,
    syncViewModel: SyncViewModel,
    onRequestDefaultDialer: () -> Unit,
) {
    val currentRoute by navigator.currentRoute.collectAsState()
    val dialerState by dialerViewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(Unit) {
        onDispose {
            dialerViewModel.onCleared()
            recordingsViewModel.onCleared()
            syncViewModel.onCleared()
        }
    }

    LaunchedEffect(dialerViewModel) {
        dialerViewModel.effect.collectLatest { effect ->
            if (effect is DialerEffect.ShowMessage) {
                snackbarHostState.showSnackbar(effect.message)
            }
        }
    }
    LaunchedEffect(recordingsViewModel) {
        recordingsViewModel.effect.collectLatest { effect ->
            if (effect is RecordingsEffect.ShowMessage) {
                snackbarHostState.showSnackbar(effect.message)
            }
        }
    }
    LaunchedEffect(syncViewModel) {
        syncViewModel.effect.collectLatest { effect ->
            if (effect is SyncEffect.ShowMessage) {
                snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    val activeCall = dialerState.activeCall
    if (activeCall != null) {
        InCallScreen(
            call = activeCall,
            shizukuStatus = dialerState.shizukuStatus,
            isKeypadVisible = dialerState.isInCallKeypadVisible,
            keypadKeys = dialerState.keypadKeys,
            onIntent = dialerViewModel::onIntent,
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            val navColors = NavigationBarItemDefaults.colors(
                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 0.dp,
            ) {
                NavigationBarItem(
                    selected = currentRoute == AppRoute.Calls,
                    onClick = { navigator.navigate(AppRoute.Calls) },
                    colors = navColors,
                    icon = {
                        Icon(
                            painter = painterResource(Res.drawable.ic_phone),
                            contentDescription = stringResource(Res.string.nav_calls),
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = { Text(stringResource(Res.string.nav_calls)) },
                )
                NavigationBarItem(
                    selected = currentRoute == AppRoute.Contacts,
                    onClick = { navigator.navigate(AppRoute.Contacts) },
                    colors = navColors,
                    icon = {
                        Icon(
                            painter = painterResource(Res.drawable.ic_people),
                            contentDescription = stringResource(Res.string.nav_contacts),
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = { Text(stringResource(Res.string.nav_contacts)) },
                )
                NavigationBarItem(
                    selected = currentRoute == AppRoute.Settings ||
                        currentRoute == AppRoute.Recordings ||
                        currentRoute == AppRoute.Sync,
                    onClick = { navigator.navigate(AppRoute.Settings) },
                    colors = navColors,
                    icon = {
                        Icon(
                            painter = painterResource(Res.drawable.ic_settings),
                            contentDescription = stringResource(Res.string.nav_settings),
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = { Text(stringResource(Res.string.nav_settings)) },
                )
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (currentRoute) {
            AppRoute.Calls -> DialerScreen(
                viewModel = dialerViewModel,
                onRequestDefaultDialer = onRequestDefaultDialer,
                onOpenContactsTab = { navigator.navigate(AppRoute.Contacts) },
                modifier = contentModifier,
            )
            AppRoute.Contacts -> ContactsTabScreen(
                viewModel = dialerViewModel,
                modifier = contentModifier,
            )
            AppRoute.Settings -> SettingsScreen(
                dialerState = dialerState,
                recordingsViewModel = recordingsViewModel,
                syncViewModel = syncViewModel,
                onOpenRecordings = { navigator.navigate(AppRoute.Recordings) },
                onOpenSync = { navigator.navigate(AppRoute.Sync) },
                onRequestDefaultDialer = onRequestDefaultDialer,
                onDialerIntent = dialerViewModel::onIntent,
                modifier = contentModifier,
            )
            AppRoute.Recordings -> Column(modifier = contentModifier.fillMaxSize()) {
                SettingsSubpageBackBar(onBack = { navigator.navigate(AppRoute.Settings) })
                RecordingsScreen(
                    viewModel = recordingsViewModel,
                    modifier = Modifier.weight(1f),
                )
            }
            AppRoute.Sync -> Column(modifier = contentModifier.fillMaxSize()) {
                SettingsSubpageBackBar(onBack = { navigator.navigate(AppRoute.Settings) })
                SyncScreen(
                    viewModel = syncViewModel,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SettingsSubpageBackBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(Res.drawable.ic_arrow_back),
                contentDescription = stringResource(Res.string.cd_back),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = stringResource(Res.string.nav_settings),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
