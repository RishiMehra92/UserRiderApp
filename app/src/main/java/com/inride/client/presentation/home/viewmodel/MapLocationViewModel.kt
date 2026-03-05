package com.inride.client.presentation.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.android.gms.maps.model.LatLng
import com.inride.client.presentation.home.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MapLocationViewModel @Inject constructor(
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _currentLocation = MutableLiveData<LatLng?>()
    val currentLocation: LiveData<LatLng?> = _currentLocation

    private val _sourceAddress = MutableLiveData<String?>()
    val sourceAddress: LiveData<String?> = _sourceAddress

    private val _destinationAddress = MutableLiveData<String?>()
    val destinationAddress: LiveData<String?> = _destinationAddress

    private val _reverseGeocodeResult = MutableLiveData<Pair<String, String>?>()
    val reverseGeocodeResult: LiveData<Pair<String, String>?> = _reverseGeocodeResult

    var currentLatitude: Double = 0.0
    var currentLongitude: Double = 0.0
    var selectedLatSetOnMap: Double = 0.0
    var selectedLongSetOnMap: Double = 0.0
    var selectedPlaceSetOnMap: String = ""

    fun updateCurrentLocation(lat: Double, lng: Double) {
        currentLatitude = lat
        currentLongitude = lng
        _currentLocation.value = LatLng(lat, lng)
    }

    fun updateSourceAddress(address: String?) {
        _sourceAddress.value = address
    }

    fun updateDestinationAddress(address: String?) {
        _destinationAddress.value = address
    }

    fun setReverseGeocodeResult(placeName: String, fullAddress: String) {
        _reverseGeocodeResult.value = Pair(placeName, fullAddress)
    }
}