package org.b3.scopelink.device

/**
 * Holds credentials required for device authentication.
 *
 * Credential storage and retrieval are delegated to the integrating
 * application through a CredentialProvider.
 *
 * Values held by this type are sensitive and must not be logged,
 * exposed unnecessarily, or included in bundled profile definitions.
 */
class Credential(
    val username: String,
    val password: String,
)
