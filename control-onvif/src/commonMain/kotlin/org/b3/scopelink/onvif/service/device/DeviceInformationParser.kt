package org.b3.scopelink.onvif.service.device

import org.b3.scopelink.control.DeviceInformation
import org.b3.scopelink.onvif.soap.SoapResponseParser
import org.b3.scopelink.onvif.xml.XmlElement

internal object DeviceInformationParser : SoapResponseParser<DeviceInformation>() {
    override fun parseBody(body: XmlElement): DeviceInformation {
        val result = requireNotNull(
            body.child(NAMESPACE, "GetDeviceInformationResponse")
        ) { "Invalid device information response." }

        fun value(name: String): String? = result.child(NAMESPACE, name)
            ?.text
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        return DeviceInformation(
            manufacturer = value("Manufacturer"),
            model = value("Model"),
            firmwareVersion = value("FirmwareVersion"),
            serialNumber = value("SerialNumber"),
            hardwareId = value("HardwareId"),
        )
    }

    private const val NAMESPACE = "http://www.onvif.org/ver10/device/wsdl"
}
