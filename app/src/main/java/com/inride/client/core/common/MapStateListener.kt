package com.inride.client.core.common

import android.app.Activity
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.CameraPosition
import java.util.Timer
import java.util.TimerTask

abstract class MapStateListener(
    private val mMap: GoogleMap,
    touchableMapFragment: TouchableMapFragment,
    private val mActivity: Activity
) {

    private var mMapTouched = false
    private var mMapSettled = false
    private var mTimer: Timer? = null
    private var mLastPosition: CameraPosition? = null

    companion object {
        private const val SETTLE_TIME = 500L
    }

    init {
        mMap.setOnCameraChangeListener { cameraPosition ->
            unsettleMap()
            if (!mMapTouched) {
                runSettleTimer()
            }
        }

        touchableMapFragment.setTouchListener(object : TouchableWrapper.OnTouchListener {
            override fun onTouch() {
                touchMap()
                unsettleMap()
            }

            override fun onRelease() {
                releaseMap()
                runSettleTimer()
            }
        })
    }

    private fun updateLastPosition() {
        mActivity.runOnUiThread {
            mLastPosition = mMap.cameraPosition
        }
    }

    private fun runSettleTimer() {
        updateLastPosition()

        mTimer?.cancel()
        mTimer?.purge()

        mTimer = Timer()
        mTimer?.schedule(object : TimerTask() {
            override fun run() {
                mActivity.runOnUiThread {
                    val currentPosition = mMap.cameraPosition
                    if (currentPosition == mLastPosition) {
                        settleMap()
                    }
                }
            }
        }, SETTLE_TIME)
    }

    @Synchronized
    private fun releaseMap() {
        if (mMapTouched) {
            mMapTouched = false
            onMapReleased()
        }
    }

    private fun touchMap() {
        if (!mMapTouched) {
            mTimer?.cancel()
            mTimer?.purge()
            mMapTouched = true
            onMapTouched()
        }
    }

    fun unsettleMap() {
        if (mMapSettled) {
            mTimer?.cancel()
            mTimer?.purge()
            mMapSettled = false
            mLastPosition = null
            onMapUnsettled()
        }
    }

    fun settleMap() {
        if (!mMapSettled) {
            mMapSettled = true
            onMapSettled()
        }
    }

    abstract fun onMapTouched()
    abstract fun onMapReleased()
    abstract fun onMapUnsettled()
    abstract fun onMapSettled()
}
