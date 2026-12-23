package org.b3.scopelink.control.motion

/**
 * Represents the reported motion capabilities
 * of an individual camera.
 *
 * Reported capabilities do not necessarily guarantee
 * the physical behavior of the device.
 */
data class MotionCapability(
    val axesByMode: Map<MotionMode, Set<MotionAxis>>,
    val continuousTimeout: MotionTimeoutRange? = null,
)
