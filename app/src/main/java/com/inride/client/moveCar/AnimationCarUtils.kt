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
        @JvmStatic
        fun carAnimator(): ValueAnimator {
            val valueAnimator = ValueAnimator.ofFloat(0f, 1f)
            valueAnimator.duration = 7000
            valueAnimator.interpolator = LinearInterpolator()
            return valueAnimator
        }

        @JvmStatic
        fun updateBusLocation(pastLatLng: LatLng, newLatLng: LatLng, marker: Marker) {

            Log.d("MAPSLOCATIONNN", "Distance" + pastLatLng.latitude+","+pastLatLng.longitude + "=="+newLatLng.latitude+","+newLatLng.longitude);


            val dist = FloatArray(1)

            Location.distanceBetween(
                pastLatLng.latitude,
                pastLatLng.longitude,
                newLatLng.latitude,
                newLatLng.longitude,
                dist
            )

            if (dist[0] < 30) {
                return
            }

            Log.d("MAPS", "Distance" + dist[0]);
            val valueAnimator = carAnimator()
            valueAnimator.addUpdateListener { va ->
                if (newLatLng != null && pastLatLng != null) {
                    val multiplier = va.animatedFraction
                    val nextLocation = LatLng(
                        multiplier * newLatLng.latitude + (1 - multiplier) * pastLatLng.latitude,
                        multiplier * newLatLng.longitude + (1 - multiplier) * pastLatLng.longitude
                    )
                    marker.position = nextLocation
                    val rotation = MapMovingCarUtils.getRotation(pastLatLng, nextLocation)

                    if (!rotation.isNaN()) {
                        marker.rotation = rotation
                    }
                    marker.setAnchor(0.5f, 0.5f)
                    //animateCamera(nextLocation)
                }
            }

            /*valueAnimator.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator?) {
                    // done
                    if (newLatLng != null && pastLatLng != null) {
                        val rotation = MapMovingCarUtils.getRotation(pastLatLng, newLatLng)
                        if (!rotation.isNaN()) {
                            marker.rotation = rotation
                        }
                     }
                }
            })*/
            valueAnimator.start()

        }
    }



}