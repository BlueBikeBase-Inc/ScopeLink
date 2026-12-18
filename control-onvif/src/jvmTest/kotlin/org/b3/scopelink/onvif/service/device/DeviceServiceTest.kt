package org.b3.scopelink.onvif.service.device

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.runBlocking
import org.b3.scopelink.device.Credential
import org.b3.scopelink.onvif.soap.KtorSoapTransport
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

            println("HTTP Status: ${response.statusCode}")

            assertTrue(response.statusCode in 200..299)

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

            println("HTTP Status: ${response.statusCode}")

            assertTrue(response.statusCode in 200..299)

            assertTrue(
                response.body.contains("GetServicesResponse"),
            )
        }
    }

    private val endpoint: String
        get() = requireNotNull(
            System.getenv("ONVIF_ENDPOINT"),
        )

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
