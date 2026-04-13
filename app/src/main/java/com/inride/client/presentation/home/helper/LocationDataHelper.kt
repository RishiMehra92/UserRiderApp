package com.inride.client.presentation.home.helper

import android.location.Location
import com.inride.client.core.util.AppLogger
import com.google.android.gms.maps.model.LatLng
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivity

class LocationDataHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<LocationDataHelper>()

    fun onLocationChanged(location: Location) {
        logger.e("lll ${location.latitude}")
        if (location != null) {
            Preferences.save(activity, Preferences.KEY_LATITUDE, location.latitude.toString())
            Preferences.save(activity, Preferences.KEY_LONGITUDE, location.longitude.toString())
            
            // Update HomeActivity variables directly from the fresh location object
            activity.currentLatitude = location.latitude
            activity.currentLongitude = location.longitude
            
            activity.filterReverseGeoCodeData(false, false)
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
