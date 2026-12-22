package org.b3.scopelink.onvif.service.ptz

/**
 * Represents the coordinate spaces supported
 * by a PTZ configuration.
 */
internal data class PtzSpaces(
    val absolutePanTilt: List<PtzSpace2D> = emptyList(),
    val absoluteZoom: List<PtzSpace1D> = emptyList(),
    val relativePanTilt: List<PtzSpace2D> = emptyList(),
    val relativeZoom: List<PtzSpace1D> = emptyList(),
    val continuousPanTilt: List<PtzSpace2D> = emptyList(),
    val continuousZoom: List<PtzSpace1D> = emptyList(),
    val panTiltSpeed: List<PtzSpace1D> = emptyList(),
    val zoomSpeed: List<PtzSpace1D> = emptyList(),
)
