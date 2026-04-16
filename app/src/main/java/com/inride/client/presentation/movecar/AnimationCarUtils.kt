package com.inride.client.home.movecar

import android.animation.ValueAnimator
import android.location.Location
import android.util.Log
import android.view.animation.LinearInterpolator
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker

public  class AnimationCarUtils {

    fun polylineAnimator(): ValueAnimator {
        val valueAnimator = ValueAnimator.ofInt(0, 100)
        valueAnimator.interpolator = LinearInterpolator()
        valueAnimator.duration = 1500
        return valueAnimator
    }

    companion object {
        private val markerAnimators = HashMap<Marker, ValueAnimator>()

        @JvmStatic
        fun carAnimator(): ValueAnimator {
            val valueAnimator = ValueAnimator.ofFloat(0f, 1f)
            valueAnimator.duration = 1500 // Reduced from 7000ms for better responsiveness
            valueAnimator.interpolator = LinearInterpolator()
            return valueAnimator
        }

        @JvmStatic
        fun updateBusLocation(pastLatLng: LatLng, newLatLng: LatLng, marker: Marker) {
            // Cancel any ongoing animation for this marker to prevent "blinking" and "jumping"
            markerAnimators[marker]?.cancel()

            val dist = FloatArray(1)
            Location.distanceBetween(
                pastLatLng.latitude,
                pastLatLng.longitude,
                newLatLng.latitude,
                newLatLng.longitude,
                dist
            )

            // 5-meter threshold to allow detection of arrival adjustments but prevent stationary jitter
            if (dist[0] < 3) {
                return
            }

            val startPosition = marker.position
            val startRotation = marker.rotation
            val targetRotation = MapMovingCarUtils.getRotation(pastLatLng, newLatLng)

            if (targetRotation.isNaN()) return

            // Shortest path rotation (don't spin 350 degrees to get from 355 to 5)
            var normalizedTarget = targetRotation
            while (normalizedTarget - startRotation > 180) normalizedTarget -= 360f
            while (normalizedTarget - startRotation < -180) normalizedTarget += 360f

            val valueAnimator = carAnimator()
            markerAnimators[marker] = valueAnimator

            valueAnimator.addUpdateListener { va ->
                val multiplier = va.animatedFraction
                
                // Interpolate Position
                val nextLocation = LatLng(
                    multiplier.toDouble() * newLatLng.latitude + (1.0 - multiplier.toDouble()) * startPosition.latitude,
                    multiplier.toDouble() * newLatLng.longitude + (1.0 - multiplier.toDouble()) * startPosition.longitude
                )
                marker.position = nextLocation
                
                // Interpolate Rotation (Smooth transition)
                val nextRotation = startRotation + (multiplier * (normalizedTarget - startRotation))
                marker.rotation = nextRotation
                
                marker.setAnchor(0.5f, 0.5f)
            }
            
            valueAnimator.start()
        }

        /**
         * Fades the marker out, snaps to new location/rotation, and fades back in.
         * Used for large jumps or app resume to avoid "flying" across the map.
         */
        @JvmStatic
        fun animateFadeUpdate(newLatLng: LatLng, marker: Marker, targetRotation: Float) {
            markerAnimators[marker]?.cancel()

            val fadeOut = ValueAnimator.ofFloat(1f, 0f).apply {
                duration = 500
                interpolator = LinearInterpolator()
                addUpdateListener { marker.alpha = it.animatedValue as Float }
            }

            val fadeIn = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 500
                interpolator = LinearInterpolator()
                addUpdateListener { marker.alpha = it.animatedValue as Float }
            }

            fadeOut.addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    marker.position = newLatLng
                    if (!targetRotation.isNaN()) {
                        marker.rotation = targetRotation
                    }
                    marker.alpha = 0f
                    marker.setAnchor(0.5f, 0.5f)
                    fadeIn.start()
                }
            })

            fadeOut.start()
        }
    }



}