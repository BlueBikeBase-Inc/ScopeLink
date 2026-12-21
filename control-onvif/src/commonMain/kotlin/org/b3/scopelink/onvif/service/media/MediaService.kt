package org.b3.scopelink.onvif.service.media

import org.b3.scopelink.device.Credential
import org.b3.scopelink.onvif.soap.SoapRequest
import org.b3.scopelink.onvif.soap.SoapResponse
import org.b3.scopelink.onvif.soap.SoapTransport

/**
 * Provides operations defined by the ONVIF Media Service.
 */
internal class MediaService(
    private val transport: SoapTransport,
) {

    /**
     * Retrieves the media profiles configured on the target device.
     */
    suspend fun getProfiles(
        endpoint: String,
        credential: Credential?,
    ): SoapResponse = transport(
        request = SoapRequest(
            endpoint = endpoint,
            action = "$NAMESPACE/GetProfiles",
            credential = credential,
            body = """
                <trt:GetProfiles xmlns:trt="$NAMESPACE" />
            """.trimIndent(),
        ),
    )

    private companion object {
        const val NAMESPACE = "http://www.onvif.org/ver10/media/wsdl"
    }
}
