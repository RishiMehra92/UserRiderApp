package com.inride.client.presentation.wallet.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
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
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val repository: WalletRepository
) : BaseViewModel() {

    // ── Wallet Balance ──
    private val _walletBalanceState = MutableLiveData<BaseResult<JsonObject>>()
    val walletBalanceState: LiveData<BaseResult<JsonObject>> = _walletBalanceState

    fun fetchWalletBalance(params: Map<String, String>) {
        _walletBalanceState.value = BaseResult.Loading
        viewModelScope.launch {
            _walletBalanceState.value = repository.fetchWalletBalance(params)
        }
    }

    // ── Card List ──
    private val _cardListState = MutableLiveData<BaseResult<CardList>>()
    val cardListState: LiveData<BaseResult<CardList>> = _cardListState

    fun getCardList(params: Map<String, String>) {
        _cardListState.value = BaseResult.Loading
        viewModelScope.launch {
            _cardListState.value = repository.getCardList(params)
        }
    }

    // ── Add Cards ──
    private val _addCardsState = MutableLiveData<BaseResult<AddCardModel>>()
    val addCardsState: LiveData<BaseResult<AddCardModel>> = _addCardsState

    fun addCards(params: CardItem) {
        _addCardsState.value = BaseResult.Loading
        viewModelScope.launch {
            _addCardsState.value = repository.addCards(params)
        }
    }

    // ── Delete Card ──
    private val _deleteCardState = MutableLiveData<BaseResult<StripeCardResponse>>()
    val deleteCardState: LiveData<BaseResult<StripeCardResponse>> = _deleteCardState

    fun deleteCardHyperpay(params: CardItemDelete) {
        _deleteCardState.value = BaseResult.Loading
        viewModelScope.launch {
            _deleteCardState.value = repository.deleteCardHyperpay(params)
        }
    }

    // ── Update Payment Preference ──
    private val _updatePaymentPrefState = MutableLiveData<BaseResult<JsonObject>>()
    val updatePaymentPrefState: LiveData<BaseResult<JsonObject>> = _updatePaymentPrefState

    fun updatePaymentPreference(params: Map<String, String>) {
        _updatePaymentPrefState.value = BaseResult.Loading
        viewModelScope.launch {
            _updatePaymentPrefState.value = repository.updatePaymentPreference(params)
        }
    }

    // ── Transaction ID ──
    private val _transactionIdState = MutableLiveData<BaseResult<JsonObject>>()
    val transactionIdState: LiveData<BaseResult<JsonObject>> = _transactionIdState

    fun getTransactionID(params: Map<String, String>) {
        _transactionIdState.value = BaseResult.Loading
        viewModelScope.launch {
            _transactionIdState.value = repository.getTransactionID(params)
        }
    }

    // ── Update Payment ──
    private val _updatePaymentState = MutableLiveData<BaseResult<JsonObject>>()
    val updatePaymentState: LiveData<BaseResult<JsonObject>> = _updatePaymentState

    fun updatePayment(params: Map<String, String>) {
        _updatePaymentState.value = BaseResult.Loading
        viewModelScope.launch {
            _updatePaymentState.value = repository.updatePayment(params)
        }
    }

    // ── Wallet Transactions ──
    private val _walletTransactionsState = MutableLiveData<BaseResult<TransactionModel>>()
    val walletTransactionsState: LiveData<BaseResult<TransactionModel>> = _walletTransactionsState

    fun getTransactionHistory(params: RequestTransactionHistoryModel) {
        _walletTransactionsState.value = BaseResult.Loading
        viewModelScope.launch {
            _walletTransactionsState.value = repository.getTransactionHistory(params)
        }
    }

    // ── Amount List ──
    private val _amountListState = MutableLiveData<BaseResult<AmountListModel>>()
    val amountListState: LiveData<BaseResult<AmountListModel>> = _amountListState

    fun getAmountList(params: Map<String, String>) {
        _amountListState.value = BaseResult.Loading
        viewModelScope.launch {
            _amountListState.value = repository.getAmountList(params)
        }
    }

    // ── Pay Cards ──
    private val _payCardsState = MutableLiveData<BaseResult<AddCardModel>>()
    val payCardsState: LiveData<BaseResult<AddCardModel>> = _payCardsState

    fun payCards(params: CardItemForPay) {
        _payCardsState.value = BaseResult.Loading
        viewModelScope.launch {
            _payCardsState.value = repository.payCards(params)
        }
    }

    // ── Check User ──
    private val _checkUserState = MutableLiveData<BaseResult<UserCheckResponse>>()
    val checkUserState: LiveData<BaseResult<UserCheckResponse>> = _checkUserState

    fun checkUser(params: Map<String, String>) {
        _checkUserState.value = BaseResult.Loading
        viewModelScope.launch {
            _checkUserState.value = repository.checkUser(params)
        }
    }

    // ── Send Money ──
    private val _sendMoneyState = MutableLiveData<BaseResult<UserCheckResponse>>()
    val sendMoneyState: LiveData<BaseResult<UserCheckResponse>> = _sendMoneyState

    fun sendMoney(params: Map<String, String>) {
        _sendMoneyState.value = BaseResult.Loading
        viewModelScope.launch {
            _sendMoneyState.value = repository.sendMoney(params)
        }
    }

    // ── Request Money ──
    private val _requestMoneyState = MutableLiveData<BaseResult<UserCheckResponse>>()
    val requestMoneyState: LiveData<BaseResult<UserCheckResponse>> = _requestMoneyState

    fun requestMoney(params: Map<String, String>) {
        _requestMoneyState.value = BaseResult.Loading
        viewModelScope.launch {
            _requestMoneyState.value = repository.requestMoney(params)
        }
    }

    // ── Transfer History / Transaction List ──
    private val _transactionListState = MutableLiveData<BaseResult<TranModel>>()
    val transactionListState: LiveData<BaseResult<TranModel>> = _transactionListState

    fun getTransactionList(params: Map<String, String>) {
        _transactionListState.value = BaseResult.Loading
        viewModelScope.launch {
            _transactionListState.value = repository.getTransactionList(params)
        }
    }

    // ── Payout Listing ──
    private val _payoutListState = MutableLiveData<BaseResult<PayloutListResponse>>()
    val payoutListState: LiveData<BaseResult<PayloutListResponse>> = _payoutListState

    fun payoutListing(params: Map<String, String>) {
        _payoutListState.value = BaseResult.Loading
        viewModelScope.launch {
            _payoutListState.value = repository.payoutListing(params)
        }
    }

    // ── Request Payout ──
    private val _requestPayoutState = MutableLiveData<BaseResult<JsonObject>>()
    val requestPayoutState: LiveData<BaseResult<JsonObject>> = _requestPayoutState

    fun requestPayout(params: Map<String, String>) {
        _requestPayoutState.value = BaseResult.Loading
        viewModelScope.launch {
            _requestPayoutState.value = repository.requestPayout(params)
        }
    }

    // ── Start Bid (from PayActivity after wallet recharge) ──
    private val _startBidState = MutableLiveData<BaseResult<JsonObject>>()
    val startBidState: LiveData<BaseResult<JsonObject>> = _startBidState

    fun startBid(params: Map<String, String>) {
        _startBidState.value = BaseResult.Loading
        viewModelScope.launch {
            _startBidState.value = repository.startBid(params)
        }
    }
}
