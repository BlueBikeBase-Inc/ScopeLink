package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.xml.XmlElement

/**
 * Provides the common parsing procedure for SOAP responses.
 *
 * Subclasses interpret the operation-specific SOAP body.
 */
internal abstract class SoapResponseParser<T> {
    fun parse(response: SoapResponse): T =
        parse(SoapResponseHandler.handle(response))

    protected abstract fun parse(body: XmlElement): T
}
