package com.inride.client.presentation.home.helper

import android.content.Context
import android.view.LayoutInflater
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.inride.client.R

class AddCustomerHelper {
    fun addCustomerPointB(
        mContext: Context,
        map: GoogleMap,
        latLng: LatLng,
        time: String?,
        layoutInflater: LayoutInflater
    ): Marker? {
        val poolMarkerOptionEnd = MarkerOptions()
        poolMarkerOptionEnd.title("End")
        poolMarkerOptionEnd.position(latLng)
        poolMarkerOptionEnd.zIndex(2.0f)
        // poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(resizeBitmap("arrived_marker_ic",100,150)));
        val displayTime = if (time == null || time == "NA" || time == "") "" else mContext.getString(R.string.arrived_by) + " " + time
        poolMarkerOptionEnd.icon(
            BitmapDescriptorFactory.fromBitmap(
                ArriveHelper().getArriveTextBitmapSvg(
                    layoutInflater,
                    displayTime,
                    15
                )
            )
        )

        val marker = map.addMarker(poolMarkerOptionEnd)
        android.util.Log.d("MAP_MARKER_TRACE", "ADD markerType=drop_eta method=addCustomerPointB lat=${latLng.latitude} lng=${latLng.longitude} marker=${marker?.hashCode()} arriveBy=$time")
        return marker
    }

    fun addCustomerSchedulePointA(
        map: GoogleMap, latLng: LatLng,
        scheduleDateTime: String,
        layoutInflater: LayoutInflater,
        ): Marker? {
        val poolMarkerOptionEnd = MarkerOptions()
        poolMarkerOptionEnd.title("Start")
        poolMarkerOptionEnd.position(latLng)
        poolMarkerOptionEnd.zIndex(2.0f)
        // poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(resizeBitmap("arrived_marker_ic",100,150)));
        poolMarkerOptionEnd.icon(
            BitmapDescriptorFactory.fromBitmap(
                ArriveHelper().getScheduleDateTextBitmapSvg(layoutInflater, scheduleDateTime, 15)
            )
        )

        val marker = map.addMarker(poolMarkerOptionEnd)
        android.util.Log.d("MAP_MARKER_TRACE", "ADD markerType=pickup_schedule method=addCustomerSchedulePointA lat=${latLng.latitude} lng=${latLng.longitude} marker=${marker?.hashCode()} schedule=$scheduleDateTime")
        return marker
    }

    fun addCustomerPointA(
        map: GoogleMap,
        latLng: LatLng,
        time: String?,
        layoutInflater: LayoutInflater
    ): Marker? {
        val poolMarkerOptionStart = MarkerOptions()
        poolMarkerOptionStart.title("Pickup location")
        poolMarkerOptionStart.position(latLng)
        poolMarkerOptionStart.zIndex(2.0f)
         poolMarkerOptionStart.icon(
            BitmapDescriptorFactory.fromBitmap(
                MarkerHelper().createStoreMarker(
                    time,
                    layoutInflater
                )
            )
        )
        val marker = map.addMarker(poolMarkerOptionStart)
        android.util.Log.d("MAP_MARKER_TRACE", "ADD markerType=pickup_eta method=addCustomerPointA lat=${latLng.latitude} lng=${latLng.longitude} marker=${marker?.hashCode()} time=$time")
        return marker
    }

    fun addCustomerPointNoneA(map: GoogleMap, latLng: LatLng, mContext: Context): Marker? {
        val markerOptions = MarkerOptions().position(latLng)
            .title(mContext.getString(R.string.current_location))
            .snippet("Thinking of finding some thing...")
            .icon(
                ArriveHelper().bitmapDescriptorFromVector(
                    mContext,
                    R.drawable.ic_source_no_driver
                )
            )

        val marker = map.addMarker(markerOptions)
        android.util.Log.d("MAP_MARKER_TRACE", "ADD markerType=source_busy method=addCustomerPointNoneA lat=${latLng.latitude} lng=${latLng.longitude} marker=${marker?.hashCode()}")
        return marker
    }

    fun addCustomerPointNoneB(map: GoogleMap, latLng: LatLng, mContext: Context): Marker? {
        val markerOptions = MarkerOptions().position(latLng)
            .title(mContext.getString(R.string.current_location))
            .snippet("Thinking of finding some thing...")
            .icon(ArriveHelper().bitmapDescriptorFromVector(mContext, R.drawable.ic_destination_no_driver))

        val marker = map.addMarker(markerOptions)
        android.util.Log.d("MAP_MARKER_TRACE", "ADD markerType=destination_busy method=addCustomerPointNoneB lat=${latLng.latitude} lng=${latLng.longitude} marker=${marker?.hashCode()}")
        return marker
    }

}