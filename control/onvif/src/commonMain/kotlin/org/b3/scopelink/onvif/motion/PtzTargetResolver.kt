package org.b3.scopelink.onvif.motion

import io.ktor.http.Url
import org.b3.scopelink.device.Credential
import org.b3.scopelink.onvif.service.device.DeviceService
import org.b3.scopelink.onvif.service.device.ServicesParser
import org.b3.scopelink.onvif.service.media.MediaProfilesParser
import org.b3.scopelink.onvif.service.media.MediaService

/**
 * Discovers the endpoint and profile required
 * for ONVIF PTZ operations.
 */
internal class PtzTargetResolver(
    private val deviceService: DeviceService,
    private val mediaService: MediaService,
) {

    suspend fun resolve(
        deviceEndpoint: String,
        credential: Credential?
    ): PtzTarget? {
        val services = ServicesParser.parse(
            deviceService.getServices(
                endpoint = deviceEndpoint,
                credential = credential,
            ),
        )

        val ptzEndpoint = services
            .firstOrNull { it.namespace == PTZ_NS }
            ?.endpoint
            ?: return null

        val mediaEndpoint = requireNotNull(
            services
                .firstOrNull { it.namespace == MEDIA_NS }
                ?.endpoint,
        ) {
            "ONVIF Media service is missing."
        }

        validateEndpoint(deviceEndpoint, ptzEndpoint)
        validateEndpoint(deviceEndpoint, mediaEndpoint)

        val profiles = MediaProfilesParser.parse(
            mediaService.getProfiles(
                endpoint = mediaEndpoint,
                credential = credential,
            ),
        )

        val profile = profiles
            .firstOrNull { it.ptzConfigurationToken != null }
            ?: return null

        return PtzTarget(
            endpoint = ptzEndpoint,
            profileToken = profile.token,
            configurationToken = requireNotNull(profile.ptzConfigurationToken),
        )
    }

    private fun validateEndpoint(
        deviceEndpoint: String,
        discoveredEndpoint: String,
    ) {
        val device = Url(deviceEndpoint)
        val discovered = Url(discoveredEndpoint)

        require(
            device.host.equals(discovered.host, ignoreCase = true)
                    && device.protocol == discovered.protocol,
        ) {
            "Unexpected ONVIF service endpoint."
        }
    }

    private companion object {
        const val MEDIA_NS = "http://www.w3.org/ver10/media/wsdl"
        const val PTZ_NS = "http://www.w3.org/ver20/ptz/wsdl"
    }
}
