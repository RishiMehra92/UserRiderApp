package com.inride.android.locationservuce

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.inride.android.R
import com.inride.android.common.Preferences
import com.inride.android.database.LocationModel
import kotlinx.coroutines.*
import java.util.*

class ForegroundLocationService : Service() {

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



    private fun startLocationService() {
        val channelID = Constants.NOTIFICATION_CHANNEL_ID_LOCATION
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
        if(rideType.equals("Arriving")){
            builder.setContentText("Your InRide will arrive in "+ driverETA+"minutes");
        }else if(rideType.equals("Arrived")){
            builder.setContentText(driverName+" arrived ("+driverCarPlate+") ");
        }else if(rideType.equals("Started")){
            builder.setContentText("Riding towards destination");
        }

        builder.setContentIntent(pendingIntent)
        builder.setAutoCancel(false)
        builder.priority = NotificationCompat.PRIORITY_MAX
        builder.setDefaults(NotificationCompat.DEFAULT_ALL)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (notificationManager != null && notificationManager.getNotificationChannel(channelID) == null) {
                val notificationChannel = NotificationChannel(
                    channelID,
                    "Notification Channel",
                    NotificationManager.IMPORTANCE_HIGH
                )
                notificationChannel.description = "This channel is used for location"
                notificationManager.createNotificationChannel(notificationChannel)
            }
        }

        startForeground(1, builder.build())
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        rideType = intent?.getStringExtra("type").toString()
        driverName = intent?.getStringExtra("driverName").toString()
        driverCarPlate = intent?.getStringExtra("driverCarPlate").toString()
        driverETA = intent?.getIntExtra("driverETA",0)!!
        val timer = Timer()
        if (intent?.action.equals("StopService")) {
            stopForeground(true)
            stopSelfResult(startId)
            return START_STICKY
        } else {

            isServiceStarted = true
            startLocationService()

            LocationHelper().startListeningUserLocation(
                this, object : MyLocationListener {
                    override fun onLocationChanged(location: Location?) {
                        mLocation = location
                        mLocation?.let {
                            Log.d(
                                "BackgroundLocationNerw",
                                "Location Received! " + it.latitude + " " + it.longitude
                            );

                           var  locationModel = LocationModel(this@ForegroundLocationService);
                            locationModel.latitude = it.latitude.toString()
                            locationModel.longitude = it.longitude.toString()
                            locationModel.phone = Preferences.get(this@ForegroundLocationService,Preferences.USER_PHONE)
                            locationModel.insert(locationModel)
                        }
                    }
                })
        }
        return START_STICKY

    }

    private fun notifyFragment(latitude:String,longitude:String){
        val intent = Intent("updateLocation")
        intent.putExtra("latitude", latitude)
        intent.putExtra("longitude", longitude)
        LocalBroadcastManager.getInstance(this@ForegroundLocationService).sendBroadcast(intent)
    }



    override fun onBind(p0: Intent?): IBinder? {
        TODO("Not yet implemented")
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceStarted = false
        job.cancel()
    }
}