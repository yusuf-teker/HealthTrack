package com.yusufteker.healthtrack.core.i18n

/**
 * Auto-generated translation lookup table from `i18n/values-<lang>/strings.xml`.
 * Do not edit manually; run `python3 scripts/generate_i18n.py`.
 */
object GeneratedTranslations {
    fun translate(englishKey: String, language: AppLanguage): String? {
        val table: Map<String, String> = when (language) {
            AppLanguage.DE -> Translations_de.map
            AppLanguage.FR -> Translations_fr.map
            AppLanguage.ES -> Translations_es.map
            AppLanguage.IT -> Translations_it.map
            AppLanguage.PT -> Translations_pt.map
            AppLanguage.RU -> Translations_ru.map
            AppLanguage.JA -> Translations_ja.map
            AppLanguage.KO -> Translations_ko.map
            AppLanguage.ZH -> Translations_zh.map
            AppLanguage.NL -> Translations_nl.map
            else -> return null
        }
        return table[englishKey]
    }
}
