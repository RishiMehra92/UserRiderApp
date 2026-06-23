package com.inride.client.core.network.call.api

import android.content.Context
import android.util.Log
import com.inride.client.domain.call.entity.ActiveCallResponse
import com.inride.client.domain.call.entity.TurnCredentialsResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.common.Preferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CallRepository @Inject constructor(
    private val api: ApiInterface,
    @ApplicationContext private val context: Context
) {

    suspend fun getTurnCredentials(): Result<TurnCredentialsResponse> = withContext(Dispatchers.IO) {
        try {
            val token = Preferences.get(context, Preferences.ACCESS_TOKEN) ?: ""
            val userId = Preferences.get(context, Preferences.KEY_USER_ID) ?: ""
            val bodyObj = com.google.gson.JsonObject().apply {
                addProperty("customer_id", userId)
            }
            val response = api.getTurnCredentials(token, bodyObj)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty body"))
            } else {
                Result.failure(Exception("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Log.e("CallRepository", "getTurnCredentials failed", e)
            Result.failure(e)
        }
    }

    suspend fun getActiveCall(engagementId: String): Result<ActiveCallResponse> = withContext(Dispatchers.IO) {
        try {
            val token = Preferences.get(context, Preferences.ACCESS_TOKEN) ?: ""
            val userId = Preferences.get(context, Preferences.KEY_USER_ID) ?: ""
            val response = api.getActiveCall(engagementId, token, userId)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty body"))
            } else {
                Result.failure(Exception("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Log.e("CallRepository", "getActiveCall failed", e)
            Result.failure(e)
        }
    }
}
