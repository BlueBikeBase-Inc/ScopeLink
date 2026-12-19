package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.http.error.HttpResponseException
import org.b3.scopelink.onvif.soap.error.SoapFaultException
import org.b3.scopelink.onvif.soap.error.SoapMessageException
import org.b3.scopelink.onvif.soap.error.SoapProtocolException
import org.b3.scopelink.onvif.xml.XmlElement
import org.b3.scopelink.onvif.xml.XmlParseException

/**
 * Evaluates HTTP and SOAP response and returns
 * the successful operation payload.
 */
internal object SoapResponseHandler {
    fun handle(response: SoapResponse): XmlElement {
        val message = try { SoapMessageParser.parse(response.body) }
        catch (e: XmlParseException) { throw parsingFailure(response, e) }
        catch (e: SoapMessageException) { throw parsingFailure(response, e) }

        return when (message) {
            is SoapMessage.Fault ->
                throw SoapFaultException(
                    httpStatus = response.httpStatus,
                    fault = message.fault,
                )

            is SoapMessage.Payload ->
                message.body.takeIf { response.httpStatus.isSuccess }
                    ?: throw HttpResponseException(response.httpStatus)
        }
    }

    private fun parsingFailure(
        response: SoapResponse,
        cause: Throwable,
    ): Throwable = if (response.httpStatus.isSuccess)
        SoapProtocolException(
            httpStatus = response.httpStatus,
            message = "Invalid SOAP response.",
            cause = cause,
        )
    else
        HttpResponseException(
            httpStatus = response.httpStatus,
            cause = cause,
        )
}
