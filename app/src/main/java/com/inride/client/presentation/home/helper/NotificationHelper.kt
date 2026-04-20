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

    fun displayNotification(context: Context, title: String?, message: String?, flag: Int = 0) {
        logger.v("displayNotification: MyApplication.appMinimized=${MyApplication.appMinimized}, flag=$flag")

        try {
            val `when` = System.currentTimeMillis()

            val notificationManager = GCMIntentService.getNotificationManager(
                activity,
                NotificationConstant.NOTIF_CHANNEL_DEFAULT
            )

            val notificationIntent: Intent?
            if (Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN) != "") {
                notificationIntent = Intent()
            } else {
                notificationIntent = Intent(activity.mContext, ChooseLoginActivity::class.java)
            }
            notificationIntent.flags =
                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            val intent = PendingIntent.getActivity(
                activity.mContext,
                0,
                notificationIntent,
                PendingIntent.FLAG_IMMUTABLE
            )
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

            //hideSmallIcon(notification);
            // Suppress system notification UI if app is in foreground, except for chat when not in Chat screen.
            val isBackground = MyApplication.appMinimized || Foreground.get(activity.mContext).isBackground
            
            val activeActivity = MyApplication.appActivity ?: ""
            val isChatScreen = activeActivity.contains("ChatActivity", ignoreCase = true)
            
            // Allow if app is in background OR it's a chat message and user is not on the chat screen
            val shouldNotify = isBackground || (flag == 21 && !isChatScreen)

            if (shouldNotify) {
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
            if (flag == 21) {
                val title = jObj.optString("title", activity.getResources().getString(R.string.app_name))
                val message1 = jObj.optString("message", "")
                displayNotification(activity.mContext, title, message1, flag)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
