package com.inride.client.core.receiver

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Handler
import android.util.Log
import android.view.View
import android.view.animation.TranslateAnimation
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.inride.client.R
import com.inride.client.core.util.MyApplication.Companion.getInstance

class MyReceiver : BroadcastReceiver {
    var mActivity: Activity? = null
    var isInternetClose: Boolean = false
    var relInternet: RelativeLayout? = null
    var relMaster: RelativeLayout? = null
    var llMaster: LinearLayout? = null
    var tvInternetMessagr: TextView? = null
    var menuImgViewForNoInternet: ImageView? = null
    var menuImgView: ImageView? = null
    var btnBackWhenNoInternet: ImageView? = null
    var btnBack: ImageView? = null
    var tvInternetMessageWhereTo: TextView? = null
    var relInternetWhereTo: RelativeLayout? = null
    var relativeFindDriver: RelativeLayout? = null
    var llPlacePickerMain: ConstraintLayout? = null // Legacy, always null after Compose migration

    constructor(myActivity: Activity?) {
        this.mActivity = myActivity
    }

    constructor()

    /** Check if place picker compose overlay is visible */
    private fun isPlacePickerVisible(): Boolean {
        return (mActivity as? com.inride.client.presentation.home.HomeActivityNew)
            ?.isComposePlacePickerVisible() == true
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (mActivity != null) {
            // llPlacePickerMain removed (Compose migration) — use isPlacePickerVisible() helper instead
            relInternet = mActivity!!.findViewById<RelativeLayout?>(R.id.relInternet)
            // relMaster & llMaster — removed, XML layout deleted (Compose migration)
            tvInternetMessagr = mActivity!!.findViewById<TextView?>(R.id.tvInternetMessagr)
            menuImgViewForNoInternet =
                mActivity!!.findViewById<ImageView?>(R.id.menuImgViewForNoInternet)
            relativeFindDriver = mActivity!!.findViewById<RelativeLayout?>(R.id.relativeFindDriver)
            menuImgView = mActivity!!.findViewById<ImageView?>(R.id.menuImgView)
            btnBackWhenNoInternet = mActivity!!.findViewById<ImageView?>(R.id.btnBackWhenNoInternet)
            btnBack = mActivity!!.findViewById<ImageView?>(R.id.btnBack)
            relInternetWhereTo = mActivity!!.findViewById<RelativeLayout?>(R.id.relInternetWhereTo)
            tvInternetMessageWhereTo =
                mActivity!!.findViewById<TextView?>(R.id.tvInternetMessageWhereTo)
        }
        val status = getInstance().isOnline()

        Log.e("SHUBHAMJAINNN--", status.toString() + "")

        if (status) {
            // MAnage for ignoring display snackbar every time
            if (isInternetClose) {
                relInternet!!.setBackgroundColor(context.getColor(R.color.green_bar))
                if (relInternetWhereTo != null) {
                    relInternetWhereTo!!.setBackgroundColor(context.getColor(R.color.green_bar))
                }
                if (relMaster != null) {
                    relMaster!!.setBackgroundColor(context.getColor(R.color.green_bar))
                }
                if (llMaster != null) {
                    llMaster!!.setBackgroundColor(context.getColor(R.color.green_bar))
                }
                if (btnBackWhenNoInternet != null) {
                    btnBackWhenNoInternet!!.setVisibility(View.VISIBLE)
                }
                if (btnBack != null) {
                    btnBack!!.setVisibility(View.GONE)
                }
                relInternet!!.setVisibility(View.VISIBLE)
                if (relInternetWhereTo != null) {
                    relInternetWhereTo!!.setVisibility(View.VISIBLE)
                }
                if (tvInternetMessageWhereTo != null) {
                    tvInternetMessageWhereTo!!.setText("Back Online")
                }
                tvInternetMessagr!!.setText("Back Online")

                val handler = Handler()
                handler.postDelayed(object : Runnable {
                    override fun run() {
                        relInternet!!.setVisibility(View.GONE)
                        if (relInternetWhereTo != null) {
                            relInternetWhereTo!!.setVisibility(View.GONE)
                        }
                        if (relativeFindDriver != null && relativeFindDriver!!.getVisibility() == View.VISIBLE) {
                            menuImgView!!.setVisibility(View.GONE)
                            menuImgViewForNoInternet!!.setVisibility(View.GONE)
                        } else if (isPlacePickerVisible()) {
                            menuImgView!!.setVisibility(View.GONE)
                            menuImgViewForNoInternet!!.setVisibility(View.GONE)
                        } else {
                            if (menuImgViewForNoInternet != null && menuImgView != null) {
                                menuImgView!!.setVisibility(View.VISIBLE)
                                menuImgViewForNoInternet!!.setVisibility(View.GONE)
                            }
                        }

                        if (relMaster != null) {
                            relMaster!!.setBackgroundColor(Color.WHITE)
                        }
                        if (llMaster != null) {
                            llMaster!!.setBackgroundColor(Color.WHITE)
                        }

                        if (btnBackWhenNoInternet != null) {
                            btnBackWhenNoInternet!!.setVisibility(View.GONE)
                        }
                        if (btnBack != null) {
                            btnBack!!.setVisibility(View.VISIBLE)
                        }
                    }
                }, 3000)
            }
        } else {
            isInternetClose = true

            if (relInternetWhereTo != null) {
                relInternetWhereTo!!.setVisibility(View.VISIBLE)
                relInternetWhereTo!!.setBackgroundColor(context.getColor(R.color.red))
                relInternetWhereTo!!.setVisibility(View.VISIBLE)
            }

            if (tvInternetMessageWhereTo != null) {
                tvInternetMessageWhereTo!!.setText("No connection")
            }

            if (relInternet != null) {
                relInternet!!.setVisibility(View.VISIBLE)
                relInternet!!.setBackgroundColor(context.getColor(R.color.red))
                relInternet!!.setVisibility(View.VISIBLE)
            }

            if (tvInternetMessagr != null) {
                tvInternetMessagr!!.setText("No connection")
            }

            if (relativeFindDriver != null && relativeFindDriver!!.getVisibility() == View.VISIBLE) {
                menuImgView!!.setVisibility(View.GONE)
                menuImgViewForNoInternet!!.setVisibility(View.GONE)
            } else if (isPlacePickerVisible()) {
                menuImgView!!.setVisibility(View.GONE)
                menuImgViewForNoInternet!!.setVisibility(View.GONE)
            } else {
                if (menuImgViewForNoInternet != null && menuImgView != null) {
                    menuImgView!!.setVisibility(View.GONE)
                    menuImgViewForNoInternet!!.setVisibility(View.VISIBLE)
                }
            }

            if (relMaster != null) {
                relMaster!!.setBackgroundColor(context.getColor(R.color.red))
            }
            if (llMaster != null) {
                llMaster!!.setBackgroundColor(context.getColor(R.color.red))
            }

            if (btnBackWhenNoInternet != null) {
                btnBackWhenNoInternet!!.setVisibility(View.VISIBLE)
            }
            if (btnBack != null) {
                btnBack!!.setVisibility(View.GONE)
            }
        }
    }

    companion object {
        fun slideToBottom(view: View) {
            val animate = TranslateAnimation(0f, 0f, 0f, view.getHeight().toFloat())
            animate.setDuration(4000)
            animate.setFillAfter(true)
            view.startAnimation(animate)
            view.setVisibility(View.GONE)
        }

        fun slideToTop(view: View) {
            val animate = TranslateAnimation(0f, 0f, view.getHeight().toFloat(), 0f)
            animate.setDuration(2000)
            animate.setFillAfter(true)
            view.startAnimation(animate)
            view.setVisibility(View.VISIBLE)
        }
    }
}