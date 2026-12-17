package org.b3.scopelink.onvif

import io.ktor.client.request.*
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.b3.scopelink.control.CameraControl
import org.b3.scopelink.control.DeviceInformation
import org.b3.scopelink.device.CredentialProvider
import org.b3.scopelink.device.Device
import org.b3.scopelink.onvif.http.HttpClientFactory
import org.b3.scopelink.onvif.security.WsSecurityUsernameToken
import org.b3.scopelink.profile.ProfileProvider
import org.b3.scopelink.profile.ProfileResolver
import org.w3c.dom.Element
import java.net.URI
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Implements camera control using the ONVIF protocol.
 */
class OnvifCameraControl(
    private val profileProvider: ProfileProvider,
    private val credentialProvider: CredentialProvider,
    private val profileResolver: ProfileResolver = ProfileResolver(),
): CameraControl {
    override suspend fun getInformation(device: Device): DeviceInformation {
        val profile = profileResolver.resolve(
            device.profileLevel,
            profileProvider,
        )

        val onvif = requireNotNull(profile.fields.onvif) {
            "ONVIF configuration is not defined yet."
        }

        val port = requireNotNull(onvif.port)
        val path = requireNotNull(onvif.deviceServicePath)

        val endpoint = URI(
            "http",
            null,
            device.host,
            port,
            path,
            null,
            null,
        ).toASCIIString()

        println("ONVIF endpoint: $endpoint")

        val credential = device.credentialRef?.let { ref ->
            requireNotNull(credentialProvider.get(ref)) {
                "Device credential not found."
            }
        }

        val securityHeader = credential
            ?.let { WsSecurityUsernameToken.create(it) }
            .orEmpty()

        val client = HttpClientFactory.create(credential)

        client.use { client ->
            val response = client.post(endpoint) {
                contentType(
                    ContentType.parse(
                        "application/soap+xml; charset=utf-8; " +
                                "action=\"$DEVICE_NS/GetDeviceInformation\"",
                    ),
                )

                setBody(
                    """
                        <?xml version="1.0" encoding="utf-8"?>
                        <s:Envelope
                            xmlns:s="$SOAP_NS"
                            xmlns:tds="$DEVICE_NS">
                            
                            <s:Header>$securityHeader</s:Header>
                            <s:Body>
                                <tds:GetDeviceInformation />
                            </s:Body>
                        </s:Envelope>
                    """.trimIndent(),
                )
            }

            val responseXml = response.bodyAsText()

            println("HTTP Status: ${response.status}")

            if (response.status.value !in 200..299) {
                println("SOAP Error Response:")
                println(responseXml)
            }

            check(response.status.value in 200..299) {
                "ONVIF HTTP error: ${response.status.value}"
            }

            return parseDeviceInformation(responseXml)
        }
    }

    private fun parseDeviceInformation(
        xml: String,
    ): DeviceInformation {

        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
            setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true,
            )
            isExpandEntityReferences = false
            isXIncludeAware = false
        }

        val document = factory
            .newDocumentBuilder()
            .parse(xml.byteInputStream())

        check(
            document.getElementsByTagNameNS(
                SOAP_NS,
                "Fault",
            ).length == 0,
        ) {
            "ONVIF SOAP Fault."
        }

        val result = document.getElementsByTagNameNS(
            DEVICE_NS,
            "GetDeviceInformationResponse",
        ).item(0) as? Element
            ?: error("Invalid ONVIF device information response.")

        fun value(name: String): String? =
            result.getElementsByTagNameNS(
                DEVICE_NS,
                name,
            ).item(0)?.textContent
                ?.trim()
                ?.takeIf { it.isNotEmpty() }

        return DeviceInformation(
            manufacturer = value("Manufacturer"),
            model = value("Model"),
            firmwareVersion = value("FirmwareVersion"),
            serialNumber = value("SerialNumber"),
            hardwareId = value("HardwareId"),
        )
    }

    private companion object {
        const val SOAP_NS = "http://www.w3.org/2003/05/soap-envelope"
        const val DEVICE_NS = "http://www.onvif.org/ver10/device/wsdl"
    }
}
