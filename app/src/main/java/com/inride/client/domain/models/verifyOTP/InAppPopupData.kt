package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.google.gson.JsonElement
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class InAppPopupData(
    @SerializedName("popup_type") @Expose var popupType: String? = null,
    @SerializedName("popup_colur_code") @Expose var popupColorCode: String? = null,
    @SerializedName("title") @Expose var title: String? = null,
    @SerializedName("popup_description_en") @Expose var popupDescriptionEn: String? = null,
    @SerializedName("popup_description_ar") @Expose var popupDescriptionAr: String? = null,
    @SerializedName("popup_data") @Expose var popupDataElement: JsonElement? = null,
    @SerializedName("updated_at") @Expose var updatedAt: String? = null
) {
    val popupData: List<StoriesData>?
        get() {
            try {
                if (popupDataElement == null || popupDataElement!!.isJsonNull) {
                    return null
                }
                if (popupDataElement!!.isJsonArray) {
                    val type = object : TypeToken<List<StoriesData>>() {}.type
                    val list = Gson().fromJson<List<StoriesData>>(popupDataElement, type)
                    return list
                }
                if (popupDataElement!!.isJsonPrimitive && popupDataElement!!.asJsonPrimitive.isString) {
                    val str = popupDataElement!!.asString
                    if (str.isBlank()) return emptyList()
                    val type = object : TypeToken<List<StoriesData>>() {}.type
                    val list = Gson().fromJson<List<StoriesData>>(str, type)
                    return list
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return emptyList()
        }
}
