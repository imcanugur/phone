package tr.canugur.phone.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.ic_graphic_eq
import tr.canugur.phone.core.designsystem.resources.ic_people
import tr.canugur.phone.core.designsystem.resources.ic_schedule
import tr.canugur.phone.core.designsystem.resources.ic_star
import tr.canugur.phone.core.designsystem.resources.nav_contacts
import tr.canugur.phone.core.designsystem.resources.nav_favorites
import tr.canugur.phone.core.designsystem.resources.nav_recents
import tr.canugur.phone.core.designsystem.resources.nav_recordings
import tr.canugur.phone.core.navigation.AppNavigator
import tr.canugur.phone.core.navigation.AppRoute
import tr.canugur.phone.feature.dialer.ui.DialerEffect
import tr.canugur.phone.feature.dialer.ui.DialerTab
import tr.canugur.phone.feature.dialer.ui.DialerViewModel
import tr.canugur.phone.feature.dialer.ui.GoogleInCallScreen
import tr.canugur.phone.feature.dialer.ui.GooglePhoneHomeScreen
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
        GoogleInCallScreen(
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
            )
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 3.dp,
            ) {
                NavigationBarItem(
                    selected = currentRoute == AppRoute.Favorites,
                    onClick = { navigator.navigate(AppRoute.Favorites) },
                    colors = navColors,
                    icon = {
                        Icon(
                            painter = painterResource(Res.drawable.ic_star),
                            contentDescription = stringResource(Res.string.nav_favorites),
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = { Text(stringResource(Res.string.nav_favorites)) },
                )
                NavigationBarItem(
                    selected = currentRoute == AppRoute.Recents,
                    onClick = { navigator.navigate(AppRoute.Recents) },
                    colors = navColors,
                    icon = {
                        Icon(
                            painter = painterResource(Res.drawable.ic_schedule),
                            contentDescription = stringResource(Res.string.nav_recents),
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = { Text(stringResource(Res.string.nav_recents)) },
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
                    selected = currentRoute == AppRoute.Recordings || currentRoute == AppRoute.Sync,
                    onClick = { navigator.navigate(AppRoute.Recordings) },
                    colors = navColors,
                    icon = {
                        Icon(
                            painter = painterResource(Res.drawable.ic_graphic_eq),
                            contentDescription = stringResource(Res.string.nav_recordings),
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = { Text(stringResource(Res.string.nav_recordings)) },
                )
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (currentRoute) {
            AppRoute.Favorites -> GooglePhoneHomeScreen(
                viewModel = dialerViewModel,
                activeTab = DialerTab.FAVORITES,
                onRequestDefaultDialer = onRequestDefaultDialer,
                onOpenSync = { navigator.navigate(AppRoute.Sync) },
                modifier = contentModifier,
            )
            AppRoute.Recents -> GooglePhoneHomeScreen(
                viewModel = dialerViewModel,
                activeTab = DialerTab.RECENTS,
                onRequestDefaultDialer = onRequestDefaultDialer,
                onOpenSync = { navigator.navigate(AppRoute.Sync) },
                modifier = contentModifier,
            )
            AppRoute.Contacts -> GooglePhoneHomeScreen(
                viewModel = dialerViewModel,
                activeTab = DialerTab.CONTACTS,
                onRequestDefaultDialer = onRequestDefaultDialer,
                onOpenSync = { navigator.navigate(AppRoute.Sync) },
                modifier = contentModifier,
            )
            AppRoute.Recordings -> RecordingsScreen(
                viewModel = recordingsViewModel,
                modifier = contentModifier,
            )
            AppRoute.Sync -> SyncScreen(
                viewModel = syncViewModel,
                modifier = contentModifier,
            )
        }
    }
}
