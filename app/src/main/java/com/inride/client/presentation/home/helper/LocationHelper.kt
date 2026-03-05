package com.inride.client.presentation.home.helper

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.util.Log
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.inride.client.Models.verifyOTP.ReverseApiPriority
import com.inride.client.common.Preferences
import com.inride.client.presentation.home.repository.LocationRepository
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LocationHelper(
    private val context: Context,
    private val locationRepository: LocationRepository
) {

    var currentLatitude: Double = 0.0
    var currentLongitude: Double = 0.0

    fun showLocation(mMap: GoogleMap?, isMoving: Boolean) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        mMap?.isMyLocationEnabled = true
    }

    fun showCurrentLocationAndCenter(mMap: GoogleMap?, zoomLevel: Float = 16f, durationMs: Int = 800) {
        if (Preferences.get(context, Preferences.KEY_LATITUDE).isNotEmpty()) {
            currentLatitude = Preferences.get(context, Preferences.KEY_LATITUDE).toDouble()
            currentLongitude = Preferences.get(context, Preferences.KEY_LONGITUDE).toDouble()
        }
        val currentLocation = LatLng(currentLatitude, currentLongitude)
        mMap?.moveCamera(CameraUpdateFactory.newLatLng(currentLocation))
        mMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, zoomLevel), durationMs, null)
    }

    fun filterReverseGeoCode(
        isFromWhereToScreen: Boolean,
        isFromSetOnMap: Boolean,
        latitude: Double,
        longitude: Double,
        onResult: (String, String) -> Unit
    ) {
        val gson = Gson()
        val geoCodeSequenceData = Preferences.get(context, Preferences.KEY_Reverse_SEQUANCE)
        if (geoCodeSequenceData.isNotEmpty()) {
            val reversePriorityListType = object : TypeToken<ArrayList<ReverseApiPriority?>>() {}.type
            val modify = gson.fromJson<ArrayList<ReverseApiPriority?>>(geoCodeSequenceData, reversePriorityListType)
            if (modify.size > 0) {
                val mapName = modify[0]!!.mapName
                var urlToCall = modify[0]!!.info.url
                when {
                    mapName.equals("GOOGLE", ignoreCase = true) -> {
                        val googleKey = Preferences.get(context, Preferences.KEY_GOOGLE_MAP_KEY)
                        urlToCall = "${urlToCall}latlng=$latitude,$longitude&key=$googleKey"
                        callReverseGeocode("GOOGLE", urlToCall, 0, modify, onResult)
                    }
                    mapName.equals("OPENSTREET", ignoreCase = true) -> {
                        urlToCall = "${urlToCall}lat=$latitude&lon=$longitude&format=json"
                        callReverseGeocode("OPENSTREET", urlToCall, 0, modify, onResult)
                    }
                    mapName.equals("SELFSERVER", ignoreCase = true) -> {
                        urlToCall = "${urlToCall}lat=$latitude&lon=$longitude"
                        callReverseGeocode("SELF", urlToCall, 0, modify, onResult)
                    }
                }
            }
        }
    }

    private fun callReverseGeocode(
        type: String,
        url: String,
        linePosition: Int,
        modify: ArrayList<ReverseApiPriority?>,
        onResult: (String, String) -> Unit
    ) {
        val call = when (type) {
            "GOOGLE" -> locationRepository.reverseGeocodeGoogle(url)
            else -> locationRepository.reverseGeocode(url)
        }
        call.enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                try {
                    val body = response.body() ?: return
                    Log.i("LocationHelper-Geocode", "Response: $body")
                    // Parse address from response
                    // onResult(placeName, fullAddress)
                } catch (e: Exception) {
                    e.printStackTrace()
                    callReverseGeocodeAfterFail(linePosition, modify, onResult)
                }
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                t.printStackTrace()
                callReverseGeocodeAfterFail(linePosition, modify, onResult)
            }
        })
    }

    private fun callReverseGeocodeAfterFail(
        linePosition: Int,
        modify: ArrayList<ReverseApiPriority?>,
        onResult: (String, String) -> Unit
    ) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) {
            Log.w("LocationHelper", "All reverse geocode providers failed")
            return
        }
        val mapName = modify[updatePosition]!!.mapName
        val urlToCall = modify[updatePosition]!!.info.url
        when {
            mapName.equals("GOOGLE", ignoreCase = true) -> {
                callReverseGeocode("GOOGLE", urlToCall, updatePosition, modify, onResult)
            }
            mapName.equals("OPENSTREET", ignoreCase = true) -> {
                callReverseGeocode("OPENSTREET", urlToCall, updatePosition, modify, onResult)
            }
            mapName.equals("SELFSERVER", ignoreCase = true) -> {
                callReverseGeocode("SELF", urlToCall, updatePosition, modify, onResult)
            }
        }
    }
}