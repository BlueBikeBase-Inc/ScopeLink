package org.b3.scopelink.device

fun interface CredentialProvider {

    suspend fun get(
        ref: String,
    ): Credential?
}
