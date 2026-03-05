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
        poolMarkerOptionEnd.icon(
            BitmapDescriptorFactory.fromBitmap(
                ArriveHelper().getArriveTextBitmapSvg(
                    layoutInflater,
                    mContext.getString(R.string.arrived_by) + "" + time,
                    15
                )
            )
        )

        return map.addMarker(poolMarkerOptionEnd)
    }

    fun addCustomerSchedulePointA(
        map: GoogleMap, latLng: LatLng, time: String?,
        layoutInflater: LayoutInflater,
        scheduleDateTime: String,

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

        return map.addMarker(poolMarkerOptionEnd)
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
        // poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromBitmap(getTextBitmap(mContext, time, 16)));
        poolMarkerOptionStart.icon(
            BitmapDescriptorFactory.fromBitmap(
                MarkerHelper().createStoreMarker(
                    time,
                    layoutInflater
                )
            )
        )
        return map.addMarker(poolMarkerOptionStart)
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

        return map.addMarker(markerOptions)
    }

    fun addCustomerPointNoneB(map: GoogleMap, latLng: LatLng, mContext: Context): Marker? {
        val markerOptions = MarkerOptions().position(latLng)
            .title(mContext.getString(R.string.current_location))
            .snippet("Thinking of finding some thing...")
            .icon(ArriveHelper().bitmapDescriptorFromVector(mContext, R.drawable.ic_destination_no_driver))

        return map.addMarker(markerOptions)
    }


}