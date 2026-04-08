package com.inride.client.presentation.home.helper

import android.animation.ValueAnimator.AnimatorUpdateListener
import android.location.Location
import com.inride.client.core.util.AppLogger
import android.widget.TextView
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.inride.client.domain.models.driveNearby.AnimationCarUtils.carAnimator
import com.inride.client.core.common.ZoomIcon

class AnnimationHelper {
    private val logger = AppLogger.create<AnnimationHelper>()
    fun updateBusLocation(
        type: String?,
        pastLatLng: LatLng,
        newLatLng: LatLng,
        marker: Marker,
        tvLogs: TextView?
    ) {
        tvLogs!!.append("Type---" + type)
        val dist = FloatArray(1)
        Location.distanceBetween(
            pastLatLng.latitude,
            pastLatLng.longitude,
            newLatLng.latitude,
            newLatLng.longitude,
            dist
        )
        if ((dist[0] < 50)) {
            return
        }
        logger.d("Marker animation distance: ${dist[0]}")
        val valueAnimator = carAnimator()
        valueAnimator.addUpdateListener((AnimatorUpdateListener { va ->
            if (newLatLng != null && pastLatLng != null) {
                val multiplier = va.animatedFraction
                val nextLocation = LatLng(
                    multiplier.toDouble() * newLatLng.latitude + (1 - multiplier) * pastLatLng.latitude,
                    multiplier * newLatLng.longitude + (1 - multiplier) * pastLatLng.longitude
                )
                marker.position = nextLocation
                val rotation = ZoomIcon.getRotation(pastLatLng, nextLocation)
                if (!rotation.isNaN()) {
                    marker.rotation = rotation
                }
                marker.setAnchor(0.5f, 0.5f)
                marker.showInfoWindow()
            }
        }) as AnimatorUpdateListener)
        valueAnimator.start()
    }

}