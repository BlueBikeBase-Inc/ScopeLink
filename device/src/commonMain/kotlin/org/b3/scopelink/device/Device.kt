package org.b3.scopelink.device

import org.b3.scopelink.profile.ProfileLevel

/**
 * Identifies an individual device to be used through ScopeLink.
 *
 * Combines a network host, a profile hierarchy reference, and an
 * optional credential reference.
 *
 * This type does not establish connections, perform authentication,
 * or maintain the physical state of the device.
 */
class Device(
    val host: String,
    val profileLevel: ProfileLevel,
    val credentialRef: String? = null,
) {
    init {
        require(host.isNotBlank()) {
            "host cannot be blank"
        }
    }
}
