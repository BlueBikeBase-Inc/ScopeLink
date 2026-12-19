package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.xml.XmlQualifiedName
import org.b3.scopelink.onvif.xml.parseXml
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class SoapFaultParserTest {

    @Test
    fun testAuthenticationFault() {
        val fault = parse("authentication_fault")

        assertEquals(
            XmlQualifiedName(SOAP_NAMESPACE, "Sender"),
            fault.code,
        )

        assertEquals(
            listOf(
                XmlQualifiedName(ONVIF_ERROR_NS, "NotAuthorized"),
            ),
            fault.subCodes,
        )

        assertEquals("Authority failure", fault.reason)

        println(fault)
    }

    @Test
    fun testOperationFault() {
        val fault = parse("operation_fault")

        assertEquals(
            XmlQualifiedName(SOAP_NAMESPACE, "Receiver"),
            fault.code,
        )

        assertEquals(
            listOf(
                XmlQualifiedName(ONVIF_ERROR_NS, "ActionNotSupported"),
            ),
            fault.subCodes,
        )

        assertEquals("", fault.reason)

        println(fault)
    }

    private fun parse(case: String): SoapFault {
        val xml = File(
            "onvif-c210-fixtures/$case/response.xml",
        ).readText()

        val envelope = parseXml(xml)
        val body = assertNotNull(
            envelope.child(SOAP_NAMESPACE, "Body"),
        )
        val fault = assertNotNull(
            body.child(SOAP_NAMESPACE, "Fault"),
        )

        return SoapFaultParser.parse(fault)
    }

    private companion object {
        const val ONVIF_ERROR_NS = "http://www.onvif.org/ver10/error"
    }
}
