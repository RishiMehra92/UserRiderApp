package com.inride.client.presentation.dialog

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.StateListDrawable
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition

class SelectorBitmapLoader(private val context: Context) {

    private var imageView: ImageView? = null
    private var bitmapNormal: Bitmap? = null
    private var bitmapPressed: Bitmap? = null
    private var callback: Callback? = null
    private var setDrawable: Boolean = false

    private val targetNormal = object : CustomTarget<Bitmap>() {
        override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
            bitmapNormal = resource
            checkAndSetSelector()
        }

        override fun onLoadCleared(placeholder: Drawable?) {
            bitmapNormal = null
        }
    }

    private val targetPressed = object : CustomTarget<Bitmap>() {
        override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
            bitmapPressed = resource
            checkAndSetSelector()
        }

        override fun onLoadCleared(placeholder: Drawable?) {
            bitmapPressed = null
        }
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

        Glide.with(context).clear(targetNormal)
        Glide.with(context).clear(targetPressed)

        Glide.with(context).asBitmap().load(urlNormal)
            .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
            .override(imageView.width.takeIf { it > 0 } ?: 160, imageView.height.takeIf { it > 0 } ?: 160)
            .into(targetNormal)
        Glide.with(context).asBitmap().load(urlPressed)
            .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
            .override(imageView.width.takeIf { it > 0 } ?: 160, imageView.height.takeIf { it > 0 } ?: 160)
            .into(targetPressed)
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
