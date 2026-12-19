package org.b3.scopelink.onvif.service.device

import org.b3.scopelink.onvif.http.HttpStatus
import org.b3.scopelink.onvif.soap.SOAP_NAMESPACE
import org.b3.scopelink.onvif.soap.SoapResponse
import kotlin.test.Test
import kotlin.test.assertEquals

class ServicesParserTest {

    private val parser = ServicesParser()

    @Test
    fun testParseServices() {
        val xml = """
            <s:Envelope
                xmlns:s="$SOAP_NAMESPACE"
                xmlns:tds="http://www.onvif.org/ver10/device/wsdl"
                xmlns:tt="http://www.onvif.org/ver10/schema">

                <s:Body>
                    <tds:GetServicesResponse>

                        <tds:Service>
                            <tds:Namespace>http://www.onvif.org/ver10/device/wsdl</tds:Namespace>
                            <tds:XAddr>http://192.168.11.6:2020/onvif/service</tds:XAddr>
                            <tds:Version>
                                <tt:Major>2</tt:Major>
                                <tt:Minor>20</tt:Minor>
                            </tds:Version>
                        </tds:Service>

                        <tds:Service>
                            <tds:Namespace>http://www.onvif.org/ver20/ptz/wsdl</tds:Namespace>
                            <tds:XAddr>http://192.168.11.6:2020/onvif/service</tds:XAddr>
                            <tds:Version>
                                <tt:Major>2</tt:Major>
                                <tt:Minor>20</tt:Minor>
                            </tds:Version>
                        </tds:Service>

                    </tds:GetServicesResponse>
                </s:Body>

            </s:Envelope>
        """.trimIndent()

        val services = parser.parse(SoapResponse(HttpStatus(200), xml))

        assertEquals(2, services.size)

        assertEquals(
            ServiceInformation(
                namespace = "http://www.onvif.org/ver10/device/wsdl",
                endpoint = "http://192.168.11.6:2020/onvif/service",
                version = ServiceVersion(2, 20),
            ),
            services[0],
        )

        assertEquals(
            ServiceInformation(
                namespace = "http://www.onvif.org/ver20/ptz/wsdl",
                endpoint = "http://192.168.11.6:2020/onvif/service",
                version = ServiceVersion(2, 20),
            ),
            services[1],
        )

        services.forEach(::println)
    }
}
