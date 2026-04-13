package com.inride.client.data.repository

import com.google.gson.JsonObject
import com.inride.client.domain.models.SettleUserDebt
import com.inride.client.domain.models.supportchat.SupportHistoryModel
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

/**
 * Repository for SupportChatActivity.
 * Wraps API calls for support ticket generation, chat history, and file upload.
 * Old ApiInterface/ApiClient remain UNTOUCHED.
 */
class SupportChatRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    suspend fun generateSupportTicket(params: Map<String, String>): BaseResult<SettleUserDebt> =
        execute { apiServiceNew.generateSupportTicket(params) }

    suspend fun getRideChat(
        params: Map<String, String>
    ): BaseResult<SupportHistoryModel> =
        execute { apiServiceNew.getRideChat(params) }

    suspend fun uploadVoiceNote(
        url: String,
        params: HashMap<String, RequestBody>,
        voiceNote: MultipartBody.Part
    ): BaseResult<JsonObject> =
        execute { apiServiceNew.uploadVoiceNote(url, params, voiceNote) }
}
