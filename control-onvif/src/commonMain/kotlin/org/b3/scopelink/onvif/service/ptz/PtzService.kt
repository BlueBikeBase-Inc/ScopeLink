package org.b3.scopelink.onvif.service.ptz

import org.b3.scopelink.device.Credential
import org.b3.scopelink.onvif.soap.SoapRequest
import org.b3.scopelink.onvif.soap.SoapResponse
import org.b3.scopelink.onvif.soap.SoapTransport
import org.b3.scopelink.onvif.xml.escapeXmlText

/**
 * Provides operations defined by the ONVIF PTZ Service.
 */
internal class PtzService(
    private val transport: SoapTransport,
) {

    /**
     * Retrieves the supported coordinate spaces and
     * configuration options for a PTZ configuration.
     */
    suspend fun getConfigurationOptions(
        endpoint: String,
        credential: Credential?,
        configurationToken: String,
    ): SoapResponse = transport(
        request = SoapRequest(
            endpoint = endpoint,
            action = "$PTZ_NS/GetConfigurationOptions",
            credential = credential,
            body = """
                <tptz:GetConfigurationOptions xmlns:tptz="$PTZ_NS">
                    <tptz:ConfigurationToken>${escapeXmlText(configurationToken)}</tptz:ConfigurationToken>
                </tptz:GetConfigurationOptions>
            """.trimIndent(),
        ),
    )

    /**
     * Initiates continuous pan and tilt movement
     * using the specified velocity and timeout.
     */
    suspend fun continuousMove(
        endpoint: String,
        credential: Credential?,
        profileToken: String,
        pan: Float,
        tilt: Float,
        space: String,
        timeoutSeconds: Int,
    ): SoapResponse {
        require(pan.isFinite() && tilt.isFinite())
        require(timeoutSeconds > 0)

        val spaceAttribute = escapeXmlText(space)
            .replace("\"", "&quot;")

        return transport(
            request = SoapRequest(
                endpoint = endpoint,
                action = "$PTZ_NS/ContinuousMove",
                credential = credential,
                body = """
                    <tptz:ContinuousMove
                        xmlns:tptz="$PTZ_NS"
                        xmlns:tt="$SCHEMA_NS">
                        
                        <tptz:ProfileToken>${escapeXmlText(profileToken)}</tptz:ProfileToken>
                        <tptz:Velocity>
                            <tt:PanTilt
                                x="$pan"
                                y="$tilt"
                                space="$spaceAttribute" />
                        </tptz:Velocity>
                        <tptz:Timeout>PT${timeoutSeconds}S</tptz:Timeout>
                    </tptz:ContinuousMove>
                """.trimIndent()
            ),
        )
    }

    /**
     * Stops the specified PTZ movements.
     */
    suspend fun stop(
        endpoint: String,
        credential: Credential?,
        profileToken: String,
        panTilt: Boolean = true,
        zoom: Boolean = false,
    ): SoapResponse = transport(
        request = SoapRequest(
            endpoint = endpoint,
            action = "$PTZ_NS/Stop",
            credential = credential,
            body = """
                <tptz:Stop xmlns:tptz="$PTZ_NS">
                    <tptz:ProfileToken>${escapeXmlText(profileToken)}</tptz:ProfileToken>
                    <tptz:PanTilt>$panTilt</tptz:PanTilt>
                    <tptz:Zoom>$zoom</tptz:Zoom>
                </tptz:Stop>
            """.trimIndent()
        ),
    )

    private companion object {
        const val PTZ_NS = "http://www.onvif.org/ver20/ptz/wsdl"
        const val SCHEMA_NS = "http://www.onvif.org/ver10/schema"
    }
}
