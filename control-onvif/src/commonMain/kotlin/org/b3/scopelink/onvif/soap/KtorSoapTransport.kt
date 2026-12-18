package org.b3.scopelink.onvif.soap

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import org.b3.scopelink.onvif.security.WsSecurityUsernameToken

/**
 * Implements SOAP communication using the externally
 * provided Ktor HttpClient.
 */
internal class KtorSoapTransport(
    private val client: HttpClient,
) : SoapTransport {
    override suspend operator fun invoke(request: SoapRequest): SoapResponse {
        val securityHeader = request.credential
            ?.let { WsSecurityUsernameToken.create(it) }
            .orEmpty()

        val envelope = """
            <s:Envelope xmlns:s="http://www.w3.org/2003/05/soap-envelope">
                <s:Header>$securityHeader</s:Header>
                <s:Body>${request.body}</s:Body>
            </s:Envelope>
        """.trimIndent()

        val response = client.post(request.endpoint) {
            contentType(
                ContentType("application", "soap+xml")
                    .withParameter("charset", "utf-8")
                    .withParameter("action", request.action),
            )
            setBody(envelope)
        }

        return SoapResponse(
            statusCode = response.status.value,
            body = response.bodyAsText(),
        )
    }
}
