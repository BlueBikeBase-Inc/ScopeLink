package org.b3.scopelink.onvif.xml

import org.w3c.dom.Element

internal class JvmXmlElement(
    private val element: Element,
) : XmlElement {
    override val namespace: String? get() = element.namespaceURI
    override val name: String get() = element.localName ?: element.tagName
    override val text: String get() = element.textContent

    override fun lookupNamespace(prefix: String?): String? =
        element.lookupNamespaceURI(prefix)

    override fun attribute(name: String, namespace: String?): String? =
        element.getAttributeNodeNS(namespace, name)?.value

    override fun child(namespace: String, name: String): XmlElement? =
        (0 until element.childNodes.length)
            .asSequence()
            .mapNotNull { element.childNodes.item(it) as? Element }
            .firstOrNull { it.namespaceURI == namespace && it.localName == name }
            ?.let(::JvmXmlElement)

    override fun children(): List<XmlElement> =
        (0 until element.childNodes.length)
            .asSequence()
            .mapNotNull { element.childNodes.item(it) as? Element }
            .map(::JvmXmlElement)
            .toList()
}
