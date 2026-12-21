package org.b3.scopelink.onvif.service.media

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import kotlinx.coroutines.runBlocking
import org.b3.scopelink.device.Credential
import org.b3.scopelink.device.Device
import org.b3.scopelink.onvif.endpoint.EndpointResolver
import org.b3.scopelink.onvif.service.device.DeviceService
import org.b3.scopelink.onvif.service.device.ServicesParser
import org.b3.scopelink.onvif.soap.implements.KtorSoapTransport
import org.b3.scopelink.profile.ProfileLevel
import org.b3.scopelink.profile.ProfileResolver
import org.b3.scopelink.profile.TomlProfileProvider
import org.junit.Assume.assumeTrue
import java.net.URI
import kotlin.test.Test
import kotlin.test.assertTrue

class MediaServiceTest {

    @Test
    fun testGetProfiles(): Unit = runBlocking {
        assumeTrue(
            System.getenv("SCOPELINK_REAL_DEVICE") == "1",
        )

        val device = Device(
            host = requireNotNull(
                System.getenv("ONVIF_HOST"),
            ) { "ONVIF_HOST is not configured." },
            profileLevel = ProfileLevel.Model(
                vendorId = "tp-link",
                modelId = System.getenv("ONVIF_MODEL") ?: "c210",
            ),
        )

        val credential = Credential(
            username = requireNotNull(
                System.getenv("ONVIF_USERNAME"),
            ),
            password = requireNotNull(
                System.getenv("ONVIF_PASSWORD"),
            ),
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

            val services = ServicesParser.parse(
                deviceService.getServices(
                    endpoint = deviceEndpoint,
                    credential = credential,
                ),
            )

            val mediaEndpoint = requireNotNull(
                services.firstOrNull {
                    it.namespace == MEDIA_NS
                },
            ) {
                "ONVIF Media Service not found."
            }.endpoint

            // Send credentials only to the intended test camera.
            val target = URI(mediaEndpoint)
            require(
                target.host == device.host &&
                        target.scheme == "http" &&
                        target.userInfo == null
            )

            println("Media Endpoint: $mediaEndpoint")

            val response = mediaService.getProfiles(
                endpoint = mediaEndpoint,
                credential = credential,
            )

            val profiles = MediaProfilesParser.parse(response)

            profiles.forEach(::println)

            assertTrue(profiles.isNotEmpty())

            println("HTTP Status: ${response.httpStatus.code}")
            println(response.body)

            assertTrue(response.httpStatus.isSuccess)

            assertTrue(
                response.body.contains("GetProfilesResponse"),
            )
        }
    }

    private companion object {
        const val MEDIA_NS = "http://www.onvif.org/ver10/media/wsdl"
    }
}
