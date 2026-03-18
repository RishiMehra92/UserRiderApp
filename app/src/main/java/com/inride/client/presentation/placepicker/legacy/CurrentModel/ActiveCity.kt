package com.inride.client.presentation.placepicker.legacy.CurrentModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ActiveCity {
    @SerializedName("city_id")
    @Expose
    var cityId: Int? = null

    @SerializedName("city_name")
    @Expose
    var cityName: String? = null

    @SerializedName("currency")
    @Expose
    var currency: String? = null

    @SerializedName("currency_symbol")
    @Expose
    var currencySymbol: String? = null

    @SerializedName("default_cities")
    @Expose
    var defaultCities: String? = null

    @SerializedName("region")
    @Expose
    var region: MutableList<Region?>? = null
}
