package com.inride.client.presentation.home.helper

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.inride.client.Models.searchSelf.SelfServerSearchModel
import com.inride.client.Models.verifyOTP.ReverseApiPriority
import com.inride.client.R
import com.inride.client.adapters.GoogleMapAutocompleteAdapter
import com.inride.client.adapters.SelfSearchAutocompleteAdapter
import com.inride.client.common.Preferences
import com.inride.client.presentation.home.repository.SearchRepository
import com.inride.client.responseModel.autocompleteResponse.PlacesAutocompleteResponse
import com.inride.client.responseModel.autocompleteResponse.Prediction
import com.inride.client.Utils.MyApplication
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SearchManager(
    private val context: Context,
    private val searchRepository: SearchRepository
) {

    fun filterSearchAutocomplete(
        searchKey: String?,
        sourceType: String?,
        recyclerAutoCompleteSearch: RecyclerView?
    ) {
        val gson = Gson()
        val geoCodeSequenceData = Preferences.get(context, Preferences.KEY_SEARCH_SEQUANCE)
        if (geoCodeSequenceData.isNotEmpty()) {
            val reversePriorityListType = object : TypeToken<ArrayList<ReverseApiPriority?>>() {}.type
            val modify = gson.fromJson<ArrayList<ReverseApiPriority?>>(geoCodeSequenceData, reversePriorityListType)
            if (modify.size > 0) {
                val mapName = modify[0]!!.mapName
                var urlToCall = modify[0]!!.info.url
                when {
                    mapName.equals("ONPREMISES", ignoreCase = true) -> {
                        urlToCall = "$urlToCall$searchKey"
                        callSearchOpenPremises(0, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
                    }
                    mapName.equals("GOOGLE", ignoreCase = true) -> {
                        val lat = Preferences.get(context, Preferences.KEY_LATITUDE)
                        val longt = Preferences.get(context, Preferences.KEY_LONGITUDE)
                        val language = Preferences.get(context, Preferences.KEY_LANGUAGE)
                        val googleMapKey = Preferences.get(context, Preferences.KEY_GOOGLE_MAP_KEY)
                        val location = "$lat,$longt"
                        urlToCall = "${urlToCall}input=$searchKey&location=$location&radius=100&language=$language&key=$googleMapKey"
                        callGoogleMapAutoComplete(0, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
                    }
                    mapName.equals("SELFSERVER", ignoreCase = true) -> {
                        urlToCall = "$urlToCall$searchKey"
                        callSearchSelfServer(0, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
                    }
                }
            }
        }
    }

    private fun callSearchOpenPremises(
        position: Int,
        modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?,
        sourceType: String?,
        recyclerAutoCompleteSearch: RecyclerView?
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            searchRepository.searchOpenPremises(urlToCall).enqueue(object : Callback<JsonArray?> {
                override fun onResponse(call: Call<JsonArray?>, response: Response<JsonArray?>) {
                    try {
                        val jsonArray = JSONArray(response.body().toString())
                        val selfServerSearchList = ArrayList<SelfServerSearchModel?>()
                        for (i in 0 until jsonArray.length()) {
                            val jsonObject = jsonArray.getJSONObject(i)
                            val model = SelfServerSearchModel()
                            model.setAddress_name(jsonObject.getString("display_name"))
                            model.setLat(jsonObject.getString("lat"))
                            model.setLon(jsonObject.getString("lon"))
                            selfServerSearchList.add(model)
                        }
                        recyclerAutoCompleteSearch?.adapter = SelfSearchAutocompleteAdapter(context, selfServerSearchList, sourceType)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        callSearchAfterFail(position, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
                    }
                }

                override fun onFailure(call: Call<JsonArray?>, t: Throwable) {
                    Toast.makeText(context, context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                    callSearchAfterFail(position, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            callSearchAfterFail(position, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
        }
    }

    private fun callSearchSelfServer(
        position: Int,
        modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?,
        sourceType: String?,
        recyclerAutoCompleteSearch: RecyclerView?
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            searchRepository.searchSelfServer(urlToCall).enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    try {
                        val selfServerSearchList = ArrayList<SelfServerSearchModel?>()
                        val mObj = JSONObject(response.body().toString())
                        val jsonArray = mObj.getJSONArray("data")
                        for (i in 0 until jsonArray.length()) {
                            val jsonObject = jsonArray.getJSONObject(i)
                            val model = SelfServerSearchModel()
                            model.setAddress_name(jsonObject.getString("display_name"))
                            model.setLat(jsonObject.getString("lat"))
                            model.setLon(jsonObject.getString("lon"))
                            selfServerSearchList.add(model)
                        }
                        recyclerAutoCompleteSearch?.adapter = SelfSearchAutocompleteAdapter(context, selfServerSearchList, sourceType)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        callSearchAfterFail(position, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    t.printStackTrace()
                    Toast.makeText(context, context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                    callSearchAfterFail(position, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            callSearchAfterFail(position, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
        }
    }

    private fun callGoogleMapAutoComplete(
        linePosition: Int,
        modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?,
        sourceType: String?,
        recyclerAutoCompleteSearch: RecyclerView?
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            searchRepository.searchGoogleAutoComplete(urlToCall).enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    try {
                        val mObj = JSONObject(response.body().toString())
                        val placesResponse = GsonBuilder().create().fromJson(
                            mObj.toString(),
                            PlacesAutocompleteResponse::class.java
                        )
                        recyclerAutoCompleteSearch?.adapter = GoogleMapAutocompleteAdapter(
                            context,
                            placesResponse.predictions as ArrayList<Prediction?>?,
                            sourceType
                        )
                    } catch (e: Exception) {
                        callSearchAfterFail(linePosition, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    t.printStackTrace()
                    callSearchAfterFail(linePosition, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
                }
            })
        } catch (e: Exception) {
            callSearchAfterFail(linePosition, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
            e.printStackTrace()
        }
    }

    private fun callSearchAfterFail(
        linePosition: Int,
        modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?,
        sourceType: String?,
        recyclerAutoCompleteSearch: RecyclerView?
    ) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) return
        val mapName = modify[updatePosition]!!.mapName
        when {
            mapName.equals("ONPREMISES", ignoreCase = true) -> callSearchOpenPremises(updatePosition, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
            mapName.equals("GOOGLE", ignoreCase = true) -> callGoogleMapAutoComplete(updatePosition, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
            mapName.equals("SELFSERVER", ignoreCase = true) -> callSearchSelfServer(updatePosition, modify, urlToCall, sourceType, recyclerAutoCompleteSearch)
        }
    }
}