package tr.canugur.phone.feature.recordings.data

import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.model.AppError
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.CallRecord
import tr.canugur.phone.feature.recordings.domain.AudioPlayerPort
import java.io.File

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
        try {
            player?.stop()
        } catch (_: Throwable) {
        }
        try {
            player?.release()
        } catch (_: Throwable) {
        }
        player = null
        _playingRecordId.value = null
    }
}
