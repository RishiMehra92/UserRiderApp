package com.inride.client.presentation.home.helper

import android.content.Context
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.domain.models.verifyOTP.ChasingPromotion
import com.inride.client.presentation.home.ui.ChasingPromoBannerUiState
import com.inride.client.presentation.home.ui.ChasingPromoSelector
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object ChasingPromotionManager {

    private val _bannerUiState = MutableStateFlow(ChasingPromoBannerUiState(isVisible = false))
    val bannerUiState: StateFlow<ChasingPromoBannerUiState> = _bannerUiState.asStateFlow()

    private val _remainingTimeStr = MutableStateFlow("")
    val remainingTimeStr: StateFlow<String> = _remainingTimeStr.asStateFlow()

    private var countdownJob: Job? = null
    private val managerScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val utcFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    @JvmStatic
    fun refresh(context: Context) {
        val json = Preferences.get(context, Preferences.KEY_CHASING_PROMOTION)
        if (json.isNullOrBlank()) {
            stopCountdown()
            _bannerUiState.value = ChasingPromoBannerUiState(isVisible = false)
            _remainingTimeStr.value = ""
            return
        }

        try {
            val type = object : TypeToken<List<ChasingPromotion>>() {}.type
            val tiers: List<ChasingPromotion> = GsonBuilder().create().fromJson(json, type) ?: emptyList()
            if (tiers.isEmpty()) {
                stopCountdown()
                _bannerUiState.value = ChasingPromoBannerUiState(isVisible = false)
                _remainingTimeStr.value = ""
                return
            }

            val selection = ChasingPromoSelector.select(tiers)
            val selected = selection.selected

            if (selected == null) {
                stopCountdown()
                _bannerUiState.value = ChasingPromoBannerUiState(isVisible = false)
                _remainingTimeStr.value = ""
                return
            }

            val isExpired = selected.isExpired == 1
            if (isExpired) {
                stopCountdown()
                _bannerUiState.value = ChasingPromoBannerUiState(isVisible = false)
                _remainingTimeStr.value = ""
                return
            }

            var maxPerUser = 0
            var ridesTaken = 0
            val promoJson = Preferences.get(context, Preferences.KEY_PROMO_SETTING)
            if (!promoJson.isNullOrEmpty()) {
                try {
                    val promoSetting = GsonBuilder().create().fromJson<com.inride.client.domain.models.verifyOTP.PromoSetting>(
                        promoJson,
                        object : TypeToken<com.inride.client.domain.models.verifyOTP.PromoSetting?>() {}.type
                    )
                    maxPerUser = promoSetting?.max_per_user ?: 0
                    ridesTaken = promoSetting?.rides_taken ?: 0
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            _bannerUiState.value = ChasingPromoBannerUiState(
                isVisible = true,
                tiers = tiers,
                ridesTaken = ridesTaken,
                maxPerUser = maxPerUser,
                selectedPromotion = selected,
                nextPromotion = selection.next,
                showEndFlag = selection.showEndFlag
            )

            startCountdown(context, selected.endOn)

        } catch (e: Exception) {
            e.printStackTrace()
            stopCountdown()
            _bannerUiState.value = ChasingPromoBannerUiState(isVisible = false)
            _remainingTimeStr.value = ""
        }
    }

    private fun startCountdown(context: Context, endOnStr: String) {
        countdownJob?.cancel()
        if (endOnStr.isBlank()) {
            _remainingTimeStr.value = ""
            return
        }

        val endTimeMillis = try {
            utcFormatter.parse(endOnStr)?.time ?: 0L
        } catch (e: Exception) {
            e.printStackTrace()
            0L
        }

        if (endTimeMillis <= 0L) {
            _remainingTimeStr.value = ""
            return
        }

        countdownJob = managerScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val remainingMillis = endTimeMillis - now
                if (remainingMillis <= 0) {
                    _remainingTimeStr.value = "Expires in 00 day 00 hrs 00 min 00 sec"
                    markPromotionExpired(context)
                    stopCountdown()
                    break
                }

                _remainingTimeStr.value = formatRemainingTime(remainingMillis,context)
                delay(1000)
            }
        }
    }

    private fun stopCountdown() {
        countdownJob?.cancel()
        countdownJob = null
    }

    private fun formatRemainingTime(remainingMillis: Long, context: Context): String {
        val seconds = (remainingMillis / 1000) % 60
        val minutes = (remainingMillis / (1000 * 60)) % 60
        val hours = (remainingMillis / (1000 * 60 * 60)) % 24
        val days = remainingMillis / (1000 * 60 * 60 * 24)

        val daysStr = if (days < 10) "0$days" else "$days"
        val hoursStr = if (hours < 10) "0$hours" else "$hours"
        val minutesStr = if (minutes < 10) "0$minutes" else "$minutes"
        val secondsStr = if (seconds < 10) "0$seconds" else "$seconds"

        return context.getString(
            R.string.expires_in_day_hrs_min_sec,
            daysStr,
            hoursStr,
            minutesStr,
            secondsStr
        )
    }

    private fun markPromotionExpired(context: Context) {
        val json = Preferences.get(context, Preferences.KEY_CHASING_PROMOTION)
        if (json.isNullOrBlank()) return
        try {
            val type = object : TypeToken<List<ChasingPromotion>>() {}.type
            val tiers: List<ChasingPromotion> = GsonBuilder().create().fromJson(json, type) ?: return
            val updatedTiers = tiers.map {
                if (it.isSelected == 1) {
                    it.copy(isExpired = 1)
                } else {
                    it
                }
            }
            val updatedJson = GsonBuilder().create().toJson(updatedTiers)
            Preferences.save(context, Preferences.KEY_CHASING_PROMOTION, updatedJson)
            refresh(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
