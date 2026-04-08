package com.inride.client.core.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import com.inride.client.core.util.AppLogger
import androidx.annotation.NonNull
import androidx.annotation.Nullable
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.inride.client.domain.models.regionfare.Driver
import kotlin.math.abs
import kotlin.math.atan

object ZoomIcon {

    fun setIconAsPerZoomLevel(
        mContext: Context,
        zoomLevel: Int,
        mMarkerList: Driver,
        pastLatLngRide: LatLng?,
        newLatLngRide: LatLng?
    ) {
        AppLogger.create(ZoomIcon::class.java).e("setIconAsPerZoomLevel: ${mMarkerList.driverId},${mMarkerList.marker?.isVisible}")

        when {
            zoomLevel <= 12 -> {
                AppLogger.create(ZoomIcon::class.java).e("zoomLevel 120: $zoomLevel")
                loadIconWithSize(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 35, 67)
            }
            zoomLevel <= 14 -> {
                AppLogger.create(ZoomIcon::class.java).e("zoomLevel14: $zoomLevel")
                loadIconWithSize(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 40, 76)
            }
            zoomLevel <= 16 -> {
                AppLogger.create(ZoomIcon::class.java).e("zoomLevel16: $zoomLevel")
                loadIconWithSize(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 50, 95)
            }
            zoomLevel <= 21 -> {
                AppLogger.create(ZoomIcon::class.java).e("zoomLevel18: $zoomLevel")
                loadIconWithSize(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 60, 114)
            }
        }
    }

    fun setIconAsPerZoomLevelCategory(
        type: String,
        mContext: Context,
        zoomLevel: Int,
        mMarkerList: Driver,
        pastLatLngRide: LatLng?,
        newLatLngRide: LatLng?
    ) {
        AppLogger.create(ZoomIcon::class.java).e("setIconAsPerZoomLevelCategory: $type,${mMarkerList.driverId},${mMarkerList.marker?.isVisible}")

        when {
            zoomLevel <= 12 -> {
                AppLogger.create(ZoomIcon::class.java).e("zoomLevel 120: $zoomLevel")
                AppLogger.create(ZoomIcon::class.java).e("zoomLevel 120 historyIcon: ${mMarkerList.historyIcon}")
                loadIconWithSizeCategory(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 35, 67)
            }
            zoomLevel <= 14 -> {
                AppLogger.create(ZoomIcon::class.java).e("zoomLevel14: $zoomLevel")
                loadIconWithSizeCategory(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 40, 76)
            }
            zoomLevel <= 16 -> {
                AppLogger.create(ZoomIcon::class.java).e("zoomLevel16: $zoomLevel")
                loadIconWithSizeCategory(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 50, 95)
            }
            zoomLevel <= 21 -> {
                AppLogger.create(ZoomIcon::class.java).e("zoomLevel18: $zoomLevel")
                loadIconWithSizeCategory(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 60, 114)
            }
        }
    }

    private fun loadIconWithSize(
        mContext: Context,
        mMarkerList: Driver,
        pastLatLngRide: LatLng?,
        newLatLngRide: LatLng?,
        width: Int,
        height: Int
    ) {
        Glide.with(mContext)
            .asBitmap()
            .load(mMarkerList.historyIcon)
            .into(object : CustomTarget<Bitmap>(width, height) {
                override fun onResourceReady(@NonNull resource: Bitmap, @Nullable transition: Transition<in Bitmap>?) {
                    try {
                        mMarkerList.marker?.let { marker ->
                            marker.setIcon(BitmapDescriptorFactory.fromBitmap(resource))
                            if (newLatLngRide != null && pastLatLngRide != null) {
                                val rotation = getRotation(pastLatLngRide, newLatLngRide)
                                if (!rotation.isNaN()) {
                                    marker.rotation = rotation
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    AppLogger.create(ZoomIcon::class.java).e("onResourceReady")
                }

                override fun onLoadCleared(@Nullable placeholder: Drawable?) {
                    AppLogger.create(ZoomIcon::class.java).e("onLoadCleared")
                }
            })
    }

    private fun loadIconWithSizeCategory(
        mContext: Context,
        mMarkerList: Driver,
        pastLatLngRide: LatLng?,
        newLatLngRide: LatLng?,
        width: Int,
        height: Int
    ) {
        Glide.with(mContext)
            .asBitmap()
            .load(mMarkerList.historyIcon)
            .into(object : CustomTarget<Bitmap>(width, height) {
                override fun onResourceReady(@NonNull resource: Bitmap, @Nullable transition: Transition<in Bitmap>?) {
                    try {
                        mMarkerList.marker?.let { marker ->
                            marker.setIcon(BitmapDescriptorFactory.fromBitmap(resource))
                            if (newLatLngRide != null && pastLatLngRide != null) {
                                val rotation = getRotation(pastLatLngRide, newLatLngRide)
                                if (!rotation.isNaN()) {
                                    marker.rotation = rotation
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    AppLogger.create(ZoomIcon::class.java).e("onResourceReady_Category")
                }

                override fun onLoadCleared(@Nullable placeholder: Drawable?) {
                    AppLogger.create(ZoomIcon::class.java).e("onLoadCleared_Category")
                }
            })
    }

    fun getRotation(start: LatLng, end: LatLng): Float {
        val latDifference = abs(start.latitude - end.latitude)
        val lngDifference = abs(start.longitude - end.longitude)
        var rotation = -1f

        when {
            start.latitude < end.latitude && start.longitude < end.longitude -> {
                rotation = Math.toDegrees(atan(lngDifference / latDifference)).toFloat()
            }
            start.latitude >= end.latitude && start.longitude < end.longitude -> {
                rotation = (90 - Math.toDegrees(atan(lngDifference / latDifference)) + 90).toFloat()
            }
            start.latitude >= end.latitude && start.longitude >= end.longitude -> {
                rotation = (Math.toDegrees(atan(lngDifference / latDifference)) + 180).toFloat()
            }
            start.latitude < end.latitude && start.longitude >= end.longitude -> {
                rotation = (90 - Math.toDegrees(atan(lngDifference / latDifference)) + 270).toFloat()
            }
        }

        return rotation
    }
}
