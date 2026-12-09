package tr.canugur.phone.core.recorder

import android.os.ParcelFileDescriptor
import android.os.Process
import android.util.Log
import java.io.File
import kotlin.system.exitProcess

/**
 * Shizuku UserService running in shell (UID 2000) process with CAPTURE_AUDIO_OUTPUT privilege.
 */
class RecorderUserService : IRecorderUserService.Stub() {

    private val shellContext by lazy { ShizukuShellContext.createOrNull() }
    private val audioEngine by lazy { AacM4aAudioEngine(captureContext = shellContext) }

    override fun startRecording(
        outputPath: String,
        audioSource: Int,
        sampleRateHz: Int,
        bitRateBps: Int,
    ): Int {
        Log.i(TAG, "RecorderUserService.startRecording uid=${Process.myUid()} source=$audioSource path=$outputPath")
        return try {
            audioEngine.start(
                outputFile = File(outputPath),
                preferredSource = audioSource,
                sampleRateHz = sampleRateHz,
                bitRateBps = bitRateBps,
            )
        } catch (t: Throwable) {
            Log.e(TAG, "RecorderUserService.startRecording failed", t)
            AacM4aAudioEngine.RESULT_AUDIO_RECORD_INIT_FAILED
        }
    }

    override fun pauseRecording() {
        try {
            audioEngine.pause()
        } catch (_: Throwable) {
        }
    }

    override fun resumeRecording() {
        try {
            audioEngine.resume()
        } catch (_: Throwable) {
        }
    }

    override fun stopRecordingAndWait(timeoutMs: Long): Boolean {
        return try {
            audioEngine.stopAndWait(timeoutMs)
        } catch (_: Throwable) {
            false
        }
    }

    override fun isRecording(): Boolean = audioEngine.isRecording

    override fun openFile(outputPath: String): ParcelFileDescriptor? {
        val file = File(outputPath)
        if (!file.exists()) return null
        return try {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        } catch (_: Throwable) {
            null
        }
    }

    override fun deleteFile(outputPath: String): Boolean {
        return try {
            File(outputPath).delete()
        } catch (_: Throwable) {
            false
        }
    }

    override fun destroy() {
        try {
            audioEngine.stopAndWait(3_000L)
        } catch (_: Throwable) {
        }
        exitProcess(0)
    }

    companion object {
        private const val TAG = "PhoneRecorder"
    }
}
