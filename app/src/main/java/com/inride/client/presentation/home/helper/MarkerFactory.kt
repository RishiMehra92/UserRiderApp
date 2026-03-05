package com.inride.client.presentation.home.helper

import android.content.Context
import android.graphics.*
import android.util.TypedValue
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.*
import com.inride.client.R
import com.inride.client.Utils.ASSL
import kotlin.math.min

class MarkerFactory(private val context: Context) {

    private val markersCustomers: ArrayList<Marker> = ArrayList()
    private val markersCurrentLocation = ArrayList<Marker>()

    fun addCustomerPointB(map: GoogleMap, latLng: LatLng, time: String?): Marker? {
        val options = MarkerOptions()
            .title("End")
            .position(latLng)
            .zIndex(2.0f)
            .icon(BitmapDescriptorFactory.fromBitmap(getArriveTextBitmapSvg(context, context.getString(R.string.arrived_by) + "" + time, 15)))
        return map.addMarker(options)
    }

    fun addCustomerSchedulePointA(map: GoogleMap, latLng: LatLng, scheduleDateTime: String): Marker? {
        val options = MarkerOptions()
            .title("Start")
            .position(latLng)
            .zIndex(2.0f)
            .icon(BitmapDescriptorFactory.fromBitmap(getScheduleDateTextBitmapSvg(context, scheduleDateTime, 15)))
        return map.addMarker(options)
    }

    fun addCustomerPointA(map: GoogleMap, latLng: LatLng, time: String?): Marker? {
        val options = MarkerOptions()
            .title("Pickup location")
            .position(latLng)
            .zIndex(2.0f)
            .icon(BitmapDescriptorFactory.fromBitmap(createStoreMarker(time)))
        return map.addMarker(options)
    }

    fun addCustomerPointNoneA(map: GoogleMap, latLng: LatLng): Marker? {
        val options = MarkerOptions()
            .position(latLng)
            .title(context.getString(R.string.current_location))
            .snippet("Thinking of finding some thing...")
            .icon(bitmapDescriptorFromVector(context, R.drawable.ic_source_no_driver))
        return map.addMarker(options)
    }

    fun addCustomerPointNoneB(map: GoogleMap, latLng: LatLng): Marker? {
        val options = MarkerOptions()
            .position(latLng)
            .title(context.getString(R.string.current_location))
            .snippet("Thinking of finding some thing...")
            .icon(bitmapDescriptorFromVector(context, R.drawable.ic_destination_no_driver))
        return map.addMarker(options)
    }

    fun addSourceSetOnMapMarker(map: GoogleMap, latLng: LatLng): Marker? {
        val options = MarkerOptions()
            .position(latLng)
            .icon(bitmapDescriptorFromVector(context, R.drawable.ic_setmap_source))
        return map.addMarker(options)
    }

    fun addCurrentLocationMarker(map: GoogleMap, latLng: LatLng): Marker? {
        com.inride.client.common.Preferences.save(context, com.inride.client.common.Preferences.KEY_SOURCE_LAT, latLng.latitude.toString())
        com.inride.client.common.Preferences.save(context, com.inride.client.common.Preferences.KEY_SOURCE_LONG, latLng.longitude.toString())
        val options = MarkerOptions()
            .position(latLng)
            .title(context.getString(R.string.current_location))
            .snippet("Current")
            .icon(bitmapDescriptorFromVector(context, R.drawable.current_location_pin))
        return map.addMarker(options)
    }

    fun addSetOnMapMarker(map: GoogleMap, latLng: LatLng): Marker? {
        val options = MarkerOptions()
            .title("Pickup location")
            .position(latLng)
            .zIndex(2.0f)
            .icon(BitmapDescriptorFactory.fromResource(R.drawable.source_marker_marker))
        return map.addMarker(options)
    }

    fun clearCustomerMarkers() {
        for (marker in markersCustomers) {
            marker.remove()
        }
        markersCustomers.clear()
    }

    fun addCustomerMarker(type: String?, marker: Marker?) {
        marker?.let { markersCustomers.add(it) }
    }

    fun getCustomerMarkers(): ArrayList<Marker> = markersCustomers

    fun clearCurrentLocationMarker() {
        for (marker in markersCurrentLocation) {
            marker.remove()
        }
        markersCurrentLocation.clear()
    }

    fun addCurrentLocationList(marker: Marker?) {
        marker?.let { markersCurrentLocation.add(it) }
    }

    private fun bitmapDescriptorFromVector(context: Context, vectorResId: Int): BitmapDescriptor {
        val drawable = ContextCompat.getDrawable(context, vectorResId)!!
        drawable.setBounds(0, 0, drawable.intrinsicWidth, drawable.intrinsicHeight)
        val bitmap = Bitmap.createBitmap(drawable.intrinsicWidth, drawable.intrinsicHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.draw(canvas)
        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    fun createStoreMarker(time: String?): Bitmap {
        val textView = TextView(context)
        textView.text = time ?: "--"
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        val typeface = ResourcesCompat.getFont(context, R.font.poppins_semibold)
        textView.typeface = typeface
        textView.setTextColor(Color.WHITE)
        textView.setBackgroundResource(R.drawable.marker_newpink)
        textView.setPadding(20, 10, 20, 10)
        textView.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED),
            android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED)
        )
        textView.layout(0, 0, textView.measuredWidth, textView.measuredHeight)
        val bitmap = Bitmap.createBitmap(textView.measuredWidth, textView.measuredHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        textView.draw(canvas)
        return bitmap
    }

    fun getTextBitmap(text: String?, fontSize: Int): Bitmap {
        min(ASSL.Xscale(), ASSL.Yscale())
        val textView = TextView(context)
        val textToWrite = text ?: "--"
        textView.text = textToWrite
        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (2 * fontSize.toFloat()).toInt().toFloat())
        val typeface = ResourcesCompat.getFont(context, R.font.poppins_semibold)
        textView.typeface = typeface
        textView.setPadding(0, 5, 0, 0)
        textView.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED),
            android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED)
        )
        textView.layout(0, 0, textView.measuredWidth, textView.measuredHeight)
        val bitmap = Bitmap.createBitmap(textView.measuredWidth, textView.measuredHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        textView.draw(canvas)
        return bitmap
    }

    private fun getArriveTextBitmapSvg(context: Context?, text: String?, fontSize: Int): Bitmap {
        val textView = TextView(context)
        textView.text = text ?: "--"
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSize.toFloat())
        val typeface = ResourcesCompat.getFont(this.context, R.font.poppins_semibold)
        textView.typeface = typeface
        textView.setTextColor(Color.WHITE)
        textView.setBackgroundResource(R.drawable.ic_arrived_marker)
        textView.setPadding(20, 10, 20, 10)
        textView.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED),
            android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED)
        )
        textView.layout(0, 0, textView.measuredWidth, textView.measuredHeight)
        val bitmap = Bitmap.createBitmap(textView.measuredWidth, textView.measuredHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        textView.draw(canvas)
        return bitmap
    }

    private fun getScheduleDateTextBitmapSvg(context: Context?, text: String?, fontSize: Int): Bitmap {
        val textView = TextView(context)
        textView.text = text ?: "--"
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSize.toFloat())
        val typeface = ResourcesCompat.getFont(this.context, R.font.poppins_semibold)
        textView.typeface = typeface
        textView.setTextColor(Color.WHITE)
        textView.setBackgroundResource(R.drawable.ic_schedule_marker)
        textView.setPadding(20, 10, 20, 10)
        textView.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED),
            android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED)
        )
        textView.layout(0, 0, textView.measuredWidth, textView.measuredHeight)
        val bitmap = Bitmap.createBitmap(textView.measuredWidth, textView.measuredHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        textView.draw(canvas)
        return bitmap
    }

    fun getArriveTextBitmap(text: String?, fontSize: Int): Bitmap {
        return getArriveTextBitmapSvg(context, text, fontSize)
    }
}