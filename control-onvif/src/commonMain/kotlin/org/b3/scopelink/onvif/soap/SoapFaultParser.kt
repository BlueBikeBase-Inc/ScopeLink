package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.soap.error.SoapMessageException
import org.b3.scopelink.onvif.xml.XmlElement
import org.b3.scopelink.onvif.xml.XmlQualifiedName
import org.b3.scopelink.onvif.xml.XmlQualifiedNameParser

/**
 * Interprets a SOAP Fault element.
 */
internal object SoapFaultParser {
    fun parse(element: XmlElement): SoapFault {
        val code = element.requiredChild("Code")
        val reason = element.requiredChild("Reason")

        return SoapFault(
            code = XmlQualifiedNameParser.parse(
                code.requiredChild("Value"),
            ),
            subCodes = parseSubCodes(code),
            reason = reason.requiredChild("Text").text,
        )
    }

    private fun parseSubCodes(code: XmlElement): List<XmlQualifiedName> = buildList {
        var subCode = code.child(SOAP_NAMESPACE, "Subcode")

        while (subCode != null) {
            add(
                XmlQualifiedNameParser.parse(
                    element = subCode.requiredChild("Value"),
                ),
            )

            subCode = subCode.child(SOAP_NAMESPACE, "Subcode")
        }
    }

    private fun XmlElement.requiredChild(name: String): XmlElement = child(SOAP_NAMESPACE, name)
        ?: throw SoapMessageException("Missing SOAP element: $name")
}
