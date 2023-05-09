package com.inride.android.location;

import android.location.GpsStatus;
import android.location.LocationListener;
import android.os.Bundle;

public interface IBaseLocationListener extends LocationListener, GpsStatus.Listener {

    public void onLocationChanged(android.location.Location location);

    public void onProviderDisabled();

    public void onProviderEnabled();

    public void onStatusChanged(String provider, int status , Bundle extras);

    public void onGpsStatusChanged(int event);


}
