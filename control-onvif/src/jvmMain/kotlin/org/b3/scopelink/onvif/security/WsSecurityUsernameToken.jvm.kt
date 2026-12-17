package org.b3.scopelink.onvif.security

import org.b3.scopelink.device.Credential
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Base64

internal actual object WsSecurityUsernameToken {
    actual fun create(credential: Credential): String {
        val nonce = ByteArray(16)
            .also { random.nextBytes(it) }

        val created = Instant.now()
            .truncatedTo(ChronoUnit.SECONDS)
            .toString()

        val digest = MessageDigest
            .getInstance("SHA-1")
            .apply {
                update(nonce)
                update(created.encodeToByteArray())
            }
            .digest(credential.password.encodeToByteArray())

        val encoder = Base64.getEncoder()
        val encodedNonce = encoder.encodeToString(nonce)
        val encodedDigest = encoder.encodeToString(digest)

        val username = credential.username
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")

        return """
            <wsse:Security
                xmlns:wsse="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd"
                xmlns:wsu="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd">

                <wsse:UsernameToken>
                    <wsse:Username>$username</wsse:Username>

                    <wsse:Password Type="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordDigest">$encodedDigest</wsse:Password>

                    <wsse:Nonce EncodingType="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-soap-message-security-1.0#Base64Binary">$encodedNonce</wsse:Nonce>

                    <wsu:Created>$created</wsu:Created>
                </wsse:UsernameToken>

            </wsse:Security>
        """.trimIndent()
    }

    private val random = SecureRandom()
}
