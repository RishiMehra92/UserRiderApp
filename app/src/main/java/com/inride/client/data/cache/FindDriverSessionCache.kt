package com.inride.client.data.cache

import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.inride.client.domain.models.regionfare.RegionFareModel
import java.util.Locale

/**
 * In-memory session cache for Find Driver route-dependent data.
 *
 * Scope:
 * - Region Fare response (success-only)
 * - Decoded polyline points
 *
 * Key basis:
 * - Pickup/drop lat-lng (primary, rounded for tolerance)
 * - Pickup/drop address (secondary)
 */
object FindDriverSessionCache {

    private val gson = Gson()

    private var regionFareKey: String? = null
    private var regionFareJson: String? = null
    private var regionFareInFlightKey: String? = null

    private var polylineKey: String? = null
    private var polylinePoints: List<LatLng>? = null
    private var polylineProvider: String? = null

    private var walletKey: String? = null
    private var walletJson: String? = null
    private var walletInFlightKey: String? = null

    private const val COORD_PRECISION = 5

    @Synchronized
    fun buildRouteKey(
        sourceLat: Double,
        sourceLng: Double,
        destinationLat: Double,
        destinationLng: Double,
        pickupAddress: String?,
        dropAddress: String?
    ): String {
        fun normalized(value: Double): String = String.format(Locale.US, "%.${COORD_PRECISION}f", value)
        val src = "${normalized(sourceLat)},${normalized(sourceLng)}"
        val dst = "${normalized(destinationLat)},${normalized(destinationLng)}"

        // Lat/lng are primary for cache matching (stable with tolerance by rounding).
        // Addresses are secondary fallback only when coordinates are unavailable.
        val coordsAvailable = sourceLat != 0.0 && sourceLng != 0.0 && destinationLat != 0.0 && destinationLng != 0.0
        if (coordsAvailable) {
            return "$src|$dst"
        }

        val srcAddress = pickupAddress?.trim()?.lowercase(Locale.US).orEmpty()
        val dstAddress = dropAddress?.trim()?.lowercase(Locale.US).orEmpty()
        return "$src|$dst|$srcAddress|$dstAddress"
    }

    @Synchronized
    fun getRegionFare(routeKey: String): RegionFareModel? {
        if (routeKey != regionFareKey) return null
        val json = regionFareJson ?: return null
        return try {
            gson.fromJson(json, RegionFareModel::class.java)
        } catch (_: Exception) {
            null
        }
    }

    @Synchronized
    fun putRegionFare(routeKey: String, response: RegionFareModel) {
        regionFareKey = routeKey
        regionFareJson = gson.toJson(response)
    }

    @Synchronized
    fun markRegionFareInFlight(routeKey: String): Boolean {
        if (regionFareInFlightKey == routeKey) return false
        regionFareInFlightKey = routeKey
        return true
    }

    @Synchronized
    fun clearRegionFareInFlight(routeKey: String) {
        if (regionFareInFlightKey == routeKey) {
            regionFareInFlightKey = null
        }
    }

    @Synchronized
    fun getPolyline(routeKey: String): List<LatLng>? {
        if (routeKey != polylineKey) return null
        return polylinePoints?.map { LatLng(it.latitude, it.longitude) }
    }

    @Synchronized
    fun putPolyline(routeKey: String, points: List<LatLng>, provider: String) {
        polylineKey = routeKey
        polylineProvider = provider
        polylinePoints = points.map { LatLng(it.latitude, it.longitude) }
    }

    @Synchronized
    fun getPolylineProvider(routeKey: String): String? {
        return if (routeKey == polylineKey) polylineProvider else null
    }

    @Synchronized
    fun getWallet(routeKey: String): JsonObject? {
        if (routeKey != walletKey) return null
        val json = walletJson ?: return null
        return try {
            gson.fromJson(json, JsonObject::class.java)
        } catch (_: Exception) {
            null
        }
    }

    @Synchronized
    fun putWallet(routeKey: String, response: JsonObject) {
        walletKey = routeKey
        walletJson = gson.toJson(response)
    }

    @Synchronized
    fun markWalletInFlight(routeKey: String): Boolean {
        if (walletInFlightKey == routeKey) return false
        walletInFlightKey = routeKey
        return true
    }

    @Synchronized
    fun clearWalletInFlight(routeKey: String) {
        if (walletInFlightKey == routeKey) {
            walletInFlightKey = null
        }
    }

    @Synchronized
    fun clearAll() {
        regionFareKey = null
        regionFareJson = null
        regionFareInFlightKey = null
        polylineKey = null
        polylinePoints = null
        polylineProvider = null
        walletKey = null
        walletJson = null
        walletInFlightKey = null
    }
}
