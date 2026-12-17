package org.b3.scopelink.device

import org.b3.scopelink.profile.ProfileLevel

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
