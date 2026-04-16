package com.inride.client.data.repository

import com.google.gson.JsonObject
import com.inride.client.presentation.wallet.AddCardModel
import com.inride.client.presentation.wallet.AmountModel.AmountListModel
import com.inride.client.presentation.wallet.CardItem
import com.inride.client.presentation.wallet.CardItemDelete
import com.inride.client.presentation.wallet.CardList
import com.inride.client.presentation.wallet.CheckUserM.UserCheckResponse
import com.inride.client.presentation.wallet.Fund.CardItemForPay
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.presentation.wallet.Transaction.Tmodel.TransactionModel
import com.inride.client.presentation.wallet.TransactionModel.TranModel
import com.inride.client.presentation.wallet.model.StripeCardResponse
import com.inride.client.presentation.wallet.payoutlist.PayloutListResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import javax.inject.Inject

class WalletRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    suspend fun fetchWalletBalance(params: Map<String, String>): BaseResult<JsonObject> {
        return execute { apiServiceNew.fetchWalletBalance(params) }
    }

    suspend fun getCardList(params: Map<String, String>): BaseResult<CardList> {
        return execute { apiServiceNew.getCardList(params) }
    }

    suspend fun addCards(params: CardItem): BaseResult<AddCardModel> {
        return execute { apiServiceNew.addCards(params) }
    }

    suspend fun deleteCardHyperpay(params: CardItemDelete): BaseResult<StripeCardResponse> {
        return execute { apiServiceNew.deleteCardHyperpay(params) }
    }

    suspend fun updatePaymentPreference(params: Map<String, String>): BaseResult<JsonObject> {
        return execute { apiServiceNew.updatePaymentPreference(params) }
    }

    suspend fun getTransactionID(params: Map<String, String>): BaseResult<JsonObject> {
        return execute { apiServiceNew.getTransactionID(params) }
    }

    suspend fun updatePayment(params: Map<String, String>): BaseResult<JsonObject> {
        return execute { apiServiceNew.updatePayment(params) }
    }

    suspend fun getTransactionHistory(params: RequestTransactionHistoryModel): BaseResult<TransactionModel> {
        return execute { apiServiceNew.getTransactionHistory(params) }
    }

    suspend fun getAmountList(params: Map<String, String>): BaseResult<AmountListModel> {
        return execute { apiServiceNew.getAmountList(params) }
    }

    suspend fun payCards(params: CardItemForPay): BaseResult<AddCardModel> {
        return execute { apiServiceNew.payCards(params) }
    }

    suspend fun checkUser(params: Map<String, String>): BaseResult<UserCheckResponse> {
        return execute { apiServiceNew.checkUser(params) }
    }

    suspend fun sendMoney(params: Map<String, String>): BaseResult<UserCheckResponse> {
        return execute { apiServiceNew.sendMoney(params) }
    }

    suspend fun requestMoney(params: Map<String, String>): BaseResult<UserCheckResponse> {
        return execute { apiServiceNew.requestMoney(params) }
    }

    suspend fun getTransactionList(params: Map<String, String>): BaseResult<TranModel> {
        return execute { apiServiceNew.getTransactionList(params) }
    }

    suspend fun payoutListing(params: Map<String, String>): BaseResult<PayloutListResponse> {
        return execute { apiServiceNew.payoutListing(params) }
    }

    suspend fun requestPayout(params: Map<String, String>): BaseResult<JsonObject> {
        return execute { apiServiceNew.requestPayout(params) }
    }

    suspend fun startBid(params: Map<String, String>): BaseResult<JsonObject> {
        return execute { apiServiceNew.startBid(params) }
    }
}
