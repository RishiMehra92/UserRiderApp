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
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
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
    /**
     * Loads ride reasons with a two-level cache strategy:
     *
     *   L1 (process-lifetime companion) — instant, no I/O
     *   L2 (SharedPreferences disk, 24h TTL) — fast parse, no network
     *   Network — only when both caches miss
     *
     * The shimmer is only shown when the screen first opens with no cached
     * data available. For warm caches the coroutine resolves in the very
     * next Main-thread iteration so the shimmer is imperceptible or absent.
     *
     * A silent background refresh fires when the disk cache is older than 12h
     * (half the 24h TTL) so the data stays fresh without interrupting the user.
     */
    fun fetchRideReasons(accessToken: String, locale: String) {
        val request = RequestRideReasoneModel().apply {
            setAccess_token(accessToken)
            setLocale(locale)
            setDevice_type("0")
            setLogin_type("0")
        }

        // Show loading shimmer only when no reasons are available yet.
        // If the repository's L1 companion cache is warm the coroutine below
        // will post Success on the very next Main-thread turn — the shimmer
        // will be visible for at most one frame.
        if (_moreReasons.value.isNullOrEmpty()) {
            _reasonsState.value = BaseResult.Loading
        }

        viewModelScope.launch(exceptionHandler) {
            val result = repository.getRideReason(request)

            when (result) {
                is BaseResult.Success -> {
                    _reasonsState.postValue(result)
                    if (result.data.flag == 143) {
                        _moreReasons.postValue(result.data.data?.moreReasons.orEmpty())
                    }
                    // Silently refresh if the disk cache is getting stale (>12h old).
                    // We intentionally do NOT update the UI from the background refresh
                    // — the user might already be tapping reasons when it completes.
                    if (repository.isDiskCacheStale(locale)) {
                        launch(exceptionHandler) {
                            repository.refreshRideReasonsInBackground(request)
                        }
                    }
                }
                is BaseResult.Error -> _reasonsState.postValue(result)
                is BaseResult.Loading -> { /* repository does not emit Loading */ }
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

    /**
     * Fire-and-forget variant of [submitRating].
     *
     * Launches on [GlobalScope] so the API call survives after the Activity
     * calls [finish()] and [viewModelScope] is subsequently cancelled.
     * The caller is responsible for navigating away before or immediately
     * after invoking this — no result is posted back to the UI.
     */
    @OptIn(DelicateCoroutinesApi::class)
    fun submitRatingFireAndForget(params: Map<String, String>) {
        GlobalScope.launch(Dispatchers.IO) {
            try {
                repository.rateTheDriver(params)
            } catch (e: Exception) {
                // Silent — user is already on the next screen
            }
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
     * Fire-and-forget variant of [updatePolyLine].
     * Launched on [GlobalScope] so it completes even after the Activity finishes.
     */
    @OptIn(DelicateCoroutinesApi::class)
    fun updatePolyLineFireAndForget(params: Map<String, String>) {
        GlobalScope.launch(Dispatchers.IO) {
            try {
                repository.updatePolyLine(params)
            } catch (e: Exception) {
                // Silent — best-effort polyline update
            }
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

    /**
     * Clears the selected state from all feedback items.
     * This resets the in-memory cache so the next ride starts with clean state.
     */
    fun clearSelectedFeedback() {
        _moreReasons.value?.forEach { reason ->
            reason.iteam?.forEach { item ->
                item.isChecked = false
            }
        }
    }
}
