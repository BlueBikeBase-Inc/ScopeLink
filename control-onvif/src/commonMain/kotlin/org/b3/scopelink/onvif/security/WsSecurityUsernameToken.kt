package org.b3.scopelink.onvif.security

import org.b3.scopelink.device.Credential

/**
 * Generates a WS-Security UsernameToken
 * for SOAP message-level authentication.
 */
internal expect object WsSecurityUsernameToken {
    fun create(credential: Credential): String
}
