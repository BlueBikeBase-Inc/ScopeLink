package org.b3.scopelink.profile

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ProfileResolverTest {

    @Test
    fun mergesThreeLevels() {

        val generic = ProfileDefinition(
            level = ProfileLevel.Generic,
            schemaVersion = 1,
            fields = ProfileFields(
                rtsp = RtspDefinition(port = 554)
            ),
        )

        val vendor = ProfileDefinition(
            level = ProfileLevel.Vendor("tp-link"),
            schemaVersion = 1,
            fields = ProfileFields(
                manufacturer = "TP-Link",
                rtsp = RtspDefinition(
                    mainPath = "/stream1",
                    subPath = "/stream2",
                ),
                onvif = OnvifDefinition(port = 2020),
            ),
            verification = VerificationRecord(
                status = "verified"
            ),
        )

        val model = ProfileDefinition(
            level = ProfileLevel.Model("tp-link", "c210"),
            schemaVersion = 1,
            fields = ProfileFields(
                model = "Tapo C210",
                rtsp = RtspDefinition(
                    mainPath = "/custom"
                ),
                motion = MotionDefinition(
                    axisMode = AxisMode.SINGLE_AXIS,
                ),
            ),
        )

        val profile = ProfileResolver().resolve(
            generic,
            vendor,
            model,
        )

        assertEquals(
            "TP-Link",
            profile.fields.manufacturer,
        )

        assertEquals(
            "Tapo C210",
            profile.fields.model,
        )

        assertEquals(554, profile.fields.rtsp?.port)
        assertEquals("/custom", profile.fields.rtsp?.mainPath)
        assertEquals("/stream2", profile.fields.rtsp?.subPath)
        assertEquals(2020, profile.fields.onvif?.port)

        assertEquals(
            AxisMode.SINGLE_AXIS,
            profile.fields.motion?.axisMode,
        )

        assertEquals(3, profile.sources.size)

        // Verification must not be inherited.
        assertNull(profile.verification)
    }

    @Test
    fun rejectsDifferentVendors() {
        assertFailsWith<IllegalArgumentException> {
            ProfileResolver().resolve(
                generic = ProfileDefinition(
                    ProfileLevel.Generic, 1
                ),
                vendor = ProfileDefinition(
                    ProfileLevel.Vendor("tp-link"), 1
                ),
                model = ProfileDefinition(
                    ProfileLevel.Model("ezviz", "c6"), 1
                ),
            )
        }
    }

    @Test
    fun rejectsInvalidPort() {
        assertFailsWith<IllegalArgumentException> {
            RtspDefinition(port = 70000)
        }
    }
}
