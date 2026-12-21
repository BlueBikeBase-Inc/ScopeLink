package org.b3.scopelink.onvif.service.ptz

internal data class PtzSpace1D(
    val uri: String,
    val xRange: PtzRange,
)

internal data class PtzSpace2D(
    val uri: String,
    val xRange: PtzRange,
    val yRange: PtzRange,
)
