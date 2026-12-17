package org.b3.scopelink.onvif.http

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.DigestAuthCredentials
import io.ktor.client.plugins.auth.providers.digest
import org.b3.scopelink.device.Credential

/**
 * Creates HTTP clients configured ONVIF communication.
 */
internal object HttpClientFactory {

    fun create(
        credential: Credential? = null,
    ): HttpClient = HttpClient(CIO) {

        followRedirects = false
        expectSuccess = false


        install(HttpTimeout) {
            requestTimeoutMillis = 10_000
            connectTimeoutMillis = 5_000
            socketTimeoutMillis = 5_000
        }

        if (credential != null) {

            install(Auth) {
                digest {
                    credentials {
                        DigestAuthCredentials(
                            username = credential.username,
                            password = credential.password,
                        )
                    }
                }
            }
        }
    }
}
