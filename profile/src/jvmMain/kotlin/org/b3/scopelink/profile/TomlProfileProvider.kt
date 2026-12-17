package org.b3.scopelink.profile

import org.tomlj.Toml
import org.tomlj.TomlTable

/**
 * Provides profile definitions from bundled TOML resources on the JVM.
 *
 * Converts resource-based declarations into platform-independent
 * profile definitions.
 *
 * Returns null when the requested definition does not exist.
 */
class TomlProfileProvider : ProfileProvider {

    override fun <L : ProfileLevel> get(
        level: L,
    ): ProfileDefinition<L>? {

        val path = when (level) {
            ProfileLevel.Generic ->
                "vendors/generic.toml"

            is ProfileLevel.Vendor ->
                "vendors/${level.vendorId}/default.toml"

            is ProfileLevel.Model ->
                "vendors/${level.vendorId}/${level.modelId}.toml"
        }

        val stream = javaClass.classLoader
            .getResourceAsStream(path)
            ?: return null

        val result = stream.use {
            Toml.parse(it)
        }

        require(!result.hasErrors()) {
            "Invalid TOML: $path: ${result.errors()}"
        }

        val schemaVersion = result.getLong("schema_version")
            ?: error("Missing schema_version: $path")

        require(schemaVersion == 1L) {
            "Unsupported schema version: $schemaVersion"
        }

        return ProfileDefinition(
            level = level,
            schemaVersion = schemaVersion.toInt(),
            fields = ProfileFields(
                manufacturer = result.getString("manufacturer"),
                model = result.getString("model"),

                rtsp = result.getTable("rtsp")?.let {
                    RtspDefinition(
                        port = it.port("port"),
                        main = it.getString("main_path"),
                        sub = it.getString("sub_path"),
                    )
                },

                onvif = result.getTable("onvif")?.let {
                    OnvifDefinition(
                        port = it.port("port"),
                        deviceServicePath =
                            it.getString("device_service_path"),
                    )
                },

                motion = result.getTable("motion")?.let {
                    MotionDefinition(
                        axisMode = it
                            .getString("axis_mode")
                            ?.uppercase()
                            ?.let(AxisMode::valueOf),

                        panPriority =
                            it.getBoolean("pan_priority"),

                        compatibility =
                            it.getTable("compatibility")?.let { c ->
                                MotionCompatibility(
                                    preferIntegerTimeout =
                                        c.getBoolean(
                                            "prefer_integer_timeout"
                                        ),
                                )
                            },
                    )
                },

                provisioning =
                    result.getTable("provisioning")?.let {
                        ProvisioningDefinition(
                            method = it.getString("method"),
                            application = it.getString("application"),
                            requiresDeviceAccount =
                                it.getBoolean("requires_device_account"),
                            guide = it.getString("guide"),
                            guideUrl = it.getString("guide_url"),
                        )
                    },
            ),

            verification =
                result.getTable("verification")?.let {
                    VerificationRecord(
                        status = it.getString("status"),
                        firmware = it.getString("firmware"),
                        hardware = it.get("hardware")?.toString(),
                        date = it.get("date")?.toString(),
                    )
                },
        )
    }
}

private fun TomlTable.port(key: String): Int? =
    getLong(key)?.let {
        require(it in 1L..65535L) {
            "Invalid port: $it"
        }

        it.toInt()
    }
