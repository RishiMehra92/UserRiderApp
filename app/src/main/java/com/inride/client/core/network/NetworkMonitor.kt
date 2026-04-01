package com.inride.client.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Possible network UI states. */
enum class NetworkState {
    /** Device is online (normal). */
    CONNECTED,
    /** Device has no internet. */
    DISCONNECTED,
    /** Internet just restored — show green "Back Online" for 3 seconds. */
    BACK_ONLINE
}

/**
 * Singleton that monitors network connectivity and exposes a [StateFlow]
 * that any Activity / Composable can collect.
 *
 * Call [init] once from Application.onCreate().
 */
object NetworkMonitor {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _isConnected = MutableStateFlow(true)
    /** Raw connectivity boolean. */
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _networkState = MutableStateFlow(NetworkState.CONNECTED)
    /** UI-friendly state including the 3-second "Back Online" phase. */
    val networkState: StateFlow<NetworkState> = _networkState.asStateFlow()

    private var initialized = false
    private var wasDisconnected = false
    private var backOnlineJob: Job? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    fun init(context: Context) {
        if (initialized) return
        initialized = true

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        // Perform initial check immediately rather than starting with a generic state.
        val initiallyConnected = isCurrentlyConnected(cm)
        _isConnected.value = initiallyConnected
        _networkState.value = if (initiallyConnected) NetworkState.CONNECTED else NetworkState.DISCONNECTED
        wasDisconnected = !initiallyConnected

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        
        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                // Ensure UI is notified immediately on the main thread
                scope.launch(Dispatchers.Main.immediate) {
                    _isConnected.value = true
                    onConnectivityChanged(true)
                }
            }

            override fun onLost(network: Network) {
                scope.launch(Dispatchers.Main.immediate) {
                    val still = isCurrentlyConnected(cm)
                    _isConnected.value = still
                    onConnectivityChanged(still)
                }
            }

            override fun onUnavailable() {
                scope.launch(Dispatchers.Main.immediate) {
                    _isConnected.value = false
                    onConnectivityChanged(false)
                }
            }
        }

        networkCallback?.let { cm.registerNetworkCallback(request, it) }
    }

    private fun onConnectivityChanged(connected: Boolean) {
        if (!connected) {
            backOnlineJob?.cancel()
            wasDisconnected = true
            _networkState.value = NetworkState.DISCONNECTED
        } else if (wasDisconnected) {
            wasDisconnected = false
            _networkState.value = NetworkState.BACK_ONLINE
            backOnlineJob?.cancel()
            backOnlineJob = scope.launch(Dispatchers.Main.immediate) {
                delay(3000)
                _networkState.value = NetworkState.CONNECTED
            }
        } else {
            _networkState.value = NetworkState.CONNECTED
        }
    }

    private fun isCurrentlyConnected(cm: ConnectivityManager): Boolean {
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
