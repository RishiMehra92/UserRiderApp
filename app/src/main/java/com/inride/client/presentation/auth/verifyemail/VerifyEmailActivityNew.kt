package com.inride.client.presentation.auth.verifyemail

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.Log
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.core.util.LocaleHelper
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.theme.InRideTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.presentation.auth.verifyemail.ui.VerifyEmailScreen
import com.inride.client.presentation.auth.verifyemail.ui.VerifyEmailUiState
import com.inride.client.core.base.BaseComposeActivity

/**
 * NEW Compose version of VerifyEmailActivity (MVVM + Hilt + Compose).
 * Replaces the old VerifyEmailActivity for migrated flow.
 * Old VerifyEmailActivity.java is NOT modified or deleted.
 *
 * Flow: AccountActivity → VerifyEmailActivityNew
 */
@AndroidEntryPoint
class VerifyEmailActivityNew : BaseComposeActivity() {

    private val viewModel: VerifyEmailViewModel by viewModels()

    private var uiState by mutableStateOf(VerifyEmailUiState())

    private var currentMail = ""
    private var pendingSendType = "0"
    private val handler = Handler(Looper.getMainLooper())

    companion object {
        private const val TAG = "VerifyEmailNew"
        private const val OPERATOR_TOKEN = "249469694e7e17f335cf23e203dd64ba"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ChangeLang()
        initState()
        observeVerifyEmailState()

        setContent {
            InRideTheme {
                VerifyEmailScreen(
                    uiState = uiState,
                    onBackClick = {
                        Utils.hideKeyboard(this)
                        onBackPressedDispatcher.onBackPressed()
                    },
                    onEmailChanged = { newValue -> onEmailChanged(newValue) },
                    onClearEmail = {
                        uiState = uiState.copy(email = "")
                        onEmailChanged("")
                    },
                    onVerifyClick = { onVerifyClicked() },
                    onSendAgainClick = { onSendAgainClicked() }
                )
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // STATE INITIALIZATION
    // ─────────────────────────────────────────────────────────────

    private fun initState() {
        val userEmail = Preferences.get(this, Preferences.USER_EMAIL).orEmpty()
        currentMail = userEmail

        if (userEmail.isNotEmpty()) {
            val emailVerifyStatus = try {
                Preferences.get(this, Preferences.EmailVerify).orEmpty().toIntOrNull() ?: 0
            } catch (_e: Exception) { 0 }

            if (emailVerifyStatus == 1) {
                uiState = uiState.copy(
                    email = userEmail,
                    showVerifiedBadge = true,
                    showMessage = false,
                    showVerifyButton = false
                )
            } else {
                uiState = uiState.copy(
                    email = userEmail,
                    showVerifiedBadge = false,
                    showMessage = true,
                    messageText = getString(R.string.verify_email_message),
                    showVerifyButton = true
                )
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // EMAIL TEXT CHANGE LOGIC (mirrors old TextWatcher)
    // ─────────────────────────────────────────────────────────────

    private fun onEmailChanged(newValue: String) {
        val email = newValue.take(50) // maxLength 50

        if (email == currentMail) {
            val emailVerifyStatus = try {
                Preferences.get(this, Preferences.EmailVerify).orEmpty().toIntOrNull() ?: 0
            } catch (_e: Exception) { 0 }

            if (emailVerifyStatus == 1) {
                uiState = uiState.copy(
                    email = email,
                    showVerifiedBadge = true,
                    showVerifyButton = false,
                    showMessage = false,
                    isError = false,
                    showDidntReceive = false,
                    showSendAgain = false
                )
            } else {
                uiState = uiState.copy(
                    email = email,
                    showVerifiedBadge = false,
                    showVerifyButton = false,
                    isError = false,
                    showDidntReceive = false,
                    showSendAgain = false
                )
            }
        } else {
            if (isValidEmail(email)) {
                uiState = uiState.copy(
                    email = email,
                    showVerifiedBadge = false,
                    showVerifyButton = true,
                    showMessage = true,
                    messageText = getString(R.string.verify_email_message),
                    isError = false,
                    showDidntReceive = false,
                    showSendAgain = false
                )
            } else {
                uiState = uiState.copy(
                    email = email,
                    showVerifiedBadge = false,
                    showVerifyButton = false,
                    showMessage = true,
                    messageText = getString(R.string.please_enter_valid_email_id),
                    isError = false,
                    showDidntReceive = false,
                    showSendAgain = false
                )
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // VERIFY / SEND AGAIN
    // ─────────────────────────────────────────────────────────────

    private fun onVerifyClicked() {
        val mailId = uiState.email
        if (isValidEmail(mailId)) {
            sendVerifyEmail(mailId, "0")
            uiState = uiState.copy(isError = false)
        } else {
            uiState = uiState.copy(
                showMessage = true,
                messageText = getString(R.string.please_enter_valid_email_id),
                showDidntReceive = false,
                showSendAgain = false,
                isError = true
            )
        }
    }

    private fun onSendAgainClicked() {
        val mailId = uiState.email
        if (isValidEmail(mailId)) {
            sendVerifyEmail(mailId, "1")
            uiState = uiState.copy(isError = false)
        } else {
            uiState = uiState.copy(
                showMessage = true,
                messageText = getString(R.string.please_enter_valid_email_id),
                showDidntReceive = false,
                showSendAgain = false,
                isError = true
            )
        }
    }

    // ─────────────────────────────────────────────────────────────
    // API CALL VIA VIEWMODEL
    // ─────────────────────────────────────────────────────────────

    private fun sendVerifyEmail(email: String, type: String) {
        if (!MyApplication.getInstance().isOnline()) return

        pendingSendType = type
        uiState = uiState.copy(isLoading = true)
        Utils.hideKeyboard(this)

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN).orEmpty()
        val locale = LocaleHelper.getLanguage(MyApplication.getInstance()).orEmpty()

        viewModel.sendVerifyEmail(accessToken, email, locale, OPERATOR_TOKEN)
    }

    private fun observeVerifyEmailState() {
        viewModel.verifyEmailState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Sending verification email...")
                }

                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)

                    val response = result.data
                    Log.i(TAG, "Verify response: flag=${response.flag}, message=${response.message}")

                    Preferences.save(this, Preferences.EmailVerify, "0")

                    uiState = uiState.copy(
                        showMessage = true,
                        messageText = getString(R.string.verify_email_message_success),
                        showVerifiedBadge = false,
                        showVerifyButton = false,
                        showDidntReceive = true,
                        showSendAgain = true
                    )

                    // Show "A new email sent" toast for resend
                    if (pendingSendType == "1") {
                        showNewEmailSentToast()
                    }
                }

                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // TOAST SNACKBAR ("A new email sent")
    // ─────────────────────────────────────────────────────────────

    private fun showNewEmailSentToast() {
        if (uiState.showNewEmailSentToast) return
        uiState = uiState.copy(showNewEmailSentToast = true)
        handler.postDelayed({
            uiState = uiState.copy(showNewEmailSentToast = false)
        }, 3000)
    }

    // ─────────────────────────────────────────────────────────────
    // UTILITY
    // ─────────────────────────────────────────────────────────────

    private fun isValidEmail(target: CharSequence): Boolean {
        return !TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target).matches()
    }

    @Suppress("DEPRECATION")
    private fun ChangeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE).orEmpty().ifEmpty { "en" }
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        @Suppress("DEPRECATION")
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
