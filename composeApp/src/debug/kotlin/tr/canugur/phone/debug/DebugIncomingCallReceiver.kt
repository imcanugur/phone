package tr.canugur.phone.debug

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log

/**
 * Debug-only BroadcastReceiver triggered from ADB to inject a real Android Telecom incoming call.
 */
class DebugIncomingCallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_TEST_INCOMING_CALL) return
        val telecomManager = context.getSystemService(TelecomManager::class.java) ?: return
        val number = intent.getStringExtra(DebugTelecomConnectionService.EXTRA_NUMBER) ?: "+905551234567"
        val name = intent.getStringExtra(DebugTelecomConnectionService.EXTRA_NAME) ?: "ADB Test Caller"

        val handle = PhoneAccountHandle(
            ComponentName(context, DebugTelecomConnectionService::class.java),
            DEBUG_ACCOUNT_ID,
        )

        val account = PhoneAccount.builder(handle, "Phone Debug Telecom")
            .setCapabilities(PhoneAccount.CAPABILITY_SELF_MANAGED)
            .build()

        try {
            telecomManager.registerPhoneAccount(account)
            val extras = Bundle().apply {
                putParcelable(TelecomManager.EXTRA_INCOMING_CALL_ADDRESS, Uri.fromParts("tel", number, null))
                putString(DebugTelecomConnectionService.EXTRA_NUMBER, number)
                putString(DebugTelecomConnectionService.EXTRA_NAME, name)
            }
            telecomManager.addNewIncomingCall(handle, extras)
            Log.i(TAG, "Injected real Telecom incoming call from $name ($number)")
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to inject Telecom incoming call", t)
        }
    }

    companion object {
        private const val TAG = "DebugIncomingCall"
        private const val DEBUG_ACCOUNT_ID = "debug_telecom_account"
        const val ACTION_TEST_INCOMING_CALL = "tr.canugur.phone.ACTION_TEST_INCOMING_CALL"
    }
}
