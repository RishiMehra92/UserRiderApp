package com.inride.client.core.locationservice

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.IBinder
import com.inride.client.core.util.AppLogger
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.inride.client.domain.models.EventCurrentLocation
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.database.LocationModel
import kotlinx.coroutines.*
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.NoSubscriberEvent
import org.greenrobot.eventbus.Subscribe
import java.util.*

class ForegroundLocationService : Service() {
    private val logger = AppLogger.create<ForegroundLocationService>()

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    companion object {
        var driverETA: Int = 0
        var driverName: String = ""
        var driverCarPlate: String = ""
        var rideType: String = ""
        var mLocation: Location? = null
        var isServiceStarted = false
    }



    private fun startLocationService(noti : String) {
        val channelID = Constants.NOTIFICATION_CHANNEL_NAME_LOCATION
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val resultIntent = Intent()
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            resultIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = NotificationCompat.Builder(applicationContext, channelID)
        builder.setSmallIcon(R.mipmap.ic_launcher)
        builder.setContentTitle("InRide")
        builder.setContentText(noti);

        builder.setContentIntent(pendingIntent)
        builder.setAutoCancel(true)
        builder.priority = NotificationCompat.PRIORITY_LOW
        builder.setDefaults(NotificationCompat.DEFAULT_ALL)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (notificationManager != null && notificationManager.getNotificationChannel(channelID) == null) {
                val notificationChannel = NotificationChannel(
                    channelID,
                    "Notification Channel",
                    NotificationManager.IMPORTANCE_LOW
                )
                notificationChannel.description = "This channel is used for location"
                notificationManager.createNotificationChannel(notificationChannel)
            }
        }

        startForeground(1, builder.build())
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try{
            rideType = intent?.getStringExtra("type").toString()
            driverName = intent?.getStringExtra("driverName").toString()
            driverCarPlate = intent?.getStringExtra("driverCarPlate").toString()
            driverETA = intent?.getIntExtra("driverETA",0)!!
        }catch (e:Exception){
            e.printStackTrace()
        }

        val timer = Timer()
        if (intent?.action.equals("StopService")) {
            stopForeground(true)
            stopSelfResult(startId)
            return START_STICKY
        } else {

            isServiceStarted = true
          //  startLocationService("Location Fetching")

            LocationHelper().startListeningUserLocation(
                this, object : MyLocationListener {
                    override fun onLocationChanged(location: Location?) {
                        mLocation = location
                        mLocation?.let { newLoc ->
                            val lastLoc = Preferences.get(this@ForegroundLocationService, "last_saved_lat")
                            var shouldSave = true
                            
                            if (!lastLoc.isNullOrEmpty()) {
                                try {
                                    val lastLat = lastLoc.toDouble()
                                    val lastLng = Preferences.get(this@ForegroundLocationService, "last_saved_lng")?.toDouble() ?: 0.0
                                    val results = FloatArray(1)
                                    Location.distanceBetween(lastLat, lastLng, newLoc.latitude, newLoc.longitude, results)
                                    
                                    if (results[0] < 50f) {
                                        shouldSave = false
                                        logger.d("Location Filter: update skipped (only moved ${results[0]}m)")
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }

                            if (shouldSave) {
                                logger.d("Location Filter: saving update (${newLoc.latitude}, ${newLoc.longitude})")
                                val locationModel = LocationModel(this@ForegroundLocationService)
                                locationModel.latitude = newLoc.latitude.toString()
                                locationModel.longitude = newLoc.longitude.toString()
                                locationModel.phone = Preferences.get(this@ForegroundLocationService, Preferences.USER_PHONE)
                                locationModel.insert(locationModel)
                                
                                Preferences.save(this@ForegroundLocationService, "last_saved_lat", newLoc.latitude.toString())
                                Preferences.save(this@ForegroundLocationService, "last_saved_lng", newLoc.longitude.toString())
                            }

                            val eventCurrentLocation = EventCurrentLocation()
                            eventCurrentLocation.currentLatitude = newLoc.latitude
                            eventCurrentLocation.currentLongitude = newLoc.longitude
                            EventBus.getDefault().post(eventCurrentLocation)
                        }
                    }
                })
        }
        return START_STICKY

    }

    override fun onCreate() {
        super.onCreate()
        startLocationService("Tap to open Inride");
        EventBus.getDefault().register(this)
    }

    @Subscribe
    fun onMessageEvent(deadEvent: NoSubscriberEvent?) {
        // We're all done here
        //EventBus.getDefault().unregister(this);
    }

    private fun notifyFragment(latitude:String,longitude:String){
        val intent = Intent("updateLocation")
        intent.putExtra("latitude", latitude)
        intent.putExtra("longitude", longitude)
        LocalBroadcastManager.getInstance(this@ForegroundLocationService).sendBroadcast(intent)
    }



    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceStarted = false
        job.cancel()
    }
}