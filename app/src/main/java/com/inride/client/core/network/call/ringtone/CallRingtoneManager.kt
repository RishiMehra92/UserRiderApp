package com.inride.client.core.network.call.ringtone

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import androidx.annotation.RawRes
import com.inride.client.R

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

    fun playEndCallSound(context: Context) {
        startRingingWithRes(context, R.raw.end_call, loop = false)
    }

    @Synchronized
    private fun startRingingWithRes(context: Context, @RawRes resId: Int, loop: Boolean = true) {
        if (player?.isPlaying == true) {
            Log.d(TAG, "startRinging: already playing, skip")
            return
        }
        stopRingingInternal() // release any stale instance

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
                isLooping = loop
                prepare()
                start()
            }
            Log.d(TAG, "startRinging: started with resId=$resId")
        } catch (e: Exception) {
            Log.e(TAG, "startRinging: failed to start ringtone", e)
            player = null
        }
    }

    @Synchronized
    fun stopRinging() {
        stopRingingInternal()
    }

    /**
     * Internal stop — always called under @Synchronized lock.
     * Runs synchronously on the calling thread to guarantee the MediaPlayer
     * is released before control returns. This prevents race conditions where
     * a new ringtone starts while the old one is still being released on IO.
     */
    private fun stopRingingInternal() {
        val mp = player
        player = null
        if (mp != null) {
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
