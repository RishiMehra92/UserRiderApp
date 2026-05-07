package com.inride.client.domain.models.startbid

data class RideRequestDriverList(
    var driverName: String = "",
    var driverImage: String = "",
    var pickupDistance: String = "",
    var model: String = "",
    var pickupTime: String = "",
    var provider_name: String = "",
    var year: Int = 0,
    var total_ride_taken: Int = 0,
    var brand: String = "",
    var driverActualTimer: Int = 0,
    var driverTimer: Int = 0,
    var driverID: Long = 0L,
    var driverFare: Double = 0.0,
    var rating: Double = 0.0,
    var isAcceptclick: Boolean = false,
    var isSamePrice: Boolean = false,
    var receivedAt: Long = 0L
)
