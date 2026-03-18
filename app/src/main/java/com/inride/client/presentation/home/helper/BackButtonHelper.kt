package com.inride.client.presentation.home.helper

import android.os.Handler
import android.util.Log
import android.view.View
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.TopSheetBehavior
import com.inride.client.presentation.home.HomeActivityNew

class BackButtonHelper(private val activity: HomeActivityNew) {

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
            HomeActivityNew.behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
            Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LAT, activity.currentLatitude.toString() + "")
            Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LONG, activity.currentLongitude.toString() + "")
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

            if (activity.binding!!.includePlacePicker.llPlacePickerMain.visibility == View.VISIBLE
                || activity.isComposePlacePickerVisible()) {
                activity.binding!!.includeMapIcon.imgCurrentLocation.visibility = View.GONE
                activity.binding!!.includeMapIcon.googleLogo.visibility = View.GONE
                val padding = (activity.screenHeight / 100.0f).toInt() * 40
                activity.mMap!!.setPadding(0, 0, 0, padding)
            } else {
                activity.binding!!.includeMapIcon.imgCurrentLocation.visibility = View.VISIBLE
                activity.binding!!.includeMapIcon.googleLogo.visibility = View.VISIBLE
            }

            Log.e("editTextSearchDestInitial3 KeyboardFocus", "clear")
            if (HomeActivityNew.behaviorInitial!!.getState() == BottomSheetBehavior.STATE_EXPANDED || activity.topBehaviour!!.getState() == TopSheetBehavior.STATE_EXPANDED) {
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
            e.printStackTrace()
        }
    }
}
