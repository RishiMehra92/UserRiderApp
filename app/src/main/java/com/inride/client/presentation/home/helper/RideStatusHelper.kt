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
import com.inride.client.presentation.arriving.ArrvingDriverActivity

import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.rating.RatingScreenActivity

class RideStatusHelper(private val activity: HomeActivity) {

    fun decryptedDataGetCurrentUserStatus(mDataResponse: RideStatusResponse) {
        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == mDataResponse.flag) {
            val gson = Gson()
            Preferences.save(activity.mContext, Preferences.LAST_RIDE_DATA, "")
            val engagementInfo = mDataResponse.lastEngagementInfo
            if (engagementInfo != null && engagementInfo.isNotEmpty() &&
                (mDataResponse.flag == 132 || mDataResponse.flag == 105)
            ) {
                val lastEngagementInfo = engagementInfo[0]
                val mLastEngagmentData = gson.toJson(lastEngagementInfo)

                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status || EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status || EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status || EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status) {
                    activity.cancelFindDriverETATime()
                    Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData)
                    val i = Intent(activity.mContext, ArrvingDriverActivity::class.java)
                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    activity.startActivity(i)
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
            } else if (mDataResponse != null &&
                mDataResponse.flag == 134
            ) {
                activity.cancelFindDriverETATime()
                Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                FindDriverSessionCache.clearAll()
                val lastRide = mDataResponse.lastRide
                val mLastRideData = gson.toJson(lastRide)
                Preferences.save(activity.mContext, Preferences.LAST_RIDE_DATA, mLastRideData)

                ArrvingDriverActivity.cancelETATime()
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
            ArrvingDriverActivity.cancelETATime()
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
