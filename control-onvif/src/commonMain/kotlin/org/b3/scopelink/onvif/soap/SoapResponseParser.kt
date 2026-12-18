package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.xml.XmlElement
import org.b3.scopelink.onvif.xml.parseXml

/**
 * Provides the common parsing procedure for SOAP responses.
 *
 * Subclasses interpret the operation-specific SOAP body.
 */
internal abstract class SoapResponseParser<T> {
    fun parse(xml: String): T {
        val envelope = parseXml(xml)

        require(envelope.namespace == NAMESPACE && envelope.name == "Envelope") {
            "Invalid SOPE envelope."
        }

        val body = requireNotNull(envelope.child(NAMESPACE, "Body")) {
            "SOAP body is missing."
        }

        check(body.child(NAMESPACE, "Fault") == null) {
            "SOAP Fault."
        }

        return parseBody(body)
    }

    protected abstract fun parseBody(body: XmlElement): T

    private companion object {
        const val NAMESPACE = "http://www.w3.org/2003/05/soap-envelope"
    }
}
