package org.b3.scopelink.onvif.service.ptz

/**
 * Represent configuration options reported
 * by the ONVIF PTZ Service.
 */
internal data class PtzConfigurationOptions(
    val spaces: PtzSpaces,
    val timeout: PtzTimeoutRange?,
)
