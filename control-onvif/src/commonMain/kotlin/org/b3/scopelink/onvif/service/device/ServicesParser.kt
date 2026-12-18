package org.b3.scopelink.onvif.service.device

import org.b3.scopelink.onvif.soap.SoapResponseParser
import org.b3.scopelink.onvif.xml.XmlElement

/**
 *
 */
internal class ServicesParser : SoapResponseParser<List<ServiceInformation>>() {

    override fun parseBody(body: XmlElement): List<ServiceInformation> {
        val result = requireNotNull(
            body.child(DEVICE_NS, "GetServicesResponse"),
        ) { "Invalid ONVIF services response." }

        return result
            .children(DEVICE_NS, "Service")
            .map(::parseService)
    }

    private fun parseService(element: XmlElement): ServiceInformation {
        val namespace = requireNotNull(
            element.child(DEVICE_NS, "Namespace"),
        ).text.trim()

        val endpoint = requireNotNull(
            element.child(DEVICE_NS, "XAddr"),
        ).text.trim()

        require(namespace.isNotEmpty())
        require(endpoint.isNotEmpty())

        val version = requireNotNull(
            element.child(DEVICE_NS, "Version"),
        )

        return ServiceInformation(
            namespace = namespace,
            endpoint = endpoint,
            version = ServiceVersion(
                major = parseVersionNumber(version, "Major"),
                minor = parseVersionNumber(version, "Minor"),
            ),
        )
    }

    private fun parseVersionNumber(
        element: XmlElement,
        name: String,
    ): Int {
        val number = requireNotNull(
            element.child(SCHEMA_NS, name)
                ?.text
                ?.trim()
                ?.toIntOrNull(),
        ) {
            "Invalid service version: $name"
        }

        require(number >= 0)

        return number
    }

    private companion object {
        const val DEVICE_NS = "http://www.onvif.org/ver10/device/wsdl"
        const val SCHEMA_NS = "http://www.onvif.org/ver10/schema"
    }
}
