package com.inride.client.presentation.home.helper

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.inride.client.core.util.LocaleHelper
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority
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

class OpenStreetGeoCodeHelper(private val activity: HomeActivityNew) {

    fun filterReverseGeoCodeData(fromOnResume: Boolean, isFromSetOnMap: Boolean) {
        // Show shimmer while geocode API is in flight
        if (isFromSetOnMap) {
            activity.placePickerState.isLoading = true
        }

        // If offline, stop shimmer immediately — no geocode API will be called
        if (!MyApplication.getInstance().isOnline()) {
            if (isFromSetOnMap) {
                activity.placePickerState.isLoading = false
            }
            return
        }

        val gson = Gson()
        val geoCodeSequenceData = Preferences.get(activity.mContext, Preferences.KEY_Reverse_SEQUANCE)
        if (!geoCodeSequenceData.equals("", ignoreCase = true)) {
            val reversePriorityListType = object : TypeToken<ArrayList<ReverseApiPriority?>?>() {}.type
            val modify = gson.fromJson<ArrayList<ReverseApiPriority?>>(
                geoCodeSequenceData, reversePriorityListType
            )

            if (modify.isNotEmpty()) {
                val mapName = modify[0]!!.mapName
                when {
                    mapName.equals("OPENSTREET", ignoreCase = true) -> {
                        Log.e("GeoCodeAPI", "OPENSTREET")
                        callApiOpenStreetGeoCode(0, fromOnResume, modify, isFromSetOnMap)
                    }
                    mapName.equals("GOOGLE", ignoreCase = true) -> {
                        Log.e("GeoCodeAPI", "GoogleAPI-Home")
                        callGoogleGeoCodeApi(0, fromOnResume, modify, isFromSetOnMap)
                    }
                    mapName.equals("SELFSERVER", ignoreCase = true) -> {
                        Log.e("GeoCodeAPI", "SELFAPI")
                        callApiOpenStreetGeoCodeSelfServer(0, fromOnResume, modify, isFromSetOnMap)
                    }
                    else -> {
                        if (isFromSetOnMap) activity.placePickerState.isLoading = false
                    }
                }
            } else {
                // Empty provider list — try direct REVERSE_GEOCODE_URL as fallback
                callDirectReverseGeoCode(fromOnResume, isFromSetOnMap)
            }
        } else {
            // No sequence data — try direct REVERSE_GEOCODE_URL as fallback
            callDirectReverseGeoCode(fromOnResume, isFromSetOnMap)
        }
    }

    // ─── OPENSTREET provider (uses openStreetClient with /reverse endpoint) ───
    private fun callApiOpenStreetGeoCode(
        position: Int,
        isFromResume: Boolean,
        modify: ArrayList<ReverseApiPriority?>,
        isFromSetOnMap: Boolean
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val lat: String
            val longt: String
            if (isFromSetOnMap) {
                lat = activity.selectedLatSetOnMap.toString()
                longt = activity.selectedLongSetOnMap.toString()
            } else {
                lat = Preferences.get(activity, Preferences.KEY_LATITUDE) ?: ""
                longt = Preferences.get(activity, Preferences.KEY_LONGITUDE) ?: ""
            }
            val apiInterface = ApiClient.openStreetClient.create(ApiInterface::class.java)
            val local = LocaleHelper.getLanguage(MyApplication.getInstance()) ?: "en"

            val resultCall = apiInterface.geoCodeNew("json", lat, longt, local)
            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    try {
                        val mObj = JSONObject(response.body().toString())
                        val displayName = mObj.optString("display_name", "")
                        Log.e("GeoCodeAPI", "OPENSTREET display_name=$displayName")

                        if (displayName.isEmpty()) {
                            callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
                            return
                        }

                        handleGeocodeResult(mObj, isFromResume, isFromSetOnMap)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    t.printStackTrace()
                    callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
        }
    }

    // ─── GOOGLE provider ───
    private fun callGoogleGeoCodeApi(
        position: Int,
        isFromResume: Boolean,
        modify: ArrayList<ReverseApiPriority?>,
        isFromSetOnMap: Boolean
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val lat: String
            val longt: String
            if (isFromSetOnMap) {
                lat = activity.selectedLatSetOnMap.toString()
                longt = activity.selectedLongSetOnMap.toString()
            } else {
                lat = Preferences.get(activity, Preferences.KEY_LATITUDE) ?: ""
                longt = Preferences.get(activity, Preferences.KEY_LONGITUDE) ?: ""
            }

            val googleMapKey = Preferences.get(activity, Preferences.KEY_GOOGLE_MAP_KEY) ?: ""
            val apiInterface = ApiClient.googleMapClient.create(ApiInterface::class.java)
            val location = "$lat,$longt"

            val resultCall = apiInterface.GeoCodeApi(location, googleMapKey)
            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    try {
                        val mObj = JSONObject(response.body().toString())
                        val jsonArrayResult = mObj.getJSONArray("results")
                        if (jsonArrayResult.length() > 0) {
                            val jsonObject = jsonArrayResult.getJSONObject(0)
                            val formattedAddress = jsonObject.getString("formatted_address")

                            if (isFromResume) {
                                Preferences.save(activity.mContext, Preferences.KEY_CURRENT_LOCATION, formattedAddress)
                                Preferences.save(activity.mContext, Preferences.KEY_SOURCE_NAME, formattedAddress)
                            } else if (isFromSetOnMap) {
                                activity.placePickerState.isLoading = false
                                activity.selectedPlaceSetOnMap = formattedAddress

                                // Convention: currentEditFocus=true → SOURCE, false → DESTINATION
                                if (activity.currentEditFocus) {
                                    activity.whereToState = activity.whereToState.copy(sourceText = formattedAddress)
                                    Preferences.save(activity.mContext, Preferences.KEY_SOURCE_NAME, formattedAddress)
                                    Preferences.save(activity.mContext, Preferences.KEY_SOURCE_NAME_SHORT, formattedAddress)
                                } else {
                                    activity.binding?.includeFindDriver?.textViewDestSearchNew?.text = formattedAddress
                                    activity.destinationSearchText = formattedAddress
                                    activity.whereToState = activity.whereToState.copy(destinationText = formattedAddress)
                                    Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_NAME, formattedAddress)
                                    Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_NAME_SHORT, formattedAddress)
                                }
                                activity.updatePlacePickerComposeData(
                                    placeName = formattedAddress,
                                    placeAddress = if (activity.currentEditFocus)
                                        activity.mContext.getString(R.string.pick_uploc)
                                    else activity.mContext.getString(R.string.destination)
                                )
                            } else {
                                Preferences.save(activity.mContext, Preferences.KEY_CURRENT_LOCATION, formattedAddress)
                                activity.binding!!.includeHomeInitial.editTextSearchInitial!!.setText(
                                    activity.getString(R.string.current_location)
                                )
                                activity.binding!!.includeHomeInitial.editTextSearchDestInitial!!.requestFocus()
                            }
                        } else {
                            callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
        }
    }

    // ─── SELFSERVER provider (uses REVERSE_GEOCODE_URL with full URL) ───
    private fun callApiOpenStreetGeoCodeSelfServer(
        position: Int,
        isFromResume: Boolean,
        modify: ArrayList<ReverseApiPriority?>,
        isFromSetOnMap: Boolean
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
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
            val apiInterface = ApiClient.openStreetClient.create(ApiInterface::class.java)

            val urlForSelf = "${Constants.REVERSE_GEOCODE_URL}?lat=$lat&lon=$longt&zoom=18&format=jsonv2&accept-language=$local"
            Log.d("GeoCodeAPI", "SELFSERVER URL: $urlForSelf")

            val resultCall = apiInterface.getGoogleDirection(urlForSelf)
            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    try {
                        val body = response.body()
                        if (!response.isSuccessful || body == null) {
                            Log.e("GeoCodeAPI", "SELFSERVER failed: code=${response.code()}")
                            callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
                            return
                        }
                        val mObj = JSONObject(body.toString())
                        if (mObj.has("error")) {
                            Log.e("GeoCodeAPI", "SELFSERVER error: ${mObj.getString("error")}")
                            callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
                        } else {
                            handleGeocodeResult(mObj, isFromResume, isFromSetOnMap)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    t.printStackTrace()
                    callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            callGeoCodeAfterFail(position, isFromResume, modify, isFromSetOnMap)
        }
    }

    // ─── Fallback chain — try next provider in sequence ───
    private fun callGeoCodeAfterFail(
        linePosition: Int,
        isFromResume: Boolean,
        modify: ArrayList<ReverseApiPriority?>,
        isFromSetOnMap: Boolean
    ) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) {
            Log.w("GeoCodeAPI", "All geocode providers exhausted — stopping shimmer")
            if (isFromSetOnMap) {
                activity.placePickerState.isLoading = false
            }
        } else {
            val mapName = modify[updatePosition]!!.mapName
            when {
                mapName.equals("OPENSTREET", ignoreCase = true) -> {
                    Log.e("GeoCodeAPI", "Fallback → OPENSTREET")
                    callApiOpenStreetGeoCode(updatePosition, isFromResume, modify, isFromSetOnMap)
                }
                mapName.equals("GOOGLE", ignoreCase = true) -> {
                    Log.e("GeoCodeAPI", "Fallback → GoogleAPI")
                    callGoogleGeoCodeApi(updatePosition, isFromResume, modify, isFromSetOnMap)
                }
                mapName.equals("SELFSERVER", ignoreCase = true) -> {
                    Log.e("GeoCodeAPI", "Fallback → SELFAPI")
                    callApiOpenStreetGeoCodeSelfServer(updatePosition, isFromResume, modify, isFromSetOnMap)
                }
                else -> {
                    Log.w("GeoCodeAPI", "Unknown provider '$mapName' — skipping")
                    callGeoCodeAfterFail(updatePosition, isFromResume, modify, isFromSetOnMap)
                }
            }
        }
    }

    // ─── Direct REVERSE_GEOCODE_URL call (when no sequence data is available) ───
    private fun callDirectReverseGeoCode(isFromResume: Boolean, isFromSetOnMap: Boolean) {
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

        // 1. Try primary REVERSE_GEOCODE_URL
        performDirectRequest(
            baseUrl = Constants.REVERSE_GEOCODE_URL,
            lat = lat, longt = longt, local = local,
            isFromResume = isFromResume, isFromSetOnMap = isFromSetOnMap,
            onFailure = {
                // 2. Fallback to public Nominatim
                Log.w("GeoCodeAPI", "Direct primary failed, trying public Nominatim")
                performDirectRequest(
                    baseUrl = "https://nominatim.openstreetmap.org/reverse",
                    lat = lat, longt = longt, local = local,
                    isFromResume = isFromResume, isFromSetOnMap = isFromSetOnMap,
                    onFailure = {
                        if (isFromSetOnMap) activity.placePickerState.isLoading = false
                    }
                )
            }
        )
    }

    private fun performDirectRequest(
        baseUrl: String,
        lat: String, longt: String, local: String,
        isFromResume: Boolean, isFromSetOnMap: Boolean,
        onFailure: () -> Unit
    ) {
        try {
            val apiInterface = ApiClient.openStreetClient.create(ApiInterface::class.java)
            val separator = if (baseUrl.contains("?")) "&" else "?"
            val finalUrl = "${baseUrl}${separator}lat=$lat&lon=$longt&zoom=18&format=json&accept-language=$local"
            Log.d("GeoCodeAPI", "Direct request URL: $finalUrl")

            val resultCall = apiInterface.getGoogleDirection(finalUrl)
            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    try {
                        val body = response.body()
                        if (!response.isSuccessful || body == null) {
                            onFailure()
                            return
                        }
                        val mObj = JSONObject(body.toString())
                        if (mObj.has("error")) {
                            onFailure()
                            return
                        }
                        handleGeocodeResult(mObj, isFromResume, isFromSetOnMap)
                    } catch (e: Exception) {
                        Log.e("GeoCodeAPI", "Direct parse error", e)
                        onFailure()
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    Log.e("GeoCodeAPI", "Direct network failure", t)
                    onFailure()
                }
            })
        } catch (e: Exception) {
            Log.e("GeoCodeAPI", "Direct exception", e)
            onFailure()
        }
    }

    // ─── Shared result handler for all providers ───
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

            // Convention: setOnMapSourceClick() sets currentEditFocus = true
            //             setOnMapDestinationClick() sets currentEditFocus = false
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

    /** Build a short display name from address components (road, suburb, city, state). */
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
