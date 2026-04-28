package com.inride.client.domain.models

import com.google.android.gms.maps.model.LatLng

data class LocationModel(
    val address: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val placeId: String? = null,
    val source: LocationSource = LocationSource.SEARCH
) {
    fun toLatLng() = LatLng(lat, lng)
}
