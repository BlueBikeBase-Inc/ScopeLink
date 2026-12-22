package org.b3.scopelink.onvif.service.media

import org.b3.scopelink.onvif.soap.SoapResponseParser
import org.b3.scopelink.onvif.xml.XmlElement

/**
 * Interprets the response of the ONVIF GetProfiles operation.
 */
internal object MediaProfilesParser : SoapResponseParser<List<MediaProfile>>() {

    override fun parse(body: XmlElement): List<MediaProfile> {
        val result = requireNotNull(body.child(MEDIA_NS, "GetProfilesResponse")) {
            "Invalid ONVIF media profiles response."
        }

        return result
            .children(MEDIA_NS, "Profiles")
            .map(::parseProfile)
    }

    private fun parseProfile(element: XmlElement): MediaProfile =
        MediaProfile(
            token = requireNotNull(element.attribute("token")) {
                "Media profile token is missing."
            },
            name = requireNotNull(element.child(SCHEMA_NS, "Name")).text
                .trim(),
            ptzConfigurationToken = element.child(SCHEMA_NS, "PTZConfiguration")
                ?.let {
                    requireNotNull(it.attribute("token")) {
                        "PTZ configuration token is missing."
                    }
                },
        )

    private const val MEDIA_NS = "http://www.onvif.org/ver10/media/wsdl"
    private const val SCHEMA_NS = "http://www.onvif.org/ver10/schema"
}