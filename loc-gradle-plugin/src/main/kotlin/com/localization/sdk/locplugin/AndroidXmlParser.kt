package com.localization.sdk.locplugin

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

public data class ParsedResourceCatalog(
    public val localeTag: String,
    public val strings: Map<String, String>,
    public val plurals: Map<String, Map<String, String>>
)

public object AndroidXmlParser {

    /**
     * Normalizes Android resource directory qualifier names into BCP-47 locale tags.
     *
     * Examples:
     * - `values` -> `en`
     * - `values-es-rMX` -> `es-MX`
     * - `values-b+zh+Hant+TW` -> `zh-Hant-TW`
     * - `values-iw` -> `he`
     */
    public fun normalizeQualifier(dirName: String, defaultLocale: String = "en"): String {
        if (dirName == "values") return defaultLocale
        if (!dirName.startsWith("values-")) return defaultLocale

        val qualifier = dirName.substring("values-".length)

        // Handle BCP-47 B+ syntax (e.g. b+zh+Hant+TW -> zh-Hant-TW)
        if (qualifier.startsWith("b+")) {
            return qualifier.substring(2).replace('+', '-')
        }

        // Legacy BCP-47 conversion (e.g. es-rMX -> es-MX, pt-rPT -> pt-PT)
        var normalized = qualifier.replace("-r", "-")

        // Deprecated language codes (iw -> he, in -> id, ji -> yi)
        normalized = when {
            normalized.startsWith("iw") -> "he" + normalized.substring(2)
            normalized.startsWith("in") -> "id" + normalized.substring(2)
            normalized.startsWith("ji") -> "yi" + normalized.substring(2)
            else -> normalized
        }

        return normalized
    }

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
     * Parses `strings.xml` and `plurals.xml` files inside [valuesDir].
     */
    public fun parseValuesDirectory(valuesDir: File, defaultLocale: String = "en"): ParsedResourceCatalog {
        val localeTag = normalizeQualifier(valuesDir.name, defaultLocale)
        val strings = mutableMapOf<String, String>()
        val plurals = mutableMapOf<String, MutableMap<String, String>>()

        val xmlFiles = valuesDir.listFiles { file -> file.isFile && file.extension == "xml" } ?: emptyArray()

        val factory = createHardenedDocumentBuilderFactory()
        val builder = factory.newDocumentBuilder()

        for (file in xmlFiles) {
            try {
                val doc = builder.parse(file)
                doc.documentElement.normalize()

                // Parse <string name="...">
                val stringNodes = doc.getElementsByTagName("string")
                for (i in 0 until stringNodes.length) {
                    val element = stringNodes.item(i) as? Element ?: continue
                    val name = element.getAttribute("name")
                    val translatable = element.getAttribute("translatable")
                    if (translatable == "false") continue
                    if (name.isNotEmpty()) {
                        strings[name] = element.textContent.trim()
                    }
                }

                // Parse <plurals name="...">
                val pluralNodes = doc.getElementsByTagName("plurals")
                for (i in 0 until pluralNodes.length) {
                    val element = pluralNodes.item(i) as? Element ?: continue
                    val name = element.getAttribute("name")
                    if (name.isEmpty()) continue

                    val itemMap = plurals.getOrPut(name) { mutableMapOf() }
                    val itemNodes = element.getElementsByTagName("item")
                    for (j in 0 until itemNodes.length) {
                        val itemElement = itemNodes.item(j) as? Element ?: continue
                        val quantity = itemElement.getAttribute("quantity")
                        if (quantity.isNotEmpty()) {
                            itemMap[quantity] = itemElement.textContent.trim()
                        }
                    }
                }
            } catch (_: Exception) {
                // Ignore unparseable or non-resource XML files
            }
        }

        return ParsedResourceCatalog(
            localeTag = localeTag,
            strings = strings,
            plurals = plurals
        )
    }
}
