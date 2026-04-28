package com.inride.client.core.util

/**
 * Shared location-based routing policy used for geocode/polyline provider selection.
 *
 * IMPORTANT:
 * - Keep this in sync with existing geocode country routing behavior.
 * - We use a lightweight geo-fence for Saudi Arabia coordinates.
 */
object LocationRoutingPolicy {

    data class PolylineProviderSelection(
        val isSaudiPickup: Boolean,
        val hasRemotePolylineUrl: Boolean,
        val selectedProvider: String,
        val remoteBaseUrl: String,
        val openStreetBaseUrl: String
    )

    fun isSaudiArabiaCoordinate(lat: Double, lng: Double): Boolean {
        if (lat == 0.0 && lng == 0.0) return false
        return lat in 16.0..33.0 && lng in 34.0..56.0
    }

    /**
     * Shared provider selection used by Find Driver and Active Ride/Arriving flows.
     * Saudi pickup -> Remote ORS first (if configured), fallback OSM.
     * Non-Saudi pickup -> OSM directly.
     */
    fun selectPolylineProvider(
        sourceLat: Double,
        sourceLng: Double,
        remotePolylineUrl: String,
        openStreetPolylineUrl: String
    ): PolylineProviderSelection {
        val remoteBaseUrl = remotePolylineUrl.trim().trimEnd('/')
        val openStreetBaseUrl = openStreetPolylineUrl.trim().trimEnd('/')
        val isSaudiPickup = isSaudiArabiaCoordinate(sourceLat, sourceLng)
        val hasRemotePolylineUrl = remoteBaseUrl.isNotBlank() &&
            remoteBaseUrl != openStreetBaseUrl
        val selectedProvider = if (isSaudiPickup && hasRemotePolylineUrl) {
            "REMOTE_ORS"
        } else {
            "OSM"
        }
        return PolylineProviderSelection(
            isSaudiPickup = isSaudiPickup,
            hasRemotePolylineUrl = hasRemotePolylineUrl,
            selectedProvider = selectedProvider,
            remoteBaseUrl = remoteBaseUrl,
            openStreetBaseUrl = openStreetBaseUrl
        )
    }
}
