package com.inride.client.core.util

import android.content.Context
import android.graphics.Matrix
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.appcompat.widget.AppCompatImageView

/**
 * A custom ImageView that supports pinch-to-zoom and pan gestures.
 * Used as a map placeholder while Google Maps loads.
 */
class ZoomableImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {

    private val imageMatrix = Matrix()
    private val savedMatrix = Matrix()

    private var mode = NONE

    private var startX = 0f
    private var startY = 0f
    private var midX = 0f
    private var midY = 0f

    private var minScale = 1f
    private var maxScale = 4f
    private var currentScale = 1f

    private val scaleDetector: ScaleGestureDetector

    companion object {
        private const val NONE = 0
        private const val DRAG = 1
        private const val ZOOM = 2
    }

    init {
        scaleType = ScaleType.MATRIX
        scaleDetector = ScaleGestureDetector(context, ScaleListener())
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        fitImageToView()
    }

    private fun fitImageToView() {
        val drawable = drawable ?: return
        val dWidth = drawable.intrinsicWidth.toFloat()
        val dHeight = drawable.intrinsicHeight.toFloat()
        val vWidth = width.toFloat()
        val vHeight = height.toFloat()

        if (dWidth == 0f || dHeight == 0f || vWidth == 0f || vHeight == 0f) return

        // Scale to fill (centerCrop behavior)
        val scale = maxOf(vWidth / dWidth, vHeight / dHeight)
        minScale = scale
        currentScale = scale

        val dx = (vWidth - dWidth * scale) / 2f
        val dy = (vHeight - dHeight * scale) / 2f

        imageMatrix.setScale(scale, scale)
        imageMatrix.postTranslate(dx, dy)
        setImageMatrix(imageMatrix)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)

        when (event.action and MotionEvent.ACTION_MASK) {
            MotionEvent.ACTION_DOWN -> {
                savedMatrix.set(imageMatrix)
                startX = event.x
                startY = event.y
                mode = DRAG
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                savedMatrix.set(imageMatrix)
                midX = (event.getX(0) + event.getX(1)) / 2f
                midY = (event.getY(0) + event.getY(1)) / 2f
                mode = ZOOM
            }
            MotionEvent.ACTION_MOVE -> {
                if (mode == DRAG) {
                    imageMatrix.set(savedMatrix)
                    val dx = event.x - startX
                    val dy = event.y - startY
                    imageMatrix.postTranslate(dx, dy)
                    constrainTranslation()
                    setImageMatrix(imageMatrix)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                mode = NONE
            }
        }

        return true
    }

    private fun constrainTranslation() {
        val drawable = drawable ?: return
        val values = FloatArray(9)
        imageMatrix.getValues(values)

        val transX = values[Matrix.MTRANS_X]
        val transY = values[Matrix.MTRANS_Y]
        val scaleX = values[Matrix.MSCALE_X]
        val scaleY = values[Matrix.MSCALE_Y]

        val scaledWidth = drawable.intrinsicWidth * scaleX
        val scaledHeight = drawable.intrinsicHeight * scaleY
        val viewWidth = width.toFloat()
        val viewHeight = height.toFloat()

        var fixTransX = 0f
        var fixTransY = 0f

        // If image is wider than view, keep edges within bounds
        if (scaledWidth >= viewWidth) {
            if (transX > 0) fixTransX = -transX
            if (transX + scaledWidth < viewWidth) fixTransX = viewWidth - (transX + scaledWidth)
        } else {
            // Center horizontally
            fixTransX = (viewWidth - scaledWidth) / 2f - transX
        }

        if (scaledHeight >= viewHeight) {
            if (transY > 0) fixTransY = -transY
            if (transY + scaledHeight < viewHeight) fixTransY = viewHeight - (transY + scaledHeight)
        } else {
            fixTransY = (viewHeight - scaledHeight) / 2f - transY
        }

        imageMatrix.postTranslate(fixTransX, fixTransY)
    }

    private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            var scaleFactor = detector.scaleFactor

            val newScale = currentScale * scaleFactor
            if (newScale < minScale) {
                scaleFactor = minScale / currentScale
            } else if (newScale > maxScale) {
                scaleFactor = maxScale / currentScale
            }

            currentScale *= scaleFactor
            imageMatrix.postScale(scaleFactor, scaleFactor, detector.focusX, detector.focusY)
            constrainTranslation()
            setImageMatrix(imageMatrix)
            return true
        }
    }
}
