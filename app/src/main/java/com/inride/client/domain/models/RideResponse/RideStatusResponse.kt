package com.inride.client.domain.models.RideResponse

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.inride.client.domain.models.verifyOTP.ActiveBid
import com.inride.client.domain.models.verifyOTP.MapPriority
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority

data class RideStatusResponse(
    @SerializedName("flag") @Expose var flag: Int? = null,
    @SerializedName("encryptData") @Expose var encryptData: String? = null,
    @SerializedName("last_engagement_info") @Expose var lastEngagementInfo: List<LastEngagementInfo>? = null,
    @SerializedName("fugu_channel_name") @Expose var fuguChannelName: String? = null,
    @SerializedName("fugu_channel_id") @Expose var fuguChannelId: String? = null,
    @SerializedName("fugu_tags") @Expose var fuguTags: List<String>? = null,
    @SerializedName("locale_texts") @Expose var localeTexts: String? = null,
    @SerializedName("mapPriority") @Expose var mapPriority: List<MapPriority>? = null,
    @SerializedName("reverseApiPriority") @Expose var reverseApiPriority: List<ReverseApiPriority>? = null,
    @SerializedName("searchPriority") @Expose var searchPriority: List<ReverseApiPriority>? = null,
    @SerializedName("last_ride") @Expose var lastRide: LastRide? = null,
    @SerializedName("feedback_info") @Expose var feedbackInfo: List<FeedbackInfo>? = null,
    @SerializedName("error") @Expose var error: String? = null,
    @SerializedName("message") @Expose var message: String? = null,

    // Session synchronization fields mirrored from UserCurrentStatus
    @SerializedName("session_id") @Expose var sessionId: Int? = null,
    @SerializedName("latitude") @Expose var latitude: Double? = null,
    @SerializedName("longitude") @Expose var longitude: Double? = null,
    @SerializedName("pickup_latitude") @Expose var pickupLatitude: Double? = null,
    @SerializedName("pickup_longitude") @Expose var pickupLongitude: Double? = null,
    @SerializedName("pickup_location_address") @Expose var pickupLocationAddress: String? = null,
    @SerializedName("op_drop_latitude") @Expose var opDropLatitude: Double? = null,
    @SerializedName("op_drop_longitude") @Expose var opDropLongitude: Double? = null,
    @SerializedName("drop_location_address") @Expose var dropLocationAddress: String? = null,
    @SerializedName("preferred_payment_mode") @Expose var preferredPaymentMode: Int? = null,
    @SerializedName("is_pooled") @Expose var isPooled: Int? = null,
    @SerializedName("start_time") @Expose var startTime: String? = null,
    @SerializedName("currency") @Expose var currency: String? = null,
    @SerializedName("bids") @Expose var bids: List<Any>? = null,
    @SerializedName("emergency_no") @Expose var emergencyNo: String? = null,
    @SerializedName("operator_id") @Expose var operatorId: Int? = null,
    @SerializedName("reverse_bid") @Expose var reverseBid: Int? = null,
    @SerializedName("reverse_bid_time_interval") @Expose var reverseBidTimeInterval: Int? = null,
    @SerializedName("rebooked_after_cancel") @Expose var rebooked_after_cancel: Int? = 0,
    @SerializedName("ride_type") @Expose var rideType: Int? = null,
    @SerializedName("gps_lock_status") @Expose var gpsLockStatus: Int? = null,
    @SerializedName("tip_amount") @Expose var tipAmount: Int? = null,
    @SerializedName("region_id") @Expose var regionId: Int? = null,
    @SerializedName("final_settled_fare") @Expose var finalSettledFare: Double? = null,
    @SerializedName("currentTime") @Expose var currentTime: String? = null,
    @SerializedName("operator_accept_time") @Expose var operatorAcceptTime: String? = null,
    @SerializedName("session_started") @Expose var sessionStarted: Int? = null,
    @SerializedName("fare_interval") @Expose var fare_interval: Double? = null,
    @SerializedName("max_fare") @Expose var max_fare: Double? = null,
    @SerializedName("min_fare") @Expose var min_fare: Double? = null,
    @SerializedName("customer_vat") @Expose var customer_vat: Int? = null,
    @SerializedName("payment_description") @Expose var payment_description: String? = null,
    @SerializedName("customer_ride_warning") @Expose var customer_ride_warning: String? = null,
    @SerializedName("activeBids") @Expose var activeBids: List<ActiveBid>? = null,
    @SerializedName("slot_matched") @Expose var slot_matched: Int? = null,
    @SerializedName("slot_hour") @Expose var slot_hour: Double? = null,
    @SerializedName("session_timer") @Expose var sessionTimer: Int? = null,
    @SerializedName("user_reallocation") @Expose var userReallocation: Int? = null,
    @SerializedName("sessionRequestTime") @Expose var sessionRequestTime: Int? = null,
    @SerializedName("updated_fare") @Expose var updatedFare: com.inride.client.domain.models.verifyOTP.UpdatedFare? = null
)
