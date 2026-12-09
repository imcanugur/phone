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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import org.koin.android.ext.android.get
import tr.canugur.phone.core.designsystem.PhoneTheme
import tr.canugur.phone.core.navigation.AppNavigator
import tr.canugur.phone.feature.dialer.ui.DialerIntent
import tr.canugur.phone.feature.dialer.ui.DialerViewModel
import tr.canugur.phone.feature.recordings.ui.RecordingsViewModel
import tr.canugur.phone.feature.sync.ui.SyncViewModel
import tr.canugur.phone.ui.PhoneAppRoot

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
            val darkTheme = isSystemInDarkTheme()
            val dynamicColors = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (darkTheme) dynamicDarkColorScheme(this) else dynamicLightColorScheme(this)
            } else {
                null
            }
            PhoneTheme(
                darkTheme = darkTheme,
                dynamicColorScheme = dynamicColors,
            ) {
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
