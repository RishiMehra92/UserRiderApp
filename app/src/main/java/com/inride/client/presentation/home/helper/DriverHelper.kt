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
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.inride.client.data.remote.response.driverLook.DriverLookUpModel

class DriverHelper(private val activity: HomeActivity) {
    private val TAG = "DriverHelper"
    private val logger = AppLogger.create<DriverHelper>()

    var findDriverETATimer: Timer? = null
    var findDriverETATimerTaskETA: TimerTask? = null
    var checkDriveStatusTimer: Timer? = null
    var checkDriveStatusTimerTaskETA: TimerTask? = null

    // Open Find a Driver Layout
    @JvmOverloads
    fun openFindADriverScreen(isFrom: String?, source: String = "GET_REGION_FARE/ETA_API/SOCKET") {
        logger.i("JOURNEY_LOG: DriverHelper.openFindADriverScreen(isFrom='$isFrom') started")
        val lastConfirmedDestinationKey = "KEY_LAST_CONFIRMED_DESTINATION_NAME"

        val currentDestName = Preferences.get(activity, Preferences.KEY_DESTINATION_NAME) ?: ""
        val currentDestLat = Preferences.get(activity, Preferences.KEY_DESTINATION_LAT) ?: "0.0"
        val currentDestLng = Preferences.get(activity, Preferences.KEY_DESTINATION_LONG) ?: "0.0"
        android.util.Log.d(
            "MAP_DEST_DEBUG",
            "find_driver_opened_with_destination - destination_name: $currentDestName, lat: $currentDestLat, lng: $currentDestLng, source: $isFrom"
        )

        activity.binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
        if (isFrom.equals("RIDE_CANCEL", ignoreCase = true)) {
            activity.isRideCancelByUser = "Yes"
        }

        // Reset applied state so the promo strip shows fresh for every new location selection.
        // If the user applied a promo and then edits/goes back, the strip should reappear.
        activity.isPromoApplied = false
        activity.appliedPromo = 0
        activity.appliedPromoId = null

        // Check and show promo banner if available
        activity.refrralHelper.checkPromoAppliedStrip()
        activity.loadRegionCache(); activity.isFromDriver = true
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
                
                // Re-add driver markers from cache as map.clear() removes them
                activity.updateHomeDriverMarkers(activity.driverLookupState.drivers)
            }
        }
        // activity.markersCustomers.clear() // Removed to allow MarkerHelper to safely remove markers from map
        activity.pathToDropLocationPolyline = null
        activity.mapHelper.resetPolylineRequestState()
        // Reset marker tracking so refreshDriverMarkers() re-adds customer markers
        activity.resetLastRefreshedMarkerState()
        activity.loadRegionCache(); activity.isFromDriver = true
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
        activity.hideHomeUiForFindDriver()
        activity.showComposeWhereToSheet(false)  // Explicitly hide Compose card too


        // Ensure keyboard is dismissed and focus cleared on navigation (Requirement)
        com.inride.client.core.util.Utils.hideKeyboard(activity)
        activity.binding?.includeHomeInitial?.editTextSearchInitial?.clearFocus()
        activity.binding?.includeHomeInitial?.editTextSearchDestInitial?.clearFocus()

        activity.menuImgView!!.visibility = View.GONE
        activity.binding!!.txtMainHeading!!.visibility = View.GONE
        activity.menuImgViewForNoInternet!!.visibility = View.GONE
        activity.binding!!.rrBlurToolbar.visibility = View.GONE
        activity.setFindDriverPanelVisibility(true)

        // Show shimmer while waiting for region fare API response
        activity.shimmerLayout?.visibility = View.VISIBLE
        activity.shimmerLayout?.startShimmer()
        activity.binding!!.includeFindDriver.shimmerViewContainerCarList?.visibility = View.VISIBLE
        activity.binding!!.includeFindDriver.shimmerViewContainerCarList?.startShimmer()
        activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.VISIBLE

        // Prevent clicking Order Now/Select Economy before the region check API completes
        activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.GONE

        if (isFrom.equals("BOOK_AGAIN", ignoreCase = true)) {
            // Priority: Intent pickup > Current GPS
            val intentSrcLat = activity.intent.getDoubleExtra("pickupLatitude", 0.0)
            val intentSrcLng = activity.intent.getDoubleExtra("pickupLongitude", 0.0)
            val intentPickupAddress = activity.intent.getStringExtra("pickupAddress") ?: ""
            val intentDropAddress = activity.intent.getStringExtra("dropAddress") ?: ""
            val intentDestLat = activity.intent.getDoubleExtra("dropLatitude", 0.0)
            val intentDestLng = activity.intent.getDoubleExtra("dropLongitude", 0.0)

            android.util.Log.i("BOOK_AGAIN_PERF", "restored_destination_received: $intentDropAddress")

            // Persist to dedicated Book Again keys for later pre-fill
            Preferences.save(activity.mContext, Preferences.KEY_BOOK_AGAIN_PICKUP_ADDRESS, intentPickupAddress)
            Preferences.save(activity.mContext, Preferences.KEY_BOOK_AGAIN_PICKUP_LAT, intentSrcLat.toString())
            Preferences.save(activity.mContext, Preferences.KEY_BOOK_AGAIN_PICKUP_LNG, intentSrcLng.toString())
            Preferences.save(activity.mContext, Preferences.KEY_BOOK_AGAIN_DROP_ADDRESS, intentDropAddress)
            Preferences.save(activity.mContext, Preferences.KEY_BOOK_AGAIN_DROP_LAT, intentDestLat.toString())
            Preferences.save(activity.mContext, Preferences.KEY_BOOK_AGAIN_DROP_LNG, intentDestLng.toString())
            Preferences.save(activity.mContext, Preferences.KEY_IS_BOOK_AGAIN_ACTIVE, "true")

            if (intentSrcLat != 0.0) {
                activity.sourceLatitude = intentSrcLat
                activity.sourceLongitude = intentSrcLng
            } else {
                activity.sourceLatitude = activity.currentLatitude
                activity.sourceLongitude = activity.currentLongitude
            }

            activity.destinationLatitude = if (intentDestLat != 0.0) intentDestLat else (Preferences.get(activity, Preferences.KEY_DESTINATION_LAT).toDoubleOrNull() ?: 0.0)
            activity.destinationLongitude = if (intentDestLng != 0.0) intentDestLng else (Preferences.get(activity, Preferences.KEY_DESTINATION_LONG).toDoubleOrNull() ?: 0.0)

            // Populate HomeActivity LocationModels for Compose UI consistency
            activity.selectedSourceLocation = com.inride.client.domain.models.LocationModel(
                address = intentPickupAddress,
                lat = activity.sourceLatitude,
                lng = activity.sourceLongitude
            )
            activity.selectedDestinationLocation = com.inride.client.domain.models.LocationModel(
                address = intentDropAddress,
                lat = activity.destinationLatitude,
                lng = activity.destinationLongitude
            )


            // Resolve Pickup Name (Non-blocking)
            val resolvedPickup = if (intentPickupAddress.isNotBlank() && !AddressUtil.isPlaceHolderLabel(intentPickupAddress, activity)) {
                intentPickupAddress
            } else {
                // If missing, show fallback immediately and resolve in background
                val fallback = activity.getString(com.inride.client.R.string.current_location)
                AddressUtil.fetchAddress(activity.sourceLatitude, activity.sourceLongitude) { resolved ->
                    if (resolved.isNotBlank()) {
                        activity.binding!!.includeHomeInitial.editTextSearchInitial.setText(resolved)
                        activity.whereToState = activity.whereToState.copy(sourceText = resolved)
                        Preferences.save(activity, Preferences.KEY_SOURCE_NAME, resolved)
                    }
                }
                fallback
            }

            Preferences.save(activity, Preferences.KEY_SOURCE_LAT, activity.sourceLatitude.toString())
            Preferences.save(activity, Preferences.KEY_SOURCE_LONG, activity.sourceLongitude.toString())
            Preferences.save(activity, Preferences.KEY_SOURCE_NAME, resolvedPickup)
            Preferences.save(activity, Preferences.KEY_SOURCE_IS_CUSTOM, if (intentSrcLat != 0.0) "true" else "false")

            // Resolve Destination Name (Non-blocking)
            Preferences.save(activity, Preferences.KEY_DESTINATION_LAT, activity.destinationLatitude.toString())
            Preferences.save(activity, Preferences.KEY_DESTINATION_LONG, activity.destinationLongitude.toString())
            
            val resolvedDest = if (intentDropAddress.isNotBlank() && !AddressUtil.isPlaceHolderLabel(intentDropAddress, activity)) {
                AddressUtil.syncDestinationAddress(activity, intentDropAddress)
                intentDropAddress
            } else {
                val fallback = activity.getString(com.inride.client.R.string.loading_view)
                android.util.Log.i("BOOK_AGAIN_PERF", "toolbar_loading_state_started")
                android.util.Log.i("BOOK_AGAIN_PERF", "reverse_geocode_started: lat=${activity.destinationLatitude}, lng=${activity.destinationLongitude}")
                AddressUtil.fetchAddress(activity.destinationLatitude, activity.destinationLongitude) { resolved ->
                    android.util.Log.i("BOOK_AGAIN_PERF", "reverse_geocode_completed: $resolved")
                    if (resolved.isNotBlank()) {
                        AddressUtil.syncDestinationAddress(activity, resolved)
                        activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText(resolved)
                        activity.whereToState = activity.whereToState.copy(destinationText = resolved)
                        activity.binding!!.includeFindDriver.textViewDestSearchNew!!.text = resolved
                        activity.binding!!.includeFindDriver.textViewTitleConfirm.text = resolved
                        android.util.Log.i("BOOK_AGAIN_PERF", "toolbar_destination_updated: $resolved")
                        android.util.Log.i("BOOK_AGAIN_PERF", "toolbar_loading_state_finished")
                    }
                }
                fallback
            }

            // Update UI
            AddressUtil.syncDestinationAddress(activity, resolvedDest)
            activity.binding!!.includeFindDriver.textViewDestSearchNew!!.text = resolvedDest
            activity.binding!!.includeFindDriver.textViewTitleConfirm.text = resolvedDest
            activity.binding!!.includeHomeInitial.editTextSearchInitial.setText(resolvedPickup)
            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText(resolvedDest)
            
            if (!AddressUtil.isPlaceHolderLabel(resolvedDest, activity)) {
                android.util.Log.i("BOOK_AGAIN_PERF", "toolbar_destination_updated: $resolvedDest")
                android.util.Log.i("BOOK_AGAIN_PERF", "restored_destination_applied: $resolvedDest")
            }

            activity.whereToState = activity.whereToState.copy(
                sourceText = resolvedPickup,
                destinationText = resolvedDest,
                isSearching = false,
                sourceSearchResults = emptyList(),
                destinationSearchResults = emptyList(),
                sourceHasTyped = false,
                destinationHasTyped = false
            )

            android.util.Log.i("BOOK_AGAIN_PERF", "find_driver_ui_visible: ${System.currentTimeMillis()}")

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
            val prefValue = Preferences.get(activity, Preferences.KEY_DESTINATION_NAME)

            prefValue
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

        // --- RETRY GEOCODE IF PLACEHOLDER ---
        // If the UI is displaying "Selected Location" or another placeholder because
        // the initial async geocode failed or timed out, retry it in the background now.
        if (AddressUtil.isPlaceHolderLabel(activity.destinationSearchText, activity)) {
            logger.d("openFindADriverScreen: destination is placeholder '${activity.destinationSearchText}', retrying geocode")
            AddressUtil.fetchAddress(activity.destinationLatitude, activity.destinationLongitude) { resolved ->
                if (resolved.isNotBlank() && !AddressUtil.isPlaceHolderLabel(resolved, activity)) {
                    activity.binding!!.includeFindDriver.textViewDestSearchNew!!.text = resolved
                    activity.destinationSearchText = resolved
                    Preferences.save(activity, Preferences.KEY_DESTINATION_NAME, resolved)
                    Preferences.save(activity, "KEY_LAST_CONFIRMED_DESTINATION_NAME", resolved)
                    activity.whereToState = activity.whereToState.copy(destinationText = resolved)
                    activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText(resolved)
                }
            }
        }

        val currentSourceName = Preferences.get(activity, Preferences.KEY_SOURCE_NAME) ?: ""
        if (AddressUtil.isPlaceHolderLabel(currentSourceName, activity)) {
            logger.d("openFindADriverScreen: source is placeholder '$currentSourceName', retrying geocode")
            AddressUtil.fetchAddress(activity.sourceLatitude, activity.sourceLongitude) { resolved ->
                if (resolved.isNotBlank() && !AddressUtil.isPlaceHolderLabel(resolved, activity)) {
                    Preferences.save(activity, Preferences.KEY_SOURCE_NAME, resolved)
                    activity.whereToState = activity.whereToState.copy(sourceText = resolved)
                    activity.binding!!.includeHomeInitial.editTextSearchInitial.setText(resolved)
                }
            }
        }
        // ------------------------------------

        // ─── Driver lookup caching safety checks ──────────────────────
        val now = System.currentTimeMillis()
        val isCacheFresh = (now - activity.driverLookupState.timestamp) < 15000 // 15s freshness window
        val cacheLat = activity.driverLookupState.pickupLat
        val cacheLng = activity.driverLookupState.pickupLng
        val cacheLocationValid = cacheLat != 0.0 && cacheLng != 0.0
        
        val isSameLocation = !cacheLocationValid || (Math.abs(activity.sourceLatitude - cacheLat) < 0.0001 && 
                             Math.abs(activity.sourceLongitude - cacheLng) < 0.0001)
        
        val canUseCachedMarkers = isCacheFresh && isSameLocation && activity.driverLookupState.driverListCount > 0

        if (!cacheLocationValid && activity.driverLookupState.driverListCount > 0) {
            // DRIVER_LOOKUP_STATE: invalid_cache_location_keep_available_refresh
            android.util.Log.d("DRIVER_LOOKUP_STATE", "invalid_cache_location_keep_available_refresh: count=${activity.driverLookupState.driverListCount}")
        }

        if (!canUseCachedMarkers) {
             // DRIVER_LOOKUP_STATE: cache_missing_or_stale
             android.util.Log.d("DRIVER_LOOKUP_STATE", "cache_missing_or_stale: fresh=$isCacheFresh, sameLoc=$isSameLocation, count=${activity.driverLookupState.driverListCount}")
             // Reset shared state to unknown for current location
             activity.resetDriverLookupState("FIND_DRIVER_OPEN_STALE_CACHE")
        } else {
             // DRIVER_LOOKUP_STATE: cache_used_on_find_driver
             android.util.Log.d("DRIVER_LOOKUP_STATE", "cache_used_on_find_driver: count=${activity.driverLookupState.driverListCount}")
             
             // Immediate UI application for cache
             if (activity.driverLookupState.isDriverAvailable) {
                 // Force regions to reflect cached availability to avoid "Busy" flash
                 for (region in activity.regions.filterNotNull()) {
                     region.busy = false
                     // keep previous ETA if exists, else set to 1 for "available" hint
                     if ((region.nearestDriverEta ?: 0) <= 0) region.nearestDriverEta = 1
                 }
                 activity.refreshVehicleLists()
                 // DRIVER_LOOKUP_STATE: cache_applied_to_find_driver_card_immediately
                 android.util.Log.d("DRIVER_LOOKUP_STATE", "cache_applied_to_find_driver_card_immediately: isAvailable=true")
             }
             // DRIVER_LOOKUP_STATE: silent_refresh_started_keep_cache_state
             android.util.Log.d("DRIVER_LOOKUP_STATE", "silent_refresh_started_keep_cache_state")
        }

        // Optimization: Defer heavy background work to ensure UI appears instantly
        // Using a small delay (100ms) to ensure the entrance animations and layout are fully done.
        // NOTE: We do NOT gate on relativeFindDriver.visibility here — we just set it visible above,
        // but layout passes or a brief navigation edge-case could cause visibility to momentarily
        // differ. Gating caused a silent skip → blank vehicle list after side-menu navigation.
        // Instead, guard only on the ride-active state (cannot fetch fares mid-ride).
        activity.binding!!.includeFindDriver.relativeFindDriver!!.postDelayed({
            if (!activity.isSingleMapRidePanelActive()) {
                android.util.Log.i("BOOK_AGAIN_PERF", "background_loading_started: ${System.currentTimeMillis()}")
                android.util.Log.i("BOOK_AGAIN_PERF", "region_fare_api_started: ${System.currentTimeMillis()}")
                activity.callApiGetRegionFare()
            } else {
                logger.w("openFindADriverScreen: skipped region fare because active ride panel=${activity.rideStateManager.currentPanel}")
            }

            android.util.Log.i("BOOK_AGAIN_PERF", "polyline_api_started: ${System.currentTimeMillis()}")
            activity.mapHelper.filterPolylineData()
        }, 100)

        // Plot markers immediately for instant visual feedback
        activity.mMap?.let { map ->
            if (activity.destinationLatitude != 0.0 && activity.destinationLongitude != 0.0) {
                // Immediate driver lookup via socket ACK (fallback API will run in parallel)
                initiateImmediateDriverLookup()
                
                // If no cache, plot loading markers immediately
                if (!canUseCachedMarkers) {
                    if (activity.sourceLatitude != 0.0 && activity.sourceLongitude != 0.0) {
                        val markerA = AddCustomerHelper().addCustomerPointA(map, LatLng(activity.sourceLatitude, activity.sourceLongitude), "0", activity.layoutInflater)
                        if (markerA != null) activity.markersCustomers.add(markerA)
                    }
                    if (activity.destinationLatitude != 0.0 && activity.destinationLongitude != 0.0) {
                        val markerB = AddCustomerHelper().addCustomerPointB(activity, map, LatLng(activity.destinationLatitude, activity.destinationLongitude), "", activity.layoutInflater)
                        if (markerB != null) activity.markersCustomers.add(markerB)
                        android.util.Log.i("BOOK_AGAIN_PERF", "loading_markers_plotted: ${System.currentTimeMillis()}")
                    }
                } else {
                    activity.refreshDriverMarkers(source)
                    android.util.Log.i("BOOK_AGAIN_PERF", "cached_markers_plotted: ${System.currentTimeMillis()}")
                    // DRIVER_LOOKUP_STATE: cache_applied_to_find_driver_marker_immediately
                    android.util.Log.d("DRIVER_LOOKUP_STATE", "cache_applied_to_find_driver_marker_immediately")
                }

                // Trigger immediate camera update to show the markers
                activity.mapHelper.updateFindDriverCameraBounds("InitialMarkersPlot", isImmediate = true)
            }
        }

        activity.updateHamburgerVisibilityForCurrentScreen()
        HomeActivity.behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
    }

    private fun initiateImmediateDriverLookup() {
        val coords = activity.getValidPickupCoordinates()
        if (coords == null) {
            android.util.Log.d("DRIVER_LOOKUP_STATE", "driver_lookup_blocked_invalid_pickup: lat=${activity.sourceLatitude}, lng=${activity.sourceLongitude}")
            if (activity.driverLookupState.driverListCount > 0 || activity.driverLookupState.isDriverAvailable) {
                android.util.Log.d("DRIVER_LOOKUP_STATE", "keep_available_until_valid_pickup")
            } else {
                android.util.Log.d("DRIVER_LOOKUP_STATE", "show_checking_until_valid_pickup")
            }
            return
        }

        val socketManager = com.inride.client.core.util.MyApplication.getInstance().getSocketRequestManager()
        if (socketManager == null || !socketManager.isSocketConnected()) {
            return
        }
        val jsonParams = org.json.JSONObject()
        jsonParams.put("latitude", coords.first.toString())
        jsonParams.put("longitude", coords.second.toString())
        jsonParams.put(com.inride.client.core.network.retrofit.Constants.KEY_DEVICE_TYPE, "1")
        jsonParams.put(com.inride.client.core.network.retrofit.Constants.KEY_APP_VERSION, com.inride.client.core.util.MyApplication.getInstance().appVersionName())
        jsonParams.put(com.inride.client.core.network.retrofit.Constants.KEY_OPERATOR_TOKEN, com.inride.client.core.util.MyApplication.getInstance().getString(com.inride.client.R.string.operator_token))
        jsonParams.put(com.inride.client.core.network.retrofit.Constants.KEY_LOCALE, Preferences.get(com.inride.client.core.util.MyApplication.getInstance(), Preferences.KEY_LANGUAGE))
        jsonParams.put(com.inride.client.core.network.retrofit.Constants.KEY_LOGIN_TYPE, "0")
        jsonParams.put("user_id", Preferences.get(com.inride.client.core.util.MyApplication.getInstance(), Preferences.KEY_USER_ID))
        if (!jsonParams.has(com.inride.client.core.network.retrofit.Constants.KEY_CLIENT_ID)) {
            jsonParams.put(com.inride.client.core.network.retrofit.Constants.KEY_CLIENT_ID, Preferences.get(com.inride.client.core.util.MyApplication.getInstance(), com.inride.client.core.network.retrofit.Constants.KEY_CLIENT_ID))
        }
        android.util.Log.i(TAG, "driver_lookup SOCKET immediate request: ${jsonParams}")
        socketManager.emitWithAck(com.inride.client.core.network.socket.SocketConstant.CHANNEL_DRIVER_LOOKUP, jsonParams) { response ->
            android.util.Log.i(TAG, "driver_lookup SOCKET immediate raw response: ${response}")
            try {
                activity.homeViewModel?.processSocketDriverLookupResponse(response as org.json.JSONObject)
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Socket driver_lookup immediate parse error", e)
            }
        }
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
                
                android.util.Log.d("DriverHelper", "RIDE_REALLOCATION_LOG: Reallocation active (flag=105, sessionStarted=$sessionStarted, rebookedAfterCancel=1) with engagementId=$engagementId")
                activity.handleDriverCancelledRide(
                    message = "Looking for driver...",
                    engagementId = engagementId,
                    source = "DRIVER_HELPER",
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

                android.util.Log.d("DriverHelper", "RIDE_REALLOCATION_LOG: Reallocation timeout (flag=402, rebookedAfterCancel=1) with engagementId=$engagementId")
                activity.handleDriverCancelledRide(
                    message = "Timeout",
                    engagementId = engagementId,
                    source = "DRIVER_HELPER",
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
                    val isReallocating = activity.arrivingViewModel.uiState.value.isReallocating
                    val oldEngagementId = activity.arrivingViewModel.uiState.value.engagementId
                    val newEngagementId = lastEngagementInfo.engagementId?.toString()
                    val isNewEngagement = newEngagementId != null && newEngagementId != oldEngagementId && newEngagementId.isNotBlank() && newEngagementId != "null"
                    val driverAvailable = lastEngagementInfo.driverId != null && lastEngagementInfo.driverId != 0
                    
                    if (isReallocating && !isNewEngagement && !driverAvailable) {
                        android.util.Log.d("DriverHelper", "Reallocating active, ignoring old status reconnect for engagementId=$newEngagementId")
                        return
                    }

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
