package com.inride.client.core.util

import android.content.Context
import com.inride.client.core.common.Preferences
import java.util.Locale

object CurrencyUtils {
    /**
     * Formats the currency amount dynamically based on the current app language.
     * In Arabic (RTL), concatenating "$amount $currency" ensures the BiDi engine
     * visually displays the currency symbol on the left side of the number.
     * In LTR (English), concatenating "$currency $amount" places it on the left.
     */
    fun formatCurrencyAmount(context: Context, amount: String, currency: String): String {
        val prefLang = Preferences.get(context, Preferences.KEY_LANGUAGE)
        val isArabic = prefLang == "ar" || (prefLang.isEmpty() && Locale.getDefault().language == "ar")
        return if (isArabic) {
            "$amount $currency"
        } else {
            "$currency $amount"
        }
    }

    /**
     * Formats a bonus amount with a plus sign.
     * In Arabic (RTL), appending "+" at the end of "$currency $amount" forces the RTL engine
     * to visually place the "+" on the left, rendering as "+ Currency Amount".
     */
    fun formatBonusAmount(context: Context, amount: String, currency: String): String {
        val prefLang = Preferences.get(context, Preferences.KEY_LANGUAGE)
        val isArabic = prefLang == "ar" || (prefLang.isEmpty() && Locale.getDefault().language == "ar")
        return if (isArabic) {
            "\u202A$currency $amount+\u202C"
        } else {
            "\u202A+$currency $amount\u202C"
        }
    }
}
