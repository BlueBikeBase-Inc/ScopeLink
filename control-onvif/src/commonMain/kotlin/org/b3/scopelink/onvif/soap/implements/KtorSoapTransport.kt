package org.b3.scopelink.onvif.soap.implements

import io.ktor.client.*
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import org.b3.scopelink.onvif.http.HttpStatus
import org.b3.scopelink.onvif.soap.AbstractIoSoapTransport
import org.b3.scopelink.onvif.soap.SoapResponse

/**
 * Implements SOAP communication using the externally
 * provided Ktor HttpClient.
 */
internal class KtorSoapTransport(
    private val client: HttpClient,
) : AbstractIoSoapTransport() {
    override suspend fun execute(endpoint: String, action: String, envelope: String): SoapResponse {
        val response = client.post(endpoint) {
            expectSuccess = false

            contentType(
                ContentType("application", "soap+xml")
                    .withParameter("charset", "utf-8")
                    .withParameter("action", action),
            )
            setBody(envelope)
        }

        return SoapResponse(
            httpStatus = HttpStatus(response.status.value),
            body = response.bodyAsText(),
        )
    }
}
