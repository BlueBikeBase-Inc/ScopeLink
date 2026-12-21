package org.b3.scopelink.onvif.service.media

/**
 * Represents a media profile configured on an ONVIF device.
 */
internal data class MediaProfile(
    val token: String,
    val name: String,
    val ptzConfigurationToken: String?,
)
