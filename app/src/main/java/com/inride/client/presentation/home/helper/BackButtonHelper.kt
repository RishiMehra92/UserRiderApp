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
import com.inride.client.presentation.home.helper.MarkerHelper

class BackButtonHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<BackButtonHelper>()

    // Use a simple timestamp debounce to prevent rapid double-tap from leaking
    // super.onBackPressed() on the DrawerLayout — which opens the side menu.
    private var lastBackPressMs = 0L
    private val BACK_DEBOUNCE_MS = 1000L

    fun handleBackPressedWithResult(): Boolean {
        logger.i("BackButton: handleBackPressedWithResult - relativeFindDriver=${activity.binding?.includeFindDriver?.relativeFindDriver?.visibility}, openFindDriverFrom='${activity.openFindDriverFrom}'")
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
        logger.i("BackButton: Entry - relativeFindDriver.visibility=${activity.binding?.includeFindDriver?.relativeFindDriver?.visibility}, HomeRidePanel=${activity.rideStateManager.currentPanel}")
        if (activity.binding!!.includeFindDriver.relativeFindDriver.visibility == View.VISIBLE) {

            logger.i("BackButton: handleBackPressed - FindDriver panel is VISIBLE. openFindDriverFrom='${activity.openFindDriverFrom}'")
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
            
            // Check if we should return to the EXPANDED search panel (Search flows or Ride Cancel)
            val isFromSearch = activity.openFindDriverFrom.startsWith("COMPOSE_") || 
                              activity.openFindDriverFrom == "KEYBOARD_DONE" ||
                              activity.openFindDriverFrom == "EDIT_DONE" ||
                              activity.openFindDriverFrom == "LONG_DISTANCE" ||
                              activity.openFindDriverFrom.startsWith("OPEN_PLACE_")
            val isRideCancel = !activity.isRideCancelByUser.isNullOrEmpty()
            val isBookAgain = activity.openFindDriverFrom == "BOOK_AGAIN"


            logger.i("BackButton: handleBackPressed (FIND_DRIVER) - openFindDriverFrom='${activity.openFindDriverFrom}', isFromSearch=$isFromSearch, isRideCancel=$isRideCancel")

            if (isFromSearch || isRideCancel || isBookAgain) {
                logger.i("BackButton: Triggering search-flow restoration (Expanded WhereTo)")
                
                if (isBookAgain) {

                }

                // For Ride Cancel, we need some extra logging and state sync
                if (isRideCancel) {
                    logger.w("RideCancelRestore: back arrow clicked. source='${activity.whereToState.sourceText}', dest='${activity.destinationSearchText}'")
                    activity.isRideCancelByUser = ""
                    activity.intent?.removeExtra("RideCancel")
                    activity.intent?.removeExtra("RideCancelSource")
                }

                activity.isBackFromVehicleListing = true
                activity.currentEditFocus = true
                
                // Clear map overlays immediately upon returning to search panel
                activity.clearHomeMapMarkers()
                
                // Ensure container visibility before expansion
                activity.binding?.includeHomeInitial?.whereToLayout?.visibility = android.view.View.VISIBLE
                activity.binding?.includeFindDriver?.relativeFindDriver?.visibility = android.view.View.GONE
                activity.showComposeWhereToSheet(true)
                
                // Expansion hydrates fields from Preferences automatically
                activity.openWhereToBotoomSheet(focusDestination = true)
                
                // Transition to IDLE AFTER expansion starts so state flags are correctly read
                activity.rideStateManager.setPanel(HomeRidePanel.IDLE)
                
                activity.forceComposeReLayout()
                return false
            }

            // Otherwise return to the COLLAPSED initial screen (Generic home)
            logger.i("BackButton: Returning to collapsed Home (Legacy flow)")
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
            
            // Transition to IDLE so refresh cycle stops adding pins
            activity.rideStateManager.setPanel(HomeRidePanel.IDLE)
            
            // Sync Compose state — ensure isBackFromVehicleListing is true for BottomSheetHelper
            activity.isBackFromVehicleListing = true

            // Restore tab data and sync Compose UI
            TabHelper(activity).updateTabAddress()
            activity.refreshWhereToTabs()

            // Collapse the sheet to show initial "Where To?" bar
            HomeActivity.behaviorInitial?.isHideable = false
            HomeActivity.behaviorInitial?.setState(BottomSheetBehavior.STATE_COLLAPSED)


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
                activity.showHamburgerAfterComposeRender()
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
            // The Compose WhereToCard uses BasicTextField which does NOT transfer focus to
            // the XML EditTexts above. When the sheet is EXPANDED (Set Destination screen),
            // neither XML field reports hasFocus() = true, so we fall here.
            // Without this guard, super.onBackPressed() fires and finishes the activity
            // (returning the user to the session/login screen instead of Home).
            if (HomeActivity.behaviorInitial?.state == BottomSheetBehavior.STATE_EXPANDED) {
                logger.d("BackButton: Compose sheet is EXPANDED with no XML focus — collapsing to Home")
                Utils.hideKeyboard(activity)
                backFromSearchToInitial()
                return false
            }
            return true
        }
    }

    fun backFromSearchToInitial() {
        try {
            // Clear route polyline and customer/ETA markers so the home map is clean
            activity.rideStateManager.setPanel(HomeRidePanel.IDLE)
            MarkerHelper().clearCustomerMarkers(activity.markersCustomers)
            activity.pathToDropLocationPolyline?.remove()
            activity.pathToDropLocationPolyline = null

            activity.setUpTopAndBottomBehaviourPeekHght()
            activity.suppressDrawerOpenFor(2500)
            Handler(android.os.Looper.getMainLooper()).postDelayed({
                activity.binding!!.includeHomeInitial.llSearchView.visibility = View.GONE
                activity.binding!!.includeHomeInitial.linearRecentView.visibility = View.GONE
                // Hardware back from "Where to" should return map focus to current location.
                activity.showCurrentLocationAndCenter()
                activity.binding!!.rrBlurToolbar?.visibility = View.VISIBLE
                activity.updateHamburgerVisibilityForCurrentScreen()
                
                // Reset edit flow flag when returning to Home
                activity.isEditRouteFlow = false
            }, 100)
        } catch (e: Exception) {
            logger.e("Error during backFromSearchToInitial", e)
        }
    }
}
