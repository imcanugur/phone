package tr.canugur.phone.feature.recordings.data

import android.media.MediaPlayer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.koin.dsl.module
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.database.dao.CallRecordDao
import tr.canugur.phone.core.model.AppError
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.CallRecord
import tr.canugur.phone.core.model.RecorderState
import tr.canugur.phone.core.model.ShizukuStatus
import tr.canugur.phone.core.recorder.CallRecorderPort
import tr.canugur.phone.feature.recordings.data.mapper.toDomain
import tr.canugur.phone.feature.recordings.domain.AudioPlayerPort
import tr.canugur.phone.feature.recordings.domain.RecordingsRepository
import tr.canugur.phone.feature.recordings.domain.ShizukuControlPort
import java.io.File

class RecordingsRepositoryImpl(
    private val dao: CallRecordDao,
    private val dispatchers: DispatcherProvider,
) : RecordingsRepository {

    override fun observeRecordings(): Flow<List<CallRecord>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun deleteRecording(id: String): AppResult<Unit> = withContext(dispatchers.io) {
        try {
            val entity = dao.getById(id)
                ?: return@withContext AppResult.Error(AppError.NotFound("Recording $id not found"))
            runCatching { File(entity.localFilePath).delete() }
            dao.deleteById(id)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(AppError.StorageError(t.message ?: "Failed to delete recording"))
        }
    }
}

class AndroidAudioPlayerAdapter(
    private val dispatchers: DispatcherProvider,
) : AudioPlayerPort {

    private val _playingRecordId = MutableStateFlow<String?>(null)
    override val playingRecordId: StateFlow<String?> = _playingRecordId.asStateFlow()

    private var player: MediaPlayer? = null

    override suspend fun play(record: CallRecord): AppResult<Unit> = withContext(dispatchers.main) {
        stopInternal()
        val file = File(record.localFilePath)
        if (!file.exists()) {
            return@withContext AppResult.Error(AppError.NotFound("Audio file not found: ${file.name}"))
        }
        try {
            player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener { stopInternal() }
                prepare()
                start()
            }
            _playingRecordId.value = record.id
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            stopInternal()
            AppResult.Error(AppError.StorageError(t.message ?: "Playback failed"))
        }
    }

    override suspend fun stop(): AppResult<Unit> = withContext(dispatchers.main) {
        stopInternal()
        AppResult.Success(Unit)
    }

    private fun stopInternal() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        _playingRecordId.value = null
    }
}

class ShizukuControlAdapter(
    private val recorderPort: CallRecorderPort,
) : ShizukuControlPort {
    override val shizukuStatus: StateFlow<ShizukuStatus> = recorderPort.shizukuStatus
    override val recorderState: StateFlow<RecorderState> = recorderPort.recorderState
    override suspend fun refreshStatus(): ShizukuStatus = recorderPort.refreshShizukuStatus()
    override suspend fun requestPermission(): AppResult<Unit> = recorderPort.requestShizukuPermission()
    override suspend fun bindService(): AppResult<Unit> = recorderPort.bindShizukuService()
}

val recordingsDataModule = module {
    single<RecordingsRepository> { RecordingsRepositoryImpl(get(), get()) }
    single<AudioPlayerPort> { AndroidAudioPlayerAdapter(get()) }
    single<ShizukuControlPort> { ShizukuControlAdapter(get()) }
}
