package tr.canugur.phone.core.recorder

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaRecorder
import android.os.Build
import android.os.Process
import android.system.Os
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs

/**
 * High-reliability AudioRecord -> MediaCodec (AAC-LC) -> MediaMuxer (.m4a) engine:
 * - Attributes AudioRecord to shell UID 2000 Context on API 31+ (CAPTURE_AUDIO_OUTPUT)
 * - Primary AudioSource.VOICE_CALL (4), with safe fallback to VOICE_COMMUNICATION (7) / MIC (1)
 * - Feeds full PCM chunks in a loop into MediaCodec so zero samples are truncated or dropped
 * - Clean EOS flush, Os.fsync(), and deterministic try/finally resource release
 */
internal class AacM4aAudioEngine(
    private val captureContext: Context? = null,
) {

    private val stopRequested = AtomicBoolean(false)
    private val paused = AtomicBoolean(false)
    private val active = AtomicBoolean(false)

    @Volatile
    private var captureThread: Thread? = null

    val isRecording: Boolean
        get() = active.get()

    fun start(
        outputFile: File,
        preferredSource: Int,
        sampleRateHz: Int,
        bitRateBps: Int,
    ): Int {
        if (active.get()) {
            stopAndWait(3_000L)
        }
        outputFile.parentFile?.mkdirs()

        val minBufferSize = AudioRecord.getMinBufferSize(
            sampleRateHz,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBufferSize <= 0) {
            Log.e(TAG, "Invalid minBufferSize=$minBufferSize for sampleRate=$sampleRateHz")
            return RESULT_INVALID_BUFFER
        }

        val hardwareBufferSize = minBufferSize * 8
        val readChunkSize = minBufferSize.coerceAtLeast(4096)
        val audioRecord = createAudioRecordWithFallback(
            preferredSource = preferredSource,
            sampleRateHz = sampleRateHz,
            bufferSizeBytes = hardwareBufferSize,
        ) ?: return RESULT_AUDIO_RECORD_INIT_FAILED

        Log.i(
            TAG,
            "AudioRecord initialized: uid=${Process.myUid()} source=${audioRecord.audioSource} " +
                "sampleRate=$sampleRateHz hwBuf=$hardwareBufferSize readChunk=$readChunkSize " +
                "hasShellCtx=${captureContext != null}",
        )

        stopRequested.set(false)
        paused.set(false)
        active.set(true)

        val worker = Thread(
            {
                runCaptureLoop(
                    audioRecord = audioRecord,
                    outputFile = outputFile,
                    sampleRateHz = sampleRateHz,
                    bitRateBps = bitRateBps,
                    chunkSizeBytes = readChunkSize,
                )
            },
            "PhoneAacCaptureThread",
        )
        captureThread = worker
        worker.start()
        return audioRecord.audioSource
    }

    fun pause() {
        paused.set(true)
    }

    fun resume() {
        paused.set(false)
    }

    fun stopAndWait(timeoutMs: Long): Boolean {
        stopRequested.set(true)
        val worker = captureThread ?: return true
        return try {
            if (worker.isAlive && worker != Thread.currentThread()) {
                worker.join(timeoutMs)
            }
            !worker.isAlive
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            false
        } finally {
            if (!worker.isAlive) {
                captureThread = null
                active.set(false)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun createAudioRecordWithFallback(
        preferredSource: Int,
        sampleRateHz: Int,
        bufferSizeBytes: Int,
    ): AudioRecord? {
        val candidates = linkedSetOf(
            preferredSource,
            MediaRecorder.AudioSource.VOICE_CALL,
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            MediaRecorder.AudioSource.MIC,
        )
        val audioFormat = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRateHz)
            .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
            .build()

        for (source in candidates) {
            var candidate: AudioRecord? = null
            try {
                val builder = AudioRecord.Builder()
                    .setAudioSource(source)
                    .setAudioFormat(audioFormat)
                    .setBufferSizeInBytes(bufferSizeBytes)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && captureContext != null) {
                    builder.setContext(captureContext)
                }
                candidate = builder.build()
                if (candidate.state == AudioRecord.STATE_INITIALIZED) {
                    return candidate
                }
                candidate.release()
            } catch (t: Throwable) {
                Log.w(TAG, "AudioRecord init failed for source=$source: ${t.message}")
                safeRun { candidate?.release() }
            }
        }
        return null
    }

    private fun runCaptureLoop(
        audioRecord: AudioRecord,
        outputFile: File,
        sampleRateHz: Int,
        bitRateBps: Int,
        chunkSizeBytes: Int,
    ) {
        Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)
        val poisonPill = ByteBuffer.allocate(0)
        val freePool = LinkedBlockingQueue<ByteBuffer>(POOL_CAPACITY)
        val encodeQueue = LinkedBlockingQueue<ByteBuffer>(POOL_CAPACITY)
        repeat(POOL_CAPACITY) {
            freePool.offer(ByteBuffer.allocate(chunkSizeBytes))
        }

        var codec: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var fos: FileOutputStream? = null
        var encoderThread: Thread? = null
        var muxerStarted = false
        var peakPcm = 0
        var totalBytesRead = 0L

        try {
            val format = MediaFormat.createAudioFormat(
                MediaFormat.MIMETYPE_AUDIO_AAC,
                sampleRateHz,
                1,
            ).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, bitRateBps)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, chunkSizeBytes.coerceAtLeast(16_384))
            }

            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC).apply {
                configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                start()
            }

            fos = FileOutputStream(outputFile)
            muxer = MediaMuxer(fos.fd, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            val activeCodec = codec
            val activeMuxer = muxer
            var trackIndex = -1
            var totalSamplesEncoded = 0L

            encoderThread = Thread(
                {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
                    val bufferInfo = MediaCodec.BufferInfo()
                    try {
                        while (true) {
                            val pcm = encodeQueue.take()
                            if (pcm === poisonPill) {
                                queueEos(activeCodec, totalSamplesEncoded, sampleRateHz)
                                drainEncoder(
                                    codec = activeCodec,
                                    muxer = activeMuxer,
                                    bufferInfo = bufferInfo,
                                    isEos = true,
                                    getTrackIndex = { trackIndex },
                                    onTrackAdded = { added ->
                                        trackIndex = added
                                        muxerStarted = true
                                    },
                                )
                                break
                            }

                            while (pcm.hasRemaining()) {
                                val inputIndex = activeCodec.dequeueInputBuffer(CODEC_TIMEOUT_US)
                                if (inputIndex >= 0) {
                                    val inputBuffer = activeCodec.getInputBuffer(inputIndex)
                                    if (inputBuffer != null) {
                                        inputBuffer.clear()
                                        val copySize = pcm.remaining().coerceAtMost(inputBuffer.capacity())
                                        val savedLimit = pcm.limit()
                                        pcm.limit(pcm.position() + copySize)
                                        inputBuffer.put(pcm)
                                        pcm.limit(savedLimit)
                                        val ptsUs = (totalSamplesEncoded * 1_000_000L) / sampleRateHz
                                        totalSamplesEncoded += copySize / 2L
                                        activeCodec.queueInputBuffer(inputIndex, 0, copySize, ptsUs, 0)
                                    }
                                }
                                drainEncoder(
                                    codec = activeCodec,
                                    muxer = activeMuxer,
                                    bufferInfo = bufferInfo,
                                    isEos = false,
                                    getTrackIndex = { trackIndex },
                                    onTrackAdded = { added ->
                                        trackIndex = added
                                        muxerStarted = true
                                    },
                                )
                            }
                            pcm.clear()
                            freePool.offer(pcm)
                        }
                    } catch (t: Throwable) {
                        Log.e(TAG, "Encoder thread error", t)
                        stopRequested.set(true)
                    }
                },
                "PhoneAacEncoderThread",
            ).apply {
                isDaemon = true
                start()
            }

            audioRecord.startRecording()
            val readBuffer = ByteBuffer.allocateDirect(chunkSizeBytes).order(ByteOrder.LITTLE_ENDIAN)

            while (!stopRequested.get()) {
                readBuffer.clear()
                val readBytes = audioRecord.read(readBuffer, chunkSizeBytes, AudioRecord.READ_BLOCKING)
                if (readBytes < 0) {
                    Log.e(TAG, "AudioRecord.read failed with code=$readBytes")
                    stopRequested.set(true)
                    break
                }
                if (readBytes == 0 || paused.get()) {
                    continue
                }
                totalBytesRead += readBytes
                readBuffer.limit(readBytes)

                // Track peak PCM amplitude for diagnostics
                var offset = 0
                while (offset + 1 < readBytes) {
                    val sample = abs(readBuffer.getShort(offset).toInt())
                    if (sample > peakPcm) peakPcm = sample
                    offset += 2
                }

                val pooled = freePool.poll(50L, TimeUnit.MILLISECONDS) ?: continue
                pooled.clear()
                pooled.put(readBuffer)
                pooled.flip()
                encodeQueue.put(pooled)
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Capture loop error", t)
            stopRequested.set(true)
        } finally {
            encodeQueue.offer(poisonPill)
            safeRun { encoderThread?.join(5_000L) }
            safeRun { audioRecord.stop() }
            safeRun { audioRecord.release() }
            safeRun { codec?.stop() }
            safeRun { codec?.release() }
            if (muxerStarted) {
                safeRun { muxer?.stop() }
            }
            safeRun { muxer?.release() }
            safeRun { fos?.fd?.let { Os.fsync(it) } }
            safeRun { fos?.close() }
            active.set(false)
            Log.i(
                TAG,
                "Capture finished: file=${outputFile.name} size=${outputFile.length()}B " +
                    "pcmBytes=$totalBytesRead peakPcm=$peakPcm",
            )
        }
    }

    private fun queueEos(codec: MediaCodec, totalSamples: Long, sampleRateHz: Int) {
        val ptsUs = (totalSamples * 1_000_000L) / sampleRateHz
        for (attempt in 0 until 20) {
            val idx = codec.dequeueInputBuffer(CODEC_TIMEOUT_US)
            if (idx >= 0) {
                codec.queueInputBuffer(idx, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                return
            }
        }
    }

    private fun drainEncoder(
        codec: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        isEos: Boolean,
        getTrackIndex: () -> Int,
        onTrackAdded: (Int) -> Unit,
    ) {
        var emptyAttempts = 0
        while (true) {
            val outputIndex = codec.dequeueOutputBuffer(bufferInfo, if (isEos) CODEC_TIMEOUT_US else 0L)
            when {
                outputIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!isEos || ++emptyAttempts > 30) return
                }
                outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    if (getTrackIndex() < 0) {
                        val added = muxer.addTrack(codec.outputFormat)
                        muxer.start()
                        onTrackAdded(added)
                    }
                }
                outputIndex >= 0 -> {
                    emptyAttempts = 0
                    val encodedData = codec.getOutputBuffer(outputIndex)
                    val trackIdx = getTrackIndex()
                    if (
                        encodedData != null &&
                        trackIdx >= 0 &&
                        bufferInfo.size > 0 &&
                        (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0
                    ) {
                        encodedData.position(bufferInfo.offset)
                        encodedData.limit(bufferInfo.offset + bufferInfo.size)
                        muxer.writeSampleData(trackIdx, encodedData, bufferInfo)
                    }
                    codec.releaseOutputBuffer(outputIndex, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        return
                    }
                }
            }
        }
    }

    private inline fun safeRun(block: () -> Unit) {
        try {
            block()
        } catch (_: Throwable) {
            // Intentionally swallowed during teardown
        }
    }

    companion object {
        private const val TAG = "PhoneRecorder"
        private const val POOL_CAPACITY = 16
        private const val CODEC_TIMEOUT_US = 10_000L
        const val RESULT_INVALID_BUFFER = -1
        const val RESULT_AUDIO_RECORD_INIT_FAILED = -2
    }
}
