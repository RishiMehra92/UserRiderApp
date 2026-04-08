package com.inride.client.presentation.home.helper

import android.app.Dialog
import android.content.Context
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import android.content.Intent
import android.net.Uri
import android.os.Handler
import com.inride.client.core.util.AppLogger
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.theme.InRideColors
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.text.equals

class MarkeetingHelper {
    private val logger = AppLogger.create<MarkeetingHelper>()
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

            val dialog = android.app.Dialog(mContext, android.R.style.Theme_Translucent_NoTitleBar)

            // Create and set the Compose view as content
            val composeView = androidx.compose.ui.platform.ComposeView(mContext).apply {
                setContent {
                    MarketingPopupContent(
                        imageUrl = Preferences.get(mContext, Preferences.POPUP_URL),
                        onDismiss = { dialog.dismiss() },
                        onNavigate = {
                            val url = Preferences.get(mContext, Preferences.GOTO_URL)
                            if (!url.equals("", ignoreCase = true)) {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW)
                                    intent.data = Uri.parse(url)
                                    mContext.startActivity(intent)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                                Handler().postDelayed({ dialog.dismiss() }, 600)
                            } else {
                                dialog.dismiss()
                            }
                        }
                    )
                }
            }

            dialog.setContentView(composeView)
            logger.e("Marketing popup URL: ${Preferences.get(mContext, Preferences.POPUP_URL)}")
            dialog.show()
            // Set lifecycle owner on dialog's window so ComposeView can find it
            dialog.window?.decorView?.let { decorView ->
                if (mContext is androidx.lifecycle.LifecycleOwner) {
                    decorView.setViewTreeLifecycleOwner(mContext as androidx.lifecycle.LifecycleOwner)
                }
                if (mContext is androidx.savedstate.SavedStateRegistryOwner) {
                    decorView.setViewTreeSavedStateRegistryOwner(mContext as androidx.savedstate.SavedStateRegistryOwner)
                }
            }
        }
    }

    @Composable
    fun MarketingPopupContent(
        imageUrl: String,
        onDismiss: () -> Unit,
        onNavigate: () -> Unit
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x80000000)) // Semi-transparent overlay
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .padding(16.dp)
                    .clickable(onClick = onNavigate),
                shape = RoundedCornerShape(40.dp)
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Marketing Popup Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Close button (hidden)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 40.dp, end = 30.dp)
                    .size(35.dp)
                    .background(color = InRideColors.White, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_close_pay_red),
                    contentDescription = "Close",
                    tint = InRideColors.Red,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}