package tr.canugur.phone.core.common

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pure KMP MVI BaseViewModel with an explicit SupervisorJob + onCleared() kill-switch.
 * Subclasses cannot leak coroutines once onCleared() is invoked.
 */
abstract class BaseViewModel<S, I, E>(
    initialState: S,
    protected val dispatchers: DispatcherProvider,
) {
    private val supervisorJob = SupervisorJob()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        onUnhandledException(throwable)
    }

    protected val scope: CoroutineScope = CoroutineScope(
        dispatchers.mainImmediate + supervisorJob + exceptionHandler,
    )

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    private val _effect = Channel<E>(capacity = Channel.BUFFERED)
    val effect: Flow<E> = _effect.receiveAsFlow()

    protected val currentState: S
        get() = _state.value

    abstract fun onIntent(intent: I)

    protected fun updateState(reducer: (S) -> S) {
        _state.update(reducer)
    }

    protected fun emitEffect(effect: E) {
        _effect.trySend(effect)
    }

    protected fun launchSafe(block: suspend CoroutineScope.() -> Unit): Job =
        scope.launch(block = block)

    protected open fun onUnhandledException(throwable: Throwable) = Unit

    open fun onCleared() {
        supervisorJob.cancel()
        scope.cancel()
        _effect.close()
    }
}
