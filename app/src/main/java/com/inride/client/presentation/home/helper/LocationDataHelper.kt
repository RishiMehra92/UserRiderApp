package com.inride.client.presentation.home.helper

import android.location.Location
import android.util.Log
import com.google.android.gms.maps.model.LatLng
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivityNew

class LocationDataHelper(private val activity: HomeActivityNew) {

    fun onLocationChanged(location: Location) {
        Log.e("--", "lll" + location.latitude)
        if (location != null) {
            Preferences.save(activity, Preferences.KEY_LATITUDE, location.latitude.toString())
            Preferences.save(activity, Preferences.KEY_LONGITUDE, location.longitude.toString())
            activity.filterReverseGeoCodeData(false, false)

            if (Preferences.get(activity.mContext, Preferences.KEY_LATITUDE) != "") {
                activity.currentLatitude = Preferences.get(activity.mContext, Preferences.KEY_LATITUDE).toDouble()
                activity.currentLongitude = Preferences.get(activity.mContext, Preferences.KEY_LONGITUDE).toDouble()
            }
            LatLng(activity.currentLatitude, activity.currentLongitude)

            MarkerHelper().clearCurrentLocationMarker(activity.markersCurrentLocation)
        }
    }

    fun callGetCityApiOnSetOnMap(selectedLat: Double, selectLong: Double) {
        activity.selectedLatSetOnMap = selectedLat
        activity.selectedLongSetOnMap = selectLong
        activity.filterReverseGeoCodeData(false, true)
    }
}
