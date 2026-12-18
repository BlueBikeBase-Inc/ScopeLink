package org.b3.scopelink.onvif.service.device

internal data class ServiceInformation(
    val namespace: String,
    val endpoint: String,
    val version: ServiceVersion,
)

internal data class ServiceVersion(
    val major: Int,
    val minor: Int,
)
