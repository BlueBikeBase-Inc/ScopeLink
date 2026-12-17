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
                rtsp = RtspDefinition(port = 554),
            ),
        )

        val vendor = ProfileDefinition(
            level = ProfileLevel.Vendor("tp-link"),
            schemaVersion = 1,
            fields = ProfileFields(
                manufacturer = "TP-Link",
                rtsp = RtspDefinition(
                    main = "/stream1",
                    sub = "/stream2",
                ),
                onvif = OnvifDefinition(port = 2020),
            ),
            verification = VerificationRecord(
                status = "verified",
            ),
        )

        val model = ProfileDefinition(
            level = ProfileLevel.Model("tp-link", "c210"),
            schemaVersion = 1,
            fields = ProfileFields(
                model = "Tapo C210",
                rtsp = RtspDefinition(
                    main = "/custom",
                ),
                motion = MotionDefinition(
                    axisMode = AxisMode.SINGLE_AXIS,
                ),
            ),
        )

        (val fields, val levels, val verification) = ProfileResolver().resolve(
            generic,
            vendor,
            model,
        )

        assertEquals(
            "TP-Link",
            fields.manufacturer,
        )

        assertEquals(
            "Tapo C210",
            fields.model,
        )

        assertEquals(554, fields.rtsp?.port)
        assertEquals("/custom", fields.rtsp?.main)
        assertEquals("/stream2", fields.rtsp?.sub)
        assertEquals(2020, fields.onvif?.port)

        assertEquals(
            AxisMode.SINGLE_AXIS,
            fields.motion?.axisMode,
        )

        assertEquals(3, levels.size)

        // Verification must not be inherited.
        assertNull(verification)
    }

    @Test
    fun rejectsDifferentVendors() {
        assertFailsWith<IllegalArgumentException> {
            ProfileResolver().resolve(
                generic = ProfileDefinition(
                    ProfileLevel.Generic,
                    1,
                ),
                vendor = ProfileDefinition(
                    ProfileLevel.Vendor("tp-link"),
                    1,
                ),
                model = ProfileDefinition(
                    ProfileLevel.Model("ezviz", "c6"),
                    1,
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
