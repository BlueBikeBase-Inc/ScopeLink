package org.b3.scopelink.onvif.soap

/**
 * Represents the raw response of a SOAP exchange.
 */
internal class SoapResponse(
    val statusCode: Int,
    val body: String,
) {
    val isSuccess: Boolean get() = statusCode in 200..299
    val isFailure: Boolean get() = statusCode in 400..499
    val isError: Boolean get() = statusCode in 500..599
}
