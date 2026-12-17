package org.b3.scopelink.device

/**
 * Defines a contract for retrieving credentials by reference.
 *
 * The integrating application determines the credential storage
 * and retrieval mechanism.
 *
 * ScopeLink does not require a specific credential repository
 * or persistence implementation.
 */
fun interface CredentialProvider {

    suspend fun get(
        ref: String,
    ): Credential?
}
