package org.b3.scopelink.onvif.service.device

import org.b3.scopelink.device.Credential
import org.b3.scopelink.onvif.soap.SoapRequest
import org.b3.scopelink.onvif.soap.SoapResponse
import org.b3.scopelink.onvif.soap.SoapTransport

/**
 * Provides operations defined by the ONVIF Device Service.
 */
internal class DeviceService(
    private val transport: SoapTransport,
) {

    /**
     * Retrieves identification information from the target device.
     */
    suspend fun getDeviceInformation(
        endpoint: String,
        credential: Credential?,
    ): SoapResponse = transport(
        request = SoapRequest(
            endpoint = endpoint,
            action = "$NAMESPACE/GetDeviceInformation",
            credential = credential,
            body = """
                <tds:GetDeviceInformation xmlns:tds="$NAMESPACE" />
            """.trimIndent(),
        ),
    )

    /**
     * Retrieves the services supported by the target device,
     * including their endpoints and protocol versions.
     *
     * @param includeCapability Whether to include service capabilities.
     */
    suspend fun getServices(
        endpoint: String,
        credential: Credential?,
        includeCapability: Boolean = false,
    ): SoapResponse = transport(
        request = SoapRequest(
            endpoint = endpoint,
            action = "$NAMESPACE/GetServices",
            credential = credential,
            body = """
                <tds:GetServices xmlns:tds="$NAMESPACE">
                    <tds:IncludeCapability>$includeCapability</tds:IncludeCapability>
                </tds:GetServices>
            """.trimIndent(),
        ),
    )

    private companion object {
        const val NAMESPACE = "http://www.onvif.org/ver10/device/wsdl"
    }
}
