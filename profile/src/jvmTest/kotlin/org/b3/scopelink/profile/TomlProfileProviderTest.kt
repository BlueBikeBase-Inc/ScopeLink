package org.b3.scopelink.profile

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class TomlProfileProviderTest {

    @Test
    fun resolvesBundledC210Profile() {

        val provider: ProfileProvider = TomlProfileProvider()

        val generic = assertNotNull(
            provider.get(ProfileLevel.Generic)
        )

        val vendor = assertNotNull(
            provider.get(
                ProfileLevel.Vendor("tp-link")
            )
        )

        val model = assertNotNull(
            provider.get(
                ProfileLevel.Model("tp-link", "c210")
            )
        )

        val profile = ProfileResolver().resolve(
            generic,
            vendor,
            model,
        )

        assertEquals("TP-Link", profile.fields.manufacturer)
        assertEquals("Tapo C210", profile.fields.model)
        assertEquals(554, profile.fields.rtsp?.port)
        assertEquals(2020, profile.fields.onvif?.port)
        assertEquals("/stream1", profile.fields.rtsp?.main)
        assertEquals("/stream2", profile.fields.rtsp?.sub)

        assertEquals(
            AxisMode.SINGLE_AXIS,
            profile.fields.motion?.axisMode,
        )

        println(profile)
    }

    @Test
    fun resolveByProfileLevel() {
        val profile = ProfileResolver().resolve(
            level = ProfileLevel.Model("tp-link", "c250"),
            provider = TomlProfileProvider(),
        )

        assertEquals("TP-Link", profile.fields.manufacturer)
        assertEquals("Tapo C250", profile.fields.model)
        assertEquals(2020, profile.fields.onvif?.port)
        assertEquals(554, profile.fields.rtsp?.port)
        assertEquals("/stream1", profile.fields.rtsp?.main)
    }
}
