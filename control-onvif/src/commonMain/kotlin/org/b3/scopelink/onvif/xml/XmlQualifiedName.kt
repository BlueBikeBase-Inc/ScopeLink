package org.b3.scopelink.onvif.xml

/**
 * Represents an expanded XML qualified name.
 */
internal data class XmlQualifiedName(
    val namespace: String?,
    val localName: String,
)
