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
     * Creates the ComposeView overlay lazily on first call.
     */
    fun show(isROR: Boolean = false, chargeMessage: String = "") {
        val reasons = loadCancelReasons()
        
        var acceptTimeStr = ""
        var thresholdMinutes = 0
        var cancelCharge = 0.0
        var currency = "SAR"
        
        try {
            val lastEngData = Preferences.get(activity, Preferences.LAST_ENGAGEMENT_DATA)
            if (lastEngData.isNotEmpty()) {
                val gson = GsonBuilder().create()
                val lastEngagementInfo = gson.fromJson(
                    lastEngData,
                    object : TypeToken<LastEngagementInfo>() {}.type
                ) as LastEngagementInfo
                
                acceptTimeStr = lastEngagementInfo.ride_accept_time ?: ""
                // Parse as Double first to handle values like "2.0", "2.5" from API
                thresholdMinutes = lastEngagementInfo.cancelRideThresholdTime
                    ?.trim()
                    ?.toDoubleOrNull()
                    ?.toInt()
                    ?: 0
                cancelCharge = lastEngagementInfo.cancellationCharge ?: 0.0
                currency = lastEngagementInfo.currency ?: "SAR"
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        sheetState = CancelRideSheetState(
            isVisible = true,
            reasons = reasons,
            isROR = isROR,
            chargeMessage = chargeMessage,
            acceptTimeStr = acceptTimeStr,
            thresholdMinutes = thresholdMinutes,
            cancellationCharge = cancelCharge,
            currency = currency
        )
        ensureOverlay()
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
