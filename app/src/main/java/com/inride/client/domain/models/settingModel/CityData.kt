package com.inride.client.domain.models.settingModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class CityData(
    @SerializedName("city_id") @Expose var cityId: Int? = null,
    @SerializedName("city_name") @Expose var cityName: String? = null,
    @SerializedName("currency") @Expose var currency: String? = null,
    @SerializedName("currency_symbol") @Expose var currencySymbol: String? = null,
    @SerializedName("customer_support_number") @Expose var customer_support_number: String? = null,
    @SerializedName("whatApp_chat_number") @Expose var whatApp_chat_number: String? = null,
    @SerializedName("social_links") @Expose var social_links: String? = null
)
