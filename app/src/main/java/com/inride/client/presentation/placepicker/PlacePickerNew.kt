package com.inride.client.presentation.placepicker

import android.app.Activity
import android.content.Intent
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.inride.client.presentation.placepicker.legacy.Constants
import com.inride.client.presentation.placepicker.legacy.MapType

/**
 * Builder for launching the new MVVM PlacePicker activities.
 * Mirrors old PlacePicker.IntentBuilder but targets *New activities.
 * Old PlacePicker remains UNTOUCHED.
 */
class PlacePickerNew {

    class IntentBuilder {

        private lateinit var activity: Activity
        private var showLatLong: Boolean = false
        private var latitude: Double = Constants.DEFAULT_LATITUDE
        private var longitude: Double = Constants.DEFAULT_LONGITUDE
        private var zoom: Float = Constants.DEFAULT_ZOOM
        private var addressRequired: Boolean = true
        private var hideMarkerShadow: Boolean = false
        private var markerDrawableRes: Int = -1
        private var markerImageColorRes: Int = -1
        private var fabBackgroundColorRes: Int = -1
        private var primaryTextColorRes: Int = -1
        private var secondaryTextColorRes: Int = -1
        private var bottomViewColorRes: Int = -1
        private var mapRawResourceStyleRes: Int = -1
        private var mapType: MapType = MapType.NORMAL
        private var onlyCoordinates: Boolean = false
        private var hideLocation: Boolean = false
        private var googleApiKey: String? = null
        private var searchBarEnable: Boolean = false
        private var isSource: Int = 0
        private var isScheduleSource: Boolean = false
        private var isEditDestination: Boolean = false
        private var confirmETA: String = ""
        private var regionID: String = ""
        private var vehicleType: String = ""
        private var newFare: String = ""
        private var vehicleTax: String = ""
        private var regionFare: String = ""
        private var confirmPrice: String = ""
        private var sourcePlace: String = ""
        private var disableMarkerAnimation: Boolean = false
        private var isSavedLocation: Boolean = false
        private var addressId: Int = 0
        private var addressType: String = ""
        private var title: String? = null

        fun showLatLong(showLatLong: Boolean) = apply { this.showLatLong = showLatLong }

        fun setLatLong(latitude: Double, longitude: Double) = apply {
            if (latitude == -1.0 || longitude == -1.0) {
                this.latitude = Constants.DEFAULT_LATITUDE
                this.longitude = Constants.DEFAULT_LONGITUDE
            } else {
                this.latitude = latitude
                this.longitude = longitude
            }
        }

        fun setPlaceSearchBar(value: Boolean, googleApiKey: String? = null) = apply {
            this.googleApiKey = googleApiKey
            this.searchBarEnable = value
        }

        fun setMapZoom(zoom: Float) = apply { this.zoom = zoom }
        fun setAddressRequired(addressRequired: Boolean) = apply { this.addressRequired = addressRequired }
        fun hideMarkerShadow(hideMarkerShadow: Boolean) = apply { this.hideMarkerShadow = hideMarkerShadow }
        fun setMarkerDrawable(@DrawableRes markerDrawableRes: Int) = apply { this.markerDrawableRes = markerDrawableRes }
        fun setMarkerImageImageColor(@ColorRes markerImageColorRes: Int) = apply { this.markerImageColorRes = markerImageColorRes }
        fun setFabColor(@ColorRes fabBackgroundColor: Int) = apply { this.fabBackgroundColorRes = fabBackgroundColor }
        fun setPrimaryTextColor(@ColorRes primaryTextColor: Int) = apply { this.primaryTextColorRes = primaryTextColor }
        fun setSecondaryTextColor(@ColorRes secondaryTextColorRes: Int) = apply { this.secondaryTextColorRes = secondaryTextColorRes }
        fun setBottomViewColor(@ColorRes bottomViewColor: Int) = apply { this.bottomViewColorRes = bottomViewColor }
        fun setMapRawResourceStyle(@RawRes mapRawResourceStyleRes: Int) = apply { this.mapRawResourceStyleRes = mapRawResourceStyleRes }
        fun setMapType(mapType: MapType) = apply { this.mapType = mapType }
        fun onlyCoordinates(onlyCoordinates: Boolean) = apply { this.onlyCoordinates = onlyCoordinates }
        fun hideLocationButton(hideLocation: Boolean) = apply { this.hideLocation = hideLocation }
        fun setIsSource(isSource: Int) = apply { this.isSource = isSource }
        fun setIsScheduleSource(isScheduleSource: Boolean) = apply { this.isScheduleSource = isScheduleSource }
        fun setIsEditDestination(isEditDestination: Boolean) = apply { this.isEditDestination = isEditDestination }
        fun setETA(confirmETA: String) = apply { this.confirmETA = confirmETA }
        fun setPrice(confirmPrice: String) = apply { this.confirmPrice = confirmPrice }
        fun setRegionId(regionID: String) = apply { this.regionID = regionID }
        fun setVehicleType(vehicleType: String) = apply { this.vehicleType = vehicleType }
        fun setNewFareText(newFare: String) = apply { this.newFare = newFare }
        fun setVehicleTax(vehicleTax: String) = apply { this.vehicleTax = vehicleTax }
        fun setRegionFare(regionFare: String) = apply { this.regionFare = regionFare }
        fun setSourcePlace(sourcePlace: String) = apply { this.sourcePlace = sourcePlace }
        fun disableMarkerAnimation(disableMarkerAnimation: Boolean) = apply { this.disableMarkerAnimation = disableMarkerAnimation }
        fun setIsSavedLocation(isSavedLocation: Boolean) = apply { this.isSavedLocation = isSavedLocation }
        fun setAddressId(addressId: Int) = apply { this.addressId = addressId }
        fun setAddressType(addressType: String) = apply { this.addressType = addressType }
        fun setTitle(title: String) = apply { this.title = title }

        /**
         * Builds an intent targeting PlacePickerActivityNew.
         */
        fun build(activity: Activity): Intent {
            this.activity = activity
            return Intent(activity, PlacePickerActivityNew::class.java).apply {
                putExtra(Constants.ADDRESS_REQUIRED_INTENT, addressRequired)
                putExtra(Constants.SHOW_LAT_LONG_INTENT, showLatLong)
                putExtra(Constants.INITIAL_LATITUDE_INTENT, latitude)
                putExtra(Constants.INITIAL_LONGITUDE_INTENT, longitude)
                putExtra(Constants.INITIAL_ZOOM_INTENT, zoom)
                putExtra(Constants.HIDE_MARKER_SHADOW_INTENT, hideMarkerShadow)
                putExtra(Constants.MARKER_DRAWABLE_RES_INTENT, markerDrawableRes)
                putExtra(Constants.MARKER_COLOR_RES_INTENT, markerImageColorRes)
                putExtra(Constants.FAB_COLOR_RES_INTENT, fabBackgroundColorRes)
                putExtra(Constants.PRIMARY_TEXT_COLOR_RES_INTENT, primaryTextColorRes)
                putExtra(Constants.SECONDARY_TEXT_COLOR_RES_INTENT, secondaryTextColorRes)
                putExtra(Constants.BOTTOM_VIEW_COLOR_RES_INTENT, bottomViewColorRes)
                putExtra(Constants.MAP_RAW_STYLE_RES_INTENT, mapRawResourceStyleRes)
                putExtra(Constants.MAP_TYPE_INTENT, mapType as java.io.Serializable)
                putExtra(Constants.ONLY_COORDINATES_INTENT, onlyCoordinates)
                putExtra(Constants.GOOGLE_API_KEY, googleApiKey)
                putExtra(Constants.SEARCH_BAR_ENABLE, searchBarEnable)
                putExtra(Constants.HIDE_LOCATION_BUTTON, hideLocation)
                putExtra(Constants.DISABLE_MARKER_ANIMATION, disableMarkerAnimation)
                putExtra(Constants.IS_SOURCE, isSource)
                putExtra(Constants.IS_SCHEDULE_SOURCE, isScheduleSource)
                putExtra(Constants.IS_EditDestination, isEditDestination)
                putExtra(Constants.SOURCE_PLACE, sourcePlace)
                putExtra("isSavedLocation", isSavedLocation)
                putExtra("address_id", addressId)
                putExtra("address_type", addressType)
                putExtra("title", title)
            }
        }

        /**
         * Builds an intent targeting ConfirmPickupPickerActivityNew.
         */
        fun buildConfirm(activity: Activity): Intent {
            this.activity = activity
            return Intent(activity, ConfirmPickupPickerActivityNew::class.java).apply {
                putExtra(Constants.ADDRESS_REQUIRED_INTENT, addressRequired)
                putExtra(Constants.SHOW_LAT_LONG_INTENT, showLatLong)
                putExtra(Constants.INITIAL_LATITUDE_INTENT, latitude)
                putExtra(Constants.INITIAL_LONGITUDE_INTENT, longitude)
                putExtra(Constants.INITIAL_ZOOM_INTENT, zoom)
                putExtra(Constants.HIDE_MARKER_SHADOW_INTENT, hideMarkerShadow)
                putExtra(Constants.MARKER_DRAWABLE_RES_INTENT, markerDrawableRes)
                putExtra(Constants.MARKER_COLOR_RES_INTENT, markerImageColorRes)
                putExtra(Constants.FAB_COLOR_RES_INTENT, fabBackgroundColorRes)
                putExtra(Constants.PRIMARY_TEXT_COLOR_RES_INTENT, primaryTextColorRes)
                putExtra(Constants.SECONDARY_TEXT_COLOR_RES_INTENT, secondaryTextColorRes)
                putExtra(Constants.BOTTOM_VIEW_COLOR_RES_INTENT, bottomViewColorRes)
                putExtra(Constants.MAP_RAW_STYLE_RES_INTENT, mapRawResourceStyleRes)
                putExtra(Constants.MAP_TYPE_INTENT, mapType as java.io.Serializable)
                putExtra(Constants.ONLY_COORDINATES_INTENT, onlyCoordinates)
                putExtra(Constants.GOOGLE_API_KEY, googleApiKey)
                putExtra(Constants.SEARCH_BAR_ENABLE, searchBarEnable)
                putExtra(Constants.HIDE_LOCATION_BUTTON, hideLocation)
                putExtra(Constants.DISABLE_MARKER_ANIMATION, disableMarkerAnimation)
                putExtra(Constants.IS_SOURCE, isSource)
                putExtra(Constants.CONFIRM_ETA, confirmETA)
                putExtra(Constants.CONFIRM_PRICE, confirmPrice)
                putExtra(Constants.SOURCE_PLACE, sourcePlace)
                putExtra("regionID", regionID)
                putExtra("vehicleType", vehicleType)
                putExtra("newFare", newFare)
                putExtra("vehicleTax", vehicleTax)
                putExtra("regionFare", regionFare)
                putExtra("title", title)
            }
        }
    }
}
