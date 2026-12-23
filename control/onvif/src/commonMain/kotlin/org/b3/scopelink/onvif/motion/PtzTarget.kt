package org.b3.scopelink.onvif.motion

/**
 * Identifies a PTZ control target discovered
 * on an ONVIF device.
 */
internal data class PtzTarget(
    val endpoint: String,
    val profileToken: String,
    val configurationToken: String,
)
