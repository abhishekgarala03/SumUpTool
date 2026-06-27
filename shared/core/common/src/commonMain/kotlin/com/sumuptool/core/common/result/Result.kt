package com.sumuptool.core.common.result

/**
 * A sealed result type representing either a successful [value] or a failure [error].
 *
 * Used throughout the data and domain layers instead of throwing exceptions,
 * to keep error handling explicit and testable.
 */
public sealed interface Result<out T> {
    public data class Success<T>(val value: T) : Result<T>
    public data class Failure(val error: AppError) : Result<Nothing>

    public companion object {
        public fun <T> success(value: T): Result<T> = Success(value)
        public fun failure(error: AppError): Result<Nothing> = Failure(error)

        public inline fun <T, R> Result<T>.map(transform: (T) -> R): Result<R> = when (this) {
            is Success -> Success(transform(value))
            is Failure -> this
        }

        public inline fun <T> Result<T>.onSuccess(block: (T) -> Unit): Result<T> {
            if (this is Success) block(value)
            return this
        }

        public inline fun <T> Result<T>.onFailure(block: (AppError) -> Unit): Result<T> {
            if (this is Failure) block(error)
            return this
        }

        public fun <T> catching(block: () -> T): Result<T> = try {
            Success(block())
        } catch (t: Throwable) {
            Failure(AppError.from(t))
        }

        public suspend inline fun <T> catchingSuspend(crossinline block: suspend () -> T): Result<T> = try {
            Success(block())
        } catch (t: Throwable) {
            Failure(AppError.from(t))
        }
    }
}

/**
 * Get value or null when failure.
 */
public fun <T> Result<T>.valueOrNull(): T? = (this as? Result.Success<T>)?.value

/**
 * Get value or fallback.
 */
public inline fun <T> Result<T>.getOrElse(fallback: (AppError) -> T): T = when (this) {
    is Result.Success -> value
    is Result.Failure -> fallback(error)
}