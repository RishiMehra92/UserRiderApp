package com.inride.client.presentation.home.helper

import android.content.Intent
import android.os.Handler
import android.widget.Toast
import com.google.gson.Gson
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.core.common.Preferences
import com.inride.client.data.cache.FindDriverSessionCache


import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.rating.RatingScreenActivity

class RideStatusHelper(private val activity: HomeActivity) {

    fun decryptedDataGetCurrentUserStatus(mDataResponse: RideStatusResponse) {
        val flag = mDataResponse.flag ?: 0
        val engagementInfo = mDataResponse.lastEngagementInfo
        val rebookedAfterCancel = mDataResponse.rebooked_after_cancel ?: engagementInfo?.firstOrNull()?.rebooked_after_cancel ?: 0
        val sessionStarted = mDataResponse.sessionStarted ?: 0

        if (rebookedAfterCancel == 1) {
            if (flag == 105) {
                val pickupAddress = mDataResponse.pickupLocationAddress
                val dropAddress = mDataResponse.dropLocationAddress
                val pickupLat = mDataResponse.pickupLatitude
                val pickupLng = mDataResponse.pickupLongitude
                val dropLat = mDataResponse.opDropLatitude
                val dropLng = mDataResponse.opDropLongitude
                val fare = mDataResponse.finalSettledFare
                val currency = mDataResponse.currency
                val paymentDesc = mDataResponse.payment_description
                val warning = mDataResponse.customer_ride_warning
                val timerDuration = mDataResponse.sessionRequestTime ?: mDataResponse.sessionTimer ?: 30
                val sessionId = mDataResponse.sessionId?.toString() ?: ""
                val engagementId = engagementInfo?.firstOrNull()?.engagementId?.toString() ?: mDataResponse.sessionId?.toString() ?: ""
                
                android.util.Log.d("RideStatusHelper", "RIDE_REALLOCATION_LOG: Reallocation active (flag=105, sessionStarted=$sessionStarted, rebookedAfterCancel=1) with engagementId=$engagementId")
                activity.handleDriverCancelledRide(
                    message = "Looking for driver...",
                    engagementId = engagementId,
                    source = "RIDE_STATUS_HELPER",
                    userReallocation = 1,
                    flag = flag,
                    pickupAddress = pickupAddress,
                    dropAddress = dropAddress,
                    pickupLat = pickupLat,
                    pickupLng = pickupLng,
                    dropLat = dropLat,
                    dropLng = dropLng,
                    fare = fare,
                    currency = currency,
                    paymentDesc = paymentDesc,
                    warning = warning,
                    timerDuration = timerDuration,
                    sessionId = sessionId,
                    showTimeoutImmediately = false,
                    sessionStarted = sessionStarted,
                    rebookedAfterCancel = true
                )
                return
            }
            if (flag == 402) {
                val pickupAddress = mDataResponse.pickupLocationAddress
                val dropAddress = mDataResponse.dropLocationAddress
                val pickupLat = mDataResponse.pickupLatitude
                val pickupLng = mDataResponse.pickupLongitude
                val dropLat = mDataResponse.opDropLatitude
                val dropLng = mDataResponse.opDropLongitude
                val fare = mDataResponse.finalSettledFare
                val currency = mDataResponse.currency
                val paymentDesc = mDataResponse.payment_description
                val warning = mDataResponse.customer_ride_warning
                val timerDuration = mDataResponse.sessionRequestTime ?: mDataResponse.sessionTimer ?: 30
                val sessionId = mDataResponse.sessionId?.toString() ?: ""
                val engagementId = engagementInfo?.firstOrNull()?.engagementId?.toString() ?: mDataResponse.sessionId?.toString() ?: ""

                android.util.Log.d("RideStatusHelper", "RIDE_REALLOCATION_LOG: Reallocation timeout (flag=402, rebookedAfterCancel=1) with engagementId=$engagementId")
                activity.handleDriverCancelledRide(
                    message = "Timeout",
                    engagementId = engagementId,
                    source = "RIDE_STATUS_HELPER",
                    userReallocation = 1,
                    flag = flag,
                    pickupAddress = pickupAddress,
                    dropAddress = dropAddress,
                    pickupLat = pickupLat,
                    pickupLng = pickupLng,
                    dropLat = dropLat,
                    dropLng = dropLng,
                    fare = fare,
                    currency = currency,
                    paymentDesc = paymentDesc,
                    warning = warning,
                    timerDuration = timerDuration,
                    sessionId = sessionId,
                    showTimeoutImmediately = true,
                    sessionStarted = sessionStarted,
                    rebookedAfterCancel = true
                )
                return
            }
        }

        // ── Non-reallocation WAITING_SESSION handling ──────────────────────────
        if (rebookedAfterCancel != 1) {
            when (mDataResponse.flag) {
                105, 402 -> {
                    val duration = mDataResponse.sessionRequestTime ?: mDataResponse.sessionTimer ?: 0
                    val elapsed = mDataResponse.sessionStarted ?: 0
                    android.util.Log.i("LOOKING_TIMER", "RideStatusHelper: flag=${mDataResponse.flag} → WAITING_SESSION. duration=$duration elapsed=$elapsed")
                    activity.arrivingViewModel.updateWaitingSession(
                        sessionId = mDataResponse.sessionId?.toString() ?: "",
                        duration = duration,
                        elapsed = elapsed
                    )
                    return
                }
                131 -> {
                    android.util.Log.w("LOOKING_TIMER", "RideStatusHelper: flag=131 → no driver found")
                    Preferences.save(activity.mContext, Preferences.LAST_SESSION_DATA, "")
                    activity.arrivingViewModel.onLookingTimedOut()
                    return
                }
            }
        }

        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == mDataResponse.flag || mDataResponse.flag == 402) {
            val gson = Gson()
            Preferences.save(activity.mContext, Preferences.LAST_RIDE_DATA, "")

            if (engagementInfo != null && engagementInfo.isNotEmpty() &&
                (mDataResponse.flag == 132 || mDataResponse.flag == 105)
            ) {
                val lastEngagementInfo = engagementInfo[0]
                val mLastEngagmentData = gson.toJson(lastEngagementInfo)

                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status || EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status || EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status || EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status) {
                    val isReallocating = activity.arrivingViewModel.uiState.value.isReallocating
                    val oldEngagementId = activity.arrivingViewModel.uiState.value.engagementId
                    val newEngagementId = lastEngagementInfo.engagementId?.toString()
                    val isNewEngagement = newEngagementId != null && newEngagementId != oldEngagementId && newEngagementId.isNotBlank() && newEngagementId != "null"
                    val driverAvailable = lastEngagementInfo.driverId != null && lastEngagementInfo.driverId != 0
                    
                    if (isReallocating && !isNewEngagement && !driverAvailable) {
                        android.util.Log.d("RideStatusHelper", "Reallocating active, ignoring old status reconnect for engagementId=$newEngagementId")
                        return
                    }

                    activity.cancelFindDriverETATime()
                    Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData)
                    activity.rideStateManager.restoreFromEngagement(lastEngagementInfo.status)
                } else {
                    activity.cancelFindDriverETATime()
                    Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData)
                    
                    // Optimization: Immediately show vehicle list from cache instead of restarting activity
                    activity.runOnUiThread {
                        activity.openFindADriverScreen("RIDE_CANCEL")
                    }
                }
            } else if (mDataResponse != null &&
                mDataResponse.flag == 134
            ) {
                activity.cancelFindDriverETATime()
                Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                FindDriverSessionCache.clearAll()
                val lastRide = mDataResponse.lastRide
                val mLastRideData = gson.toJson(lastRide)
                Preferences.save(activity.mContext, Preferences.LAST_RIDE_DATA, mLastRideData)


                val intent = Intent(activity.mContext, RatingScreenActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                activity.startActivity(intent)
            } else {
                activity.cancelFindDriverETATime()
                Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                FindDriverSessionCache.clearAll()
                Handler().postDelayed(Runnable {
                    val intent = Intent(activity.mContext,  HomeActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    activity.startActivity(intent)
                }, 1000)
            }
        } else if (mDataResponse != null && mDataResponse.flag == 134) {
            activity.cancelFindDriverETATime()
            val gson = Gson()
            Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
            FindDriverSessionCache.clearAll()
            val lastRide = mDataResponse.lastRide
            val mLastRideData = gson.toJson(lastRide)
            Preferences.save(activity.mContext, Preferences.LAST_RIDE_DATA, mLastRideData)

            val intent = Intent(activity.mContext, RatingScreenActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            activity.startActivity(intent)
        } else if (mDataResponse.flag == 101 || mDataResponse.flag == 401) {
            activity.cancelFindDriverETATime()
            FindDriverSessionCache.clearAll()
            Toast.makeText(activity.mContext, mDataResponse.error, Toast.LENGTH_SHORT).show()
            val intent = Intent(activity.mContext, ChooseLoginActivity::class.java)
            intent.putExtra("no_anim", "yes")
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            activity.mContext.startActivity(intent)
        }
    }
}
