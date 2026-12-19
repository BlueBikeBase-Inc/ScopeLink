package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.soap.error.SoapMessageException
import org.b3.scopelink.onvif.xml.parseXml

/**
 * Interprets the common structure of a SOAP 1.2 message.
 *
 * This parser is independent of transport status codes
 * and operation-specific payload semantics.
 */
internal object SoapMessageParser {
    fun parse(xml: String): SoapMessage {
        val envelope = parseXml(xml)
            .takeUnless { it.namespace != SOAP_NS || it.name != "Envelope" }
            ?: throw SoapMessageException("Invalid SOAP envelope.")

        val body = envelope.child(SOAP_NS, "Body")
            ?: throw SoapMessageException("Missing SOAP body.")

        return body.child(SOAP_NS, "Fault")
            ?.let { SoapMessage.Fault(fault = SoapFaultParser.parse(it)) }
            ?: SoapMessage.Payload(body = body)
    }
}
