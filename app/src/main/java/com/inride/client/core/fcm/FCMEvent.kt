package com.inride.client.core.fcm

/**
 * Event wrapper for FCM push notifications to be consumed via EventBus.
 */
data class FCMEvent(
    val data: Map<String, String>
)
