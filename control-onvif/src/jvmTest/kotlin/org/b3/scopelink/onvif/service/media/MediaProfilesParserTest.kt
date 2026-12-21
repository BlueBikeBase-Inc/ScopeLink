package org.b3.scopelink.onvif.service.media

import org.b3.scopelink.onvif.http.HttpStatus
import org.b3.scopelink.onvif.soap.SoapResponse
import kotlin.test.Test
import kotlin.test.assertEquals

class MediaProfilesParserTest {

    @Test
    fun testParseProfiles() {
        val profiles = MediaProfilesParser.parse(
            SoapResponse(
                httpStatus = HttpStatus(200),
                body = """
                    <s:Envelope
                        xmlns:s="http://www.w3.org/2003/05/soap-envelope"
                        xmlns:trt="http://www.onvif.org/ver10/media/wsdl"
                        xmlns:tt="http://www.onvif.org/ver10/schema">
                        <s:Body>
                            <trt:GetProfilesResponse>
                                <trt:Profiles token="profile_1">
                                    <tt:Name>mainStream</tt:Name>
                                    <tt:PTZConfiguration token="PTZTOKEN" />
                                </trt:Profiles>
                                <trt:Profiles token="profile_2">
                                    <tt:Name>minorStream</tt:Name>
                                </trt:Profiles>
                            </trt:GetProfilesResponse>
                        </s:Body>
                    </s:Envelope>
                """.trimIndent(),
            ),
        )

        assertEquals(
            listOf(
                MediaProfile(
                    token = "profile_1",
                    name = "mainStream",
                    ptzConfigurationToken = "PTZTOKEN",
                ),
                MediaProfile(
                    token = "profile_2",
                    name = "minorStream",
                    ptzConfigurationToken = null,
                ),
            ),
            profiles,
        )

        profiles.forEach(::println)
    }
}
