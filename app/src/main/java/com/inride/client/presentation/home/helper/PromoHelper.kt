package com.inride.client.presentation.home.helper

import com.inride.client.presentation.home.HomeActivity
import com.inride.client.core.util.AppLogger
import com.inride.client.presentation.home.ui.PromoBannerUiState
import com.inride.client.core.common.Preferences
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.domain.models.verifyOTP.PromoSetting
import com.inride.client.domain.models.verifyOTP.ChasingPromotion
import com.inride.client.presentation.home.ui.ChasingPromoBannerUiState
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
        // Recalculate peekHeight so the bottom sheet accounts for the promo strip height
        activity.updateFindDriverDynamicSpacing("PROMO_SHOWN")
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
        // Recalculate peekHeight so busy banner (if shown next) won't overlap the bottom sheet
        activity.updateFindDriverDynamicSpacing("PROMO_HIDDEN")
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

        fun logPromoVisibility(shown: Boolean, reason: String) {
            val isAvail = promoSetting != null && promoSetting.promo_id != null && promoSetting.promo_id > 0
            android.util.Log.d(
                "PROMO_VISIBILITY",
                "source=FIND_DRIVER_OPEN\n" +
                "promo_setting_available=$isAvail\n" +
                "promo_code=${promoSetting?.promo_code ?: ""}\n" +
                "rides_taken=${promoSetting?.rides_taken ?: 0}\n" +
                "max_per_user=${promoSetting?.max_per_user ?: 0}\n" +
                "promo_strip_shown=$shown\n" +
                "reason=$reason"
            )
        }

        // --- Schedule Guard ---
        // Promocodes and campaigns are only for normal rides.
        // Hide them if a schedule date/time is active.
        if (activity.isScheduleON) {
            android.util.Log.d("PROMO_UI", "promo_strip_hidden_schedule_active: hiding because isScheduleON=true")
            hidePromoBanner()
            activity.chasingPromoBannerState = ChasingPromoBannerUiState(isVisible = false)
            activity.setChasingBannerVisibility(false)
            
            // Still evaluate outstanding balance independently
            if (hasOutstanding) {
                val rawBalance = try { Preferences.get(activity.mContext, Preferences.WALLET_BALANCE) } catch (e: Exception) { balanceFloat.toString() }
                val currency = activity.mCurrency ?: Preferences.get(activity.mContext, Preferences.CURRENCY) ?: ""
                val message = "${activity.getString(R.string.you_have)} $currency $rawBalance ${activity.getString(R.string.outstanding)}"
                showOutstandingTopBanner(PromoBannerUiState(isVisible = true, title = message, isOutstanding = true, backgroundColorHex = "#002366"))
            } else {
                hideOutstandingTopBanner()
            }
            logPromoVisibility(false, "latest_backend_setting")
            return
        }

        // VALIDATION: promo_code_setting != null, promo_id exists, promo_id > 0
        val isValidPromo = promoSetting != null && promoSetting.promo_id != null && promoSetting.promo_id > 0

        if (isValidPromo) {
            android.util.Log.d("PROMO_UI", "promo_setting_loaded: promo_id=${promoSetting?.promo_id}, code=${promoSetting?.promo_code}")
        } else {
            android.util.Log.d("PROMO_UI", "promo_strip_hidden_invalid_promo: promoSetting=${promoSetting}, isValidPromo=false")
        }

        // Chasing promotion is for RETURNING users — always evaluate before the eligibility gate
        val hasChasingPromo = refreshChasingBanner()
        if (hasChasingPromo) {
            android.util.Log.d("PROMO_UI", "chasing_promotion is active, hiding standard promo banner")
            hidePromoBanner()
            // Still evaluate outstanding balance independently
            if (hasOutstanding) {
                val rawBalance = try { Preferences.get(activity.mContext, Preferences.WALLET_BALANCE) } catch (e: Exception) { balanceFloat.toString() }
                val currency = activity.mCurrency ?: Preferences.get(activity.mContext, Preferences.CURRENCY) ?: ""
                val message = "${activity.getString(R.string.you_have)} $currency $rawBalance ${activity.getString(R.string.outstanding)}"
                showOutstandingTopBanner(PromoBannerUiState(isVisible = true, title = message, isOutstanding = true, backgroundColorHex = "#002366"))
            } else {
                hideOutstandingTopBanner()
            }
            logPromoVisibility(false, "chasing_promotion_active")
            return
        }

        // --- Eligibility gate ---
        // new_user_promo_eligible = 1 → new user, show promo strip
        // new_user_promo_eligible = 0 → existing user (has prior rides), hide promo strip entirely
        val newUserPromoEligible = Preferences.getInt(activity.mContext, Preferences.KEY_NEW_USER_PROMO_ELIGIBLE)
        android.util.Log.d("PROMO_UI", "new_user_promo_eligible: value=$newUserPromoEligible")

        if (!isValidPromo) {
            android.util.Log.d("PROMO_UI", "promo_strip_hidden_not_eligible: new_user_promo_eligible=$newUserPromoEligible, hiding strip")
            hidePromoBanner()
            // Still evaluate outstanding balance independently — it's unrelated to promo eligibility
            if (hasOutstanding) {
                val rawBalance = try { Preferences.get(activity.mContext, Preferences.WALLET_BALANCE) } catch (e: Exception) { balanceFloat.toString() }
                val currency = activity.mCurrency ?: Preferences.get(activity.mContext, Preferences.CURRENCY) ?: ""
                val message = "${activity.getString(R.string.you_have)} $currency $rawBalance ${activity.getString(R.string.outstanding)}"
                showOutstandingTopBanner(PromoBannerUiState(isVisible = true, title = message, isOutstanding = true, backgroundColorHex = "#002366"))
            } else {
                hideOutstandingTopBanner()
            }
            logPromoVisibility(false, "latest_backend_setting")
            return
        }

        // --- Progress UI business logic (only reached when new_user_promo_eligible == 1) ---
        val maxPerUser = promoSetting?.max_per_user ?: 0
        android.util.Log.d("PROMO_UI", "max_per_user_value: maxPerUser=$maxPerUser")

        val ridesTaken = promoSetting?.rides_taken ?: 0
        android.util.Log.d("PROMO_UI", "rides_taken_value: ridesTaken=$ridesTaken, newUserPromoEligible=$newUserPromoEligible")

        // --- Guard: all promo rides exhausted ---
        // If rides_taken >= max_per_user (and a limit exists), the user has used every promo ride.
        // Hide the strip so they don't see an "Apply Code" prompt they can't use.
        if (maxPerUser > 0 && ridesTaken >= maxPerUser) {
            android.util.Log.d("PROMO_UI", "promo_strip_hidden_exhausted: ridesTaken=$ridesTaken >= maxPerUser=$maxPerUser")
            hidePromoBanner()
            if (hasOutstanding) {
                val rawBalance = try { Preferences.get(activity.mContext, Preferences.WALLET_BALANCE) } catch (e: Exception) { balanceFloat.toString() }
                val currency = activity.mCurrency ?: Preferences.get(activity.mContext, Preferences.CURRENCY) ?: ""
                val message = "${activity.getString(R.string.you_have)} $currency $rawBalance ${activity.getString(R.string.outstanding)}"
                showOutstandingTopBanner(PromoBannerUiState(isVisible = true, title = message, isOutstanding = true, backgroundColorHex = "#002366"))
            } else {
                hideOutstandingTopBanner()
            }
            logPromoVisibility(false, "latest_backend_setting")
            return
        }

        // --- Guard: blank promo title or description ---
        // A promo with no displayable content makes no sense to show to the user.
        val promoTitle = promoSetting?.promo_title?.trim() ?: ""
        val promoDesc  = promoSetting?.promo_desc?.trim()  ?: ""
        if (!isValidPromo || promoTitle.isBlank()) {
            android.util.Log.d("PROMO_UI", "promo_strip_hidden_blank_content: title='$promoTitle', desc='$promoDesc'")
            hidePromoBanner()
            if (hasOutstanding) {
                val rawBalance = try { Preferences.get(activity.mContext, Preferences.WALLET_BALANCE) } catch (e: Exception) { balanceFloat.toString() }
                val currency = activity.mCurrency ?: Preferences.get(activity.mContext, Preferences.CURRENCY) ?: ""
                val message = "${activity.getString(R.string.you_have)} $currency $rawBalance ${activity.getString(R.string.outstanding)}"
                showOutstandingTopBanner(PromoBannerUiState(isVisible = true, title = message, isOutstanding = true, backgroundColorHex = "#002366"))
            } else {
                hideOutstandingTopBanner()
            }
            logPromoVisibility(false, "latest_backend_setting")
            return
        }

        val shouldShowProgress = maxPerUser > 1
        val safeRidesTaken = ridesTaken.coerceIn(0, maxPerUser)
        val currentStep = safeRidesTaken

        android.util.Log.d(
            "PROMO_USAGE_FLOW",
            "source=find_driver_ui\n" +
            "promo_code=${promoSetting?.promo_code ?: ""}\n" +
            "display_used=$currentStep\n" +
            "display_total=$maxPerUser\n" +
            "display_text=$promoTitle\n" +
            "used_source=promo_code_setting.rides_taken\n" +
            "total_source=promo_code_setting.max_per_user"
        )

        if (shouldShowProgress) {
            android.util.Log.d("PROMO_UI", "promo_progress_visible: maxPerUser=$maxPerUser, currentStep=$currentStep, safeRidesTaken=$safeRidesTaken")
            android.util.Log.d("PROMO_UI", "promo_progress_current_step: step=$currentStep/$maxPerUser")
        } else {
            android.util.Log.d("PROMO_UI", "promo_progress_hidden_max_per_user_zero_or_one: maxPerUser=$maxPerUser")
        }

        val hasPromo = (isValidPromo && !activity.isPromoApplied) || activity.isPromoVisible

        if (isValidPromo && !activity.isPromoApplied && !hasPromo) {
             // PROMO_VISIBILITY: promo_hide_blocked_valid_login_promo_exists
             android.util.Log.d("PROMO_VISIBILITY", "promo_hide_blocked_valid_login_promo_exists: valid promo found in session")
        }

        fun buildPromoBannerState() = PromoBannerUiState(
            isVisible = true,
            title = promoTitle,
            description = promoDesc,
            imageUrl = promoSetting?.promo_icon ?: "",
            isApplied = false,
            backgroundColorHex = promoSetting?.popup_colur_code ?: "",
            showProgress = newUserPromoEligible == 1,
            progressCurrent = ridesTaken,
            progressTotal = maxPerUser
        )

        if (hasOutstanding) {
            val rawBalance = try { Preferences.get(activity.mContext, Preferences.WALLET_BALANCE) } catch (e: Exception) { balanceFloat.toString() }
            val currency = activity.mCurrency ?: Preferences.get(activity.mContext, Preferences.CURRENCY) ?: ""
            val message = "${activity.getString(R.string.you_have)} $currency $rawBalance ${activity.getString(R.string.outstanding)}"
            val outstandingState = PromoBannerUiState(
                isVisible = true,
                title = message,
                isOutstanding = true,
                backgroundColorHex = "#002366"
            )

            // Always show outstanding at top as per new priority (Top Toolbar > Outstanding > Map > ...)
            showOutstandingTopBanner(outstandingState)

            if (hasPromo) {
                val state = buildPromoBannerState()
                android.util.Log.d("PROMO_UI", "promo_strip_rendered: title=${state.title}, showProgress=${state.showProgress}, step=${state.progressCurrent}/${state.progressTotal}")
                showPromoBanner(state)
                logPromoVisibility(true, "latest_backend_setting")
            } else {
                hidePromoBanner()
                logPromoVisibility(false, "latest_backend_setting")
            }
        } else {
            // No outstanding balance
            hideOutstandingTopBanner()
            if (hasPromo) {
                val state = buildPromoBannerState()
                android.util.Log.d("PROMO_UI", "promo_strip_rendered: title=${state.title}, showProgress=${state.showProgress}, step=${state.progressCurrent}/${state.progressTotal}")
                showPromoBanner(state)
                logPromoVisibility(true, "latest_backend_setting")
            } else {
                hidePromoBanner()
                logPromoVisibility(false, "latest_backend_setting")
            }
        }
    }

    /**
     * Reads the persisted `chasing_promotion` JSON and updates [HomeActivity.chasingPromoBannerState].
     * Called every time [refreshBanners] runs (login, session sync, etc.).
     */
    fun refreshChasingBanner(): Boolean {
        if (activity.isScheduleON) {
            activity.chasingPromoBannerState = ChasingPromoBannerUiState(isVisible = false)
            activity.setChasingBannerVisibility(false)
            return false
        }
        val json = Preferences.get(activity.mContext, Preferences.KEY_CHASING_PROMOTION)
        if (json.isNullOrBlank()) {
            activity.chasingPromoBannerState = ChasingPromoBannerUiState(isVisible = false)
            activity.setChasingBannerVisibility(false)
            android.util.Log.d("CHASING_PROMO", "chasing_banner_hidden: no data in preferences")
            return false
        }
        try {
            val type = object : TypeToken<List<ChasingPromotion>>() {}.type
            val tiers: List<ChasingPromotion> = GsonBuilder().create().fromJson(json, type) ?: emptyList()
            if (tiers.isEmpty()) {
                activity.chasingPromoBannerState = ChasingPromoBannerUiState(isVisible = false)
                activity.setChasingBannerVisibility(false)
                android.util.Log.d("CHASING_PROMO", "chasing_banner_hidden: empty list")
                return false
            }
            val selection = com.inride.client.presentation.home.ui.ChasingPromoSelector.select(tiers)
            val selected = selection.selected
            
            if (selected == null) {
                activity.chasingPromoBannerState = ChasingPromoBannerUiState(isVisible = false)
                activity.setChasingBannerVisibility(false)
                android.util.Log.d("CHASING_PROMO", "chasing_banner_hidden: no active/selected promotion found")
                return false
            }

            var maxPerUser = 0
            var ridesTaken = 0
            val promoJson = Preferences.get(activity.mContext, Preferences.KEY_PROMO_SETTING)
            if (!promoJson.isNullOrEmpty()) {
                try {
                    val promoSetting = GsonBuilder().create().fromJson<PromoSetting>(
                        promoJson,
                        object : TypeToken<PromoSetting?>() {}.type
                    )
                    maxPerUser = promoSetting?.max_per_user ?: 0
                    ridesTaken = promoSetting?.rides_taken ?: 0
                } catch (e: Exception) {
                    logger.e("Failed to parse promo settings in refreshChasingBanner", e)
                }
            }

            activity.chasingPromoBannerState = ChasingPromoBannerUiState(
                isVisible = true,
                tiers = tiers,
                ridesTaken = ridesTaken,
                maxPerUser = maxPerUser,
                selectedPromotion = selected,
                nextPromotion = selection.next,
                showEndFlag = selection.showEndFlag
            )
            activity.setChasingBannerVisibility(true)
            android.util.Log.d("CHASING_PROMO", "chasing_banner_shown: selected=${selected.title}, next=${selection.next?.title}, showEndFlag=${selection.showEndFlag}")
            return true
        } catch (e: Exception) {
            activity.chasingPromoBannerState = ChasingPromoBannerUiState(isVisible = false)
            activity.setChasingBannerVisibility(false)
            android.util.Log.e("CHASING_PROMO", "chasing_banner_parse_error: ${e.message}")
            return false
        }
    }
}
