package com.inride.client.data.repository

import com.google.gson.JsonObject
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import javax.inject.Inject

/**
 * Repository for Add Place (save address) API calls.
 * Mirrors old AddPlaceActivity network logic.
 */
class AddPlaceRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    /** Saves a new address via /v8/customer/save_address */
    suspend fun addSavedLocation(params: Map<String, String>): BaseResult<JsonObject> {
        return execute { apiServiceNew.addSavedLocation(params) }
    }
}
