package com.inride.client.presentation.arrivingdriver

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.verifyOTP.MapPriority
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ArrvingDriverViewModel @Inject constructor() : ViewModel() {

    private val TAG = "ArrvingDriverVM"

    // Location state
    var sourceLatitude = 0.0
    var destinationLatitude = 0.0
    var sourceLongitude = 0.0
    var destinationLongitude = 0.0
    var driverLatitude = 0.0
    var driverLongitude = 0.0
    var rorLatitude = 0.0
    var rorLongitude = 0.0

    // Ride state
    var currentStatus = 0
    var isRoR = false
    var engagementID = ""
    var shareEncryptedId = ""
    var driverID = ""
    var driverNumber = ""
    var driverName = ""
    var driverCarPlate = ""
    var driverETA = 0
    var timeToReach = "0"
    var sessionId = ""
    var sessionTimer = 40
    var userImage = ""

    // Flags
    var fromUpdateFare = false
    var isLocationUpdate = false

    // ETA tracking
    var numberOfAttempts = 0
    var pastLatLong: LatLng? = null
    var currentLatLong: LatLng? = null

    // Map movement
    var moveCarInitialSource: LatLng? = null
    var moveCarCurrentSource: LatLng? = null
    var moveCarDestination: LatLng? = null

    // Time tracking
    var timeDifference = 0
    var differenceInDays = 0L
    var elapsedTime = 0L
    var elapsedTimeHourly = 0L

    // LastEngagementInfo
    var lastEngagementInfo: LastEngagementInfo? = null

    fun parseLastEngagementData(data: String): LastEngagementInfo? {
        return try {
            if (data.isNotEmpty()) {
                val gson = GsonBuilder().create()
                gson.fromJson(data, object : TypeToken<LastEngagementInfo>() {}.type)
            } else null
        } catch (e: Exception) {
            Log.e(TAG, "parseLastEngagementData error", e)
            null
        }
    }

    fun updateDriverLocation(lat: Double, lng: Double) {
        val updateLatLng = LatLng(lat, lng)
        driverLatitude = lat
        driverLongitude = lng

        if (currentLatLong != null && pastLatLong != null) {
            pastLatLong = currentLatLong
            currentLatLong = updateLatLng
        } else {
            pastLatLong = updateLatLng
            currentLatLong = updateLatLng
        }

        if (currentLatLong?.latitude == pastLatLong?.latitude) {
            numberOfAttempts++
        } else {
            numberOfAttempts = 0
        }
        if (numberOfAttempts == 6) {
            numberOfAttempts = 0
        }
    }

    fun getPolylineSourceDest(driverLatLng: LatLng, source: LatLng, destination: LatLng): Pair<LatLng, LatLng> {
        return when {
            currentStatus == EngagementStatus.ACCEPTED.ordinal -> driverLatLng to source
            currentStatus == EngagementStatus.STARTED.ordinal -> driverLatLng to destination
            else -> source to destination
        }
    }

    fun parseMapSequence(mapSequenceData: String): ArrayList<MapPriority>? {
        return try {
            if (mapSequenceData.isNotEmpty()) {
                val gson = Gson()
                val mapPriorityListType = object : TypeToken<ArrayList<MapPriority>>() {}.type
                val mapPolylineList: ArrayList<MapPriority> = gson.fromJson(mapSequenceData, mapPriorityListType)
                val modify: ArrayList<MapPriority> = gson.fromJson(mapSequenceData, mapPriorityListType)
                for (i in mapPolylineList.indices) {
                    val priorityOrder = mapPolylineList[i].priorityOrder ?: 0
                    if (priorityOrder > 0) {
                        modify[priorityOrder - 1] = mapPolylineList[i]
                    }
                }
                modify
            } else null
        } catch (e: Exception) {
            Log.e(TAG, "parseMapSequence error", e)
            null
        }
    }
}
