package com.yusufteker.healthtrack.core.i18n

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Supported languages across HealthTrack (KMP App, Web & Backend).
 * All currently supported languages are LTR.
 */
enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val englishName: String,
    val shortLabel: String,
    val bcp47Tag: String
) {
    TR(code = "tr", nativeLabel = "Türkçe", englishName = "Turkish", shortLabel = "TR", bcp47Tag = "tr-TR"),
    EN(code = "en", nativeLabel = "English", englishName = "English", shortLabel = "EN", bcp47Tag = "en-US"),
    DE(code = "de", nativeLabel = "Deutsch", englishName = "German", shortLabel = "DE", bcp47Tag = "de-DE"),
    FR(code = "fr", nativeLabel = "Français", englishName = "French", shortLabel = "FR", bcp47Tag = "fr-FR"),
    ES(code = "es", nativeLabel = "Español", englishName = "Spanish", shortLabel = "ES", bcp47Tag = "es-ES"),
    IT(code = "it", nativeLabel = "Italiano", englishName = "Italian", shortLabel = "IT", bcp47Tag = "it-IT"),
    PT(code = "pt", nativeLabel = "Português", englishName = "Portuguese", shortLabel = "PT", bcp47Tag = "pt-PT"),
    RU(code = "ru", nativeLabel = "Русский", englishName = "Russian", shortLabel = "RU", bcp47Tag = "ru-RU"),
    JA(code = "ja", nativeLabel = "日本語", englishName = "Japanese", shortLabel = "JA", bcp47Tag = "ja-JP"),
    KO(code = "ko", nativeLabel = "한국어", englishName = "Korean", shortLabel = "KO", bcp47Tag = "ko-KR"),
    ZH(code = "zh", nativeLabel = "简体中文", englishName = "Simplified Chinese", shortLabel = "ZH", bcp47Tag = "zh-CN"),
    NL(code = "nl", nativeLabel = "Nederlands", englishName = "Dutch", shortLabel = "NL", bcp47Tag = "nl-NL");

    companion object {
        fun fromCode(code: String?): AppLanguage? {
            if (code.isNullOrBlank()) return null
            val normalized = code.trim().lowercase().replace('_', '-')
            val primary = normalized.substringBefore('-')
            return entries.firstOrNull { it.code == primary }
        }
    }
}

/**
 * Detects the host OS / browser language, falling back to [AppLanguage.EN] if unsupported.
 */
expect fun detectSystemLanguage(): AppLanguage

/**
 * Central reactive language state for both `core` engines and Compose UI.
 */
object LocalizationManager {
    const val KEY_APP_LANGUAGE = "ht_app_language"

    private val _languageFlow = MutableStateFlow(AppLanguage.TR)
    val languageFlow: StateFlow<AppLanguage> = _languageFlow.asStateFlow()

    val currentLanguage: AppLanguage
        get() = _languageFlow.value

    fun init(settings: Settings): AppLanguage {
        val saved = AppLanguage.fromCode(settings.getStringOrNull(KEY_APP_LANGUAGE))
        val resolved = saved ?: detectSystemLanguage()
        _languageFlow.value = resolved
        return resolved
    }

    fun setLanguage(language: AppLanguage, settings: Settings? = null) {
        _languageFlow.value = language
        settings?.putString(KEY_APP_LANGUAGE, language.code)
    }

    fun isTurkish(lang: AppLanguage = currentLanguage): Boolean = lang == AppLanguage.TR
}

fun trEn(tr: String, en: String, lang: AppLanguage = LocalizationManager.currentLanguage): String =
    when (lang) {
        AppLanguage.TR -> tr
        AppLanguage.EN -> en
        else -> GeneratedTranslations.translate(en, lang) ?: en
    }

fun trEnFmt(
    tr: String,
    en: String,
    vararg args: Any?,
    lang: AppLanguage = LocalizationManager.currentLanguage
): String {
    var result = trEn(tr, en, lang)
    args.forEachIndexed { index, arg ->
        result = result.replace("{$index}", arg?.toString() ?: "")
    }
    return result
}
