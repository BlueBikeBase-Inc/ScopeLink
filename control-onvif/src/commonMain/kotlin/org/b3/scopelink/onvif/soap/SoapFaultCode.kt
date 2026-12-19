package org.b3.scopelink.onvif.soap

/**
 * Defines the standard fault code of SOAP 1.2.
 */
internal enum class SoapFaultCode(val localName: String) {
    VERSION_MISMATCH("VersionMismatch"),
    MUST_UNDERSTAND("MustUnderstand"),
    DATA_ENCODING_UNKNOWN("DataEncodingUnknown"),
    SENDER("Sender"),
    RECEIVER("Receiver"),
}
