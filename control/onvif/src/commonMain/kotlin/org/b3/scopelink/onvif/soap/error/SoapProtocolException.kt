package org.b3.scopelink.onvif.soap.error

import org.b3.scopelink.onvif.http.HttpStatus

internal class SoapProtocolException(
    val httpStatus: HttpStatus,
    override val message: String,
    override val cause: Throwable? = null
) : Exception(message, cause)
