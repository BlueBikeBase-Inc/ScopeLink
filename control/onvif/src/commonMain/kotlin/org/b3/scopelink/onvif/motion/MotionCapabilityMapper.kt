package org.b3.scopelink.onvif.motion

import org.b3.scopelink.control.motion.MotionAxis
import org.b3.scopelink.control.motion.MotionCapability
import org.b3.scopelink.control.motion.MotionMode
import org.b3.scopelink.control.motion.MotionTimeoutRange
import org.b3.scopelink.onvif.service.ptz.PtzConfigurationOptions
import org.b3.scopelink.onvif.service.ptz.PtzSpace1D
import org.b3.scopelink.onvif.service.ptz.PtzSpace2D
import kotlin.time.Duration

/**
 * Maps ONVIF PTZ configuration options to
 * protocol-independent motion capabilities.
 */
internal object MotionCapabilityMapper {

    fun map(options: PtzConfigurationOptions): MotionCapability {
        val space = options.spaces
        
        return MotionCapability(
            axesByMode = mapOf(
                MotionMode.ABSOLUTE to axes(
                    space.absolutePanTilt,
                    space.absoluteZoom,
                ),
                MotionMode.RELATIVE to axes(
                    space.relativePanTilt,
                    space.relativeZoom,
                ),
                MotionMode.CONTINUOUS to axes(
                    space.continuousPanTilt,
                    space.continuousZoom,
                ),
            ),
            continuousTimeout = options.timeout?.let {
                MotionTimeoutRange(
                    min = Duration.parseIsoString(it.min),
                    max = Duration.parseIsoString(it.max),
                )
            },
        )
    }

    private fun axes(
        panTilt: List<PtzSpace2D>,
        zoom: List<PtzSpace1D>,
    ): Set<MotionAxis> = buildSet {
        if (panTilt.any { it.xRange.min < it.xRange.max }) add(MotionAxis.PAN)
        if (panTilt.any { it.yRange.min < it.yRange.max }) add(MotionAxis.TILT)
        if (zoom.any { it.xRange.min < it.xRange.max }) add(MotionAxis.ZOOM)
    }
}
