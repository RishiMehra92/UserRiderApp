package com.inride.client.core.network.call.api

import com.inride.client.domain.call.entity.ActiveCallResponse
import com.inride.client.domain.call.entity.TurnCredentialsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CallApi {

    @POST("v8/call/turn-credentials")
    suspend fun getTurnCredentials(): Response<TurnCredentialsResponse>

    @GET("call/active/{engagement_id}")
    suspend fun getActiveCall(@Path("engagement_id") engagementId: String): Response<ActiveCallResponse>
}
