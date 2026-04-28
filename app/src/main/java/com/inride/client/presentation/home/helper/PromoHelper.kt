package com.inride.client.presentation.home.helper

import com.inride.client.presentation.home.HomeActivity
import com.inride.client.core.util.AppLogger
import com.inride.client.presentation.home.ui.PromoBannerUiState
import android.view.View

class PromoHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<PromoHelper>()

    fun showPromoBanner(state: PromoBannerUiState) {
        logger.d("showPromoBanner: title=${state.title}")
        activity.promoBannerState = state
        activity.isPromoVisible = state.isVisible
        activity.binding?.includeFindDriver?.composePromoBanner?.visibility =
            if (state.isVisible) View.VISIBLE else View.GONE
        activity.binding?.includeFindDriver?.composePromoBanner?.alpha = 1f
    }

    fun updateVehicleListContainerStyle(isExpanded: Boolean) {
        logger.d("updateVehicleListContainerStyle: isExpanded=$isExpanded")
        // Logic to update UI styles based on sheet state
    }

    fun hidePromoBanner() {
        logger.d("hidePromoBanner: Hiding promo banners")
        activity.isPromoVisible = false
        activity.promoBannerState = activity.promoBannerState.copy(isVisible = false)
        activity.binding?.includeFindDriver?.composePromoBanner?.visibility = View.GONE
        // Hide the actual views/compose states related to promos
    }
}
