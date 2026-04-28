package com.inride.client.core.util

import android.app.Activity
import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText
import kotlinx.coroutines.delay


object AppToast {


    fun show(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }


    fun showComposeToast(
        activity: Activity,
        message: String,
        backgroundColor: Color = InRideColors.DarkBlue,
        duration: Long = 3000L,
        showInCenter: Boolean = false
    ) {
        activity.runOnUiThread {
            val rootView = activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)

            // Remove any existing universal toast to avoid stacking
            val existingTag = rootView.findViewWithTag<ComposeView>("universal_compose_toast")
            existingTag?.let { rootView.removeView(it) }

            val composeView = ComposeView(activity).apply {
                tag = "universal_compose_toast"
                
                // Set very high elevation to ensure it's on top of OR even above highly elevated banners (like 5555dp ones)
                elevation = 6000f * activity.resources.displayMetrics.density

                // Setup ViewTree owners for Compose
                val lifecycleOwner = activity as? androidx.lifecycle.LifecycleOwner
                val savedStateOwner = activity as? androidx.savedstate.SavedStateRegistryOwner
                lifecycleOwner?.let { setViewTreeLifecycleOwner(it) }
                savedStateOwner?.let { setViewTreeSavedStateRegistryOwner(it) }

                setContent {
                    UniversalToastContent(
                        message = message,
                        backgroundColor = backgroundColor,
                        duration = duration,
                        onDismiss = {
                            rootView.removeView(this)
                        }
                    )
                }
            }

            val displayMetrics = activity.resources.displayMetrics
            val screenHeight = displayMetrics.heightPixels

            val params = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM
                // If showInCenter is true, position at 65% height, otherwise default to 180dp above bottom
                bottomMargin = if (showInCenter) {
                    (screenHeight * 0.50).toInt()
                } else {
                    (180f * displayMetrics.density).toInt()
                }
            }


            rootView.addView(composeView, params)
        }
    }

    fun dismissComposeToast(activity: Activity) {
        activity.runOnUiThread {
            val rootView = activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)
            val existingTag = rootView.findViewWithTag<ComposeView>("universal_compose_toast")
            existingTag?.let { rootView.removeView(it) }
        }
    }

    @Composable
    private fun UniversalToastContent(
        message: String,
        backgroundColor: Color,
        duration: Long,
        onDismiss: () -> Unit
    ) {
        var visible by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            visible = true
            delay(duration)
            visible = false
            delay(300) // Animation buffer
            onDismiss()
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
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                PoppinsText(
                    text = message,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    fun showLong(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    fun success(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun error(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun warning(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
