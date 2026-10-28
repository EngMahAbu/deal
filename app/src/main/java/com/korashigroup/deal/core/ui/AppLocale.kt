package com.korashigroup.deal.core.ui

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.core.content.edit
import java.util.Locale

/**
 * Switches the app between Arabic and English without touching the phone's language (the drawer's language pill).
 *
 * Android 13+ keeps a per-app language itself ([LocaleManager]), which also shows in the system app settings and
 * recreates the activity. Older versions have no such store, so the choice goes into a small SharedPreferences
 * file: [wrap] must read it synchronously in `attachBaseContext`, before any screen draws, which DataStore cannot.
 */
object AppLocale {
    private const val PREFS = "app_locale"
    private const val KEY_LANGUAGE = "language"

    /** [language] is "ar" or "en". */
    fun switchTo(activity: Activity, language: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.getSystemService(LocaleManager::class.java).applicationLocales =
                LocaleList.forLanguageTags(language)
        } else {
            prefs(activity).edit { putString(KEY_LANGUAGE, language) }
            activity.recreate()
        }
    }

    /** Applies the saved language below Android 13; a no-op above it, where the system already does. */
    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
        val language = prefs(base).getString(KEY_LANGUAGE, null) ?: return base
        val locale = Locale.forLanguageTag(language)
        // Accept-Language reads the default locale (SystemLanguageProvider), so keep it in step.
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        return base.createConfigurationContext(config)
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
