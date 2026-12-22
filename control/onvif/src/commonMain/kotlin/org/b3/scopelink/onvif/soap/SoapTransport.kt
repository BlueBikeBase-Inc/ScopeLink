package org.b3.scopelink.onvif.soap

/**
 * Defines the transport contract for SOAP exchanges.
 */
internal fun interface SoapTransport {

    /**
     * Executes a SOAP exchange.
     *
     * @throws org.b3.scopelink.onvif.soap.error.SoapTransportException
     * If an I/O failure occurs during the exchange.
     */
    suspend operator fun invoke(request: SoapRequest): SoapResponse
}
