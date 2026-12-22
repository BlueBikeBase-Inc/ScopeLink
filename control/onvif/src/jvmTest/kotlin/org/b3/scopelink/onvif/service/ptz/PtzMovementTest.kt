package org.b3.scopelink.onvif.service.ptz

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.HttpTimeout
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.b3.scopelink.device.Credential
import org.b3.scopelink.device.Device
import org.b3.scopelink.onvif.endpoint.EndpointResolver
import org.b3.scopelink.onvif.service.device.DeviceService
import org.b3.scopelink.onvif.service.device.ServicesParser
import org.b3.scopelink.onvif.service.media.MediaProfilesParser
import org.b3.scopelink.onvif.service.media.MediaService
import org.b3.scopelink.onvif.soap.SoapResponse
import org.b3.scopelink.onvif.soap.SoapResponseHandler
import org.b3.scopelink.onvif.soap.implements.KtorSoapTransport
import org.b3.scopelink.profile.ProfileLevel
import org.b3.scopelink.profile.ProfileResolver
import org.b3.scopelink.profile.TomlProfileProvider
import org.junit.Assume.assumeTrue
import java.net.URI
import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.time.Duration.Companion.milliseconds

class PtzMovementTest {

    @Test
    fun testContinuousMoveAndStop(): Unit = runBlocking {

        assumeTrue(
            System.getenv("SCOPELINK_REAL_DEVICE") == "1" &&
                    System.getenv("SCOPELINK_REAL_MOVEMENT") == "1",
        )

        val device = Device(
            host = requireNotNull(
                System.getenv("ONVIF_HOST"),
            ),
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

            install(HttpTimeout) {
                requestTimeoutMillis = 5_000
            }
        }.use { client ->

            val transport = KtorSoapTransport(client)

            val deviceService = DeviceService(transport)
            val mediaService = MediaService(transport)
            val ptzService = PtzService(transport)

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
            ).endpoint

            val ptzEndpoint = requireNotNull(
                services.firstOrNull {
                    it.namespace == PTZ_NS
                },
            ).endpoint

            validateEndpoint(mediaEndpoint, device.host)
            validateEndpoint(ptzEndpoint, device.host)

            val profiles = MediaProfilesParser.parse(
                mediaService.getProfiles(
                    endpoint = mediaEndpoint,
                    credential = credential,
                ),
            )

            val ptzProfile = requireNotNull(
                profiles.firstOrNull {
                    it.ptzConfigurationToken != null
                },
            )

            val options = PtzConfigurationOptionsParser.parse(
                ptzService.getConfigurationOptions(
                    endpoint = ptzEndpoint,
                    credential = credential,
                    configurationToken = requireNotNull(
                        ptzProfile.ptzConfigurationToken,
                    ),
                ),
            )

            // Select the reported generic velocity space.
            val space = requireNotNull(
                options.spaces.continuousPanTilt.firstOrNull {
                    it.uri == VELOCITY_SPACE
                },
            )

            val pan = 0.3f
            val tilt = 0.0f
            val timeoutSeconds = 1

            // Validate movement parameters.
            require(pan in space.xRange.min..space.xRange.max)
            require(tilt in space.yRange.min..space.yRange.max)

            val timeout = requireNotNull(options.timeout)
            val duration = Duration.ofSeconds(timeoutSeconds.toLong())

            require(
                duration >= Duration.parse(timeout.min) &&
                        duration <= Duration.parse(timeout.max),
            )

            var movementFailure: Throwable? = null

            try {
                println("Starting continuous movement...")

                val response = ptzService.continuousMove(
                    endpoint = ptzEndpoint,
                    credential = credential,
                    profileToken = ptzProfile.token,
                    pan = pan,
                    tilt = tilt,
                    space = space.uri,
                    timeoutSeconds = timeoutSeconds,
                )

                assertResponse(
                    response = response,
                    name = "ContinuousMoveResponse",
                )

                println("ContinuousMove accepted.")

                delay(700.milliseconds)

            } catch (e: Throwable) {
                movementFailure = e
                throw e
            } finally {
                withContext(NonCancellable) {
                    try {
                        println("Stopping movement...")

                        val response = ptzService.stop(
                            endpoint = ptzEndpoint,
                            credential = credential,
                            profileToken = ptzProfile.token,
                            panTilt = true,
                            zoom = false,
                        )

                        assertResponse(
                            response = response,
                            name = "StopResponse",
                        )

                        println("Stop accepted.")

                    } catch (e: Throwable) {
                        val original = movementFailure

                        if (original != null) {
                            original.addSuppressed(e)
                        } else {
                            throw e
                        }
                    }
                }
            }
        }
    }

    private fun assertResponse(
        response: SoapResponse,
        name: String,
    ) {
        val body = SoapResponseHandler.handle(response)

        assertNotNull(
            body.child(PTZ_NS, name),
            "Expected SOAP response: $name",
        )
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
        const val MEDIA_NS =
            "http://www.onvif.org/ver10/media/wsdl"

        const val PTZ_NS =
            "http://www.onvif.org/ver20/ptz/wsdl"

        const val VELOCITY_SPACE =
            "http://www.onvif.org/ver10/tptz/PanTiltSpaces/VelocityGenericSpace"
    }
}
