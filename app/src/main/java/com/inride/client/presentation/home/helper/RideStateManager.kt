package com.inride.client.presentation.home.helper

import android.view.View
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.presentation.home.HomeActivity

enum class HomeRidePanel {
    IDLE,           // WhereTo card shown, map shows nearby drivers
    FIND_DRIVER,    // Vehicle listing + confirm button
    SEARCHING,      // Looking for driver (spinner/progress)
    ARRIVING,       // Driver accepted, heading to pickup
    ARRIVED,        // Driver at pickup location
    STARTED,        // Ride in progress to destination
    ENDED,          // Ride finished, navigate to rating
    CANCELLED       // Ride cancelled, reset to IDLE
}

/**
 * Manages the transition between different ride states (panels) on the HomeActivity single map.
 * Replaces the old navigation between HomeActivity and ArrvingDriverActivity.
 */
class RideStateManager(private val activity: HomeActivity) {
    
    var currentPanel: HomeRidePanel = HomeRidePanel.IDLE
        private set

    fun setPanel(panel: HomeRidePanel, force: Boolean = false) {
        if (currentPanel == panel && panel != HomeRidePanel.FIND_DRIVER) {
            android.util.Log.d("JOURNEY_LOG: RideStateManager", "setPanel: already in state $panel, skipping")
            return
        }

        android.util.Log.d("JOURNEY_LOG: RideStateManager", "setPanel: Transitioning from $currentPanel to $panel (force=$force)")

        if (panel == HomeRidePanel.FIND_DRIVER && isRideActive() && !force) {
            android.util.Log.w("JOURNEY_LOG: RideStateManager", "setPanel: REJECTED - cannot switch to FIND_DRIVER while ride is active (current=$currentPanel)")
            return
        }
        currentPanel = panel
        activity.updateStoryIconPadding(panel)

        when (panel) {
            HomeRidePanel.IDLE -> {
                activity.arrivingViewModel.stopCallbackTimer()
                // Show WhereTo panel
                activity.binding?.txtMainHeading?.visibility = View.VISIBLE
                activity.binding?.includeHomeInitial?.whereToLayout?.visibility = View.VISIBLE
                activity.binding?.includeFindDriver?.relativeFindDriver?.visibility = View.GONE
                activity.binding?.composeRidePanel?.visibility = View.GONE
                
                // Comprehensive map cleanup for Home screen
                activity.clearHomeMapMarkers()
                
                activity.mMap?.isMyLocationEnabled = true
                activity.showCurrentLocationAndCenter()
                activity.updateNativeRecenterVisibility(true)
                
                // UI_FIX: Restore Home UI elements (toolbar, hamburger, etc.)
                activity.showHomeUiAfterFindDriver()
            }

            HomeRidePanel.FIND_DRIVER -> {
                activity.arrivingViewModel.stopCallbackTimer()
                activity.binding?.includeHomeInitial?.whereToLayout?.visibility = View.GONE
                activity.binding?.includeHomeInitial?.slidingLayoutInital?.visibility = View.GONE
                activity.binding?.includeFindDriver?.relativeFindDriver?.visibility = View.VISIBLE
                activity.binding?.composeRidePanel?.visibility = View.GONE
                activity.mMap?.isMyLocationEnabled = false
                activity.updateNativeRecenterVisibility(true)
                activity.updateHamburgerVisibilityForCurrentScreen()
            }
            HomeRidePanel.SEARCHING,
            HomeRidePanel.ARRIVING, 
            HomeRidePanel.ARRIVED, 
            HomeRidePanel.STARTED,
            HomeRidePanel.ENDED -> {
                activity.stopDriverLookupPolling()
                activity.clearHomeDriverMarkersOnly()
                MarkerHelper().clearCustomerMarkers(activity.markersCustomers)
                if (activity.pathToDropLocationPolyline != null) {
                    activity.pathToDropLocationPolyline?.remove()
                    activity.pathToDropLocationPolyline = null
                }
                if (activity.mDriverList != null) {
                    for (driver in activity.mDriverList!!) {
                        driver?.marker?.remove()
                    }
                    activity.mDriverList!!.clear()
                }
                activity.binding?.txtMainHeading?.visibility = View.GONE
                activity.binding?.includeHomeInitial?.whereToLayout?.visibility = View.GONE
                activity.binding?.includeHomeInitial?.slidingLayoutInital?.visibility = View.GONE
                activity.setFindDriverPanelVisibility(false)
                activity.binding?.composeRidePanel?.visibility = View.VISIBLE
                activity.binding?.rrBlurToolbar?.visibility = View.GONE
                activity.binding?.menuImgView?.visibility = View.GONE
                activity.mMap?.isMyLocationEnabled = false
                activity.updateNativeRecenterVisibility(false)
                activity.updateHamburgerVisibilityForCurrentScreen()
            }
            HomeRidePanel.CANCELLED -> {
                activity.arrivingViewModel.stopCallbackTimer()
                // Clear active ride map data and return to Find Driver screen (rebooking flow)
                activity.activeRideMapHelper.clearActiveRideMapData()
                activity.openFindADriverScreen("RIDE_CANCEL_SOCKET")
            }
            else -> {}
        }
        activity.updateWhereToCashbackLayout("SCREEN_STATE_CHANGED")
    }

    fun isRideActive(): Boolean {
        return currentPanel == HomeRidePanel.ARRIVING ||
               currentPanel == HomeRidePanel.ARRIVED ||
               currentPanel == HomeRidePanel.STARTED ||
               currentPanel == HomeRidePanel.SEARCHING
    }

    /**
     * Replaces changeScreenAsPerRideStatus from ArrvingDriverActivity
     */
    fun restoreFromEngagement(status: Int?) {
        android.util.Log.d("RideStateManager", "UI_DIAGNOSTIC: restoreFromEngagement called with status=$status")
        val currentStatus = status ?: return
        
        when (currentStatus) {
            EngagementStatus.ACCEPTED.getOrdinal(), EngagementStatus.RIDE_ON_RIDE.getOrdinal() -> {
                android.util.Log.d("UPDATED_FARE_PUSH", "navigating_to_arriving")
                setPanel(HomeRidePanel.ARRIVING)
                activity.arrivingViewModel.loadRideState()
            }
            EngagementStatus.ARRIVED.getOrdinal() -> {
                android.util.Log.d("UPDATED_FARE_PUSH", "navigating_to_arrived")
                setPanel(HomeRidePanel.ARRIVED)
                activity.arrivingViewModel.loadRideState()
            }
            EngagementStatus.STARTED.getOrdinal() -> {
                android.util.Log.d("UPDATED_FARE_PUSH", "navigating_to_driving_to_destination")
                setPanel(HomeRidePanel.STARTED)
                activity.arrivingViewModel.loadRideState()
            }
            else -> {
                setPanel(HomeRidePanel.IDLE)
            }
        }
        
        if (isRideActive()) {
            val pendingFare = com.inride.client.core.common.Preferences.getAsString(activity, "PENDING_FARE_UPDATE_AMOUNT")
            if (pendingFare.isNotEmpty()) {
                val pendingCurrency = com.inride.client.core.common.Preferences.getAsString(activity, "PENDING_FARE_UPDATE_CURRENCY").ifEmpty { "SAR" }
                android.util.Log.d("UPDATED_FARE_PUSH", "pending_popup_shown_after_active_ride")
                activity.runOnUiThread {
                    activity.showFareUpdatePremiumDialog(pendingCurrency, pendingFare)
                }
            } else {
                android.util.Log.d("UPDATED_FARE_PUSH", "pending_popup_still_queued_reason=empty_or_none")
            }
        }
    }
}
