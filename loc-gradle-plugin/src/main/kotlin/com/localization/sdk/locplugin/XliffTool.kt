package com.localization.sdk.locplugin

import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

public object XliffTool {

    private val PLACEHOLDER_REGEX = Regex("""%(\d+\$)?[-#+ 0,(<]*\d*(\.\d+)?([a-zA-Z%])""")

    /**
     * Hardened XML DocumentBuilderFactory: disallows DOCTYPE and external entities.
     */
    private fun createHardenedDocumentBuilderFactory(): DocumentBuilderFactory {
        val factory = DocumentBuilderFactory.newInstance()
        try {
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false)
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            factory.isXIncludeAware = false
            factory.isExpandEntityReferences = false
        } catch (_: Exception) {
            // Ignore if feature unsupported on JVM runtime
        }
        return factory
    }

    /**
     * Protects string placeholders (%1$s, %2$d) with XLIFF 1.2 <x id="..."/> tags.
     */
    public fun protectPlaceholders(text: String): String {
        var id = 1
        return PLACEHOLDER_REGEX.replace(text) { match ->
            "<x id=\"${id++}\" equiv-text=\"${match.value}\"/>"
        }
    }

    /**
     * Unprotects XLIFF 1.2 <x id="..." equiv-text="..."/> tags back to raw placeholders.
     */
    public fun unprotectPlaceholders(text: String): String {
        val regex = Regex("""<x\s+id="[^"]+"\s+equiv-text="([^"]+)"/>""")
        return regex.replace(text) { match ->
            match.groupValues[1]
        }
    }

    /**
     * Exports [sourceCatalog] (and optional existing [targetCatalog]) to XLIFF 1.2 XML string.
     */
    public fun exportToXliff(
        sourceCatalog: ParsedResourceCatalog,
        targetCatalog: ParsedResourceCatalog? = null,
        targetLocaleTag: String = "fr"
    ): String {
        return buildString {
            appendLine("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
            appendLine("<xliff version=\"1.2\" xmlns=\"urn:oasis:names:tc:xliff:document:1.2\">")
            appendLine("  <file original=\"strings.xml\" source-language=\"${sourceCatalog.localeTag}\" target-language=\"$targetLocaleTag\" datatype=\"plaintext\">")
            appendLine("    <body>")

            for ((key, sourceValue) in sourceCatalog.strings) {
                val targetValue = targetCatalog?.strings?.get(key) ?: ""
                val protectedSource = protectPlaceholders(sourceValue)
                val protectedTarget = if (targetValue.isNotEmpty()) protectPlaceholders(targetValue) else ""

                appendLine("      <trans-unit id=\"$key\">")
                appendLine("        <source>$protectedSource</source>")
                if (protectedTarget.isNotEmpty()) {
                    appendLine("        <target>$protectedTarget</target>")
                } else {
                    appendLine("        <target state=\"needs-translation\"/>")
                }
                appendLine("      </trans-unit>")
            }

            appendLine("    </body>")
            appendLine("  </file>")
            appendLine("</xliff>")
        }
    }

    /**
     * Imports translated string catalog from XLIFF 1.2 XML content safely.
     */
    public fun importFromXliff(xliffXml: String, targetLocaleTag: String): ParsedResourceCatalog {
        val factory = createHardenedDocumentBuilderFactory()
        val builder = factory.newDocumentBuilder()
        val doc = builder.parse(ByteArrayInputStream(xliffXml.toByteArray(Charsets.UTF_8)))
        doc.documentElement.normalize()

        val strings = mutableMapOf<String, String>()
        val transUnits = doc.getElementsByTagName("trans-unit")

        for (i in 0 until transUnits.length) {
            val element = transUnits.item(i) as? Element ?: continue
            val id = element.getAttribute("id")
            if (id.isEmpty()) continue

            val targetNodes = element.getElementsByTagName("target")
            if (targetNodes.length > 0) {
                val targetElement = targetNodes.item(0) as Element
                val rawText = targetElement.textContent.trim()
                if (rawText.isNotEmpty()) {
                    strings[id] = unprotectPlaceholders(rawText)
                }
            }
        }

        return ParsedResourceCatalog(
            localeTag = targetLocaleTag,
            strings = strings,
            plurals = emptyMap()
        )
    }
}
