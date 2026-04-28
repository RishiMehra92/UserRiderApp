package com.inride.client.presentation.home.helper

import android.os.Handler
import com.inride.client.core.util.AppLogger
import android.view.View
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.TopSheetBehavior
import com.inride.client.core.util.AddressUtil
import com.inride.client.presentation.home.HomeActivity

class BackButtonHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<BackButtonHelper>()

    // Guard against double-tap on the back button.
    // When the vehicle list is dismissed on the first tap, the view transitions to GONE
    // immediately. A second tap arriving within BACK_DEBOUNCE_MS would no longer see
    // relativeFindDriver as VISIBLE, fall through to the else branch, and end up calling
    // super.onBackPressed() on the DrawerLayout — which opens the side menu.
    private var lastBackPressMs = 0L
    private val BACK_DEBOUNCE_MS = 500L

    fun handleBackPressedWithResult(): Boolean {
        val now = System.currentTimeMillis()
        if (now - lastBackPressMs < BACK_DEBOUNCE_MS) {
            logger.d("BackButton: double-tap ignored (${now - lastBackPressMs}ms since last press)")
            return false // consume silently — no-op
        }
        lastBackPressMs = now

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
            
            // clear promo from regions to avoid showing promo rates
            if (activity.regions != null) {
                for (region in activity.regions) region?.promo_applied = 0
            }
            if (activity.Oldregions != null) {
                for (region in activity.Oldregions) region?.promo_applied = 0
            }
            if (activity.Secondregions != null) {
                for (region in activity.Secondregions) region?.promo_applied = 0
            }
            
            // Re-show promo strip/banner since appliedPromo is reset
            activity.checkPromoAppliedStrip()
            
            MarkerHelper().clearCustomerMarkers(activity.markersCustomers)

            activity.rideTime = ""
            activity.rideDistance = ""
            if (activity.mDriverList != null && activity.mDriverList!!.size > 0) {
                activity.mDriverList!!.clear()
            }

            // Suppress the hamburger tap for 600ms so a second tap that lands on the
            // freshly-revealed hamburger icon (same screen position as the back arrow)
            // does not open the side drawer.
            activity.suppressHamburgerTapFor(600)

            activity.noRegionDriverHelper.dismiss()
            WhereToHelper().whereToInitialScreen(
                activity.fromDriver,
                activity.appliedPromo,
                activity.binding,
                activity.pathToDropLocationPolyline,
                activity.mMap,
                activity.markersCustomers,
                activity.mContext,
                activity.currentLatitude,
                activity.currentLongitude,
                cameraAnimDurationMs = 0
            )
            activity.pathToDropLocationPolyline = null

            // Ride-cancel rebooking flow: skip collapsed intermediate state and
            // return to a clean Where-To collapsed state.
            if (!activity.isRideCancelByUser.isNullOrEmpty()) {
                logger.d(
                    "BackButton RideCancel: clearing stale search/edit state, " +
                        "behaviorInitial=${HomeActivity.behaviorInitial?.state}, " +
                        "behaviorConfirm=${activity.behaviorConfirm?.state}, " +
                        "slideOffset=${activity.whereToState.slideOffset}"
                )
                activity.isBackFromVehicleListing = false
                activity.currentEditFocus = true
                activity.destinationSearchText = ""
                activity.searchHelper.resetState()

                // Preserve destinationText — same route the user just cancelled,
                // so the WhereTO card can show it in the collapsed state.
                activity.whereToState = activity.whereToState.copy(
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
                activity.binding?.includeHomeInitial?.editTextSearchDestInitial?.setText("")

                // Make whereToLayout visible BEFORE collapsing the sheet so the
                // "Where To?" bar appears immediately (Bug 5 fix).
                activity.binding?.includeHomeInitial?.whereToLayout?.visibility = android.view.View.VISIBLE
                HomeActivity.behaviorInitial?.setState(com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_COLLAPSED)

                activity.isRideCancelByUser = ""
                activity.intent?.removeExtra("RideCancel")
                activity.intent?.removeExtra("RideCancelSource")
                logger.d("BackButton RideCancel: destination=WhereToCollapsed (clean)")
                return false
            }

            // whereToInitialScreen() shows the toolbar for all callers.
            // On the vehicle-list back path we suppress it immediately and
            // reveal it only after Compose has finished its first draw cycle,
            // so the hamburger and WhereTO card appear together (no flash).
            activity.binding!!.rrBlurToolbar?.visibility = android.view.View.GONE
            activity.binding!!.menuImgView?.visibility = android.view.View.GONE
            activity.binding!!.txtMainHeading?.visibility = android.view.View.GONE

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
            } else {
                // "Current Location" — always reset to GPS and wipe stale prefs
                activity.sourceLatitude = activity.currentLatitude
                activity.sourceLongitude = activity.currentLongitude
                val currentResolved = AddressUtil.getCurrentLocationDisplayAddress(
                    activity.mContext,
                    activity.mContext.getString(com.inride.client.R.string.current_location)
                )
                Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LAT, activity.currentLatitude.toString())
                Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LONG, activity.currentLongitude.toString())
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
                activity.showCurrentLocationAndCenter()
                activity.showHamburgerAfterComposeRender()
            }, 50)

            // Defer geocode call until after the transition is visually complete so it
            // doesn't compete with the Compose layout pass on the main thread.
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                activity.filterReverseGeoCodeData(false, false)
            }, 200)

            return false
        } else {
            activity.isBackButtonPress = true
            Handler().postDelayed({
                activity.isBackPress = false
                activity.isBackButtonPress = false
            }, 300)
            Utils.hideKeyboard(activity)
            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.clearFocus()

            if (activity.isComposePlacePickerVisible()) {
                activity.binding!!.includeMapIcon.imgCurrentLocation.visibility = View.GONE
                activity.binding!!.includeMapIcon.googleLogo.visibility = View.GONE
                val padding = (activity.screenHeight / 100.0f).toInt() * 40
                activity.mMap!!.setPadding(0, 0, 0, padding)
            } else {
                activity.binding!!.includeMapIcon.imgCurrentLocation.visibility = View.VISIBLE
                activity.binding!!.includeMapIcon.googleLogo.visibility = View.GONE
            }

            logger.e("editTextSearchDestInitial3 KeyboardFocus: clear")
            if (HomeActivity.behaviorInitial!!.getState() == BottomSheetBehavior.STATE_EXPANDED || activity.topBehaviour!!.getState() == TopSheetBehavior.STATE_EXPANDED) {
                backFromSearchToInitial()
                return false
            } else {
                return true
            }
        }
    }

    fun backFromSearchToInitial() {
        try {
            activity.setUpTopAndBottomBehaviourPeekHght()
            Handler().postDelayed({
                activity.binding!!.includeHomeInitial.llSearchView.visibility = View.GONE
                activity.binding!!.includeHomeInitial.linearRecentView.visibility = View.GONE
                // Hardware back from "Where to" should return map focus to current location.
                activity.showCurrentLocationAndCenter()
            }, 100)
        } catch (e: Exception) {
            logger.e("Error during backFromSearchToInitial", e)
        }
    }
}
