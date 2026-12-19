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

    val device = Device(
        host = requireNotNull(System.getenv("ONVIF_HOST")),
        profileLevel = ProfileLevel.Model(
            vendorId = "tp-link",
            modelId = System.getenv("ONVIF_MODEL") ?: "c210",
        ),
        credentialRef = "camera",
    )

    val credential = Credential(
        username = requireNotNull(System.getenv("ONVIF_USERNAME")),
        password = requireNotNull(System.getenv("ONVIF_PASSWORD")),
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
                credential.takeIf { ref == "camera" }
            }
        }

        UiApplication.install(UI) {
            view {
                DeviceInformationView(
                    control = UiApplication.get(ScopeLink.key),
                    device = device,
                )
            }
        }

        ApplicationMain.main(args)
    } finally {
        client.close()
    }
}
