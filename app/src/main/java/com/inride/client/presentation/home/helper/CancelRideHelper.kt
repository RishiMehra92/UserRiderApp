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
     * Deadline = ride_accept_time + fare_details.cancel_threshold_time (minutes)
     *
     * ride_accept_time is the stable, immutable field — it never changes after driver accepts.
     * cancel_ride_threshold_time is UNRELIABLE as a base — the socket resends it as current
     * time on every reconnect, which would reset the timer after an app kill.
     *
     * Falls back to LAST_ENGAGEMENT_DATA prefs for any fields not explicitly provided.
     */
    fun show(
        isROR: Boolean = false,
        chargeMessage: String = "",
        rideAcceptTimeOverride: String? = null,         // ride_accept_time (stable, immutable accept time)
        thresholdTimeStrOverride: String? = null,       // cancel_ride_threshold_time — only used if it's a plain number (minutes)
        fareThresholdMinutesOverride: Int? = null,      // fare_details.cancel_threshold_time (Int minutes)
        cancelChargeOverride: Double? = null,
        currencyOverride: String? = null
    ) {
        val reasons = loadCancelReasons()

        var rideAcceptTime       = rideAcceptTimeOverride ?: ""
        var rawThreshold         = thresholdTimeStrOverride ?: ""
        var fareThresholdMinutes = fareThresholdMinutesOverride ?: -1
        var cancelCharge         = cancelChargeOverride ?: -1.0
        var currency             = currencyOverride ?: ""

        android.util.Log.d("CancelTimerDebug", "--- CancelRideHelper.show() START ---")
        android.util.Log.d("CancelTimerDebug", "[in] rideAcceptTime       = '$rideAcceptTime'")
        android.util.Log.d("CancelTimerDebug", "[in] rawThreshold         = '$rawThreshold'")
        android.util.Log.d("CancelTimerDebug", "[in] fareThresholdMinutes = $fareThresholdMinutes")

        // Fill missing fields from prefs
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
                    if (fareThresholdMinutes < 0) fareThresholdMinutes = eng.fareDetails?.cancelThresholdTime ?: 0
                    // rawThreshold fallback only for plain-number case
                    if (rawThreshold.isEmpty()) rawThreshold = eng.cancelRideThresholdTime?.trim() ?: ""
                    if (cancelCharge < 0) cancelCharge = eng.cancellationCharge ?: 0.0
                    if (currency.isEmpty()) currency = eng.currency ?: "SAR"
                }
            } catch (e: Exception) {
                android.util.Log.e("CancelTimerDebug", "prefs parse error: ${e.message}")
                e.printStackTrace()
            }
        }
        if (cancelCharge < 0) cancelCharge = 0.0
        if (currency.isEmpty()) currency = "SAR"
        if (fareThresholdMinutes < 0) fareThresholdMinutes = 0

        // Determine threshold minutes:
        //   Priority 1: fare_details.cancel_threshold_time (Int, most reliable)
        //   Priority 2: cancel_ride_threshold_time only if it's a plain number string (e.g. "3")
        //   Never use cancel_ride_threshold_time as a datetime base — it changes on every reconnect
        val isThresholdNumber = !rawThreshold.matches(Regex("""\d{4}-\d{2}-\d{2}.*"""))
        val thresholdMinutes: Int = when {
            fareThresholdMinutes > 0 -> fareThresholdMinutes
            isThresholdNumber && rawThreshold.isNotEmpty() -> rawThreshold.toDoubleOrNull()?.toInt() ?: 0
            else -> 0
        }

        // finalAcceptTimeStr = ride_accept_time (stable, fixed when driver accepted)
        // This is the ONLY reliable base for the deadline — it does NOT change on socket reconnect
        val finalAcceptTimeStr = rideAcceptTime

        android.util.Log.d("CancelTimerDebug", "[computed] finalAcceptTimeStr = '$finalAcceptTimeStr'")
        android.util.Log.d("CancelTimerDebug", "[computed] thresholdMinutes   = $thresholdMinutes")

        // Compute deadline from fresh socket/REST data
        val freshDeadlineMillis: Long = if (finalAcceptTimeStr.isNotBlank() && thresholdMinutes > 0) {
            val ms = parseUtcMillisLocal(finalAcceptTimeStr)
            if (ms > 0L) ms + (thresholdMinutes * 60_000L) else 0L
        } else 0L

        // Persist the deadline so it survives app kill and background.
        // If a valid saved deadline already exists (still in future), keep using it —
        // don't let a fresh socket event reset the 3-minute clock mid-ride.
        val now = System.currentTimeMillis()
        val savedDeadline = getSavedDeadlineMillis()
        val deadlineMillis: Long = when {
            savedDeadline > now -> {
                // Already have a live deadline for this ride — keep it
                android.util.Log.d("CancelTimerDebug", "[deadline] reusing saved=${savedDeadline} remaining=${(savedDeadline - now)/1000}s")
                savedDeadline
            }
            freshDeadlineMillis > 0L -> {
                // Computed from stable ride_accept_time — save and use
                // If already expired (< 0 remaining), the timer will immediately show charge UI
                saveDeadlineMillis(freshDeadlineMillis)
                android.util.Log.d("CancelTimerDebug", "[deadline] using fresh=${freshDeadlineMillis} remaining=${(freshDeadlineMillis - now)/1000}s ${if (freshDeadlineMillis < now) "EXPIRED→chargeUI" else "active"}")
                freshDeadlineMillis
            }
            else -> 0L
        }

        android.util.Log.d("CancelTimerDebug", "[out] deadlineMillis = $deadlineMillis  remaining=${(deadlineMillis - now)/1000}s")
        android.util.Log.d("CancelTimerDebug", "[out] cancelCharge   = $cancelCharge")
        android.util.Log.d("CancelTimerDebug", "--- CancelRideHelper.show() END ---")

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

    /** Call when the ride ends (cancel confirmed, ride completed) to clear the persisted deadline. */
    fun clearDeadline() {
        activity.getSharedPreferences(PREFS_CANCEL_TIMER, android.content.Context.MODE_PRIVATE)
            .edit().remove(KEY_DEADLINE_MILLIS).apply()
    }

    // ─── Deadline Persistence ────────────────────────────────────

    private fun getSavedDeadlineMillis(): Long =
        activity.getSharedPreferences(PREFS_CANCEL_TIMER, android.content.Context.MODE_PRIVATE)
            .getLong(KEY_DEADLINE_MILLIS, 0L)

    private fun saveDeadlineMillis(millis: Long) {
        activity.getSharedPreferences(PREFS_CANCEL_TIMER, android.content.Context.MODE_PRIVATE)
            .edit().putLong(KEY_DEADLINE_MILLIS, millis).apply()
    }

    // ─── UTC datetime parser (mirrors CancelRideBottomSheet.parseUtcMillis) ──

    private fun parseUtcMillisLocal(dateStr: String): Long {
        val utc = java.util.TimeZone.getTimeZone("UTC")
        val formats = listOf(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
        )
        for (fmt in formats) {
            try {
                val sdf = java.text.SimpleDateFormat(fmt, java.util.Locale.ENGLISH).apply { timeZone = utc }
                val date = sdf.parse(dateStr)
                if (date != null) return date.time
            } catch (_: Exception) { }
        }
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
                                sheetState = sheetState.copy(
                                    isLoading = false,
                                    errorMessage = jObj.getString("error")
                                )
                            }
                            ApiResponseFlags.RIDE_CANCELLED_BY_CUSTOMER.getOrdinal() == flag -> {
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
                                dismiss()
                                com.inride.client.core.util.Utils.logoutUser(activity, activity)
                            }
                            response.body()?.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                                sheetState = sheetState.copy(
                                    isLoading = false,
                                    errorMessage = activity.getString(R.string.something_went_wrong)
                                )
                            }
                            else -> {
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
                        e.printStackTrace()
                        sheetState = sheetState.copy(
                            isLoading = false,
                            errorMessage = activity.getString(R.string.something_went_wrong)
                        )
                    }
                }

                override fun onFailure(call: Call<SettleUserDebt>, t: Throwable) {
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
