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
        fromDriver: Boolean,
        appliedPromo: Int,
        binding: ActivityHomeBinding?,
        pathToDropLocationPolyline: Polyline?,
        mMap: GoogleMap?,
        markersCustomers: ArrayList<Marker>,
        mContext: Context,
        currentLatitude: Double,
        currentLongitude: Double,
        cameraAnimDurationMs: Int = 800
    ) {

        var fromDriverLocal = false
        var appliedPromoLocal = 0
        binding!!.includeHomeInitial.whereToLayout!!.setVisibility(View.VISIBLE)
        binding!!.rrBlurToolbar?.visibility = View.VISIBLE
        binding!!.menuImgView?.visibility = View.VISIBLE
        binding!!.txtMainHeading?.visibility = View.VISIBLE
        binding!!.includeFindDriver.relativeFindDriver!!.visibility = View.GONE

        if (pathToDropLocationPolyline != null) {
            pathToDropLocationPolyline!!.remove()
        }
        MarkerHelper(). clearCustomerMarkers(markersCustomers)
        mMap!!.clear()

        if (ActivityCompat.checkSelfPermission(
                mContext,
                permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                mContext,
                permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        mMap!!.isMyLocationEnabled = true

        var latToUse = currentLatitude
        var lngToUse = currentLongitude
        if (Preferences.get(mContext, Preferences.KEY_LATITUDE) != "") {
            latToUse = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
            lngToUse = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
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
            // Instant transition for back/edit flows to avoid visible lag/flicker.
            mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f))
        }

        /*new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (pathToDropLocationPolyline != null) {
                    pathToDropLocationPolyline.remove();
                }
                mMap.clear();
                clearCustomerMarkers();
                mMap.setMyLocationEnabled(true);

                if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
                    currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
                    currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
                }
                LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
                mMap.moveCamera(CameraUpdateFactory.newLatLng(currentLocation));
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 14.0f), 800, null);
            }
        },800);*/
    }
}
