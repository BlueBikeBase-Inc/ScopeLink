package org.b3.scopelink.onvif.service.device

import org.b3.scopelink.onvif.http.HttpStatus
import org.b3.scopelink.onvif.soap.SOAP_NS
import org.b3.scopelink.onvif.soap.SoapResponse
import org.b3.scopelink.onvif.soap.error.SoapFaultException
import org.b3.scopelink.onvif.soap.error.SoapProtocolException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertFailsWith

class DeviceInformationParserTest {

    @Test
    fun testParseDeviceInformation() {
        val xml = envelope(
            """
                <tds:GetDeviceInformationResponse>
                    <tds:Manufacturer>tp-link</tds:Manufacturer>
                    <tds:Model>Tapo C210</tds:Model>
                    <tds:FirmwareVersion>1.5.5</tds:FirmwareVersion>
                    <tds:SerialNumber>TEST-001</tds:SerialNumber>
                    <tds:HardwareId>2.0</tds:HardwareId>
                </tds:GetDeviceInformationResponse>
            """.trimIndent(),
        )

        val result = DeviceInformationParser
            .parse(SoapResponse(HttpStatus(200), xml))

        assertEquals("tp-link", result.manufacturer)
        assertEquals("Tapo C210", result.model)
        assertEquals("1.5.5", result.firmwareVersion)
        assertEquals("TEST-001", result.serialNumber)
        assertEquals("2.0", result.hardwareId)

        println(result)
    }

    @Test
    fun testParseMissingFields() {
        val xml = envelope(
            """
            <tds:GetDeviceInformationResponse>
                <tds:Manufacturer>tp-link</tds:Manufacturer>
                <tds:Model>Tapo C250</tds:Model>
            </tds:GetDeviceInformationResponse>
            """.trimIndent(),
        )

        val result = DeviceInformationParser
            .parse(SoapResponse(HttpStatus(200), xml))

        assertEquals("tp-link", result.manufacturer)
        assertEquals("Tapo C250", result.model)

        assertNull(result.firmwareVersion)
        assertNull(result.serialNumber)
        assertNull(result.hardwareId)
    }

    @Test
    fun testParseEmptyFields() {
        val xml = envelope(
            """
            <tds:GetDeviceInformationResponse>
                <tds:Manufacturer />
                <tds:Model>   </tds:Model>
            </tds:GetDeviceInformationResponse>
            """.trimIndent(),
        )

        val result = DeviceInformationParser
            .parse(SoapResponse(HttpStatus(200), xml))

        assertNull(result.manufacturer)
        assertNull(result.model)
    }

    @Test
    fun testRejectUnexpectedResponse() {
        val xml = envelope(
            """
            <tds:GetServicesResponse />
            """.trimIndent(),
        )

        assertFailsWith<IllegalArgumentException> {
            DeviceInformationParser
                .parse(SoapResponse(HttpStatus(200), xml))
        }
    }

    @Test
    fun testRejectSoapFault() {
        val xml = envelope(
            """
            <s:Fault>
                <s:Code>
                    <s:Value>s:Sender</s:Value>
                </s:Code>
                <s:Reason>
                    <s:Text xml:lang="en">
                        Authority failure
                    </s:Text>
                </s:Reason>
            </s:Fault>
            """.trimIndent(),
        )

        assertFailsWith<SoapFaultException> {
            DeviceInformationParser
                .parse(SoapResponse(HttpStatus(200), xml))
        }
    }

    @Test
    fun testRejectInvalidEnvelope() {
        val xml = """
            <InvalidEnvelope />
        """.trimIndent()

        assertFailsWith<SoapProtocolException> {
            DeviceInformationParser
                .parse(SoapResponse(HttpStatus(200), xml))
        }
    }

    private fun envelope(body: String): String =
        """
        <s:Envelope
            xmlns:s="$SOAP_NS"
            xmlns:tds="$DEVICE_NS">
            <s:Body>
                $body
            </s:Body>
        </s:Envelope>
        """.trimIndent()

    private companion object {

        const val DEVICE_NS = "http://www.onvif.org/ver10/device/wsdl"
    }
}
