package com.inride.client.presentation.home.helper

import android.Manifest.permission
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.os.Build
import com.inride.client.core.util.AppLogger
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.fcm.GCMIntentService
import com.inride.client.core.fcm.NotificationConstant
import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.core.network.socket.CustomerRequestSocket
import com.inride.client.core.util.Foreground
import org.json.JSONObject

class NotificationHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<NotificationHelper>()

    fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    activity,
                    permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                activity.requestPermissions(arrayOf<String>(permission.POST_NOTIFICATIONS), 100)
            }
        }
    }

    fun broadcastIntent() {
        activity.registerReceiver(activity.mReciever, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
    }

    fun displayNotification(context: Context, title: String?, message: String?, flag: Int = 0, json: org.json.JSONObject? = null) {
        logger.v("displayNotification: MyApplication.appMinimized=${MyApplication.appMinimized}, flag=$flag")

        try {
            val `when` = System.currentTimeMillis()

            val notificationManager = GCMIntentService.getNotificationManager(
                activity,
                NotificationConstant.NOTIF_CHANNEL_DEFAULT
            )

            val notificationIntent: Intent = if ((flag == 600 || flag == 21) && json != null) {
                Intent(activity.mContext, com.inride.client.presentation.activity.ChatActivity::class.java).apply {
                    var engagementId = json.optString("rideId", json.optString("engagement_id"))
                    var customerId = json.optString("receiverId", json.optString("receiver_id"))
                    var senderId = json.optString("senderId", json.optString("sender_id"))
                    var senderName = json.optString("sender_user_name")

                    // UI_FIX: For nested payloads (common in flag 21 socket events), parse the message string to extract metadata
                    if (engagementId.isBlank() && json.has("message")) {
                        try {
                            val rawMsg = json.optString("message")
                            if (rawMsg.trim().startsWith("{")) {
                                val inner = JSONObject(rawMsg)
                                val msgNode = if (inner.has("msg")) inner.optJSONObject("msg") else inner
                                if (msgNode != null) {
                                    engagementId = msgNode.optString("thread", msgNode.optString("engagement_id"))
                                    customerId = msgNode.optString("receiver_id", msgNode.optString("receiverId"))
                                    senderId = msgNode.optString("sender_id", msgNode.optString("senderId"))
                                    senderName = msgNode.optString("sender_user_name", senderName)
                                }
                            }
                        } catch (e: Exception) {}
                    }

                    putExtra("engagementId", engagementId)
                    putExtra("customerID", customerId)
                    putExtra("customerName", senderName)
                    putExtra("DriverID", senderId)
                    // Placeholders to satisfy ChatActivity intent validation
                    putExtra("userImage", "") 
                    putExtra("vehicle_detail", "")
                    
                    android.util.Log.d("CHAT_DEEP_LINK", "Intent created for ChatActivity: engagementId=$engagementId, senderName=$senderName")
                }
            } else if (Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN) != "") {
                Intent(activity.mContext, com.inride.client.presentation.home.HomeActivity::class.java)
            } else {
                Intent(activity.mContext, com.inride.client.presentation.auth.login.ChooseLoginActivity::class.java)
            }
            notificationIntent.flags =
                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            // DRIVER_REQUEST_TIMER: Check app state early to determine notification behavior
            val isBackground = MyApplication.appMinimized || Foreground.get(activity.mContext).isBackground
            val activeActivity = MyApplication.appActivity ?: ""
            val isChatScreen = activeActivity.contains("ChatActivity", ignoreCase = true)

            val intent = if ((flag == 600 || flag == 21) && json != null) {
                if (isBackground) {
                    // For chat notifications in background, create a back stack so back press goes to HomeActivity
                    androidx.core.app.TaskStackBuilder.create(activity.mContext).run {
                        addNextIntentWithParentStack(notificationIntent)
                        getPendingIntent(0, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                    }
                } else {
                    // For foreground chat notifications, just open ChatActivity on top of current task.
                    // This prevents TaskStackBuilder from restarting/resetting HomeActivity, preserving the Arriving state.
                    PendingIntent.getActivity(
                        activity.mContext,
                        0,
                        notificationIntent,
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )
                }
            } else {
                PendingIntent.getActivity(
                    activity.mContext,
                    0,
                    notificationIntent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            }
            val builder =
                NotificationCompat.Builder(activity.mContext, NotificationConstant.NOTIF_CHANNEL_DEFAULT)
            builder.setAutoCancel(true)
            builder.setContentTitle(title)
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
            builder.setContentText(message)
            builder.setTicker(message)
            builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT)
            builder.setWhen(`when`)
            builder.setLargeIcon(BitmapFactory.decodeResource(activity.getResources(), R.mipmap.ic_launcher))
            builder.setSmallIcon(R.mipmap.new_notification_ic)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                builder.setPriority(Notification.COLOR_DEFAULT)
            }
            logger.i("displayNotification: Building notification")
            val notification = builder.build()
 
            // Allow if app is in background OR it's a chat message (600) or notification (21/322) and user is not on the chat screen
            val shouldNotify = isBackground || ((flag == 21 || flag == 322 || flag == 600) && !isChatScreen)

            val forceNotify = (flag == 304) && (MyApplication.appActivity?.javaClass?.simpleName != "HomeActivity")
            if (shouldNotify || forceNotify) {
                if (notificationManager != null) {
                    logger.v("displayNotification: notifying ID 2090 (shouldNotify=$shouldNotify)")
                    notificationManager.notify(2090, notification)
                }
            } else {
                logger.v("displayNotification: skipped — app is in foreground ($activeActivity)")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun handleSocketEvent(data: CustomerRequestSocket) {
        logger.e("HomeSocket message: ${data.message}")
        try {
            val jObj = JSONObject(data.message)
            val flag = jObj.optInt(NotificationConstant.KEY_FLAG, 0)
            
            if (flag == 330) {
                // Incoming WebRTC call via socket (foreground/HomeActivity path).
                // Cancel any stale notification 330 first — if the driver called previously
                // and the customer didn't tap the notification, it stays ongoing. A second
                // call arriving here would start a new IncomingCallActivity but notification
                // 330 would still be pinned, confusing the UX. Cancel it so the state is clean.
                (activity.mContext.getSystemService(android.app.NotificationManager::class.java))
                    ?.cancel(330)

                val engagementId = jObj.optString("engagement_id", "")
                val callId = jObj.optString("call_id", "")
                val callerName = jObj.optString("caller_name", "Driver")
                val callerRole = jObj.optString("caller_role", "driver")
                val callerImage = jObj.optString("caller_image", "")

                val intent = Intent(activity.mContext, com.inride.client.presentation.call.ui.IncomingCallActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra("EXTRA_ENGAGEMENT_ID", engagementId)
                    putExtra("call_id", callId)
                    putExtra("EXTRA_CALLER_NAME", callerName)
                    putExtra("EXTRA_CALLER_ROLE", callerRole)
                    putExtra("EXTRA_CALLER_IMAGE", callerImage)
                    putExtra("EXTRA_IS_INCOMING", true)
                }
                activity.mContext.startActivity(intent)
                return
            }

            if (flag == 21 || flag == 322 || flag == 600 || flag == 304) {
                val title = jObj.optString("title", activity.getResources().getString(R.string.app_name))
                var message1 = jObj.optString("message", "")

                // UI_FIX: Deep-parse nested chat payloads to avoid showing raw JSON to the user
                try {
                    if (message1.trim().startsWith("{")) {
                        val innerObj = JSONObject(message1)
                        val msgObj = if (innerObj.has("msg")) innerObj.optJSONObject("msg") else innerObj
                        if (msgObj != null && msgObj.has("message")) {
                            message1 = msgObj.optString("message")
                        }
                    }
                } catch (e: Exception) {
                    // Fallback to original message if parsing fails
                }

                displayNotification(activity.mContext, title, message1, flag, jObj)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
