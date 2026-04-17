package com.inride.client.core.util

import android.app.Activity
import android.graphics.Color
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.inride.client.BuildConfig
import com.inride.client.core.network.socket.SocketConnectionStatusEvent

class SocketDebugOverlay(private val activity: Activity) {

    private var overlayLayout: LinearLayout? = null
    private var tv5009: TextView? = null
    private var tv5013: TextView? = null

    init {
//        if (BuildConfig.DEBUG) {
//            setupOverlay()
//            refreshInitialStatus()
//        }
    }

    private fun refreshInitialStatus() {
        val application = activity.application as? com.inride.client.core.util.MyApplication
        application?.let {
            val connected5009 = com.inride.client.core.util.MyApplication.mSocketManager5009?.isSocketConnected() ?: false
            val connected5013 = com.inride.client.core.util.MyApplication.mSocketManager5012?.isSocketConnected() ?: false
            
            updateStatus(SocketConnectionStatusEvent(5009, connected5009))
            updateStatus(SocketConnectionStatusEvent(5013, connected5013))
        }
    }


    private fun setupOverlay() {
        val rootView = activity.findViewById<ViewGroup>(android.R.id.content)
        
        overlayLayout = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#80000000"))
            setPadding(16, 16, 16, 16)
        }

     //   tv5009 = createTextView("5009: Unknown")
        tv5013 = createTextView("5013: Unknown")

      //  overlayLayout?.addView(tv5009)
        overlayLayout?.addView(tv5013)

        val params = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            topMargin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 80f, activity.resources.displayMetrics).toInt()
        }

        rootView.addView(overlayLayout, params)
    }

    private fun createTextView(initialText: String): TextView {
        return TextView(activity).apply {
            text = initialText
            setTextColor(Color.WHITE)
            textSize = 12f
        }
    }

    fun updateStatus(event: SocketConnectionStatusEvent) {
        if (!BuildConfig.DEBUG) return
        activity.runOnUiThread {
            //if (event.port == 5009) tv5009 else
            val tv = if (event.port == 5013) tv5013 else null
            tv?.apply {
                if (event.isConnected) {
                    text = "${event.port}: CONNECT"
                    setTextColor(Color.GREEN)
                } else {
                    text = "${event.port}: DISCONNECT"
                    setTextColor(Color.RED)
                }
            }
        }
    }
}
