package com.inride.client.data.repository

import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import javax.inject.Inject

/**
 * Repository for SignupEmailActivity.
 * Handles signup (update_user_profile) and login_using_access_token API calls.
 * Old SignupEmailActivity.java is NOT modified or deleted.
 */
class SignupRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    /**
     * Calls signup / update_user_profile API.
     * Mirrors the old SignupEmailActivity.callApisignUp() call.
     */
    suspend fun signUp(
        params: HashMap<String, String>
    ): BaseResult<VerifyOTPResponse> {
        return execute { apiServiceNew.callSignUpApi(params) }
    }

    /**
     * Calls login_using_access_token API.
     * Mirrors the old SignupEmailActivity.callApiLoginAccessToken() call.
     */
    suspend fun loginUsingAccessToken(
        params: HashMap<String, String>
    ): BaseResult<VerifyOTPResponse> {
        return execute { apiServiceNew.loginUsingAccessToken(params) }
    }
}
