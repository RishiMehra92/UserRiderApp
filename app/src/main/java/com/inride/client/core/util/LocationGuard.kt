package com.inride.client.core.util

import android.content.Context
import com.inride.client.core.common.Preferences

data class ValidatedCoordinates(
    val latitude: String,
    val longitude: String
)

object LocationGuard {

    @JvmStatic
    fun isValidLatitude(value: String?): Boolean {
        val parsed = value?.trim()?.toDoubleOrNull() ?: return false
        return parsed != 0.0 && parsed.isFinite() && parsed in -90.0..90.0
    }

    @JvmStatic
    fun isValidLongitude(value: String?): Boolean {
        val parsed = value?.trim()?.toDoubleOrNull() ?: return false
        return parsed != 0.0 && parsed.isFinite() && parsed in -180.0..180.0
    }

    @JvmStatic
    fun isValidCoordinates(latitude: String?, longitude: String?): Boolean {
        return isValidLatitude(latitude) && isValidLongitude(longitude)
    }

    @JvmStatic
    fun isValidCoordinates(latitude: Double?, longitude: Double?): Boolean {
        return isValidCoordinates(latitude?.toString(), longitude?.toString())
    }

    @JvmStatic
    fun getValidCoordinates(
        context: Context,
        latitudeKey: String = Preferences.KEY_LATITUDE,
        longitudeKey: String = Preferences.KEY_LONGITUDE
    ): ValidatedCoordinates? {
        val latitude = Preferences.get(context, latitudeKey)
        val longitude = Preferences.get(context, longitudeKey)
        return if (isValidCoordinates(latitude, longitude)) {
            ValidatedCoordinates(latitude = latitude, longitude = longitude)
        } else {
            null
        }
    }

    @JvmStatic
    fun putIfValid(
        params: MutableMap<String, String>,
        latitudeParamKey: String,
        longitudeParamKey: String,
        latitude: String?,
        longitude: String?
    ): Boolean {
        if (!isValidCoordinates(latitude, longitude)) return false
        params[latitudeParamKey] = latitude!!.trim()
        params[longitudeParamKey] = longitude!!.trim()
        return true
    }

    @JvmStatic
    fun putIfValid(
        params: MutableMap<String, String>,
        latitudeParamKey: String,
        longitudeParamKey: String,
        latitude: Double?,
        longitude: Double?
    ): Boolean {
        return putIfValid(
            params = params,
            latitudeParamKey = latitudeParamKey,
            longitudeParamKey = longitudeParamKey,
            latitude = latitude?.toString(),
            longitude = longitude?.toString()
        )
    }
}
