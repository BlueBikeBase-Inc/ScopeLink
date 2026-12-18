package org.b3.scopelink.onvif.endpoint

import io.ktor.http.URLBuilder
import io.ktor.http.URLProtocol
import io.ktor.http.path
import org.b3.scopelink.device.Device
import org.b3.scopelink.profile.Profile

/**
 * Resolves the initial ONVIF device service endpoint
 * from a target device and its resolved profile.
 *
 * This resolver does not perform network communication,
 * service discovery, or credential resolution.
 */
internal class EndpointResolver {
    fun resolveDeviceService(
        device: Device,
        profile: Profile,
    ): String {
        val onvif = requireNotNull(profile.fields.onvif) {
            "ONVIF configuration is not defined."
        }

        val port = requireNotNull(onvif.port) {
            "ONVIF port is not defined."
        }

        val path = requireNotNull(onvif.path) {
            "ONVIF device service path is not defined."
        }

        require(path.startsWith('/')) {
            "ONVIF device service path must be absolute."
        }

        return URLBuilder(
            protocol = URLProtocol.HTTP,
            host = device.host,
            port = port,
        )
            .apply { path(path) }
            .buildString()
    }
}
