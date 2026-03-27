package com.inride.client.presentation.home.helper

import android.util.Log
import android.view.View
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

        // Always use REVERSE_GEOCODE_URL — no Google or OpenStreet fallback
        callReverseGeoCode(fromOnResume, isFromSetOnMap)
    }

    /**
     * Single reverse geocode call using REVERSE_GEOCODE_URL (Nominatim-compatible).
     * No fallback chain — this is the only provider.
     */
    private fun callReverseGeoCode(isFromResume: Boolean, isFromSetOnMap: Boolean) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val lat: String
            val longt: String
            if (isFromSetOnMap) {
                lat = activity.selectedLatSetOnMap.toString()
                longt = activity.selectedLongSetOnMap.toString()
            } else {
                lat = Preferences.get(activity, Preferences.KEY_LATITUDE)
                longt = Preferences.get(activity, Preferences.KEY_LONGITUDE)
            }
            val local = LocaleHelper.getLanguage(MyApplication.getInstance())
            val apiInterface =
                ApiClient.openStreetClient.create<ApiInterface>(ApiInterface::class.java)

            val urlForSelf =
                "${Constants.REVERSE_GEOCODE_URL}?lat=$lat&lon=$longt&zoom=18&format=jsonv2&accept-language=$local"
            Log.d("GeoCodeAPI", "REVERSE_GEOCODE_URL: $urlForSelf")

            val resultCall = apiInterface.getGoogleDirection(urlForSelf)
            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(
                    call: Call<JsonObject?>,
                    response: Response<JsonObject?>
                ) {
                    try {
                        val mObj = JSONObject(response.body().toString())
                        if (mObj.has("error")) {
                            Log.e("GeoCodeAPI", "Server returned error: ${mObj.getString("error")}")
                            if (isFromSetOnMap) {
                                activity.placePickerState.isLoading = false
                            }
                            return
                        }

                        if (isFromResume) {
                            val splitName = mObj.getString("display_name")
                            Preferences.save(
                                activity.mContext,
                                Preferences.KEY_CURRENT_LOCATION,
                                splitName
                            )
                            Preferences.save(
                                activity.mContext,
                                Preferences.KEY_SOURCE_NAME,
                                mObj.getString("display_name")
                            )
                        } else {
                            if (isFromSetOnMap) {
                                val splitName = mObj.getString("display_name")

                                activity.placePickerState.isLoading = false

                                if (activity.currentEditFocus) {
                                    activity.selectedPlaceSetOnMap = splitName
                                    Preferences.save(
                                        activity.mContext,
                                        Preferences.KEY_SOURCE_NAME,
                                        splitName
                                    )

                                    // Short Name
                                    Preferences.save(
                                        activity.mContext,
                                        Preferences.KEY_SOURCE_NAME_SHORT,
                                        ""
                                    )
                                    val nameOnly = mObj.optString("name", "")
                                    var suburbOrNeighbour = ""
                                    val addressObj = mObj.optJSONObject("address")
                                    if (addressObj != null) {
                                        var road = addressObj.optString("road", "")
                                        val neighbourhood = addressObj.optString("neighbourhood", "")
                                        val suburb = addressObj.optString("suburb", "")
                                        val state = addressObj.optString("state", "")

                                        if (road.isEmpty()) road = nameOnly

                                        suburbOrNeighbour = when {
                                            suburb.isEmpty() -> neighbourhood
                                            neighbourhood.isEmpty() -> suburb
                                            else -> suburb
                                        }

                                        val shortName = if (suburbOrNeighbour.isEmpty()) {
                                            splitName
                                        } else {
                                            "$road, $suburbOrNeighbour, $state"
                                        }
                                        Preferences.save(
                                            activity.mContext,
                                            Preferences.KEY_SOURCE_NAME_SHORT,
                                            shortName
                                        )
                                    } else {
                                        Preferences.save(
                                            activity.mContext,
                                            Preferences.KEY_SOURCE_NAME_SHORT,
                                            splitName
                                        )
                                    }
                                } else {
                                    activity.selectedPlaceSetOnMap = splitName
                                    activity.binding?.includeFindDriver?.textViewDestSearchNew?.text = splitName
                                    activity.destinationSearchText = splitName
                                    Log.d("GeoCodeAPI", "Destination geocode complete: splitName='$splitName', selectedPlaceSetOnMap='${activity.selectedPlaceSetOnMap}', destinationSearchText='${activity.destinationSearchText}'")
                                    Preferences.save(
                                        activity.mContext,
                                        Preferences.KEY_DESTINATION_NAME,
                                        splitName
                                    )

                                    // Short Name
                                    Preferences.save(
                                        activity.mContext,
                                        Preferences.KEY_DESTINATION_NAME_SHORT,
                                        ""
                                    )
                                    val nameOnly = mObj.optString("name", "")
                                    var suburbOrNeighbour = ""
                                    val addressObj = mObj.optJSONObject("address")
                                    if (addressObj != null) {
                                        var road = addressObj.optString("road", "")
                                        val neighbourhood = addressObj.optString("neighbourhood", "")
                                        val suburb = addressObj.optString("suburb", "")
                                        val state = addressObj.optString("state", "")

                                        if (road.isEmpty()) road = nameOnly

                                        suburbOrNeighbour = when {
                                            suburb.isEmpty() -> neighbourhood
                                            neighbourhood.isEmpty() -> suburb
                                            else -> suburb
                                        }

                                        val shortName = if (suburbOrNeighbour.isEmpty()) {
                                            splitName
                                        } else {
                                            "$road, $suburbOrNeighbour, $state"
                                        }
                                        Preferences.save(
                                            activity.mContext,
                                            Preferences.KEY_DESTINATION_NAME_SHORT,
                                            shortName
                                        )
                                    } else {
                                        Preferences.save(
                                            activity.mContext,
                                            Preferences.KEY_DESTINATION_NAME_SHORT,
                                            splitName
                                        )
                                    }
                                }
                                // Update Compose place picker if visible
                                activity.updatePlacePickerComposeData(
                                    placeName = splitName,
                                    placeAddress = if (activity.currentEditFocus)
                                        activity.mContext.getString(R.string.pick_uploc)
                                    else activity.mContext.getString(R.string.destination)
                                )
                            } else {
                                val splitName = mObj.getString("display_name")
                                Preferences.save(
                                    activity.mContext,
                                    Preferences.KEY_CURRENT_LOCATION,
                                    splitName
                                )
                                activity.binding!!.includeHomeInitial.editTextSearchInitial!!.setText(activity.getString(R.string.current_location))
                                activity.binding!!.includeHomeInitial.editTextSearchDestInitial!!.requestFocus()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("GeoCodeAPI", "Parse error", e)
                        if (isFromSetOnMap) {
                            activity.placePickerState.isLoading = false
                        }
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    Log.e("GeoCodeAPI", "Request failed", t)
                    if (isFromSetOnMap) {
                        activity.placePickerState.isLoading = false
                    }
                }
            })
        } catch (e: Exception) {
            Log.e("GeoCodeAPI", "Exception", e)
            if (isFromSetOnMap) {
                activity.placePickerState.isLoading = false
            }
        }
    }
}
