package com.korashigroup.deal.core.model

/** Text the backend sends in both languages, e.g. `{"ar": "قاهرة", "en": "Cairo"}`. */
data class LocalizedText(val ar: String, val en: String) {
    /** Picks the app language ("ar" or "en"); falls back to Arabic, the source language, when English is blank. */
    fun get(language: String): String = if (language == "en" && en.isNotBlank()) en else ar
}
