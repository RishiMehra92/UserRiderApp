package com.inride.client.presentation.rideissuesupport

import android.app.Dialog
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.Window
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.Utils
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.rideissuesupport.ui.RideSuccessIssueSupportScreen
import com.inride.client.presentation.rideissuesupport.ui.RideSuccessIssueUiState
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.network.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

/**
 * Compose version of RideSuccessIssueSupportActivity (MVVM + Hilt + Compose).
 * Old RideSuccessIssueSupportActivity.java is NOT modified or deleted.
 */
@AndroidEntryPoint
class RideSuccessIssueSupportActivityNew : ComponentActivity() {

    private val viewModel: RideIssueSupportViewModel by viewModels()

    private var uiState by mutableStateOf(RideSuccessIssueUiState())

    // Intent extras
    private var issueHeading = ""
    private var subHeading = ""
    private var phone = ""
    private var engagementID = ""
    private var rideCancel = ""
    private var supportID = ""
    private var date = ""

    companion object {
        private const val TAG = "RideSuccessIssueNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()

        // Extract intent extras
        issueHeading = intent.getStringExtra("Issue") ?: ""
        subHeading = intent.getStringExtra("description") ?: ""
        phone = intent.getStringExtra("phone") ?: ""
        engagementID = intent.getStringExtra("engagementID") ?: ""
        rideCancel = intent.getStringExtra("rideCancel") ?: ""
        supportID = intent.getStringExtra("supportID") ?: ""
        date = intent.getStringExtra("date") ?: ""

        // Set initial UI state
        uiState = uiState.copy(
            issueHeading = issueHeading,
            description = subHeading,
            showCallDriver = phone.isNotEmpty()
        )

        setContent {
            InRideTheme {
                RideSuccessIssueSupportScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onFeedbackChange = { text ->
                        uiState = uiState.copy(
                            feedbackText = text,
                            errorMessage = null
                        )
                    },
                    onSubmitClick = { handleSubmitClick() },
                    onCallDriverClick = {
                        Utils.openCallIntent(this@RideSuccessIssueSupportActivityNew, phone)
                    },
                    onSuccessDialogOk = {
                        uiState = uiState.copy(showSuccessDialog = false)
                        finish()
                        @Suppress("DEPRECATION")
                        overridePendingTransition(R.anim.left_in, R.anim.left_out)
                    }
                )
            }
        }

        // Observe ViewModel
        observeSupportTicketState()
    }

    // ─────────────────────────────────────────────────────────────
    // SUBMIT FEEDBACK
    // ─────────────────────────────────────────────────────────────

    private fun handleSubmitClick() {
        val feedbackText = uiState.feedbackText.trim()

        if (feedbackText.isEmpty()) {
            uiState = uiState.copy(
                errorMessage = getString(R.string.star_please_fill_required_information)
            )
            return
        }

        if (feedbackText.length > 1000) {
            uiState = uiState.copy(
                errorMessage = String.format(
                    getString(R.string.support_feedback_lengthy_error_format), "1000"
                )
            )
            return
        }

        uiState = uiState.copy(errorMessage = null)
        submitFeedback(feedbackText)
    }

    private fun submitFeedback(feedbackText: String) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val params = HashMap<String, String>().apply {
                put("access_token", Preferences.get(this@RideSuccessIssueSupportActivityNew, Preferences.ACCESS_TOKEN) ?: "")
                put("support_feedback_text", feedbackText)
                put("issue_title", issueHeading)
                put("support_id", supportID)
                put("engagement_id", engagementID)
                put("ride_date", date)
            }

            HomeUtil().putDefaultParams(params)
            Log.i(TAG, "generateSupportTicket params: $params")

            viewModel.generateSupportTicket(params)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVER
    // ─────────────────────────────────────────────────────────────

    private fun observeSupportTicketState() {
        viewModel.supportTicketState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    val flag = result.data.flag

                    when {
                        flag == ApiResponseFlags.ACTION_RIDE.getOrdinal() -> {
                            uiState = uiState.copy(
                                feedbackText = "",
                                showSuccessDialog = true
                            )
                        }
                        flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                            com.inride.client.core.util.Utils.logoutUser(this, this)
                        }
                        flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                            somethingWentWrongDialog()
                        }
                        else -> {
                            finish()
                            Toast.makeText(
                                this,
                                R.string.something_went_wrong,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    somethingWentWrongDialog()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // SOMETHING WENT WRONG DIALOG (from BaseActivity)
    // ─────────────────────────────────────────────────────────────

    private fun somethingWentWrongDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_user_account_delete)
        dialog.window?.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))

        val btnBack = dialog.findViewById<TextView>(R.id.btnBack)
        val lblCancelRequest = dialog.findViewById<TextView>(R.id.lblCancelRequest)
        val tvCancelRequestMessage = dialog.findViewById<TextView>(R.id.tvCancelRequestMessage)

        btnBack?.text = getString(R.string.closed)
        lblCancelRequest?.text = getString(R.string.app_name)
        tvCancelRequestMessage?.text = getString(R.string.something_went_wrong)

        btnBack?.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    // ─────────────────────────────────────────────────────────────
    // LANGUAGE (from BaseActivity)
    // ─────────────────────────────────────────────────────────────

    @Suppress("DEPRECATION")
    private fun changeLang() {
        val languageToLoad = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: return
        val locale = Locale(languageToLoad)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
