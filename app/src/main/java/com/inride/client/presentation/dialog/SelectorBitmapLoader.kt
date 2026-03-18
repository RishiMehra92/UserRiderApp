package com.inride.client.presentation.dialog

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.StateListDrawable
import android.widget.ImageView

import com.squareup.picasso.Picasso
import com.squareup.picasso.Target


class SelectorBitmapLoader(private val context: Context) {

    private var imageView: ImageView? = null
    private var bitmapNormal: Bitmap? = null
    private var bitmapPressed: Bitmap? = null
    private var callback: Callback? = null
    private var setDrawable: Boolean = false

    private val targetNormal: Target = object : Target {
        override fun onBitmapLoaded(bitmap: Bitmap, loadedFrom: Picasso.LoadedFrom) {
            bitmapNormal = bitmap
            checkAndSetSelector()
        }

        override fun onBitmapFailed(e: Exception, errorDrawable: Drawable?) {}

        override fun onPrepareLoad(drawable: Drawable?) {}
    }

    private val targetPressed: Target = object : Target {
        override fun onBitmapLoaded(bitmap: Bitmap, loadedFrom: Picasso.LoadedFrom) {
            bitmapPressed = bitmap
            checkAndSetSelector()
        }

        override fun onBitmapFailed(e: Exception, errorDrawable: Drawable?) {}

        override fun onPrepareLoad(drawable: Drawable?) {}
    }

    fun loadSelector(
        imageView: ImageView,
        urlNormal: String,
        urlPressed: String,
        callback: Callback,
        setDrawable: Boolean
    ) {
        this.setDrawable = setDrawable
        this.imageView = imageView
        this.bitmapNormal = null
        this.bitmapPressed = null
        this.callback = callback

        Picasso.get().cancelRequest(targetNormal)
        Picasso.get().cancelRequest(targetPressed)

        Picasso.get().load(urlNormal).into(targetNormal)
        Picasso.get().load(urlPressed).into(targetPressed)
    }

    private fun checkAndSetSelector() {
        if (bitmapNormal != null && bitmapPressed != null) {
            val states = StateListDrawable()
            states.addState(
                intArrayOf(android.R.attr.state_pressed),
                BitmapDrawable(context.resources, bitmapPressed)
            )
            states.addState(
                intArrayOf(),
                BitmapDrawable(context.resources, bitmapNormal)
            )
            if (imageView != null && setDrawable) {
                imageView!!.setImageDrawable(states)
            }
            callback?.onSuccess(states)
        }
    }

    interface Callback {
        fun onSuccess(drawable: Drawable)
    }
}
