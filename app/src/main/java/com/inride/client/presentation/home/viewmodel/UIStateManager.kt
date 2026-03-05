package com.inride.client.presentation.home.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.app.ActivityCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.inride.client.common.Preferences
import com.inride.client.common.TopSheetBehavior
import com.inride.client.retrofit.ApiResponseFlags

class UIStateManager(private val context: Context) {

    var manageState: ApiResponseFlags = ApiResponseFlags.HOME_INITIAL
    var isFromDriver = false
    var isFromMarkerClick = false
    var currentEditFocus = true
        private set
    var isScheduleON = false
    var screenHeight: Int = 0

    fun setEditFocus(value: Boolean) {
        currentEditFocus = value
    }

    fun whereToInitialScreen(
        mMap: GoogleMap?,
        whereToLayout: CoordinatorLayout?,
        menuImgView: ImageView?,
        txtMainHeading: TextView?,
        relativeFindDriver: RelativeLayout?,
        noRegionDriverInfoLayout: FrameLayout?,
        rrBlurToolbar: RelativeLayout?,
        polylineHelper: MapHelper1,
        markerFactory: MarkerFactory
    ) {
        isFromDriver = false
        whereToLayout?.visibility = View.VISIBLE
        menuImgView?.visibility = View.VISIBLE
        txtMainHeading?.visibility = View.VISIBLE
        relativeFindDriver?.visibility = View.GONE
        noRegionDriverInfoLayout?.visibility = View.GONE
        rrBlurToolbar?.visibility = View.VISIBLE
        polylineHelper.removePolyline()
        markerFactory.clearCustomerMarkers()
        mMap?.clear()
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        mMap?.isMyLocationEnabled = true
        var currentLat = 0.0
        var currentLng = 0.0
        if (Preferences.get(context, Preferences.KEY_LATITUDE).isNotEmpty()) {
            currentLat = Preferences.get(context, Preferences.KEY_LATITUDE).toDouble()
            currentLng = Preferences.get(context, Preferences.KEY_LONGITUDE).toDouble()
        }
        val currentLocation = LatLng(currentLat, currentLng)
        mMap?.moveCamera(CameraUpdateFactory.newLatLng(currentLocation))
        mMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 800, null)
    }

    fun openWhereToBottomSheet(
        behaviorInitial: BottomSheetBehavior<*>?,
        editTextSearchDestInitial: EditText?,
        topBehaviour: TopSheetBehavior<*>?,
        topBarAnimation: ConstraintLayout?,
        noRegionDriverInfoLayout: FrameLayout?
    ) {
        try {
            noRegionDriverInfoLayout?.visibility = View.GONE
            currentEditFocus = false
            behaviorInitial?.state = BottomSheetBehavior.STATE_EXPANDED
            editTextSearchDestInitial?.setText("")
            Handler().post {
                topBehaviour?.setPeekHeight(topBarAnimation?.measuredHeight ?: 0)
                topBarAnimation?.requestLayout()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setupCurrentLocationButton(
        whereToLayout: CoordinatorLayout?,
        imgCurrentLocation: ImageView?,
        googleLogo: ImageView?,
        relPromoCodeView: RelativeLayout?,
        bottomCurrentLocation: Int,
        bottomGoogleLogo: Int
    ) {
        if (whereToLayout?.visibility == View.VISIBLE) {
            val paramsGoogleImage = googleLogo?.layoutParams as? RelativeLayout.LayoutParams
            paramsGoogleImage?.bottomMargin = bottomGoogleLogo
            googleLogo?.layoutParams = paramsGoogleImage
            val params = imgCurrentLocation?.layoutParams as? RelativeLayout.LayoutParams
            params?.bottomMargin = bottomCurrentLocation
            imgCurrentLocation?.layoutParams = params
        } else {
            val marginPect = if (relPromoCodeView?.visibility == View.VISIBLE) {
                (screenHeight / 100.0f).toInt() * 60
            } else {
                (screenHeight / 100.0f).toInt() * 55
            }
            val paramsGoogleImage = googleLogo?.layoutParams as? RelativeLayout.LayoutParams
            paramsGoogleImage?.bottomMargin = marginPect
            googleLogo?.layoutParams = paramsGoogleImage
            val params = imgCurrentLocation?.layoutParams as? RelativeLayout.LayoutParams
            params?.bottomMargin = marginPect
            imgCurrentLocation?.layoutParams = params
        }
    }

    fun backFromSearchToInitial(
        behaviorInitial: BottomSheetBehavior<*>?,
        topBehaviour: TopSheetBehavior<*>?,
        topBarAnimation: ConstraintLayout?
    ) {
        Handler().postDelayed({
            behaviorInitial?.state = BottomSheetBehavior.STATE_COLLAPSED
            topBehaviour?.setPeekHeight(topBarAnimation?.measuredHeight ?: 0)
            topBarAnimation?.requestLayout()
        }, 200)
    }
}