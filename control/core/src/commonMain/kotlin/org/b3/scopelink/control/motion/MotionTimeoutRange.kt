package org.b3.scopelink.control.motion

import kotlin.time.Duration

/**
 * Represents the supported timeout range
 * for continuous movement.
 */
data class MotionTimeoutRange(
    val min: Duration,
    val max: Duration,
) {
    init {
        require(min >= Duration.ZERO)
        require(max >= min)
    }
}
