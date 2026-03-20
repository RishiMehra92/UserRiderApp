package com.inride.client.core.receiver

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.inride.client.R
import com.inride.client.core.interfaces.Internetchange
import com.inride.client.core.util.MyApplication.Companion.getInstance
import com.inride.client.presentation.theme.PoppinsText
import kotlinx.coroutines.delay

class MyInternetReceiver : BroadcastReceiver {
    var mActivity: Activity? = null
    var isInternetClose: Boolean = false
    var internetState: Internetchange? = null

    constructor(myActivity: Activity?) {
        this.mActivity = myActivity
    }

    constructor()

    override fun onReceive(context: Context, intent: Intent?) {
        if (mActivity != null) {
            internetState = mActivity as Internetchange

            val status = getInstance().isOnline()

            Log.e("SHUBHAMJAINNN--", status.toString() + "")
            if (status) {
                if (isInternetClose) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        showComposeSnackbar("Back Online", isOnline = true, mActivity!!)
                        internetState!!.onInternetStateChange(status)
                    }, 3000)
                }
            } else {
                isInternetClose = true
                internetState!!.onInternetStateChange(status)
                showComposeSnackbar(context.getString(R.string.no_internet), isOnline = false, mActivity!!)
            }
        }
    }

    private fun showComposeSnackbar(msg: String, isOnline: Boolean, activity: Activity) {
        activity.runOnUiThread {
            val rootView = activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)

            // Remove any existing snackbar ComposeView
            val existingTag = rootView.findViewWithTag<ComposeView>("compose_snackbar")
            existingTag?.let { rootView.removeView(it) }

            val composeView = ComposeView(activity).apply {
                tag = "compose_snackbar"

                // Set lifecycle owners for Compose
                val lifecycleOwner = activity as? androidx.lifecycle.LifecycleOwner
                val savedStateOwner = activity as? androidx.savedstate.SavedStateRegistryOwner
                lifecycleOwner?.let { setViewTreeLifecycleOwner(it) }
                savedStateOwner?.let { setViewTreeSavedStateRegistryOwner(it) }

                setContent {
                    InternetSnackbar(
                        message = msg,
                        isOnline = isOnline,
                        autoDismiss = isOnline,
                        onDismiss = {
                            rootView.removeView(this)
                        }
                    )
                }
            }

            val params = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM
                bottomMargin = 50
            }

            rootView.addView(composeView, params)
        }
    }
}

@Composable
private fun InternetSnackbar(
    message: String,
    isOnline: Boolean,
    autoDismiss: Boolean,
    onDismiss: () -> Unit
) {
    var visible by remember { mutableStateOf(true) }

    val poppinsMedium = FontFamily(
        Font(R.font.poppins_medium, FontWeight.Medium)
    )

    val backgroundColor = if (isOnline) {
        Color(0xFF2EA058) // green_status
    } else {
        Color(0xFFC91D2B) // red
    }

    LaunchedEffect(autoDismiss) {
        if (autoDismiss) {
            delay(3000)
            visible = false
            delay(300) // wait for exit animation
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(
                    color = backgroundColor,
                    shape = RoundedCornerShape(13.dp)
                )
                .height(60.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            PoppinsText(
                text = message,
                color = Color.White,
                fontSize = 16.sp,
               // fontFamily = poppinsMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
//            Text(
//                text = message,
//                color = Color.White,
//                fontSize = 16.sp,
//                fontFamily = poppinsMedium,
//                fontWeight = FontWeight.Medium,
//                modifier = Modifier.padding(horizontal = 10.dp)
//            )
        }
    }
}
