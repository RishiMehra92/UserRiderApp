package com.inride.client.presentation.home.helper

import android.Manifest.permission
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import android.os.Handler
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.gson.Gson
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.rating.RatingScreenActivityNew
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.presentation.arriving.ArrvingDriverActivityNew

import java.util.Timer
import java.util.TimerTask

class DriverHelper(private val activity: HomeActivityNew) {

    var findDriverETATimer: Timer? = null
    var findDriverETATimerTaskETA: TimerTask? = null
    var checkDriveStatusTimer: Timer? = null
    var checkDriveStatusTimerTaskETA: TimerTask? = null

    // Open Find a Driver Layout
    @RequiresPermission(allOf = [permission.ACCESS_FINE_LOCATION, permission.ACCESS_COARSE_LOCATION])
    fun openFindADriverScreen(isFrom: String) {
        activity.binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE

        // Check and show promo banner if available
        activity.refrralHelper.checkPromoAppliedStrip()
        activity.isFromDriver = true
        if (activity.isScheduleON) {
            activity.binding!!.includeFindDriver.llNowFindDSchedule.visibility = View.GONE
            activity.binding!!.includeFindDriver.txtfindDriverScheduleTime.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.txtfindDriverScheduleTime.text = activity.scheduleDateTime
        } else {
            activity.binding!!.includeFindDriver.llNowFindDSchedule.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.txtfindDriverScheduleTime.text = ""
            activity.binding!!.includeFindDriver.txtfindDriverScheduleTime.visibility = View.GONE
        }

        if (Preferences.getInt(activity.mContext, Preferences.KEY_IS_HOURLY_RIDE) == 1) {
            activity.binding!!.includeFindDriver.llHourlyRide.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.tvRideDetail.visibility = View.GONE
        } else {
            activity.binding!!.includeFindDriver.llHourlyRide.visibility = View.GONE
            activity.binding!!.includeFindDriver.tvRideDetail.visibility = View.GONE // Need to be visible
        }


        activity.binding!!.includeFindDriver.llHourlyBack.visibility = View.GONE
        activity.binding!!.includeFindDriver.llFinddriverScheduleride.visibility = View.VISIBLE
        activity.regions.clear()
        activity.Oldregions.clear()
        activity.Secondregions.clear()

        if (activity.mDriverList!!.isNotEmpty()) {
            for (i in activity.mDriverList!!.indices) {
                val driver = activity.mDriverList!![i]
                if (driver != null && driver.marker != null) {
                    driver.marker?.remove()
                }
            }
        }
        activity.mDriverList!!.clear()
        if (activity.isRideCancelByUser != null && !activity.isRideCancelByUser.equals(
                "",
                ignoreCase = true
            )
        ) {
        } else {
            activity.mMap!!.clear()
            // mMap.clear() removes markers from the map but doesn't clear the tracking lists.
            // Clear markersCustomers so changeTimeInMarkerRegion doesn't hold stale references.
            activity.markersCustomers.clear()
            activity.pathToDropLocationPolyline = null
            if (ActivityCompat.checkSelfPermission(
                    activity,
                    permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                    activity,
                    permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return
            }
            activity.mMap!!.isMyLocationEnabled = false
        }

        if (activity.vehiclesRegionAdapter != null) {
            activity.refreshVehicleLists()
        }

        activity.binding!!.includeHomeInitial.whereToLayout!!.setVisibility(View.GONE)
        activity.showComposeWhereToSheet(false)  // Explicitly hide Compose card too
        activity.menuImgView!!.visibility = View.GONE
        activity.binding!!.txtMainHeading!!.visibility = View.GONE
        activity.menuImgViewForNoInternet!!.visibility = View.GONE
        activity.binding!!.includeFindDriver.relativeFindDriver!!.visibility = View.VISIBLE

        // Show shimmer while waiting for region fare API response
        activity.shimmerLayout?.visibility = View.VISIBLE
        activity.shimmerLayout?.startShimmer()
        activity.binding!!.includeFindDriver.shimmerViewContainerCarList?.visibility = View.VISIBLE
        activity.binding!!.includeFindDriver.shimmerViewContainerCarList?.startShimmer()
        activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.VISIBLE

        if (isFrom.equals("BOOK_AGAIN", ignoreCase = true)) {
            activity.sourceLatitude =
                Preferences.get(activity, Preferences.KEY_SOURCE_LAT).toDouble()
            activity.sourceLongitude =
                Preferences.get(activity, Preferences.KEY_SOURCE_LONG).toDouble()
            activity.destinationLatitude = activity.intent.getDoubleExtra(
                "dropLatitude",
                Preferences.get(activity, Preferences.KEY_SOURCE_LAT).toDouble()
            )
            activity.destinationLongitude = activity.intent.getDoubleExtra(
                "dropLongitude",
                Preferences.get(activity, Preferences.KEY_SOURCE_LONG).toDouble()
            )
        } else {
            activity.sourceLatitude =
                Preferences.get(activity, Preferences.KEY_SOURCE_LAT).toDoubleOrNull() ?: 0.0
            activity.sourceLongitude =
                Preferences.get(activity, Preferences.KEY_SOURCE_LONG).toDoubleOrNull() ?: 0.0
            activity.destinationLatitude =
                Preferences.get(activity, Preferences.KEY_DESTINATION_LAT).toDoubleOrNull() ?: 0.0
            activity.destinationLongitude =
                Preferences.get(activity, Preferences.KEY_DESTINATION_LONG).toDoubleOrNull() ?: 0.0
            Log.d("DriverHelper", "openFindADriverScreen: srcLat=${activity.sourceLatitude}, srcLng=${activity.sourceLongitude}, destLat=${activity.destinationLatitude}, destLng=${activity.destinationLongitude}")
        }

        val destinationName = Preferences.get(activity, Preferences.KEY_DESTINATION_NAME)
        Preferences.get(activity, Preferences.KEY_SOURCE_NAME)
        if (isFrom.equals("HOMEADAPTER", ignoreCase = true)) {
            val displayName = Preferences.get(activity, Preferences.KEY_DESTINATION_NAME_DISPLAY)
            activity.binding!!.includeFindDriver.textViewDestSearchNew!!.text = displayName
            activity.destinationSearchText = displayName ?: ""
        } else {
            activity.binding!!.includeFindDriver.textViewDestSearchNew!!.text = destinationName
            activity.destinationSearchText = destinationName ?: ""
        }

        if (activity.binding!!.includeFindDriver.relativeFindDriver!!.visibility == View.VISIBLE) {
            activity.callApiGetRegionFare()
        }

        activity.setupGoogleMap(800)

        Handler().postDelayed({
            if (activity.binding!!.includeFindDriver.relativeFindDriver!!.visibility == View.VISIBLE) {
                activity.filterPolylineData()
            }
        }, 1500)

        HomeActivityNew.behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
    }

    fun findDriverETATimerStart() {
        try {
            findDriverETATimer = Timer()
            findDriverETATimerTaskETA = object : TimerTask() {
                override fun run() {
                    try {
                        Log.d("MarkerDebug", "Timer tick - rideTime='${activity.rideTime}', isFromDriver=${activity.isFromDriver}")
                        if (activity.rideTime == "") {
                            Log.d("MarkerDebug", "Timer -> callApiWhereToDriverLookUpLoop")
                            activity.runOnUiThread { callApiWhereToDriverLookUpLoop() }
                        } else {
                            if (!activity.isComposePlacePickerVisible()) {
                                Log.d("MarkerDebug", "Timer -> callGetDriverLookUpLoop")
                                callGetDriverLookUpLoop()
                            } else {
                                Log.d("MarkerDebug", "Timer -> SKIPPED (PlacePicker visible)")
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            findDriverETATimer!!.scheduleAtFixedRate(findDriverETATimerTaskETA, 10000, 10000)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cancelFindDriverETATime() {
        try {
            if (findDriverETATimerTaskETA != null) {
                findDriverETATimerTaskETA!!.cancel()
                findDriverETATimerTaskETA = null
            }
            if (findDriverETATimer != null) {
                findDriverETATimer!!.cancel()
                findDriverETATimer!!.purge()
                findDriverETATimer = null
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        cancelDriveStatusETATime()
    }

    fun checkDriveStatusTimerStart() {
        val timer = Preferences.get(activity.mContext, Preferences.KEY_CUSTOMER_LOCATION_TIMER)
        val initialTimer = timer.toInt()
        try {
            checkDriveStatusTimer = Timer()
            checkDriveStatusTimerTaskETA = object : TimerTask() {
                override fun run() {
                    try {
                        callCheckStatus()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            checkDriveStatusTimer!!.scheduleAtFixedRate(
                checkDriveStatusTimerTaskETA,
                initialTimer.toLong(),
                initialTimer.toLong()
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cancelDriveStatusETATime() {
        try {
            if (checkDriveStatusTimerTaskETA != null) {
                checkDriveStatusTimerTaskETA!!.cancel()
                checkDriveStatusTimerTaskETA = null
            }
            if (checkDriveStatusTimer != null) {
                checkDriveStatusTimer!!.cancel()
                checkDriveStatusTimer!!.purge()
                checkDriveStatusTimer = null
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun callCheckStatus() {
        activity.apiHelper.callCheckStatus()
    }

    fun callApiWhereToDriverLookUpLoop() {
        activity.apiHelper.callApiWhereToDriverLookUpLoop()
    }

    fun callGetDriverLookUpLoop() {
        activity.apiHelper.callGetDriverLookUpLoop()
    }

    fun callApiStartBid(
        mRegionObj: Region,
        enteredAmount: Double?,
        buttonConfirmRequest: TextView
    ) {
        activity.apiHelper.callApiStartBid(mRegionObj, enteredAmount, buttonConfirmRequest)
    }

    fun callApiStartBidHourly(mRegionObj: Region, buttonConfirmRequest: TextView) {
        activity.apiHelper.callApiStartBidHourly(mRegionObj, buttonConfirmRequest)
    }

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
                    cancelFindDriverETATime()
                    Preferences.save(
                        activity.mContext,
                        Preferences.LAST_ENGAGEMENT_DATA,
                        mLastEngagmentData
                    )
                    val i = Intent(activity.mContext, ArrvingDriverActivityNew::class.java)
                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    activity.startActivity(i)
                } else {
                    cancelFindDriverETATime()
                    Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                    Handler().postDelayed(Runnable {
                        val intent = Intent(activity.mContext, HomeActivityNew::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        activity.startActivity(intent)
                    }, 1000)
                }
            } else if (mDataResponse != null &&
                mDataResponse.flag == 134
            ) {
                cancelFindDriverETATime()
                Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                val lastRide = mDataResponse.lastRide
                val mLastRideData = gson.toJson(lastRide)
                Preferences.save(activity.mContext, Preferences.LAST_RIDE_DATA, mLastRideData)

                ArrvingDriverActivityNew.cancelETATime()
                val intent = Intent(activity.mContext, RatingScreenActivityNew::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                activity.startActivity(intent)
            } else {
                cancelFindDriverETATime()
                Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                Handler().postDelayed(Runnable {
                    val intent = Intent(activity.mContext, HomeActivityNew::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    activity.startActivity(intent)
                }, 1000)
            }
        } else if (mDataResponse != null && mDataResponse.flag == 134) {
            cancelFindDriverETATime()
            val gson = Gson()
            Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
            val lastRide = mDataResponse.lastRide
            val mLastRideData = gson.toJson(lastRide)
            Preferences.save(activity.mContext, Preferences.LAST_RIDE_DATA, mLastRideData)
            ArrvingDriverActivityNew.cancelETATime()
            val intent = Intent(activity.mContext, RatingScreenActivityNew::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            activity.startActivity(intent)
        } else if (mDataResponse.flag == 101 || mDataResponse.flag == 401) {
            cancelFindDriverETATime()
            Toast.makeText(activity.mContext, mDataResponse.error, Toast.LENGTH_SHORT).show()
            val intent = Intent(activity.mContext, ChooseLoginActivityNew::class.java)
            intent.putExtra("no_anim", "yes")
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            activity.mContext.startActivity(intent)
        }
    }
}
