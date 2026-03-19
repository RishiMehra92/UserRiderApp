package com.inride.client.domain.models.RideResponse

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class FareDetails(
    @SerializedName("id") @Expose var id: Int? = null,
    @SerializedName("fare_fixed") @Expose var fareFixed: Int? = null,
    @SerializedName("fare_per_km") @Expose var farePerKm: Double? = null,
    @SerializedName("fare_threshold_distance") @Expose var fareThresholdDistance: Int? = null,
    @SerializedName("fare_per_km_threshold_distance") @Expose var farePerKmThresholdDistance: Int? = null,
    @SerializedName("fare_per_km_after_threshold") @Expose var farePerKmAfterThreshold: Double? = null,
    @SerializedName("fare_per_km_before_threshold") @Expose var farePerKmBeforeThreshold: Double? = null,
    @SerializedName("fare_per_min") @Expose var farePerMin: Double? = null,
    @SerializedName("fare_threshold_time") @Expose var fareThresholdTime: Int? = null,
    @SerializedName("night_fare_applicable") @Expose var nightFareApplicable: Int? = null,
    @SerializedName("fare_per_waiting_min") @Expose var farePerWaitingMin: Double? = null,
    @SerializedName("fare_threshold_waiting_time") @Expose var fareThresholdWaitingTime: Int? = null,
    @SerializedName("type") @Expose var type: Int? = null,
    @SerializedName("accept_subsidy_threshold_distance") @Expose var acceptSubsidyThresholdDistance: Int? = null,
    @SerializedName("accept_subsidy_before_threshold") @Expose var acceptSubsidyBeforeThreshold: Int? = null,
    @SerializedName("accept_subsidy_after_threshold") @Expose var acceptSubsidyAfterThreshold: Int? = null,
    @SerializedName("fare_minimum") @Expose var fareMinimum: Double? = null,
    @SerializedName("accept_subsidy_threshold_time") @Expose var acceptSubsidyThresholdTime: Int? = null,
    @SerializedName("accept_subsidy_per_min") @Expose var acceptSubsidyPerMin: Int? = null,
    @SerializedName("cancellation_charges") @Expose var cancellationCharges: Double? = null,
    @SerializedName("cancel_threshold_distance") @Expose var cancelThresholdDistance: Int? = null,
    @SerializedName("cancel_threshold_time") @Expose var cancelThresholdTime: Int? = null,
    @SerializedName("fare_per_baggage") @Expose var farePerBaggage: Int? = null,
    @SerializedName("tax_percentage") @Expose var taxPercentage: Int? = null,
    @SerializedName("fixed_tax_value") @Expose var fixedTaxValue: Int? = null,
    @SerializedName("fare_per_xmin") @Expose var farePerXmin: Int? = null,
    @SerializedName("no_of_xmin") @Expose var noOfXmin: Int? = null,
    @SerializedName("cancellation_charges_after_driver_arrival") @Expose var cancellationChargesAfterDriverArrival: Int? = null,
    @SerializedName("driver_wait_time_after_arrival") @Expose var driverWaitTimeAfterArrival: Int? = null,
    @SerializedName("scheduled_ride_fare") @Expose var scheduledRideFare: Int? = null,
    @SerializedName("cancellation_subsidy_after_driver_arrival") @Expose var cancellationSubsidyAfterDriverArrival: Any? = null,
    @SerializedName("display_base_fare") @Expose var displayBaseFare: String? = null
)
