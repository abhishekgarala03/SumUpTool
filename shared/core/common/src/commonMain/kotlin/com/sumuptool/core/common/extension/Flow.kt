package com.sumuptool.core.common.extension

import com.sumuptool.core.common.result.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Maps a [Flow] of [T] into a [Flow] of [Result] and recovers from exceptions.
 */
public fun <T> Flow<T>.asResult(): Flow<Result<T>> =
    this.map<T, Result<T>> { Result.success(it) }
        .catch { emit(Result.failure(com.sumuptool.core.common.result.AppError.from(it))) }