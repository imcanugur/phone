package tr.canugur.phone.feature.dialer.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import tr.canugur.phone.core.model.AppError
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.feature.dialer.domain.OemCompatibilityPort

/**
 * Xiaomi HyperOS / MIUI background survival & Live Notification compatibility helper.
 */
class OemCompatibilityHelper(
    private val context: Context,
) : OemCompatibilityPort {

    override fun isXiaomiOrHyperOs(): Boolean {
        val manufacturer = Build.MANUFACTURER.orEmpty()
        val brand = Build.BRAND.orEmpty()
        return manufacturer.equals("Xiaomi", ignoreCase = true) ||
            manufacturer.equals("Redmi", ignoreCase = true) ||
            manufacturer.equals("POCO", ignoreCase = true) ||
            brand.equals("Xiaomi", ignoreCase = true) ||
            brand.equals("Redmi", ignoreCase = true) ||
            brand.equals("POCO", ignoreCase = true)
    }

    override fun openAutoStartSettings(): AppResult<Unit> {
        val miuiIntent = Intent().apply {
            component = ComponentName(
                "com.miui.securitycenter",
                "com.miui.permcenter.autostart.AutoStartManagementActivity",
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchWithAppDetailsFallback(miuiIntent)
    }

    override fun openBatteryOptimizationSettings(): AppResult<Unit> {
        val batteryIntent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchWithAppDetailsFallback(batteryIntent)
    }

    override fun openNotificationSettings(): AppResult<Unit> {
        val notifIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchWithAppDetailsFallback(notifIntent)
    }

    private fun launchWithAppDetailsFallback(primaryIntent: Intent): AppResult<Unit> {
        return try {
            context.startActivity(primaryIntent)
            AppResult.Success(Unit)
        } catch (_: Throwable) {
            try {
                val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                AppResult.Success(Unit)
            } catch (t: Throwable) {
                AppResult.Error(AppError.Unknown(t.message ?: "Unable to open system settings"))
            }
        }
    }
}
