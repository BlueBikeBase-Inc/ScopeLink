package org.b3.scopelink.onvif.soap.error

/**
 * Indicates an invalid SOAP message structure.
 */
class SoapMessageException(
    override val message: String,
    override val cause: Throwable? = null
) : Exception(message, cause)
