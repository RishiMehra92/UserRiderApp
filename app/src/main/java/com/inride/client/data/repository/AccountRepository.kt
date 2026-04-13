package com.inride.client.data.repository

import com.inride.client.presentation.auth.account.ProfileModel
import com.inride.client.domain.models.LogouResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import javax.inject.Inject

/**
 * Repository for Account screen API calls.
 * Handles logout, delete account, and profile reload.
 */
class AccountRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    suspend fun logoutUser(params: Map<String, String>): BaseResult<LogouResponse> {
        return execute { apiServiceNew.logoutUser(params) }
    }

    suspend fun deleteAccount(params: Map<String, String>): BaseResult<LogouResponse> {
        return execute { apiServiceNew.deleteAccount(params) }
    }

    suspend fun reloadMyProfile(params: Map<String, String>): BaseResult<ProfileModel> {
        return execute { apiServiceNew.reloadMyProfile(params) }
    }
}
