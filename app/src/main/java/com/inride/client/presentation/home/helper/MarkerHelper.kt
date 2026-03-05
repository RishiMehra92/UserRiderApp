package com.inride.client.presentation.home.helper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.inride.client.R
import com.inride.client.common.Preferences

class MarkerHelper {

      fun createStoreMarker(time: String?, layoutInflater: LayoutInflater): Bitmap {
        val markerLayout = layoutInflater.inflate(R.layout.store_marker_layout, null)
        val markerImage = markerLayout.findViewById<View?>(R.id.marker_image) as ImageView
        val markerRating = markerLayout.findViewById<View?>(R.id.marker_text) as TextView
        markerImage.setImageResource(R.drawable.marker_newpink)
        markerRating.text = time
        markerLayout.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        markerLayout.layout(0, 0, markerLayout.measuredWidth, markerLayout.measuredHeight)
        val bitmap = Bitmap.createBitmap(
            markerLayout.measuredWidth,
            markerLayout.measuredHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        markerLayout.draw(canvas)
        return bitmap
    }

    fun addSourceSetOnMapMarker(map: GoogleMap, latLng: LatLng, mContext: Context): Marker? {
        val markerOptions = MarkerOptions().position(latLng)
            .icon(ArriveHelper().bitmapDescriptorFromVector(mContext, R.drawable.ic_setmap_source))

        return map.addMarker(markerOptions)
    }

    fun addCurrentLocationMarker(map: GoogleMap, latLng: LatLng, mContext: Context): Marker? {
        Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, latLng.latitude.toString() + "")
        Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, latLng.longitude.toString() + "")


        val markerOptions = MarkerOptions().position(latLng)
            .title(mContext.getString(R.string.current_location))
            .snippet("Current")
            .icon(ArriveHelper().bitmapDescriptorFromVector(mContext, R.drawable.current_location_pin))
        return map.addMarker(markerOptions)
    }

    fun clearCustomerMarkers(markersCustomers: ArrayList<Marker>) {
        for (marker in markersCustomers) {
            marker.remove()
        }
        markersCustomers.clear()
    }

    fun addCustomerMarker(
        type: String?,
        marker: Marker?,
        markersCustomers: ArrayList<Marker>
    ) {
        Log.e("MarkerAdd", "ADD---" + type)
        markersCustomers!!.add(marker!!)
    }
      fun clearCurrentLocationMarker(markersCurrentLocation: ArrayList<Marker>) {
        for (marker in markersCurrentLocation) {
            marker.remove()
        }
        markersCurrentLocation.clear()
    }

//    fun addSetOnMapMarker(latLng: LatLng): Marker? {
//        val poolMarkerOptionStart = MarkerOptions()
//        poolMarkerOptionStart.title("Pickup location")
//        poolMarkerOptionStart.position(latLng)
//        poolMarkerOptionStart.zIndex(2.0f)
//        poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromResource(R.drawable.source_marker_marker))
//
//        return mMap!!.addMarker(poolMarkerOptionStart)
//    }

}