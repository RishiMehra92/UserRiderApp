package com.inride.client.data.repository

import com.inride.client.domain.models.LogouResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.data.remote.ApiServiceNew
import javax.inject.Inject

/**
 * Repository for email verification API calls.
 * Uses the new suspend-based ApiServiceNew.
 */
class VerifyEmailRepository @Inject constructor(
    private val apiServiceNew: ApiServiceNew
) : BaseRepository() {

    suspend fun sendVerifyEmail(
        accessToken: String,
        email: String,
        locale: String,
        operatorToken: String
    ): BaseResult<LogouResponse> {
        val params = mapOf(
            "access_token" to accessToken,
            "email" to email,
            "locale" to locale,
            "operator_token" to operatorToken
        )
        return execute { apiServiceNew.sendVerifyEmail(params) }
    }
}
