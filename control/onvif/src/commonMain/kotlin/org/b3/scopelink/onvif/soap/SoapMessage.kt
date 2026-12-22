package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.xml.XmlElement

/**
 * Represents an interpreted SOAP message body.
 */
internal sealed interface SoapMessage {
    data class Payload(
        val body: XmlElement,
    ) : SoapMessage

    data class Fault(
        val fault: SoapFault,
    ) : SoapMessage
}
