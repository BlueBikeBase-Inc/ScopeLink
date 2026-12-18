package org.b3.scopelink.onvif.xml

import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

internal actual fun parseXml(xml: String): XmlElement {
    val document = DocumentBuilderFactory.newInstance()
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
        .parse(InputSource(StringReader(xml)))

    return JvmXmlElement(document.documentElement)
}
