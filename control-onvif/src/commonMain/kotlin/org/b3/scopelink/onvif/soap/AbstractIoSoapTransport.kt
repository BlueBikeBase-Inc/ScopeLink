package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.soap.error.SoapTransportException
import java.io.IOException

/**
 * Provides common I/O exception translation
 * for SOAP transports.
 */
internal abstract class AbstractIoSoapTransport : AbstractSoapTransport() {
    final override suspend fun exchange(
        endpoint: String,
        action: String,
        envelope: String,
    ): SoapResponse = try {
        execute(endpoint, action, envelope)
    } catch (cause: IOException) {
        throw SoapTransportException("Soap exchange failed.", cause)
    }

    protected abstract suspend fun execute(
        endpoint: String,
        action: String,
        envelope: String,
    ): SoapResponse
}
