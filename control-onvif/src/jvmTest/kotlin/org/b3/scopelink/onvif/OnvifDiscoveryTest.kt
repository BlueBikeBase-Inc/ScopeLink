package org.b3.scopelink.onvif

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.runBlocking
import org.b3.scopelink.device.Credential
import org.b3.scopelink.onvif.security.WsSecurityUsernameToken
import org.junit.Assume.assumeTrue
import kotlin.test.Test

class OnvifDiscoveryTest {

    @Test
    fun getServices() = runBlocking {

        assumeTrue(
            System.getenv("SCOPELINK_REAL_DEVICE") == "1"
        )

        val host = requireNotNull(
            System.getenv("CAMERA_HOST")
        )

        val credential = Credential(
            username = requireNotNull(
                System.getenv("CAMERA_USERNAME")
            ),
            password = requireNotNull(
                System.getenv("CAMERA_PASSWORD")
            ),
        )

        val securityHeader =
            WsSecurityUsernameToken.create(credential)

        HttpClient(CIO) {

            followRedirects = false
            expectSuccess = false

            install(HttpTimeout) {
                requestTimeoutMillis = 10_000
            }

        }.use { httpClient ->

            val response = httpClient.post(
                "http://$host:2020/onvif/device_service"
            ) {

                contentType(
                    ContentType.parse(
                        "application/soap+xml; charset=utf-8; " +
                                "action=\"$DEVICE_NS/GetServices\""
                    )
                )

                setBody(
                    """
                    <s:Envelope
                        xmlns:s="$SOAP_NS"
                        xmlns:tds="$DEVICE_NS">

                        <s:Header>
                            $securityHeader
                        </s:Header>

                        <s:Body>
                            <tds:GetServices>
                                <tds:IncludeCapability>
                                    false
                                </tds:IncludeCapability>
                            </tds:GetServices>
                        </s:Body>

                    </s:Envelope>
                    """.trimIndent()
                )
            }

            println("HTTP Status: ${response.status}")
            println(response.bodyAsText())

            check(response.status.value in 200..299)
        }
    }

    private companion object {
        const val SOAP_NS = "http://www.w3.org/2003/05/soap-envelope"
        const val DEVICE_NS = "http://www.onvif.org/ver10/device/wsdl"
    }
}
