package com.inride.client.presentation.home.helper

import android.util.Log
import android.view.View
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
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OpenStreetGeoCodeHelper(private val activity: HomeActivityNew) {

    fun filterReverseGeoCodeData(fromOnResume: Boolean, isFromSetOnMap: Boolean) {
        if (isFromSetOnMap) {
            activity.binding!!.getRoot().findViewById<View>(R.id.shimmer_view_dialog).visibility = View.VISIBLE
        }
        val gson = Gson()
        val geoCodeSequenceData = Preferences.get(activity.mContext, Preferences.KEY_Reverse_SEQUANCE)
        if (!geoCodeSequenceData.equals("", ignoreCase = true)) {
            val reversePriorityListType = object : TypeToken<ArrayList<ReverseApiPriority?>?>() {
            }.type
            val modify = gson.fromJson<ArrayList<ReverseApiPriority?>>(
                geoCodeSequenceData,
                reversePriorityListType
            )

            val linePosition = 0
            if (modify.isNotEmpty()) {
                val mapName = modify.get(0)!!.mapName
                if (mapName.equals("OPENSTREET", ignoreCase = true)) {
                    Log.e("GeoCodeAPI", "OPENSTREET")
                    callApiOpenStreetGeoCode(linePosition, fromOnResume, modify, isFromSetOnMap)
                } else if (mapName.equals("GOOGLE", ignoreCase = true)) {
                    Log.e("GeoCodeAPI", "GoogleAPI-Home")
                    callGoogleGeoCodeApi(linePosition, fromOnResume, modify, isFromSetOnMap)
                } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                    callApiOpenStreetGeoCodeSelfServer(
                        linePosition,
                        fromOnResume,
                        modify,
                        isFromSetOnMap
                    )
                    Log.e("GeoCodeAPI", "SELFAPI")
                }
            }
        }
    }

    private fun callGoogleGeoCodeApi(
        position: Int,
        isFromResume: Boolean,
        modify: ArrayList<ReverseApiPriority?>,
        isFromSetOnMap: Boolean
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                var lat = ""
                var longt = ""
                if (isFromSetOnMap) {
                    lat = activity.selectedLatSetOnMap.toString()
                    longt = activity.selectedLongSetOnMap.toString()
                } else {
                    lat = Preferences.get(activity, Preferences.KEY_LATITUDE)
                    longt = Preferences.get(activity, Preferences.KEY_LONGITUDE)
                }

                val googleMapKey = Preferences.get(activity, Preferences.KEY_GOOGLE_MAP_KEY)
                val apiInterface =
                    ApiClient.getGoogleMapClient().create<ApiInterface>(ApiInterface::class.java)

                val location = lat + "," + longt
                LocaleHelper.getLanguage(MyApplication.getInstance())

                val resultCall = apiInterface.GeoCodeApi(location, googleMapKey)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val jsonArrayResult = mObj.getJSONArray("results")
                            if (jsonArrayResult.length() > 0) {
                                val jsonObject = jsonArrayResult.getJSONObject(0)

                                if (isFromResume) {
                                    val splitName = jsonObject.getString("formatted_address")
                                    Preferences.save(
                                        activity.mContext,
                                        Preferences.KEY_CURRENT_LOCATION,
                                        splitName
                                    )
                                    Preferences.save(
                                        activity.mContext,
                                        Preferences.KEY_SOURCE_NAME,
                                        jsonObject.getString("formatted_address")
                                    )
                                } else {
                                    if (isFromSetOnMap) {
                                        val splitName = jsonObject.getString("formatted_address")

                                        activity.binding!!.getRoot().findViewById<View>(R.id.shimmer_view_dialog).visibility = View.GONE
                                        activity.binding!!.includePlacePicker.llDataFounOnSetOnMap.visibility = View.VISIBLE
                                        activity.binding!!.includePlacePicker.llNoLocationOnSetOnMap.visibility = View.GONE
                                        if (activity.currentEditFocus) {
                                            activity.binding!!.includePlacePicker.markerImage.setImageDrawable(
                                                activity.getResources().getDrawable(
                                                    R.drawable.ic_setmap_source
                                                )
                                            )
                                            activity.binding!!.includePlacePicker.tvPlaceNameOnSetOnMap.text =
                                                activity.mContext.getString(R.string.conf_pickup_loc)
                                            activity.binding!!.includePlacePicker.tvPlaceAddressOnSetOnMapText.text =
                                                activity.mContext.getString(
                                                    R.string.pick_uploc
                                                )
                                            activity.selectedPlaceSetOnMap = splitName
                                            Preferences.save(
                                                activity.mContext,
                                                Preferences.KEY_SOURCE_NAME,
                                                splitName
                                            )
                                        } else {
                                            activity.binding!!.includePlacePicker.markerImage.setImageDrawable(
                                                activity.getResources().getDrawable(
                                                    R.drawable.ic_setmap_destination
                                                )
                                            )
                                            activity.binding!!.includePlacePicker.tvPlaceNameOnSetOnMap.text =
                                                activity.mContext.getString(R.string.cnf_drop)
                                            activity.binding!!.includePlacePicker.tvPlaceAddressOnSetOnMapText.text =
                                                activity.mContext.getString(
                                                    R.string.destination
                                                )
                                            activity.selectedPlaceSetOnMap = splitName
                                            Preferences.save(
                                                activity.mContext,
                                                Preferences.KEY_DESTINATION_NAME,
                                                splitName
                                            )
                                        }
                                        // Update Compose place picker if visible
                                        activity.updatePlacePickerComposeData(
                                            placeName = if (activity.currentEditFocus)
                                                activity.mContext.getString(R.string.conf_pickup_loc)
                                            else activity.mContext.getString(R.string.cnf_drop),
                                            placeAddress = if (activity.currentEditFocus)
                                                activity.mContext.getString(R.string.pick_uploc)
                                            else activity.mContext.getString(R.string.destination)
                                        )
                                    } else {
                                        val splitName = jsonObject.getString("formatted_address")
                                        Preferences.save(
                                            activity.mContext,
                                            Preferences.KEY_CURRENT_LOCATION,
                                            splitName
                                        )
                                        activity.binding!!.includeHomeInitial.editTextSearchInitial!!.setText(activity.getString(R.string.current_location))
                                        activity.binding!!.includeHomeInitial.editTextSearchDestInitial!!.requestFocus()
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
                callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
            }
        }
    }

    private fun callApiOpenStreetGeoCode(
        position: Int,
        isFromResume: Boolean,
        modify: ArrayList<ReverseApiPriority?>,
        isFromSetOnMap: Boolean
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                var lat = ""
                var longt = ""
                if (isFromSetOnMap) {
                    lat = activity.selectedLatSetOnMap.toString()
                    longt = activity.selectedLongSetOnMap.toString()
                } else {
                    lat = Preferences.get(activity, Preferences.KEY_LATITUDE)
                    longt = Preferences.get(activity, Preferences.KEY_LONGITUDE)
                }
                val apiInterface =
                    ApiClient.getOpenStreetClient().create<ApiInterface>(ApiInterface::class.java)
                val local = LocaleHelper.getLanguage(MyApplication.getInstance())

                val resultCall = apiInterface.geoCodeNew("json", lat, longt, local)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())

                            Log.e("DISPLAYNAME===", mObj.getString("display_name"))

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

                                    activity.binding!!.getRoot().findViewById<View>(R.id.shimmer_view_dialog).visibility = View.GONE
                                    activity.binding!!.includePlacePicker.llDataFounOnSetOnMap.visibility = View.VISIBLE
                                    activity.binding!!.includePlacePicker.llNoLocationOnSetOnMap.visibility = View.GONE

                                    if (activity.currentEditFocus) {
                                        activity.binding!!.includePlacePicker.markerImage.setImageDrawable(activity.getResources().getDrawable(R.drawable.ic_setmap_source))
                                        activity.binding!!.includePlacePicker.tvPlaceNameOnSetOnMap.text = splitName
                                        activity.binding!!.includePlacePicker.tvPlaceAddressOnSetOnMapText.text =
                                            activity.mContext.getString(R.string.pick_uploc)
                                        activity.selectedPlaceSetOnMap = splitName
                                        Preferences.save(
                                            activity.mContext,
                                            Preferences.KEY_SOURCE_NAME,
                                            splitName
                                        )


                                        Preferences.save(
                                            activity.mContext,
                                            Preferences.KEY_SOURCE_NAME_SHORT,
                                            ""
                                        )
                                        // Short Name
                                        val nameOnly = mObj.getString("name")
                                        var suburbOrNeighbour = ""
                                        val addressObj =
                                            mObj.optJSONObject("address") // get nested address
                                        if (addressObj != null) {
                                            var road = addressObj.optString("road", "")
                                            val neighbourhood =
                                                addressObj.optString("neighbourhood", "")
                                            val suburb = addressObj.optString("suburb", "")
                                            val state = addressObj.optString("state", "")

                                            if (road.equals("", ignoreCase = true)) {
                                                road = nameOnly
                                            }

                                            if (suburb.equals("", ignoreCase = true)) {
                                                suburbOrNeighbour = neighbourhood
                                            } else if (neighbourhood.equals(
                                                    "",
                                                    ignoreCase = true
                                                )
                                            ) {
                                                suburbOrNeighbour = suburb
                                            }

                                            if (suburbOrNeighbour.equals("", ignoreCase = true)) {
                                                Preferences.save(
                                                    activity.mContext,
                                                    Preferences.KEY_SOURCE_NAME_SHORT,
                                                    splitName
                                                )
                                            } else {
                                                val locationSummary =
                                                    "$road, $suburbOrNeighbour, $state"
                                                Preferences.save(
                                                    activity.mContext,
                                                    Preferences.KEY_SOURCE_NAME_SHORT,
                                                    locationSummary
                                                )
                                            }
                                        } else {
                                            Log.e("LOCATION", "No address object in response")
                                            Preferences.save(
                                                activity.mContext,
                                                Preferences.KEY_SOURCE_NAME_SHORT,
                                                splitName
                                            )
                                        }
                                    } else {
                                        activity.binding!!.includePlacePicker.markerImage.setImageDrawable(activity.getResources().getDrawable(R.drawable.ic_setmap_destination))
                                        activity.binding!!.includePlacePicker.tvPlaceNameOnSetOnMap.text = splitName
                                        activity.binding!!.includePlacePicker.tvPlaceAddressOnSetOnMapText.text =
                                            activity.mContext.getString(R.string.destination)
                                        activity.selectedPlaceSetOnMap = splitName
                                        activity.binding!!.includeFindDriver.textViewDestSearchNew!!.text = splitName
                                        activity.destinationSearchText = splitName
                                        Preferences.save(
                                            activity.mContext,
                                            Preferences.KEY_DESTINATION_NAME,
                                            splitName
                                        )

                                        Preferences.save(
                                            activity.mContext,
                                            Preferences.KEY_DESTINATION_NAME_SHORT,
                                            ""
                                        )
                                        // Short Name
                                        val nameOnly = mObj.getString("name")
                                        var suburbOrNeighbour = ""
                                        val addressObj =
                                            mObj.optJSONObject("address") // get nested address
                                        if (addressObj != null) {
                                            var road = addressObj.optString("road", "")
                                            val neighbourhood =
                                                addressObj.optString("neighbourhood", "")
                                            val suburb = addressObj.optString("suburb", "")
                                            val state = addressObj.optString("state", "")

                                            if (road.equals("", ignoreCase = true)) {
                                                road = nameOnly
                                            }

                                            if (suburb.equals("", ignoreCase = true)) {
                                                suburbOrNeighbour = neighbourhood
                                            } else if (neighbourhood.equals(
                                                    "",
                                                    ignoreCase = true
                                                )
                                            ) {
                                                suburbOrNeighbour = suburb
                                            }

                                            if (suburbOrNeighbour.equals("", ignoreCase = true)) {
                                                Preferences.save(
                                                    activity.mContext,
                                                    Preferences.KEY_DESTINATION_NAME_SHORT,
                                                    splitName
                                                )
                                            } else {
                                                val locationSummary =
                                                    road + ", " + suburbOrNeighbour + ", " + state
                                                Preferences.save(
                                                    activity.mContext,
                                                    Preferences.KEY_DESTINATION_NAME_SHORT,
                                                    locationSummary
                                                )
                                            }
                                        } else {
                                            Log.e("LOCATION", "No address object in response")
                                            Preferences.save(
                                                activity.mContext,
                                                Preferences.KEY_DESTINATION_NAME_SHORT,
                                                splitName
                                            )
                                        }
                                    }
                                    // Update Compose place picker if visible
                                    activity.updatePlacePickerComposeData(
                                        placeName = if (activity.currentEditFocus) splitName
                                            else splitName,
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

                            // callApiFindDriver();
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                    }
                })
            } catch (e: Exception) {
                callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                e.printStackTrace()
            }
        }
    }

    private fun callGeoCodeAterFail(
        linePosition: Int,
        isFromResume: Boolean,
        modify: ArrayList<ReverseApiPriority?>,
        isFromSetOnMap: Boolean
    ) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) {
            println("Position is greater than the list size.")
        } else {
            val mapName = modify.get(updatePosition)!!.mapName
            if (mapName.equals("OPENSTREET", ignoreCase = true)) {
                Log.e("GeoCodeAPI", "OPENSTREET")
                callApiOpenStreetGeoCode(updatePosition, isFromResume, modify, isFromSetOnMap)
            } else if (mapName.equals("GOOGLE", ignoreCase = true)) {
                Log.e("GeoCodeAPI", "GoogleAPI-Home2")
                callGoogleGeoCodeApi(linePosition, isFromResume, modify, isFromSetOnMap)
            } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                callApiOpenStreetGeoCodeSelfServer(
                    updatePosition,
                    isFromResume,
                    modify,
                    isFromSetOnMap
                )
                Log.e("GeoCodeAPI", "SELFAPI")
            }
        }
    }

    private fun callApiOpenStreetGeoCodeSelfServer(
        position: Int,
        isFromResume: Boolean,
        modify: ArrayList<ReverseApiPriority?>,
        isFromSetOnMap: Boolean
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val lat = Preferences.get(activity, Preferences.KEY_LATITUDE)
                val longt = Preferences.get(activity, Preferences.KEY_LONGITUDE)
                val local = LocaleHelper.getLanguage(MyApplication.getInstance())
                val apiInterface =
                    ApiClient.getOpenStreetClient().create<ApiInterface>(ApiInterface::class.java)

                val urlForSelf =
                    "http://157.175.112.169/nominatim/reverse.php?lat=" + lat + "&lon=" + longt + "&zoom=18&format=jsonv2&accept-language=" + local
                val resultCall = apiInterface.getGoogleDirection(urlForSelf)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            if (mObj.has("error")) {
                                callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                            } else {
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

                                        activity.binding!!.getRoot().findViewById<View>(R.id.shimmer_view_dialog).visibility = View.GONE
                                        activity.binding!!.includePlacePicker.llDataFounOnSetOnMap.visibility = View.VISIBLE
                                        activity.binding!!.includePlacePicker.llNoLocationOnSetOnMap.visibility = View.GONE
                                        if (activity.currentEditFocus) {
                                            activity.binding!!.includePlacePicker.markerImage.setImageDrawable(
                                                activity.getResources().getDrawable(
                                                    R.drawable.ic_setmap_source
                                                )
                                            )
                                            activity.binding!!.includePlacePicker.tvPlaceNameOnSetOnMap.text = splitName
                                            activity.binding!!.includePlacePicker.tvPlaceAddressOnSetOnMapText.text =
                                                activity.mContext.getString(
                                                    R.string.pick_uploc
                                                )
                                            activity.selectedPlaceSetOnMap = splitName
                                            Preferences.save(
                                                activity.mContext,
                                                Preferences.KEY_SOURCE_NAME,
                                                splitName
                                            )
                                        } else {
                                            activity.binding!!.includePlacePicker.markerImage.setImageDrawable(
                                                activity.getResources().getDrawable(
                                                    R.drawable.ic_setmap_destination
                                                )
                                            )
                                            activity.binding!!.includePlacePicker.tvPlaceNameOnSetOnMap.text = splitName
                                            activity.binding!!.includePlacePicker.tvPlaceAddressOnSetOnMapText.text =
                                                activity.mContext.getString(
                                                    R.string.destination
                                                )
                                            activity.selectedPlaceSetOnMap = splitName
                                            Preferences.save(
                                                activity.mContext,
                                                Preferences.KEY_DESTINATION_NAME,
                                                splitName
                                            )
                                            activity.binding!!.includeFindDriver.textViewDestSearchNew!!.text = splitName
                                            activity.destinationSearchText = splitName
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
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                    }
                })
            } catch (e: Exception) {
                callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap)
                e.printStackTrace()
            }
        }
    }
}
