package com.inride.client.core.network.call.ringtone

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.inride.client.R

/**
 * Singleton that manages the incoming call ringtone.
 *
 * Usage:
 *   CallRingtoneManager.startRinging(context)   // IncomingCallActivity.onCreate()
 *   CallRingtoneManager.stopRinging()           // on accept, reject, cancel, or onDestroy
 */
object CallRingtoneManager {

    private const val TAG = "CallRingtoneManager"
    private var player: MediaPlayer? = null

    fun startRinging(context: Context) {
        if (player?.isPlaying == true) {
            Log.d(TAG, "startRinging: already playing, skip")
            return
        }
        stopRinging() // release any stale instance

        try {
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                val afd = context.resources.openRawResourceFd(R.raw.ring_4)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                prepare()
                start()
            }
            Log.d(TAG, "startRinging: ring_4 started")
        } catch (e: Exception) {
            Log.e(TAG, "startRinging: failed to start ring_4", e)
            player = null
        }
    }

    fun stopRinging() {
        try {
            player?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
                Log.d(TAG, "stopRinging: stopped and released")
            }
        } catch (e: Exception) {
            Log.e(TAG, "stopRinging: error", e)
        } finally {
            player = null
        }
    }
}
