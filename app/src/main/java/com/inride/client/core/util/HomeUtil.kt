package com.inride.client.core.util

import android.content.Context
import android.location.Location
import android.text.TextUtils
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.Preferences.get
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.core.util.LocaleHelper.getLanguage
import com.inride.client.core.util.MyApplication.Companion.getInstance
import java.nio.charset.StandardCharsets

/**
 * Created by shankar on 4/3/16.
 */
class HomeUtil {
    fun putDefaultParams(params: MutableMap<String, String>) {
        addDefaultParams(params)
    }

    companion object {
        fun addDefaultParams(params: MutableMap<String, String>) {
            params[Constants.KEY_APP_VERSION] = getInstance().appVersion().toString()
            params[Constants.KEY_DEVICE_TYPE] = 0.toString()
            params[Constants.KEY_LOGIN_TYPE] = 0.toString()
            params[Constants.KEY_OPERATOR_TOKEN] = getInstance().getString(R.string.operator_token)
            params[Constants.KEY_CUSTOMER_PACKAGE_NAME] = getInstance().getPackageName()
            
            val appLocale = get(getInstance().getApplicationContext(), Preferences.KEY_APP_LOCALE)
            val langLocale = get(getInstance().getApplicationContext(), Preferences.KEY_LANGUAGE)
            val resolvedLocale = if (appLocale.isNotEmpty()) appLocale else {
                if (langLocale.isNotEmpty()) langLocale else (getLanguage(getInstance()) ?: "en")
            }
            params[Constants.KEY_LOCALE] = resolvedLocale
        }

        fun getValidatedCurrentCoordinates(context: Context): ValidatedCoordinates? {
            return LocationGuard.getValidCoordinates(
                context = context,
                latitudeKey = Preferences.KEY_LATITUDE,
                longitudeKey = Preferences.KEY_LONGITUDE
            )
        }

        fun setVehicleIcon(
            context: Context?,
            imageView: ImageView,
            imageUrl: String?,
            resId: Int,
            loadingPlaceholder: Boolean,
            callback: Any? = null
        ) {
            if (context != null && !TextUtils.isEmpty(imageUrl)) {
                Glide.with(context)
                    .load(imageUrl)
                    .error(R.drawable.ic_driver)
                    .placeholder(if (loadingPlaceholder) R.drawable.ic_vehicle_loader else resId)
                    .into(imageView)
            } else {
                imageView.setImageResource(resId)
            }
        }

        fun loadMetroStation(mContext: Context): String {
            var json: String
            try {
                val inputStream = mContext.getAssets().open("metro.json") // Open the file
                val size = inputStream.available() // Get the file size
                val buffer = ByteArray(size) // Create a buffer
                inputStream.read(buffer) // Read the file into the buffer
                inputStream.close() // Close the stream
                json = String(buffer, StandardCharsets.UTF_8) // Convert to a string

                //Log.e("Currentt",json);
                return json
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return ""
        }

        fun calculateDistance(
            currentLat: Double,
            currentLon: Double,
            destLat: Double?,
            destLon: Double?
        ): Float {
            val currentLocation = Location("")
            currentLocation.setLatitude(currentLat)
            currentLocation.setLongitude(currentLon)

            val destinationLocation = Location("")
            destLat?.toDouble()?.let { destinationLocation.latitude = it }
            destLon?.let { destinationLocation.longitude = it }
            val distanceInMeter = currentLocation.distanceTo(destinationLocation)
            val distanceInKm = distanceInMeter / 1000

            return distanceInKm
        }
    }
}
