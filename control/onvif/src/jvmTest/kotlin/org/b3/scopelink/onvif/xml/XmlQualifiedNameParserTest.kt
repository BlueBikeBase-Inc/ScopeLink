package org.b3.scopelink.onvif.xml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class XmlQualifiedNameParserTest {

    @Test
    fun testResolvePrefix() {
        val element = parseXml(
            """
            <Value xmlns:ter="http://www.onvif.org/ver10/error">
                ter:NotAuthorized
            </Value>
            """.trimIndent(),
        )

        assertEquals(
            XmlQualifiedName(
                namespace = "http://www.onvif.org/ver10/error",
                localName = "NotAuthorized",
            ),
            XmlQualifiedNameParser.parse(element),
        )
    }

    @Test
    fun testResolveDefaultNamespace() {
        val element = parseXml(
            """
            <Value xmlns="urn:example">
                Example
            </Value>
            """.trimIndent(),
        )

        assertEquals(
            XmlQualifiedName(
                namespace = "urn:example",
                localName = "Example",
            ),
            XmlQualifiedNameParser.parse(element),
        )
    }

    @Test
    fun testUnresolvedPrefix() {
        val element = parseXml(
            "<Value>unknown:Example</Value>",
        )

        assertFailsWith<XmlParseException> {
            XmlQualifiedNameParser.parse(element)
        }
    }

    @Test
    fun testInvalidQualifiedName() {
        val element = parseXml(
            "<Value>a:b:c</Value>",
        )

        assertFailsWith<XmlParseException> {
            XmlQualifiedNameParser.parse(element)
        }
    }
}
