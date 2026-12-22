package org.b3.scopelink.onvif.service.ptz

import org.b3.scopelink.onvif.soap.SoapResponseParser
import org.b3.scopelink.onvif.xml.XmlElement

/**
 * Interprets the response of the ONVIF
 * GetConfigurationOptions operation.
 */
internal object PtzConfigurationOptionsParser : SoapResponseParser<PtzConfigurationOptions>() {
    override fun parse(body: XmlElement): PtzConfigurationOptions {
        val response = requireNotNull(body.child(PTZ_NS, "GetConfigurationOptionsResponse")) {
            "Invalid PTZ configuration options response."
        }

        val options = requireNotNull(response.child(PTZ_NS, "PTZConfigurationOptions")) {
            "PTZ configuration options are missing."
        }

        return PtzConfigurationOptions(
            spaces = parseSpaces(options.requiredChild("Spaces")),
            timeout = options.child(SCHEMA_NS, "PTZTimeout")
                ?.let(::parseTimeout),
        )
    }

    private fun parseSpaces(element: XmlElement): PtzSpaces =
        PtzSpaces(
            absolutePanTilt = element.spaces2D("AbsolutePanTiltPositionSpace"),
            absoluteZoom = element.spaces1D("AbsoluteZoomPositionSpace"),
            relativePanTilt = element.spaces2D("RelativePanTiltTranslationSpace"),
            relativeZoom = element.spaces1D("RelativeZoomTranslationSpace"),
            continuousPanTilt = element.spaces2D("ContinuousPanTiltVelocitySpace"),
            continuousZoom = element.spaces1D("ContinuousZoomVelocitySpace"),
            panTiltSpeed = element.spaces1D("PanTiltSpeedSpace"),
            zoomSpeed = element.spaces1D("ZoomSpeedSpace"),
        )

    private fun parseSpace1D(element: XmlElement): PtzSpace1D =
        PtzSpace1D(
            uri = element.requiredText("URI"),
            xRange = parseRange(element.requiredChild("XRange")),
        )

    private fun parseSpace2D(element: XmlElement): PtzSpace2D =
        PtzSpace2D(
            uri = element.requiredText("URI"),
            xRange = parseRange(element.requiredChild("XRange")),
            yRange = parseRange(element.requiredChild("YRange")),
        )

    private fun parseRange(element: XmlElement): PtzRange {
        val min = element.requiredText("Min").toFloat()
        val max = element.requiredText("Max").toFloat()

        require(min.isFinite() && max.isFinite())
        require(max <= max) { "Invalid PTZ coordinate range." }

        return PtzRange(min, max)
    }

    private fun parseTimeout(element: XmlElement): PtzTimeoutRange =
        PtzTimeoutRange(
            min = element.requiredText("Min"),
            max = element.requiredText("Max"),
        )

    private fun XmlElement.requiredChild(name: String): XmlElement =
        requireNotNull(child(SCHEMA_NS, name)) {
            "Missing PTZ element: $name"
        }

    private fun XmlElement.requiredText(name: String): String =
        requiredChild(name).text
            .trim()
            .also {
                require(it.isNotEmpty()) { "Empty PTZ element: $name" }
            }

    private fun XmlElement.spaces1D(name: String): List<PtzSpace1D> =
        children(SCHEMA_NS, name)
            .map(::parseSpace1D)

    private fun XmlElement.spaces2D(name: String): List<PtzSpace2D> =
        children(SCHEMA_NS, name)
            .map(::parseSpace2D)

    private const val PTZ_NS = "http://www.onvif.org/ver20/ptz/wsdl"
    private const val SCHEMA_NS = "http://www.onvif.org/ver10/schema"
}
