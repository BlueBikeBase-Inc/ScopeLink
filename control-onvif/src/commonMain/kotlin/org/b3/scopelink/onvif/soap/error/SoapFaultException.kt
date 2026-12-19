package org.b3.scopelink.onvif.soap.error

import org.b3.scopelink.onvif.http.HttpStatus
import org.b3.scopelink.onvif.soap.SoapFault

internal class SoapFaultException(
    val httpStatus: HttpStatus,
    val fault: SoapFault,
) : Exception(fault.reason)
