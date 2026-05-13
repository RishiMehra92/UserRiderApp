package com.inride.client.presentation.home.helper

import android.location.Location
import com.inride.client.core.util.AppLogger
import com.google.android.gms.maps.model.LatLng
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivity

class LocationDataHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<LocationDataHelper>()
    private val minReverseGeocodeDistanceKm = 0.2   // 200m
    private val minReverseGeocodeIntervalMs = 60_000L // 60s
    private var lastHandledLat = 0.0
    private var lastHandledLng = 0.0
    private var lastHandledAtMs = 0L

    fun onLocationChanged(location: Location) {
        if (Preferences.get(activity, Preferences.ACCESS_TOKEN).isBlank()) {
            logger.d("onLocationChanged skipped: access token is empty (logged out)")
            return
        }
        if (location != null) {
            val now = System.currentTimeMillis()
            // Use 0f when we have no previous location (first GPS fix after app start/restart).
            // Float.MAX_VALUE was incorrectly used here, which made every first fix appear as a
            // "significant jump" → triggered clearRegionsForNewLocation() → wiped the region
            // cache → blank vehicle list on Find Driver open. A missing previous location means
            // there is no jump to measure, so distance is effectively 0.
            val distanceFromLastKm = if (lastHandledLat != 0.0 || lastHandledLng != 0.0) {
                com.inride.client.core.util.HomeUtil.calculateDistance(
                    lastHandledLat,
                    lastHandledLng,
                    location.latitude,
                    location.longitude
                )
            } else {
                0f  // No previous anchor — first fix, not a location jump
            }
            if (distanceFromLastKm < 0.025f && now - lastHandledAtMs < 8_000L) {
                logger.d("onLocationChanged skipped tiny/noisy update: distanceKm=$distanceFromLastKm")
                return
            }
            lastHandledLat = location.latitude
            lastHandledLng = location.longitude
            lastHandledAtMs = now

            if (location.latitude != 0.0 && location.longitude != 0.0) {
                Preferences.save(activity, Preferences.KEY_LATITUDE, location.latitude.toString())
                Preferences.save(activity, Preferences.KEY_LONGITUDE, location.longitude.toString())
                
                // Update HomeActivity variables directly from the fresh location object
                activity.currentLatitude = location.latitude
                activity.currentLongitude = location.longitude
            }
            
            // If Find Driver / vehicle listing is open, keep pickup frozen to the
            // selected route key to avoid repeated fare/polyline calls from live GPS drift.
            // HOWEVER, if the jump is significant (> 5km), we must update to avoid stale data.
            val isSignificantJump = distanceFromLastKm > 5.0f
            if (activity.isFromDriver && !isSignificantJump) {
                logger.d("onLocationChanged: skipping source overwrite (FindDriver active)")
            }

            // If the user is using "Current Location" (not a custom selection),
            // keep the source coordinates in sync with the live GPS fix.
            val isCustom = activity.isPickupProtectedFromGpsOverwrite()
            if (!isCustom && (!activity.isFromDriver || isSignificantJump)) {
                if (isSignificantJump) {
                    logger.w("Significant location jump detected: ${distanceFromLastKm}km. Clearing regions.")
                    activity.clearRegionsForNewLocation()
                }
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
            
            if (moveDistance > minReverseGeocodeDistanceKm) { // 200 meters drift threshold
                logger.d("Location Drift Detected (${moveDistance} km): Invalidating cached address")
                Preferences.save(activity, Preferences.KEY_CURRENT_LOCATION, "")
                // Note: LAST_GEOCODE_LAT/LNG will be updated by OpenStreetGeoCodeHelper on next success
            }

            // Reverse geocode only when needed:
            // 1) first time (no last geocode anchor), or
            // 2) location moved meaningfully since last geocode.
            // Also apply a cooldown to avoid noisy repeated requests from frequent GPS updates.
            val hasLastGeocodeAnchor = lastGeocodeLat != 0.0 && lastGeocodeLng != 0.0
            val shouldReverseGeocode = !hasLastGeocodeAnchor || moveDistance > minReverseGeocodeDistanceKm
            val lastGeocodeTs = Preferences.get(activity, "LAST_REVERSE_GEOCODE_TS").toLongOrNull() ?: 0L
            val cooldownPassed = (now - lastGeocodeTs) >= minReverseGeocodeIntervalMs

            if (shouldReverseGeocode && cooldownPassed) {
                Preferences.save(activity, "LAST_REVERSE_GEOCODE_TS", now.toString())
                logger.d("Reverse geocode trigger: hasAnchor=$hasLastGeocodeAnchor, moveDistanceKm=$moveDistance")
                activity.filterReverseGeoCodeData(false, false)
            } else {
                logger.d(
                    "Reverse geocode skipped: shouldReverseGeocode=$shouldReverseGeocode, " +
                        "cooldownPassed=$cooldownPassed, moveDistanceKm=$moveDistance"
                )
            }
            LatLng(activity.currentLatitude, activity.currentLongitude)

            MarkerHelper().clearCurrentLocationMarker(activity.markersCurrentLocation)
        }
    }

    fun getCurrentLocation(): LatLng? {
        if (lastHandledLat != 0.0 && lastHandledLng != 0.0) {
            return LatLng(lastHandledLat, lastHandledLng)
        }
        return null
    }

    fun callGetCityApiOnSetOnMap(selectedLat: Double, selectLong: Double) {
        activity.selectedLatSetOnMap = selectedLat
        activity.selectedLongSetOnMap = selectLong
        activity.filterReverseGeoCodeData(false, true)
    }
}
