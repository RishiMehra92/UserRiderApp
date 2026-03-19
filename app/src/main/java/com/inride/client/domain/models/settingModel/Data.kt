package com.inride.client.domain.models.settingModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Data(
    @SerializedName("side_menus") @Expose var sideMenus: List<SideMenu>? = null,
    @SerializedName("cancellation") @Expose var cancellation: Cancellation? = null,
    @SerializedName("mapKey") @Expose var mapKey: String? = null,
    @SerializedName("last_message") @Expose var last_message: String? = null,
    @SerializedName("un_read_message_count") @Expose var un_read_message_count: String? = null,
    @SerializedName("sharingUrl") @Expose var sharingUrl: String? = null,
    @SerializedName("cityData") @Expose var cityData: CityData? = null,
    @SerializedName("cancellation_alert") @Expose var cancellation_alert: Cancellation_alert? = null,
    @SerializedName("biddingText") @Expose var biddingText: BiddingText? = null,
    @SerializedName("regionImages") @Expose var regionImages: List<RegionImage>? = null,
    @SerializedName("city_hourly_rate_list") @Expose var cityHourlyRateList: List<CityHourlyRate>? = null
)
