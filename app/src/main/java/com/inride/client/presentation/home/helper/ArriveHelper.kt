package com.inride.client.presentation.home.helper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.inride.client.R

class ArriveHelper {

    companion object {
        // Cache BitmapDescriptors by vector resource ID — same resId always produces
        // the same scaled descriptor, so we only inflate+draw once per icon.
        private val vectorDescriptorCache = HashMap<Int, BitmapDescriptor>()

        // Cache text-label bitmaps by their display text — ETA/schedule strings repeat
        // across region selections and 3-second watcher ticks.
        private val arriveTextBitmapCache = HashMap<String, Bitmap>()
        private val scheduleTextBitmapCache = HashMap<String, Bitmap>()

        /** Call from HomeActivity.onDestroy() to free native Maps resources. */
        fun clearCaches() {
            vectorDescriptorCache.clear()
            arriveTextBitmapCache.clear()
            scheduleTextBitmapCache.clear()
        }
    }

    fun getArriveTextBitmapSvg(layoutInflater: LayoutInflater?, text: String?, fontSize: Int): Bitmap {
        val cacheKey = "${text.orEmpty()}:$fontSize"
        arriveTextBitmapCache[cacheKey]?.let { return it }
        val markerLayout = layoutInflater?.inflate(R.layout.arrived_marker_layout, null)
        val markerImage = markerLayout?.findViewById<View?>(R.id.marker_image) as ImageView
        val markerRating = markerLayout?.findViewById<View?>(R.id.marker_text) as TextView
        markerImage.setImageResource(R.drawable.ic_arrived_marker)
        markerRating.text = text
        markerRating.visibility = if (text.isNullOrEmpty()) View.GONE else View.VISIBLE
        markerLayout?.measure(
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
        // Scale down the arrived marker (larger scale for readability)
        val scale = MarkerHelper.MARKER_SCALE_ARRIVED
        val scaledWidth = (bitmap.width * scale).toInt()
        val scaledHeight = (bitmap.height * scale).toInt()
        val result = Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true)
        arriveTextBitmapCache[cacheKey] = result
        return result
    }

    fun getArriveTextBitmap(context: Context, text: String?, fontSize: Int): Bitmap {
// ic_centre_pin_big
        val textView = TextView(context)
        val textToWrite = if (text == null) "--" else text
        textView.text = textToWrite
        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (2 * fontSize.toFloat()).toInt().toFloat())
        val typeface = ResourcesCompat.getFont(context, R.font.poppins_semibold)
        //textView.setGravity(Gravity.CENTER | Gravity.CENTER);
        textView.setTypeface(typeface)
        val boundsText = Rect()
        val width = (220.0f * 0.85 * 2).toInt()
        val height = (100.0f * 0.85 * 2).toInt()

        val conf = Bitmap.Config.ARGB_8888
        val bmpText = Bitmap.createBitmap(width, height, conf)

        val paint: Paint = textView.paint
        paint.getTextBounds(textToWrite, 0, textView.length(), boundsText)
        paint.textAlign = Paint.Align.CENTER
        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL


        val canvasText = Canvas(bmpText)
        val shape = context.resources.getDrawable(R.drawable.arrived_marker_ic)
        shape.setBounds(0, 0, bmpText.width, bmpText.height)
        shape.draw(canvasText)
        if (text != null) {
            canvasText.drawText(
                textToWrite,
                (canvasText.width / 2).toFloat(),
                (25f * 2),
                paint
            )
        } else {
            canvasText.drawText(
                textToWrite,
                (canvasText.width / 2).toFloat(),
                (25f * 2),
                paint
            )
        }
        // Scale down the arrived marker (larger scale for readability)
        val scale = MarkerHelper.MARKER_SCALE_ARRIVED
        val scaledWidth = (bmpText.width * scale).toInt()
        val scaledHeight = (bmpText.height * scale).toInt()
        return Bitmap.createScaledBitmap(bmpText, scaledWidth, scaledHeight, true)
    }

    fun getScheduleDateTextBitmapSvg(
        layoutInflater: LayoutInflater?,
        text: String?,
        fontSize: Int
    ): Bitmap {
        val cacheKey = "${text.orEmpty()}:$fontSize"
        scheduleTextBitmapCache[cacheKey]?.let { return it }
        val markerLayout = layoutInflater?.inflate(R.layout.schedule_marker_layout, null)
        val markerImage = markerLayout?.findViewById<View?>(R.id.marker_image) as ImageView
        val markerRating = markerLayout.findViewById<View?>(R.id.marker_text) as TextView
        markerImage.setImageResource(R.drawable.ic_schedule_marker)
        markerRating.text = text
        markerRating.visibility = if (text.isNullOrEmpty()) View.GONE else View.VISIBLE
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
        // Scale down the schedule marker (larger scale for readability)
        val scale = MarkerHelper.MARKER_SCALE_ARRIVED
        val scaledWidth = (bitmap.width * scale).toInt()
        val scaledHeight = (bitmap.height * scale).toInt()
        val result = Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true)
        scheduleTextBitmapCache[cacheKey] = result
        return result
    }

    fun bitmapDescriptorFromVector(mContext: Context, vectorResId: Int): BitmapDescriptor {
        vectorDescriptorCache[vectorResId]?.let { return it }
        val vectorDrawable = ContextCompat.getDrawable(mContext, vectorResId)
        vectorDrawable!!.setBounds(
            0,
            0,
            vectorDrawable!!.intrinsicWidth,
            vectorDrawable!!.intrinsicHeight
        )
        val bitmap = Bitmap.createBitmap(
            vectorDrawable!!.intrinsicWidth,
            vectorDrawable!!.intrinsicHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        vectorDrawable.draw(canvas)
        
        // Scale down the marker based on its resource ID
        val scale = when (vectorResId) {
            R.drawable.ic_source_no_driver, R.drawable.ic_destination_no_driver -> 
                MarkerHelper.NO_DRIVER_MARKER_SCALE
            R.drawable.ic_setmap_source, R.drawable.ic_destination_pin, R.drawable.ic_bid_marker ->
                MarkerHelper.PICKUP_DROP_MARKER_SCALE
            else -> 
                MarkerHelper.MARKER_SCALE
        }
        
        val scaledWidth = (bitmap.width * scale).toInt()
        val scaledHeight = (bitmap.height * scale).toInt()
        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true)
        val descriptor = BitmapDescriptorFactory.fromBitmap(scaledBitmap)
        vectorDescriptorCache[vectorResId] = descriptor
        return descriptor
    }
}