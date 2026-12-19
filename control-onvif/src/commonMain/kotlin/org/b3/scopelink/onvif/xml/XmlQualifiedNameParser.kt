package org.b3.scopelink.onvif.xml

/**
 * Resolves a lexical Qualified Name using the namespace
 * context of its containing XML element.
 */
internal object XmlQualifiedNameParser {
    fun parse(element: XmlElement): XmlQualifiedName {
        val value = element.text
            .trim()
        val parts = value
            .split(':')
            .takeUnless { part ->
                part.size !in 1..2 || part.any { it.isEmpty() || it.any(Char::isWhitespace) }
            }
            ?: throw XmlParseException("Invalid XML qualified name: $value")


        val prefix = if (parts.size == 2) parts.first() else null

        val namespace = element.lookupNamespace(prefix)

        if (prefix != null && namespace == null)
            throw XmlParseException("Unsolved XML qualified prefix: $prefix")

        return XmlQualifiedName(namespace, parts.last())
    }
}
