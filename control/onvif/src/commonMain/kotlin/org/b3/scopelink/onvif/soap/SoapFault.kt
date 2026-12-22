package org.b3.scopelink.onvif.soap

import org.b3.scopelink.onvif.xml.XmlQualifiedName

/**
 * Represents structured fault information
 * returned by a SOAP node.
 */
internal data class SoapFault(
    val code: XmlQualifiedName,
    val subCodes: List<XmlQualifiedName>,
    val reason: String,
)
