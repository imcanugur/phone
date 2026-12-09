package tr.canugur.phone.core.recorder

import android.annotation.SuppressLint
import android.content.AttributionSource
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.Looper
import android.os.Process
import android.util.Log

/**
 * ContextWrapper for Shizuku UserService (UID 2000 / com.android.shell).
 * Required on Android 12+ (API 31+) so AudioRecord.Builder.setContext(...) attributes
 * audio capture to UID 2000 (CAPTURE_AUDIO_OUTPUT) instead of being silenced by AudioFlinger.
 */
internal class ShizukuShellContext(base: Context) : ContextWrapper(base) {

    override fun getPackageName(): String = SHELL_PACKAGE

    override fun getOpPackageName(): String = SHELL_PACKAGE

    override fun getApplicationContext(): Context = this

    override fun getAttributionSource(): AttributionSource {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AttributionSource.Builder(Process.myUid())
                .setPackageName(SHELL_PACKAGE)
                .build()
        } else {
            super.getAttributionSource()
        }
    }

    companion object {
        private const val TAG = "ShizukuShellContext"
        private const val SHELL_PACKAGE = "com.android.shell"

        @SuppressLint("PrivateApi")
        fun createOrNull(): Context? {
            return try {
                if (Looper.myLooper() == null) {
                    Looper.prepare()
                }
                val activityThreadClass = Class.forName("android.app.ActivityThread")
                val systemMain = activityThreadClass.getMethod("systemMain").invoke(null)
                val systemContext = activityThreadClass
                    .getMethod("getSystemContext")
                    .invoke(systemMain) as? Context
                if (systemContext != null) {
                    ShizukuShellContext(systemContext)
                } else {
                    null
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to obtain system Context for shell UID ${Process.myUid()}", t)
                null
            }
        }
    }
}
