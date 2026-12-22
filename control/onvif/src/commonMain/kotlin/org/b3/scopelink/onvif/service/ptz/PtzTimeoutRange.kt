package org.b3.scopelink.onvif.service.ptz

/**
 * Represents the supported PTZ timeout range
 * expressed as XML duration values.
 */
internal data class PtzTimeoutRange(
    val min: String,
    val max: String,
)
