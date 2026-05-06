package com.inride.client.presentation.home.helper

import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.inride.client.core.util.AppLogger
import com.google.gson.JsonObject
import com.inride.client.core.util.LocaleHelper
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.core.util.AddressUtil
import com.inride.client.core.util.LocationRoutingPolicy
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.concurrent.atomic.AtomicInteger

class OpenStreetGeoCodeHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<OpenStreetGeoCodeHelper>()
    private val openStreetReverseUrl = "https://nominatim.openstreetmap.org/reverse"
    private var lastSetOnMapRequestAtMs: Long = 0L
    private var lastSetOnMapLat: Double? = null
    private var lastSetOnMapLng: Double? = null

    /**
     * Request counter to prevent stale geocode responses from overwriting fresh ones.
     * Each new geocode call increments this. The response callback checks if its
     * requestId still matches — if not, it discards the result.
     */
    private val requestCounter = AtomicInteger(0)

    fun filterReverseGeoCodeData(fromOnResume: Boolean, isFromSetOnMap: Boolean) {
        // Skip reverse geocoding when user is logged out to avoid post-logout API calls.
        if (Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN).isBlank()) {
            if (isFromSetOnMap) {
                activity.placePickerState.isLoading = false
            }
            logger.d("filterReverseGeoCodeData skipped: access token is empty")
            return
        }

        // Show shimmer while geocode API is in flight
        if (isFromSetOnMap) {
            activity.placePickerState.isLoading = true
        }

        // If offline, stop shimmer immediately
        if (!MyApplication.getInstance().isOnline()) {
            if (isFromSetOnMap) {
                activity.placePickerState.isLoading = false
            }
            return
        }

        // Always try REVERSE_GEOCODE_URL first → Nominatim fallback
        callReverseGeoCode(fromOnResume, isFromSetOnMap)
    }

    /**
     * Try REVERSE_GEOCODE_URL first. If it fails, fallback to public Nominatim.
     */
    private fun callReverseGeoCode(isFromResume: Boolean, isFromSetOnMap: Boolean) {
        if (!MyApplication.getInstance().isOnline()) return

        val lat: String
        val longt: String
        if (isFromSetOnMap) {
            lat = activity.selectedLatSetOnMap.toString()
            longt = activity.selectedLongSetOnMap.toString()
        } else {
            lat = Preferences.get(activity, Preferences.KEY_LATITUDE) ?: ""
            longt = Preferences.get(activity, Preferences.KEY_LONGITUDE) ?: ""
        }
        if (isFromSetOnMap) {
            val now = System.currentTimeMillis()
            val latD = lat.toDoubleOrNull()
            val lngD = longt.toDoubleOrNull()
            if (latD != null && lngD != null) {
                val lastLat = lastSetOnMapLat
                val lastLng = lastSetOnMapLng
                if (lastLat != null && lastLng != null) {
                    val distanceM = distanceMeters(lastLat, lastLng, latD, lngD)
                    val elapsedMs = now - lastSetOnMapRequestAtMs
                    // Avoid flooding geocode while user slightly moves map.
                    if (elapsedMs < 1200 && distanceM < 30.0) {
                        logger.d("Geocode throttled: elapsed=${elapsedMs}ms, moved=${"%.1f".format(distanceM)}m")
                        activity.placePickerState.isLoading = false
                        return
                    }
                }
                lastSetOnMapLat = latD
                lastSetOnMapLng = lngD
                lastSetOnMapRequestAtMs = now
            }
        }
        val local = LocaleHelper.getLanguage(MyApplication.getInstance()) ?: "en"

        // Increment request counter — any older in-flight responses will be discarded
        val currentRequestId = requestCounter.incrementAndGet()
        logger.d("New geocode request #$currentRequestId for lat=$lat, lon=$longt")

        val latDouble = lat.toDoubleOrNull() ?: 0.0
        val lngDouble = longt.toDoubleOrNull() ?: 0.0
        val isSaudiLocation = LocationRoutingPolicy.isSaudiArabiaCoordinate(latDouble, lngDouble)

        if (isSaudiLocation) {
            logger.d("Geocode routing: Saudi coordinates detected, using remote-config URL first")
            // Saudi Arabia: use remote-config REVERSE_GEOCODE_URL first, then fallback to OSM.
            performGeocodeRequest(
                baseUrl = Constants.REVERSE_GEOCODE_URL,
                lat = lat, longt = longt, local = local,
                isFromResume = isFromResume, isFromSetOnMap = isFromSetOnMap,
                requestId = currentRequestId,
                onFailure = {
                    logger.w("Remote geocode failed, trying OSM fallback (request #$currentRequestId)")
                    performGeocodeRequest(
                        baseUrl = openStreetReverseUrl,
                        lat = lat, longt = longt, local = local,
                        isFromResume = isFromResume, isFromSetOnMap = isFromSetOnMap,
                        requestId = currentRequestId,
                        onFailure = {
                            logger.e("Both remote geocode and OSM fallback failed (request #$currentRequestId)")
                            if (isFromSetOnMap) {
                                activity.placePickerState.isLoading = false
                            }
                        }
                    )
                }
            )
        } else {
            logger.d("Geocode routing: Non-Saudi coordinates detected, using OSM reverse geocode")
            // Non-Saudi: use standard reverse geocode endpoint.
            performGeocodeRequest(
                baseUrl = openStreetReverseUrl,
                lat = lat, longt = longt, local = local,
                isFromResume = isFromResume, isFromSetOnMap = isFromSetOnMap,
                requestId = currentRequestId,
                onFailure = {
                    logger.e("OSM reverse geocode failed (request #$currentRequestId)")
                    if (isFromSetOnMap) {
                        activity.placePickerState.isLoading = false
                    }
                }
            )
        }
    }

    private fun distanceMeters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val earthRadiusM = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
            Math.sin(dLng / 2) * Math.sin(dLng / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return earthRadiusM * c
    }

    private fun performGeocodeRequest(
        baseUrl: String,
        lat: String, longt: String, local: String,
        isFromResume: Boolean, isFromSetOnMap: Boolean,
        requestId: Int,
        onFailure: () -> Unit
    ) {
        try {
            val apiInterface = ApiClient.openStreetClient.create(ApiInterface::class.java)
            val separator = if (baseUrl.contains("?")) "&" else "?"
            val finalUrl = "${baseUrl}${separator}lat=$lat&lon=$longt&zoom=18&format=json&accept-language=$local"
            logger.d("Requesting (#$requestId): $finalUrl")

            val resultCall = apiInterface.getGoogleDirection(finalUrl)
            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    // Check if this response is still relevant (not stale)
                    if (requestId != requestCounter.get()) {
                        logger.w("Discarding stale response #$requestId (current is #${requestCounter.get()})")
                        return
                    }

                    try {
                        val body = response.body()
                        if (!response.isSuccessful || body == null) {
                            logger.e("Request failed: code=${response.code()}")
                            onFailure()
                            return
                        }
                        val mObj = JSONObject(body.toString())
                        if (mObj.has("error")) {
                            logger.e("Server error: ${mObj.getString("error")}")
                            onFailure()
                            return
                        }

                        handleGeocodeResult(mObj, isFromResume, isFromSetOnMap, lat, longt)
                    } catch (e: Exception) {
                        logger.e("GeoCodeAPI parse error", e)
                        onFailure()
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    // Check if this response is still relevant
                    if (requestId != requestCounter.get()) {
                        logger.w("Discarding stale failure #$requestId")
                        return
                    }
                    logger.e("GeoCodeAPI network failure", t)
                    onFailure()
                }
            })
        } catch (e: Exception) {
            logger.e("Exception in performGeocodeRequest", e)
            onFailure()
        }
    }

    /**
     * Shared result handler — processes geocode response and saves address.
     * Convention: currentEditFocus=true → SOURCE, currentEditFocus=false → DESTINATION
     */
    private fun handleGeocodeResult(mObj: JSONObject, isFromResume: Boolean, isFromSetOnMap: Boolean, reqLat: String, reqLng: String) {
        val splitName = mObj.optString("display_name", "")
        if (splitName.isEmpty()) {
            logger.w("Success but display_name is empty")
            return
        }

        val nameOnly = mObj.optString("name", "")
        
        // Save these coordinates as the "last anchor" for the current cached address.
        // LocationDataHelper use this to detect when it's time to force a fresh geocode.
        Preferences.save(activity.mContext, "LAST_GEOCODE_LAT", reqLat)
        Preferences.save(activity.mContext, "LAST_GEOCODE_LNG", reqLng)

        val addressObj = mObj.optJSONObject("address")
        val shortName = buildShortName(splitName, nameOnly, addressObj)
        val isSourceCustom = activity.isPickupProtectedFromGpsOverwrite()

        logger.d("handleGeocodeResult: currentEditFocus=${activity.currentEditFocus}, splitName='$splitName', shortName='$shortName'")

        if (isFromResume) {
            // Do not overwrite a user-selected custom pickup on resume/background refresh.
            if (!isSourceCustom && !activity.isFromDriver) {
                AddressUtil.syncPickupAddress(activity.mContext, splitName)
            } else {
                logger.d("handleGeocodeResult: skipped source overwrite on resume (custom source or FindDriver active)")
            }
        } else if (isFromSetOnMap) {
            activity.placePickerState.isLoading = false
            activity.selectedPlaceSetOnMap = splitName

            if (!activity.currentEditFocus) {
                // currentEditFocus == false → SOURCE
                activity.whereToState = activity.whereToState.copy(sourceText = splitName)
                AddressUtil.syncPickupAddress(activity.mContext, splitName)
            } else {
                // currentEditFocus == true → DESTINATION
                activity.binding?.includeFindDriver?.textViewDestSearchNew?.text = splitName
                activity.destinationSearchText = splitName
                activity.whereToState = activity.whereToState.copy(destinationText = splitName)
                Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_NAME, splitName)
                Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_NAME_SHORT, shortName)
            }

            // Update Compose place picker labels
            activity.updatePlacePickerComposeData(
                placeName = shortName.ifBlank { splitName },
                placeAddress = splitName
            )
        } else {
            // Background reverse geocode refresh (non set-on-map):
            // never overwrite custom pickup selected by the user, or if FindDriver is active.
            if (!isSourceCustom && !activity.isFromDriver) {
                android.util.Log.d("WhereToSmoothness", "handleGeocodeResult: Syncing resolved address='$splitName', but SKIPPING UI update to preserve 'Current Location' for smoothness.")
                AddressUtil.syncPickupAddress(activity.mContext, splitName)
                
                // Do NOT overwrite the "Current Location" label in the UI automatically.
                // This prevents the flickering/stuttering where the text changes a few seconds after opening.
                
                // Only auto-shift focus if the user is actively using the search UI,
                // not for periodic background location updates.
                if (!isFromResume && HomeActivity.behaviorInitial?.state != BottomSheetBehavior.STATE_HIDDEN) {
                    activity.binding!!.includeHomeInitial.editTextSearchDestInitial!!.requestFocus()
                }
            } else {
                logger.d("handleGeocodeResult: skipped source overwrite from background geocode (custom source or FindDriver active)")
            }
        }
    }

    /** Build a short display name from address components. */
    private fun buildShortName(fullName: String, nameOnly: String, addressObj: JSONObject?): String {
        if (addressObj == null) return fullName
        val road = addressObj.optString("road", "").ifEmpty { nameOnly }
        val neighbourhood = addressObj.optString("neighbourhood", "")
        val suburb = addressObj.optString("suburb", "")
        val state = addressObj.optString("state", "")
        val city = addressObj.optString("city",
            addressObj.optString("town", addressObj.optString("village", "")))

        val suburbOrNeighbour = when {
            suburb.isNotBlank() -> suburb
            neighbourhood.isNotBlank() -> neighbourhood
            else -> ""
        }

        return when {
            road.isNotBlank() && suburbOrNeighbour.isNotBlank() -> "$road, $suburbOrNeighbour, $state"
            road.isNotBlank() -> "$road, $state"
            suburbOrNeighbour.isNotBlank() -> "$suburbOrNeighbour, $state"
            else -> fullName
        }
    }
}
