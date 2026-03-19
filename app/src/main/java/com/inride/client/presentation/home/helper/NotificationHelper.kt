package com.inride.client.presentation.home.helper

import android.Manifest.permission
import android.app.Notification
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.fcm.GCMIntentService
import com.inride.client.core.fcm.NotificationConstant
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.core.network.socket.CustomerRequestSocket
import org.json.JSONObject

class NotificationHelper(private val activity: HomeActivityNew) {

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

    fun displayNotification(context: Context, title: String?, message: String?) {
        Log.v("SHUBHAMmessage111", "Inn" + MyApplication.appMinimized)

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
                notificationIntent = Intent(activity.mContext, ChooseLoginActivityNew::class.java)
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
            Log.i("NTS_NEW", "GCMIntentService : notificationManager :3")
            val notification = builder.build()

            //hideSmallIcon(notification);
            Log.v("SHUBHAMmessage111", "Inn" + MyApplication.appMinimized)
            if (MyApplication.appMinimized) {
                if (notificationManager != null) {
                    Log.v("SHUBHAMmessage111", "20902090")
                    notificationManager.notify(2090, notification)
                }
            } else {
                Log.v("SHUBHAMmessage1110", "Inn" + MyApplication.appActivity)

                if (MyApplication.appActivity == "com.inride.client.presentation.arriving.ArrvingDriverActivityNew") {
                } else {
                    Log.v("SHUBHAMmessage2222", "Inn")
                    if (notificationManager != null) {
                        notificationManager.notify(101, notification)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun handleSocketEvent(data: CustomerRequestSocket) {
        Log.e("DheerajJi-HomeSocket", "" + data.message)
        try {
            val jObj = JSONObject(data.message)
            if (jObj.has(NotificationConstant.KEY_FLAG) && jObj.getInt(NotificationConstant.KEY_FLAG) == 21) {
                val title = jObj.optString("title", activity.getResources().getString(R.string.app_name))
                val message1 = jObj.optString("message", "")
                displayNotification(activity.mContext, title, message1)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
