package com.inride.client.presentation.home.helper

import android.Manifest.permission
import android.content.Intent
import android.content.pm.PackageManager
import com.inride.client.core.util.AppLogger
import android.os.Handler
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.core.common.Preferences
import com.inride.client.core.util.AddressUtil
import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.presentation.rating.RatingScreenActivity
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.google.android.gms.maps.model.LatLng

import com.inride.client.presentation.home.HomeActivity

import java.util.Timer
import java.util.TimerTask

class DriverHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<DriverHelper>()

    var findDriverETATimer: Timer? = null
    var findDriverETATimerTaskETA: TimerTask? = null
    var checkDriveStatusTimer: Timer? = null
    var checkDriveStatusTimerTaskETA: TimerTask? = null

    // Open Find a Driver Layout
    fun openFindADriverScreen(isFrom: String) {
        logger.i("openFindADriverScreen: isFrom='$isFrom'")
        val lastConfirmedDestinationKey = "KEY_LAST_CONFIRMED_DESTINATION_NAME"

        activity.binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
        if (isFrom.equals("RIDE_CANCEL", ignoreCase = true)) {
            activity.isRideCancelByUser = "Yes"
        }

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

        if (activity.mDriverList != null) {
            if (activity.mDriverList!!.isNotEmpty()) {
                for (i in activity.mDriverList!!.indices) {
                    val driver = activity.mDriverList!![i]
                    driver?.marker?.remove()
                }
            }
            activity.mDriverList!!.clear()
        }
        if (!isFrom.equals("RIDE_CANCEL", ignoreCase = true)) {
            // Only clear map for non-cancel flows.
            // For RIDE_CANCEL the map is freshly initialized and clearing it shows
            // a world-map flash while tiles reload. filterPolylineData() below will
            // draw the route on the clean map instead.
            if (!activity.isSingleMapRidePanelActive()) {
                activity.mMap?.clear()
                activity.activeRideMapHelper.resetMarkerReferences()
            }
        }
        activity.markersCustomers.clear()
        activity.pathToDropLocationPolyline = null
        activity.mapHelper.resetPolylineRequestState()
        // Reset marker tracking so refreshDriverMarkers() re-adds customer markers
        activity.resetLastRefreshedMarkerState()
        if (ActivityCompat.checkSelfPermission(
                activity,
                permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(
                activity,
                permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            // Use ?. — for RIDE_CANCEL this is called directly from onCreate() before
            // the GoogleMap callback fires, so mMap can legitimately be null here.
            activity.mMap?.isMyLocationEnabled = false
        }

        activity.refreshVehicleLists()

        activity.binding!!.includeHomeInitial.whereToLayout!!.setVisibility(View.GONE)
        activity.showComposeWhereToSheet(false)  // Explicitly hide Compose card too

        // Ensure keyboard is dismissed and focus cleared on navigation (Requirement)
        com.inride.client.core.util.Utils.hideKeyboard(activity)
        activity.binding?.includeHomeInitial?.editTextSearchInitial?.clearFocus()
        activity.binding?.includeHomeInitial?.editTextSearchDestInitial?.clearFocus()

        activity.menuImgView!!.visibility = View.GONE
        activity.binding!!.txtMainHeading!!.visibility = View.GONE
        activity.menuImgViewForNoInternet!!.visibility = View.GONE
        activity.binding!!.rrBlurToolbar.visibility = View.GONE
        activity.binding!!.includeFindDriver.relativeFindDriver!!.visibility = View.VISIBLE

        // Show shimmer while waiting for region fare API response
        activity.shimmerLayout?.visibility = View.VISIBLE
        activity.shimmerLayout?.startShimmer()
        activity.binding!!.includeFindDriver.shimmerViewContainerCarList?.visibility = View.VISIBLE
        activity.binding!!.includeFindDriver.shimmerViewContainerCarList?.startShimmer()
        activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.VISIBLE

        if (isFrom.equals("BOOK_AGAIN", ignoreCase = true)) {
            // Priority: Intent pickup > Current GPS
            val intentSrcLat = activity.intent.getDoubleExtra("pickupLatitude", 0.0)
            val intentSrcLng = activity.intent.getDoubleExtra("pickupLongitude", 0.0)


            if (intentSrcLat != 0.0) {
                activity.sourceLatitude = intentSrcLat
                activity.sourceLongitude = intentSrcLng
            } else {
                activity.sourceLatitude = activity.currentLatitude
                activity.sourceLongitude = activity.currentLongitude
            }

            // Priority: Intent drop > Saved Destination
            activity.destinationLatitude = activity.intent.getDoubleExtra(
                "dropLatitude",
                Preferences.get(activity, Preferences.KEY_DESTINATION_LAT).toDoubleOrNull() ?: 0.0
            )
            activity.destinationLongitude = activity.intent.getDoubleExtra(
                "dropLongitude",
                Preferences.get(activity, Preferences.KEY_DESTINATION_LONG).toDoubleOrNull() ?: 0.0
            )


            // Resolve Pickup Name
            val resolvedPickup = AddressUtil.fetchAddressSync(activity.sourceLatitude, activity.sourceLongitude).ifBlank {
                activity.getString(com.inride.client.R.string.current_location)
            }
            Preferences.save(activity, Preferences.KEY_SOURCE_LAT, activity.sourceLatitude.toString())
            Preferences.save(activity, Preferences.KEY_SOURCE_LONG, activity.sourceLongitude.toString())
            Preferences.save(activity, Preferences.KEY_SOURCE_NAME, resolvedPickup)
            Preferences.save(activity, Preferences.KEY_SOURCE_IS_CUSTOM, if (intentSrcLat != 0.0) "true" else "false")

            // Resolve Destination Name
            Preferences.save(activity, Preferences.KEY_DESTINATION_LAT, activity.destinationLatitude.toString())
            Preferences.save(activity, Preferences.KEY_DESTINATION_LONG, activity.destinationLongitude.toString())
            val resolvedDest = AddressUtil.resolveAndSyncDestinationAddress(
                activity.mContext,
                activity.destinationLatitude,
                activity.destinationLongitude
            )

            // Update UI
            activity.binding!!.includeHomeInitial.editTextSearchInitial.setText(resolvedPickup)
            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText(resolvedDest)
            activity.whereToState = activity.whereToState.copy(
                sourceText = resolvedPickup,
                destinationText = resolvedDest,
                isSearching = false,
                sourceSearchResults = emptyList(),
                destinationSearchResults = emptyList(),
                sourceHasTyped = false,
                destinationHasTyped = false
            )

            // Reset Book Again flag after processing
            activity.intent.putExtra("isFromBookAgain", false)
        } else {
            val cachedSrcLat = Preferences.get(activity, Preferences.KEY_SOURCE_LAT).toDoubleOrNull() ?: 0.0
            val cachedSrcLng = Preferences.get(activity, Preferences.KEY_SOURCE_LONG).toDoubleOrNull() ?: 0.0
            
            // If cached pickup is invalid, fallback to current GPS to avoid (0,0) glitch
            activity.sourceLatitude = if (cachedSrcLat != 0.0) cachedSrcLat else activity.currentLatitude
            activity.sourceLongitude = if (cachedSrcLng != 0.0) cachedSrcLng else activity.currentLongitude
            
            activity.destinationLatitude =
                Preferences.get(activity, Preferences.KEY_DESTINATION_LAT).toDoubleOrNull() ?: 0.0
            activity.destinationLongitude =
                Preferences.get(activity, Preferences.KEY_DESTINATION_LONG).toDoubleOrNull() ?: 0.0
            
            if (isFrom.equals("RIDE_CANCEL", ignoreCase = true) || isFrom.equals("RIDE_CANCEL_SOCKET", ignoreCase = true)) {
                restoreRideCancelRoute()
            }
            logger.d("openFindADriverScreen: srcLat=${activity.sourceLatitude}, srcLng=${activity.sourceLongitude}, destLat=${activity.destinationLatitude}, destLng=${activity.destinationLongitude}")
        }

        val destinationName = run {
            Preferences.get(activity, Preferences.KEY_DESTINATION_NAME)
        }
        Preferences.get(activity, Preferences.KEY_SOURCE_NAME)
        logger.d("openFindADriverScreen: isFrom='$isFrom', destinationName='$destinationName', current destinationSearchText='${activity.destinationSearchText}'")
        if (isFrom.equals("HOMEADAPTER", ignoreCase = true)) {
            val displayName = Preferences.get(activity, Preferences.KEY_DESTINATION_NAME_DISPLAY)
            activity.binding!!.includeFindDriver.textViewDestSearchNew!!.text = displayName
            activity.destinationSearchText = displayName ?: ""
            if (!displayName.isNullOrBlank()) {
                Preferences.save(activity, lastConfirmedDestinationKey, displayName)
            }
        } else {
            activity.binding!!.includeFindDriver.textViewDestSearchNew!!.text = destinationName
            // Sync Preferences with the resolved name so downstream API calls also use it
            if (!destinationName.isNullOrEmpty()) {
                activity.destinationSearchText = destinationName
                Preferences.save(activity, Preferences.KEY_DESTINATION_NAME, destinationName)
                Preferences.save(activity, lastConfirmedDestinationKey, destinationName)
            }
            logger.d("openFindADriverScreen: final destinationSearchText='${activity.destinationSearchText}'")
        }
        if (activity.binding!!.includeFindDriver.relativeFindDriver!!.visibility == View.VISIBLE &&
            !activity.isSingleMapRidePanelActive()
        ) {
            activity.callApiGetRegionFare()
        } else if (activity.isSingleMapRidePanelActive()) {
            logger.w("openFindADriverScreen: skipped region fare because active ride panel=${activity.rideStateManager.currentPanel}")
        }

        // Plot markers immediately for instant visual feedback
        activity.mMap?.let { map ->
            if (activity.sourceLatitude != 0.0 && activity.sourceLongitude != 0.0) {
                val markerA = AddCustomerHelper().addCustomerPointNoneA(map, LatLng(activity.sourceLatitude, activity.sourceLongitude), activity)
                if (markerA != null) activity.markersCustomers.add(markerA)
            }
            if (activity.destinationLatitude != 0.0 && activity.destinationLongitude != 0.0) {
                val markerB = AddCustomerHelper().addCustomerPointNoneB(map, LatLng(activity.destinationLatitude, activity.destinationLongitude), activity)
                if (markerB != null) activity.markersCustomers.add(markerB)
            }
        }

        // Trigger immediate camera update to show the markers
        activity.mapHelper.updateFindDriverCameraBounds("InitialMarkersPlot", isImmediate = true)

        activity.mapHelper.filterPolylineData()
        activity.updateHamburgerVisibilityForCurrentScreen()

        // filterPolylineData() is already called from the region fare API success callback
        // (ApiHelper → callApiGetRegionFare → onResponse → filterPolylineData).
        // Removed the duplicate delayed call here — it was causing a race condition
        // that drew a straight line before the route polyline loaded.

         HomeActivity.behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
    }

    private fun restoreRideCancelRoute() {
        val intent = activity.intent
        var dropLat = intent.getDoubleExtra("RideCancelDropLat", 0.0)
        var dropLng = intent.getDoubleExtra("RideCancelDropLng", 0.0)
        var dropName = intent.getStringExtra("RideCancelDropName").orEmpty()
        var pickupLat = intent.getDoubleExtra("RideCancelPickupLat", 0.0)
        var pickupLng = intent.getDoubleExtra("RideCancelPickupLng", 0.0)
        var pickupName = intent.getStringExtra("RideCancelPickupName").orEmpty()

        if ((dropLat == 0.0 || dropLng == 0.0) || dropName.isBlank()) {
            runCatching {
                val lastEngData = Preferences.get(activity, Preferences.LAST_ENGAGEMENT_DATA)
                if (lastEngData.isNotBlank()) {
                    val info = GsonBuilder().create().fromJson(
                        lastEngData,
                        object : TypeToken<LastEngagementInfo>() {}.type
                    ) as LastEngagementInfo
                    if (dropLat == 0.0) dropLat = info.opDropLatitude ?: 0.0
                    if (dropLng == 0.0) dropLng = info.opDropLongitude ?: 0.0
                    if (dropName.isBlank()) dropName = info.dropLocationAddress.orEmpty()
                    if (pickupLat == 0.0) pickupLat = info.pickupLatitude ?: 0.0
                    if (pickupLng == 0.0) pickupLng = info.pickupLongitude ?: 0.0
                    if (pickupName.isBlank()) pickupName = info.pickupLocationAddress.orEmpty()
                }
            }.onFailure {
                logger.w("RideCancelRestore: failed to parse LAST_ENGAGEMENT_DATA fallback", it)
            }
        }

        logger.w(
            "RideCancelRestore: recovered from cache/intent: " +
                "pickupLat=$pickupLat, pickupLng=$pickupLng, pickupName='$pickupName', " +
                "dropLat=$dropLat, dropLng=$dropLng, dropName='$dropName'"
        )

        if (dropLat == 0.0 || dropLng == 0.0) {
            logger.w("RideCancelRestore: CRITICAL - missing drop coordinates, cannot restore destination UI")
            return
        }

        if (activity.sourceLatitude == 0.0 && pickupLat != 0.0) {
            activity.sourceLatitude = pickupLat
            activity.sourceLongitude = pickupLng
            Preferences.save(activity, Preferences.KEY_SOURCE_LAT, pickupLat.toString())
            Preferences.save(activity, Preferences.KEY_SOURCE_LONG, pickupLng.toString())
            if (pickupName.isNotBlank()) {
                Preferences.save(activity, Preferences.KEY_SOURCE_NAME, pickupName)
            }
        }

        activity.destinationLatitude = dropLat
        activity.destinationLongitude = dropLng
        activity.destinationSearchText = dropName
        
        // Explicitly sync the recovered data into the Compose WhereTo state
        // to ensure it appears in the edit fields when the sheet expands.
        activity.whereToState = activity.whereToState.copy(
            sourceText = if (pickupName.isNotBlank()) pickupName else activity.whereToState.sourceText,
            destinationText = dropName,
            isSearching = false
        )

        Preferences.save(activity, Preferences.KEY_DESTINATION_LAT, dropLat.toString())
        Preferences.save(activity, Preferences.KEY_DESTINATION_LONG, dropLng.toString())
        if (dropName.isNotBlank()) {
            Preferences.save(activity, Preferences.KEY_DESTINATION_NAME, dropName)
            Preferences.save(activity, Preferences.KEY_DESTINATION_NAME_DISPLAY, dropName)
            Preferences.save(activity, "KEY_LAST_CONFIRMED_DESTINATION_NAME", dropName)
        }

        logger.w(
            "RideCancelRestore: UI state applied - destinationSearchText='${activity.destinationSearchText}', " +
                "whereToState.destinationText='${activity.whereToState.destinationText}'"
        )
    }

    fun findDriverETATimerStart() {
        try {
            findDriverETATimer = Timer()
            findDriverETATimerTaskETA = object : TimerTask() {
                override fun run() {
                    try {
                        if (activity.rideTime == "") {
                            activity.runOnUiThread { callApiWhereToDriverLookUpLoop() }
                        } else {
                            if (!activity.isComposePlacePickerVisible()) {
                                callGetDriverLookUpLoop()
                            } else {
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
                    activity.rideStateManager.restoreFromEngagement(lastEngagementInfo.status)
                } else {
                    cancelFindDriverETATime()
                    Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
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
                cancelFindDriverETATime()
                Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                val lastRide = mDataResponse.lastRide
                val mLastRideData = gson.toJson(lastRide)
                Preferences.save(activity.mContext, Preferences.LAST_RIDE_DATA, mLastRideData)


                val intent = Intent(activity.mContext, RatingScreenActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                activity.startActivity(intent)
            } else {
                cancelFindDriverETATime()
                Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                Handler().postDelayed(Runnable {
                    val intent = Intent(activity.mContext,  HomeActivity::class.java)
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

            val intent = Intent(activity.mContext, RatingScreenActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            activity.startActivity(intent)
        } else if (mDataResponse.flag == 101 || mDataResponse.flag == 401) {
            cancelFindDriverETATime()
            Toast.makeText(activity.mContext, mDataResponse.error, Toast.LENGTH_SHORT).show()
            val intent = Intent(activity.mContext, ChooseLoginActivity::class.java)
            intent.putExtra("no_anim", "yes")
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            activity.mContext.startActivity(intent)
        }
    }
}
