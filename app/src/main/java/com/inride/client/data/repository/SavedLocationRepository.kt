package com.inride.client.data.repository

import android.content.Context
import com.inride.client.domain.models.fetchaddress.FetchAddress
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Repository for saved-location API calls.
 * Mirrors old SavedLocationActivity network logic.
 */
class SavedLocationRepository @Inject constructor(
    @Suppress("UNUSED_PARAMETER")
    @ApplicationContext private val appContext: Context,
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    /** Fetches user saved addresses via /v8/customer/fetch_user_address */
    suspend fun fetchUserAddress(params: Map<String, String>): BaseResult<FetchAddress> =
        execute { apiServiceNew.fetchUserAddress(params) }
}
