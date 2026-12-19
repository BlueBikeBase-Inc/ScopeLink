package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.security.WsSecurityUsernameToken

internal abstract class AbstractSoapTransport : SoapTransport {
    final override suspend operator fun invoke(request: SoapRequest): SoapResponse {
        val securityHeader = request.credential
            ?.let { WsSecurityUsernameToken.create(it) }
            .orEmpty()

        val envelope = """
            <s:Envelope xmlns:s="$SOAP_NAMESPACE">
                <s:Header>$securityHeader</s:Header>
                <s:Body>${request.body}</s:Body>
            </s:Envelope>
        """.trimIndent()

        return exchange(
            endpoint = request.endpoint,
            action = request.action,
            envelope = envelope,
        )
    }

    protected abstract suspend fun exchange(
        endpoint: String,
        action: String,
        envelope: String,
    ): SoapResponse
}
