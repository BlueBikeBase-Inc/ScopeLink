package org.b3.scopelink.foundation

import io.ktor.client.HttpClient
import org.b3.scopelink.device.CredentialProvider
import org.b3.scopelink.profile.ProfileProvider

/**
 * Defines the external dependencies required to install ScopeLink.
 */
class ScopeLinkConfiguration {
    lateinit var httpClient: HttpClient
    lateinit var profileProvider: ProfileProvider
    lateinit var credentialProvider: CredentialProvider

    internal fun validate() {
        check(::httpClient.isInitialized) {
            "HttpClient is required."
        }

        check(::profileProvider.isInitialized) {
            "ProfileProvider is required."
        }

        check(::credentialProvider.isInitialized) {
            "CredentialProvider is required."
        }
    }
}
