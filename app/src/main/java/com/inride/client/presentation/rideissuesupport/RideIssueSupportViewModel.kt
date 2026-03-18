package com.inride.client.presentation.rideissuesupport

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inride.client.domain.models.SettleUserDebt
import com.inride.client.domain.models.ridedetails.RideHistoryDetails
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.RideIssueSupportRepository
import com.inride.client.data.remote.response.rideissue.RideIssueListModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Shared ViewModel for RideIssueSupport screens.
 */
@HiltViewModel
class RideIssueSupportViewModel @Inject constructor(
    private val repository: RideIssueSupportRepository
) : ViewModel() {

    // ── Get Ride Issue list ──
    private val _rideIssueState = MutableLiveData<BaseResult<RideIssueListModel>>()
    val rideIssueState: LiveData<BaseResult<RideIssueListModel>> = _rideIssueState

    fun getRideIssue(params: RequestTransactionHistoryModel) {
        _rideIssueState.value = BaseResult.Loading
        viewModelScope.launch {
            _rideIssueState.value = repository.getRideIssue(params)
        }
    }

    // ── Get Ride Details (for ticket_status) ──
    private val _rideDetailsState = MutableLiveData<BaseResult<RideHistoryDetails>>()
    val rideDetailsState: LiveData<BaseResult<RideHistoryDetails>> = _rideDetailsState

    fun getRideDetails(params: RequestTransactionHistoryModel) {
        _rideDetailsState.value = BaseResult.Loading
        viewModelScope.launch {
            _rideDetailsState.value = repository.getRideDetails(params)
        }
    }

    // ── Generate Support Ticket ──
    private val _supportTicketState = MutableLiveData<BaseResult<SettleUserDebt>>()
    val supportTicketState: LiveData<BaseResult<SettleUserDebt>> = _supportTicketState

    fun generateSupportTicket(params: Map<String, String>) {
        _supportTicketState.value = BaseResult.Loading
        viewModelScope.launch {
            _supportTicketState.value = repository.generateSupportTicket(params)
        }
    }
}
