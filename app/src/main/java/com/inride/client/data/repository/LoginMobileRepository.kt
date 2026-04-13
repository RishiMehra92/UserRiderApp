package com.inride.client.data.repository

import com.inride.client.domain.models.LoginResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import javax.inject.Inject

/**
 * Repository for LoginMobile screen.
 * Handles generate OTP API call via coroutines.
 */
class LoginMobileRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    /**
     * Generates login OTP for the given phone number.
     * Mirrors the old LoginMobileActivity.apiGenerateLoginOtp() call.
     */
    suspend fun generateLoginOtp(
        params: HashMap<String, String>
    ): BaseResult<LoginResponse> {
        return execute { apiServiceNew.generateLoginOtp(params) }
    }
}
