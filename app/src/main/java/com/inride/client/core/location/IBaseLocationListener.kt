package com.inride.client.core.location

import android.location.GpsStatus
import android.location.Location
import android.location.LocationListener
import android.os.Bundle

interface IBaseLocationListener : LocationListener, GpsStatus.Listener {
    override fun onLocationChanged(location: Location)

    fun onProviderDisabled()

    fun onProviderEnabled()

    override fun onGpsStatusChanged(event: Int)
}
