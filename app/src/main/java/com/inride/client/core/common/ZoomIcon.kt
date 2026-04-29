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

        when {
            zoomLevel <= 12 -> {
                loadIconWithSize(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 35, 67)
            }
            zoomLevel <= 14 -> {
                loadIconWithSize(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 40, 76)
            }
            zoomLevel <= 16 -> {
                loadIconWithSize(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 50, 95)
            }
            zoomLevel <= 21 -> {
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

        when {
            zoomLevel <= 12 -> {
                loadIconWithSizeCategory(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 35, 67)
            }
            zoomLevel <= 14 -> {
                loadIconWithSizeCategory(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 40, 76)
            }
            zoomLevel <= 16 -> {
                loadIconWithSizeCategory(mContext, mMarkerList, pastLatLngRide, newLatLngRide, 50, 95)
            }
            zoomLevel <= 21 -> {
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
                }

                override fun onLoadCleared(@Nullable placeholder: Drawable?) {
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
                }

                override fun onLoadCleared(@Nullable placeholder: Drawable?) {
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
