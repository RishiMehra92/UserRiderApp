package com.inride.client.presentation.home.helper

import android.os.Handler
import android.os.Looper
import android.view.View
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.util.AddressUtil
import com.inride.client.core.util.AppLogger
import com.inride.client.core.util.Utils
import com.inride.client.core.common.TopSheetBehavior
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.home.helper.HomeRidePanel

class BackButtonHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<BackButtonHelper>()

    // Use a simple timestamp debounce to prevent rapid double-tap from leaking
    // super.onBackPressed() on the DrawerLayout — which opens the side menu.
    private var lastBackPressMs = 0L
    private val BACK_DEBOUNCE_MS = 1000L

    fun handleBackPressedWithResult(): Boolean {
        val now = android.os.SystemClock.elapsedRealtime()
        
        if (now - lastBackPressMs < BACK_DEBOUNCE_MS) {
            logger.d("BackButton: double-tap ignored (${now - lastBackPressMs}ms since last press)")
            return false // consume silently — no-op
        }
        lastBackPressMs = now
        
        // Restrict back press during an active ride (Requirement: "restrict back until ride end")
        if (activity.isSingleMapRidePanelActive()) {
            logger.d("BackButton restricted: ride is active")
            return false // Consume the back press, do nothing
        }

        // Highest-priority back behavior: if Set On Map (Compose place picker) is open,
        // close it and restore the previous screen instead of finishing the activity.
        if (activity.isComposePlacePickerVisible()) {
            activity.handlePlacePickerBackPress()
            return false
        }

        if (activity.isOfferFareShow) {
            if (activity.bottomSheetDialog != null) {
                activity.bottomSheetDialog!!.dismiss()
            }
            activity.isOfferFareShow = false
        }
        if (activity.binding!!.includeFindDriver.relativeFindDriver.visibility == View.VISIBLE) {
            // Silently collapse the confirm/fare sheet if expanded — don't stop here.
            // Previously this returned false and forced the user to tap a second time.
            // Now we collapse it instantly and fall through so a single back tap always
            // lands directly on the home screen (no intermediate state visible).
            if (activity.behaviorConfirm != null && activity.behaviorConfirm!!.state == BottomSheetBehavior.STATE_EXPANDED) {
                activity.behaviorConfirm!!.state = BottomSheetBehavior.STATE_COLLAPSED
            }

            activity.isFromDriver = false
            // Stop driver polling & marker watcher so they don't redraw polyline
            activity.cancelFindDriverETATime()
            activity.appliedPromo = 0 // Reset applied promo code
            activity.binding!!.includeFindDriver.tvEnterCode.text = activity.mContext.getString(com.inride.client.R.string.enter_code)
            
            if (activity.mDriverList != null && activity.mDriverList!!.size > 0) {
                for (driver in activity.mDriverList!!) {
                    driver?.marker?.remove()
                }
                activity.mDriverList!!.clear()
            }

            // Suppress the hamburger tap for 600ms so a second tap that lands on the
            // freshly-revealed hamburger icon (same screen position as the back arrow)
            // does not open the side drawer.
            activity.suppressHamburgerTapFor(600)

            activity.noRegionDriverHelper.dismiss()
            
            // Otherwise return to the collapsed initial screen
            WhereToHelper().whereToInitialScreen(
                activity,
                activity.fromDriver,
                activity.appliedPromo,
                activity.binding,
                activity.pathToDropLocationPolyline,
                activity.mMap,
                activity.markersCustomers,
                activity.mContext,
                activity.currentLatitude,
                activity.currentLongitude,
                cameraAnimDurationMs = 0,
                showToolbar = false
            )
            activity.pathToDropLocationPolyline = null

            // Ride-cancel rebooking flow: return to the expanded Where-To screen
            // so the user can edit their source/destination before re-requesting.
            if (!activity.isRideCancelByUser.isNullOrEmpty()) {
                logger.w(
                    "RideCancelRestore: back arrow clicked on FindDriver screen. " +
                        "source='${activity.whereToState.sourceText}', " +
                        "destSearchText='${activity.destinationSearchText}', " +
                        "whereToDestText='${activity.whereToState.destinationText}'"
                )
                // Set this to true so BottomSheetHelper restores the destination name from preferences
                activity.isBackFromVehicleListing = true
                activity.currentEditFocus = true
                activity.searchHelper.resetState()

                // Populate Where-To state with recovered coordinates/names immediately
                // destinationSearchText was populated in DriverHelper.openFindADriverScreen
                activity.whereToState = activity.whereToState.copy(
                    sourceText = activity.whereToState.sourceText,
                    destinationText = activity.destinationSearchText,
                    isSearching = false,
                    sourceSearchResults = emptyList(),
                    destinationSearchResults = emptyList(),
                    sourceHasTyped = false,
                    destinationHasTyped = false,
                    isStartSearchActive = false,
                    isDestinationSearchActive = false,
                    isStartSearchInProgress = false,
                    isDestinationSearchInProgress = false,
                    showCurrentLocation = false
                )

                // Expand the sheet to show the addresses as requested
                activity.binding?.includeHomeInitial?.whereToLayout?.visibility = android.view.View.VISIBLE
                activity.showComposeWhereToSheet(true)
                HomeActivity.behaviorInitial?.setState(com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED)

                activity.isRideCancelByUser = ""
                activity.intent?.removeExtra("RideCancel")
                activity.intent?.removeExtra("RideCancelSource")
                android.util.Log.i("RideCancelRestore", "Back arrow clicked (FindDriver): Returning to expanded WhereTo for rebooking. source='${activity.whereToState.sourceText}', dest='${activity.destinationSearchText}'")
                return false
            }

            // whereToInitialScreen() shows the toolbar for all callers.
            // On the vehicle-list back path we suppress it immediately and
            // reveal it only after Compose has finished its first draw cycle,
            // so the hamburger and WhereTO card appear together (no flash).
            activity.suppressDrawerOpenFor(2500)
            activity.binding!!.rrBlurToolbar?.visibility = android.view.View.GONE
            activity.binding!!.menuImgView?.visibility = android.view.View.GONE
            activity.binding!!.txtMainHeading?.visibility = android.view.View.GONE

            // Reveal the hamburger icon after the transition is settled (Bug fix for missing icon)
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                activity.updateHamburgerVisibilityForCurrentScreen()
            }, 1500)

            // Keep the selected destination — don't clear it.
            // When user later expands the sheet, STATE_EXPANDED will see the flag
            // and preserve destination instead of clearing it.
            activity.isBackFromVehicleListing = true

            // Restore destination lat/lng from Preferences so handleWhereToItemClick()
            // knows destination is already set when user edits source field
            val savedDestLat = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_LAT) ?: "0.0"
            val savedDestLng = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_LONG) ?: "0.0"
            activity.destinationLatitude = savedDestLat.toDoubleOrNull() ?: 0.0
            activity.destinationLongitude = savedDestLng.toDoubleOrNull() ?: 0.0

            // Restore source coordinates — must mirror the source text decision:
            // Only use saved coordinates when the user explicitly set a custom pickup.
            // When showing "Current Location", always use fresh GPS to avoid stale
            // coordinates from a previous booking in a different city/country.
            val savedSourceLat = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_LAT) ?: ""
            val savedSourceLng = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_LONG) ?: ""
            val isSourceCustomForCoords = activity.isPickupProtectedFromGpsOverwrite()
            if (isSourceCustomForCoords && savedSourceLat.isNotEmpty() && savedSourceLat != "0.0") {
                activity.sourceLatitude = savedSourceLat.toDoubleOrNull() ?: activity.currentLatitude
                activity.sourceLongitude = savedSourceLng.toDoubleOrNull() ?: activity.currentLongitude
                android.util.Log.d("RideCancelRestore", "Back (Normal): Restored custom source ($savedSourceLat, $savedSourceLng)")
            } else {
                // "Current Location" — always reset to GPS (if valid) and wipe stale prefs
                if (activity.currentLatitude != 0.0 && activity.currentLongitude != 0.0) {
                    activity.sourceLatitude = activity.currentLatitude
                    activity.sourceLongitude = activity.currentLongitude
                    Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LAT, activity.currentLatitude.toString())
                    Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LONG, activity.currentLongitude.toString())
                    android.util.Log.d("RideCancelRestore", "Back (Normal): Reset source to fresh GPS (${activity.currentLatitude}, ${activity.currentLongitude})")
                } else {
                    android.util.Log.w("RideCancelRestore", "Back (Normal): GPS invalid (0,0), keeping last known source (${activity.sourceLatitude}, ${activity.sourceLongitude})")
                }
                
                val currentResolved = AddressUtil.getCurrentLocationDisplayAddress(
                    activity.mContext,
                    activity.mContext.getString(com.inride.client.R.string.current_location)
                )
                Preferences.save(activity.mContext, Preferences.KEY_SOURCE_NAME, currentResolved)
                activity.updatePickupManualSelection(false)
            }

            // Sync Compose state — keep destination from Preferences
            val savedSourceName = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_NAME) ?: ""
            val lastConfirmedDestination = Preferences.get(activity.mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME") ?: ""
            val savedDestDisplayName = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME_DISPLAY) ?: ""
            val savedDestName = if (lastConfirmedDestination.isNotBlank()) {
                lastConfirmedDestination
            } else if (savedDestDisplayName.isNotBlank()) {
                savedDestDisplayName
            } else {
                Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME) ?: ""
            }
            val isSourceCustom = activity.isPickupProtectedFromGpsOverwrite()
            val sourceText = if (isSourceCustom && savedSourceName.isNotEmpty()
                && savedSourceName != activity.mContext.getString(com.inride.client.R.string.current_location))
                savedSourceName
                else activity.mContext.getString(com.inride.client.R.string.current_location)
            activity.whereToState = activity.whereToState.copy(
                sourceText = sourceText,
                destinationText = savedDestName,
                isSearching = false,
                sourceSearchResults = activity.whereToState.sourceSearchResults,
                destinationSearchResults = activity.whereToState.destinationSearchResults,
                showCurrentLocation = false
            )

            // Restore tab data and sync Compose UI
            TabHelper(activity).updateTabAddress()
            activity.refreshWhereToTabs()

            val isFromSearch = activity.openFindDriverFrom == "COMPOSE_WHERE_TO" || 
                              activity.openFindDriverFrom == "KEYBOARD_DONE"

            if (isFromSearch) {
                // Return to expanded search panel if we came from search or tabs
                activity.isBackFromVehicleListing = true
                
                // Ensure container visibility before expansion
                activity.binding?.includeHomeInitial?.whereToLayout?.visibility = android.view.View.VISIBLE
                activity.binding?.includeFindDriver?.relativeFindDriver?.visibility = android.view.View.GONE
                activity.showComposeWhereToSheet(true)
                
                activity.openWhereToBotoomSheet(focusDestination = true)
                
                // Force a re-layout to ensure Compose catches the visibility change
                activity.forceComposeReLayout()
                return false
            }

            // Collapse the sheet to show initial "Where To?" bar
            HomeActivity.behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)

            // Re-suppress after setState() — the onStateChanged callback may try to show
            // the toolbar. Keep everything hidden until showHamburgerAfterComposeRender().
            activity.binding!!.rrBlurToolbar?.visibility = android.view.View.GONE
            activity.binding!!.menuImgView?.visibility = android.view.View.GONE
            activity.binding!!.txtMainHeading?.visibility = android.view.View.GONE

            // Trigger Compose render. showHamburgerAfterComposeRender() uses a double
            // view.post() chain that fires after 2 frame draws, at which point the
            // WhereTO card is visible. Toolbar + hamburger are revealed at the same time.
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                activity.refreshWhereToTabs()
                activity.forceComposeReLayout()
            }, 500)
            return false
        }

        if (activity.rideStateManager.currentPanel != HomeRidePanel.IDLE) {
            // Hardware back from any active ride panel (Bidding, Active, etc.)
            // resets the UI back to the initial home state.
            activity.rideStateManager.setPanel(HomeRidePanel.IDLE)
            return false
        }

        if (activity.binding!!.includeHomeInitial.editTextSearchDestInitial.hasFocus() || activity.binding!!.includeHomeInitial.editTextSearchInitial.hasFocus()) {
            activity.binding!!.includeHomeInitial.editTextSearchInitial.clearFocus()
            Utils.hideKeyboard(activity)
            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.clearFocus()

            if (activity.isComposePlacePickerVisible()) {
                activity.updateNativeRecenterVisibility(false)
                activity.binding!!.includeMapIcon.googleLogo.visibility = View.GONE
                val padding = (activity.screenHeight / 100.0f).toInt() * 40
                activity.mMap!!.setPadding(0, 0, 0, padding)
            } else {
                activity.updateNativeRecenterVisibility(true)
                activity.binding!!.includeMapIcon.googleLogo.visibility = View.GONE
            }

            logger.e("editTextSearchDestInitial3 KeyboardFocus: clear")
            if (HomeActivity.behaviorInitial!!.getState() == BottomSheetBehavior.STATE_EXPANDED || activity.topBehaviour!!.getState() == TopSheetBehavior.STATE_EXPANDED) {
                backFromSearchToInitial()
                return false
            } else {
                return true
            }
        } else {
            return true
        }
    }

    fun backFromSearchToInitial() {
        try {
            activity.setUpTopAndBottomBehaviourPeekHght()
            activity.suppressDrawerOpenFor(2500)
            Handler(android.os.Looper.getMainLooper()).postDelayed({
                activity.binding!!.includeHomeInitial.llSearchView.visibility = View.GONE
                activity.binding!!.includeHomeInitial.linearRecentView.visibility = View.GONE
                // Hardware back from "Where to" should return map focus to current location.
                activity.showCurrentLocationAndCenter()
                activity.binding!!.rrBlurToolbar?.visibility = View.VISIBLE
                activity.updateHamburgerVisibilityForCurrentScreen()
            }, 100)
        } catch (e: Exception) {
            logger.e("Error during backFromSearchToInitial", e)
        }
    }
}
