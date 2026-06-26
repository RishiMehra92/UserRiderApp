package com.inride.client.core.fcm

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.text.TextUtils
import android.util.Log
import com.inride.client.core.util.AppLogger
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.R
import com.inride.client.core.util.EncryptionUtils
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.activity.CallActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.PushFlags
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_DEEPINDEX
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_DELIVERY_ID
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_FLAG
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_MESSAGE
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_PLAY_SOUND
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_TAB_INDEX
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_TITLE
import com.inride.client.core.fcm.NotificationConstant.Companion.NOTIF_CHANNEL_DEFAULT
import com.inride.client.core.fcm.NotificationConstant.Companion.NOTIF_CHANNEL_SILENT
import com.inride.client.core.fcm.NotificationConstant.Companion.RATING_NOTIFICATION_ID
import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.notification.NotificationCenterActivity
import com.inride.client.presentation.rating.RatingScreenActivity
import com.inride.client.presentation.startbid.StartBidActivity
import com.inride.client.presentation.wallet.WalletBalanceActivity
import com.inride.client.core.network.retrofit.ApiClient
 import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.presentation.supportchat.SupportChatActivity

import org.greenrobot.eventbus.EventBus
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.inride.client.core.util.Foreground
import com.inride.client.core.network.retrofit.ApiInterface

class GCMIntentService : FirebaseMessagingService(), NotificationConstant {

    private val deliveryId: String? = null

    private fun shouldShowUpdatedFareNotification(context: Context): Boolean {
        android.util.Log.d("UPDATED_FARE_PUSH", "updated_fare_push_received")
        val isAppInForeground = !MyApplication.appMinimized && Foreground.get(this).isForeground
        if (isAppInForeground) {
            android.util.Log.d("UPDATED_FARE_PUSH", "app_is_foreground")
            
            val isHomeActive = MyApplication.appActivity?.javaClass?.simpleName == "HomeActivity"
            if (isHomeActive) {
                val homeActivity = MyApplication.appActivity as? HomeActivity
                if (homeActivity?.fareUpdateDialog?.isShowing == true) {
                    android.util.Log.d("UPDATED_FARE_PUSH", "popup_currently_visible")
                    android.util.Log.d("UPDATED_FARE_PUSH", "notification_suppressed_popup_visible")
                    return false
                }
                
                val currentPanel = homeActivity?.rideStateManager?.currentPanel
                if (currentPanel == com.inride.client.presentation.home.helper.HomeRidePanel.ARRIVING ||
                    currentPanel == com.inride.client.presentation.home.helper.HomeRidePanel.ARRIVED ||
                    currentPanel == com.inride.client.presentation.home.helper.HomeRidePanel.STARTED) {
                    android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_screen_visible")
                    android.util.Log.d("UPDATED_FARE_PUSH", "notification_suppressed_popup_visible")
                    
                    // Show popup directly
                    val pendingFare = Preferences.get(context, "PENDING_FARE_UPDATE_AMOUNT")
                    val pendingCurrency = Preferences.get(context, "PENDING_FARE_UPDATE_CURRENCY").ifEmpty { "SAR" }
                    if (!pendingFare.isNullOrEmpty()) {
                        homeActivity.runOnUiThread {
                            homeActivity.showFareUpdatePremiumDialog(pendingCurrency, pendingFare)
                        }
                    }
                    return false
                }
            } else {
                android.util.Log.d("UPDATED_FARE_PUSH", "chat_screen_visible_popup_queued")
            }
            
            android.util.Log.d("UPDATED_FARE_PUSH", "notification_suppressed_foreground_queue")
            return false
        }
        
        android.util.Log.d("UPDATED_FARE_PUSH", "app_is_background")
        val pendingFare = Preferences.get(context, "PENDING_FARE_UPDATE_AMOUNT")
        if (!pendingFare.isNullOrEmpty()) {
            android.util.Log.d("UPDATED_FARE_PUSH", "pending_popup_already_queued")
        }
        android.util.Log.d("UPDATED_FARE_PUSH", "notification_shown_background")
        return true
    }

    private fun notificationForUpdateFare(context: Context, message: String) {
        clearNotifications(context)
        try {
            val whenTime = System.currentTimeMillis()
            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)

            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
                logger.i("GCMIntentService : notificationManager :1")
                Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivity::class.java).apply { putExtra("RestoreActiveRide", true) }
            } else {
                logger.i("GCMIntentService : notificationManager :2")
                Intent(context, ChooseLoginActivity::class.java)
            }

            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            notificationIntent.putExtra("messageJson", message)
            notificationIntent.putExtra("updateFare", true)
            val intent = PendingIntent.getActivity(
                context, 0, notificationIntent,
                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
            builder.setAutoCancel(true)

            try {
                val jObj = JSONObject(message)
                builder.setStyle(NotificationCompat.BigTextStyle().bigText(jObj.getString("message")))
                builder.setContentText(jObj.getString("message"))
                builder.setTicker(jObj.getString("message"))
            } catch (e: Exception) {
                e.printStackTrace()
                builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
                builder.setContentText(message)
                builder.setTicker(message)
            }

            setPlaySound(builder, 1, false)
            builder.setWhen(whenTime)
            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
            builder.setSmallIcon(R.mipmap.new_notification_ic)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                builder.priority = NotificationCompat.PRIORITY_HIGH
            }
            logger.i("GCMIntentService : notificationManager :3")
            val notification = builder.build()

            if (shouldShowUpdatedFareNotification(context)) {
                notificationManager.notify(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun notificationOfferByDriver(context: Context, message: String, ringType: Int = 0) {
        try {
            val whenTime = System.currentTimeMillis()
            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)

            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
                logger.i("GCMIntentService : notificationManager :1")
                Intent(context, StartBidActivity::class.java)
            } else {
                logger.i("GCMIntentService : notificationManager :2")
                Intent(context, ChooseLoginActivity::class.java)
            }

            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            notificationIntent.putExtra("messageJson", message)
            notificationIntent.putExtra("fromStartBid", true)
            val intent = PendingIntent.getActivity(
                context, 0, notificationIntent,
                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
            builder.setAutoCancel(true)
           // builder.setContentTitle(getString(R.string.app_name))

            try {
                val jObj = JSONObject(message)
                builder.setStyle(NotificationCompat.BigTextStyle().bigText(jObj.getString("message")))
                builder.setContentText(jObj.getString("message"))
                builder.setTicker(jObj.getString("message"))
            } catch (e: Exception) {
                e.printStackTrace()
                builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
                builder.setContentText(message)
                builder.setTicker(message)
            }

            builder.setWhen(whenTime)
            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.drawable.new_notification_ic))
            builder.setSmallIcon(R.drawable.notification_small_ic)
            setPlaySound(builder, 1, ringType > 0)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                builder.priority = NotificationCompat.PRIORITY_HIGH
            }
            logger.i("GCMIntentService : notificationManager :3")
            val notification = builder.build()

            if (MyApplication.appMinimized) {
                notificationManager.notify(2090, notification)
                if (ringType > 0) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        startRing(context, ringType)
                    }, 200)
                }
            } else {
                logger.d("notificationOfferByDriver: skipped — app is in foreground (${MyApplication.appActivity})")
                // Even in foreground, we might want the sound if the Activity doesn't handle it.
                // But for now, we follow the pattern of skipping FCM sound in foreground 
                // and letting the EventBus/Socket handler in the Activity play it.
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun supportChatNotification(
        context: Context,
        title: String,
        message: String,
        playSound: Int,
        _engagement_id: Long,
        mEngagemId: Long
    ) {
        try {
            val whenTime = System.currentTimeMillis()
            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)

            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
                Intent(context, SupportChatActivity::class.java)
            } else {
                Intent(context, ChooseLoginActivity::class.java)
            }
            notificationIntent.putExtra("engagementID", mEngagemId.toString())
            notificationIntent.putExtra("ticket_status", 0)
            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            val intent = PendingIntent.getActivity(
                context, 0, notificationIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
            builder.setAutoCancel(true)
            if (title.isNotEmpty()) builder.setContentTitle(title)
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
            builder.setContentText(message)
            builder.setTicker(message)
            setPlaySound(builder, playSound, false)
            builder.setWhen(whenTime)
            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
            builder.setSmallIcon(R.mipmap.new_notification_ic)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                builder.priority = NotificationCompat.PRIORITY_DEFAULT
            }
            val notification = builder.build()

            if (MyApplication.appMinimized) {
                notificationManager.notify(2090, notification)
            } else {
                logger.d("supportChatNotification: skipped — app is in foreground (${MyApplication.appActivity})")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun displayNotification(context: Context, title: String, message: String, playSound: Int, _flag: Int) {
        try {
            val whenTime = System.currentTimeMillis()
            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)

            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
                Intent(context, com.inride.client.presentation.notification.NotificationCenterActivity::class.java)
            } else {
                Intent(context, ChooseLoginActivity::class.java)
            }
            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            val intent = PendingIntent.getActivity(
                context, 0, notificationIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
            builder.setAutoCancel(true)
            if (title.isNotEmpty()) builder.setContentTitle(title)
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
            builder.setContentText(message)
            builder.setTicker(message)
            setPlaySound(builder, playSound, false)
            builder.setWhen(whenTime)
            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
            builder.setSmallIcon(R.mipmap.new_notification_ic)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                builder.priority = NotificationCompat.PRIORITY_DEFAULT
            }
            val notification = builder.build()
            
            if (MyApplication.appMinimized) {
                notificationManager.notify(2090, notification)
            } else {
                logger.d("displayNotification: skipped system notification (app in foreground)")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun notificationManager(context: Context, title: String, message: String, playSound: Int, flag: Int, ringType: Int = 0) {
        clearNotifications(context)
        try {
            val whenTime = System.currentTimeMillis()
            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)

            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
                when (flag) {
                    PushFlags.RIDE_ACCEPTED.getOrdinal(),
                    PushFlags.DRIVER_ARRIVED.getOrdinal(),
                    PushFlags.RIDE_STARTED.getOrdinal(),
                    PushFlags.ACCEPTED_RIDE_OF_RIDE.getOrdinal() -> Intent(context, HomeActivity::class.java).apply { putExtra("RestoreActiveRide", true) }
                    PushFlags.RIDE_ENDED.getOrdinal() -> Intent(context, RatingScreenActivity::class.java)
                    PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal() -> Intent(context, HomeActivity::class.java).apply {
                        putExtra("RideCancel", "Yes")
                    }
                    PushFlags.REQUESTED_MOENY.getOrdinal() -> Intent(context, com.inride.client.presentation.wallet.PayoutHistoryActivity::class.java)
                    PushFlags.RECEIVED_MOENY.getOrdinal() -> Intent(context, WalletBalanceActivity::class.java)
                    PushFlags.Nitifi.getOrdinal() -> Intent(context, NotificationCenterActivity::class.java)
                    329 -> Intent(context, HomeActivity::class.java)
                    else -> Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivity::class.java)
                }
            } else {
                Intent(context, ChooseLoginActivity::class.java)
            }
            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            notificationIntent.putExtra("notification_flag", flag)
            notificationIntent.putExtra("notification_message", message)
            val intent = PendingIntent.getActivity(
                context, 0, notificationIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
            builder.setAutoCancel(true)
            if (title.isNotEmpty()) builder.setContentTitle(title)
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
            builder.setContentText(message)
            builder.setTicker(message)
            val isManualRinging = (ringType > 0) || (flag == PushFlags.RIDE_ACCEPTED.getOrdinal())
            setPlaySound(builder, playSound, isManualRinging)
            builder.setWhen(whenTime)
            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
            builder.setSmallIcon(R.mipmap.new_notification_ic)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                // Set high priority for critical ride transitions to ensure heads-up notification behavior
                val isHighPriorityFlag = when (flag) {
                    PushFlags.RIDE_ACCEPTED.getOrdinal(),
                    PushFlags.DRIVER_ARRIVED.getOrdinal(),
                    PushFlags.RIDE_STARTED.getOrdinal(),
                    PushFlags.RIDE_ENDED.getOrdinal(),
                    PushFlags.ACCEPTED_RIDE_OF_RIDE.getOrdinal() -> true
                    else -> false
                }
                builder.priority = if (isHighPriorityFlag) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT
            }
            val notification = builder.build()
            val finalNotifId = if (flag == PushFlags.RIDE_ENDED.getOrdinal()) RATING_NOTIFICATION_ID else 2090

            if (MyApplication.appMinimized) {
                notificationManager.notify(finalNotifId, notification)
                if (flag == PushFlags.RIDE_ACCEPTED.getOrdinal()) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        playRideStart(context)
                    }, 200)
                } else if (ringType > 0) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        startRing(context, ringType)
                    }, 200)
                }
            } else {
                logger.d("notificationManager: skipped — app is in foreground (${MyApplication.appActivity})")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setPlaySound(builder: NotificationCompat.Builder, playSound: Int, isManualRinging: Boolean = false) {
        if (isManualRinging) {
            // If we are playing sound manually via MediaPlayer, the system notification must be silent
            builder.setSound(null)
            builder.setDefaults(Notification.DEFAULT_LIGHTS)
            // Use a silent channel for these cases on Android 8+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                builder.setChannelId(NOTIF_CHANNEL_SILENT)
            }
        } else if (playSound == 1) {
            // Standard sound — handled by the high-priority channel sound on Android 8+
            builder.setDefaults(Notification.DEFAULT_ALL)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
            }
        } else {
            builder.setSound(null)
            builder.setDefaults(Notification.DEFAULT_LIGHTS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                builder.setChannelId(NOTIF_CHANNEL_SILENT)
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        try {
            logger.e("onMessageReceived remoteMessage=$remoteMessage")
            val pushPayload = JSONObject().apply {
                put("from", remoteMessage.from ?: "")
                put("messageId", remoteMessage.messageId ?: "")
                put("collapseKey", remoteMessage.collapseKey ?: "")
                put("sentTime", remoteMessage.sentTime)
                put("ttl", remoteMessage.ttl)
                val dataJson = JSONObject()
                remoteMessage.data.forEach { (key, value) ->
                    dataJson.put(key, value)
                }
                put("data", dataJson)
                remoteMessage.notification?.let { notification ->
                    put("notificationTitle", notification.title ?: "")
                    put("notificationBody", notification.body ?: "")
                }
            }
            logger.i("onMessageReceived pushPayloadJson=$pushPayload")
            if (remoteMessage.data.isNotEmpty()) {
                val extras = Bundle()
                for ((key, value) in remoteMessage.data) {
                    extras.putString(key, value)
                }
            }
        } catch (t: Throwable) {
        }

        try {
            val data = remoteMessage.data
            logger.e("onMessageReceived data=$data")

            val isSocketConnected = MyApplication.getInstance().getSocketRequestManager()?.isSocketConnected() == true
            // App is in foreground only if maximized AND Foreground utility says so
            val isAppInForeground = !MyApplication.appMinimized && Foreground.get(this).isForeground

            val messageStr = data[KEY_MESSAGE]
            val jObj = if (!messageStr.isNullOrEmpty()) JSONObject(messageStr) else null
            val flag = jObj?.optInt(NotificationConstant.Companion.KEY_FLAG, 0) ?: 0

            // Exclude critical flags from FCM skip. We want redundancy for transitions like RIDE_ENDED (3).
            // IMPORTANT: Flag 330 (INCOMING_CALL_WEBRTC) and 331 (CALL_MISSED_PUSH) must ALWAYS be
            // processed regardless of socket state. The dedicated call socket only connects AFTER
            // IncomingCallActivity opens — which itself requires the FCM push to trigger it. Skipping
            // the push because the main socket is connected leaves the customer completely unreachable.
            val isCriticalFlag = flag == 3 || flag == 5 || flag == 20 || flag == 134 || flag == 2 ||
                flag == PushFlags.SUPPORT_CHAT_MESSAGE.getOrdinal() || flag == 328 || flag == 304 ||
                flag == PushFlags.INCOMING_CALL_WEBRTC.getOrdinal() ||   // 330 – always handle
                flag == PushFlags.CALL_MISSED_PUSH.getOrdinal()           // 331 – always handle

            if (isAppInForeground && isSocketConnected) {
                // Critical flags (3=RIDE_ENDED, 134=Rating) are handled by the socket/activity UI logic
                // if we are in the foreground. FCM is kept as backup for background.
                if (flag == 3 || flag == 134) {
                    logger.d("onMessageReceived: skipping critical flag $flag in foreground (handled via socket).")
                    return
                }

                if (!isCriticalFlag) {
                    logger.d("onMessageReceived: skipping non-critical FCM processing (handled by socket). Flag=$flag")
                    return
                }
            }

            EventBus.getDefault().post(FCMEvent(data))

            if (!messageStr.isNullOrEmpty() && jObj != null) {
                try {
                    val rawTitle = jObj.optString(KEY_TITLE, "")
                    val title = if (rawTitle.equals("InRide", ignoreCase = true)) "" else rawTitle
                    val _deepindex = jObj.optInt(KEY_DEEPINDEX, -1)
                    val message1 = jObj.optString(KEY_MESSAGE, "")
                    val _tabIndex = jObj.optInt(KEY_TAB_INDEX, 0)
                    val playSound = jObj.optInt(KEY_PLAY_SOUND, 1)

                    when (flag) {
                        PushFlags.OFFER_RECEVIED_BY_DRIVER.getOrdinal() -> {
                            logger.i("OFFER_RECEVIED_BY_DRIVER")
                            logger.i("DRIVER_ARRIVED")
                            notificationOfferByDriver(this, messageStr, 1)
                        }
                        PushFlags.RIDE_ACCEPTED.getOrdinal() -> {
                            val ring = if (jObj.optInt("request_from_cron") == 1) 1 else 0
                            logger.i("RIDE_ACCEPTED")
                            callApiLoginAccessToken(this)
                            notificationManager(this, title, message1, playSound, flag, ring)
                        }
                        PushFlags.FLAG_REQUEST_DIRECTLY.getOrdinal() -> {
                            logger.i("FLAG_REQUEST_DIRECTLY")
                            notificationManager(this, title, message1, playSound, flag, 1)
                            callApiLoginAccessToken(this)
                        }
                        PushFlags.ACCEPTED_RIDE_OF_RIDE.getOrdinal() -> {
                            logger.i("ACCEPTED_RIDE_OF_RIDE")
                            callApiLoginAccessToken(this)
                            notificationManager(this, title, message1, playSound, flag)
                        }
                        PushFlags.UPDATE_FARE_REQUEST.getOrdinal() -> {
                            logger.i("UPDATE_FARE_REQUEST : DRIVER_ARRIVED")
                            try {
                                val jObj = JSONObject(messageStr)
                                val fare = jObj.optString("fare", "")
                                val currency = jObj.optString("currency", "SAR")
                                if (fare.isNotEmpty()) {
                                    Preferences.save(this, "PENDING_FARE_UPDATE_AMOUNT", fare)
                                    Preferences.save(this, "PENDING_FARE_UPDATE_CURRENCY", currency)
                                    android.util.Log.d("UPDATED_FARE_PUSH", "pending_popup_saved")
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                            notificationForUpdateFare(this, messageStr)
                        }
                        PushFlags.DRIVER_ARRIVED.getOrdinal() -> {
                            logger.i("DRIVER_ARRIVED")
                            // Mark arrival time locally to avoid timezone mismatches with server
                            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.ENGLISH)
                            val nowStr = sdf.format(java.util.Date())
                            Preferences.save(this, Preferences.RIDE_ARRIVED_TIME, nowStr)
                            logger.d("DRIVER_ARRIVED: Saved local arrival time for timer: $nowStr")
                            
                            notificationManager(this, title, message1, playSound, flag)
                            callApiLoginAccessToken(this)
                        }
                        PushFlags.RIDE_STARTED.getOrdinal() -> {
                            logger.i("RIDE_STARTED")
                            notificationManager(this, title, message1, playSound, flag)
                            callApiLoginAccessToken(this)
                        }
                        PushFlags.RIDE_ENDED.getOrdinal() -> {
                            logger.i("RIDE_ENDED: " + jObj.opt("total_fare"))
                            Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                            // Clear persisted engagement ID as ride is over
                            MyApplication.mSocketManager5012?.clearEngagement()
                            
                            notificationManager(this, title, message1, playSound, flag)
                            callApiLoginAccessToken(this)
                        }
                        PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal(), PushFlags.CHANGE_STATE.getOrdinal(), 402, 20, 328 -> {
                            val logTag = "CUSTOMER_RIDE_CANCEL_FLOW"
                            val engagementId = jObj.optString("engagement_id", "")
                            val userReallocation = jObj.optInt("user_reallocation", 0)
                            val rebookedAfterCancel = jObj.optInt("rebooked_after_cancel", 0)
                            
                            // Reallocation (Flag 20 / 402) will be handled by HomeActivity's handleDriverCancelledRide
                            // We just let this flow through as a normal cancel so it triggers the EventBus/Notification.
                            val cancelMsg = message1.ifBlank {
                                this.getString(R.string.driver_cancelled_ride)
                            }
                            Preferences.save(this, Preferences.KEY_PENDING_DRIVER_CANCEL, "1")
                            Preferences.save(this, Preferences.KEY_PENDING_DRIVER_CANCEL_MSG, cancelMsg)
                            Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                            if (userReallocation != 1 && rebookedAfterCancel != 1) {
                                Preferences.save(this, Preferences.LAST_SESSION_DATA, "")
                            }
                            if (engagementId.isNotEmpty()) {
                                Preferences.save(this, NotificationConstant.KEY_DRIVER_CANCEL_ENGAGEMENT_ID, engagementId)
                            }

                            if (isAppInForeground) {
                                // App is foreground — HomeActivity's onEvent(FCMEvent) handles the
                                // full UI flow (startReallocation, sound). We must NOT call
                                // isDriverCancelDuplicate here because that shared map would mark
                                // this engagement as "seen" and block HomeActivity's dedup check,
                                // preventing startReallocation from ever being called.
                                // Just show a silent heads-up notification so the user sees it.
                                android.util.Log.d(logTag,
                                    "flag=$flag\nsource=PUSH\napp_state=FOREGROUND\n" +
                                    "engagement_id=$engagementId\n" +
                                    "notification=shown, sound=skipped, dedup=skipped (HomeActivity owns this)"
                                )
                                notificationForDriverCancelledRide(this, cancelMsg, engagementId, flag, playSound = false, isReallocation = (flag == 328 || userReallocation == 1 || rebookedAfterCancel == 1))
                            } else {
                                // Background/killed — GCMIntentService owns sound + notification.
                                val isDuplicate = isDriverCancelDuplicate(engagementId.ifEmpty { "unknown" }, flag)
                                if (isDuplicate) {
                                    android.util.Log.d(logTag,
                                        "flag=$flag\nsource=PUSH\napp_state=BACKGROUND\n" +
                                        "engagement_id=$engagementId\nmessage=$cancelMsg\n" +
                                        "duplicate_ignored=true"
                                    )
                                } else {
                                    notificationForDriverCancelledRide(this, cancelMsg, engagementId, flag, isReallocation = (flag == 328 || userReallocation == 1 || rebookedAfterCancel == 1))
                                }
                            }
                        }
                        PushFlags.WAITING_STARTED.getOrdinal(),
                        PushFlags.WAITING_ENDED.getOrdinal(),
                        329 -> {
                            val msg = jObj.getString("message")
                            notificationManager(this, title, msg, playSound, flag)
                        }
                        PushFlags.Nitifi.getOrdinal() -> {
                            val msg = jObj.getString("message")
                            displayNotification(this, title, msg, playSound, flag)
                        }
                        PushFlags.SUPPORT_CHAT_MESSAGE.getOrdinal() -> {
                            val msg = jObj.getString("message")
                            val engagementId = jObj.getLong("engagement_id")
                            supportChatNotification(this, title, msg, playSound, engagementId, engagementId)
                        }
                        PushFlags.PAYMENT_RECEIVED.getOrdinal() -> {
                            logger.i("PAYMENT_RECEIVED")
                            notificationManager(this, title, message1, playSound, flag)
                        }
                        PushFlags.EMERGENCY_CONTACT_VERIFIED.getOrdinal() -> {
                            logger.i("EMERGENCY_CONTACT_VERIFIED")
                            notificationManager(this, title, message1, playSound, flag)
                        }
                        PushFlags.OTP_VERIFIED_BY_CALL.getOrdinal() -> {
                            logger.i("OTP_VERIFIED_BY_CALL")
                            notificationManagerCustomID(
                                this, title, getString(R.string.your_account_has_been_verified),
                                NOTIFICATION_ID, -1, null, "", playSound, 0, 1, 0, flag
                            )
                        }
                        PushFlags.CHAT_MSG.getOrdinal() -> {
                            logger.i("CHAT_MSG")
                            notificationManagerResumeAction(this, messageStr, false)
                        }
                        PushFlags.INCOMING_CALL.getOrdinal() -> {
                            try {
                                val breakJson = JSONObject(jObj.getString(KEY_MESSAGE))
                                val callerName = breakJson.getString("otherusername")
                                notificationForCall(this, messageStr, callerName)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                        PushFlags.START_OUTGOING.getOrdinal() -> {
                            // SIP removed — outgoing call push no longer handled
                            logger.d("START_OUTGOING push received but SIP is disabled")
                        }
                        PushFlags.INCOMING_CALL_WEBRTC.getOrdinal() -> {
                            // WebRTC incoming call push (flag 330)
                            try {
                                val engagementId = jObj.optString("engagement_id", "")
                                val callerId     = jObj.optString("caller_id", "")
                                val callerName   = jObj.optString("caller_name", "Driver")
                                val callerRole   = jObj.optString("caller_role", "driver")
                                val callerImage  = jObj.optString("caller_image", "")
                                val callId       = jObj.optString("call_id", "")
                                val carModel     = jObj.optString("car_model", "")
                                val carColor     = jObj.optString("car_color", "")
                                val licensePlate = jObj.optString("license_plate", "")
                                logger.d("INCOMING_CALL_WEBRTC eng=$engagementId caller=$callerName callId=$callId")

                                // Glare guard (FCM path): driver and customer called each other simultaneously.
                                // If the customer is already in an active call, launching IncomingCallActivity
                                // would cause two ViewModels to share WebRtcManager simultaneously → crash.
                                // Drop the incoming push; CallSocketManager.handleSocketIncoming() also
                                // rejects via socket if the app is in the foreground.
                                if (com.inride.client.core.util.MyApplication.isCallActive) {
                                    logger.d("INCOMING_CALL_WEBRTC — already in call (glare), dropping incoming eng=$engagementId")
                                    Preferences.save(this, Preferences.KEY_PENDING_INCOMING_CALL, "")
                                } else {
                                    // Persist call data so HomeActivity can restore the call
                                    // screen if the user kills and relaunches the app.
                                    val pendingCallJson = org.json.JSONObject().apply {
                                        put("engagement_id", engagementId)
                                        put("call_id",       callId)
                                        put("caller_name",   callerName)
                                        put("caller_role",   callerRole)
                                        put("caller_image",  callerImage)
                                        put("car_model",     carModel)
                                        put("car_color",     carColor)
                                        put("license_plate", licensePlate)
                                        put("timestamp",     System.currentTimeMillis())
                                    }
                                    Preferences.save(this, Preferences.KEY_PENDING_INCOMING_CALL, pendingCallJson.toString())
                                    launchCallActivityFromPush(this, engagementId, callerId, callerName, callerRole, callerImage, carModel, carColor, licensePlate, callId)
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                        PushFlags.CALL_MISSED_PUSH.getOrdinal() -> {
                            // Missed call notification (flag 331)
                            // Driver hung up before customer answered. Cancel the ongoing
                            // incoming-call notification (330) so it doesn't stay pinned.
                            // If it stays pinned and the driver calls again, notify(330,...)
                            // silently updates it instead of re-triggering the fullscreen intent.
                            try {
                                (getSystemService(android.app.NotificationManager::class.java))
                                    ?.cancel(330)
                                // Clear pending call so HomeActivity doesn't redirect to a stale call
                                Preferences.save(this, Preferences.KEY_PENDING_INCOMING_CALL, "")
                                val callerName = jObj.optString("caller_name", "Driver")
                                val missedMsg  = "$callerName called you"
                                displayNotification(this, title.ifEmpty { "Missed Call" }, missedMsg, playSound, flag)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                        PushFlags.WALLET_BALANCE_UPDATE.getOrdinal() -> {
                            val msg = jObj.getString("message")
                            displayNotification(this, title, msg, playSound, flag)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onNewToken(s: String) {
        super.onNewToken(s)
        Preferences.save(this, Preferences.KEY_DEVICE_TOKEN, s)
    }

    fun refreshDeviceToken() {
        try {
            if (MyApplication.getInstance().isOnline()) {
                val apiInterface = ApiClient.client.create(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN)
                params["device_token"] = Preferences.get(this, Preferences.KEY_DEVICE_TOKEN)
                HomeUtil().putDefaultParams(params)

                val resultCall = apiInterface.refreshDeviceToken(params)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {}
                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                    }
                })
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun callApiLoginAccessToken(mContext: Context) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val params = HashMap<String, String>()
                val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
                val longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
                params["access_token"] = Preferences.get(mContext, Preferences.ACCESS_TOKEN)
                params["device_name"] = MyApplication.getInstance().deviceName()
                params["os_version"] = MyApplication.getInstance().osVersion()
                params["country"] = MyApplication.getInstance().country()
                params["latitude"] = lat
                params["longitude"] = longt
                params["login_type"] = "0"

                HomeUtil().putDefaultParams(params)
                val apiInterface = ApiClient.client.create(ApiInterface::class.java)

                val resultCall = apiInterface.getUserCurrentStatusCallback(params)
                resultCall.enqueue(object : Callback<RideStatusResponse?> {
                    override fun onResponse(call: Call<RideStatusResponse?>, response: Response<RideStatusResponse?>) {
                        val body = response.body() ?: return
                        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == body.flag || body.flag == 402 || body.flag == 328) {
                            val gson = Gson()
                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "")
                            val lastEngagementInfoList = body.lastEngagementInfo
                            
                            val uRealloc = body.userReallocation ?: lastEngagementInfoList?.firstOrNull()?.userReallocation
                            val status = lastEngagementInfoList?.firstOrNull()?.status
                            // Reallocation handled by HomeActivity

                            if (lastEngagementInfoList != null && lastEngagementInfoList.isNotEmpty() && (body.flag == 132 || body.flag == 105)) {
                                val lastEngagementInfo = lastEngagementInfoList[0]
                                val mLastEngagmentData = gson.toJson(lastEngagementInfo)

                                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status ||
                                    EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status ||
                                    EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status ||
                                    EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status
                                ) {
                                    android.util.Log.d("CRITICAL_FLOW", "GCMIntentService: Background Status Sync: Active Ride Found (${lastEngagementInfo.status})")
                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData)
                                } else {
                                    android.util.Log.d("CRITICAL_FLOW", "GCMIntentService: Background Status Sync: No Active Ride")
                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                }
                            } else if (body.flag == 134) {
                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                val lastRide = body.lastRide
                                val mLastRideData = gson.toJson(lastRide)
                                Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)


                                // Clear persisted engagement ID as we are moving to rating
                                MyApplication.mSocketManager5012?.clearEngagement()
                                
                                val intent = Intent(mContext, RatingScreenActivity::class.java)
                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                startActivity(intent)
                            } else {
                                android.util.Log.d("CRITICAL_FLOW", "GCMIntentService: Background Status Sync: Ride finished or other flag")
                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                            }
                        } else if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == body.flag) {
                            if (Preferences.get(mContext, Preferences.ENCRYPTION_URLS).orEmpty().contains("get_current_user_status")) {
                                body.encryptData?.let { encryptData ->
                                    val decryptedData = EncryptionUtils.decrypt(encryptData)
                                    val mDataResponse = Gson().fromJson(decryptedData, RideStatusResponse::class.java)
                                    decryptedDataGetCurrentUserStatus(mDataResponse, mContext)
                                }
                            }
                        } else if (body.flag == 134) {
                            val gson = Gson()
                            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                            val lastRide = body.lastRide
                            val mLastRideData = gson.toJson(lastRide)
                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)

                            val intent = Intent(mContext, RatingScreenActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(intent)
                        } else if (body.flag == 101 || body.flag == 401) {
                            Toast.makeText(mContext, body.error, Toast.LENGTH_SHORT).show()
                            val intent = Intent(mContext, ChooseLoginActivity::class.java)
                            intent.putExtra("no_anim", "yes")
                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            mContext.startActivity(intent)
                        }
                    }

                    override fun onFailure(call: Call<RideStatusResponse?>, t: Throwable) {
                        t.printStackTrace()
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun notificationForCall(context: Context, message: String, callerName: String) {
        try {
            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)
            val notificationIntent = Intent(context, CallActivity::class.java)
            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            notificationIntent.putExtra("messageJson", message)
            notificationIntent.putExtra("updateFare", true)
            val intent = PendingIntent.getActivity(
                context, 0, notificationIntent,
                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val answerIntent = Intent(context, CallActivity::class.java)
            answerIntent.action = ACTION_ANSWER_CALL
            val answerPendingIntent = PendingIntent.getBroadcast(
                context, 0, answerIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val declineIntent = Intent(context, CallActivity::class.java)
            declineIntent.action = ACTION_DECLINE_CALL
            val declinePendingIntent = PendingIntent.getBroadcast(
                context, 1, declineIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
                .setSmallIcon(R.drawable.notification_icon)
                .setContentTitle("$callerName Calling..")
                .setContentText("Incoming call")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setAutoCancel(true)
            setPlaySound(builder, 1, true)
            notificationManager.notify(9001, builder.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Posts an incoming-call heads-up notification for a WebRTC call (FCM flag 330).
     *
     * Design decision — NO automatic Activity launch:
     *   Previously this called startActivity() and setFullScreenIntent(_, true), both of
     *   which open IncomingCallActivity without user interaction. That causes two problems:
     *   (a) On Android 10+ the app can't start activities from background services (killed
     *       state), so startActivity() throws and silently fails.
     *   (b) setFullScreenIntent with isHighPriority=true auto-launches the Activity on locked
     *       screens AND on many OEM ROMs (MIUI/ColorOS/OneUI) even on unlocked screens,
     *       bypassing the notification banner entirely — the user never sees Accept/Decline.
     *
     *   The correct UX:
     *   • App killed / background  → heads-up banner with "Accept" and "Decline" buttons.
     *   • User taps "Accept"       → IncomingCallActivity opens with ACTION_ACCEPT_CALL,
     *                                 calls viewModel.acceptCall() immediately.
     *   • User taps "Decline"      → IncomingCallActivity opens with ACTION_DECLINE_CALL,
     *                                 calls viewModel.rejectCall() + finish() before setContent
     *                                 (no visible UI flash, call rejected silently).
     *   • User taps notification   → IncomingCallActivity opens normally to the call screen.
     *
     * PRIORITY_MAX + CATEGORY_CALL + IMPORTANCE_HIGH channel guarantees heads-up display
     * without needing fullScreenIntent.
     */
    private fun launchCallActivityFromPush(
        context: Context,
        engagementId: String,
        callerId: String,
        callerName: String,
        callerRole: String,
        callerImage: String,
        carModel: String,
        carColor: String,
        licensePlate: String,
        callId: String
    ) {
        val notificationManager = getNotificationManager(context, NOTIF_CHANNEL_DEFAULT)

        // ── Intent builders ─────────────────────────────────────────────────────────

        // Body tap — opens IncomingCallActivity (normal incoming call screen)
        val openIntent = Intent(context, com.inride.client.presentation.call.ui.IncomingCallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("EXTRA_ENGAGEMENT_ID", engagementId)
            putExtra("EXTRA_CALL_ID",       callId)
            putExtra("EXTRA_CALLER_ID",     callerId)
            putExtra("EXTRA_CALLER_NAME",   callerName)
            putExtra("EXTRA_CALLER_ROLE",   callerRole)
            putExtra("EXTRA_CALLER_IMAGE",  callerImage)
            putExtra("EXTRA_CAR_MODEL",     carModel)
            putExtra("EXTRA_CAR_COLOR",     carColor)
            putExtra("EXTRA_LICENSE_PLATE", licensePlate)
            putExtra("EXTRA_IS_INCOMING",   true)
            putExtra("fromNotificationAction", true)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context, 9001, openIntent,
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // "Accept" button — opens IncomingCallActivity and immediately calls acceptCall()
        val acceptIntent = Intent(context, com.inride.client.presentation.call.ui.IncomingCallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            action = "ACTION_ACCEPT_CALL"
            putExtra("EXTRA_ENGAGEMENT_ID", engagementId)
            putExtra("EXTRA_CALL_ID",       callId)
            putExtra("EXTRA_CALLER_ID",     callerId)
            putExtra("EXTRA_CALLER_NAME",   callerName)
            putExtra("EXTRA_CALLER_ROLE",   callerRole)
            putExtra("EXTRA_CALLER_IMAGE",  callerImage)
            putExtra("EXTRA_CAR_MODEL",     carModel)
            putExtra("EXTRA_CAR_COLOR",     carColor)
            putExtra("EXTRA_LICENSE_PLATE", licensePlate)
            putExtra("EXTRA_IS_INCOMING",   true)
            putExtra("fromNotificationAction", true)
        }
        val acceptPendingIntent = PendingIntent.getActivity(
            context, 9002, acceptIntent,
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // "Decline" button — opens IncomingCallActivity with ACTION_DECLINE_CALL.
        // IncomingCallActivity.onCreate() calls viewModel.rejectCall() then finish() before
        // setContent, so no UI is ever drawn — the call is rejected silently.
        val declineIntent = Intent(context, com.inride.client.presentation.call.ui.IncomingCallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            action = "ACTION_DECLINE_CALL"
            putExtra("EXTRA_ENGAGEMENT_ID", engagementId)
            putExtra("EXTRA_CALL_ID",       callId)
            putExtra("EXTRA_CALLER_ID",     callerId)
            putExtra("EXTRA_CALLER_NAME",   callerName)
            putExtra("EXTRA_CALLER_ROLE",   callerRole)
            putExtra("EXTRA_CALLER_IMAGE",  callerImage)
            putExtra("EXTRA_CAR_MODEL",     carModel)
            putExtra("EXTRA_CAR_COLOR",     carColor)
            putExtra("EXTRA_LICENSE_PLATE", licensePlate)
            putExtra("EXTRA_IS_INCOMING",   true)
        }
        val declinePendingIntent = PendingIntent.getActivity(
            context, 9003, declineIntent,
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // ── Foreground Detection ──────────────────────────────────────────────────
        // Use ActivityManager to reliably detect foreground state.
        val isForeground = run {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            val pkgName = context.packageName
            am.runningAppProcesses?.any { proc ->
                proc.processName == pkgName &&
                proc.importance == android.app.ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
            } ?: false
        }

        if (isForeground) {
            // App is in foreground: Launch the IncomingCallActivity directly!
            // Do NOT start the foreground service so we don't show a push notification.
            try {
                context.startActivity(openIntent)
            } catch (e: Exception) {
                android.util.Log.e("CallLog", "startActivity failed: ${e.message}")
            }
        } else {
            // App is in background: Start IncomingCallForegroundService.
            // This guarantees the call rings and the push notification stays pinned in the tray.
            val serviceIntent = Intent(context, com.inride.client.core.network.call.service.IncomingCallForegroundService::class.java).apply {
                action = com.inride.client.core.network.call.service.IncomingCallForegroundService.ACTION_START
                putExtras(openIntent.extras!!)
            }
            androidx.core.content.ContextCompat.startForegroundService(context, serviceIntent)
        }
    }

    private fun decryptedDataGetCurrentUserStatus(mDataResponse: RideStatusResponse, mContext: Context) {
        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == mDataResponse.flag || mDataResponse.flag == 402 || mDataResponse.flag == 328) {
            val gson = Gson()
            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "")
            val lastEngagementInfoList = mDataResponse.lastEngagementInfo
            
            val uRealloc = mDataResponse.userReallocation ?: lastEngagementInfoList?.firstOrNull()?.userReallocation
            val status = lastEngagementInfoList?.firstOrNull()?.status
            // Reallocation handled by HomeActivity

            if (lastEngagementInfoList != null && lastEngagementInfoList.isNotEmpty() && (mDataResponse.flag == 132 || mDataResponse.flag == 105)) {
                val lastEngagementInfo = lastEngagementInfoList[0]
                val mLastEngagmentData = gson.toJson(lastEngagementInfo)

                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status ||
                    EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status ||
                    EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status ||
                    EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status
                ) {
                    android.util.Log.d("CRITICAL_FLOW", "GCMIntentService: Background Decrypt Sync: Active Ride Found (${lastEngagementInfo.status})")
                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData)
                } else {
                    android.util.Log.d("CRITICAL_FLOW", "GCMIntentService: Background Decrypt Sync: No Active Ride")
                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                }
            } else if (mDataResponse.flag == 134) {
                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                val lastRide = mDataResponse.lastRide
                val mLastRideData = gson.toJson(lastRide)
                Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)


                val intent = Intent(mContext, RatingScreenActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            } else {
                android.util.Log.d("CRITICAL_FLOW", "GCMIntentService: Background Decrypt Sync: Ride finished or other flag")
                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
            }
        } else if (mDataResponse.flag == 134) {
            val gson = Gson()
            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
            val lastRide = mDataResponse.lastRide
            val mLastRideData = gson.toJson(lastRide)
            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)

            val intent = Intent(mContext, RatingScreenActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } else if (mDataResponse.flag == 101 || mDataResponse.flag == 401) {
            Toast.makeText(mContext, mDataResponse.error, Toast.LENGTH_SHORT).show()
            val intent = Intent(mContext, ChooseLoginActivity::class.java)
            intent.putExtra("no_anim", "yes")
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            mContext.startActivity(intent)
        }
    }

    private fun notificatioSoundRideAccepte(context: Context, title: String, message: String, playSound: Int, _flag: Int) {
        clearNotifications(context)
        try {
            val whenTime = System.currentTimeMillis()
            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)
            logger.i("notificatioSoundRideAccepte")

            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
                logger.i("GCMIntentService : notificationManager :1")
                Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivity::class.java)
            } else {
                logger.i("GCMIntentService : notificationManager :2")
                Intent(context, ChooseLoginActivity::class.java)
            }
            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            val intent = PendingIntent.getActivity(
                context, 0, notificationIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
            builder.setAutoCancel(true)
            if (title.isNotEmpty()) builder.setContentTitle(title)
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
            builder.setContentText(message)
            builder.setTicker(message)
            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
            setPlaySound(builder, playSound, false)
            builder.setWhen(whenTime)
            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
            builder.setSmallIcon(R.mipmap.new_notification_ic)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                // Set high priority for ride acceptance notification
                builder.priority = NotificationCompat.PRIORITY_HIGH
            }
            logger.i("GCMIntentService : notificationManager :3")
            val notification = builder.build()

            if (MyApplication.appMinimized) {
                notificationManager.notify(2090, notification)
            } else {
                logger.d("notificatioSoundRideAccepte: skipped — app is in foreground (${MyApplication.appActivity})")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun notificationManagerCustomID(
        context: Context, title: String, message: String, notificationId: Int, deepindex: Int,
        bitmap: Bitmap?, url: String, playSound: Int, showDialog: Int, showPush: Int, tabIndex: Int, flag: Int,
        _orderId: Int = 0, productType: Int = 1, _campaignId: Int = 0, postId: Int = -1, postNotificationId: Int = -1
    ) {
        try {
            if (TextUtils.isEmpty(message)) return

            val whenTime = System.currentTimeMillis()
            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)

            val notificationIntent = Intent()
            notificationIntent.action = Intent.ACTION_VIEW
            if ("" == url) {
                notificationIntent.setClass(context, com.inride.client.presentation.auth.splash.SplashScreenActivity::class.java)
                val finalDeepIndex = if (showDialog == 1) -1 else deepindex
                notificationIntent.data = Uri.parse("jungooautos://app?deepindex=$finalDeepIndex")
                notificationIntent.putExtra(NotificationConstant.KEY_PUSH_CLICKED, "1")
                notificationIntent.putExtra(NotificationConstant.KEY_TAB_INDEX, tabIndex)
                notificationIntent.putExtra(NotificationConstant.KEY_PRODUCT_TYPE, productType)
                notificationIntent.putExtra(NotificationConstant.KEY_POST_ID, postId)
                notificationIntent.putExtra(NotificationConstant.KEY_POST_NOTIFICATION_ID, postNotificationId)
                if (!deliveryId.isNullOrEmpty()) {
                    notificationIntent.putExtra(KEY_DELIVERY_ID, deliveryId)
                }
            } else {
                notificationIntent.data = Uri.parse(url)
            }

            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            val intent = PendingIntent.getActivity(
                context, 0, notificationIntent,
                PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
            builder.setAutoCancel(true)
            if (title.isNotEmpty()) builder.setContentTitle(title)

            if (bitmap == null) {
                builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
            } else {
                builder.setStyle(
                    NotificationCompat.BigPictureStyle().bigPicture(bitmap)
                        .setBigContentTitle(title).setSummaryText(message)
                )
            }

            builder.setContentText(message)
            builder.setTicker(message)
            setPlaySound(builder, playSound, false)
            builder.setWhen(whenTime)
            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
            builder.setSmallIcon(R.mipmap.new_notification_ic)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                builder.priority = NotificationCompat.PRIORITY_HIGH
            }

            if (!(showDialog == 1 && showPush == 0)) {
                if (MyApplication.appMinimized) {
                    val notification = builder.build()
                    notificationManager.notify(notificationId, notification)
                } else {
                    logger.d("notificationManagerCustomID: skipped — app is in foreground")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }



    companion object {
        const val NOTIFICATION_ID = 1
        const val PROMOTION_NOTIFICATION_ID = 1212
        var mediaPlayer: MediaPlayer? = null
        val NOTIFICATION_BIG_ICON = R.drawable.ic_launcher
        val NOTIFICATON_SMALL_ICON = R.mipmap.ic_launcher
        private val logger = AppLogger.create<GCMIntentService>()
        private const val WAKELOCK_TIMEOUT = 5000L

        const val ACTION_ANSWER_CALL = "com.inride.client.ACTION_ANSWER_CALL"
        const val ACTION_DECLINE_CALL = "com.inride.client.ACTION_DECLINE_CALL"

        // ─── Deduplication guard for driver-cancel events ─────────────────────
        private const val DRIVER_CANCEL_DEDUP_WINDOW_MS = 12_000L // 12 seconds
        private val driverCancelDedupeMap = mutableMapOf<String, Long>()

        // ─── Deduplication guard for ride-accept sound ────────────────────────
        // Prevents double-play when multiple code paths (socket + API, background + foreground)
        // both try to play the accept sound for the same event within 5 seconds.
        private var lastRideStartSoundMs: Long = 0L
        private const val RIDE_START_SOUND_DEDUP_WINDOW_MS = 5_000L

        @JvmStatic
        @Synchronized
        fun isDriverCancelDuplicate(engagementId: String, flag: Int): Boolean {
            val key = "${engagementId}_${flag}"
            val last = driverCancelDedupeMap[key] ?: 0L
            val now = System.currentTimeMillis()
            return if (now - last < DRIVER_CANCEL_DEDUP_WINDOW_MS) {
                true
            } else {
                driverCancelDedupeMap[key] = now
                false
            }
        }

        @JvmStatic
        fun notificationForDriverCancelledRide(context: Context, message: String, engagementId: String, flag: Int = 0, playSound: Boolean = true, isReallocation: Boolean = false) {
            try {
                if (message.contains("Looking for driver", ignoreCase = true)) {
                                        return
                }
                if (playSound) playDriverCancelSound(context)
                val notifManager = getNotificationManager(context, NotificationConstant.NOTIF_CHANNEL_RIDE_CANCELLED)
                val whenTime = System.currentTimeMillis()

                val isAppForeground = !MyApplication.appMinimized

                val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN).isNotEmpty()) {
                    Intent(context, HomeActivity::class.java).apply {
                        putExtra("RideCancel", "Yes")
                        putExtra("RideCancelSource", "DRIVER_CANCEL_PUSH")
                        putExtra("driver_cancel_message", message)
                        putExtra("driver_cancel_engagement_id", engagementId)
                        putExtra("is_reallocation_push", isReallocation)
                    }
                } else {
                    Intent(context, ChooseLoginActivity::class.java)
                }
                notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP

                val pendingIntent = PendingIntent.getActivity(
                    context,
                    NotificationConstant.DRIVER_CANCEL_NOTIFICATION_ID,
                    notificationIntent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_CANCEL_CURRENT
                )

                val cancelSoundUri = Uri.parse(
                    "android.resource://${context.packageName}/${R.raw.cancel_ride}"
                )

                val builder = NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_RIDE_CANCELLED)
                    .setAutoCancel(true)
                    .setContentTitle(context.getString(R.string.driver_cancelled_ride_notification_title))
                    .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                    .setContentText(message)
                    .setTicker(message)
                    .setWhen(whenTime)
                    .setLargeIcon(BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher))
                    .setSmallIcon(R.mipmap.new_notification_ic)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)

                // If app is foreground and flag is 328, clicking the heads-up notification should be a no-op 
                // to prevent restarting HomeActivity while the ripple is playing.
                if (flag == 328 && isAppForeground) {
                    val dummyIntent = Intent()
                    val dummyPendingIntent = PendingIntent.getBroadcast(
                        context, 
                        NotificationConstant.DRIVER_CANCEL_NOTIFICATION_ID, 
                        dummyIntent, 
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )
                    builder.setContentIntent(dummyPendingIntent)
                } else {
                    builder.setContentIntent(pendingIntent)
                }

                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                    builder.setSound(cancelSoundUri)
                    builder.setDefaults(Notification.DEFAULT_VIBRATE or Notification.DEFAULT_LIGHTS)
                }

                val notification = builder.build()
                notifManager.notify(NotificationConstant.DRIVER_CANCEL_NOTIFICATION_ID, notification)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        @JvmStatic
        @Synchronized
        fun playDriverCancelSound(context: Context) {

            Log.e(
                "DriverCancelSound",
                "playDriverCancelSound called at ${System.currentTimeMillis()}"
            )

            if (mediaPlayer?.isPlaying == true) {
                Log.e("DriverCancelSound", "Already playing, skipping")
                return
            }

            try {
                stopRing()

                mediaPlayer = MediaPlayer.create(context, R.raw.cancel_ride)
                mediaPlayer?.isLooping = false

                mediaPlayer?.setOnCompletionListener {
                    try {
                        it.release()
                        mediaPlayer = null
                    } catch (_: Exception) {
                    }
                }

                mediaPlayer?.start()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        @JvmStatic
        fun startRing(context: Context, ringType: Int) {
            val now = System.currentTimeMillis()
            val diff = now - MyApplication.lastNotificationSoundTime
            if (diff < 1000) {
                logger.d("startRing: skipped (cooldown active, diff=${diff}ms)")
                return
            }
            MyApplication.lastNotificationSoundTime = now
            try {
                logger.d("startRing: starting sound (type=$ringType)...")
                stopRing()
                val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                am.setStreamVolume(AudioManager.STREAM_NOTIFICATION, am.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION), 0)

                mediaPlayer = RingtoneTypes.getMediaPlayerFromRingtone(context, ringType, true)
                mediaPlayer?.isLooping = false
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    val attrs = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setLegacyStreamType(AudioManager.STREAM_NOTIFICATION)
                        .build()
                    mediaPlayer?.setAudioAttributes(attrs)
                } else {
                    @Suppress("DEPRECATION")
                    mediaPlayer?.setAudioStreamType(AudioManager.STREAM_NOTIFICATION)
                }

                mediaPlayer?.setOnCompletionListener { _mp ->
                    try {
                        logger.d("startRing: sound playback completed")
                        _mp.stop()
                        _mp.reset()
                        _mp.release()
                        if (mediaPlayer == _mp) mediaPlayer = null
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                mediaPlayer?.start()
                logger.d("startRing: mediaPlayer.start() called on STREAM_NOTIFICATION")
            } catch (e: Exception) {
                logger.e("startRing error: ${e.message}")
                e.printStackTrace()
            }
        }

        @JvmStatic
        @Synchronized
        fun stopRing() {
            try {
                if (mediaPlayer != null && mediaPlayer!!.isPlaying) {
                    mediaPlayer?.stop()
                    mediaPlayer?.reset()
                    mediaPlayer?.release()
                    mediaPlayer = null
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        @JvmStatic
        fun playRideStart(context: Context) {
            // Deduplicate: socket handler, API polling, and FCM can all trigger this
            // within milliseconds of each other for the same event. Skip if already
            // played within the last 5 seconds.
            val now = System.currentTimeMillis()
            if (now - lastRideStartSoundMs < RIDE_START_SOUND_DEDUP_WINDOW_MS) {
                logger.d("playRideStart: skipped — already played ${now - lastRideStartSoundMs}ms ago")
                return
            }
            lastRideStartSoundMs = now

            try {
                stopRing()
                val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                am.setStreamVolume(AudioManager.STREAM_NOTIFICATION, am.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION), 0)

                mediaPlayer = MediaPlayer.create(context, R.raw.ride_start)
                mediaPlayer?.isLooping = false
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    val attrs = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setLegacyStreamType(AudioManager.STREAM_NOTIFICATION)
                        .build()
                    mediaPlayer?.setAudioAttributes(attrs)
                } else {
                    @Suppress("DEPRECATION")
                    mediaPlayer?.setAudioStreamType(AudioManager.STREAM_NOTIFICATION)
                }

                mediaPlayer?.setOnCompletionListener { _mp ->
                    try {
                        logger.d("playRideStart: sound playback completed")
                        _mp.stop()
                        _mp.reset()
                        _mp.release()
                        if (mediaPlayer == _mp) mediaPlayer = null
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                mediaPlayer?.start()
                logger.d("playRideStart: mediaPlayer.start() called on STREAM_NOTIFICATION")
            } catch (e: Exception) {
                logger.e("playRideStart error: ${e.message}")
                e.printStackTrace()
            }
        }


        @JvmStatic
        @SuppressLint("InvalidWakeLockTag")
        fun notificationManagerResumeAction(context: Context, message: String, ring: Boolean) {
            try {
                val whenTime = System.currentTimeMillis()
                val notificationManager = getNotificationManager(context, NOTIF_CHANNEL_DEFAULT)
                val jObj = JSONObject(message)
                val rawTitle = jObj.optString(KEY_TITLE, "")
                val title = if (rawTitle.equals("InRide", ignoreCase = true)) "" else rawTitle
                val titleMessage = jObj.optString(KEY_MESSAGE, "")
                val flag = jObj.optInt(KEY_FLAG, 0)

                val notificationIntent: Intent
                if (flag == 600 || flag == 21) {
                    // Chat Notification: Open ChatActivity directly
                    notificationIntent = Intent(context, com.inride.client.presentation.activity.ChatActivity::class.java)
                    notificationIntent.putExtra("engagementId", jObj.optString("rideId", jObj.optString("engagement_id", "")))
                    notificationIntent.putExtra("DriverID", jObj.optString("senderId", ""))
                    notificationIntent.putExtra("customerID", jObj.optString("receiverId", ""))
                    notificationIntent.putExtra("customerName", jObj.optString("sender_user_name", ""))
                    notificationIntent.putExtra("fromNotification", true)
                } else {
                    notificationIntent = Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivity::class.java)
                    notificationIntent.putExtra("messageJson", message)
                }
                
                notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
                } else {
                    PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT)
                }

                val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
                builder.setAutoCancel(true)
                if (title.isNotEmpty()) builder.setContentTitle(title)
                builder.setStyle(NotificationCompat.BigTextStyle().bigText(titleMessage))
                builder.setContentText(titleMessage)
                builder.priority = NotificationCompat.PRIORITY_LOW
                builder.setChannelId(NOTIF_CHANNEL_SILENT)

                if (ring) {
                    builder.setLights(Color.GREEN, 500, 500)
                }

                builder.setWhen(whenTime)
                builder.setLargeIcon(BitmapFactory.decodeResource(context.resources, NOTIFICATION_BIG_ICON))

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    builder.setSmallIcon(NOTIFICATON_SMALL_ICON)
                    builder.color = ContextCompat.getColor(context, R.color.dark_blue)
                } else {
                    builder.setSmallIcon(NOTIFICATON_SMALL_ICON)
                }
                builder.setContentIntent(intent)

                val notification = builder.build()
                
                if (MyApplication.appMinimized) {
                    notificationManager.notify(2090, notification)
                } else {
                    logger.d("notificationManagerResumeAction: skipped system notification (app in foreground)")
                }

                @Suppress("DEPRECATION")
                val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
                @Suppress("DEPRECATION")
                val wl = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "TAG")
                wl.acquire(WAKELOCK_TIMEOUT)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        @JvmStatic
        fun notificationForAcceptedRide(context: Context, title: String?, message: String?) {
            try {
                val whenTime = System.currentTimeMillis()
                val notificationManager = getNotificationManager(context, NOTIF_CHANNEL_DEFAULT)
                val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
                builder.setAutoCancel(true)
                if (!title.isNullOrEmpty() && !title.equals("InRide", ignoreCase = true)) builder.setContentTitle(title)

                try {
                    builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
                    builder.setContentText(message)
                    builder.setTicker(message)
                } catch (e: Exception) {
                    e.printStackTrace()
                    builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
                    builder.setContentText(message)
                    builder.setTicker(message)
                }

                // Suppress default system notification sound for manual ringing
                builder.setSound(null)
                builder.setDefaults(NotificationCompat.DEFAULT_LIGHTS)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    builder.setChannelId(NOTIF_CHANNEL_SILENT)
                }

                val notificationIntent = Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivity::class.java)
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
                } else {
                    PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT)
                }

                builder.setWhen(whenTime)
                builder.setLargeIcon(BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher))
                builder.setSmallIcon(R.mipmap.new_notification_ic)
                if (Build.VERSION.SDK_INT >= 16) {
                    builder.priority = NotificationCompat.PRIORITY_HIGH
                }
                builder.setContentIntent(intent)
                logger.i("GCMIntentService : notificationManager :3")
                val notification = builder.build()

                // Only show notification when app is in background.
                // In foreground, the EventBus/socket handler shows the in-app dialog.
                if (MyApplication.appMinimized) {
                    notificationManager.notify(202, notification)
                    Handler(Looper.getMainLooper()).postDelayed({
                        playRideStart(context)
                    }, 200)
                } else {
                    logger.d("notificationForAcceptedRide: skipped — app is in foreground (${MyApplication.appActivity})")
                }

            } catch (e: Exception) {
                logger.e("cachyyy fdsf")
                e.printStackTrace()
            }
        }

        @JvmStatic
        fun getNotificationManager(context: Context, channel: String): NotificationManager {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Ensure channels are created correctly
                createChannels(context, notificationManager)
            }
            return notificationManager
        }

        private fun createChannels(context: Context, manager: NotificationManager) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // 1. High Priority Alert Channel (Audible)
                val defaultChannel = NotificationChannel(
                    NOTIF_CHANNEL_DEFAULT,
                    context.getString(R.string.notification_channel_default),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.notification_channel_description_default)
                    val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    val audioAttributes = AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build()
                    setSound(soundUri, audioAttributes)
                    enableVibration(true)
                    enableLights(true)
                    lightColor = Color.GREEN
                }
                manager.createNotificationChannel(defaultChannel)

                // 2. Silent/Manual Ringing Channel
                val silentChannel = NotificationChannel(
                    NOTIF_CHANNEL_SILENT,
                    "InRide Updates", // Visible name for internal/silent updates
                    NotificationManager.IMPORTANCE_HIGH // High importance to ensure heads-up, but NO system sound
                ).apply {
                    description = "Silent updates for active ride sessions"
                    setSound(null, null)
                    enableVibration(false)
                    enableLights(true)
                    lightColor = Color.GREEN
                }
                manager.createNotificationChannel(silentChannel)

                // 3. Driver Cancelled Ride Channel (Silent, we play sound manually via MediaPlayer)
                val cancelChannel = NotificationChannel(
                    NotificationConstant.NOTIF_CHANNEL_RIDE_CANCELLED,
                    "Ride Cancellations",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifications for ride cancellations by drivers"
                    setSound(null, null)
                    enableVibration(true)
                    enableLights(true)
                    lightColor = Color.RED
                }
                manager.createNotificationChannel(cancelChannel)
            }
        }

        @JvmStatic
        fun clearNotifications(context: Context) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancelAll()
        }

        @JvmStatic
        fun clearNotification(context: Context, notifId: Int) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(notifId)
        }
    }
}
