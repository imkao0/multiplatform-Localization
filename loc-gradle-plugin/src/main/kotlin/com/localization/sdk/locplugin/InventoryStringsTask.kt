package com.localization.sdk.locplugin

import org.gradle.api.DefaultTask
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.TaskAction

public abstract class InventoryStringsTask : DefaultTask() {

    @get:Input
    @get:Optional
    public abstract val maxHardcodedStrings: Property<Int>

    init {
        group = "localization"
        description = "Inventories legacy string resources and enforces maxHardcodedStrings ratchet"
    }

    @TaskAction
    public fun inventory() {
        val resDir = project.file("src/main/res/values")
        if (!resDir.exists()) {
            logger.lifecycle("[LocPlugin] No legacy res/values directory found.")
            return
        }

        val catalog = AndroidXmlParser.parseValuesDirectory(resDir, "en")
        val stringCount = catalog.strings.size
        val pluralCount = catalog.plurals.size
        val totalUnmigrated = stringCount + pluralCount

        logger.lifecycle("[LocPlugin] Legacy Inventory: $stringCount strings, $pluralCount plurals (total $totalUnmigrated unmigrated resources)")

        val limit = maxHardcodedStrings.orNull
        if (limit != null && totalUnmigrated > limit) {
            throw IllegalStateException(
                "[LocPlugin] Ratchet Violation! Unmigrated string count ($totalUnmigrated) exceeds maxHardcodedStrings limit ($limit). The number may only decrease."
            )
        }
    }
}
