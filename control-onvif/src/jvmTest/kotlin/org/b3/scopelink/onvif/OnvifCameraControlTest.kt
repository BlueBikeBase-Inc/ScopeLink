package org.b3.scopelink.onvif

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.coroutines.runBlocking

import org.b3.scopelink.device.Device
import org.b3.scopelink.device.Credential
import org.b3.scopelink.profile.ProfileLevel
import org.b3.scopelink.profile.TomlProfileProvider

import kotlin.test.Test
import kotlin.test.assertEquals

class OnvifCameraControlTest {

    @Test
    fun getDeviceInformation() = runBlocking {

        if (System.getenv("SCOPELINK_REAL_DEVICE") != "1") {
            return@runBlocking
        }

        val host = requireNotNull(System.getenv("CAMERA_HOST"))
        val model = requireNotNull(System.getenv("CAMERA_MODEL"))
        val username = requireNotNull(System.getenv("CAMERA_USERNAME"))
        val password = requireNotNull(System.getenv("CAMERA_PASSWORD"))

        val device = Device(
            host = host,
            profileLevel = ProfileLevel.Model(
                vendorId = "tp-link",
                modelId = model,
            ),
            credentialRef = "test-camera",
        )

        val control = OnvifCameraControl(
            httpClient = HttpClient(CIO),
            profileProvider = TomlProfileProvider(),
            credentialProvider = { ref ->
                if (ref == "test-camera") {
                    Credential(username, password)
                } else {
                    null
                }
            },
        )

        java.net.Socket().use { socket ->
            socket.connect(
                java.net.InetSocketAddress(host, 2020),
                3000,
            )

            println("Gradle JVM TCP connection: OK")
        }

        val information = control.getInformation(device)

        println(information)

        assertEquals(
            "Tapo ${model.uppercase()}",
            information.model,
        )
    }
}
