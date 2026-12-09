package tr.canugur.phone.core.recorder

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.util.Log
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.dsl.module
import rikka.shizuku.Shizuku
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.model.AppError
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.RecorderState
import tr.canugur.phone.core.model.ShizukuStatus
import java.io.File
import java.io.FileOutputStream

class ShizukuCallRecorderAdapter(
    private val context: Context,
    private val dispatchers: DispatcherProvider,
) : CallRecorderPort {

    private val _recorderState = MutableStateFlow<RecorderState>(RecorderState.Idle)
    override val recorderState: StateFlow<RecorderState> = _recorderState.asStateFlow()

    private val _shizukuStatus = MutableStateFlow(ShizukuStatus.NOT_RUNNING)
    override val shizukuStatus: StateFlow<ShizukuStatus> = _shizukuStatus.asStateFlow()

    private val localFallbackEngine = AacM4aAudioEngine(captureContext = context.applicationContext)

    @Volatile
    private var remoteService: IRecorderUserService? = null

    @Volatile
    private var remoteBinder: IBinder? = null

    @Volatile
    private var pendingBindDeferred: CompletableDeferred<IRecorderUserService?>? = null

    @Volatile
    private var activeRecordingPath: String? = null

    @Volatile
    private var activeStartedAtMs: Long = 0L

    @Volatile
    private var usingRemoteService: Boolean = false

    private val deathRecipient = IBinder.DeathRecipient {
        remoteService = null
        remoteBinder = null
        _shizukuStatus.value = ShizukuStatus.BINDER_DEAD
        if (usingRemoteService) {
            _recorderState.value = RecorderState.Failed(AppError.BinderDisconnected())
        }
    }

    private val userServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            if (service != null && service.pingBinder()) {
                try {
                    service.linkToDeath(deathRecipient, 0)
                } catch (_: Throwable) {
                }
                val proxy = IRecorderUserService.Stub.asInterface(service)
                remoteBinder = service
                remoteService = proxy
                _shizukuStatus.value = ShizukuStatus.BOUND_READY
                pendingBindDeferred?.complete(proxy)
                Log.i(TAG, "Shizuku RecorderUserService connected!")
            } else {
                remoteBinder = null
                remoteService = null
                _shizukuStatus.value = ShizukuStatus.BINDER_DEAD
                pendingBindDeferred?.complete(null)
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            remoteBinder = null
            remoteService = null
            _shizukuStatus.value = ShizukuStatus.BINDER_DEAD
            pendingBindDeferred?.complete(null)
            Log.w(TAG, "Shizuku RecorderUserService disconnected")
        }
    }

    init {
        try {
            Shizuku.addBinderReceivedListenerSticky {
                updateShizukuStatusSnapshot()
            }
            Shizuku.addBinderDeadListener {
                remoteBinder = null
                remoteService = null
                _shizukuStatus.value = ShizukuStatus.BINDER_DEAD
            }
            Shizuku.addRequestPermissionResultListener { requestCode, grantResult ->
                if (requestCode == SHIZUKU_PERMISSION_REQUEST_CODE) {
                    if (grantResult == PackageManager.PERMISSION_GRANTED) {
                        bindInternal()
                    } else {
                        _shizukuStatus.value = ShizukuStatus.PERMISSION_REQUIRED
                    }
                }
            }
        } catch (_: Throwable) {
        }
        updateShizukuStatusSnapshot()
    }

    override suspend fun refreshShizukuStatus(): ShizukuStatus = withContext(dispatchers.io) {
        updateShizukuStatusSnapshot()
    }

    override suspend fun requestShizukuPermission(): AppResult<Unit> = withContext(dispatchers.main) {
        try {
            if (!Shizuku.pingBinder()) {
                _shizukuStatus.value = ShizukuStatus.NOT_RUNNING
                return@withContext AppResult.Error(AppError.ShizukuUnavailable())
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                bindInternal()
                return@withContext AppResult.Success(Unit)
            }
            Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST_CODE)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(AppError.ShizukuUnavailable(t.message ?: "Shizuku permission request failed"))
        }
    }

    override suspend fun bindShizukuService(): AppResult<Unit> = withContext(dispatchers.io) {
        bindInternal()
    }

    override suspend fun startRecording(config: RecordingConfig): AppResult<String> = withContext(dispatchers.io) {
        val recordingsDir = File(context.getExternalFilesDir(null) ?: context.filesDir, "recordings").apply {
            mkdirs()
        }
        val targetFile = File(recordingsDir, config.fileName)
        val nowMs = System.currentTimeMillis()

        val activeRemote = getOrAwaitRemoteService()
        if (activeRemote != null) {
            val remotePath = "/data/local/tmp/phone_rec_${nowMs}_${config.fileName}"
            Log.i(TAG, "Starting recording via Shizuku UID 2000 -> $remotePath")
            val resultSource = try {
                activeRemote.startRecording(
                    outputPath = remotePath,
                    audioSource = config.preferredAudioSource,
                    sampleRateHz = config.sampleRateHz,
                    bitRateBps = config.bitRateBps,
                )
            } catch (t: Throwable) {
                Log.e(TAG, "Remote startRecording threw exception", t)
                AacM4aAudioEngine.RESULT_AUDIO_RECORD_INIT_FAILED
            }

            if (resultSource >= 0) {
                activeRecordingPath = remotePath
                activeStartedAtMs = nowMs
                usingRemoteService = true
                _recorderState.value = RecorderState.Recording(
                    filePath = targetFile.absolutePath,
                    audioSource = resultSource,
                    startedAtEpochMs = nowMs,
                )
                return@withContext AppResult.Success(targetFile.absolutePath)
            }
        }

        Log.w(TAG, "Shizuku unavailable (status=${_shizukuStatus.value}); falling back to local AudioRecord")
        val fallbackSource = localFallbackEngine.start(
            outputFile = targetFile,
            preferredSource = RecordingConfig.AUDIO_SOURCE_VOICE_COMMUNICATION,
            sampleRateHz = config.sampleRateHz,
            bitRateBps = config.bitRateBps,
        )
        if (fallbackSource < 0) {
            val error = AppError.AudioCaptureFailed(
                audioSource = config.preferredAudioSource,
                message = "Unable to initialize AudioRecord (code=$fallbackSource)",
            )
            _recorderState.value = RecorderState.Failed(error)
            return@withContext AppResult.Error(error)
        }

        activeRecordingPath = targetFile.absolutePath
        activeStartedAtMs = nowMs
        usingRemoteService = false
        _recorderState.value = RecorderState.Recording(
            filePath = targetFile.absolutePath,
            audioSource = fallbackSource,
            startedAtEpochMs = nowMs,
        )
        AppResult.Success(targetFile.absolutePath)
    }

    override suspend fun pauseRecording(): AppResult<Unit> = withContext(dispatchers.io) {
        try {
            if (usingRemoteService) {
                getAliveRemoteService()?.pauseRecording()
            } else {
                localFallbackEngine.pause()
            }
            val current = _recorderState.value
            if (current is RecorderState.Recording) {
                _recorderState.value = current.copy(isPaused = true)
            }
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(AppError.BinderDisconnected(t.message ?: "Pause failed"))
        }
    }

    override suspend fun resumeRecording(): AppResult<Unit> = withContext(dispatchers.io) {
        try {
            if (usingRemoteService) {
                getAliveRemoteService()?.resumeRecording()
            } else {
                localFallbackEngine.resume()
            }
            val current = _recorderState.value
            if (current is RecorderState.Recording) {
                _recorderState.value = current.copy(isPaused = false)
            }
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(AppError.BinderDisconnected(t.message ?: "Resume failed"))
        }
    }

    override suspend fun stopRecording(timeoutMs: Long): AppResult<RecordingArtifact> = withContext(dispatchers.io) {
        val currentState = _recorderState.value
        val outputPath = (currentState as? RecorderState.Recording)?.filePath
            ?: return@withContext AppResult.Error(AppError.NotFound("No active recording"))
        val durationSec = ((System.currentTimeMillis() - activeStartedAtMs) / 1_000L).coerceAtLeast(1L)

        try {
            if (usingRemoteService) {
                val remote = getAliveRemoteService()
                val remotePath = activeRecordingPath
                remote?.stopRecordingAndWait(timeoutMs)
                if (remote != null && remotePath != null) {
                    remote.openFile(remotePath)?.use { pfd ->
                        FileOutputStream(File(outputPath)).use { out ->
                            ParcelFileDescriptor.AutoCloseInputStream(pfd).use { input ->
                                input.copyTo(out)
                            }
                        }
                    }
                    try {
                        remote.deleteFile(remotePath)
                    } catch (_: Throwable) {
                    }
                }
            } else {
                localFallbackEngine.stopAndWait(timeoutMs)
            }
            _recorderState.value = RecorderState.Idle
            val finalFile = File(outputPath)
            Log.i(TAG, "Recording finalized: ${finalFile.absolutePath} (${finalFile.length()} bytes)")
            AppResult.Success(
                RecordingArtifact(
                    localFilePath = finalFile.absolutePath,
                    durationSeconds = durationSec,
                    fileSizeBytes = if (finalFile.exists()) finalFile.length() else 0L,
                ),
            )
        } catch (t: Throwable) {
            _recorderState.value = RecorderState.Idle
            AppResult.Error(AppError.StorageError(t.message ?: "Failed to finalize recording"))
        } finally {
            activeRecordingPath = null
            usingRemoteService = false
        }
    }

    private suspend fun getOrAwaitRemoteService(): IRecorderUserService? {
        getAliveRemoteService()?.let { return it }
        if (bindInternal() is AppResult.Error) return null
        val deferred = pendingBindDeferred ?: return getAliveRemoteService()
        return withTimeoutOrNull(1_500L) { deferred.await() } ?: getAliveRemoteService()
    }

    private fun getAliveRemoteService(): IRecorderUserService? {
        val binder = remoteBinder ?: return null
        return if (binder.pingBinder()) remoteService else {
            remoteBinder = null
            remoteService = null
            _shizukuStatus.value = ShizukuStatus.BINDER_DEAD
            null
        }
    }

    private fun bindInternal(): AppResult<Unit> {
        return try {
            if (!Shizuku.pingBinder()) {
                _shizukuStatus.value = ShizukuStatus.NOT_RUNNING
                return AppResult.Error(AppError.ShizukuUnavailable())
            }
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                _shizukuStatus.value = ShizukuStatus.PERMISSION_REQUIRED
                return AppResult.Error(AppError.PermissionDenied("moe.shizuku.manager.permission.API_V23"))
            }
            if (getAliveRemoteService() != null) {
                _shizukuStatus.value = ShizukuStatus.BOUND_READY
                return AppResult.Success(Unit)
            }
            pendingBindDeferred = CompletableDeferred()
            val args = Shizuku.UserServiceArgs(
                ComponentName(context.packageName, RecorderUserService::class.java.name),
            )
                .daemon(false)
                .processNameSuffix("recorder_shell")
                .debuggable(false)
                .version(1)
            Shizuku.bindUserService(args, userServiceConnection)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            _shizukuStatus.value = ShizukuStatus.NOT_RUNNING
            AppResult.Error(AppError.ShizukuUnavailable(t.message ?: "Failed to bind Shizuku UserService"))
        }
    }

    private fun updateShizukuStatusSnapshot(): ShizukuStatus {
        val status = try {
            val installed = try {
                context.packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
                true
            } catch (_: Throwable) {
                false
            }
            when {
                !installed -> ShizukuStatus.NOT_INSTALLED
                !Shizuku.pingBinder() -> ShizukuStatus.NOT_RUNNING
                Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED -> ShizukuStatus.PERMISSION_REQUIRED
                getAliveRemoteService() != null -> ShizukuStatus.BOUND_READY
                else -> {
                    bindInternal()
                    ShizukuStatus.BOUND_READY
                }
            }
        } catch (_: Throwable) {
            ShizukuStatus.NOT_RUNNING
        }
        _shizukuStatus.value = status
        return status
    }

    companion object {
        private const val TAG = "PhoneRecorder"
        private const val SHIZUKU_PERMISSION_REQUEST_CODE = 10042
    }
}

val coreRecorderEngineModule = module {
    single<CallRecorderPort> { ShizukuCallRecorderAdapter(get(), get()) }
}
