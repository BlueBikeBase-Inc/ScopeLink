package org.b3.scopelink.onvif.endpoint

import org.b3.scopelink.device.Device
import org.b3.scopelink.profile.ProfileLevel
import org.b3.scopelink.profile.ProfileResolver
import org.b3.scopelink.profile.TomlProfileProvider
import kotlin.test.Test
import kotlin.test.assertEquals

class EndpointResolverTest {
    @Test
    fun testResolveC210DeviceService() {
        val host = requireNotNull(System.getenv("ONVIF_HOST")) {
            "ONVIF_HOST is not configured."
        }

        val device = Device(
            host = host,
            profileLevel = ProfileLevel.Model(
                vendorId = "tp-link",
                modelId = "c210",
            ),
        )

        val profile = ProfileResolver().resolve(
            level = device.profileLevel,
            provider = TomlProfileProvider(),
        )

        val endpoint = EndpointResolver()
            .resolveDeviceService(
                device = device,
                profile = profile,
            )

        assertEquals(
            "http://$host:2020/onvif/device_service",
            endpoint,
        )

        println(endpoint)
    }
}
