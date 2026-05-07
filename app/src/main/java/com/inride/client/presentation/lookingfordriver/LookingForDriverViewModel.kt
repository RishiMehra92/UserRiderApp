package com.inride.client.presentation.lookingfordriver

import android.content.Context
import com.inride.client.R
import com.inride.client.core.util.AppLogger
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseViewModel
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.inride.client.domain.models.FeedCommonResponse
import javax.inject.Inject
import com.inride.client.presentation.lookingfordriver.ui.LookingForDriverUiState
import com.inride.client.presentation.lookingfordriver.ui.LookingForDriverEvent

@HiltViewModel
class LookingForDriverViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : BaseViewModel() {

    private val logger = AppLogger.create<LookingForDriverViewModel>()

    private val _uiState = MutableStateFlow(LookingForDriverUiState())
    val uiState: StateFlow<LookingForDriverUiState> = _uiState.asStateFlow()

    private val _events = Channel<LookingForDriverEvent>(Channel.BUFFERED)
    val events: Flow<LookingForDriverEvent> = _events.receiveAsFlow()

    /**
     * Initialize from Preferences + intent data.
     * Call from Activity.onCreate() after reading session_id.
     */
    fun initialize(sessionId: String) {
        val dropAddress = Preferences.get(context, Preferences.KEY_DESTINATION_NAME)
        val sourceLat = Preferences.get(context, Preferences.KEY_SOURCE_LAT).toDoubleOrNull() ?: 0.0
        val sourceLng = Preferences.get(context, Preferences.KEY_SOURCE_LONG).toDoubleOrNull() ?: 0.0
        val destLat = Preferences.get(context, Preferences.KEY_DESTINATION_LAT).toDoubleOrNull() ?: 0.0
        val destLng = Preferences.get(context, Preferences.KEY_DESTINATION_LONG).toDoubleOrNull() ?: 0.0

        _uiState.update { current ->
            current.copy(
                dropAddress = dropAddress,
                sourceLatitude = sourceLat,
                sourceLongitude = sourceLng,
                destinationLatitude = destLat,
                destinationLongitude = destLng
            )
        }
    }

    fun onPolylineLoaded() {
        _uiState.update { it.copy(isPolylineLoading = false) }
    }

    fun showCancelDialog() {
        _uiState.update { it.copy(showCancelDialog = true) }
    }

    fun dismissCancelDialog() {
        _uiState.update { it.copy(showCancelDialog = false) }
    }

    /**
     * Calls the cancel ride API. On flag 112 → emits NavigateToHome.
     */
    fun cancelRide(sessionId: String) {
        if (!MyApplication.getInstance().isOnline()) {
            return
        }
        _uiState.update { it.copy(isCancelLoading = true, showCancelDialog = false) }

        viewModelScope.launch {
            try {
                val apiInterface = ApiClient.client.create(ApiInterface::class.java)
                val params = HashMap<String, String>().apply {
                    put("session_id", sessionId)
                    put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
                }
                HomeUtil().putDefaultParams(params)
                logger.i("cancelRide params: ${JSONObject(params as Map<*, *>)}")

                val call: Call<FeedCommonResponse> = apiInterface.cancelRide(params)
                call.enqueue(object : Callback<FeedCommonResponse> {
                    override fun onResponse(
                        call: Call<FeedCommonResponse>,
                        response: Response<FeedCommonResponse>
                    ) {
                        _uiState.update { it.copy(isCancelLoading = false) }
                        try {
                            val body = response.body() ?: return
                            when (body.flag) {
                                112 -> emitEvent(LookingForDriverEvent.NavigateToHome)
                                101, 401 -> emitEvent(LookingForDriverEvent.SessionExpired)
                                ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() ->
                                    emitEvent(LookingForDriverEvent.ShowSomethingWentWrong)
                                else -> emitEvent(LookingForDriverEvent.ShowSomethingWentWrong)
                            }
                        } catch (e: Exception) {
                            logger.e("cancelRide response error", e)
                            emitEvent(LookingForDriverEvent.ShowSomethingWentWrong)
                        }
                    }

                        override fun onFailure(call: Call<FeedCommonResponse>, t: Throwable) {
                            _uiState.update { it.copy(isCancelLoading = false) }
                            logger.e("cancelRide failure", t)
                            emitEvent(LookingForDriverEvent.ShowToast(context.getString(R.string.we_are_unable_to_process_your_request)))
                        }
                })
            } catch (e: Exception) {
                _uiState.update { it.copy(isCancelLoading = false) }
                logger.e("cancelRide exception", e)
                emitEvent(LookingForDriverEvent.ShowSomethingWentWrong)
            }
        }
    }

    private fun emitEvent(event: LookingForDriverEvent) {
        viewModelScope.launch {
            _events.send(event)
        }
    }
}
