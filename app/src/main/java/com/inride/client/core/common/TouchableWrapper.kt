package com.inride.client.core.common

import android.content.Context
import android.view.MotionEvent
import android.widget.FrameLayout

class TouchableWrapper(context: Context) : FrameLayout(context) {

    private var onTouchListener: OnTouchListener? = null

    fun setTouchListener(onTouchListener: OnTouchListener?) {
        this.onTouchListener = onTouchListener
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> onTouchListener?.onTouch()
            MotionEvent.ACTION_UP -> onTouchListener?.onRelease()
        }
        return super.dispatchTouchEvent(event)
    }

    interface OnTouchListener {
        fun onTouch()
        fun onRelease()
    }
}
