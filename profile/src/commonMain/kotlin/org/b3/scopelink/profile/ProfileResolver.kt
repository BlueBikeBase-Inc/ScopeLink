package org.b3.scopelink.profile

/**
 * Resolves hierarchical profile definitions into a single effective profile.
 *
 * Resolution is independent of the storage format, retrieval mechanism,
 * communication protocol, and individual device state.
 */
class ProfileResolver {

    /**
     * Resolves a hierarchical profile from the supplied definitions.
     *
     * Definitions are merged in the following order:
     * Generic → Vendor → Model.
     *
     * Non-null values in more specific definitions override inherited values.
     * Verification metadata is taken only from the most specific definition.
     *
     * @param generic The base profile definition.
     * @param vendor The optional vendor-specific definition.
     * @param model The optional model-specific definition.
     * @return The resolved profile.
     * @throws IllegalArgumentException if the vendor and model
     * definitions belong to different vendors.
     */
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
            levels = definitions.map { it.level },
            verification = verification,
        )
    }

    /**
     * Resolves a profile for the specified level using the supplied provider.
     *
     * Retrieves the definitions required for the requested level and
     * delegates hierarchical merging to the primary resolution method.
     *
     * All definitions required by the requested hierarchy must exist.
     * Missing definitions are not silently replaced by less specific ones.
     *
     * @param level The target profile level.
     * @param provider The provider responsible for retrieving definitions.
     * @return The resolved profile corresponding to the requested level.
     * @throws IllegalArgumentException if a required definition is missing
     * or the supplied definitions are inconsistent.
     */
    fun resolve(
        level: ProfileLevel,
        provider: ProfileProvider,
    ): Profile {
        val generic = requireNotNull(provider.get(ProfileLevel.Generic)) {
            "Generic profile not found."
        }

        return when (level) {
            ProfileLevel.Generic -> resolve(generic = generic)

            is ProfileLevel.Vendor -> resolve(
                generic = generic,
                vendor = requireNotNull(provider.get(level)) {
                    "Vendor profile not found."
                },
            )

            is ProfileLevel.Model -> resolve(
                generic = generic,
                vendor = requireNotNull(provider.get(ProfileLevel.Vendor(level.vendorId))) {
                    "Vendor profile not found."
                },
                model = requireNotNull(provider.get(level)) {
                    "Model profile not found."
                },
            )
        }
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
        main = other.main ?: this?.main,
        sub = other.sub ?: this?.sub,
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
