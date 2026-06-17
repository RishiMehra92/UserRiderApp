package com.inride.client.core.call

sealed class CallState {
    object Idle : CallState()
    object Connecting : CallState()

    data class Ringing(
        val engagementId: String,
        val callerId: String,
        val callerName: String,
        val callerRole: String,
        val callerImage: String = ""
    ) : CallState()

    data class Active(val engagementId: String) : CallState()

    data class Ended(val durationSeconds: Int = 0) : CallState()

    data class Error(val message: String) : CallState()
}
