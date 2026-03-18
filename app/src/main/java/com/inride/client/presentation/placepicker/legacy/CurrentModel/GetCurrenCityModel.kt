package com.inride.client.presentation.placepicker.legacy.CurrentModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class GetCurrenCityModel {
    @SerializedName("active_city")
    @Expose
    var activeCity: MutableList<ActiveCity?>? = null

    @SerializedName("match_city")
    @Expose
    var matchCity: MatchCity? = null

    @SerializedName("flag")
    @Expose
    var flag: Int? = null

    @SerializedName("msg")
    @Expose
    var msg: String? = null

    @SerializedName("eta")
    @Expose
    var eta: Eta? = null

    @SerializedName("to_address_name")
    @Expose
    var toAddressName: String? = null

    @SerializedName("to_place_id")
    @Expose
    var toPlaceId: String? = null

    @SerializedName("from_address_name")
    @Expose
    var fromAddressName: String? = null

    @SerializedName("from_place_id")
    @Expose
    var fromPlaceId: String? = null

    @SerializedName("description")
    @Expose
    var description: String? = null
}
