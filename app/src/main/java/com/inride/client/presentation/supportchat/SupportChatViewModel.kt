package com.inride.client.presentation.supportchat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.inride.client.Models.SettleUserDebt
import com.inride.client.Models.supportchat.SupportHistoryModel
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.SupportChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

/**
 * ViewModel for SupportChatActivityNew.
 * Manages LiveData states for support ticket, chat history, and file upload.
 */
@HiltViewModel
class SupportChatViewModel @Inject constructor(
    private val repository: SupportChatRepository
) : ViewModel() {

    // ─────────────────── Generate Support Ticket ───────────────────
    private val _supportTicketState = MutableLiveData<BaseResult<SettleUserDebt>>()
    val supportTicketState: LiveData<BaseResult<SettleUserDebt>> = _supportTicketState

    fun generateSupportTicket(params: Map<String, String>) {
        _supportTicketState.value = BaseResult.Loading
        viewModelScope.launch {
            _supportTicketState.value = repository.generateSupportTicket(params)
        }
    }

    // ─────────────────── Chat History ───────────────────
    private val _chatHistoryState = MutableLiveData<BaseResult<SupportHistoryModel>>()
    val chatHistoryState: LiveData<BaseResult<SupportHistoryModel>> = _chatHistoryState

    fun getRideChat(url: String, params: Map<String, String>) {
        _chatHistoryState.value = BaseResult.Loading
        viewModelScope.launch {
            _chatHistoryState.value = repository.getRideChat(url, params)
        }
    }

    // ─────────────────── Upload Voice/Image ───────────────────
    private val _uploadState = MutableLiveData<BaseResult<JsonObject>>()
    val uploadState: LiveData<BaseResult<JsonObject>> = _uploadState

    fun uploadVoiceNote(
        url: String,
        params: HashMap<String, RequestBody>,
        voiceNote: MultipartBody.Part
    ) {
        _uploadState.value = BaseResult.Loading
        viewModelScope.launch {
            _uploadState.value = repository.uploadVoiceNote(url, params, voiceNote)
        }
    }
}
