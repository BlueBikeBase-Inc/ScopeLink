package org.b3.scopelink.examples.desktop

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import org.b3.foundation.application.install
import org.b3.foundation.ui.UI
import org.b3.foundation.ui.UiApplication
import org.b3.foundation.ui.jvm.ApplicationMain
import org.b3.scopelink.device.Credential
import org.b3.scopelink.device.CredentialProvider
import org.b3.scopelink.device.Device
import org.b3.scopelink.foundation.ScopeLink
import org.b3.scopelink.profile.ProfileLevel
import org.b3.scopelink.profile.TomlProfileProvider

fun main(args: Array<String>) {

    val devices = listOf(
        Device(
            host = "192.168.11.6",
            profileLevel = ProfileLevel.Model(
                vendorId = "tp-link",
                modelId = "c210",
            ),
            credentialRef = "c210",
        ),
        Device(
            host = "192.168.11.106",
            profileLevel = ProfileLevel.Model(
                vendorId = "tp-link",
                modelId = "c250",
            ),
            credentialRef = "c250",
        ),
    )

    val credentials = mapOf(
        "c210" to loadCredential("C210"),
        "c250" to loadCredential("C250"),
    )

    val client = HttpClient(CIO) {
        expectSuccess = false
        followRedirects = false

        install(HttpTimeout) {
            requestTimeoutMillis = 10_000
            connectTimeoutMillis = 5_000
        }
    }

    try {
        UiApplication.install(ScopeLink) {
            httpClient = client
            profileProvider = TomlProfileProvider()

            credentialProvider = CredentialProvider { ref ->
                credentials[ref]
            }
        }

        UiApplication.install(UI) {
            view {
                DeviceInformationView(
                    control = UiApplication.get(ScopeLink.key),
                    devices = devices,
                )
            }
        }

        ApplicationMain.main(args)

    } finally {
        client.close()
    }
}

private fun loadCredential(prefix: String): Credential =
    Credential(
        username = requireNotNull(
            System.getenv("${prefix}_USERNAME"),
        ) {
            "${prefix}_USERNAME is not configured."
        },
        password = requireNotNull(
            System.getenv("${prefix}_PASSWORD"),
        ) {
            "${prefix}_PASSWORD is not configured."
        },
    )
