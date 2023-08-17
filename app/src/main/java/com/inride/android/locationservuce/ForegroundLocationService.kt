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
import com.inride.android.Models.EventCurrentLocation
import com.inride.android.R
import com.inride.android.common.Preferences
import com.inride.android.database.LocationModel
import kotlinx.coroutines.*
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.NoSubscriberEvent
import org.greenrobot.eventbus.Subscribe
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



    private fun startLocationService(noti : String) {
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
        /*if(rideType.equals("Arriving")){
            builder.setContentText("Your InRide will arrive in "+ driverETA+" minutes");
        }else if(rideType.equals("Arrived")){
            builder.setContentText(driverName+" arrived ("+driverCarPlate+") ");
        }else if(rideType.equals("Started")){
            builder.setContentText("Riding towards destination");
        }*/

        builder.setContentText(noti);

        builder.setContentIntent(pendingIntent)
        builder.setAutoCancel(false)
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
                        mLocation?.let {
                            Log.d(
                                "BackgroundLocationNerw",
                                "Location Received! " + it.latitude + " " + it.longitude
                            );

                         //   startLocationService(""+it.latitude.toString()+","+it.longitude.toString())

                           var  locationModel = LocationModel(this@ForegroundLocationService);
                            locationModel.latitude = it.latitude.toString()
                            locationModel.longitude = it.longitude.toString()
                            locationModel.phone = Preferences.get(this@ForegroundLocationService,Preferences.USER_PHONE)
                            locationModel.insert(locationModel)

                            val eventCurrentLocation = EventCurrentLocation()
                            eventCurrentLocation.setCurrentLatitude(it.latitude)
                            eventCurrentLocation.setCurrentLongitude(it.longitude)
                            // Post the notification for an activity
                            EventBus.getDefault().post(eventCurrentLocation)


                        }
                    }
                })
        }
        return START_STICKY

    }

    override fun onCreate() {
        super.onCreate()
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
        TODO("Not yet implemented")
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceStarted = false
        job.cancel()
    }
}