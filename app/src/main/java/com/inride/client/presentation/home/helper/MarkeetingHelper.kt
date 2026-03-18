package com.inride.client.presentation.home.helper

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.squareup.picasso.Picasso
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.text.equals

class MarkeetingHelper {
    fun getTimeDiffForMarketing(scheduleDate: String): Long {
        val currentdate = SimpleDateFormat("yyyy-mm-dd'T'HH:mm a", Locale.getDefault())
        val cdate = currentdate.format(Date())
        val start_date = cdate
        val end_date = scheduleDate

        val sdf = SimpleDateFormat("yyyy-mm-dd'T'HH:mm a")
        try {
            val d1 = sdf.parse(start_date)
            val d2 = sdf.parse(end_date)
            val difference_In_Time = d2!!.time - d1!!.time
            // Calculate time difference in
            // seconds, minutes, hours, years,
            // and days
            (difference_In_Time / (1000 * 60)) % 60
            val difference_In_Hours = (difference_In_Time / (1000 * 60 * 60)) % 24
            (difference_In_Time / (1000L * 60 * 60 * 24 * 365))
            (difference_In_Time / (1000 * 60 * 60 * 24)) % 365
            return difference_In_Hours
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return 0
    }

    fun getDayDiffForMarketing(scheduleDate: String): Long {
        val currentdate = SimpleDateFormat("yyyy-mm-dd'T'HH:mm a", Locale.getDefault())
        val cdate = currentdate.format(Date())
        val start_date = cdate
        val end_date = scheduleDate

        val sdf = SimpleDateFormat("yyyy-mm-dd'T'HH:mm a")
        try {
            val d1 = sdf.parse(start_date)
            val d2 = sdf.parse(end_date)
            val difference_In_Time = d2!!.time - d1!!.time
            // Calculate time difference in
            // seconds, minutes, hours, years,
            // and days
            (difference_In_Time / (1000 * 60)) % 60
            (difference_In_Time / (1000 * 60 * 60)) % 24
            (difference_In_Time / (1000L * 60 * 60 * 24 * 365))
            val difference_In_Days = (difference_In_Time / (1000 * 60 * 60 * 24)) % 365
            return difference_In_Days
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return 0
    }

    fun ShowMarketingPopup(mContext: Context) {
        val currentdate = SimpleDateFormat("yyyy-mm-dd'T'HH:mm a", Locale.getDefault())
        val cdate = currentdate.format(Date())
        Preferences.save(mContext, Preferences.KEY_LAST_SYNC_TIME, cdate)

        if (Preferences.get(mContext, Preferences.POPUP_URL) != "" &&
            !Preferences.getBool(mContext, Preferences.IS_POPUP_DISPLAYED)
        ) {
            Preferences.saveBool(mContext, Preferences.IS_POPUP_DISPLAYED, false)
            val dialog = Dialog(mContext, android.R.style.Theme_Translucent_NoTitleBar)
            dialog.setContentView(R.layout.popup_from_api)
            //dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            val imagefromAPi = dialog.findViewById<ImageView?>(R.id.iv_image)
            dialog.findViewById<ImageView?>(R.id.imgBack)
            //   RoundedImageView nav_imageProfile = dialog.binding.includeNavHeader.navImageProfile;
            val relativePp = dialog.findViewById<RelativeLayout>(R.id.relativePp)

            //RelativeLayout relative_Popup=dialog.findViewById(R.id.relative_Popup);
            relativePp.setOnClickListener(object : View.OnClickListener {
                override fun onClick(view: View?) {
                    val url = Preferences.get(mContext, Preferences.GOTO_URL)

                    if (!url.equals("", ignoreCase = true)) {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW)
                            intent.data = Uri.parse(url)
                            mContext.startActivity(intent)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }

                        Handler().postDelayed(object : Runnable {
                            override fun run() {
                                dialog.dismiss()
                            }
                        }, 600)
                    } else {
                        dialog.dismiss()
                    }
                }
            })

            Log.e("POPUP_URL", Preferences.get(mContext, Preferences.POPUP_URL))

            Picasso.get().load(Preferences.get(mContext, Preferences.POPUP_URL)).into(imagefromAPi)
            //   Picasso.get().load(Preferences.get(mContext, Preferences.POPUP_URL)).into(nav_imageProfile);
            dialog.show()
        }
    }
}