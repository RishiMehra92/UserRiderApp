package com.inride.client.data.repository

import com.inride.client.domain.models.rideHistory.RideHistoryModel
import com.inride.client.domain.models.ridedetails.RideHistoryDetails
import com.inride.client.presentation.ridehistory.UpcomingRideResponse
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import javax.inject.Inject

class RideHistoryRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    suspend fun getRecentRides(
        params: RequestTransactionHistoryModel
    ): BaseResult<RideHistoryModel> {
        return execute { apiServiceNew.getRecentRides(params) }
    }

    suspend fun getUpcomingRides(
        params: RequestTransactionHistoryModel
    ): BaseResult<UpcomingRideResponse> {
        return execute { apiServiceNew.upcomingRides(params) }
    }

    suspend fun getRideDetails(
        params: RequestTransactionHistoryModel
    ): BaseResult<RideHistoryDetails> {
        return execute { apiServiceNew.getRideDetails(params) }
    }

    suspend fun deleteScheduleRide(
        params: Map<String, String>
    ): BaseResult<UpcomingRideResponse> {
        return execute { apiServiceNew.deleteScheduleRide(params) }
    }
}
