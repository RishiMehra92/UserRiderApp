package com.inride.client.core.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class CustomWaveSeekBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    
    private val paintProgress = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLUE
    }
    private val paintBackground = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GRAY
    }
    
    private var amplitudes: List<Integer> = ArrayList()
    private var progress = 0

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val barWidth = 5
        val gap = 2

        for (i in amplitudes.indices) {
            val left = i * (barWidth + gap)
            val top = height - amplitudes[i].toInt()
            val right = left + barWidth
            val bottom = height

            canvas.drawRect(
                left.toFloat(),
                top.toFloat(),
                right.toFloat(),
                bottom.toFloat(),
                if (i <= progress) paintProgress else paintBackground
            )
        }
    }

    fun setAmplitudes(amps: List<Integer>) {
        this.amplitudes = amps
        invalidate()
    }

    fun setProgress(progress: Int) {
        this.progress = progress
        invalidate()
    }
}
