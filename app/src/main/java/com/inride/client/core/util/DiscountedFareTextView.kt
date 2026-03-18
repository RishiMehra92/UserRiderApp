package com.inride.client.core.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import com.inride.client.R

/**
 * Created by Parminder Singh on 2/13/17.
 */
/**
 * Draws diagonal line across the textview
 */
class DiscountedFareTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : AppCompatTextView(context, attrs) {

    private var paint: Paint? = null

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        if (paint == null) {
            paint = Paint().apply {
                color = ContextCompat.getColor(context, R.color.text_color_light)
                style = Paint.Style.FILL
                isStrikeThruText = true
                strokeWidth = 6f
                flags = Paint.ANTI_ALIAS_FLAG
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paint?.let {
            canvas.drawLine(0f, height * 0.5f, width.toFloat(), height * 0.5f, it)
        }
    }
}
