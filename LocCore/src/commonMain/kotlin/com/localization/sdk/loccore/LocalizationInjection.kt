package com.localization.sdk.loccore

import com.localization.sdk.loccatalog.CatalogSet
import com.localization.sdk.loccommon.LocaleTag

/**
 * Service container facade for the Localization SDK.
 */
public class LocalizationInjection(
    public val catalogSet: CatalogSet,
    public val localeManager: LocaleManager,
    public val stringsManager: StringsManager
) {

    public companion object {

        private var _instance: LocalizationInjection? = null

        /**
         * Global singleton instance of [LocalizationInjection].
         *
         * @throws IllegalStateException if [initialize] has not been called.
         */
        public val instance: LocalizationInjection
            get() = _instance ?: throw IllegalStateException("LocalizationInjection has not been initialized. Call LocalizationInjection.initialize(...) first.")

        /**
         * Initializes the SDK container singleton.
         */
        public fun initialize(
            catalogSet: CatalogSet,
            defaultLocale: LocaleTag,
            supportedLocales: Set<LocaleTag> = catalogSet.supportedLocales,
            systemLocaleProvider: SystemLocaleProvider = createPlatformSystemLocaleProvider(),
            preferenceStore: LocalePreferenceStore = createPlatformLocalePreferenceStore(),
            missingKeyPolicy: MissingKeyPolicy = MissingKeyPolicy.SENTINEL,
            missingKeyListener: MissingKeyListener? = null
        ): LocalizationInjection {
            val localeManager = LocaleManager(
                supportedLocales = supportedLocales,
                defaultLocale = defaultLocale,
                systemLocaleProvider = systemLocaleProvider,
                preferenceStore = preferenceStore
            )

            val stringsManager = StringsManager(
                catalogSet = catalogSet,
                localeManager = localeManager,
                missingKeyPolicy = missingKeyPolicy,
                missingKeyListener = missingKeyListener
            )

            val container = LocalizationInjection(
                catalogSet = catalogSet,
                localeManager = localeManager,
                stringsManager = stringsManager
            )

            _instance = container
            return container
        }
    }
}
