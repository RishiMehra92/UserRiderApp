package com.inride.client.data.repository

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority
import com.inride.client.data.remote.ApiServiceNew
import com.inride.client.data.remote.GoogleMapsApiService
import com.inride.client.data.remote.response.autocompleteResponse.PlacesAutocompleteResponse
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

/**
 * Repository for address search autocomplete in AddSavedPlaceActivityNew.
 *
 * Supports priority-based search providers: ONPREMISES, GOOGLE, SELFSERVER.
 * Falls back to next provider on failure.
 */
class SavedPlaceSearchRepository @Inject constructor(
    private val apiServiceNew: ApiServiceNew,
    private val googleMapsApiService: GoogleMapsApiService
) {
    companion object {
        private const val TAG = "SavedPlaceSearchRepo"
    }

    /**
     * Sealed class representing a search result item (unified for all providers).
     */
    sealed class SearchResult {
        data class GoogleResult(val prediction: Prediction) : SearchResult()
        data class SelfServerResult(val model: SelfServerSearchModel) : SearchResult()
    }

    /**
     * Execute search using the priority-based provider chain.
     * Returns list of [SearchResult] or empty list on failure.
     */
    suspend fun searchAddress(
        searchKey: String,
        searchSequenceJson: String,
        lat: String,
        lng: String,
        language: String,
        googleMapKey: String
    ): List<SearchResult> {
        if (searchSequenceJson.isEmpty()) return emptyList()

        val gson = Gson()
        val type = object : TypeToken<ArrayList<ReverseApiPriority>>() {}.type
        val priorities: ArrayList<ReverseApiPriority> = try {
            gson.fromJson(searchSequenceJson, type)
        } catch (e: Exception) {
            return emptyList()
        }

        if (priorities.isEmpty()) return emptyList()

        Log.d(TAG, "searchAddress: key='$searchKey', priorities=${priorities.size}")

        // Try each provider in priority order, fallback on failure
        for (priority in priorities) {
            val mapName = priority.mapName ?: continue
            val baseUrl = priority.info?.url ?: continue

            Log.d(TAG, "Trying provider: $mapName, baseUrl=$baseUrl")

            try {
                val results = when {
                    mapName.equals("ONPREMISES", ignoreCase = true) -> {
                        searchOpenPremises(baseUrl + searchKey)
                    }
                    mapName.equals("GOOGLE", ignoreCase = true) -> {
                        val location = "$lat,$lng"
                        val fullUrl = "${baseUrl}input=$searchKey&location=$location&radius=100&language=$language&key=$googleMapKey"
                        searchGoogle(fullUrl)
                    }
                    mapName.equals("SELFSERVER", ignoreCase = true) -> {
                        searchSelfServer(baseUrl + searchKey)
                    }
                    else -> continue
                }

                if (results.isNotEmpty()) return results
            } catch (e: Exception) {
                // Fallback to next provider
                continue
            }
        }

        return emptyList()
    }

    private suspend fun searchOpenPremises(url: String): List<SearchResult> {
        Log.d(TAG, "searchOpenPremises: url=$url")
        val response = apiServiceNew.searchAutoCompleteOpenPremises(url)
        if (!response.isSuccessful || response.body() == null) {
            Log.e(TAG, "searchOpenPremises failed: code=${response.code()}")
            return emptyList()
        }

        val jsonArray = JSONArray(response.body().toString())
        val results = mutableListOf<SearchResult>()

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val model = SelfServerSearchModel().apply {
                address_name = obj.optString("display_name", "")
                lat = obj.optString("lat", "")
                lon = obj.optString("lon", "")
            }
            results.add(SearchResult.SelfServerResult(model))
        }

        return results
    }

    /**
     * Resolve Google Place ID to lat/lng coordinates via Place Details API.
     * Returns Pair(lat, lng) or null on failure.
     */
    suspend fun resolveGooglePlaceDetails(placeId: String, googleMapKey: String): Pair<Double, Double>? {
        Log.d(TAG, "resolveGooglePlaceDetails: placeId=$placeId")
        return try {
            val response = googleMapsApiService.getGooglePlaceApi(placeId, googleMapKey)
            if (!response.isSuccessful || response.body() == null) {
                Log.e(TAG, "resolveGooglePlaceDetails failed: code=${response.code()}")
                return null
            }

            val json = JSONObject(response.body().toString())
            val result = json.optJSONObject("result") ?: return null
            val geometry = result.optJSONObject("geometry") ?: return null
            val location = geometry.optJSONObject("location") ?: return null

            val lat = location.optDouble("lat", 0.0)
            val lng = location.optDouble("lng", 0.0)
            if (lat != 0.0 && lng != 0.0) Pair(lat, lng) else null
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun searchGoogle(url: String): List<SearchResult> {
        Log.d(TAG, "searchGoogle: url=$url")
        val response = apiServiceNew.searchAutoComplete(url)
        if (!response.isSuccessful || response.body() == null) {
            Log.e(TAG, "searchGoogle failed: code=${response.code()}")
            return emptyList()
        }

        val mObj = JSONObject(response.body().toString())
        val placesResponse = GsonBuilder().create()
            .fromJson(mObj.toString(), PlacesAutocompleteResponse::class.java)

        val results = placesResponse.predictions?.map { prediction ->
            SearchResult.GoogleResult(prediction)
        } ?: emptyList()
        Log.d(TAG, "searchGoogle: found ${results.size} results")
        return results
    }

    private suspend fun searchSelfServer(url: String): List<SearchResult> {
        Log.d(TAG, "searchSelfServer: url=$url")
        val response = apiServiceNew.searchAutoComplete(url)
        if (!response.isSuccessful || response.body() == null) {
            Log.e(TAG, "searchSelfServer failed: code=${response.code()}")
            return emptyList()
        }

        val mObj = JSONObject(response.body().toString())
        val jsonArray = mObj.optJSONArray("data") ?: return emptyList()
        val results = mutableListOf<SearchResult>()

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val model = SelfServerSearchModel().apply {
                address_name = obj.optString("display_name", "")
                lat = obj.optString("lat", "")
                lon = obj.optString("lon", "")
            }
            results.add(SearchResult.SelfServerResult(model))
        }

        return results
    }
}
