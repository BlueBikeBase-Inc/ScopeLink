package org.b3.scopelink.profile

data class ProfileDefinition<L : ProfileLevel>(
    val level: L,
    val schemaVersion: Int,
    val fields: ProfileFields = ProfileFields(),
    val verification: VerificationRecord? = null,
) {
    init {
        require(schemaVersion == 1) {
            "Unsupported schema version: $schemaVersion"
        }
    }
}

data class ProfileFields(
    val manufacturer: String? = null,
    val model: String? = null,
    val rtsp: RtspDefinition? = null,
    val onvif: OnvifDefinition? = null,
    val motion: MotionDefinition? = null,
    val provisioning: ProvisioningDefinition? = null,
)

data class RtspDefinition(
    val port: Int? = null,
    val mainPath: String? = null,
    val subPath: String? = null,
) {
    init {
        require(port == null || port in 1..65535)
    }
}

data class OnvifDefinition(
    val port: Int? = null,
    val deviceServicePath: String? = null,
) {
    init {
        require(port == null || port in 1..65535)
    }
}

enum class AxisMode {
    SINGLE_AXIS,
    MULTI_AXIS,
}

data class MotionDefinition(
    val axisMode: AxisMode? = null,
    val panPriority: Boolean? = null,
    val compatibility: MotionCompatibility? = null,
)

data class MotionCompatibility(
    val preferIntegerTimeout: Boolean? = null,
)

data class ProvisioningDefinition(
    val method: String? = null,
    val application: String? = null,
    val requiresDeviceAccount: Boolean? = null,
    val guide: String? = null,
    val guideUrl: String? = null,
)

data class VerificationRecord(
    val status: String? = null,
    val firmware: String? = null,
    val hardware: String? = null,
    val date: String? = null,
)
