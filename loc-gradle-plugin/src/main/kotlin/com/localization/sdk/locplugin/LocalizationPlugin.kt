package com.localization.sdk.locplugin

import org.gradle.api.Plugin
import org.gradle.api.Project

public class LocalizationPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.tasks.register("compileCatalogs") {
            group = "localization"
            description = "Compiles Android XML resources into binary CBOR catalogs and generates L10n accessors"
            doLast {
                val resDir = project.file("src/main/res")
                if (!resDir.exists()) return@doLast

                val valueDirs = resDir.listFiles { file -> file.isDirectory && file.name.startsWith("values") } ?: return@doLast
                val catalogs = valueDirs.map { AndroidXmlParser.parseValuesDirectory(it) }
                val defaultCatalog = catalogs.firstOrNull { it.localeTag == "en" } ?: catalogs.firstOrNull() ?: return@doLast

                val validationErrors = TranslationValidator.validate(defaultCatalog, catalogs)
                if (validationErrors.isNotEmpty()) {
                    for (error in validationErrors) {
                        project.logger.error("[LocPlugin] ${error.localeTag}: ${error.message}")
                    }
                }

                val compiled = catalogs.map { CatalogCompiler.compile(it) }
                val outputDir = project.file("build/generated/source/localization/main")
                outputDir.mkdirs()

                val pkg = "com.localization.sdk.generated"
                val l10nCode = CatalogCodegen.generateL10nObject(defaultCatalog, pkg)
                val bundledCode = CatalogCodegen.generateBundledCatalogObject(compiled, pkg)

                project.file("${outputDir.path}/L10n.kt").writeText(l10nCode)
                project.file("${outputDir.path}/BundledCatalog.kt").writeText(bundledCode)
            }
        }

        project.tasks.register("inventoryStrings", InventoryStringsTask::class.java)

        project.tasks.register("exportXliff") {
            group = "localization"
            description = "Exports string resources to XLIFF 1.2 XML files for TMS backends"
            doLast {
                val resDir = project.file("src/main/res/values")
                if (!resDir.exists()) return@doLast

                val defaultCatalog = AndroidXmlParser.parseValuesDirectory(resDir, "en")
                val xliffXml = XliffTool.exportToXliff(defaultCatalog, targetLocaleTag = "fr")
                val exportDir = project.file("build/outputs/xliff")
                exportDir.mkdirs()
                project.file("${exportDir.path}/strings-fr.xliff").writeText(xliffXml)
                project.logger.lifecycle("[LocPlugin] Exported XLIFF 1.2 to ${exportDir.path}/strings-fr.xliff")
            }
        }
    }
}
