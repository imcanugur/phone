package tr.canugur.phone.feature.dialer.data

import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.model.AppError
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.CallRecord
import tr.canugur.phone.feature.dialer.domain.InlinePlaybackState
import tr.canugur.phone.feature.dialer.domain.InlineRecordingPlayerPort
import java.io.File

class AndroidInlineRecordingPlayerAdapter(
    private val dispatchers: DispatcherProvider,
) : InlineRecordingPlayerPort {

    private val scope = CoroutineScope(dispatchers.main + SupervisorJob())
    private val _playbackState = MutableStateFlow(InlinePlaybackState())
    override val playbackState: StateFlow<InlinePlaybackState> = _playbackState.asStateFlow()

    private var player: MediaPlayer? = null
    private var tickerJob: Job? = null

    override suspend fun togglePlayPause(record: CallRecord): AppResult<Unit> = withContext(dispatchers.main) {
        val current = _playbackState.value
        if (current.playingRecordId == record.id && player != null) {
            return@withContext try {
                if (current.isPlaying) {
                    player?.pause()
                    tickerJob?.cancel()
                    _playbackState.value = current.copy(isPlaying = false)
                } else {
                    player?.start()
                    startTicker(record.id)
                    _playbackState.value = current.copy(isPlaying = true)
                }
                AppResult.Success(Unit)
            } catch (t: Throwable) {
                stopInternal()
                AppResult.Error(AppError.StorageError(t.message ?: "Playback toggle failed"))
            }
        }

        stopInternal()
        val file = File(record.localFilePath)
        if (!file.exists()) {
            return@withContext AppResult.Error(AppError.NotFound("Recording file not found"))
        }
        try {
            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener { stopInternal() }
                prepare()
                start()
            }
            player = mp
            _playbackState.value = InlinePlaybackState(
                playingRecordId = record.id,
                isPlaying = true,
                positionMs = 0L,
                durationMs = mp.duration.toLong().coerceAtLeast(record.durationSeconds * 1_000L),
            )
            startTicker(record.id)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            stopInternal()
            AppResult.Error(AppError.StorageError(t.message ?: "Unable to play recording"))
        }
    }

    override suspend fun seekTo(fraction: Float): AppResult<Unit> = withContext(dispatchers.main) {
        val mp = player ?: return@withContext AppResult.Success(Unit)
        val duration = mp.duration.coerceAtLeast(0)
        val targetMs = (duration * fraction.coerceIn(0f, 1f)).toInt()
        try {
            mp.seekTo(targetMs)
            _playbackState.value = _playbackState.value.copy(positionMs = targetMs.toLong())
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(AppError.StorageError(t.message ?: "Seek failed"))
        }
    }

    override suspend fun stop() = withContext(dispatchers.main) {
        stopInternal()
    }

    private fun startTicker(recordId: String) {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                val mp = player ?: break
                try {
                    if (mp.isPlaying) {
                        _playbackState.value = _playbackState.value.copy(
                            playingRecordId = recordId,
                            isPlaying = true,
                            positionMs = mp.currentPosition.toLong(),
                            durationMs = mp.duration.toLong().coerceAtLeast(1L),
                        )
                    }
                } catch (_: Throwable) {
                    break
                }
                delay(200L)
            }
        }
    }

    private fun stopInternal() {
        tickerJob?.cancel()
        tickerJob = null
        try {
            player?.stop()
        } catch (_: Throwable) {
        }
        try {
            player?.release()
        } catch (_: Throwable) {
        }
        player = null
        _playbackState.value = InlinePlaybackState()
    }
}
