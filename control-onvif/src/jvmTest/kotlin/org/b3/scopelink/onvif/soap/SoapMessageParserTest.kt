package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.soap.error.SoapMessageException
import java.io.File
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertFailsWith

class SoapMessageParserTest {

    @Test
    fun testPayload() {
        val message = SoapMessageParser.parse(
            readResponse("success"),
        )

        val payload = assertIs<SoapMessage.Payload>(message)

        assertNotNull(
            payload.body.child(
                DEVICE_NAMESPACE,
                "GetDeviceInformationResponse",
            ),
        )
    }

    @Test
    fun testAuthenticationFault() {
        val message = SoapMessageParser.parse(
            readResponse("authentication_fault"),
        )

        val fault = assertIs<SoapMessage.Fault>(message)

        assertEquals("Sender", fault.fault.code.localName)
    }

    @Test
    fun testOperationFault() {
        val message = SoapMessageParser.parse(
            readResponse("operation_fault"),
        )

        val fault = assertIs<SoapMessage.Fault>(message)

        assertEquals("Receiver", fault.fault.code.localName)
    }

    @Test
    fun testInvalidEnvelope() {
        assertFailsWith<SoapMessageException> {
            SoapMessageParser.parse("<root />")
        }
    }

    @Test
    fun testMissingBody() {
        assertFailsWith<SoapMessageException> {
            SoapMessageParser.parse(
                """
                <s:Envelope xmlns:s="$SOAP_NAMESPACE" />
                """.trimIndent(),
            )
        }
    }

    private fun readResponse(case: String): String =
        File("onvif-c210-fixtures/$case/response.xml")
            .readText()

    private companion object {
        const val DEVICE_NAMESPACE = "http://www.onvif.org/ver10/device/wsdl"
    }
}
