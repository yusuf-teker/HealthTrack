package com.yusufteker.healthtrack.core.i18n

import java.util.Locale

actual fun detectSystemLanguage(): AppLanguage {
    val locale = Locale.getDefault()
    return AppLanguage.fromCode(locale.toLanguageTag())
        ?: AppLanguage.fromCode(locale.language)
        ?: AppLanguage.EN
}
