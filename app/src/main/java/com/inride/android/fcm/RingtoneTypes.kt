package com.inride.android.fcm

import android.content.Context
import android.media.MediaPlayer
import com.inride.android.R


object RingtoneTypes {

    val RING_TYPE_1 = 1
    val RING_TYPE_2 = 2

    fun getMediaPlayerFromRingtone(context:Context, ringType:Int, checkSaved:Boolean):MediaPlayer{
         var mediaPlayer: MediaPlayer = when (ringType) {
            RING_TYPE_1 ->  MediaPlayer.create(context, R.raw.clientnotification)
            RING_TYPE_2 -> MediaPlayer.create(context, R.raw.clientnotification)

            else -> MediaPlayer.create(context, R.raw.clientnotification)
        }
        return mediaPlayer
    }

}