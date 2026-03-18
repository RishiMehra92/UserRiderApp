package com.inride.client.core.util

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.TextView

class ASSL {
    private var rv: ViewGroup? = null
    private var context: Context? = null
    private var density = 0.0f
    private var heightp = 0
    private var widthp = 0

    constructor(context: Context, rootLayout: ViewGroup, layoutHeight: Int, layoutWidth: Int, isFullscreen: Boolean) {
        this.context = context
        this.rv = rootLayout
        this.heightp = layoutHeight
        this.widthp = layoutWidth

        val metrics = this.context?.resources?.displayMetrics
        height = metrics?.heightPixels?.toFloat() ?: 0f
        width = metrics?.widthPixels?.toFloat() ?: 0f
        this.density = metrics?.density ?: 0f

        if (!isFullscreen) {
            height -= (24.0f * this.density)
        }

        scale()
    }

    constructor(context: Context, layoutHeight: Int, layoutWidth: Int, isFullscreen: Boolean) {
        this.context = context
        this.rv = null
        this.heightp = layoutHeight
        this.widthp = layoutWidth

        val metrics = this.context?.resources?.displayMetrics
        height = metrics?.heightPixels?.toFloat() ?: 0f
        width = metrics?.widthPixels?.toFloat() ?: 0f
        this.density = metrics?.density ?: 0f

        if (!isFullscreen) {
            height -= (24.0f * this.density)
        }
        scaleX = width / this.widthp
        scaleY = height / this.heightp
    }

    private fun scale() {
        scaleX = width / this.widthp
        scaleY = height / this.heightp
        rv?.let { DoMagic(it) }
    }

    companion object {
        var scaleX = 0f
            private set
        var scaleY = 0f
            private set
        var height = 0f
            private set
        var width = 0f
            private set

        @JvmStatic
        fun Xscale(): Float = scaleX

        @JvmStatic
        fun Yscale(): Float = scaleY

        fun minRatio(): Float = Math.min(scaleX, scaleY)

        @JvmStatic
        fun closeActivity(rootLayout: View?) {
            try {
                if (rootLayout == null) return
                
                rootLayout.background?.callback = null

                if (rootLayout is ViewGroup && rootLayout !is AdapterView<*>) {
                    for (i in 0 until rootLayout.childCount) {
                        closeActivity(rootLayout.getChildAt(i))
                    }
                    try {
                        rootLayout.removeAllViews()
                    } catch (ignored: UnsupportedOperationException) {
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        @JvmStatic
        fun DoMagic(rootLayout: View) {
            if (rootLayout.tag?.toString() == "DontTouchMe") return

            if (rootLayout is TextView) {
                val newTextSize = rootLayout.textSize * scaleX
                rootLayout.setTextSize(0, newTextSize)
            }

            val layoutParams = rootLayout.layoutParams
            val tag = rootLayout.tag?.toString()

            if (tag != null) {
                when (tag) {
                    "mwar" -> {
                        if (layoutParams.width != -2 && layoutParams.width != -1) {
                            layoutParams.width = (layoutParams.width * scaleX).toInt()
                        }
                        if (layoutParams.height != -2 && layoutParams.height != -1) {
                            layoutParams.height = (layoutParams.height * scaleX).toInt()
                        }
                    }
                    "mhar" -> {
                        if (layoutParams.width != -2 && layoutParams.width != -1) {
                            layoutParams.width = (layoutParams.width * scaleY).toInt()
                        }
                        if (layoutParams.height != -2 && layoutParams.height != -1) {
                            layoutParams.height = (layoutParams.height * scaleY).toInt()
                        }
                    }
                    "mlar" -> {
                        if (scaleY < scaleX) {
                            if (layoutParams.width != -2 && layoutParams.width != -1) {
                                layoutParams.width = (layoutParams.width * scaleY).toInt()
                            }
                            if (layoutParams.height != -2 && layoutParams.height != -1) {
                                layoutParams.height = (layoutParams.height * scaleY).toInt()
                            }
                        } else {
                            if (layoutParams.width != -2 && layoutParams.width != -1) {
                                layoutParams.width = (layoutParams.width * scaleX).toInt()
                            }
                            if (layoutParams.height != -2 && layoutParams.height != -1) {
                                layoutParams.height = (layoutParams.height * scaleX).toInt()
                            }
                        }
                    }
                    "DontTouchMe" -> {
                        // Already handled
                    }
                    else -> {
                        if (layoutParams.width != -2 && layoutParams.width != -1) {
                            layoutParams.width = (layoutParams.width * scaleX).toInt()
                        }
                        if (layoutParams.height != -2 && layoutParams.height != -1) {
                            layoutParams.height = (layoutParams.height * scaleY).toInt()
                        }
                    }
                }
            } else {
                if (layoutParams.width != -2 && layoutParams.width != -1) {
                    layoutParams.width = (layoutParams.width * scaleX).toInt()
                }
                if (layoutParams.height != -2 && layoutParams.height != -1) {
                    layoutParams.height = (layoutParams.height * scaleY).toInt()
                }
            }

            if (layoutParams is ViewGroup.MarginLayoutParams) {
                layoutParams.leftMargin = (layoutParams.leftMargin * scaleX).toInt()
                layoutParams.topMargin = (layoutParams.topMargin * scaleY).toInt()
                layoutParams.rightMargin = (layoutParams.rightMargin * scaleX).toInt()
                layoutParams.bottomMargin = (layoutParams.bottomMargin * scaleY).toInt()
                try {
                    layoutParams.marginStart = (layoutParams.marginStart * scaleX).toInt()
                    layoutParams.marginEnd = (layoutParams.marginEnd * scaleX).toInt()
                } catch (ignored: Exception) {
                }
            }

            rootLayout.layoutParams = layoutParams

            try {
                rootLayout.setPaddingRelative(
                    (rootLayout.paddingStart * scaleX).toInt(),
                    (rootLayout.paddingTop * scaleY).toInt(),
                    (rootLayout.paddingEnd * scaleX).toInt(),
                    (rootLayout.paddingBottom * scaleY).toInt()
                )
            } catch (ignored: Exception) {
            }

            if (rootLayout is ViewGroup) {
                for (i in 0 until rootLayout.childCount) {
                    val child = rootLayout.getChildAt(i)
                    if (child.tag?.toString()?.equals("DontTouchMe", ignoreCase = true) != true) {
                        DoMagic(child)
                    }
                }
            }
        }
    }
}
