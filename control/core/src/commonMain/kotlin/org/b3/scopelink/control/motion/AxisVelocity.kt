package org.b3.scopelink.control.motion

import kotlin.math.abs

data class AxisVelocity(
    val value: Int,
) {
    val magnitude: Int get() = abs(value)

    val sign: Sign get() = when {
        value > 0 -> Sign.POSITIVE
        value < 0 -> Sign.NEGATIVE
        else -> Sign.NEUTRAL
    }

    init {
        require(value in -100..100)
    }
}
