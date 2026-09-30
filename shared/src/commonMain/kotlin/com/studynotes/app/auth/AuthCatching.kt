package com.studynotes.app.auth

import kotlinx.coroutines.CancellationException

/** Runs an auth call, turning any failure into a [Result] without swallowing coroutine cancellation. */
suspend fun <T> authCatching(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
