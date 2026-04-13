package com.inride.client.data.repository

import com.inride.client.domain.models.SettleUserDebt
import com.inride.client.domain.models.ridedetails.RideHistoryDetails
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.data.remote.response.rideissue.RideIssueListModel
import javax.inject.Inject


class RideIssueSupportRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    suspend fun getRideIssue(
        params: RequestTransactionHistoryModel
    ): BaseResult<RideIssueListModel> = execute { apiServiceNew.getRideIssue(params) }

    suspend fun getRideDetails(
        params: RequestTransactionHistoryModel
    ): BaseResult<RideHistoryDetails> = execute { apiServiceNew.getRideDetails(params) }

    suspend fun generateSupportTicket(
        params: Map<String, String>
    ): BaseResult<SettleUserDebt> = execute { apiServiceNew.generateSupportTicket(params) }
}
