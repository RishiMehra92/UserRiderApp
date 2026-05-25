package com.inride.client.core.location

import android.location.GpsStatus
import android.location.Location
import android.location.LocationListener
import android.os.Bundle

interface IBaseLocationListener : LocationListener, GpsStatus.Listener {
    override fun onLocationChanged(location: Location)

    override fun onProviderDisabled(provider: String)

    override fun onProviderEnabled(provider: String)

    override fun onGpsStatusChanged(event: Int)
}
