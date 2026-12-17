package org.b3.scopelink.control

/**
 * Represents device information reported by an individual camera.
 *
 * Unlike a profile, this type contains observed information obtained
 * from the target device rather than predefined model-specific knowledge.
 *
 * Null values indicate information that was not available or obtained.
 * Device information is not a prerequisite for identifying a device.
 */
data class DeviceInformation(
    val manufacturer: String? = null,
    val model: String? = null,
    val firmwareVersion: String? = null,
    val serialNumber: String? = null,
    val hardwareId: String? = null,
)
