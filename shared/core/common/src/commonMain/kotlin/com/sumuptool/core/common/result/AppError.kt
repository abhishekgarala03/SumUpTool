package com.sumuptool.core.common.result

/**
 * Domain-level error type used throughout the app.
 * Avoid leaking framework exceptions to UI layer.
 */
public sealed class AppError(
    public override val message: String,
    public override val cause: Throwable? = null
) : Throwable(message, cause) {
    public class Network(override val message: String, cause: Throwable? = null) : AppError(message, cause)
    public class Http(val statusCode: Int, override val message: String, cause: Throwable? = null) : AppError(message, cause)
    public class Auth(override val message: String = "Authentication failed") : AppError(message)
    public class RateLimited(override val message: String = "Rate limited") : AppError(message)
    public class NotFound(override val message: String = "Resource not found") : AppError(message)
    public class Parse(override val message: String, cause: Throwable? = null) : AppError(message, cause)
    public class Validation(override val message: String) : AppError(message)
    public class Database(override val message: String, cause: Throwable? = null) : AppError(message, cause)
    public class Security(override val message: String, cause: Throwable? = null) : AppError(message, cause)
    public class Unknown(override val message: String, cause: Throwable? = null) : AppError(message, cause)

    public companion object {
        public fun from(t: Throwable): AppError = when (t) {
            is AppError -> t
            is java.net.UnknownHostException,
            is java.net.SocketTimeoutException,
            is java.io.IOException -> Network(t.message ?: "Network error", t)
            else -> Unknown(t.message ?: "Unknown error", t)
        }
    }
}