package org.b3.scopelink.onvif

import io.ktor.client.*
import org.b3.scopelink.control.CameraControl
import org.b3.scopelink.control.DeviceInformation
import org.b3.scopelink.device.CredentialProvider
import org.b3.scopelink.device.Device
import org.b3.scopelink.onvif.soap.SOAP_NAMESPACE
import org.b3.scopelink.onvif.soap.implements.KtorSoapTransport
import org.b3.scopelink.onvif.soap.SoapRequest
import org.b3.scopelink.onvif.soap.SoapTransport
import org.b3.scopelink.profile.ProfileProvider
import org.b3.scopelink.profile.ProfileResolver
import org.w3c.dom.Element
import java.net.URI
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Implements camera control using the ONVIF protocol.
 */
class OnvifCameraControl(
    httpClient: HttpClient,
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
        val path = requireNotNull(onvif.path)

        val endpoint = URI(
            "http",
            null,
            device.host,
            port,
            path,
            null,
            null,
        ).toASCIIString()

        val credential = device.credentialRef?.let { ref ->
            requireNotNull(credentialProvider.get(ref)) {
                "Device credential not found."
            }
        }

        val response = transport(
            request = SoapRequest(
                endpoint = endpoint,
                action = "$DEVICE_NS/GetDeviceInformation",
                credential = credential,
                body = """
                    <tds:GetDeviceInformation
                        xmlns:tds="$DEVICE_NS" />
                """.trimIndent()
            ),
        )

        check(response.httpStatus.isSuccess) {
            "ONVIF HTTP error: ${response.httpStatus.code}"
        }

        return parseDeviceInformation(response.body)
    }

    private val transport: SoapTransport = KtorSoapTransport(httpClient)

    private fun parseDeviceInformation(
        xml: String,
    ): DeviceInformation {

        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
            isExpandEntityReferences = false
            isXIncludeAware = false

            setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true,
            )
        }

        val document = factory
            .newDocumentBuilder()
            .parse(xml.byteInputStream())

        check(
            document.getElementsByTagNameNS(
                SOAP_NAMESPACE,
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
        const val DEVICE_NS = "http://www.onvif.org/ver10/device/wsdl"
    }
}
