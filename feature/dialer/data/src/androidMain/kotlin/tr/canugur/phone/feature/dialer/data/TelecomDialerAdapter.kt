package tr.canugur.phone.feature.dialer.data

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.database.dao.CallRecordDao
import tr.canugur.phone.core.database.entity.CallRecordEntity
import tr.canugur.phone.core.model.AppError
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.CallDirection
import tr.canugur.phone.core.model.RecorderState
import tr.canugur.phone.core.model.SyncState
import tr.canugur.phone.core.recorder.CallRecorderPort
import tr.canugur.phone.core.recorder.RecordingConfig
import tr.canugur.phone.feature.dialer.data.mapper.toDomainActiveCall
import tr.canugur.phone.feature.dialer.domain.ActiveCall
import tr.canugur.phone.feature.dialer.domain.CallState
import tr.canugur.phone.feature.dialer.domain.DialerPort
import java.util.UUID

class TelecomDialerAdapter(
    private val context: Context,
    private val dispatchers: DispatcherProvider,
    private val recorderPort: CallRecorderPort,
    private val callRecordDao: CallRecordDao,
) : DialerPort {

    private val adapterScope = CoroutineScope(dispatchers.io + SupervisorJob())
    private val telecomManager: TelecomManager? =
        context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager

    private val _isDefaultDialer = MutableStateFlow(checkIsDefaultDialer())
    override val isDefaultDialer: StateFlow<Boolean> = _isDefaultDialer.asStateFlow()

    override val shizukuStatus = recorderPort.shizukuStatus

    @Volatile
    private var lastCallSnapshot: ActiveCall? = null

    override val activeCall: StateFlow<ActiveCall?> = combine(
        PhoneInCallService.CallBridge.currentCall,
        PhoneInCallService.CallBridge.isMuted,
        PhoneInCallService.CallBridge.isSpeakerOn,
        recorderPort.recorderState,
    ) { call, muted, speaker, recState ->
        call?.toDomainActiveCall(
            isMuted = muted,
            isSpeakerOn = speaker,
            isRecording = recState is RecorderState.Recording,
        )
    }.stateIn(adapterScope, SharingStarted.Eagerly, null)

    init {
        // Automatically finalize & persist recording if remote party ends the call
        activeCall.onEach { call ->
            if (call != null) {
                lastCallSnapshot = call
            } else if (recorderPort.recorderState.value is RecorderState.Recording) {
                finalizeAndPersistRecording(lastCallSnapshot)
                lastCallSnapshot = null
            }
        }.launchIn(adapterScope)

        recorderPort.recorderState.onEach { recState ->
            PhoneInCallService.CallBridge.onRecordingStateChanged(recState is RecorderState.Recording)
        }.launchIn(adapterScope)

        PhoneInCallService.CallBridge.onRecordToggleRequested = {
            adapterScope.launch { toggleRecording() }
        }
    }

    override suspend fun refreshDefaultDialerStatus(): Boolean = withContext(dispatchers.io) {
        checkIsDefaultDialer().also { _isDefaultDialer.value = it }
    }

    @SuppressLint("MissingPermission")
    override suspend fun placeCall(phoneNumber: String): AppResult<Unit> = withContext(dispatchers.main) {
        val sanitized = phoneNumber.trim()
        if (sanitized.isEmpty()) {
            return@withContext AppResult.Error(AppError.Unknown("Phone number is empty"))
        }
        val manager = telecomManager
            ?: return@withContext AppResult.Error(AppError.Unknown("TelecomManager unavailable"))
        try {
            val uri = Uri.fromParts("tel", sanitized, null)
            manager.placeCall(uri, Bundle())
            AppResult.Success(Unit)
        } catch (se: SecurityException) {
            AppResult.Error(AppError.PermissionDenied("android.permission.CALL_PHONE", se.message.orEmpty()))
        } catch (t: Throwable) {
            AppResult.Error(AppError.Unknown(t.message ?: "Failed to place call"))
        }
    }

    override suspend fun answerCall(): AppResult<Unit> = withContext(dispatchers.main) {
        val call = PhoneInCallService.CallBridge.currentCall.value
            ?: return@withContext AppResult.Error(AppError.NotFound("No incoming call to answer"))
        try {
            call.answer(VideoProfile.STATE_AUDIO_ONLY)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(AppError.Unknown(t.message ?: "Answer failed"))
        }
    }

    override suspend fun hangUpCall(): AppResult<Unit> = withContext(dispatchers.main) {
        val call = PhoneInCallService.CallBridge.currentCall.value
            ?: return@withContext AppResult.Error(AppError.NotFound("No active call to hang up"))
        if (recorderPort.recorderState.value is RecorderState.Recording) {
            finalizeAndPersistRecording(activeCall.value)
        }
        try {
            call.disconnect()
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(AppError.Unknown(t.message ?: "Disconnect failed"))
        }
    }

    override suspend fun toggleMute(): AppResult<Unit> {
        PhoneInCallService.CallBridge.setMuted(!PhoneInCallService.CallBridge.isMuted.value)
        return AppResult.Success(Unit)
    }

    override suspend fun toggleSpeaker(): AppResult<Unit> {
        PhoneInCallService.CallBridge.setSpeaker(!PhoneInCallService.CallBridge.isSpeakerOn.value)
        return AppResult.Success(Unit)
    }

    override suspend fun toggleHold(): AppResult<Unit> = withContext(dispatchers.main) {
        val call = PhoneInCallService.CallBridge.currentCall.value
            ?: return@withContext AppResult.Error(AppError.NotFound("No active call"))
        try {
            if (activeCall.value?.state == CallState.HOLDING) {
                call.unhold()
            } else {
                call.hold()
            }
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(AppError.Unknown(t.message ?: "Hold toggle failed"))
        }
    }

    override suspend fun toggleRecording(): AppResult<Unit> = withContext(dispatchers.io) {
        if (recorderPort.recorderState.value is RecorderState.Recording) {
            finalizeAndPersistRecording(activeCall.value)
        } else {
            val number = activeCall.value?.phoneNumber?.filter { it.isDigit() }.orEmpty().ifEmpty { "call" }
            val fileName = "${number}_${System.currentTimeMillis()}.m4a"
            when (val res = recorderPort.startRecording(RecordingConfig(fileName = fileName))) {
                is AppResult.Success -> AppResult.Success(Unit)
                is AppResult.Error -> res
            }
        }
    }

    override suspend fun sendDtmf(digit: Char): AppResult<Unit> = withContext(dispatchers.main) {
        val call = PhoneInCallService.CallBridge.currentCall.value
            ?: return@withContext AppResult.Error(AppError.NotFound("No active call"))
        try {
            call.playDtmfTone(digit)
            call.stopDtmfTone()
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(AppError.Unknown(t.message ?: "DTMF failed"))
        }
    }

    private suspend fun finalizeAndPersistRecording(callSnapshot: ActiveCall?): AppResult<Unit> {
        return when (val stopRes = recorderPort.stopRecording()) {
            is AppResult.Success -> {
                val artifact = stopRes.data
                callRecordDao.upsert(
                    CallRecordEntity(
                        id = UUID.randomUUID().toString(),
                        phoneNumber = callSnapshot?.phoneNumber.orEmpty().ifEmpty { "Unknown" },
                        contactName = callSnapshot?.contactName,
                        direction = (callSnapshot?.direction ?: CallDirection.OUTGOING).name,
                        startedAtEpochMs = callSnapshot?.startedAtEpochMs ?: System.currentTimeMillis(),
                        durationSeconds = artifact.durationSeconds,
                        localFilePath = artifact.localFilePath,
                        fileSizeBytes = artifact.fileSizeBytes,
                        syncState = SyncState.PENDING.name,
                        driveFileId = null,
                        driveWebViewLink = null,
                        calendarEventId = null,
                    ),
                )
                AppResult.Success(Unit)
            }
            is AppResult.Error -> stopRes
        }
    }

    private fun checkIsDefaultDialer(): Boolean = try {
        telecomManager?.defaultDialerPackage == context.packageName
    } catch (_: Throwable) {
        false
    }
}
