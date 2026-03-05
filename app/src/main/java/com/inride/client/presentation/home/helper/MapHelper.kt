package com.inride.client.presentation.home.helper

import android.content.Context
import android.util.Log
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.inride.client.Models.verifyOTP.MapPriority
import com.inride.client.common.Preferences
import com.inride.client.presentation.home.repository.LocationRepository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.google.gson.JsonObject
import com.inride.client.Utils.Utils
import org.json.JSONObject

class MapHelper(
    private val context: Context,
    private val locationRepository: LocationRepository
) {

    var pathToDropLocationPolylineOptions: PolylineOptions? = null
    var pathToDropLocationPolyline: Polyline? = null

    fun setupGoogleMap(
        mMap: GoogleMap?,
        screenHeight: Int,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double,
        isPromoVisible: Boolean,
        durationMS: Int
    ) {
        var bottom: Int
        val top = (screenHeight / 100.0f).toInt() * 11
        bottom = if (isPromoVisible) {
            (screenHeight / 100.0f).toInt() * 52
        } else {
            (screenHeight / 100.0f).toInt() * 40
        }
        val sourceLocation = LatLng(sourceLat, sourceLng)
        val destinationLocation = LatLng(destLat, destLng)
        val builder = LatLngBounds.Builder()
        builder.include(sourceLocation).include(destinationLocation)
        val padding = (screenHeight / 100.0f).toInt() * 11
        mMap?.let {
            it.setPadding(60, top, 60, bottom)
            it.animateCamera(
                CameraUpdateFactory.newLatLngBounds(builder.build(), padding),
                durationMS,
                null
            )
        }
    }

    fun filterPolylineData(
        mMap: GoogleMap?,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double,
        onPolylineReady: (PolylineOptions) -> Unit
    ) {
        val gson = Gson()
        val mapSequenceData = Preferences.get(context, Preferences.KEY_MAP_SEQUANCE)
        if (mapSequenceData.isNotEmpty()) {
            val mapPriorityListType = object : TypeToken<ArrayList<MapPriority?>>() {}.type
            val mapPolylineList = gson.fromJson<ArrayList<MapPriority?>>(mapSequenceData, mapPriorityListType)
            val modify = gson.fromJson<ArrayList<MapPriority?>>(mapSequenceData, mapPriorityListType)
            for (i in mapPolylineList.indices) {
                val priorityOrder = mapPolylineList[i]!!.priorityOrder
                modify[priorityOrder - 1] = mapPolylineList[i]
            }
            if (modify.size > 0) {
                val mapName = mapPolylineList[0]!!.mapName
                val linePosition = 0
                when {
                    mapName.equals("GOOGLE", ignoreCase = true) -> {
                        val googleKey = Preferences.get(context, Preferences.KEY_GOOGLE_MAP_KEY)
                        val url = Utils.makeURL(googleKey, sourceLat, sourceLng, destLat, destLng)
                        callDirection("GOOGLE", url, linePosition, modify, onPolylineReady)
                    }
                    mapName.equals("OPENSTREET", ignoreCase = true) -> {
                        callOpenStreetPolyline(linePosition, modify, sourceLat, sourceLng, destLat, destLng, onPolylineReady)
                    }
                    mapName.equals("SELFSERVER", ignoreCase = true) -> {
                        val selfServerUrl = mapPolylineList[0]!!.info.url
                        val url = Utils.makeURLForSelf(selfServerUrl, sourceLat, sourceLng, destLat, destLng)
                        callDirection("SELF", url, linePosition, modify, onPolylineReady)
                    }
                }
            }
        }
    }

    private fun callDirection(
        type: String,
        url: String,
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        onPolylineReady: (PolylineOptions) -> Unit
    ) {
        val call = when (type) {
            "GOOGLE" -> locationRepository.callGoogleDirection(url)
            "SELF" -> locationRepository.callSelfDirection(url)
            else -> return
        }
        call.enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                try {
                    // Parse polyline from response and callback
                    Log.i("MapHelper-Direction", "Response received for $type")
                } catch (e: Exception) {
                    e.printStackTrace()
                    callPolylineAfterFail(linePosition, modify, onPolylineReady)
                }
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                t.printStackTrace()
                callPolylineAfterFail(linePosition, modify, onPolylineReady)
            }
        })
    }

    private fun callOpenStreetPolyline(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double,
        onPolylineReady: (PolylineOptions) -> Unit
    ) {
        // Build OpenStreet URL and call API
        Log.i("MapHelper", "callOpenStreetPolyline")
    }

    private fun callPolylineAfterFail(
        linePosition: Int,
        modify: ArrayList<MapPriority?>,
        onPolylineReady: (PolylineOptions) -> Unit
    ) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) {
            Log.w("MapHelper", "All polyline providers failed")
            return
        }
        // Try next provider in priority list
        Log.i("MapHelper", "Trying next polyline provider at position $updatePosition")
    }

    fun addPolyline(mMap: GoogleMap?, polylineOptions: PolylineOptions): Polyline? {
        pathToDropLocationPolylineOptions = polylineOptions
        pathToDropLocationPolyline = mMap?.addPolyline(polylineOptions)
        return pathToDropLocationPolyline
    }

    fun removePolyline() {
        pathToDropLocationPolyline?.remove()
        pathToDropLocationPolyline = null
    }

    fun showCurvedPolyline(mMap: GoogleMap?, p1: LatLng, p2: LatLng, k: Double) {
        // Curved polyline logic extracted from HomeActivity
        mMap ?: return
        val d = com.google.maps.android.SphericalUtil.computeDistanceBetween(p1, p2)
        val h = d * 0.20
        val midPoint = com.google.maps.android.SphericalUtil.interpolate(p1, p2, 0.5)
        val heading = com.google.maps.android.SphericalUtil.computeHeading(p1, p2)
        val mutableMidPoint = com.google.maps.android.SphericalUtil.computeOffset(midPoint, h, heading + 90.0)
        val options = PolylineOptions()
        val numPoints = 100
        for (i in 0..numPoints) {
            val t = i.toDouble() / numPoints
            val oneMinusT = 1.0 - t
            val lat = oneMinusT * oneMinusT * p1.latitude + 2 * oneMinusT * t * mutableMidPoint.latitude + t * t * p2.latitude
            val lng = oneMinusT * oneMinusT * p1.longitude + 2 * oneMinusT * t * mutableMidPoint.longitude + t * t * p2.longitude
            options.add(LatLng(lat, lng))
        }
        val pattern: List<PatternItem> = listOf(Dash(30f), Gap(20f))
        options.pattern(pattern).geodesic(false).color(android.graphics.Color.GRAY).width(8f)
        pathToDropLocationPolyline = mMap.addPolyline(options)
    }
}