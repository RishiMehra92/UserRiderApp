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
        activity.binding?.includeFindDriver?.composePromoBanner?.visibility =
            if (state.isVisible) View.VISIBLE else View.GONE
        activity.binding?.includeFindDriver?.composePromoBanner?.alpha = 1f

        if (wasVisible != state.isVisible) {
            activity.mapHelper.updateFindDriverCameraBoundsDebounced(if (state.isVisible) "promo_visible" else "promo_hidden")
        }
    }

    fun showOutstandingTopBanner(state: PromoBannerUiState) {
        logger.d("showOutstandingTopBanner: title=${state.title}")
        val wasVisible = activity.binding?.includeFindDriver?.composeOutstandingTopBanner?.visibility == View.VISIBLE
        activity.outstandingTopBannerState = state
        activity.binding?.includeFindDriver?.composeOutstandingTopBanner?.visibility =
            if (state.isVisible) View.VISIBLE else View.GONE

        if (wasVisible != state.isVisible) {
            activity.mapHelper.updateFindDriverCameraBoundsDebounced(if (state.isVisible) "outstanding_visible" else "outstanding_hidden")
        }
    }

    fun updateVehicleListContainerStyle(isExpanded: Boolean) {
        logger.d("updateVehicleListContainerStyle: isExpanded=$isExpanded")
        // Logic to update UI styles based on sheet state
    }

    fun hidePromoBanner() {
        logger.d("hidePromoBanner: Hiding promo banners")
        val wasVisible = activity.isPromoVisible
        activity.isPromoVisible = false
        activity.promoBannerState = activity.promoBannerState.copy(isVisible = false, isOutstanding = false)
        activity.binding?.includeFindDriver?.composePromoBanner?.visibility = View.GONE
        
        if (wasVisible) {
            activity.mapHelper.updateFindDriverCameraBoundsDebounced("promo_hidden")
        }
    }

    fun hideOutstandingTopBanner() {
        logger.d("hideOutstandingTopBanner: Hiding top banner")
        val wasVisible = activity.binding?.includeFindDriver?.composeOutstandingTopBanner?.visibility == View.VISIBLE
        activity.outstandingTopBannerState = activity.outstandingTopBannerState.copy(isVisible = false)
        activity.binding?.includeFindDriver?.composeOutstandingTopBanner?.visibility = View.GONE

        if (wasVisible) {
            activity.mapHelper.updateFindDriverCameraBoundsDebounced("outstanding_hidden")
        }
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
            } catch (e: Exception) {
                logger.e("Failed to parse promo settings", e)
            }
        }

        val hasPromo = (promoSetting != null && promoSetting.promo_id != 0 && activity.appliedPromo == 0) || activity.isPromoVisible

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
