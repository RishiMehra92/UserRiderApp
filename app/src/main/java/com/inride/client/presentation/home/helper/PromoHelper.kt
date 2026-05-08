package com.inride.client.presentation.home.helper

import com.inride.client.presentation.home.HomeActivity
import com.inride.client.core.util.AppLogger
import com.inride.client.presentation.home.ui.PromoBannerUiState
import com.inride.client.core.common.Preferences
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.domain.models.verifyOTP.PromoSetting
import com.inride.client.R
import android.view.View

class PromoHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<PromoHelper>()

    fun showPromoBanner(state: PromoBannerUiState) {
        logger.d("showPromoBanner: title=${state.title}")
        val wasVisible = activity.isPromoVisible
        activity.promoBannerState = state
        activity.isPromoVisible = state.isVisible
        if (state.isVisible) {
            android.util.Log.i("BOOK_AGAIN_PERF", "promo_loaded: ${System.currentTimeMillis()}")
        }
        activity.setCashbackVisibility(state.isVisible)
        // PROMO_VISIBILITY: promo_strip_shown_from_login_setting
        if (state.isVisible && !state.isOutstanding) {
            android.util.Log.d("PROMO_VISIBILITY", "promo_strip_shown_from_login_setting: title=${state.title}")
        }
        activity.binding?.includeFindDriver?.composePromoBanner?.alpha = 1f
        activity.updateMapOverlayPositions()
    }

    fun showOutstandingTopBanner(state: PromoBannerUiState) {
        logger.d("showOutstandingTopBanner: title=${state.title}")
        val wasVisible = activity.binding?.includeFindDriver?.composeOutstandingTopBanner?.visibility == View.VISIBLE
        activity.outstandingTopBannerState = state
        activity.binding?.includeFindDriver?.composeOutstandingTopBanner?.visibility =
            if (state.isVisible) View.VISIBLE else View.GONE
    }

    fun updateVehicleListContainerStyle(isExpanded: Boolean) {
        logger.d("updateVehicleListContainerStyle: isExpanded=$isExpanded")
        // Logic to update UI styles based on sheet state
    }

    fun hidePromoBanner() {
        // PROMO_VISIBILITY: promo_hidden_reason
        android.util.Log.d("PROMO_VISIBILITY", "promo_hidden_reason: hidePromoBanner called")
        val wasVisible = activity.isPromoVisible
        activity.isPromoVisible = false
        activity.promoBannerState = activity.promoBannerState.copy(isVisible = false, isOutstanding = false)
        activity.setCashbackVisibility(false)
        activity.updateMapOverlayPositions()
    }

    fun hideOutstandingTopBanner() {
        logger.d("hideOutstandingTopBanner: Hiding top banner")
        val wasVisible = activity.binding?.includeFindDriver?.composeOutstandingTopBanner?.visibility == View.VISIBLE
        activity.outstandingTopBannerState = activity.outstandingTopBannerState.copy(isVisible = false)
        activity.binding?.includeFindDriver?.composeOutstandingTopBanner?.visibility = View.GONE
    }

    /**
     * Re-evaluates both outstanding balance and promo availability to decide
     * which banner should be shown and where (top vs bottom).
     */
    fun refreshBanners() {
        val balanceFloat = Preferences.getDouble(activity.mContext, Preferences.WALLET_BALANCE)
        val hasOutstanding = balanceFloat < 0

        var promoSetting: PromoSetting? = null
        val promoJson = Preferences.get(activity.mContext, Preferences.KEY_PROMO_SETTING)
        if (!promoJson.isNullOrEmpty()) {
            try {
                promoSetting = GsonBuilder().create().fromJson<PromoSetting>(
                    promoJson,
                    object : TypeToken<PromoSetting?>() {}.type
                )
                // PROMO_VISIBILITY: find_driver_promo_loaded_from_session
                android.util.Log.d("PROMO_VISIBILITY", "find_driver_promo_loaded_from_session: promo_id=${promoSetting?.promo_id}")
            } catch (e: Exception) {
                logger.e("Failed to parse promo settings", e)
            }
        }

        // VALIDATION: promo_code_setting != null, promo_id exists, promo_id > 0
        val isValidPromo = promoSetting != null && promoSetting.promo_id != null && promoSetting.promo_id > 0
        
        val hasPromo = (isValidPromo && !activity.isPromoApplied) || activity.isPromoVisible

        if (isValidPromo && !activity.isPromoApplied && !hasPromo) {
             // PROMO_VISIBILITY: promo_hide_blocked_valid_login_promo_exists
             android.util.Log.d("PROMO_VISIBILITY", "promo_hide_blocked_valid_login_promo_exists: valid promo found in session")
        }

        if (hasOutstanding) {
            val rawBalance = try { Preferences.get(activity.mContext, Preferences.WALLET_BALANCE) } catch (e: Exception) { balanceFloat.toString() }
            val message = "${activity.getString(R.string.you_have)} ${activity.mCurrency} $rawBalance ${activity.getString(R.string.outstanding)}"
            val outstandingState = PromoBannerUiState(
                isVisible = true,
                title = message,
                isOutstanding = true,
                backgroundColorHex = "#002366"
            )

            // Always show outstanding at top as per new priority (Top Toolbar > Outstanding > Map > ...)
            showOutstandingTopBanner(outstandingState)

            if (hasPromo) {
                showPromoBanner(
                    PromoBannerUiState(
                        isVisible = true,
                        title = promoSetting?.promo_title ?: "",
                        description = promoSetting?.promo_desc ?: "",
                        imageUrl = promoSetting?.promo_icon ?: "",
                        isApplied = false,
                        backgroundColorHex = promoSetting?.popup_colur_code ?: ""
                    )
                )
            } else {
                hidePromoBanner()
            }
        } else {
            // No outstanding balance
            hideOutstandingTopBanner()
            if (hasPromo) {
                showPromoBanner(
                    PromoBannerUiState(
                        isVisible = true,
                        title = promoSetting?.promo_title ?: "",
                        description = promoSetting?.promo_desc ?: "",
                        imageUrl = promoSetting?.promo_icon ?: "",
                        isApplied = false,
                        backgroundColorHex = promoSetting?.popup_colur_code ?: ""
                    )
                )
            } else {
                hidePromoBanner()
            }
        }
    }
}
