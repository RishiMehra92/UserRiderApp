package com.inride.client.presentation.home.repository

import android.content.Context
import android.util.Log
import com.inride.client.common.Preferences
import com.inride.client.retrofit.ApiClient
import com.inride.client.retrofit.ApiInterface
import com.google.gson.JsonObject
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationRepository @Inject constructor() {

    private val apiInterface: ApiInterface by lazy {
        ApiClient.getClient().create(ApiInterface::class.java)
    }

    private val googleApiInterface: ApiInterface by lazy {
        ApiClient.getGoogleMapClient().create(ApiInterface::class.java)
    }

    fun callGoogleDirection(url: String): Call<JsonObject> {
        return googleApiInterface.getGoogleDirection(url)
    }

    fun callOpenStreetPolyline(url: String): Call<JsonObject> {
        return apiInterface.getOpenStreetDirection(url)
    }

    fun callSelfDirection(url: String): Call<JsonObject> {
        return apiInterface.getSelfDirection(url)
    }

    fun reverseGeocode(url: String): Call<JsonObject> {
        return apiInterface.reverseGeocode(url)
    }

    fun reverseGeocodeGoogle(url: String): Call<JsonObject> {
        return googleApiInterface.reverseGeocode(url)
    }

    fun getCityOnSetOnMap(context: Context, lat: Double, lng: Double): Call<JsonObject> {
        val params = HashMap<String, String>().apply {
            put("latitude", lat.toString())
            put("longitude", lng.toString())
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
        }
        return apiInterface.getCityOnSetOnMap(params)
    }
}