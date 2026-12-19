package org.b3.scopelink.onvif.service.device

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.runBlocking
import org.b3.scopelink.device.Credential
import org.b3.scopelink.device.Device
import org.b3.scopelink.onvif.endpoint.EndpointResolver
import org.b3.scopelink.onvif.soap.implements.KtorSoapTransport
import org.b3.scopelink.profile.ProfileLevel
import org.b3.scopelink.profile.ProfileResolver
import org.b3.scopelink.profile.TomlProfileProvider
import kotlin.test.Test

class DeviceServiceTest {
    @Test
    fun testGetDeviceInformation(): Unit = runBlocking {
        val client = HttpClient(CIO) {
            expectSuccess = false
            followRedirects = false
        }

        try {
            val transport = KtorSoapTransport(client)
            val service = DeviceService(transport)

            val response = service.getDeviceInformation(
                endpoint = endpoint,
                credential = credential,
            )

            println("HTTP Status: ${response.httpStatus.code}")

            assertTrue(response.httpStatus.isSuccess)

            assertTrue(
                response.body.contains(
                    "GetDeviceInformationResponse",
                ),
            )
        } finally {
            client.close()
        }
    }

    @Test
    fun testGetServices(): Unit = runBlocking {
        HttpClient(CIO) {
            expectSuccess = false
            followRedirects = false
        }.use { client ->
            val transport = KtorSoapTransport(client)
            val service = DeviceService(transport)

            val response = service.getServices(
                endpoint = endpoint,
                credential = credential,
                includeCapability = false,
            )

            println("HTTP Status: ${response.httpStatus.code}")

            assertTrue(response.httpStatus.isSuccess)

            assertTrue(
                response.body.contains("GetServicesResponse"),
            )
        }
    }

    private val endpoint: String
        get() {
            val device = Device(
                host = requireNotNull(
                    System.getenv("ONVIF_HOST"),
                ),
                profileLevel = ProfileLevel.Model(
                    vendorId = "tp-link",
                    modelId = "c210",
                ),
            )

            val profile = ProfileResolver().resolve(
                level = device.profileLevel,
                provider = TomlProfileProvider(),
            )

            return EndpointResolver()
                .resolveDeviceService(
                    device = device,
                    profile = profile,
                )
        }

    private val credential: Credential
        get() = Credential(
            username = requireNotNull(
                System.getenv("ONVIF_USERNAME"),
            ),
            password = requireNotNull(
                System.getenv("ONVIF_PASSWORD"),
            ),
        )
}
