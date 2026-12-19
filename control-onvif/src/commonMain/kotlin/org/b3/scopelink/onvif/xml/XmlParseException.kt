package org.b3.scopelink.onvif.xml

/**
 * Indicates a failure to interpret XML data.
 */
internal class XmlParseException(
    override val message: String,
    override val cause: Throwable? = null
) : Exception(message, cause)
