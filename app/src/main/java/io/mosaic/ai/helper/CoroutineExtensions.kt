package io.mosaic.ai.helper

import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

val defaultCoroutineExceptionHandler = CoroutineExceptionHandler { _, throwable ->
//    FirebaseCrashlytics.getInstance().recordException(throwable)
    print(throwable)
}

/**
 * Method for safe launch any coroutine
 * avoid passing coroutine exception handler with a coroutine context param
 * if you need a custom one exception handler just provide your realization as coroutineExceptionHandler param instead default one
 *
 * @param coroutineContext any context your're possible need to, except exception handlers
 * @param coroutineExceptionHandler custom exception handler or default one
 * @param suspendedBlock coroutine launch block
 */
inline fun CoroutineScope.safeLaunch(
    coroutineContext: CoroutineContext = EmptyCoroutineContext,
    coroutineExceptionHandler: CoroutineExceptionHandler = defaultCoroutineExceptionHandler,
    crossinline suspendedBlock: suspend CoroutineScope.() -> Unit
): Job {
    val launchContext = coroutineContext.plus(coroutineExceptionHandler)
    return this.launch(launchContext) {
        suspendedBlock()
    }
}

/**
 * Start collecting data in some particular coroutine scope
 */
inline fun <T> Flow<T>.safeLaunchIn(
    scope: CoroutineScope,
    crossinline action: (T) -> Unit = {}
): Job {
    return safeLaunchIn(scope, defaultCoroutineExceptionHandler, action)
}

inline fun <T> Flow<T>.safeLaunchIn(
    scope: CoroutineScope,
    coroutineExceptionHandler: CoroutineExceptionHandler,
    crossinline action: (T) -> Unit = {}
): Job {
    return scope.safeLaunch(coroutineExceptionHandler = coroutineExceptionHandler) {
        this@safeLaunchIn
            .collect { value -> action(value) }
    }
}

inline fun <T> CancellableContinuation<T>.resumeIfActive(item: T, crossinline doOnError: (Throwable) -> Unit) {
    if (isActive) {
        resume(item) { throwable -> doOnError(throwable) }
    }
}

fun <T> CancellableContinuation<T>.resumeWithExceptionIfActive(exception: Throwable) {
    if (isActive) {
        resumeWith(Result.failure(exception))
    }
}

suspend inline fun <reified T : Any?> repeatWithTimeout(timeout: Long = 10_000L, block: () -> T): T {
    while (coroutineContext.isActive) {
        try {
            return block()
        } catch (exception: Throwable) {
        }
        delay(timeout)
    }
    return block()
}
