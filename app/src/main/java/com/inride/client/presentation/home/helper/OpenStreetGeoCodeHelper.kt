package com.inride.client.presentation.home.helper

import android.util.Log
import com.google.gson.JsonObject
import com.inride.client.core.util.LocaleHelper
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.Constants
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.concurrent.atomic.AtomicInteger

class OpenStreetGeoCodeHelper(private val activity: HomeActivityNew) {

    /**
     * Request counter to prevent stale geocode responses from overwriting fresh ones.
     * Each new geocode call increments this. The response callback checks if its
     * requestId still matches — if not, it discards the result.
     */
    private val requestCounter = AtomicInteger(0)

    fun filterReverseGeoCodeData(fromOnResume: Boolean, isFromSetOnMap: Boolean) {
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
        val local = LocaleHelper.getLanguage(MyApplication.getInstance()) ?: "en"

        // Increment request counter — any older in-flight responses will be discarded
        val currentRequestId = requestCounter.incrementAndGet()
        Log.d("GeoCodeAPI", "New geocode request #$currentRequestId for lat=$lat, lon=$longt")

        // 1. Try primary REVERSE_GEOCODE_URL
        performGeocodeRequest(
            baseUrl = Constants.REVERSE_GEOCODE_URL,
            lat = lat, longt = longt, local = local,
            isFromResume = isFromResume, isFromSetOnMap = isFromSetOnMap,
            requestId = currentRequestId,
            onFailure = {
                // 2. Fallback to public Nominatim
                Log.w("GeoCodeAPI", "Primary REVERSE_GEOCODE_URL failed, trying public Nominatim (request #$currentRequestId)")
                performGeocodeRequest(
                    baseUrl = "https://nominatim.openstreetmap.org/reverse",
                    lat = lat, longt = longt, local = local,
                    isFromResume = isFromResume, isFromSetOnMap = isFromSetOnMap,
                    requestId = currentRequestId,
                    onFailure = {
                        // All attempts failed
                        Log.e("GeoCodeAPI", "Both REVERSE_GEOCODE_URL and Nominatim failed (request #$currentRequestId)")
                        if (isFromSetOnMap) {
                            activity.placePickerState.isLoading = false
                        }
                    }
                )
            }
        )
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
            Log.d("GeoCodeAPI", "Requesting (#$requestId): $finalUrl")

            val resultCall = apiInterface.getGoogleDirection(finalUrl)
            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    // Check if this response is still relevant (not stale)
                    if (requestId != requestCounter.get()) {
                        Log.w("GeoCodeAPI", "Discarding stale response #$requestId (current is #${requestCounter.get()})")
                        return
                    }

                    try {
                        val body = response.body()
                        if (!response.isSuccessful || body == null) {
                            Log.e("GeoCodeAPI", "Request failed: code=${response.code()}")
                            onFailure()
                            return
                        }
                        val mObj = JSONObject(body.toString())
                        if (mObj.has("error")) {
                            Log.e("GeoCodeAPI", "Server error: ${mObj.getString("error")}")
                            onFailure()
                            return
                        }

                        handleGeocodeResult(mObj, isFromResume, isFromSetOnMap)
                    } catch (e: Exception) {
                        Log.e("GeoCodeAPI", "Parse error", e)
                        onFailure()
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    // Check if this response is still relevant
                    if (requestId != requestCounter.get()) {
                        Log.w("GeoCodeAPI", "Discarding stale failure #$requestId")
                        return
                    }
                    Log.e("GeoCodeAPI", "Network failure", t)
                    onFailure()
                }
            })
        } catch (e: Exception) {
            Log.e("GeoCodeAPI", "Exception in performGeocodeRequest", e)
            onFailure()
        }
    }

    /**
     * Shared result handler — processes geocode response and saves address.
     * Convention: currentEditFocus=true → SOURCE, currentEditFocus=false → DESTINATION
     */
    private fun handleGeocodeResult(mObj: JSONObject, isFromResume: Boolean, isFromSetOnMap: Boolean) {
        val splitName = mObj.optString("display_name", "")
        if (splitName.isEmpty()) {
            Log.w("GeoCodeAPI", "Success but display_name is empty")
            return
        }

        val nameOnly = mObj.optString("name", "")
        val addressObj = mObj.optJSONObject("address")
        val shortName = buildShortName(splitName, nameOnly, addressObj)

        Log.d("GeoCodeAPI", "handleGeocodeResult: currentEditFocus=${activity.currentEditFocus}, splitName='$splitName', shortName='$shortName'")

        if (isFromResume) {
            Preferences.save(activity.mContext, Preferences.KEY_CURRENT_LOCATION, splitName)
            Preferences.save(activity.mContext, Preferences.KEY_SOURCE_NAME, splitName)
        } else if (isFromSetOnMap) {
            activity.placePickerState.isLoading = false
            activity.selectedPlaceSetOnMap = splitName

            if (activity.currentEditFocus) {
                // currentEditFocus == true → SOURCE
                activity.whereToState = activity.whereToState.copy(sourceText = splitName)
                Preferences.save(activity.mContext, Preferences.KEY_SOURCE_NAME, splitName)
                Preferences.save(activity.mContext, Preferences.KEY_SOURCE_NAME_SHORT, shortName)
            } else {
                // currentEditFocus == false → DESTINATION
                activity.binding?.includeFindDriver?.textViewDestSearchNew?.text = splitName
                activity.destinationSearchText = splitName
                activity.whereToState = activity.whereToState.copy(destinationText = splitName)
                Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_NAME, splitName)
                Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_NAME_SHORT, shortName)
            }

            // Update Compose place picker labels
            activity.updatePlacePickerComposeData(
                placeName = splitName,
                placeAddress = if (activity.currentEditFocus)
                    activity.mContext.getString(R.string.pick_uploc)
                else activity.mContext.getString(R.string.destination)
            )
        } else {
            Preferences.save(activity.mContext, Preferences.KEY_CURRENT_LOCATION, splitName)
            activity.binding!!.includeHomeInitial.editTextSearchInitial!!.setText(
                activity.getString(R.string.current_location)
            )
            activity.binding!!.includeHomeInitial.editTextSearchDestInitial!!.requestFocus()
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
