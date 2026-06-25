package com.inride.client.core.network.call.ringtone

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import androidx.annotation.RawRes
import com.inride.client.R
import kotlinx.coroutines.launch

/**
 * Singleton that manages the call ringtones (incoming and outgoing).
 */
object CallRingtoneManager {

    private const val TAG = "CallRingtoneManager"
    private var player: MediaPlayer? = null

    fun startIncomingRinging(context: Context) {
        startRingingWithRes(context, R.raw.ring_4)
    }

    fun startOutgoingRinging(context: Context) {
        startRingingWithRes(context, R.raw.outgoing_call)
    }

    private fun startRingingWithRes(context: Context, @RawRes resId: Int) {
        if (player?.isPlaying == true) {
            Log.d(TAG, "startRinging: already playing, skip")
            return
        }
        stopRinging() // release any stale instance

        try {
            val mp = MediaPlayer()
            player = mp
            mp.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                val afd = context.resources.openRawResourceFd(resId)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                prepare()
                start()
            }
            Log.d(TAG, "startRinging: started with resId=$resId")
        } catch (e: Exception) {
            Log.e(TAG, "startRinging: failed to start ringtone", e)
            player = null
        }
    }

    fun stopRinging() {
        val mp = player
        player = null
        if (mp != null) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    if (mp.isPlaying) mp.stop()
                    mp.release()
                    Log.d(TAG, "stopRinging: stopped and released")
                } catch (e: Exception) {
                    Log.e(TAG, "stopRinging: error", e)
                }
            }
        }
    }
}
