package org.b3.scopelink.onvif.http

/**
 * Represents an HTTP response status code.
 */
@JvmInline
internal value class HttpStatus(val code: Int) {

    val isInformational: Boolean get() = code in 100..199
    val isSuccess: Boolean get() = code in 200..299
    val isRedirection: Boolean get() = code in 300..399
    val isClientError: Boolean get() = code in 400..499
    val isServerError: Boolean get() = code in 500..599
    val isError: Boolean get() = isClientError || isServerError

    init {
        require(code in 100..599) {
            "Invalid HTTP status code: $code"
        }
    }
}
