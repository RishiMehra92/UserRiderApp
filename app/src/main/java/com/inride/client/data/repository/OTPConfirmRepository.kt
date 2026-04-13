package com.inride.client.data.repository

import com.inride.client.domain.models.LoginResponse
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import javax.inject.Inject

/**
 * Repository for OTPConfirmScreen.
 * Handles resend OTP and verify OTP API calls via coroutines.
 * Old OTPConfirmScreen.java is NOT modified or deleted.
 */
class OTPConfirmRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    /**
     * Resends login OTP (same endpoint as LoginMobile).
     * Mirrors the old OTPConfirmScreen.apiGenerateLoginOtp() call.
     */
    suspend fun resendLoginOtp(
        params: HashMap<String, String>
    ): BaseResult<LoginResponse> {
        return execute { apiServiceNew.generateLoginOtp(params) }
    }

    /**
     * Verifies OTP for login.
     * Mirrors the old OTPConfirmScreen.apiLoginUsingOtp() call.
     */
    suspend fun verifyOtp(
        params: HashMap<String, String>
    ): BaseResult<VerifyOTPResponse> {
        return execute { apiServiceNew.verifyOtp(params) }
    }
}
