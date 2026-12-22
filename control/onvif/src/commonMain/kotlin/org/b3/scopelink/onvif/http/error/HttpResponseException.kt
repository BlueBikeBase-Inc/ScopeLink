package org.b3.scopelink.onvif.http.error

import org.b3.scopelink.onvif.http.HttpStatus

internal class HttpResponseException(
    val httpStatus: HttpStatus,
    cause: Throwable? = null,
) : Exception("HTTP status: ${httpStatus.code}", cause)
