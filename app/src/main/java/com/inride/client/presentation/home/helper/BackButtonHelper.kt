package com.inride.client.presentation.home.helper

import android.os.Handler
import com.inride.client.core.util.AppLogger
import android.view.View
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.TopSheetBehavior
import com.inride.client.presentation.home.HomeActivity

class BackButtonHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<BackButtonHelper>()

    fun handleBackPressedWithResult(): Boolean {
        if (activity.isOfferFareShow) {
            if (activity.bottomSheetDialog != null) {
                activity.bottomSheetDialog!!.dismiss()
            }
            activity.isOfferFareShow = false
        }
        if (activity.binding!!.includeFindDriver.relativeFindDriver.visibility == View.VISIBLE) {
            if (activity.behaviorConfirm != null && activity.behaviorConfirm!!.state == BottomSheetBehavior.STATE_EXPANDED) {
                activity.behaviorConfirm!!.state = BottomSheetBehavior.STATE_COLLAPSED
                return false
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
                activity.currentLongitude
            )
            activity.pathToDropLocationPolyline = null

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
            val isSourceCustomForCoords = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_IS_CUSTOM) == "true"
            if (isSourceCustomForCoords && savedSourceLat.isNotEmpty() && savedSourceLat != "0.0") {
                activity.sourceLatitude = savedSourceLat.toDoubleOrNull() ?: activity.currentLatitude
                activity.sourceLongitude = savedSourceLng.toDoubleOrNull() ?: activity.currentLongitude
            } else {
                // "Current Location" — always reset to GPS and wipe stale prefs
                activity.sourceLatitude = activity.currentLatitude
                activity.sourceLongitude = activity.currentLongitude
                Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LAT, activity.currentLatitude.toString())
                Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LONG, activity.currentLongitude.toString())
                Preferences.save(activity.mContext, Preferences.KEY_SOURCE_NAME, activity.mContext.getString(com.inride.client.R.string.current_location))
            }

            // Sync Compose state — keep destination from Preferences
            val savedSourceName = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_NAME) ?: ""
            val savedDestName = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME) ?: ""
            val isSourceCustom = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_IS_CUSTOM) == "true"
            val sourceText = if (isSourceCustom && savedSourceName.isNotEmpty()
                && savedSourceName != activity.mContext.getString(com.inride.client.R.string.current_location))
                savedSourceName
                else activity.mContext.getString(com.inride.client.R.string.current_location)
            activity.whereToState = activity.whereToState.copy(
                sourceText = sourceText,
                destinationText = savedDestName,
                isSearching = false,
                sourceSearchResults = emptyList(),
                destinationSearchResults = emptyList(),
                showCurrentLocation = false
            )

            // Restore tab data and sync Compose UI
            TabHelper(activity).updateTabAddress()
            activity.refreshWhereToTabs()

            // Collapse the sheet to show initial "Where To?" bar
            HomeActivity.behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)

            // Post a delayed re-render — needed because whereToLayout just went from
            // GONE→VISIBLE and ComposeView may need an extra layout pass to render properly
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                activity.refreshWhereToTabs()
                activity.forceComposeReLayout()
            }, 150)

            activity.filterReverseGeoCodeData(false, false)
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
            }, 100)
        } catch (e: Exception) {
            logger.e("Error during backFromSearchToInitial", e)
        }
    }
}
