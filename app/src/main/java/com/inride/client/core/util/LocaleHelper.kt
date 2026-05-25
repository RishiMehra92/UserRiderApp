package com.inride.client.core.util

import android.annotation.TargetApi
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import com.inride.client.core.common.Preferences
import java.util.Locale

/**
 * This class is used to change your application locale and persist this change for the next time
 * that your app is going to be used.
 * 
 * 
 * You can also change the locale of your application on the fly by using the setLocale method.
 * 
 * 
 * Created by mohitkr.dhiman on 30/04/18.
 */
object LocaleHelper {
    private const val SELECTED_LANGUAGE = "Locale.Helper.Selected.Language"
    private var appStartLogged = false

    @JvmStatic
    fun getLanguage(context: Context?): String? {
        if (context == null) return "en"

        // Check if language has been initialized (first launch or after logout)
        val isInitialized = Preferences.getBool(context, Preferences.KEY_IS_LANGUAGE_INITIALIZED)
        var currentSaved = Preferences.get(context, Preferences.KEY_APP_LOCALE)
        if (currentSaved.isEmpty()) {
            currentSaved = Preferences.get(context, Preferences.KEY_LANGUAGE)
            if (currentSaved.isNotEmpty()) {
                Preferences.save(context, Preferences.KEY_APP_LOCALE, currentSaved)
            }
        }

        android.util.Log.e("LOCALE_HELPER_DEBUG", "--------------------------------------------------------")
        android.util.Log.e("LOCALE_HELPER_DEBUG", "getLanguage() called! Context: ${context.javaClass.name}")
        android.util.Log.e("LOCALE_HELPER_DEBUG", "Preferences KEY_IS_LANGUAGE_INITIALIZED read: $isInitialized")
        android.util.Log.e("LOCALE_HELPER_DEBUG", "Preferences KEY_APP_LOCALE read: '$currentSaved'")

        if (!isInitialized) {
            val systemLang = Locale.getDefault().language
            // Rule: If system language is Arabic, set app to Arabic. Else, default to English.
            val languageToSet = if (systemLang == "ar") "ar" else "en"

            android.util.Log.e("LOCALE_HELPER_DEBUG", "Language NOT initialized. Auto-detecting: '$languageToSet' (NOT saving to SharedPreferences here to avoid early context corruption)")
            android.util.Log.e("LOCALE_HELPER_DEBUG", "--------------------------------------------------------")

            return languageToSet
        }

        android.util.Log.e("LOCALE_HELPER_DEBUG", "Language IS initialized. Returning: '$currentSaved'")
        android.util.Log.e("LOCALE_HELPER_DEBUG", "--------------------------------------------------------")
        return if (currentSaved.isNotEmpty()) currentSaved else "en"
    }

    /**
     * Call this in attachBaseContext of Application and Activities
     */
    @JvmStatic
    fun onAttach(context: Context): Context {
        val lang = getLanguage(context) ?: "en"
        if (!appStartLogged) {
            appStartLogged = true
            android.util.Log.d(
                "LOCALE_FLOW",
                "event=app_start\n" +
                "saved_app_locale=$lang\n" +
                "locale_applied=true"
            )
        }
        return setLocale(context, lang, persist = false)
    }

    @JvmStatic
    @JvmOverloads
    fun setLocale(context: Context, language: String, persist: Boolean = true): Context {
        android.util.Log.e("LOCALE_HELPER_DEBUG", "setLocale() called! Context: ${context.javaClass.name}, Language: '$language', Persist: $persist")
        if (persist) {
            Preferences.save(context, Preferences.KEY_APP_LOCALE, language)
            Preferences.save(context, Preferences.KEY_LANGUAGE, language)
            Preferences.saveBool(context, Preferences.KEY_IS_LANGUAGE_INITIALIZED, true)
            // Keep legacy key updated just in case any library depends on it
            persistLegacy(context, language)

            android.util.Log.d(
                "LOCALE_FLOW",
                "event=language_changed\n" +
                "new_locale=$language\n" +
                "key_app_locale_saved=true\n" +
                "key_language_saved=true"
            )
        }

        val locale = Locale(language)
        Locale.setDefault(locale)

        // 1. Update resources configuration on the passed context/activity to apply immediately
        val resources = context.resources
        val configuration = resources.configuration
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        resources.updateConfiguration(configuration, resources.displayMetrics)

        // 2. Globally update the ApplicationContext resources as well so the entire app stays in sync
        val appContext = context.applicationContext
        if (appContext != null && appContext !== context) {
            val appResources = appContext.resources
            val appConfig = appResources.configuration
            appConfig.setLocale(locale)
            appConfig.setLayoutDirection(locale)
            appResources.updateConfiguration(appConfig, appResources.displayMetrics)
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.createConfigurationContext(configuration)
        } else {
            context
        }
    }

    private fun persistLegacy(context: Context?, language: String?) {
        try {
            @Suppress("DEPRECATION")
            val preferences = android.preference.PreferenceManager.getDefaultSharedPreferences(context)
            preferences.edit().putString(SELECTED_LANGUAGE, language).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}