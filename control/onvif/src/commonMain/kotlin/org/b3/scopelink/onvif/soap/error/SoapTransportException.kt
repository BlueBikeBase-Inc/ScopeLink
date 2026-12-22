package org.b3.scopelink.onvif.soap.error

import kotlinx.io.IOException

class SoapTransportException(
    override val message: String,
    override val cause: Throwable? = null
) : IOException(message, cause)
