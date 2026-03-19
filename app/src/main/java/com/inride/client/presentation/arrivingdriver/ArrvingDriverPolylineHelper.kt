//package com.inride.client.presentation.arrivingdriver
//
//import android.content.Context
//import android.location.Location
//import android.util.Log
//import android.widget.Toast
//import androidx.core.content.ContextCompat
//import com.google.android.gms.maps.CameraUpdateFactory
//import com.google.android.gms.maps.GoogleMap
//import com.google.android.gms.maps.model.LatLng
//import com.google.android.gms.maps.model.LatLngBounds
//import com.google.android.gms.maps.model.Marker
//import com.google.android.gms.maps.model.Polyline
//import com.google.android.gms.maps.model.PolylineOptions
//import com.google.gson.Gson
//import com.google.gson.JsonObject
//import com.google.gson.reflect.TypeToken
//import com.inride.client.core.base.BaseActivity
//import com.inride.client.core.util.LocaleHelper
//import com.inride.client.domain.models.EngagementStatus
//import com.inride.client.domain.models.verifyOTP.MapPriority
//import com.inride.client.R
//import com.inride.client.core.util.MyApplication
//import com.inride.client.core.util.Utils
//import com.inride.client.core.common.Preferences
//import com.inride.client.core.network.retrofit.ApiClient
//import com.inride.client.core.network.retrofit.ApiInterface
//import org.json.JSONObject
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class ArrvingDriverPolylineHelper(
//    private val activity: ArrvingDriverActivityNew
//) {
//    private val TAG = "ArrvingPolyline"
//    private var pathToDropLocationPolylineOptions: PolylineOptions? = null
//    var pathToDropLocationPolyline: Polyline? = null
//
//    // ==================== Without Animation ====================
//
//    fun filterPolylineData(
//        type: String,
//        driverLatLng: LatLng,
//        source: LatLng,
//        destination: LatLng,
//        isZoomPerform: Boolean
//    ) {
//        val mapSequenceData = Preferences.get(activity, Preferences.KEY_MAP_SEQUANCE)
//        val modify: ArrayList<MapPriority> = activity.parseMapSequence(mapSequenceData) ?: return
//
//        if (modify.size > 0) {
//            val mapName = modify[0].mapName ?: ""
//            when {
//                mapName.equals("GOOGLE", ignoreCase = true) ->
//                    callGoogleDirection(0, modify, type, driverLatLng, source, destination, isZoomPerform)
//                mapName.equals("OPENSTREET", ignoreCase = true) ->
//                    callApiOpenStreetPolyline(0, modify, type, driverLatLng, source, destination, isZoomPerform)
//                mapName.equals("SELFSERVER", ignoreCase = true) ->
//                    callSelfDirection(0, modify, type, driverLatLng, source, destination, isZoomPerform)
//            }
//        }
//    }
//
//    private fun callPolylineAfterFail(
//        linePosition: Int,
//        modify: ArrayList<MapPriority>,
//        type: String,
//        driverLatLng: LatLng,
//        source: LatLng,
//        destination: LatLng,
//        isZoomPerform: Boolean
//    ) {
//        val updatePosition = linePosition + 1
//        if (updatePosition >= modify.size) return
//        val mapName = modify[updatePosition].mapName
//        when {
//            mapName.equals("GOOGLE", ignoreCase = true) ->
//                callGoogleDirection(updatePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//            mapName.equals("OPENSTREET", ignoreCase = true) ->
//                callApiOpenStreetPolyline(updatePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//            mapName.equals("SELFSERVER", ignoreCase = true) ->
//                callSelfDirection(updatePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//        }
//    }
//
//    private fun setupMarkersAndGetPolyCoords(
//        driverLatLng: LatLng,
//        source: LatLng,
//        destination: LatLng,
//        isZoomPerform: Boolean
//    ): Pair<String, String>? {
//        val mMap = activity.mMap ?: return null
//        val vm = activity
//
//        activity.clearCustomerMarkers()
//        when (vm.currentStatus) {
//            EngagementStatus.ACCEPTED.ordinal -> {
//                activity.addCustomerMarker(activity.addCustomerPointA(mMap, source), "acceptedSource")
//            }
//            EngagementStatus.RIDE_ON_RIDE.ordinal -> {
//                activity.addCustomerMarker(activity.addCustomerPointA(mMap, source), "acceptedSource")
//            }
//            EngagementStatus.ARRIVED.ordinal -> {
//                activity.addCustomerMarker(activity.addCustomerPointA(mMap, source), "arrivedSource")
//                activity.addCustomerMarker(activity.addCustomerPointB(mMap, destination), "arrivedDestination")
//            }
//            else -> {
//                activity.addCustomerMarker(activity.addCustomerPointB(mMap, destination), "destination")
//            }
//        }
//
//        val driverMarkerPos = if (!isZoomPerform) vm.moveCarCurrentSource ?: driverLatLng else driverLatLng
//        val tag = if (!isZoomPerform) "1183" else "1186"
//        val driverMarker = activity.getAssignedDriverCarMarkerOptions(tag, driverMarkerPos)
//        activity.driverLocationMarker = driverMarker
//        activity.addCustomerMarker(driverMarker, "driverMarker")
//
//        val prevLoc = Location("service Provider").apply {
//            latitude = destination.latitude
//            longitude = destination.longitude
//        }
//        val newLoc = Location("service Provider").apply {
//            latitude = source.latitude
//            longitude = source.longitude
//        }
//        driverMarker.rotation = prevLoc.bearingTo(newLoc)
//
//        val (polySrc, polyDst) = vm.getPolylineSourceDest(driverLatLng, source, destination)
//        return "${polySrc.latitude},${polySrc.longitude}" to "${polyDst.latitude},${polyDst.longitude}"
//    }
//
//    private fun drawPolylineOnMap(
//        points: List<LatLng>,
//        isZoomPerform: Boolean,
//        currentStatus: Int,
//        screenHeight: Int
//    ) {
//        val mMap = activity.mMap ?: return
//        try {
//            pathToDropLocationPolyline?.remove()
//            pathToDropLocationPolylineOptions = PolylineOptions().apply {
//                val color = if (currentStatus == 2)
//                    ContextCompat.getColor(activity, R.color.dark_blue)
//                else
//                    ContextCompat.getColor(activity, R.color.blue_new)
//                color(color)
//                geodesic(true)
//                zIndex(0f)
//                width(10f)
//                points.forEach { add(it) }
//            }
//            pathToDropLocationPolyline?.remove()
//            pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions!!)
//
//            if (isZoomPerform && points.isNotEmpty()) {
//                val builder = LatLngBounds.Builder()
//                builder.include(points.first()).include(points.last())
//                val padding = (screenHeight / 100.0f * 15).toInt()
//                mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null)
//            }
//        } catch (e: Exception) {
//            Log.e(TAG, "drawPolylineOnMap error", e)
//        }
//    }
//
//    // OpenStreet Direction
//    private fun callApiOpenStreetPolyline(
//        linePosition: Int,
//        modify: ArrayList<MapPriority>,
//        type: String,
//        driverLatLng: LatLng,
//        source: LatLng,
//        destination: LatLng,
//        isZoomPerform: Boolean
//    ) {
//        if (!MyApplication.getInstance().isOnline()) return
//        try {
//            val coords = setupMarkersAndGetPolyCoords(driverLatLng, source, destination, isZoomPerform) ?: return
//            val vm = activity
//            val (polySrc, polyDst) = vm.getPolylineSourceDest(driverLatLng, source, destination)
//
//            val apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface::class.java)
//            val resultCall = apiInterface.createPolyLine(
//                "${polySrc.longitude}", "${polySrc.latitude}",
//                "${polyDst.longitude}", "${polyDst.latitude}",
//                "false", "polyline", "true"
//            )
//            resultCall.enqueue(object : Callback<JsonObject> {
//                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
//                    try {
//                        if (response.code() == 400) {
//                            callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                            return
//                        }
//                        val points = Utils.getLatLngListFromOSM(response.body().toString())
//                        if (points.isNotEmpty()) {
//                            activity.runOnUiThread {
//                                drawPolylineOnMap(points, isZoomPerform, vm.currentStatus, activity.screenHeight)
//                            }
//                        } else {
//                            callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                        }
//                    } catch (e: Exception) {
//                        Log.e(TAG, "OpenStreet polyline error", e)
//                        callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                    }
//                }
//                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
//                    Log.e("PolylineHelper","API Failure Polyline: ${t.message}")
//                    callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                }
//            })
//        } catch (e: Exception) {
//            Log.e(TAG, "callApiOpenStreetPolyline error", e)
//        }
//    }
//
//    // Google Direction
//    private fun callGoogleDirection(
//        linePosition: Int,
//        modify: ArrayList<MapPriority>,
//        type: String,
//        driverLatLng: LatLng,
//        source: LatLng,
//        destination: LatLng,
//        isZoomPerform: Boolean
//    ) {
//        if (!MyApplication.getInstance().isOnline()) return
//        try {
//            setupMarkersAndGetPolyCoords(driverLatLng, source, destination, isZoomPerform) ?: return
//            val vm = activity
//            val (polySrc, polyDst) = vm.getPolylineSourceDest(driverLatLng, source, destination)
//
//            val googleKey = Preferences.get(activity, Preferences.KEY_GOOGLE_MAP_KEY)
//            val urlToPass = Utils.makeURL(googleKey, polySrc.latitude, polySrc.longitude, polyDst.latitude, polyDst.longitude)
//            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
//            val resultCall = apiInterface.getGoogleDirection(urlToPass)
//
//            resultCall.enqueue(object : Callback<JsonObject> {
//                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
//                    try {
//                        if (response.code() == 400) {
//                            callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                            return
//                        }
//                        val json = JSONObject(response.body().toString())
//                        val routeArray = json.getJSONArray("routes")
//                        if (routeArray.length() > 0) {
//                            val routes = routeArray.getJSONObject(0)
//                            val encodedString = routes.getJSONObject("overview_polyline").getString("points")
//                            val points = Utils.decodePoly(encodedString)
//                            if (points.isNotEmpty()) {
//                                activity.runOnUiThread {
//                                    drawPolylineOnMap(points, isZoomPerform, vm.currentStatus, activity.screenHeight)
//                                }
//                            } else {
//                                callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                            }
//                        } else {
//                            callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                        }
//                    } catch (e: Exception) {
//                        Log.e(TAG, "Google direction error", e)
//                        callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                    }
//                }
//                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
//                    callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                }
//            })
//        } catch (e: Exception) {
//            Log.e(TAG, "callGoogleDirection error", e)
//            callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//        }
//    }
//
//    // Self Server Direction
//    private fun callSelfDirection(
//        linePosition: Int,
//        modify: ArrayList<MapPriority>,
//        type: String,
//        driverLatLng: LatLng,
//        source: LatLng,
//        destination: LatLng,
//        isZoomPerform: Boolean
//    ) {
//        if (!MyApplication.getInstance().isOnline()) return
//        try {
//            setupMarkersAndGetPolyCoords(driverLatLng, source, destination, isZoomPerform) ?: return
//            val vm = activity
//            val (polySrc, polyDst) = vm.getPolylineSourceDest(driverLatLng, source, destination)
//
//            val selfServerUrl = modify[linePosition].info.url
//            val urlToPass = Utils.makeURLForSelf(selfServerUrl, polySrc.latitude, polySrc.longitude, polyDst.latitude, polyDst.longitude)
//            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
//            val resultCall = apiInterface.getGoogleDirection(urlToPass)
//
//            resultCall.enqueue(object : Callback<JsonObject> {
//                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
//                    try {
//                        if (response.code() != 200) {
//                            callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                            return
//                        }
//                        val jsonObject = JSONObject(response.body().toString())
//                        if (jsonObject.has("features")) {
//                            val featuresArray = jsonObject.getJSONArray("features")
//                            if (featuresArray.length() > 0) {
//                                val points = Utils.extractLatLngFromSelfServer(response.body().toString())
//                                if (points.isNotEmpty()) {
//                                    activity.runOnUiThread {
//                                        drawPolylineOnMap(points, isZoomPerform, vm.currentStatus, activity.screenHeight)
//                                    }
//                                } else {
//                                    callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                                }
//                            } else {
//                                callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                            }
//                        } else {
//                            callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                        }
//                    } catch (e: Exception) {
//                        Log.e(TAG, "Self direction error", e)
//                        callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                    }
//                }
//                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
//                    callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//                }
//            })
//        } catch (e: Exception) {
//            Log.e(TAG, "callSelfDirection error", e)
//            callPolylineAfterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform)
//        }
//    }
//
//    // ==================== With Animation ====================
//
//    fun animateFilterPolylineData(
//        type: String,
//        pastLatLong: LatLng,
//        currentLatLong: LatLng,
//        driverLatLng: LatLng,
//        source: LatLng,
//        destination: LatLng,
//        isZoomPerform: Boolean
//    ) {
//        val mapSequenceData = Preferences.get(activity, Preferences.KEY_MAP_SEQUANCE)
//        val modify: ArrayList<MapPriority> = activity.parseMapSequence(mapSequenceData) ?: return
//
//        if (modify.size > 0) {
//            val mapName = modify[0].mapName ?: ""
//            when {
//                mapName.equals("GOOGLE", ignoreCase = true) ->
//                    callGoogleDirectionAnimate(0, modify, "6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                mapName.equals("OPENSTREET", ignoreCase = true) ->
//                    callOpenStreetAnimatePolyline(0, modify, "6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                mapName.equals("SELFSERVER", ignoreCase = true) ->
//                    callSelfDirectionAnimate(0, modify, "6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//            }
//        }
//    }
//
//    private fun callAnimatePolylineAfterFail(
//        linePosition: Int,
//        modify: ArrayList<MapPriority>,
//        type: String,
//        pastLatLong: LatLng,
//        currentLatLong: LatLng,
//        driverLatLng: LatLng,
//        source: LatLng,
//        destination: LatLng,
//        isZoomPerform: Boolean
//    ) {
//        val updatePosition = linePosition + 1
//        if (updatePosition >= modify.size) return
//        val mapName = modify[updatePosition].mapName
//        when {
//            mapName.equals("GOOGLE", ignoreCase = true) ->
//                callGoogleDirectionAnimate(updatePosition, modify, "6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//            mapName.equals("OPENSTREET", ignoreCase = true) ->
//                callOpenStreetAnimatePolyline(updatePosition, modify, "6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//            mapName.equals("SELFSERVER", ignoreCase = true) ->
//                callSelfDirectionAnimate(updatePosition, modify, "6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//        }
//    }
//
//    private fun setupAnimateMarkers(source: LatLng, destination: LatLng) {
//        val mMap = activity.mMap ?: return
//        val vm = activity
//        activity.clearOtherMarkers()
//        when (vm.currentStatus) {
//            EngagementStatus.ACCEPTED.ordinal ->
//                activity.addCustomerMarker(activity.addCustomerPointA(mMap, source), "acceptedSource")
//            EngagementStatus.RIDE_ON_RIDE.ordinal ->
//                activity.addCustomerMarker(activity.addCustomerPointA(mMap, source), "acceptedSource")
//            EngagementStatus.ARRIVED.ordinal -> {
//                activity.addCustomerMarker(activity.addCustomerPointAArrived(mMap, source), "arrivedSource")
//                activity.addCustomerMarker(activity.addCustomerPointBArrived(mMap, destination), "arrivedDestination")
//            }
//            else ->
//                activity.addCustomerMarker(activity.addCustomerPointB(mMap, destination), "destination")
//        }
//    }
//
//    private fun callOpenStreetAnimatePolyline(
//        linePosition: Int, modify: ArrayList<MapPriority>, type: String,
//        pastLatLong: LatLng, currentLatLong: LatLng, driverLatLng: LatLng,
//        source: LatLng, destination: LatLng, isZoomPerform: Boolean
//    ) {
//        if (!MyApplication.getInstance().isOnline()) return
//        try {
//            setupAnimateMarkers(source, destination)
//            val vm = activity
//            val (polySrc, polyDst) = vm.getPolylineSourceDest(driverLatLng, source, destination)
//
//            val apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface::class.java)
//            val resultCall = apiInterface.createPolyLine(
//                "${polySrc.longitude}", "${polySrc.latitude}",
//                "${polyDst.longitude}", "${polyDst.latitude}",
//                "false", "polyline", "true"
//            )
//            resultCall.enqueue(object : Callback<JsonObject> {
//                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
//                    try {
//                        if (response.code() == 400) {
//                            callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                            return
//                        }
//                        val points = Utils.getLatLngListFromOSM(response.body().toString())
//                        if (points.isNotEmpty()) {
//                            activity.runOnUiThread {
//                                drawPolylineOnMap(points, isZoomPerform, vm.currentStatus, activity.screenHeight)
//                            }
//                        } else {
//                            callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                        }
//                    } catch (e: Exception) {
//                        Log.e(TAG, "Animate OpenStreet error", e)
//                        callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                    }
//                }
//                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
//                    Log.e("PolylineHelper","API Failure Polyline: ${t.message}")
//                    callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                }
//            })
//        } catch (e: Exception) {
//            Log.e(TAG, "callOpenStreetAnimatePolyline error", e)
//            callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//        }
//    }
//
//    private fun callGoogleDirectionAnimate(
//        linePosition: Int, modify: ArrayList<MapPriority>, type: String,
//        pastLatLong: LatLng, currentLatLong: LatLng, driverLatLng: LatLng,
//        source: LatLng, destination: LatLng, isZoomPerform: Boolean
//    ) {
//        if (!MyApplication.getInstance().isOnline()) return
//        try {
//            setupAnimateMarkers(source, destination)
//            val vm = activity
//            val (polySrc, polyDst) = vm.getPolylineSourceDest(driverLatLng, source, destination)
//
//            val googleKey = Preferences.get(activity, Preferences.KEY_GOOGLE_MAP_KEY)
//            val urlToPass = Utils.makeURL(googleKey, polySrc.latitude, polySrc.longitude, polyDst.latitude, polyDst.longitude)
//            val apiInterface = ApiClient.getGoogleClient().create(ApiInterface::class.java)
//            val resultCall = apiInterface.getGoogleDirection(urlToPass)
//
//            resultCall.enqueue(object : Callback<JsonObject> {
//                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
//                    try {
//                        if (response.code() == 400) {
//                            callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                            return
//                        }
//                        val json = JSONObject(response.body().toString())
//                        val routeArray = json.getJSONArray("routes")
//                        if (routeArray.length() > 0) {
//                            val encodedString = routeArray.getJSONObject(0).getJSONObject("overview_polyline").getString("points")
//                            val points = Utils.decodePoly(encodedString)
//                            if (points.isNotEmpty()) {
//                                activity.runOnUiThread {
//                                    drawPolylineOnMap(points, isZoomPerform, vm.currentStatus, activity.screenHeight)
//                                }
//                            } else {
//                                callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                            }
//                        } else {
//                            callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                        }
//                    } catch (e: Exception) {
//                        Log.e(TAG, "Animate Google direction error", e)
//                    }
//                }
//                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
//                    callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                }
//            })
//        } catch (e: Exception) {
//            Log.e(TAG, "callGoogleDirectionAnimate error", e)
//            callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//        }
//    }
//
//    private fun callSelfDirectionAnimate(
//        linePosition: Int, modify: ArrayList<MapPriority>, type: String,
//        pastLatLong: LatLng, currentLatLong: LatLng, driverLatLng: LatLng,
//        source: LatLng, destination: LatLng, isZoomPerform: Boolean
//    ) {
//        if (!MyApplication.getInstance().isOnline()) return
//        try {
//            setupAnimateMarkers(source, destination)
//            val vm = activity
//            val (polySrc, polyDst) = vm.getPolylineSourceDest(driverLatLng, source, destination)
//
//            val selfServerUrl = modify[linePosition].info.url
//            val urlToPass = Utils.makeURLForSelf(selfServerUrl, polySrc.latitude, polySrc.longitude, polyDst.latitude, polyDst.longitude)
//            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
//            val resultCall = apiInterface.getGoogleDirection(urlToPass)
//
//            resultCall.enqueue(object : Callback<JsonObject> {
//                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
//                    try {
//                        if (response.code() != 200) {
//                            callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                            return
//                        }
//                        val jsonObject = JSONObject(response.body().toString())
//                        if (jsonObject.has("features")) {
//                            val points = Utils.extractLatLngFromSelfServer(response.body().toString())
//                            if (points.isNotEmpty()) {
//                                activity.runOnUiThread {
//                                    drawPolylineOnMap(points, isZoomPerform, vm.currentStatus, activity.screenHeight)
//                                }
//                            } else {
//                                callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                            }
//                        } else {
//                            callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                        }
//                    } catch (e: Exception) {
//                        Log.e(TAG, "Animate Self direction error", e)
//                        callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                    }
//                }
//                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
//                    callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//                }
//            })
//        } catch (e: Exception) {
//            Log.e(TAG, "callSelfDirectionAnimate error", e)
//            callAnimatePolylineAfterFail(linePosition, modify, type, pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform)
//        }
//    }
//}
