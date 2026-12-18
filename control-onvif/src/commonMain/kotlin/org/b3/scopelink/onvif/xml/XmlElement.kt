package org.b3.scopelink.onvif.xml

internal interface XmlElement {
    val namespace: String?
    val name: String
    val text: String

    fun child(
        namespace: String,
        name: String,
    ): XmlElement? = children(namespace, name)
        .firstOrNull()

    fun children(
        namespace: String,
        name: String,
    ): List<XmlElement>
}
