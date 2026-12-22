package org.b3.scopelink.onvif.xml

internal interface XmlElement {
    val namespace: String?
    val name: String
    val text: String

    fun lookupNamespace(prefix: String?): String?

    fun attribute(
        name: String,
        namespace: String? = null,
    ): String?

    fun child(
        namespace: String,
        name: String,
    ): XmlElement? = children(namespace, name)
        .firstOrNull()

    fun children(): List<XmlElement>

    fun children(
        namespace: String,
        name: String,
    ): List<XmlElement> = children()
        .filter { it.namespace == namespace && it.name == name }
}
