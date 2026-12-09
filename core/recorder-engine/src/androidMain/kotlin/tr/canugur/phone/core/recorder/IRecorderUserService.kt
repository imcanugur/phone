package tr.canugur.phone.core.recorder

import android.os.Binder
import android.os.IBinder
import android.os.IInterface
import android.os.Parcel
import android.os.ParcelFileDescriptor
import android.os.RemoteException

/**
 * Kotlin Binder contract mirroring IRecorderUserService.aidl.
 * Includes Shizuku's standard destroy transaction codes (16777114 / 16777115).
 */
interface IRecorderUserService : IInterface {
    @Throws(RemoteException::class)
    fun startRecording(
        outputPath: String,
        audioSource: Int,
        sampleRateHz: Int,
        bitRateBps: Int,
    ): Int

    @Throws(RemoteException::class)
    fun pauseRecording()

    @Throws(RemoteException::class)
    fun resumeRecording()

    @Throws(RemoteException::class)
    fun stopRecordingAndWait(timeoutMs: Long): Boolean

    @Throws(RemoteException::class)
    fun isRecording(): Boolean

    @Throws(RemoteException::class)
    fun openFile(outputPath: String): ParcelFileDescriptor?

    @Throws(RemoteException::class)
    fun deleteFile(outputPath: String): Boolean

    @Throws(RemoteException::class)
    fun destroy()

    abstract class Stub : Binder(), IRecorderUserService {
        init {
            attachInterface(this, DESCRIPTOR)
        }

        override fun asBinder(): IBinder = this

        override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
            when (code) {
                INTERFACE_TRANSACTION -> {
                    reply?.writeString(DESCRIPTOR)
                    return true
                }
                TRANSACTION_START_RECORDING -> {
                    data.enforceInterface(DESCRIPTOR)
                    val path = data.readString().orEmpty()
                    val source = data.readInt()
                    val sampleRate = data.readInt()
                    val bitRate = data.readInt()
                    val result = startRecording(path, source, sampleRate, bitRate)
                    reply?.writeNoException()
                    reply?.writeInt(result)
                    return true
                }
                TRANSACTION_PAUSE_RECORDING -> {
                    data.enforceInterface(DESCRIPTOR)
                    pauseRecording()
                    reply?.writeNoException()
                    return true
                }
                TRANSACTION_RESUME_RECORDING -> {
                    data.enforceInterface(DESCRIPTOR)
                    resumeRecording()
                    reply?.writeNoException()
                    return true
                }
                TRANSACTION_STOP_RECORDING_AND_WAIT -> {
                    data.enforceInterface(DESCRIPTOR)
                    val timeoutMs = data.readLong()
                    val stopped = stopRecordingAndWait(timeoutMs)
                    reply?.writeNoException()
                    reply?.writeInt(if (stopped) 1 else 0)
                    return true
                }
                TRANSACTION_IS_RECORDING -> {
                    data.enforceInterface(DESCRIPTOR)
                    val recording = isRecording()
                    reply?.writeNoException()
                    reply?.writeInt(if (recording) 1 else 0)
                    return true
                }
                TRANSACTION_OPEN_FILE -> {
                    data.enforceInterface(DESCRIPTOR)
                    val path = data.readString().orEmpty()
                    val pfd = openFile(path)
                    if (reply != null) {
                        reply.writeNoException()
                        if (pfd != null) {
                            reply.writeInt(1)
                            pfd.writeToParcel(reply, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE)
                        } else {
                            reply.writeInt(0)
                        }
                    }
                    return true
                }
                TRANSACTION_DELETE_FILE -> {
                    data.enforceInterface(DESCRIPTOR)
                    val path = data.readString().orEmpty()
                    val deleted = deleteFile(path)
                    reply?.writeNoException()
                    reply?.writeInt(if (deleted) 1 else 0)
                    return true
                }
                TRANSACTION_DESTROY_AIDL,
                TRANSACTION_DESTROY_USER_SERVICE,
                -> {
                    destroy()
                    return true
                }
            }
            return super.onTransact(code, data, reply, flags)
        }

        private class Proxy(private val remote: IBinder) : IRecorderUserService {
            override fun asBinder(): IBinder = remote

            override fun startRecording(
                outputPath: String,
                audioSource: Int,
                sampleRateHz: Int,
                bitRateBps: Int,
            ): Int {
                val data = Parcel.obtain()
                val reply = Parcel.obtain()
                return try {
                    data.writeInterfaceToken(DESCRIPTOR)
                    data.writeString(outputPath)
                    data.writeInt(audioSource)
                    data.writeInt(sampleRateHz)
                    data.writeInt(bitRateBps)
                    remote.transact(TRANSACTION_START_RECORDING, data, reply, 0)
                    reply.readException()
                    reply.readInt()
                } finally {
                    reply.recycle()
                    data.recycle()
                }
            }

            override fun pauseRecording() {
                transactNoArgs(TRANSACTION_PAUSE_RECORDING)
            }

            override fun resumeRecording() {
                transactNoArgs(TRANSACTION_RESUME_RECORDING)
            }

            override fun stopRecordingAndWait(timeoutMs: Long): Boolean {
                val data = Parcel.obtain()
                val reply = Parcel.obtain()
                return try {
                    data.writeInterfaceToken(DESCRIPTOR)
                    data.writeLong(timeoutMs)
                    remote.transact(TRANSACTION_STOP_RECORDING_AND_WAIT, data, reply, 0)
                    reply.readException()
                    reply.readInt() != 0
                } finally {
                    reply.recycle()
                    data.recycle()
                }
            }

            override fun isRecording(): Boolean {
                val data = Parcel.obtain()
                val reply = Parcel.obtain()
                return try {
                    data.writeInterfaceToken(DESCRIPTOR)
                    remote.transact(TRANSACTION_IS_RECORDING, data, reply, 0)
                    reply.readException()
                    reply.readInt() != 0
                } finally {
                    reply.recycle()
                    data.recycle()
                }
            }

            override fun openFile(outputPath: String): ParcelFileDescriptor? {
                val data = Parcel.obtain()
                val reply = Parcel.obtain()
                return try {
                    data.writeInterfaceToken(DESCRIPTOR)
                    data.writeString(outputPath)
                    remote.transact(TRANSACTION_OPEN_FILE, data, reply, 0)
                    reply.readException()
                    if (reply.readInt() != 0) {
                        ParcelFileDescriptor.CREATOR.createFromParcel(reply)
                    } else {
                        null
                    }
                } finally {
                    reply.recycle()
                    data.recycle()
                }
            }

            override fun deleteFile(outputPath: String): Boolean {
                val data = Parcel.obtain()
                val reply = Parcel.obtain()
                return try {
                    data.writeInterfaceToken(DESCRIPTOR)
                    data.writeString(outputPath)
                    remote.transact(TRANSACTION_DELETE_FILE, data, reply, 0)
                    reply.readException()
                    reply.readInt() != 0
                } finally {
                    reply.recycle()
                    data.recycle()
                }
            }

            override fun destroy() {
                val data = Parcel.obtain()
                try {
                    data.writeInterfaceToken(DESCRIPTOR)
                    remote.transact(TRANSACTION_DESTROY_AIDL, data, null, IBinder.FLAG_ONEWAY)
                } finally {
                    data.recycle()
                }
            }

            private fun transactNoArgs(code: Int) {
                val data = Parcel.obtain()
                val reply = Parcel.obtain()
                try {
                    data.writeInterfaceToken(DESCRIPTOR)
                    remote.transact(code, data, reply, 0)
                    reply.readException()
                } finally {
                    reply.recycle()
                    data.recycle()
                }
            }
        }

        companion object {
            const val DESCRIPTOR = "tr.canugur.phone.core.recorder.IRecorderUserService"
            private const val TRANSACTION_START_RECORDING = FIRST_CALL_TRANSACTION + 0
            private const val TRANSACTION_PAUSE_RECORDING = FIRST_CALL_TRANSACTION + 1
            private const val TRANSACTION_RESUME_RECORDING = FIRST_CALL_TRANSACTION + 2
            private const val TRANSACTION_STOP_RECORDING_AND_WAIT = FIRST_CALL_TRANSACTION + 3
            private const val TRANSACTION_IS_RECORDING = FIRST_CALL_TRANSACTION + 4
            private const val TRANSACTION_OPEN_FILE = FIRST_CALL_TRANSACTION + 5
            private const val TRANSACTION_DELETE_FILE = FIRST_CALL_TRANSACTION + 6
            const val TRANSACTION_DESTROY_AIDL = 16777114
            const val TRANSACTION_DESTROY_USER_SERVICE = 16777115

            fun asInterface(binder: IBinder?): IRecorderUserService? {
                if (binder == null) return null
                val local = binder.queryLocalInterface(DESCRIPTOR)
                return if (local is IRecorderUserService) local else Proxy(binder)
            }
        }
    }
}
