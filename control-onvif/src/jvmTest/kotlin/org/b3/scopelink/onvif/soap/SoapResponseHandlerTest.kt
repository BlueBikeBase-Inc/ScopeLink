package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.http.HttpStatus
import org.b3.scopelink.onvif.http.error.HttpResponseException
import org.b3.scopelink.onvif.soap.error.SoapFaultException
import org.b3.scopelink.onvif.soap.error.SoapProtocolException
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SoapResponseHandlerTest {

    @Test
    fun testSuccessfulPayload() {
        val body = SoapResponseHandler.handle(
            response(200, "success"),
        )

        assertEquals(SOAP_NAMESPACE, body.namespace)
        assertEquals("Body", body.name)
    }

    @Test
    fun testAuthenticationFault() {
        val exception = assertFailsWith<SoapFaultException> {
            SoapResponseHandler.handle(
                response(400, "authentication_fault"),
            )
        }

        assertEquals(400, exception.httpStatus.code)
        assertEquals("Sender", exception.fault.code.localName)
    }

    @Test
    fun testOperationFault() {
        val exception = assertFailsWith<SoapFaultException> {
            SoapResponseHandler.handle(
                response(500, "operation_fault"),
            )
        }

        assertEquals(500, exception.httpStatus.code)
        assertEquals("Receiver", exception.fault.code.localName)
    }

    @Test
    fun testFaultWithSuccessfulHttpStatus() {
        val exception = assertFailsWith<SoapFaultException> {
            SoapResponseHandler.handle(
                response(200, "authentication_fault"),
            )
        }

        assertEquals(200, exception.httpStatus.code)
    }

    @Test
    fun testPayloadWithFailedHttpStatus() {
        val exception = assertFailsWith<HttpResponseException> {
            SoapResponseHandler.handle(
                response(500, "success"),
            )
        }

        assertEquals(500, exception.httpStatus.code)
    }

    @Test
    fun testInvalidSoapWithFailedHttpStatus() {
        val exception = assertFailsWith<HttpResponseException> {
            SoapResponseHandler.handle(
                SoapResponse(
                    httpStatus = HttpStatus(404),
                    body = "<html>Not Found</html>",
                ),
            )
        }

        assertEquals(404, exception.httpStatus.code)
    }

    @Test
    fun testInvalidSoapWithSuccessfulHttpStatus() {
        val exception = assertFailsWith<SoapProtocolException> {
            SoapResponseHandler.handle(
                SoapResponse(
                    httpStatus = HttpStatus(200),
                    body = "<root />",
                ),
            )
        }

        assertEquals(200, exception.httpStatus.code)
    }

    private fun response(
        statusCode: Int,
        case: String,
    ): SoapResponse = SoapResponse(
        httpStatus = HttpStatus(statusCode),
        body = File(
            "onvif-c210-fixtures/$case/response.xml",
        ).readText(),
    )
}
