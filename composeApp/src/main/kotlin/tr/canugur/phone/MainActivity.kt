package tr.canugur.phone

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.telecom.TelecomManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.flow.collectLatest
import org.koin.android.ext.android.get
import tr.canugur.phone.core.designsystem.PhoneTheme
import tr.canugur.phone.core.navigation.AppNavigator
import tr.canugur.phone.core.navigation.AppRoute
import tr.canugur.phone.feature.dialer.ui.DialerEffect
import tr.canugur.phone.feature.dialer.ui.DialerIntent
import tr.canugur.phone.feature.dialer.ui.DialerViewModel
import tr.canugur.phone.feature.dialer.ui.GoogleInCallScreen
import tr.canugur.phone.feature.dialer.ui.GooglePhoneHomeScreen
import tr.canugur.phone.feature.recordings.ui.RecordingsEffect
import tr.canugur.phone.feature.recordings.ui.RecordingsScreen
import tr.canugur.phone.feature.recordings.ui.RecordingsViewModel
import tr.canugur.phone.feature.sync.ui.SyncEffect
import tr.canugur.phone.feature.sync.ui.SyncScreen
import tr.canugur.phone.feature.sync.ui.SyncViewModel

class MainActivity : ComponentActivity() {

    private var onRefreshRequested: (() -> Unit)? = null

    private val defaultDialerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            onRefreshRequested?.invoke()
        }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            onRefreshRequested?.invoke()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val navigator: AppNavigator = get()
        val dialerViewModel: DialerViewModel = get()
        val recordingsViewModel: RecordingsViewModel = get()
        val syncViewModel: SyncViewModel = get()

        onRefreshRequested = {
            dialerViewModel.onIntent(DialerIntent.RefreshAll)
        }

        requestCorePermissions()

        setContent {
            PhoneTheme {
                PhoneAppRoot(
                    navigator = navigator,
                    dialerViewModel = dialerViewModel,
                    recordingsViewModel = recordingsViewModel,
                    syncViewModel = syncViewModel,
                    onRequestDefaultDialer = { requestDefaultDialerRole() },
                )
            }
        }
    }

    private fun requestCorePermissions() {
        val permissions = buildList {
            add(Manifest.permission.CALL_PHONE)
            add(Manifest.permission.READ_PHONE_STATE)
            add(Manifest.permission.READ_CALL_LOG)
            add(Manifest.permission.READ_CONTACTS)
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    private fun requestDefaultDialerRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_DIALER)) {
                defaultDialerLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER))
                return
            }
        }
        @Suppress("DEPRECATION")
        val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
            putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
        }
        defaultDialerLauncher.launch(intent)
    }
}

@Composable
private fun PhoneAppRoot(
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
            isKeypadVisible = dialerState.isInCallKeypadVisible,
            keypadKeys = dialerState.keypadKeys,
            onIntent = dialerViewModel::onIntent,
        )
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == AppRoute.Recents,
                    onClick = { navigator.navigate(AppRoute.Recents) },
                    icon = { Text("🕒") },
                    label = { Text(stringResource(R.string.nav_recents)) },
                )
                NavigationBarItem(
                    selected = currentRoute == AppRoute.Contacts,
                    onClick = { navigator.navigate(AppRoute.Contacts) },
                    icon = { Text("👤") },
                    label = { Text(stringResource(R.string.nav_contacts)) },
                )
                NavigationBarItem(
                    selected = currentRoute == AppRoute.Recordings,
                    onClick = { navigator.navigate(AppRoute.Recordings) },
                    icon = { Text("🎙️") },
                    label = { Text(stringResource(R.string.nav_recordings)) },
                )
                NavigationBarItem(
                    selected = currentRoute == AppRoute.Sync,
                    onClick = { navigator.navigate(AppRoute.Sync) },
                    icon = { Text("☁️") },
                    label = { Text(stringResource(R.string.nav_sync)) },
                )
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (currentRoute) {
            AppRoute.Recents -> GooglePhoneHomeScreen(
                viewModel = dialerViewModel,
                showContactsTab = false,
                onRequestDefaultDialer = onRequestDefaultDialer,
                modifier = contentModifier,
            )
            AppRoute.Contacts -> GooglePhoneHomeScreen(
                viewModel = dialerViewModel,
                showContactsTab = true,
                onRequestDefaultDialer = onRequestDefaultDialer,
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
