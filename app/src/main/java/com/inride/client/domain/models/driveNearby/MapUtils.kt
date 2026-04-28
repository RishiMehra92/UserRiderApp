package com.inride.client.domain.models.driveNearby

import android.content.Context
import android.graphics.*
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.inride.client.R
import java.lang.Math.abs
import java.lang.Math.atan

object MapUtils {

    // FIX 5: Cache the car BitmapDescriptor so BitmapFactory.decodeResource() +
    // createScaledBitmap() are only executed once per app session instead of on
    // every driver marker add/update call.
    @Volatile private var cachedCarBitmap: Bitmap? = null
    @Volatile private var cachedCarDescriptor: BitmapDescriptor? = null

    fun getCarBitmap(context: Context): Bitmap {
        return cachedCarBitmap ?: synchronized(this) {
            cachedCarBitmap ?: run {
                val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.car_image_new)
                Bitmap.createScaledBitmap(bitmap, 50, 100, false).also { cachedCarBitmap = it }
            }
        }
    }

    fun getCarDescriptor(context: Context): BitmapDescriptor {
        return cachedCarDescriptor ?: synchronized(this) {
            cachedCarDescriptor ?: BitmapDescriptorFactory.fromBitmap(getCarBitmap(context))
                .also { cachedCarDescriptor = it }
        }
    }

    /** Call from HomeActivity.onStop() to release cached bitmaps and avoid memory leaks. */
    fun clearCarCache() {
        cachedCarDescriptor = null
        cachedCarBitmap?.recycle()
        cachedCarBitmap = null
    }

    fun getOriginDestinationMarkerBitmap(): Bitmap {
        val height = 20
        val width = 20
        val bitmap = Bitmap.createBitmap(height, width, Bitmap.Config.RGB_565)
        val canvas = Canvas(bitmap)
        val paint = Paint()
        paint.color = Color.BLACK
        paint.style = Paint.Style.FILL
        paint.isAntiAlias = true
        canvas.drawRect(0F, 0F, width.toFloat(), height.toFloat(), paint)
        return bitmap
    }

    fun getRotation(start: LatLng, end: LatLng): Float {
        val latDifference: Double = abs(start.latitude - end.latitude)
        val lngDifference: Double = abs(start.longitude - end.longitude)
        var rotation = -1F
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
                rotation =
                        (90 - Math.toDegrees(atan(lngDifference / latDifference)) + 270).toFloat()
            }
        }
        return rotation
    }

    /**
     * This function returns the list of locations of Car during the trip i.e. from Origin to Destination
     */
    fun getListOfLocations(): ArrayList<LatLng> {
        val locationList = ArrayList<LatLng>()
        locationList.add(LatLng(28.436970000000002, 77.11272000000001))
        locationList.add(LatLng(28.43635, 77.11289000000001))
        locationList.add(LatLng(28.4353, 77.11317000000001))
        locationList.add(LatLng(28.435280000000002, 77.11332))
        locationList.add(LatLng(28.435350000000003, 77.11368))
        locationList.add(LatLng(28.4356, 77.11498))
        locationList.add(LatLng(28.435660000000002, 77.11519000000001))
        locationList.add(LatLng(28.43568, 77.11521))

        locationList.add(LatLng(28.436580000000003, 77.11499))
        locationList.add(LatLng(28.436590000000002, 77.11507))
        return locationList
    }

}