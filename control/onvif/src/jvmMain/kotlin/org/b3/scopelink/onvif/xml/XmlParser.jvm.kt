package org.b3.scopelink.onvif.xml

import org.xml.sax.InputSource
import org.xml.sax.SAXException
import java.io.StringReader
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

internal actual fun parseXml(xml: String): XmlElement {
    val docBuilder = DocumentBuilderFactory.newInstance()
        .apply {
            isNamespaceAware = true
            isExpandEntityReferences = false
            isXIncludeAware = false

            setFeature(
                XMLConstants.FEATURE_SECURE_PROCESSING,
                true
            )

            setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true
            )

            setAttribute(
                XMLConstants.ACCESS_EXTERNAL_DTD,
                "",
            )

            setAttribute(
                XMLConstants.ACCESS_EXTERNAL_SCHEMA,
                "",
            )
        }
        .newDocumentBuilder()

    val document = try {
        docBuilder.parse(InputSource(StringReader(xml)))
    } catch (cause: SAXException) {
        throw XmlParseException(
            message = "Invalid XML document.",
            cause = cause,
        )
    }

    return JvmXmlElement(document.documentElement)
}
