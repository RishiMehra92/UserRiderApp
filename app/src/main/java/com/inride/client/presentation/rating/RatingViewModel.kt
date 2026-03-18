package com.inride.client.presentation.rating

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.inride.client.domain.models.FeedCommonResponse
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.RatingRepository
import com.inride.client.data.remote.request.RequestRideReasoneModel
import com.inride.client.data.remote.response.reasonModel.MoreReason
import com.inride.client.data.remote.response.reasonModel.ReasonListModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RatingViewModel @Inject constructor(
    private val repository: RatingRepository
) : BaseViewModel() {

    // ── Reasons ──────────────────────────────────────────────────
    private val _reasonsState = MutableLiveData<BaseResult<ReasonListModel>>()
    val reasonsState: LiveData<BaseResult<ReasonListModel>> = _reasonsState

    // ── Submit rating ────────────────────────────────────────────
    private val _ratingState = MutableLiveData<BaseResult<FeedCommonResponse>>()
    val ratingState: LiveData<BaseResult<FeedCommonResponse>> = _ratingState

    // ── Polyline update (fire-and-forget, but exposing state) ───
    private val _polylineState = MutableLiveData<BaseResult<com.google.gson.JsonObject>>()
    val polylineState: LiveData<BaseResult<com.google.gson.JsonObject>> = _polylineState

    // ── Local UI state ──────────────────────────────────────────
    private val _moreReasons = MutableLiveData<List<MoreReason>>(emptyList())
    val moreReasons: LiveData<List<MoreReason>> = _moreReasons

    private val _currentRating = MutableLiveData(0)
    val currentRating: LiveData<Int> = _currentRating

    fun setRating(rating: Int) {
        _currentRating.value = rating
    }

    // ── Fetch ride reasons ──────────────────────────────────────
    fun fetchRideReasons(accessToken: String, locale: String) {
        _reasonsState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            val request = RequestRideReasoneModel().apply {
                setAccess_token(accessToken)
                setLocale(locale)
                setDevice_type("0")
                setLogin_type("0")
            }
            val result = repository.getRideReason(request)
            _reasonsState.postValue(result)

            if (result is BaseResult.Success) {
                val data = result.data
                if (data.flag == 143) {
                    _moreReasons.postValue(data.data?.moreReasons.orEmpty())
                }
            }
        }
    }

    // ── Submit rating ────────────────────────────────────────────
    fun submitRating(params: Map<String, String>) {
        _ratingState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            val result = repository.rateTheDriver(params)
            _ratingState.postValue(result)
        }
    }

    // ── Update polyline (fire-and-forget) ────────────────────────
    fun updatePolyLine(params: Map<String, String>) {
        viewModelScope.launch(exceptionHandler) {
            val result = repository.updatePolyLine(params)
            _polylineState.postValue(result)
        }
    }

    /**
     * Collects selected feedback sub-items from the reason list.
     * Returns a Pair of (comma-separated reason texts, comma-separated reason IDs).
     */
    fun getSelectedFeedback(): Pair<String, String> {
        val reasons = _moreReasons.value.orEmpty()
        val texts = StringBuilder()
        val ids = StringBuilder()
        for (reason in reasons) {
            reason.iteam?.forEach { item ->
                if (item.isChecked) {
                    texts.append(",").append(item.reasonText)
                    ids.append(",").append(item.regionId)
                }
            }
        }
        return Pair(texts.toString(), ids.toString())
    }
}
