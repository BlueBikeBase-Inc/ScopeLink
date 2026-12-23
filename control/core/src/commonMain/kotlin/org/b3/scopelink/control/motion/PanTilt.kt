package org.b3.scopelink.control.motion

/**
 * Represents a normalized pan and tilt velocity vector.
 */
data class PanTilt(
    val pan: AxisVelocity,
    val tilt: AxisVelocity,
)
