package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.http.HttpStatus

/**
 * Represents the raw response of a SOAP exchange.
 */
internal class SoapResponse(
    val httpStatus: HttpStatus,
    val body: String,
)
