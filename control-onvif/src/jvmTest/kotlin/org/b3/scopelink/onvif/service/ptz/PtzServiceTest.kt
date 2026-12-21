package org.b3.scopelink.onvif.service.ptz

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import kotlinx.coroutines.runBlocking
import org.b3.scopelink.device.Credential
import org.b3.scopelink.device.Device
import org.b3.scopelink.onvif.endpoint.EndpointResolver
import org.b3.scopelink.onvif.service.device.DeviceService
import org.b3.scopelink.onvif.service.device.ServicesParser
import org.b3.scopelink.onvif.service.media.MediaProfilesParser
import org.b3.scopelink.onvif.service.media.MediaService
import org.b3.scopelink.onvif.soap.implements.KtorSoapTransport
import org.b3.scopelink.profile.ProfileLevel
import org.b3.scopelink.profile.ProfileResolver
import org.b3.scopelink.profile.TomlProfileProvider
import org.junit.Assume.assumeTrue
import java.net.URI
import kotlin.test.Test
import kotlin.test.assertTrue

class PtzServiceTest {

    @Test
    fun testGetConfigurationOptions(): Unit = runBlocking {

        assumeTrue(
            System.getenv("SCOPELINK_REAL_DEVICE") == "1",
        )

        val device = Device(
            host = requireNotNull(
                System.getenv("ONVIF_HOST"),
            ) {
                "ONVIF_HOST is not configured."
            },
            profileLevel = ProfileLevel.Model(
                vendorId = "tp-link",
                modelId = System.getenv("ONVIF_MODEL") ?: "c210",
            ),
        )

        val credential = Credential(
            username = requireNotNull(
                System.getenv("ONVIF_USERNAME"),
            ) {
                "ONVIF_USERNAME is not configured."
            },
            password = requireNotNull(
                System.getenv("ONVIF_PASSWORD"),
            ) {
                "ONVIF_PASSWORD is not configured."
            },
        )

        val profile = ProfileResolver().resolve(
            level = device.profileLevel,
            provider = TomlProfileProvider(),
        )

        val deviceEndpoint = EndpointResolver()
            .resolveDeviceService(
                device = device,
                profile = profile,
            )

        HttpClient(CIO) {
            expectSuccess = false
            followRedirects = false
        }.use { client ->

            val transport = KtorSoapTransport(client)

            val deviceService = DeviceService(transport)
            val mediaService = MediaService(transport)
            val ptzService = PtzService(transport)

            // Discover available ONVIF services.
            val services = ServicesParser.parse(
                deviceService.getServices(
                    endpoint = deviceEndpoint,
                    credential = credential,
                ),
            )

            // Resolve the Media Service endpoint.
            val mediaEndpoint = requireNotNull(
                services.firstOrNull {
                    it.namespace == MEDIA_NS
                },
            ) {
                "ONVIF Media Service not found."
            }.endpoint

            validateEndpoint(
                endpoint = mediaEndpoint,
                host = device.host,
            )

            // Resolve the PTZ Service endpoint.
            val ptzEndpoint = requireNotNull(
                services.firstOrNull {
                    it.namespace == PTZ_NS
                },
            ) {
                "ONVIF PTZ Service not found."
            }.endpoint

            validateEndpoint(
                endpoint = ptzEndpoint,
                host = device.host,
            )

            // Retrieve available media profiles.
            val profiles = MediaProfilesParser.parse(
                mediaService.getProfiles(
                    endpoint = mediaEndpoint,
                    credential = credential,
                ),
            )

            // Select a profile with PTZ configuration.
            val ptzProfile = requireNotNull(
                profiles.firstOrNull {
                    it.ptzConfigurationToken != null
                },
            ) {
                "PTZ-enabled media profile not found."
            }

            val configurationToken = requireNotNull(
                ptzProfile.ptzConfigurationToken,
            )

            println("Media Endpoint: $mediaEndpoint")
            println("PTZ Endpoint: $ptzEndpoint")
            println("Profile Token: ${ptzProfile.token}")
            println("Configuration Token: $configurationToken")

            // Retrieve PTZ configuration options.
            val response = ptzService.getConfigurationOptions(
                endpoint = ptzEndpoint,
                credential = credential,
                configurationToken = configurationToken,
            )

            (val spaces, val timeout) = PtzConfigurationOptionsParser.parse(response)

            println("Absolute: ${spaces.absolutePanTilt}")
            println("Relative: ${spaces.relativePanTilt}")
            println("Continuous: ${spaces.continuousPanTilt}")
            println("Timeout: $timeout")

            assertTrue(spaces.continuousPanTilt.isNotEmpty())

            println("HTTP Status: ${response.httpStatus.code}")
            println(response.body)

            assertTrue(response.httpStatus.isSuccess)

            assertTrue(
                response.body
                    .contains("GetConfigurationOptionsResponse"),
            )
        }
    }

    private fun validateEndpoint(
        endpoint: String,
        host: String,
    ) {
        val uri = URI(endpoint)

        require(
            uri.host == host &&
                    uri.scheme == "http" &&
                    uri.userInfo == null,
        ) {
            "Unexpected ONVIF service endpoint."
        }
    }

    private companion object {
        const val MEDIA_NS = "http://www.onvif.org/ver10/media/wsdl"
        const val PTZ_NS = "http://www.onvif.org/ver20/ptz/wsdl"
    }
}
