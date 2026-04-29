package com.inride.client.presentation.home.helper

import android.Manifest.permission
import android.content.Context
import android.content.pm.PackageManager
import android.view.View
import androidx.core.app.ActivityCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.Polyline
import com.inride.client.core.common.Preferences
import com.inride.client.databinding.ActivityHomeBinding
import kotlin.text.toDouble

class WhereToHelper {

    fun whereToInitialScreen(
        activity: com.inride.client.presentation.home.HomeActivity,
        fromDriver: Boolean,
        appliedPromo: Int,
        binding: ActivityHomeBinding?,
        pathToDropLocationPolyline: Polyline?,
        mMap: GoogleMap?,
        markersCustomers: ArrayList<Marker>,
        mContext: Context,
        currentLatitude: Double,
        currentLongitude: Double,
        cameraAnimDurationMs: Int = 800,
        showToolbar: Boolean = true
    ) {

        var fromDriverLocal = false
        var appliedPromoLocal = 0
        binding!!.includeHomeInitial.whereToLayout!!.setVisibility(View.VISIBLE)
        activity.showComposeWhereToSheet(true)
        if (showToolbar) {
            binding!!.rrBlurToolbar?.visibility = View.VISIBLE
            binding!!.menuImgView?.visibility = View.VISIBLE
            binding!!.txtMainHeading?.visibility = View.VISIBLE
        }
        binding!!.includeFindDriver.relativeFindDriver!!.visibility = View.GONE

        if (pathToDropLocationPolyline != null) {
            pathToDropLocationPolyline!!.remove()
        }
        MarkerHelper(). clearCustomerMarkers(markersCustomers)
        android.util.Log.d("MapClear", "MapClear: WhereToHelper line 44 currentPanel=${activity.rideStateManager.currentPanel} caller=${Thread.currentThread().stackTrace[3].methodName}")
        if (activity.isSingleMapRidePanelActive()) {
            android.util.Log.d("MapClear", "MapClear: WhereToHelper skipped mMap.clear() because ride is active")
        } else {
            mMap!!.clear()
            activity.activeRideMapHelper.resetMarkerReferences()
        }

        if (ActivityCompat.checkSelfPermission(
                mContext,
                permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                mContext,
                permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (!activity.isSingleMapRidePanelActive()) {
            mMap!!.isMyLocationEnabled = true
        } else {
            mMap!!.isMyLocationEnabled = false
        }

        var latToUse = currentLatitude
        var lngToUse = currentLongitude
        val prefLatStr = Preferences.get(mContext, Preferences.KEY_LATITUDE)
        val prefLngStr = Preferences.get(mContext, Preferences.KEY_LONGITUDE)
        
        if (!prefLatStr.isNullOrEmpty() && prefLatStr != "0.0" && prefLatStr != "0") {
            latToUse = prefLatStr.toDoubleOrNull() ?: currentLatitude
            lngToUse = prefLngStr.toDoubleOrNull() ?: currentLongitude
        }
        
        // Final safety: if still 0.0, don't move camera to Atlantic Ocean
        if (latToUse == 0.0 || lngToUse == 0.0) {
            return
        }
        
        val currentLocation = LatLng(latToUse, lngToUse)
        if (cameraAnimDurationMs > 0) {
            mMap!!.moveCamera(CameraUpdateFactory.newLatLng(currentLocation))
            mMap!!.animateCamera(
                CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f),
                cameraAnimDurationMs,
                null
            )
        } else {
            mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f))
        }
    }
}
