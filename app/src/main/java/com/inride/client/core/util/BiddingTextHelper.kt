package com.inride.client.core.util

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.domain.models.settingModel.BiddingText

data class FareValidationResult(
    val type: String,
    val message: String?
)

object BiddingTextHelper {
    private val gson: Gson = GsonBuilder().create()

    fun saveBiddingText(
        context: Context,
        biddingText: BiddingText?,
        source: String,
        locale: String
    ): Boolean {
        if (biddingText == null) return false

        val json = gson.toJson(biddingText)
        Preferences.save(context, Preferences.KEY_BIDDING_TEXT_SETTING, json)
        Preferences.save(context, Preferences.BID_MESAGE, json)

        android.util.Log.d(
            "BIDDING_TEXT_FLOW",
            "source=$source\n" +
                "locale=$locale\n" +
                "recommended_fare_title=${biddingText.recommendedFare?.title.orEmpty()}\n" +
                "min_fare_error_title=${biddingText.minFareError?.title.orEmpty()}\n" +
                "max_fare_error_title=${biddingText.maxFareError?.title.orEmpty()}\n" +
                "saved_to_preferences=true"
        )
        return true
    }

    fun loadBiddingText(context: Context): BiddingText? {
        val json = Preferences.get(context, Preferences.KEY_BIDDING_TEXT_SETTING)
            .ifEmpty { Preferences.get(context, Preferences.BID_MESAGE) }
        if (json.isEmpty()) return null

        return try {
            gson.fromJson<BiddingText>(
                json,
                object : TypeToken<BiddingText>() {}.type
            )
        } catch (_: Exception) {
            null
        }
    }

    fun validateFare(
        context: Context,
        enteredFare: Double,
        minFare: Double,
        maxFare: Double,
        biddingText: BiddingText?
    ): FareValidationResult {
        val currency = Preferences.get(context, Preferences.CURRENCY)

        val validationResult = when {
            enteredFare < minFare -> {
                val baseMsg = biddingText?.minFareError?.title?.takeIf { it.isNotBlank() }
                    ?: context.getString(
                        R.string.fare_range_error,
                        currency,
                        minFare.toInt(),
                        maxFare.toInt()
                    )
                // Append the minimum fare value so it reads: "...is SAR 10"
                val finalMsg = if (baseMsg.isNotBlank() && minFare > 0) {
                    "$baseMsg $currency ${minFare.toInt()}"
                } else {
                    baseMsg
                }
                FareValidationResult(type = "min_error", message = finalMsg)
            }

            enteredFare > maxFare -> FareValidationResult(
                type = "max_error",
                message = biddingText?.maxFareError?.title?.takeIf { it.isNotBlank() }
                    ?: context.getString(
                        R.string.fare_range_error,
                        currency,
                        minFare.toInt(),
                        maxFare.toInt()
                    )
            )

            else -> FareValidationResult(type = "valid", message = null)
        }

        android.util.Log.d(
            "BID_FARE_VALIDATION",
            "entered_fare=$enteredFare\n" +
                "min_fare=$minFare\n" +
                "max_fare=$maxFare\n" +
                "validation=${validationResult.type}\n" +
                "inline_error_shown=${!validationResult.message.isNullOrEmpty()}\n" +
                "error_message=${validationResult.message.orEmpty()}"
        )
        return validationResult
    }
}
