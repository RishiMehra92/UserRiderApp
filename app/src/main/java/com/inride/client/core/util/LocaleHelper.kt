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


    @JvmStatic
    fun getLanguage(context: Context?): String? {
        if (context == null) return "en"

        // Check if language has been initialized (first launch or after logout)
        val isInitialized = Preferences.getBool(context, Preferences.KEY_IS_LANGUAGE_INITIALIZED)

        if (!isInitialized) {
            val systemLang = Locale.getDefault().language
            // Rule: If system language is Arabic, set app to Arabic. Else, default to English.
            val languageToSet = if (systemLang == "ar") "ar" else "en"

            // Persist the choice and mark as initialized
            Preferences.save(context, Preferences.KEY_LANGUAGE, languageToSet)
            Preferences.saveBool(context, Preferences.KEY_IS_LANGUAGE_INITIALIZED, true)

            return languageToSet
        }

        val lang = Preferences.get(context, Preferences.KEY_LANGUAGE)
        return if (lang.isNotEmpty()) lang else "en"
    }

    /**
     * Call this in attachBaseContext of Application and Activities
     */
    fun onAttach(context: Context): Context {
        val lang = getLanguage(context) ?: "en"
        return setLocale(context, lang)
    }

    fun setLocale(context: Context, language: String): Context {
        Preferences.save(context, Preferences.KEY_LANGUAGE, language)
        Preferences.saveBool(context, Preferences.KEY_IS_LANGUAGE_INITIALIZED, true)
        // Keep legacy key updated just in case any library depends on it
        persistLegacy(context, language)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            updateResources(context, language)!!
        } else {
            updateResourcesLegacy(context, language)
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

    @TargetApi(Build.VERSION_CODES.N)
    private fun updateResources(context: Context, language: String): Context? {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val configuration = context.getResources().getConfiguration()
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)

        return context.createConfigurationContext(configuration)
    }

    @Suppress("deprecation")
    private fun updateResourcesLegacy(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val resources = context.getResources()

        val configuration = resources.getConfiguration()
        configuration.locale = locale
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            configuration.setLayoutDirection(locale)
        }
        resources.updateConfiguration(configuration, resources.getDisplayMetrics())

        return context
    }
}