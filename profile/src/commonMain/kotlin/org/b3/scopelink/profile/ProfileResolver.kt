package org.b3.scopelink.profile

class ProfileResolver {

    fun resolve(
        generic: ProfileDefinition<ProfileLevel.Generic>,
        vendor: ProfileDefinition<ProfileLevel.Vendor>? = null,
        model: ProfileDefinition<ProfileLevel.Model>? = null,
    ): Profile {

        require(
            vendor == null ||
                model == null ||
                vendor.level.vendorId == model.level.vendorId
        ) {
            "Vendor and model belong to different vendors."
        }

        val definitions = listOfNotNull(
            generic,
            vendor,
            model,
        )

        val fields = definitions.fold(
            ProfileFields()
        ) { current, definition ->
            current.merge(definition.fields)
        }

        (val level, val verification) = definitions.last()

        return Profile(
            level = level,
            fields = fields,
            sources = definitions.map { it.level },
            verification = verification,
        )
    }
}

private fun ProfileFields.merge(
    other: ProfileFields
): ProfileFields = ProfileFields(
    manufacturer = other.manufacturer ?: manufacturer,
    model = other.model ?: model,
    rtsp = rtsp.merge(other.rtsp),
    onvif = onvif.merge(other.onvif),
    motion = motion.merge(other.motion),
    provisioning = provisioning.merge(other.provisioning),
)

private fun RtspDefinition?.merge(
    other: RtspDefinition?
): RtspDefinition? {
    if (other == null) return this

    return RtspDefinition(
        port = other.port ?: this?.port,
        mainPath = other.mainPath ?: this?.mainPath,
        subPath = other.subPath ?: this?.subPath,
    )
}

private fun OnvifDefinition?.merge(
    other: OnvifDefinition?
): OnvifDefinition? {
    if (other == null) return this

    return OnvifDefinition(
        port = other.port ?: this?.port,
        deviceServicePath =
            other.deviceServicePath ?: this?.deviceServicePath,
    )
}

private fun MotionDefinition?.merge(
    other: MotionDefinition?
): MotionDefinition? {
    if (other == null) return this

    return MotionDefinition(
        axisMode = other.axisMode ?: this?.axisMode,
        panPriority = other.panPriority ?: this?.panPriority,
        compatibility =
            this?.compatibility.merge(other.compatibility),
    )
}

private fun MotionCompatibility?.merge(
    other: MotionCompatibility?
): MotionCompatibility? {
    if (other == null) return this

    return MotionCompatibility(
        preferIntegerTimeout =
            other.preferIntegerTimeout
                ?: this?.preferIntegerTimeout,
    )
}

private fun ProvisioningDefinition?.merge(
    other: ProvisioningDefinition?
): ProvisioningDefinition? {
    if (other == null) return this

    return ProvisioningDefinition(
        method = other.method ?: this?.method,
        application = other.application ?: this?.application,
        requiresDeviceAccount =
            other.requiresDeviceAccount
                ?: this?.requiresDeviceAccount,
        guide = other.guide ?: this?.guide,
        guideUrl = other.guideUrl ?: this?.guideUrl,
    )
}
