package org.b3.scopelink.onvif.soap

/**
 * Defines the transport contract for SOAP exchanges.
 */
internal fun interface SoapTransport {
    suspend operator fun invoke(
        request: SoapRequest,
    ): SoapResponse
}
