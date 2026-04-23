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
            
            // If the user is using "Current Location" (not a custom selection),
            // keep the source coordinates in sync with the live GPS fix.
            val isCustom = Preferences.get(activity, Preferences.KEY_SOURCE_IS_CUSTOM) == "true"
            if (!isCustom) {
                activity.sourceLatitude = location.latitude
                activity.sourceLongitude = location.longitude
                // Also update the source preferences to ensure background APIs see the fresh data
                Preferences.save(activity, Preferences.KEY_SOURCE_LAT, location.latitude.toString())
                Preferences.save(activity, Preferences.KEY_SOURCE_LONG, location.longitude.toString())
            }
            // Stale Address Invalidation: If the user has moved significantly since the last
            // reverse geocode, clear the cached address. This forces AddressUtil to fetch 
            // a fresh address before the next API call (e.g. Booking).
            val lastGeocodeLat = Preferences.get(activity, "LAST_GEOCODE_LAT").toDoubleOrNull() ?: 0.0
            val lastGeocodeLng = Preferences.get(activity, "LAST_GEOCODE_LNG").toDoubleOrNull() ?: 0.0
            val moveDistance = com.inride.client.core.util.HomeUtil.calculateDistance(
                lastGeocodeLat, lastGeocodeLng, location.latitude, location.longitude
            )
            
            if (moveDistance > 0.2) { // 200 meters drift threshold
                logger.d("Location Drift Detected (${moveDistance} km): Invalidating cached address")
                Preferences.save(activity, Preferences.KEY_CURRENT_LOCATION, "")
                // Note: LAST_GEOCODE_LAT/LNG will be updated by OpenStreetGeoCodeHelper on next success
            }
            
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
