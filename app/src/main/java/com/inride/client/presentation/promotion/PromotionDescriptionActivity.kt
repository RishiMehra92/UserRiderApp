package com.inride.client.presentation.promotion

import android.os.Bundle
import com.inride.client.core.util.AppLogger
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.inride.client.R
import com.inride.client.presentation.promotion.Pmodel.Cashbackey
import com.inride.client.core.common.Preferences
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.presentation.promotion.ui.PromotionDescriptionScreen
import com.inride.client.presentation.promotion.ui.PromotionDescriptionUiState
import com.inride.client.presentation.promotion.ui.CashbackItemUi
import com.inride.client.core.base.BaseComposeActivity

/**
 * Compose version of PromotionDescriptionActivity (Hilt + Compose).
 * Old PromotionDescriptionActivity.java remains UNTOUCHED.
 */
@AndroidEntryPoint
class PromotionDescriptionActivity : BaseComposeActivity() {

    private var uiState by mutableStateOf(PromotionDescriptionUiState())

    override val logger = AppLogger.create<PromotionDescriptionActivity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ChangeLang()

        // ── Parse intent extras (same keys as old activity) ──
        val title = intent.getStringExtra("title") ?: ""
        val description = intent.getStringExtra("description") ?: ""
        val promoImage = intent.getStringExtra("promoImage") ?: ""
        val bgColorStr = intent.getStringExtra("bg_color") ?: ""
        val fontColorStr = intent.getStringExtra("font_color") ?: ""
        val cashbackListJson = intent.getStringExtra("cashBackList") ?: ""
        val termsNConds = intent.getStringExtra("terms_n_conds") ?: ""

        logger.d("title=$title, bg_color='$bgColorStr', font_color='$fontColorStr'")

        // Parse colors safely — handle null, empty, and invalid
        val bgColor = parseColorSafe(bgColorStr, Color.White)
        val fontColor = parseColorSafe(fontColorStr, Color(0xFF2F313E))

        // Parse cashback list
        val cashbackItems = parseCashbackList(cashbackListJson)

        uiState = PromotionDescriptionUiState(
            title = title,
            description = description,
            promoImageUrl = promoImage,
            termsAndConditions = termsNConds,
            bgColor = bgColor,
            fontColor = fontColor,
            cashbackItems = cashbackItems
        )

        setThemedContent {
                PromotionDescriptionScreen(
                    uiState = uiState,
                    onCloseClick = { finish() },
                    onOkClick = { finish() }
                )
            }
    }

    /**
     * Safely parse a color string. Returns [fallback] for null, empty, or invalid values.
     */
    private fun parseColorSafe(colorStr: String?, fallback: Color): Color {
        if (colorStr.isNullOrBlank()) return fallback
        return try {
            val normalized = if (!colorStr.startsWith("#")) "#$colorStr" else colorStr
            Color(android.graphics.Color.parseColor(normalized))
        } catch (e: Exception) {
            logger.w("Failed to parse color: '$colorStr'", e)
            fallback
        }
    }

    private fun parseCashbackList(json: String): List<CashbackItemUi> {
        if (json.isBlank()) return emptyList()
        return try {
            val type = object : TypeToken<List<Cashbackey>>() {}.type
            val list: List<Cashbackey> = Gson().fromJson(json, type)
            list.map {
                CashbackItemUi(
                    key = it.key ?: "",
                    value = localizeSarValue(it.values ?: "")
                )
            }
        } catch (e: Exception) {
            logger.w("Failed to parse cashback list", e)
            emptyList()
        }
    }

    private fun localizeSarValue(value: String): String {
        val language = Preferences.get(this, Preferences.KEY_LANGUAGE).ifEmpty { "en" }
        return if (language == "ar") {
            value.replace("SAR", getString(R.string.sar), ignoreCase = true)
        } else {
            value
        }
    }

    @Suppress("DEPRECATION")
    private fun ChangeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
