package com.inride.client.presentation.home.helper

import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivityNew

class SearchAutocompleteHelper(private val activity: HomeActivityNew) {

    fun filterSearchAutocompleteApi(searchKey: String, sourceType: String) {
        val seqData = Preferences.get(activity, Preferences.KEY_SEARCH_SEQUANCE)
        android.util.Log.d("WhereToCompose", "filterSearchAutocompleteApi: key='$searchKey', type=$sourceType, seqData.empty=${seqData.isEmpty()}")
        if (seqData.isEmpty()) return

        try {
            val type: java.lang.reflect.Type =
                object : TypeToken<ArrayList<ReverseApiPriority?>>() {}.type
            val priorities = Gson().fromJson<ArrayList<ReverseApiPriority?>>(seqData, type)
            if (priorities.isNullOrEmpty()) {
                android.util.Log.d("WhereToCompose", "filterSearchAutocompleteApi: priorities is null or empty")
                return
            }

            val mapName = priorities[0]?.mapName
            val baseUrl = priorities[0]?.info?.url
            android.util.Log.d("WhereToCompose", "filterSearchAutocompleteApi: mapName=$mapName, baseUrl=$baseUrl")

            when {
                mapName.equals("ONPREMISES", true) ->
                    activity.apiHelper.callSearchOpenPremises(0, priorities, baseUrl + searchKey, sourceType)

                mapName.equals("GOOGLE", true) -> {
                    val lat = Preferences.get(activity, Preferences.KEY_LATITUDE)
                    val lng = Preferences.get(activity, Preferences.KEY_LONGITUDE)
                    val lang = Preferences.get(activity, Preferences.KEY_LANGUAGE)
                    val key = Preferences.get(activity, Preferences.KEY_GOOGLE_MAP_KEY)
                    android.util.Log.d("WhereToCompose", "filterSearchAutocompleteApi: calling Google autocomplete")
                    activity.apiHelper.callGoogleMapAutoComplete(
                        0, priorities,
                        "${baseUrl}input=$searchKey&location=$lat,$lng&radius=100&language=$lang&key=$key",
                        sourceType
                    )
                }

                mapName.equals("SELFSERVER", true) -> {
                    android.util.Log.d("WhereToCompose", "filterSearchAutocompleteApi: calling SelfServer search")
                    activity.apiHelper.callSearchSelfServer(0, priorities, baseUrl + searchKey, sourceType)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("WhereToCompose", "filterSearchAutocompleteApi error", e)
            e.printStackTrace()
        }
    }
}
