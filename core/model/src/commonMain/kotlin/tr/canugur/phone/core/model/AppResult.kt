package tr.canugur.phone.core.model

sealed interface AppError {
    val message: String

    data class PermissionDenied(
        val permission: String,
        override val message: String = "Required permission denied: $permission",
    ) : AppError

    data class ShizukuUnavailable(
        override val message: String = "Shizuku service is not running or not authorized",
    ) : AppError

    data class BinderDisconnected(
        override val message: String = "Remote Shizuku UserService binder disconnected",
    ) : AppError

    data class AudioCaptureFailed(
        val audioSource: Int,
        override val message: String,
    ) : AppError

    data class StorageError(
        override val message: String,
    ) : AppError

    data class NetworkError(
        val statusCode: Int? = null,
        override val message: String,
    ) : AppError

    data class NotFound(
        override val message: String,
    ) : AppError

    data class Unknown(
        override val message: String,
        val causeName: String? = null,
    ) : AppError
}

sealed interface AppResult<out T> {
    data class Success<out T>(val data: T) : AppResult<T>
    data class Error(val error: AppError) : AppResult<Nothing>
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Error -> this
}

inline fun <T, R> AppResult<T>.flatMap(transform: (T) -> AppResult<R>): AppResult<R> = when (this) {
    is AppResult.Success -> transform(data)
    is AppResult.Error -> this
}

inline fun <T> AppResult<T>.onSuccess(block: (T) -> Unit): AppResult<T> {
    if (this is AppResult.Success) block(data)
    return this
}

inline fun <T> AppResult<T>.onError(block: (AppError) -> Unit): AppResult<T> {
    if (this is AppResult.Error) block(error)
    return this
}
