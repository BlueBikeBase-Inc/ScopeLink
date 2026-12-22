package org.b3.scopelink.onvif.soap

import org.b3.scopelink.device.Credential

/**
 * Represents a SOAP request to be transmitted
 * to a resolve service endpoint.
 */
internal class SoapRequest(
    val endpoint: String,
    val action: String,
    val credential: Credential? = null,
    val body: String,
)
