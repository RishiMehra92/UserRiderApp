package com.inride.client.presentation.home.helper

import android.app.Activity
import android.content.Intent
import com.inride.client.core.util.AppLogger
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.SettleUserDebt
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.home.ui.CancelRideBottomSheet
import com.inride.client.presentation.home.ui.CancelRideSheetState
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

private const val PREFS_CANCEL_TIMER = "cancel_timer_prefs"
private const val KEY_DEADLINE_MILLIS = "cancel_deadline_millis"

/**
 * Self-contained cancel ride helper that works from any Activity.
 * Manages its own Compose state and overlay — just call [show].
 */
class CancelRideHelper(private val activity: Activity) {
    private val logger = AppLogger.create<CancelRideHelper>()

    private val apiInterface: ApiInterface =
        ApiClient.client.create(ApiInterface::class.java)

    /** Compose state driving the CancelRideBottomSheet. */
    var sheetState by mutableStateOf(CancelRideSheetState())
        private set

    private var overlay: ComposeView? = null

    // ─── Public API ──────────────────────────────────────────────

    /**
     * Shows the cancel ride bottom sheet.
     *
     * Deadline = ride_accept_time + cancel_threshold_time (minutes)
     *
     * ONLY these two fields drive the timer:
     *   - rideAcceptTimeOverride  → accept_time UTC datetime string (stable, set once at accept)
     *   - fareThresholdMinutesOverride → cancel_threshold_time Int (minutes, from fare_details or top-level)
     *
     * cancel_ride_threshold_time is intentionally NOT used — the socket resends it as the
     * current wall-clock time on every reconnect, so its value is unreliable and would
     * produce wildly incorrect timers.
     *
     * Falls back to LAST_ENGAGEMENT_DATA prefs for any fields not explicitly provided.
     */
    fun show(
        isROR: Boolean = false,
        chargeMessage: String = "",
        rideAcceptTimeOverride: String? = null,    // accept_time / ride_accept_time — stable UTC datetime
        fareThresholdMinutesOverride: Int? = null, // cancel_threshold_time (Int minutes) — sole source of truth
        cancelChargeOverride: Double? = null,
        currencyOverride: String? = null
    ) {
        val reasons = loadCancelReasons()

        var rideAcceptTime       = rideAcceptTimeOverride ?: ""
        var fareThresholdMinutes = fareThresholdMinutesOverride ?: -1
        var cancelCharge         = cancelChargeOverride ?: -1.0
        var currency             = currencyOverride ?: ""

        android.util.Log.d("CancelTimerDebug", "--- CancelRideHelper.show() START ---")
        android.util.Log.d("CancelTimerDebug", "[in] rideAcceptTime       = '$rideAcceptTime'")
        android.util.Log.d("CancelTimerDebug", "[in] fareThresholdMinutes = $fareThresholdMinutes")

        // Fill missing fields from prefs (accept_time and threshold only — never cancel_ride_threshold_time)
        if (rideAcceptTime.isEmpty() || fareThresholdMinutes < 0 || cancelCharge < 0 || currency.isEmpty()) {
            try {
                val lastEngData = Preferences.get(activity, Preferences.LAST_ENGAGEMENT_DATA)
                if (lastEngData.isNotEmpty()) {
                    val eng = GsonBuilder().create().fromJson(
                        lastEngData,
                        object : TypeToken<LastEngagementInfo>() {}.type
                    ) as LastEngagementInfo

                    android.util.Log.d("CancelTimerDebug", "[prefs] ride_accept_time            = '${eng.ride_accept_time}'")
                    android.util.Log.d("CancelTimerDebug", "[prefs] fareDetails.cancelThreshold = ${eng.fareDetails?.cancelThresholdTime}")
                    android.util.Log.d("CancelTimerDebug", "[prefs] cancellationCharge          = ${eng.cancellationCharge}")

                    if (rideAcceptTime.isEmpty()) rideAcceptTime = eng.ride_accept_time ?: ""
                    // Prefs threshold: prefer top-level cancel_threshold_time, then fare_details
                    if (fareThresholdMinutes < 0) {
                        fareThresholdMinutes = eng.cancelThresholdTime
                            ?: eng.fareDetails?.cancelThresholdTime
                            ?: 0
                    }
                    android.util.Log.d("CancelTimerDebug", "Fallback ride_accept_time from Prefs: '$rideAcceptTime'")
                }
            } catch (_: Exception) { }
        }

        if (cancelCharge < 0) cancelCharge = 0.0

        // cancel_threshold_time is always in MINUTES. Use it directly.
        // If unavailable or zero, default to 3 minutes (minimum free window).
        val thresholdMinutes: Int = if (fareThresholdMinutes > 0) fareThresholdMinutes else 3

        android.util.Log.e("CancelTimerDebug", "Final Resolved rideAcceptTime: '$rideAcceptTime'")
        android.util.Log.e("CancelTimerDebug", "Final Resolved thresholdMinutes: $thresholdMinutes")

        var acceptMs = if (rideAcceptTime.isNotBlank()) parseUtcMillisLocal(rideAcceptTime) else 0L

        val currentTime = System.currentTimeMillis()
        // Workaround for backend timezone bug:
        // The server often sends accept_time in local time (e.g. IST) but appends 'Z' (UTC format).
        // This causes acceptMs to be several hours in the future (e.g. 5.5 hours = 19,800,000 ms).
        if (acceptMs > currentTime + 60_000L) {
            val rawOffset = acceptMs - currentTime
            val deviceOffset = java.util.TimeZone.getDefault().getOffset(currentTime).toLong()
            
            if (Math.abs(rawOffset - deviceOffset) < 3600_000L) {
                acceptMs -= deviceOffset
            } else if (Math.abs(rawOffset - 19800000L) < 3600_000L) { // IST fallback
                acceptMs -= 19800000L
            } else if (Math.abs(rawOffset - 10800000L) < 3600_000L) { // AST fallback
                acceptMs -= 10800000L
            }
        }
        
        var engagementId = 0
        try {
            val lastEngData = Preferences.get(activity, Preferences.LAST_ENGAGEMENT_DATA)
            if (lastEngData.isNotEmpty()) {
                val eng = GsonBuilder().create().fromJson(
                    lastEngData,
                    object : TypeToken<LastEngagementInfo>() {}.type
                ) as LastEngagementInfo
                engagementId = eng.engagementId ?: 0
            }
        } catch (_: Exception) {}

        android.util.Log.e("CancelTimerDebug", "Parsed acceptMs (corrected): $acceptMs")

        var freshDeadlineMillis: Long = if (acceptMs > 0L) {
            acceptMs + (thresholdMinutes * 60_000L)
        } else {
            0L
        }

        // Bulletproof clamp: The timer can NEVER exceed thresholdMinutes from now.
        // If it does, it's due to a backend timezone error. Clamp it to max allowed window.
        val maxAllowedDeadline = currentTime + (thresholdMinutes * 60_000L) + 60_000L
        if (freshDeadlineMillis > maxAllowedDeadline) {
            android.util.Log.e("CancelTimerDebug", "freshDeadline exceeds threshold! Clamping.")
            freshDeadlineMillis = currentTime + (thresholdMinutes * 60_000L)
        }

        // Persist the deadline so it survives app kill, background, and partial socket updates.
        val prefs = activity.getSharedPreferences("CancelTimerPrefs", android.content.Context.MODE_PRIVATE)
        val savedDeadline = prefs.getLong("KEY_DEADLINE_MILLIS", 0L)
        val savedEngId = prefs.getInt("KEY_ENGAGEMENT_ID", 0)
        
        val isSameRide = (engagementId > 0 && engagementId == savedEngId)
            
        val deadlineMillis: Long = when {
            freshDeadlineMillis > 0L && (!isSameRide || savedDeadline == 0L || Math.abs(freshDeadlineMillis - savedDeadline) > 60_000L) -> {
                // Computed from stable ride_accept_time.
                // If it differs significantly from saved, it's a new ride or updated config — save and use it.
                prefs.edit()
                    .putLong("KEY_DEADLINE_MILLIS", freshDeadlineMillis)
                    .putInt("KEY_ENGAGEMENT_ID", engagementId)
                    .apply()
                freshDeadlineMillis
            }
            isSameRide && savedDeadline > 0L && savedDeadline <= maxAllowedDeadline -> {
                // We have a valid saved deadline for THIS specific ride (could be active or already expired) — keep using it
                savedDeadline
            }
            freshDeadlineMillis > 0L -> {
                // Small drift, just use fresh without re-saving
                freshDeadlineMillis
            }
            else -> {
                // Fallback if absolutely nothing is available (first time opening and ride_accept_time is missing)
                if (thresholdMinutes > 0) {
                    val fallback = currentTime + (thresholdMinutes * 60_000L)
                    prefs.edit()
                        .putLong("KEY_DEADLINE_MILLIS", fallback)
                        .putInt("KEY_ENGAGEMENT_ID", engagementId)
                        .apply()
                    fallback
                } else 0L
            }
        }

        android.util.Log.e("CancelTimerDebug", "Current System Time (Millis): $currentTime")
        android.util.Log.e("CancelTimerDebug", "Computed deadlineMillis: $deadlineMillis")
        android.util.Log.e("CancelTimerDebug", "Time Remaining: ${(deadlineMillis - currentTime)/1000} seconds")

        sheetState = CancelRideSheetState(
            isVisible = true,
            reasons = reasons,
            isROR = isROR,
            chargeMessage = chargeMessage,
            deadlineMillis = deadlineMillis,
            thresholdMinutes = thresholdMinutes,
            cancellationCharge = cancelCharge,
            currency = currency
        )
        ensureOverlay()
    }

    /** Call when the ride ends (cancel confirmed, ride completed). */
    fun clearDeadline() {
        activity.getSharedPreferences("CancelTimerPrefs", android.content.Context.MODE_PRIVATE)
            .edit().remove("KEY_DEADLINE_MILLIS").apply()
    }

    // ─── UTC datetime parser (mirrors CancelRideBottomSheet.parseUtcMillis) ──

    private fun parseUtcMillisLocal(dateStr: String): Long {
        if (dateStr.isBlank()) return 0L

        try {

            // LOCAL FORMATS
            val localFormats = listOf(
                "yyyy-MM-dd hh:mm:ss a",
                "yyyy-MM-dd HH:mm:ss"
            )

            for (fmt in localFormats) {
                try {
                    val sdf = java.text.SimpleDateFormat(
                        fmt,
                        java.util.Locale.ENGLISH
                    ).apply {
                        timeZone = java.util.TimeZone.getDefault()
                        isLenient = false
                    }

                    val date = sdf.parse(dateStr)
                    if (date != null) {
                        android.util.Log.e(
                            "CancelTimerDebug",
                            "Parsed LOCAL [$fmt] => ${date.time}"
                        )
                        return date.time
                    }
                } catch (_: Exception) {
                }
            }

            // UTC FORMATS
            val cleanedDateStr = dateStr
                .replace(Regex("""\.(\d{3})\d+Z"""), ".$1Z")
                .replace(Regex("""\.(\d{3})\d+([+-]\d{2}:\d{2})"""), ".$1$2")

            val utcFormats = listOf(
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd'T'HH:mm:ss"
            )

            for (fmt in utcFormats) {
                try {
                    val sdf = java.text.SimpleDateFormat(
                        fmt,
                        java.util.Locale.ENGLISH
                    ).apply {
                        timeZone = java.util.TimeZone.getTimeZone("UTC")
                        isLenient = false
                    }

                    val date = sdf.parse(cleanedDateStr)
                    if (date != null) {
                        android.util.Log.e(
                            "CancelTimerDebug",
                            "Parsed UTC [$fmt] => ${date.time}"
                        )
                        return date.time
                    }
                } catch (_: Exception) {
                }
            }

        } catch (e: Exception) {
            android.util.Log.e(
                "CancelTimerDebug",
                "parseUtcMillisLocal error = ${e.message}"
            )
        }

        android.util.Log.e(
            "CancelTimerDebug",
            "Failed to parse date = '$dateStr'"
        )

        return 0L
    }

    /** Dismisses the cancel ride bottom sheet. */
    fun dismiss() {
        sheetState = CancelRideSheetState(isVisible = false)
    }

    // ─── Overlay Setup ───────────────────────────────────────────

    private fun ensureOverlay() {
        if (overlay != null) return

        overlay = ComposeView(activity).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            if (activity is androidx.lifecycle.LifecycleOwner) {
                setViewTreeLifecycleOwner(activity as androidx.lifecycle.LifecycleOwner)
            }
            if (activity is androidx.savedstate.SavedStateRegistryOwner) {
                setViewTreeSavedStateRegistryOwner(activity as androidx.savedstate.SavedStateRegistryOwner)
            }
        }

        // Add to the content ConstraintLayout inside DrawerLayout (if HomeActivity),
        // otherwise fall back to android.R.id.content.
        // This ensures the overlay doesn't block DrawerLayout's drawer item clicks.
        val addedToContent = try {
            val drawerLayout = activity.findViewById<ViewGroup>(R.id.drawerLayout)
            val contentLayout = drawerLayout?.getChildAt(0) as? ViewGroup
            if (contentLayout != null) {
                contentLayout.addView(overlay!!)
                true
            } else false
        } catch (_: Exception) { false }

        if (!addedToContent) {
            val root = activity.findViewById<ViewGroup>(android.R.id.content)
            root?.addView(overlay!!)
        }

        overlay!!.setContent {
            InRideTheme {
                CancelRideBottomSheet(
                    state = sheetState,
                    onConfirmCancel = { reason -> cancelRide(reason) },
                    onDismiss = { dismiss() }
                )
            }
        }
    }

    // ─── Cancel Reasons ──────────────────────────────────────────

    private fun loadCancelReasons(): List<String> {
        return try {
            val json = Preferences.get(activity, Preferences.CANCELATION_REASON)
            val jObj = JSONObject(json)
            val jsonArray = jObj.getJSONArray("reasons")
            val list = mutableListOf<String>()
            for (i in 0 until jsonArray.length()) {
                list.add(jsonArray.getString(i))
            }
            list
        } catch (e: Exception) {
            e.printStackTrace()
            listOf(
                activity.getString(R.string.driver_is_late),
                "Driver denied duty",
                "Changed my mind",
                "Booked another auto"
            )
        }
    }

    // ─── Cancel Ride API ─────────────────────────────────────────

    fun cancelRide(reason: String) {
        if (!MyApplication.getInstance().isOnline()) {
            sheetState = sheetState.copy(
                errorMessage = activity.getString(R.string.something_went_wrong)
            )
            return
        }

        sheetState = sheetState.copy(isLoading = true, errorMessage = "")

        try {
            val accessToken = Preferences.get(activity, Preferences.ACCESS_TOKEN)
            val params = HashMap<String, String>()
            params["access_token"] = accessToken
            params["reasons"] = reason
            params["addn_reason"] = ""

            val lastEngData = Preferences.get(activity, Preferences.LAST_ENGAGEMENT_DATA)
            var cancelledRideInfo: LastEngagementInfo? = null
            if (lastEngData.isNotEmpty()) {
                val gson = GsonBuilder().create()
                val lastEngagementInfo = gson.fromJson(
                    lastEngData,
                    object : TypeToken<LastEngagementInfo>() {}.type
                ) as LastEngagementInfo
                cancelledRideInfo = lastEngagementInfo
                lastEngagementInfo.opDropLatitude?.let { 
                    if (it != 0.0) params["op_drop_latitude"] = it.toString() 
                }
                lastEngagementInfo.opDropLongitude?.let { 
                    if (it != 0.0) params["op_drop_longitude"] = it.toString() 
                }
            }

            params["latitude"] = Preferences.get(activity, Preferences.KEY_LATITUDE)
            params["longitude"] = Preferences.get(activity, Preferences.KEY_LONGITUDE)

            if (sheetState.isROR) {
                params["is_ror"] = "1"
            }

            HomeUtil().putDefaultParams(params)
            val paramsJson = JSONObject(params as Map<Any, Any>)
            logger.i("RideCancelRestore: customer-initiated cancellation. Params: $paramsJson")
            
            if (cancelledRideInfo != null) {
                logger.d("RideCancelRestore: recovered session data for rebooking - pickup='${cancelledRideInfo.pickupLocationAddress}', drop='${cancelledRideInfo.dropLocationAddress}'")
            } else {
                logger.w("RideCancelRestore: no session data found in preferences to preserve for rebooking")
            }

            android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_started")
            val resultCall = apiInterface.cancelRideByCustomer(params)
            resultCall.enqueue(object : Callback<SettleUserDebt> {
                override fun onResponse(
                    call: Call<SettleUserDebt>,
                    response: Response<SettleUserDebt>
                ) {
                    try {
                        val successResponse = Gson().toJson(response.body())
                        val jObj = JSONObject(successResponse)
                        val flag = jObj.getInt("flag")

                        when {
                            ApiResponseFlags.ACTION_FAILED.getOrdinal() == flag -> {
                                android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                                sheetState = sheetState.copy(
                                    isLoading = false,
                                    errorMessage = jObj.getString("error")
                                )
                            }
                            ApiResponseFlags.RIDE_CANCELLED_BY_CUSTOMER.getOrdinal() == flag -> {
                                android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_success")
                                android.util.Log.d("CANCEL_RIDE_FLOW", "returning_to_find_driver")
                                android.util.Log.d("REALLOC_TIMER", "customer_cancel_cleared_realloc_timer")
                                Preferences.save(activity, Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
                                Preferences.save(activity, Preferences.KEY_REALLOCATION_DURATION_SEC, "0")
                                clearDeadline()
                                dismiss()
                                if (activity is HomeActivity) {
                                    // Stop get-driver-eta polling (Timer + coroutine) before
                                    // transitioning so the cancelled ride's ETA requests don't
                                    // keep firing on the new Find Driver screen.
                                    activity.cancelFindDriverETATime()
                                    activity.intent.putExtra("RideCancel", "Yes")
                                    activity.intent.putExtra("RideCancelSource", "HOME_CANCEL_HELPER")
                                    putRideCancelRestoreExtras(activity.intent, cancelledRideInfo)
                                    activity.openFindADriverScreen("RIDE_CANCEL")
                                } else {
                                    logger.w("RideCancelNav: source=CancelRideHelper, target=Home(RideCancel), clearTask=true")
                                    val intent = Intent(activity, HomeActivity::class.java).apply {
                                        putExtra("RideCancel", "Yes")
                                        putExtra("RideCancelSource", "HOME_CANCEL_HELPER")
                                        putRideCancelRestoreExtras(this, cancelledRideInfo)
                                        addFlags(
                                            Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                                                    Intent.FLAG_ACTIVITY_NEW_TASK
                                        )
                                    }
                                    activity.startActivity(intent)
                                }
                            }
                            response.body()?.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            response.body()?.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                                dismiss()
                                com.inride.client.core.util.Utils.logoutUser(activity, activity)
                            }
                            response.body()?.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                                android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                                sheetState = sheetState.copy(
                                    isLoading = false,
                                    errorMessage = activity.getString(R.string.something_went_wrong)
                                )
                            }
                            else -> {
                                android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                                android.util.Log.d("CANCEL_RIDE_FLOW", "returning_to_find_driver")
                                android.util.Log.d("REALLOC_TIMER", "customer_cancel_cleared_realloc_timer")
                                Preferences.save(activity, Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
                                Preferences.save(activity, Preferences.KEY_REALLOCATION_DURATION_SEC, "0")
                                clearDeadline()
                                dismiss()
                                if (activity is HomeActivity) {
                                    // Stop get-driver-eta polling before transitioning (fallback path).
                                    activity.cancelFindDriverETATime()
                                    activity.intent.putExtra("RideCancel", "Yes")
                                    activity.intent.putExtra("RideCancelSource", "HOME_CANCEL_HELPER_FALLBACK")
                                    putRideCancelRestoreExtras(activity.intent, cancelledRideInfo)
                                    activity.openFindADriverScreen("RIDE_CANCEL")
                                } else {
                                    logger.w("RideCancelNav: source=CancelRideHelper(fallback), target=Home(RideCancel), clearTask=true")
                                    val intent = Intent(activity, HomeActivity::class.java).apply {
                                        putExtra("RideCancel", "Yes")
                                        putExtra("RideCancelSource", "HOME_CANCEL_HELPER_FALLBACK")
                                        putRideCancelRestoreExtras(this, cancelledRideInfo)
                                        addFlags(
                                            Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                                                    Intent.FLAG_ACTIVITY_NEW_TASK
                                        )
                                    }
                                    activity.startActivity(intent)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                        e.printStackTrace()
                        sheetState = sheetState.copy(
                            isLoading = false,
                            errorMessage = activity.getString(R.string.something_went_wrong)
                        )
                    }
                }

                override fun onFailure(call: Call<SettleUserDebt>, t: Throwable) {
                    android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                    t.printStackTrace()
                    sheetState = sheetState.copy(
                        isLoading = false,
                        errorMessage = activity.getString(R.string.something_went_wrong)
                    )
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            sheetState = sheetState.copy(
                isLoading = false,
                errorMessage = activity.getString(R.string.something_went_wrong)
            )
        }
    }

    private fun putRideCancelRestoreExtras(intent: Intent, info: LastEngagementInfo?) {
        if (info == null) return
        intent.putExtra("RideCancelPickupLat", info.pickupLatitude ?: 0.0)
        intent.putExtra("RideCancelPickupLng", info.pickupLongitude ?: 0.0)
        intent.putExtra("RideCancelPickupName", info.pickupLocationAddress.orEmpty())
        intent.putExtra("RideCancelDropLat", info.opDropLatitude ?: 0.0)
        intent.putExtra("RideCancelDropLng", info.opDropLongitude ?: 0.0)
        intent.putExtra("RideCancelDropName", info.dropLocationAddress.orEmpty())
    }
}
