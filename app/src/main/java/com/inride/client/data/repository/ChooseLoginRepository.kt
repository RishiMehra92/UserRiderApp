package com.inride.client.data.repository

import com.google.gson.JsonObject
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import javax.inject.Inject

/**
 * Repository for ChooseLogin screen.
 * Fetches operator settings (dynamic image, labels) from the server.
 */
class ChooseLoginRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    /**
     * Fetches operator settings for the choose login screen.
     * Mirrors the old ChooseLoginActivity.callDynamicImage() API call.
     */
    suspend fun getOperatingSetting(
        locale: String,
        latitude: String,
        longitude: String
    ): BaseResult<JsonObject> {
        return execute { apiServiceNew.getOperatingSetting(locale, latitude, longitude) }
    }
}
