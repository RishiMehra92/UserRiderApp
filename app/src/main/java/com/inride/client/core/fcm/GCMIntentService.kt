//package com.inride.client.core.fcm
//
//import android.annotation.SuppressLint
//import android.app.*
//import android.content.Context
//import android.content.Intent
//import android.graphics.Bitmap
//import android.graphics.BitmapFactory
//import android.graphics.Color
//import android.media.AudioManager
//import android.media.MediaPlayer
//import android.net.Uri
//import android.os.Build
//import android.os.Bundle
//import android.os.Handler
//import android.os.Looper
//import android.os.PowerManager
//import android.text.TextUtils
//import android.util.Log
//import android.widget.Toast
//import androidx.core.app.NotificationCompat
//import androidx.core.content.ContextCompat
//import androidx.localbroadcastmanager.content.LocalBroadcastManager
//import com.google.firebase.messaging.FirebaseMessagingService
//import com.google.firebase.messaging.RemoteMessage
//import com.google.gson.Gson
//import com.google.gson.JsonObject
//import com.inride.client.core.util.HomeUtil
//import com.inride.client.domain.models.EngagementStatus
//import com.inride.client.domain.models.RideResponse.LastEngagementInfo
//import com.inride.client.domain.models.RideResponse.LastRide
//import com.inride.client.domain.models.RideResponse.RideStatusResponse
//import com.inride.client.R
//import com.inride.client.core.util.EncryptionUtils
//import com.inride.client.core.util.MyApplication
//import com.inride.client.presentation.wallet.PayoutHistoryActivityNew
// import com.inride.client.presentation.activity.CallActivity
//import com.inride.client.core.base.BaseActivity
//import com.inride.client.core.common.Preferences
//import com.inride.client.core.common.PushFlags
//import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_DEEPINDEX
//import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_DELIVERY_ID
//import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_ERROR
//import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_ETA
//import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_FLAG
//import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_MESSAGE
//import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_NOTIFICATION_ID
//import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_PHONE_NO
//import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_PLAY_SOUND
//import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_TAB_INDEX
//import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_TITLE
//import com.inride.client.core.fcm.NotificationConstant.Companion.NOTIF_CHANNEL_DEFAULT
//import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
//import com.inride.client.presentation.home.HomeActivityNew
//import com.inride.client.presentation.notification.NotificationCenterActivityNew
//import com.inride.client.presentation.rating.RatingScreenActivityNew
//import com.inride.client.presentation.startbid.StartBidActivityNew
//import com.inride.client.presentation.wallet.WalletBalanceActivityNew
//import com.inride.client.core.network.retrofit.ApiClient
//import com.inride.client.core.network.retrofit.ApiInterface
//import com.inride.client.core.network.retrofit.ApiResponseFlags
//import com.inride.client.presentation.arriving.ArrvingDriverActivityNew
//import com.inride.client.presentation.supportchat.SupportChatActivityNew
//import com.sip.app.EventManager
//import org.greenrobot.eventbus.EventBus
//import org.greenrobot.eventbus.NoSubscriberEvent
//import org.greenrobot.eventbus.Subscribe
//import org.json.JSONObject
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class GCMIntentService : FirebaseMessagingService(), NotificationConstant {
//
//    private val deliveryId: String? = null
//
//    override fun onCreate() {
//        super.onCreate()
//        EventBus.getDefault().register(this)
//    }
//
//    @Subscribe
//    fun onMessageEvent(_deadEvent: NoSubscriberEvent?) {
//        // We're all done here
//    }
//
//    private fun notificationForUpdateFare(context: Context, message: String) {
//        clearNotifications(context)
//        try {
//            val whenTime = System.currentTimeMillis()
//            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)
//
//            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
//                Log.i("NTS_NEW", "GCMIntentService : notificationManager :1")
//                Intent(context, ArrvingDriverActivityNew::class.java)
//            } else {
//                Log.i("NTS_NEW", "GCMIntentService : notificationManager :2")
//                Intent(context, ChooseLoginActivityNew::class.java)
//            }
//
//            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
//            notificationIntent.putExtra("messageJson", message)
//            notificationIntent.putExtra("updateFare", true)
//            val intent = PendingIntent.getActivity(
//                context, 0, notificationIntent,
//                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
//            )
//
//            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
//            builder.setAutoCancel(true)
//           // builder.setContentTitle(getString(R.string.app_name))
//
//            try {
//                val jObj = JSONObject(message)
//                builder.setStyle(NotificationCompat.BigTextStyle().bigText(jObj.getString("message")))
//                builder.setContentText(jObj.getString("message"))
//                builder.setTicker(jObj.getString("message"))
//            } catch (e: Exception) {
//                e.printStackTrace()
//                builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
//                builder.setContentText(message)
//                builder.setTicker(message)
//            }
//
//            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
//            builder.setWhen(whenTime)
//            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
//            builder.setSmallIcon(R.mipmap.new_notification_ic)
//            builder.setContentIntent(intent)
//            if (Build.VERSION.SDK_INT >= 16) {
//                builder.priority = NotificationCompat.PRIORITY_HIGH
//            }
//            Log.i("NTS_NEW", "GCMIntentService : notificationManager :3")
//            val notification = builder.build()
//
//            // Only show notification when app is in background
//            if (MyApplication.appMinimized) {
//                notificationManager.notify(NOTIFICATION_ID, notification)
//            } else {
//                Log.d("GCMIntentService", "notificationForUpdateFare: skipped — app is in foreground (${MyApplication.appActivity})")
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    private fun notificationOfferByDriver(context: Context, message: String) {
//        try {
//            val whenTime = System.currentTimeMillis()
//            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)
//
//            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
//                Log.i("NTS_NEW", "GCMIntentService : notificationManager :1")
//                Intent(context, StartBidActivityNew::class.java)
//            } else {
//                Log.i("NTS_NEW", "GCMIntentService : notificationManager :2")
//                Intent(context, ChooseLoginActivityNew::class.java)
//            }
//
//            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
//            notificationIntent.putExtra("messageJson", message)
//            notificationIntent.putExtra("fromStartBid", true)
//            val intent = PendingIntent.getActivity(
//                context, 0, notificationIntent,
//                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
//            )
//
//            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
//            builder.setAutoCancel(true)
//           // builder.setContentTitle(getString(R.string.app_name))
//
//            try {
//                val jObj = JSONObject(message)
//                builder.setStyle(NotificationCompat.BigTextStyle().bigText(jObj.getString("message")))
//                builder.setContentText(jObj.getString("message"))
//                builder.setTicker(jObj.getString("message"))
//            } catch (e: Exception) {
//                e.printStackTrace()
//                builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
//                builder.setContentText(message)
//                builder.setTicker(message)
//            }
//
//            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
//            builder.setWhen(whenTime)
//            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.drawable.new_notification_ic))
//            builder.setSmallIcon(R.drawable.notification_small_ic)
//            builder.setContentIntent(intent)
//            if (Build.VERSION.SDK_INT >= 16) {
//                builder.priority = NotificationCompat.PRIORITY_HIGH
//            }
//            Log.i("NTS_NEW", "GCMIntentService : notificationManager :3")
//            val notification = builder.build()
//
//            if (MyApplication.appMinimized) {
//                notificationManager.notify(2090, notification)
//            } else {
//                // Don't show notification when user is already on the bid screen (foreground)
//                if (MyApplication.appActivity != "com.inride.client.presentation.startbid.StartBidActivityNew") {
//                    notificationManager.notify(NOTIFICATION_ID, notification)
//                }
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    private fun supportChatNotification(
//        context: Context,
//        title: String,
//        message: String,
//        playSound: Int,
//        _engagement_id: Long,
//        mEngagemId: Long
//    ) {
//        try {
//            val whenTime = System.currentTimeMillis()
//            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)
//
//            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
//                Intent(context, SupportChatActivityNew::class.java)
//            } else {
//                Intent(context, ChooseLoginActivityNew::class.java)
//            }
//            notificationIntent.putExtra("engagementID", mEngagemId.toString())
//            notificationIntent.putExtra("ticket_status", 0)
//            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
//            val intent = PendingIntent.getActivity(
//                context, 0, notificationIntent,
//                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
//            )
//
//            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
//            builder.setAutoCancel(true)
//            if (title.isNotEmpty()) builder.setContentTitle(title)
//            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
//            builder.setContentText(message)
//            builder.setTicker(message)
//            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
//            setPlaySound(builder, playSound)
//            builder.setWhen(whenTime)
//            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
//            builder.setSmallIcon(R.mipmap.new_notification_ic)
//            builder.setContentIntent(intent)
//            if (Build.VERSION.SDK_INT >= 16) {
//                builder.priority = NotificationCompat.PRIORITY_DEFAULT
//            }
//            val notification = builder.build()
//
//            if (MyApplication.appMinimized) {
//                notificationManager.notify(2090, notification)
//            } else {
//                val currentActivity = MyApplication.appActivity
//                // Don't show notification when user is already on the relevant screen
//                if (currentActivity != "com.inride.client.presentation.arriving.ArrvingDriverActivityNew" &&
//                    currentActivity != "com.inride.client.presentation.startbid.StartBidActivityNew") {
//                    notificationManager.notify(NOTIFICATION_ID, notification)
//                }
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    private fun displayNotification(context: Context, title: String, message: String, playSound: Int, _flag: Int) {
//        try {
//            val whenTime = System.currentTimeMillis()
//            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)
//
//            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
//                Intent(context, com.inride.client.presentation.notification.NotificationCenterActivityNew::class.java)
//            } else {
//                Intent(context, ChooseLoginActivityNew::class.java)
//            }
//            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
//            val intent = PendingIntent.getActivity(
//                context, 0, notificationIntent,
//                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
//            )
//
//            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
//            builder.setAutoCancel(true)
//            if (title.isNotEmpty()) builder.setContentTitle(title)
//            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
//            builder.setContentText(message)
//            builder.setTicker(message)
//            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
//            setPlaySound(builder, playSound)
//            builder.setWhen(whenTime)
//            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
//            builder.setSmallIcon(R.mipmap.new_notification_ic)
//            builder.setContentIntent(intent)
//            if (Build.VERSION.SDK_INT >= 16) {
//                builder.priority = NotificationCompat.PRIORITY_DEFAULT
//            }
//            val notification = builder.build()
//
//            if (MyApplication.appMinimized) {
//                notificationManager.notify(2090, notification)
//            } else {
//                val currentActivity = MyApplication.appActivity
//                // Don't show notification when user is already on the relevant screen
//                if (currentActivity != "com.inride.client.presentation.arriving.ArrvingDriverActivityNew" &&
//                    currentActivity != "com.inride.client.presentation.startbid.StartBidActivityNew") {
//                    notificationManager.notify(NOTIFICATION_ID, notification)
//                }
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    private fun notificationManager(context: Context, title: String, message: String, playSound: Int, flag: Int) {
//        clearNotifications(context)
//        try {
//            val whenTime = System.currentTimeMillis()
//            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)
//
//            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
//                when (flag) {
//                    PushFlags.RIDE_ACCEPTED.getOrdinal(),
//                    PushFlags.DRIVER_ARRIVED.getOrdinal(),
//                    PushFlags.RIDE_STARTED.getOrdinal(),
//                    PushFlags.RIDE_ENDED.getOrdinal(),
//                    PushFlags.ACCEPTED_RIDE_OF_RIDE.getOrdinal() -> Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
//                    PushFlags.REQUESTED_MOENY.getOrdinal() -> Intent(context, com.inride.client.presentation.wallet.PayoutHistoryActivityNew::class.java)
//                    PushFlags.RECEIVED_MOENY.getOrdinal() -> Intent(context, WalletBalanceActivityNew::class.java)
//                    PushFlags.Nitifi.getOrdinal() -> Intent(context, NotificationCenterActivityNew::class.java)
//                    else -> Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
//                }
//            } else {
//                Intent(context, ChooseLoginActivityNew::class.java)
//            }
//            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
//            val intent = PendingIntent.getActivity(
//                context, 0, notificationIntent,
//                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
//            )
//
//            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
//            builder.setAutoCancel(true)
//            if (title.isNotEmpty()) builder.setContentTitle(title)
//            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
//            builder.setContentText(message)
//            builder.setTicker(message)
//            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
//            setPlaySound(builder, playSound)
//            builder.setWhen(whenTime)
//            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
//            builder.setSmallIcon(R.mipmap.new_notification_ic)
//            builder.setContentIntent(intent)
//            if (Build.VERSION.SDK_INT >= 16) {
//                builder.priority = NotificationCompat.PRIORITY_DEFAULT
//            }
//            val notification = builder.build()
//
//            if (MyApplication.appMinimized) {
//                notificationManager.notify(2090, notification)
//            } else {
//                val currentActivity = MyApplication.appActivity
//                // Don't show notification when user is already on the relevant screen
//                if (currentActivity != "com.inride.client.presentation.arriving.ArrvingDriverActivityNew" &&
//                    currentActivity != "com.inride.client.presentation.startbid.StartBidActivityNew") {
//                    notificationManager.notify(NOTIFICATION_ID, notification)
//                }
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    private fun setPlaySound(builder: NotificationCompat.Builder, playSound: Int) {
//        if (playSound == 1) {
//            builder.setDefaults(Notification.DEFAULT_ALL)
//        } else {
//            builder.setDefaults(Notification.DEFAULT_LIGHTS)
//        }
//    }
//
//    override fun onMessageReceived(remoteMessage: RemoteMessage) {
//        try {
//            Log.e(TAG, "onMessageReceived remoteMessage=$remoteMessage")
//            if (remoteMessage.data.isNotEmpty()) {
//                val extras = Bundle()
//                for ((key, value) in remoteMessage.data) {
//                    extras.putString(key, value)
//                }
//            }
//        } catch (t: Throwable) {
//        }
//
//        try {
//            val data = remoteMessage.data
//            Log.e(TAG, "onMessageReceived data=$data")
//            EventBus.getDefault().post(data)
//
//            val messageStr = data[KEY_MESSAGE]
//            if (!messageStr.isNullOrEmpty()) {
//                try {
//                    val jObj = JSONObject(messageStr)
//                    val flag = jObj.getInt(KEY_FLAG)
//                    val rawTitle = jObj.optString(KEY_TITLE, "")
//                    val title = if (rawTitle.equals("InRide", ignoreCase = true)) "" else rawTitle
//                    val _deepindex = jObj.optInt(KEY_DEEPINDEX, -1)
//                    val message1 = jObj.optString(KEY_MESSAGE, "")
//                    val _tabIndex = jObj.optInt(KEY_TAB_INDEX, 0)
//                    val playSound = jObj.optInt(KEY_PLAY_SOUND, 1)
//
//                    when (flag) {
//                        PushFlags.OFFER_RECEVIED_BY_DRIVER.getOrdinal() -> {
//                            Log.i("GCMIntentServices", "RIDE_ACCEPTED :")
//                            Log.i("GCMIntentServices", "DRIVER_ARRIVED :")
//                            startRing(this, 1)
//                            notificationOfferByDriver(this, messageStr)
//                        }
//                        PushFlags.RIDE_ACCEPTED.getOrdinal() -> {
//                            if (jObj.optInt("request_from_cron") == 1) {
//                                startRing(this, 1)
//                            }
//                            Log.i("GCMIntentServices", "RIDE_ACCEPTED :")
//                            callApiLoginAccessToken(this)
//                            notificationManager(this, title, message1, playSound, flag)
//                        }
//                        PushFlags.FLAG_REQUEST_DIRECTLY.getOrdinal() -> {
//                            Log.i("GCMIntentServices", "FLAG_REQUEST_DIRECTLY :")
//                            notificationManager(this, title, message1, playSound, flag)
//                            callApiLoginAccessToken(this)
//                            startRing(this, 1)
//                        }
//                        PushFlags.ACCEPTED_RIDE_OF_RIDE.getOrdinal() -> {
//                            Log.i("GCMIntentServices", "ACCEPTED_RIDE_OF_RIDE :")
//                            callApiLoginAccessToken(this)
//                            notificationManager(this, title, message1, playSound, flag)
//                        }
//                        PushFlags.UPDATE_FARE_REQUEST.getOrdinal() -> {
//                            Log.i("GCMIntentServices", "DRIVER_ARRIVED :")
//                            notificationForUpdateFare(this, messageStr)
//                        }
//                        PushFlags.DRIVER_ARRIVED.getOrdinal() -> {
//                            Log.i("GCMIntentServices", "DRIVER_ARRIVED :")
//                            notificationManager(this, title, message1, playSound, flag)
//                            callApiLoginAccessToken(this)
//                        }
//                        PushFlags.RIDE_STARTED.getOrdinal() -> {
//                            Log.i("GCMIntentServices", "RIDE_STARTED :")
//                            notificationManager(this, title, message1, playSound, flag)
//                            callApiLoginAccessToken(this)
//                        }
//                        PushFlags.RIDE_ENDED.getOrdinal() -> {
//                            Log.i("GCMIntentServices", "RIDE_ENDED :" + jObj.opt("total_fare"))
//                            Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
//                            notificationManager(this, title, message1, playSound, flag)
//                            callApiLoginAccessToken(this)
//                        }
//                        PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal() -> {
//                            notificationManager(this, title, message1, playSound, flag)
//                        }
//                        PushFlags.WAITING_STARTED.getOrdinal(),
//                        PushFlags.WAITING_ENDED.getOrdinal() -> {
//                            val msg = jObj.getString("message")
//                            notificationManager(this, title, msg, playSound, flag)
//                        }
//                        PushFlags.Nitifi.getOrdinal() -> {
//                            val msg = jObj.getString("message")
//                            displayNotification(this, title, msg, playSound, flag)
//                        }
//                        PushFlags.SUPPORT_CHAT_MESSAGE.getOrdinal() -> {
//                            val msg = jObj.getString("message")
//                            val engagementId = jObj.getLong("engagement_id")
//                            supportChatNotification(this, title, msg, playSound, engagementId, engagementId)
//                        }
//                        PushFlags.PAYMENT_RECEIVED.getOrdinal() -> {
//                            Log.i("GCMIntentServices", "PAYMENT_RECEIVED :")
//                            notificationManager(this, title, message1, playSound, flag)
//                        }
//                        PushFlags.EMERGENCY_CONTACT_VERIFIED.getOrdinal() -> {
//                            Log.i("GCMIntentServices", "EMERGENCY_CONTACT_VERIFIED :")
//                            notificationManager(this, title, message1, playSound, flag)
//                        }
//                        PushFlags.OTP_VERIFIED_BY_CALL.getOrdinal() -> {
//                            Log.i("GCMIntentServices", "OTP_VERIFIED_BY_CALL :")
//                            notificationManagerCustomID(
//                                this, title, getString(R.string.your_account_has_been_verified),
//                                NOTIFICATION_ID, -1, null, "", playSound, 0, 1, 0, flag
//                            )
//                        }
//                        PushFlags.CHAT_MSG.getOrdinal() -> {
//                            Log.i("GCMIntentServices", "PAYMENT_RECEIVED :")
//                            notificationManagerResumeAction(this, messageStr, false)
//                        }
//                        PushFlags.INCOMING_CALL.getOrdinal() -> {
//                            try {
//                                val breakJson = JSONObject(jObj.getString(KEY_MESSAGE))
//                                val callerName = breakJson.getString("otherusername")
//                                notificationForCall(this, messageStr, callerName)
//                            } catch (e: Exception) {
//                                e.printStackTrace()
//                            }
//                        }
//                        PushFlags.START_OUTGOING.getOrdinal() -> {
//                            Log.i("GCMIntentServices", "Start outgoing :")
//                            val intent1 = Intent(EventManager.BROADCAST_EVENT)
//                            intent1.putExtra("value", PushFlags.START_OUTGOING.getOrdinal())
//                            LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(intent1)
//                        }
//                    }
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                }
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    override fun onNewToken(s: String) {
//        super.onNewToken(s)
//        Preferences.save(this, Preferences.KEY_DEVICE_TOKEN, s)
//    }
//
//    fun refreshDeviceToken() {
//        try {
//            if (MyApplication.getInstance().isOnline()) {
//                val apiInterface = ApiClient.client.create(ApiInterface::class.java)
//                val params = HashMap<String, String>()
//                params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN)
//                params["device_token"] = Preferences.get(this, Preferences.KEY_DEVICE_TOKEN)
//                HomeUtil().putDefaultParams(params)
//
//                val resultCall = apiInterface.refreshDeviceToken(params)
//                resultCall.enqueue(object : Callback<JsonObject?> {
//                    override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {}
//                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
//                        t.printStackTrace()
//                    }
//                })
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    private fun callApiLoginAccessToken(mContext: Context) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                val params = HashMap<String, String>()
//                val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
//                val longt = Preferences.get(this, Preferences.KEY_LONGITUDE)
//                params["access_token"] = Preferences.get(mContext, Preferences.ACCESS_TOKEN)
//                params["device_name"] = MyApplication.getInstance().deviceName()
//                params["os_version"] = MyApplication.getInstance().osVersion()
//                params["country"] = MyApplication.getInstance().country()
//                params["latitude"] = lat
//                params["longitude"] = longt
//                params["login_type"] = "0"
//
//                HomeUtil().putDefaultParams(params)
//                val apiInterface = ApiClient.client.create(ApiInterface::class.java)
//
//                val resultCall = apiInterface.getUserCurrentStatus(params)
//                resultCall.enqueue(object : Callback<RideStatusResponse?> {
//                    override fun onResponse(call: Call<RideStatusResponse?>, response: Response<RideStatusResponse?>) {
//                        val body = response.body() ?: return
//                        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == body.flag) {
//                            val gson = Gson()
//                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "")
//                            val lastEngagementInfoList = body.lastEngagementInfo
//                            if (lastEngagementInfoList != null && lastEngagementInfoList.isNotEmpty() && (body.flag == 132 || body.flag == 105)) {
//                                val lastEngagementInfo = lastEngagementInfoList[0]
//                                val mLastEngagmentData = gson.toJson(lastEngagementInfo)
//
//                                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status ||
//                                    EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status ||
//                                    EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status ||
//                                    EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status
//                                ) {
//                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData)
//                                    val i = Intent(mContext, ArrvingDriverActivityNew::class.java)
//                                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//                                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                                    startActivity(i)
//                                } else {
//                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
//                                    Handler(Looper.getMainLooper()).postDelayed({
//                                        val intent = Intent(mContext, HomeActivityNew::class.java)
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                                        startActivity(intent)
//                                    }, 1000)
//                                }
//                            } else if (body.flag == 134) {
//                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
//                                val lastRide = body.lastRide
//                                val mLastRideData = gson.toJson(lastRide)
//                                Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)
//
//                                ArrvingDriverActivityNew.cancelETATime()
//                                val intent = Intent(mContext, RatingScreenActivityNew::class.java)
//                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                                startActivity(intent)
//                            } else {
//                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
//                                Handler(Looper.getMainLooper()).postDelayed({
//                                    val intent = Intent(mContext, HomeActivityNew::class.java)
//                                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                                    startActivity(intent)
//                                }, 1000)
//                            }
//                        } else if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == body.flag) {
//                            if (Preferences.get(mContext, Preferences.ENCRYPTION_URLS).orEmpty().contains("get_current_user_status")) {
//                                body.encryptData?.let { encryptData ->
//                                    val decryptedData = EncryptionUtils.decrypt(encryptData)
//                                    val mDataResponse = Gson().fromJson(decryptedData, RideStatusResponse::class.java)
//                                    decryptedDataGetCurrentUserStatus(mDataResponse, mContext)
//                                }
//                            }
//                        } else if (body.flag == 134) {
//                            val gson = Gson()
//                            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
//                            val lastRide = body.lastRide
//                            val mLastRideData = gson.toJson(lastRide)
//                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)
//                            ArrvingDriverActivityNew.cancelETATime()
//                            val intent = Intent(mContext, RatingScreenActivityNew::class.java)
//                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                            startActivity(intent)
//                        } else if (body.flag == 101 || body.flag == 401) {
//                            Toast.makeText(mContext, body.error, Toast.LENGTH_SHORT).show()
//                            val intent = Intent(mContext, ChooseLoginActivityNew::class.java)
//                            intent.putExtra("no_anim", "yes")
//                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                            mContext.startActivity(intent)
//                        }
//                    }
//
//                    override fun onFailure(call: Call<RideStatusResponse?>, t: Throwable) {
//                        t.printStackTrace()
//                    }
//                })
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
//    }
//
//    private fun notificationForCall(context: Context, message: String, callerName: String) {
//        try {
//            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)
//            val notificationIntent = Intent(context, CallActivity::class.java)
//            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
//            notificationIntent.putExtra("messageJson", message)
//            notificationIntent.putExtra("updateFare", true)
//            val intent = PendingIntent.getActivity(
//                context, 0, notificationIntent,
//                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
//            )
//
//            val answerIntent = Intent(context, CallActivity::class.java)
//            answerIntent.action = ACTION_ANSWER_CALL
//            val answerPendingIntent = PendingIntent.getBroadcast(
//                context, 0, answerIntent,
//                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//            )
//
//            val declineIntent = Intent(context, CallActivity::class.java)
//            declineIntent.action = ACTION_DECLINE_CALL
//            val declinePendingIntent = PendingIntent.getBroadcast(
//                context, 1, declineIntent,
//                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//            )
//
//            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
//                .setSmallIcon(R.drawable.notification_icon)
//                .setContentTitle("$callerName Calling..")
//                .setContentText("Incoming call")
//                .setPriority(NotificationCompat.PRIORITY_HIGH)
//                .setCategory(NotificationCompat.CATEGORY_CALL)
//                .setAutoCancel(true)
//                .setChannelId(NOTIF_CHANNEL_DEFAULT)
//                .setContentIntent(intent)
//                .addAction(R.drawable.ic_chat_icon, "Answer", answerPendingIntent)
//                .addAction(R.drawable.ic_chat_icon, "Decline", declinePendingIntent)
//                .setDefaults(Notification.DEFAULT_ALL)
//
//            notificationManager.notify(9001, builder.build())
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    private fun decryptedDataGetCurrentUserStatus(mDataResponse: RideStatusResponse, mContext: Context) {
//        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == mDataResponse.flag) {
//            val gson = Gson()
//            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "")
//            val lastEngagementInfoList = mDataResponse.lastEngagementInfo
//            if (lastEngagementInfoList != null && lastEngagementInfoList.isNotEmpty() && (mDataResponse.flag == 132 || mDataResponse.flag == 105)) {
//                val lastEngagementInfo = lastEngagementInfoList[0]
//                val mLastEngagmentData = gson.toJson(lastEngagementInfo)
//
//                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status ||
//                    EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status ||
//                    EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status ||
//                    EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status
//                ) {
//                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData)
//                    val i = Intent(mContext, ArrvingDriverActivityNew::class.java)
//                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                    startActivity(i)
//                } else {
//                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
//                    Handler(Looper.getMainLooper()).postDelayed({
//                        val intent = Intent(mContext, HomeActivityNew::class.java)
//                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                        startActivity(intent)
//                    }, 1000)
//                }
//            } else if (mDataResponse.flag == 134) {
//                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
//                val lastRide = mDataResponse.lastRide
//                val mLastRideData = gson.toJson(lastRide)
//                Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)
//
//                ArrvingDriverActivityNew.cancelETATime()
//                val intent = Intent(mContext, RatingScreenActivityNew::class.java)
//                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                startActivity(intent)
//            } else {
//                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
//                Handler(Looper.getMainLooper()).postDelayed({
//                    val intent = Intent(mContext, HomeActivityNew::class.java)
//                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                    startActivity(intent)
//                }, 1000)
//            }
//        } else if (mDataResponse.flag == 134) {
//            val gson = Gson()
//            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
//            val lastRide = mDataResponse.lastRide
//            val mLastRideData = gson.toJson(lastRide)
//            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)
//            ArrvingDriverActivityNew.cancelETATime()
//            val intent = Intent(mContext, RatingScreenActivityNew::class.java)
//            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//            startActivity(intent)
//        } else if (mDataResponse.flag == 101 || mDataResponse.flag == 401) {
//            Toast.makeText(mContext, mDataResponse.error, Toast.LENGTH_SHORT).show()
//            val intent = Intent(mContext, ChooseLoginActivityNew::class.java)
//            intent.putExtra("no_anim", "yes")
//            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//            mContext.startActivity(intent)
//        }
//    }
//
//    private fun notificatioSoundRideAccepte(context: Context, title: String, message: String, playSound: Int, _flag: Int) {
//        clearNotifications(context)
//        try {
//            val whenTime = System.currentTimeMillis()
//            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)
//
//            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
//                Log.i("NTS_NEW", "GCMIntentService : notificationManager :1")
//                Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
//            } else {
//                Log.i("NTS_NEW", "GCMIntentService : notificationManager :2")
//                Intent(context, ChooseLoginActivityNew::class.java)
//            }
//            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
//            val intent = PendingIntent.getActivity(
//                context, 0, notificationIntent,
//                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
//            )
//            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
//            builder.setAutoCancel(true)
//            if (title.isNotEmpty()) builder.setContentTitle(title)
//            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
//            builder.setContentText(message)
//            builder.setTicker(message)
//            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
//            setPlaySound(builder, playSound)
//            builder.setWhen(whenTime)
//            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
//            builder.setSmallIcon(R.mipmap.new_notification_ic)
//            builder.setContentIntent(intent)
//            if (Build.VERSION.SDK_INT >= 16) {
//                builder.priority = NotificationCompat.PRIORITY_DEFAULT
//            }
//            Log.i("NTS_NEW", "GCMIntentService : notificationManager :3")
//            val notification = builder.build()
//
//            if (MyApplication.appMinimized) {
//                notificationManager.notify(2090, notification)
//            } else {
//                val currentActivity = MyApplication.appActivity
//                // Don't show notification when user is already on the relevant screen
//                if (currentActivity != "com.inride.client.presentation.arriving.ArrvingDriverActivityNew" &&
//                    currentActivity != "com.inride.client.presentation.startbid.StartBidActivityNew") {
//                    notificationManager.notify(NOTIFICATION_ID, notification)
//                }
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    private fun notificationManagerCustomID(
//        context: Context, title: String, message: String, notificationId: Int, deepindex: Int,
//        bitmap: Bitmap?, url: String, playSound: Int, showDialog: Int, showPush: Int, tabIndex: Int, flag: Int,
//        _orderId: Int = 0, productType: Int = 1, _campaignId: Int = 0, postId: Int = -1, postNotificationId: Int = -1
//    ) {
//        try {
//            if (TextUtils.isEmpty(message)) return
//
//            val whenTime = System.currentTimeMillis()
//            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)
//
//            val notificationIntent = Intent()
//            notificationIntent.action = Intent.ACTION_VIEW
//            if ("" == url) {
//                notificationIntent.setClass(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
//                val finalDeepIndex = if (showDialog == 1) -1 else deepindex
//                notificationIntent.data = Uri.parse("jungooautos://app?deepindex=$finalDeepIndex")
//                notificationIntent.putExtra(NotificationConstant.KEY_PUSH_CLICKED, "1")
//                notificationIntent.putExtra(NotificationConstant.KEY_TAB_INDEX, tabIndex)
//                notificationIntent.putExtra(NotificationConstant.KEY_PRODUCT_TYPE, productType)
//                notificationIntent.putExtra(NotificationConstant.KEY_POST_ID, postId)
//                notificationIntent.putExtra(NotificationConstant.KEY_POST_NOTIFICATION_ID, postNotificationId)
//                if (!deliveryId.isNullOrEmpty()) {
//                    notificationIntent.putExtra(KEY_DELIVERY_ID, deliveryId)
//                }
//            } else {
//                notificationIntent.data = Uri.parse(url)
//            }
//
//            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
//            val intent = PendingIntent.getActivity(
//                context, 0, notificationIntent,
//                PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
//            )
//
//            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
//            builder.setAutoCancel(true)
//            if (title.isNotEmpty()) builder.setContentTitle(title)
//            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
//
//            if (bitmap == null) {
//                builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
//            } else {
//                builder.setStyle(
//                    NotificationCompat.BigPictureStyle().bigPicture(bitmap)
//                        .setBigContentTitle(title).setSummaryText(message)
//                )
//            }
//
//            builder.setContentText(message)
//            builder.setTicker(message)
//            setPlaySound(builder, playSound)
//            builder.setWhen(whenTime)
//            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
//            builder.setSmallIcon(R.mipmap.new_notification_ic)
//            builder.setContentIntent(intent)
//            if (Build.VERSION.SDK_INT >= 16) {
//                builder.priority = NotificationCompat.PRIORITY_HIGH
//            }
//
//            if (!(showDialog == 1 && showPush == 0)) {
//                val notification = builder.build()
//                notificationManager.notify(notificationId, notification)
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//
//
//    companion object {
//        private val TAG = GCMIntentService::class.java.simpleName
//        const val NOTIFICATION_ID = 1
//        const val PROMOTION_NOTIFICATION_ID = 1212
//        var mediaPlayer: MediaPlayer? = null
//        val NOTIFICATION_BIG_ICON = R.drawable.ic_launcher
//        val NOTIFICATON_SMALL_ICON = R.mipmap.ic_launcher
//        private const val WAKELOCK_TIMEOUT = 5000L
//
//        const val ACTION_ANSWER_CALL = "com.inride.client.ACTION_ANSWER_CALL"
//        const val ACTION_DECLINE_CALL = "com.inride.client.ACTION_DECLINE_CALL"
//
//        @JvmStatic
//        fun startRing(context: Context, ringType: Int) {
//            try {
//                stopRing()
//                val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
//                am.setStreamVolume(AudioManager.STREAM_MUSIC, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC), 0)
//
//                mediaPlayer = RingtoneTypes.getMediaPlayerFromRingtone(context, ringType, true)
//                mediaPlayer?.isLooping = false
//                mediaPlayer?.setOnCompletionListener { _mp ->
//                    try {
//                        mediaPlayer?.stop()
//                        mediaPlayer?.reset()
//                        mediaPlayer?.release()
//                        mediaPlayer = null
//                    } catch (e: Exception) {
//                        e.printStackTrace()
//                    }
//                }
//                mediaPlayer?.start()
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
//
//        @JvmStatic
//        fun stopRing() {
//            try {
//                if (mediaPlayer != null && mediaPlayer!!.isPlaying) {
//                    mediaPlayer?.stop()
//                    mediaPlayer?.reset()
//                    mediaPlayer?.release()
//                    mediaPlayer = null
//                }
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
//
//        @JvmStatic
//        @SuppressLint("InvalidWakeLockTag")
//        fun notificationManagerResumeAction(context: Context, message: String, ring: Boolean) {
//            try {
//                val whenTime = System.currentTimeMillis()
//                val notificationManager = getNotificationManager(context, NOTIF_CHANNEL_DEFAULT)
//
//                val jObj = JSONObject(message)
//                val rawTitle = jObj.optString(KEY_TITLE, "")
//                val title = if (rawTitle.equals("InRide", ignoreCase = true)) "" else rawTitle
//                val titleMessage = jObj.optString(KEY_MESSAGE, "")
//
//                val notificationIntent = Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
//                notificationIntent.putExtra("messageJson", message)
//                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//                    PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
//                } else {
//                    PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT)
//                }
//
//                val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
//                builder.setAutoCancel(true)
//                if (title.isNotEmpty()) builder.setContentTitle(title)
//                builder.setStyle(NotificationCompat.BigTextStyle().bigText(titleMessage))
//                builder.setContentText(titleMessage)
//                builder.priority = NotificationCompat.PRIORITY_LOW
//                builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
//
//                if (ring) {
//                    builder.setLights(Color.GREEN, 500, 500)
//                }
//
//                builder.setWhen(whenTime)
//                builder.setLargeIcon(BitmapFactory.decodeResource(context.resources, NOTIFICATION_BIG_ICON))
//
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                    builder.setSmallIcon(NOTIFICATON_SMALL_ICON)
//                    builder.color = ContextCompat.getColor(context, R.color.dark_blue)
//                } else {
//                    builder.setSmallIcon(NOTIFICATON_SMALL_ICON)
//                }
//                builder.setContentIntent(intent)
//
//                val notification = builder.build()
//
//                if (MyApplication.appMinimized) {
//                    notificationManager.notify(2090, notification)
//                } else {
//                    if (MyApplication.appActivity != "com.inride.client.presentation.activity.ChatActivity") {
//                        notificationManager.notify(2090, notification)
//                    }
//                }
//
//                @Suppress("DEPRECATION")
//                val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
//                @Suppress("DEPRECATION")
//                val wl = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "TAG")
//                wl.acquire(WAKELOCK_TIMEOUT)
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
//
//        @JvmStatic
//        fun notificationForAcceptedRide(context: Context, title: String?, message: String?) {
//            try {
//                val whenTime = System.currentTimeMillis()
//                val notificationManager = getNotificationManager(context, NOTIF_CHANNEL_DEFAULT)
//                val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
//                builder.setAutoCancel(true)
//                if (!title.isNullOrEmpty() && !title.equals("InRide", ignoreCase = true)) builder.setContentTitle(title)
//
//                try {
//                    builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
//                    builder.setContentText(message)
//                    builder.setTicker(message)
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                    builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
//                    builder.setContentText(message)
//                    builder.setTicker(message)
//                }
//
//                val notificationIntent = Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
//                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//                    PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
//                } else {
//                    PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT)
//                }
//
//                builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
//                builder.setWhen(whenTime)
//                builder.setLargeIcon(BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher))
//                builder.setSmallIcon(R.mipmap.new_notification_ic)
//                if (Build.VERSION.SDK_INT >= 16) {
//                    builder.priority = NotificationCompat.PRIORITY_HIGH
//                }
//                builder.setContentIntent(intent)
//                Log.i("NTS_NEW", "GCMIntentService : notificationManager :3")
//                val notification = builder.build()
//
//                // Only show notification when app is in background.
//                // In foreground, the EventBus/socket handler shows the in-app dialog.
//                if (MyApplication.appMinimized) {
//                    notificationManager.notify(202, notification)
//                } else {
//                    Log.d("GCMIntentService", "notificationForAcceptedRide: skipped — app is in foreground (${MyApplication.appActivity})")
//                }
//
//            } catch (e: Exception) {
//                Log.e("cachyyy", "fdsf")
//                e.printStackTrace()
//            }
//        }
//
//        @JvmStatic
//        fun getNotificationManager(context: Context, channel: String): NotificationManager {
//            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                val name = context.getString(R.string.notification_channel_default)
//                val description = context.getString(R.string.notification_channel_description_default)
//                val importance = NotificationManager.IMPORTANCE_HIGH
//                val mChannel = NotificationChannel(channel, name, importance)
//                mChannel.description = description
//                notificationManager.createNotificationChannel(mChannel)
//            }
//            return notificationManager
//        }
//
//        @JvmStatic
//        fun clearNotifications(context: Context) {
//            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//            notificationManager.cancel(NOTIFICATION_ID)
//        }
//
//        @JvmStatic
//        fun clearNotification(context: Context, notifId: Int) {
//            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//            notificationManager.cancel(notifId)
//        }
//    }
//
//
//}

package com.inride.client.core.fcm

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.text.TextUtils
import android.util.Log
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
import com.inride.client.domain.models.RideResponse.LastEngagementInfo
import com.inride.client.domain.models.RideResponse.LastRide
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.R
import com.inride.client.core.util.EncryptionUtils
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.wallet.PayoutHistoryActivityNew
import com.inride.client.presentation.activity.CallActivity
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.PushFlags
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_DEEPINDEX
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_DELIVERY_ID
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_ERROR
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_ETA
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_FLAG
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_MESSAGE
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_NOTIFICATION_ID
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_PHONE_NO
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_PLAY_SOUND
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_TAB_INDEX
import com.inride.client.core.fcm.NotificationConstant.Companion.KEY_TITLE
import com.inride.client.core.fcm.NotificationConstant.Companion.NOTIF_CHANNEL_DEFAULT
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.notification.NotificationCenterActivityNew
import com.inride.client.presentation.rating.RatingScreenActivityNew
import com.inride.client.presentation.startbid.StartBidActivityNew
import com.inride.client.presentation.wallet.WalletBalanceActivityNew
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.presentation.arriving.ArrvingDriverActivityNew
import com.inride.client.presentation.supportchat.SupportChatActivityNew
import com.sip.app.EventManager
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.NoSubscriberEvent
import org.greenrobot.eventbus.Subscribe
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GCMIntentService : FirebaseMessagingService(), NotificationConstant {

    private val deliveryId: String? = null

    override fun onCreate() {
        super.onCreate()
        EventBus.getDefault().register(this)
    }

    @Subscribe
    fun onMessageEvent(_deadEvent: NoSubscriberEvent?) {
        // We're all done here
    }

    private fun notificationForUpdateFare(context: Context, message: String) {
        clearNotifications(context)
        try {
            val whenTime = System.currentTimeMillis()
            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)

            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
                Log.i("NTS_NEW", "GCMIntentService : notificationManager :1")
                Intent(context, ArrvingDriverActivityNew::class.java)
            } else {
                Log.i("NTS_NEW", "GCMIntentService : notificationManager :2")
                Intent(context, ChooseLoginActivityNew::class.java)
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
            builder.setContentTitle(getString(R.string.app_name))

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

            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
            builder.setWhen(whenTime)
            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
            builder.setSmallIcon(R.mipmap.new_notification_ic)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                builder.priority = NotificationCompat.PRIORITY_HIGH
            }
            Log.i("NTS_NEW", "GCMIntentService : notificationManager :3")
            val notification = builder.build()
            notificationManager.notify(NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun notificationOfferByDriver(context: Context, message: String) {
        try {
            val whenTime = System.currentTimeMillis()
            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)

            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
                Log.i("NTS_NEW", "GCMIntentService : notificationManager :1")
                Intent(context, StartBidActivityNew::class.java)
            } else {
                Log.i("NTS_NEW", "GCMIntentService : notificationManager :2")
                Intent(context, ChooseLoginActivityNew::class.java)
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
            builder.setContentTitle(getString(R.string.app_name))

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

            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
            builder.setWhen(whenTime)
            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.drawable.new_notification_ic))
            builder.setSmallIcon(R.drawable.notification_small_ic)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                builder.priority = NotificationCompat.PRIORITY_HIGH
            }
            Log.i("NTS_NEW", "GCMIntentService : notificationManager :3")
            val notification = builder.build()

            if (MyApplication.appMinimized) {
                notificationManager.notify(2090, notification)
            } else {
                if (MyApplication.appActivity != "com.inride.client.presentation.activity.StartBidActivity") {
                    notificationManager.notify(NOTIFICATION_ID, notification)
                }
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
                Intent(context, SupportChatActivityNew::class.java)
            } else {
                Intent(context, ChooseLoginActivityNew::class.java)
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
            builder.setContentTitle(title)
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
            builder.setContentText(message)
            builder.setTicker(message)
            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
            setPlaySound(builder, playSound)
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
                if (MyApplication.appActivity != "com.inride.client.presentation.arriving.ArrvingDriverActivityNew") {
                    notificationManager.notify(NOTIFICATION_ID, notification)
                }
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
                Intent(context, com.inride.client.presentation.notification.NotificationCenterActivityNew::class.java)
            } else {
                Intent(context, ChooseLoginActivityNew::class.java)
            }
            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            val intent = PendingIntent.getActivity(
                context, 0, notificationIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
            builder.setAutoCancel(true)
            builder.setContentTitle(title)
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
            builder.setContentText(message)
            builder.setTicker(message)
            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
            setPlaySound(builder, playSound)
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
                if (MyApplication.appActivity != "com.inride.client.presentation.arriving.ArrvingDriverActivityNew") {
                    notificationManager.notify(NOTIFICATION_ID, notification)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun notificationManager(context: Context, title: String, message: String, playSound: Int, flag: Int) {
        clearNotifications(context)
        try {
            val whenTime = System.currentTimeMillis()
            val notificationManager = getNotificationManager(this, NOTIF_CHANNEL_DEFAULT)

            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
                when (flag) {
                    PushFlags.RIDE_ACCEPTED.getOrdinal(),
                    PushFlags.DRIVER_ARRIVED.getOrdinal(),
                    PushFlags.RIDE_STARTED.getOrdinal(),
                    PushFlags.RIDE_ENDED.getOrdinal(),
                    PushFlags.ACCEPTED_RIDE_OF_RIDE.getOrdinal() -> Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
                    PushFlags.REQUESTED_MOENY.getOrdinal() -> Intent(context, com.inride.client.presentation.wallet.PayoutHistoryActivityNew::class.java)
                    PushFlags.RECEIVED_MOENY.getOrdinal() -> Intent(context, WalletBalanceActivityNew::class.java)
                    PushFlags.Nitifi.getOrdinal() -> Intent(context, NotificationCenterActivityNew::class.java)
                    else -> Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
                }
            } else {
                Intent(context, ChooseLoginActivityNew::class.java)
            }
            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            val intent = PendingIntent.getActivity(
                context, 0, notificationIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
            builder.setAutoCancel(true)
            builder.setContentTitle(title)
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
            builder.setContentText(message)
            builder.setTicker(message)
            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
            setPlaySound(builder, playSound)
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
                if (MyApplication.appActivity != "com.inride.client.presentation.arriving.ArrvingDriverActivityNew") {
                    notificationManager.notify(NOTIFICATION_ID, notification)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setPlaySound(builder: NotificationCompat.Builder, playSound: Int) {
        if (playSound == 1) {
            builder.setDefaults(Notification.DEFAULT_ALL)
        } else {
            builder.setDefaults(Notification.DEFAULT_LIGHTS)
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        try {
            Log.e(TAG, "onMessageReceived remoteMessage=$remoteMessage")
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
            Log.e(TAG, "onMessageReceived data=$data")
            EventBus.getDefault().post(data)

            val messageStr = data[KEY_MESSAGE]
            if (!messageStr.isNullOrEmpty()) {
                try {
                    val jObj = JSONObject(messageStr)
                    val flag = jObj.getInt(KEY_FLAG)
                    val title = jObj.optString(KEY_TITLE, resources.getString(R.string.app_name))
                    val _deepindex = jObj.optInt(KEY_DEEPINDEX, -1)
                    val message1 = jObj.optString(KEY_MESSAGE, "")
                    val _tabIndex = jObj.optInt(KEY_TAB_INDEX, 0)
                    val playSound = jObj.optInt(KEY_PLAY_SOUND, 1)

                    when (flag) {
                        PushFlags.OFFER_RECEVIED_BY_DRIVER.getOrdinal() -> {
                            Log.i("GCMIntentServices", "RIDE_ACCEPTED :")
                            Log.i("GCMIntentServices", "DRIVER_ARRIVED :")
                            startRing(this, 1)
                            notificationOfferByDriver(this, messageStr)
                        }
                        PushFlags.RIDE_ACCEPTED.getOrdinal() -> {
                            if (jObj.optInt("request_from_cron") == 1) {
                                startRing(this, 1)
                            }
                            Log.i("GCMIntentServices", "RIDE_ACCEPTED :")
                            callApiLoginAccessToken(this)
                            notificationManager(this, title, message1, playSound, flag)
                        }
                        PushFlags.FLAG_REQUEST_DIRECTLY.getOrdinal() -> {
                            Log.i("GCMIntentServices", "FLAG_REQUEST_DIRECTLY :")
                            notificationManager(this, title, message1, playSound, flag)
                            callApiLoginAccessToken(this)
                            startRing(this, 1)
                        }
                        PushFlags.ACCEPTED_RIDE_OF_RIDE.getOrdinal() -> {
                            Log.i("GCMIntentServices", "ACCEPTED_RIDE_OF_RIDE :")
                            callApiLoginAccessToken(this)
                            notificationManager(this, title, message1, playSound, flag)
                        }
                        PushFlags.UPDATE_FARE_REQUEST.getOrdinal() -> {
                            Log.i("GCMIntentServices", "DRIVER_ARRIVED :")
                            notificationForUpdateFare(this, messageStr)
                        }
                        PushFlags.DRIVER_ARRIVED.getOrdinal() -> {
                            Log.i("GCMIntentServices", "DRIVER_ARRIVED :")
                            notificationManager(this, title, message1, playSound, flag)
                            callApiLoginAccessToken(this)
                        }
                        PushFlags.RIDE_STARTED.getOrdinal() -> {
                            Log.i("GCMIntentServices", "RIDE_STARTED :")
                            notificationManager(this, title, message1, playSound, flag)
                            callApiLoginAccessToken(this)
                        }
                        PushFlags.RIDE_ENDED.getOrdinal() -> {
                            Log.i("GCMIntentServices", "RIDE_ENDED :" + jObj.opt("total_fare"))
                            Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                            notificationManager(this, title, message1, playSound, flag)
                            callApiLoginAccessToken(this)
                        }
                        PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal() -> {
                            notificationManager(this, title, message1, playSound, flag)
                        }
                        PushFlags.WAITING_STARTED.getOrdinal(),
                        PushFlags.WAITING_ENDED.getOrdinal() -> {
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
                            Log.i("GCMIntentServices", "PAYMENT_RECEIVED :")
                            notificationManager(this, title, message1, playSound, flag)
                        }
                        PushFlags.EMERGENCY_CONTACT_VERIFIED.getOrdinal() -> {
                            Log.i("GCMIntentServices", "EMERGENCY_CONTACT_VERIFIED :")
                            notificationManager(this, title, message1, playSound, flag)
                        }
                        PushFlags.OTP_VERIFIED_BY_CALL.getOrdinal() -> {
                            Log.i("GCMIntentServices", "OTP_VERIFIED_BY_CALL :")
                            notificationManagerCustomID(
                                this, title, getString(R.string.your_account_has_been_verified),
                                NOTIFICATION_ID, -1, null, "", playSound, 0, 1, 0, flag
                            )
                        }
                        PushFlags.CHAT_MSG.getOrdinal() -> {
                            Log.i("GCMIntentServices", "PAYMENT_RECEIVED :")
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
                            Log.i("GCMIntentServices", "Start outgoing :")
                            val intent1 = Intent(EventManager.BROADCAST_EVENT)
                            intent1.putExtra("value", PushFlags.START_OUTGOING.getOrdinal())
                            LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(intent1)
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

                val resultCall = apiInterface.getUserCurrentStatus(params)
                resultCall.enqueue(object : Callback<RideStatusResponse?> {
                    override fun onResponse(call: Call<RideStatusResponse?>, response: Response<RideStatusResponse?>) {
                        val body = response.body() ?: return
                        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == body.flag) {
                            val gson = Gson()
                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "")
                            val lastEngagementInfoList = body.lastEngagementInfo
                            if (lastEngagementInfoList != null && lastEngagementInfoList.isNotEmpty() && (body.flag == 132 || body.flag == 105)) {
                                val lastEngagementInfo = lastEngagementInfoList[0]
                                val mLastEngagmentData = gson.toJson(lastEngagementInfo)

                                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status ||
                                    EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status ||
                                    EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status ||
                                    EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status
                                ) {
                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData)
                                    val i = Intent(mContext, ArrvingDriverActivityNew::class.java)
                                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    startActivity(i)
                                } else {
                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                    Handler(Looper.getMainLooper()).postDelayed({
                                        val intent = Intent(mContext, HomeActivityNew::class.java)
                                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        startActivity(intent)
                                    }, 1000)
                                }
                            } else if (body.flag == 134) {
                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                val lastRide = body.lastRide
                                val mLastRideData = gson.toJson(lastRide)
                                Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)

                                ArrvingDriverActivityNew.cancelETATime()
                                val intent = Intent(mContext, RatingScreenActivityNew::class.java)
                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                startActivity(intent)
                            } else {
                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                Handler(Looper.getMainLooper()).postDelayed({
                                    val intent = Intent(mContext, HomeActivityNew::class.java)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    startActivity(intent)
                                }, 1000)
                            }
                        } else if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == body.flag) {
                            if (Preferences.get(mContext, Preferences.ENCRYPTION_URLS).contains("get_current_user_status")) {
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
                            ArrvingDriverActivityNew.cancelETATime()
                            val intent = Intent(mContext, RatingScreenActivityNew::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(intent)
                        } else if (body.flag == 101 || body.flag == 401) {
                            Toast.makeText(mContext, body.error, Toast.LENGTH_SHORT).show()
                            val intent = Intent(mContext, ChooseLoginActivityNew::class.java)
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
                .setChannelId(NOTIF_CHANNEL_DEFAULT)
                .setContentIntent(intent)
                .addAction(R.drawable.ic_chat_icon, "Answer", answerPendingIntent)
                .addAction(R.drawable.ic_chat_icon, "Decline", declinePendingIntent)
                .setDefaults(Notification.DEFAULT_ALL)

            notificationManager.notify(9001, builder.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun decryptedDataGetCurrentUserStatus(mDataResponse: RideStatusResponse, mContext: Context) {
        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == mDataResponse.flag) {
            val gson = Gson()
            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "")
            val lastEngagementInfoList = mDataResponse.lastEngagementInfo
            if (lastEngagementInfoList != null && lastEngagementInfoList.isNotEmpty() && (mDataResponse.flag == 132 || mDataResponse.flag == 105)) {
                val lastEngagementInfo = lastEngagementInfoList[0]
                val mLastEngagmentData = gson.toJson(lastEngagementInfo)

                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status ||
                    EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status ||
                    EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status ||
                    EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status
                ) {
                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData)
                    val i = Intent(mContext, ArrvingDriverActivityNew::class.java)
                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(i)
                } else {
                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                    Handler(Looper.getMainLooper()).postDelayed({
                        val intent = Intent(mContext, HomeActivityNew::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(intent)
                    }, 1000)
                }
            } else if (mDataResponse.flag == 134) {
                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                val lastRide = mDataResponse.lastRide
                val mLastRideData = gson.toJson(lastRide)
                Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)

                ArrvingDriverActivityNew.cancelETATime()
                val intent = Intent(mContext, RatingScreenActivityNew::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            } else {
                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                Handler(Looper.getMainLooper()).postDelayed({
                    val intent = Intent(mContext, HomeActivityNew::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                }, 1000)
            }
        } else if (mDataResponse.flag == 134) {
            val gson = Gson()
            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
            val lastRide = mDataResponse.lastRide
            val mLastRideData = gson.toJson(lastRide)
            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData)
            ArrvingDriverActivityNew.cancelETATime()
            val intent = Intent(mContext, RatingScreenActivityNew::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } else if (mDataResponse.flag == 101 || mDataResponse.flag == 401) {
            Toast.makeText(mContext, mDataResponse.error, Toast.LENGTH_SHORT).show()
            val intent = Intent(mContext, ChooseLoginActivityNew::class.java)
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

            val notificationIntent: Intent = if (Preferences.get(context, Preferences.ACCESS_TOKEN) != "") {
                Log.i("NTS_NEW", "GCMIntentService : notificationManager :1")
                Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
            } else {
                Log.i("NTS_NEW", "GCMIntentService : notificationManager :2")
                Intent(context, ChooseLoginActivityNew::class.java)
            }
            notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            val intent = PendingIntent.getActivity(
                context, 0, notificationIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
            builder.setAutoCancel(true)
            builder.setContentTitle(title)
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
            builder.setContentText(message)
            builder.setTicker(message)
            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
            setPlaySound(builder, playSound)
            builder.setWhen(whenTime)
            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
            builder.setSmallIcon(R.mipmap.new_notification_ic)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                builder.priority = NotificationCompat.PRIORITY_DEFAULT
            }
            Log.i("NTS_NEW", "GCMIntentService : notificationManager :3")
            val notification = builder.build()

            if (MyApplication.appMinimized) {
                notificationManager.notify(2090, notification)
            } else {
                if (MyApplication.appActivity != "com.inride.client.presentation.arriving.ArrvingDriverActivityNew") {
                    notificationManager.notify(NOTIFICATION_ID, notification)
                }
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
                notificationIntent.setClass(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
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
            builder.setContentTitle(title)
            builder.setChannelId(NOTIF_CHANNEL_DEFAULT)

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
            setPlaySound(builder, playSound)
            builder.setWhen(whenTime)
            builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
            builder.setSmallIcon(R.mipmap.new_notification_ic)
            builder.setContentIntent(intent)
            if (Build.VERSION.SDK_INT >= 16) {
                builder.priority = NotificationCompat.PRIORITY_HIGH
            }

            if (!(showDialog == 1 && showPush == 0)) {
                val notification = builder.build()
                notificationManager.notify(notificationId, notification)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }



    companion object {
        private val TAG = GCMIntentService::class.java.simpleName
        const val NOTIFICATION_ID = 1
        const val PROMOTION_NOTIFICATION_ID = 1212
        var mediaPlayer: MediaPlayer? = null
        val NOTIFICATION_BIG_ICON = R.drawable.ic_launcher
        val NOTIFICATON_SMALL_ICON = R.mipmap.ic_launcher
        private const val WAKELOCK_TIMEOUT = 5000L

        const val ACTION_ANSWER_CALL = "com.inride.client.ACTION_ANSWER_CALL"
        const val ACTION_DECLINE_CALL = "com.inride.client.ACTION_DECLINE_CALL"

        @JvmStatic
        fun startRing(context: Context, ringType: Int) {
            try {
                stopRing()
                val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                am.setStreamVolume(AudioManager.STREAM_MUSIC, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC), 0)

                mediaPlayer = RingtoneTypes.getMediaPlayerFromRingtone(context, ringType, true)
                mediaPlayer?.isLooping = false
                mediaPlayer?.setOnCompletionListener { _mp ->
                    try {
                        mediaPlayer?.stop()
                        mediaPlayer?.reset()
                        mediaPlayer?.release()
                        mediaPlayer = null
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                mediaPlayer?.start()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        @JvmStatic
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
        @SuppressLint("InvalidWakeLockTag")
        fun notificationManagerResumeAction(context: Context, message: String, ring: Boolean) {
            try {
                val whenTime = System.currentTimeMillis()
                val notificationManager = getNotificationManager(context, NOTIF_CHANNEL_DEFAULT)

                val jObj = JSONObject(message)
                val title = jObj.optString(KEY_TITLE, "InRide")
                val titleMessage = jObj.optString(KEY_MESSAGE, "InRide")

                val notificationIntent = Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
                notificationIntent.putExtra("messageJson", message)
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
                } else {
                    PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT)
                }

                val builder = NotificationCompat.Builder(context, NOTIF_CHANNEL_DEFAULT)
                builder.setAutoCancel(true)
                builder.setContentTitle(title)
                builder.setStyle(NotificationCompat.BigTextStyle().bigText(titleMessage))
                builder.setContentText(titleMessage)
                builder.priority = NotificationCompat.PRIORITY_LOW
                builder.setChannelId(NOTIF_CHANNEL_DEFAULT)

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
                    if (MyApplication.appActivity != "com.inride.client.presentation.activity.ChatActivity") {
                        notificationManager.notify(2090, notification)
                    }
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
                builder.setContentTitle(title)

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

                val notificationIntent = Intent(context, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java)
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
                } else {
                    PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT)
                }

                builder.setChannelId(NOTIF_CHANNEL_DEFAULT)
                builder.setWhen(whenTime)
                builder.setLargeIcon(BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher))
                builder.setSmallIcon(R.mipmap.new_notification_ic)
                if (Build.VERSION.SDK_INT >= 16) {
                    builder.priority = NotificationCompat.PRIORITY_HIGH
                }
                builder.setContentIntent(intent)
                Log.i("NTS_NEW", "GCMIntentService : notificationManager :3")
                val notification = builder.build()
                notificationManager.notify(202, notification)

            } catch (e: Exception) {
                Log.e("cachyyy", "fdsf")
                e.printStackTrace()
            }
        }

        @JvmStatic
        fun getNotificationManager(context: Context, channel: String): NotificationManager {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val name = context.getString(R.string.notification_channel_default)
                val description = context.getString(R.string.notification_channel_description_default)
                val importance = NotificationManager.IMPORTANCE_HIGH
                val mChannel = NotificationChannel(channel, name, importance)
                mChannel.description = description
                notificationManager.createNotificationChannel(mChannel)
            }
            return notificationManager
        }

        @JvmStatic
        fun clearNotifications(context: Context) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(NOTIFICATION_ID)
        }

        @JvmStatic
        fun clearNotification(context: Context, notifId: Int) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(notifId)
        }
    }


}