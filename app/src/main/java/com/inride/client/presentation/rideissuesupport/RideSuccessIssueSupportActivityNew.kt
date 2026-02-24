package com.inride.client.presentation.rideissuesupport

import android.app.Dialog
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.EditText
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import com.airbnb.lottie.LottieAnimationView
import com.inride.client.HomeUtil
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.activity.BaseActivity
import com.inride.client.common.Preferences
import com.inride.client.common.Utils
import com.inride.client.core.base.BaseResult
import com.inride.client.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of RideSuccessIssueSupportActivity (MVVM + Hilt migration).
 * Old RideSuccessIssueSupportActivity.java is NOT modified or deleted.
 *
 * NOTE: Layout issue_resion_submit_view.xml has viewBindingIgnore="true",
 * so this activity uses findViewById instead of ViewBinding.
 *
 * Displays issue detail with feedback submission form and call driver option.
 */
@AndroidEntryPoint
class RideSuccessIssueSupportActivityNew : BaseActivity() {

    private val viewModel: RideIssueSupportViewModel by viewModels()

    // Views (layout has viewBindingIgnore, using findViewById)
    private lateinit var tvToolbarTitle: TextView
    private lateinit var textViewSubtitle: TextView
    private lateinit var textViewDescription: TextView
    private lateinit var textViewRSOtherError: TextView
    private lateinit var buttonSubmit: TextView
    private lateinit var editTextMessage: EditText
    private lateinit var relativeLayoutCallDriver: RelativeLayout
    private lateinit var pdLoading: LottieAnimationView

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
        setContentView(R.layout.issue_resion_submit_view)

        // Initialize views via findViewById
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle)
        textViewSubtitle = findViewById(R.id.textViewSubtitle)
        textViewDescription = findViewById(R.id.textViewDescription)
        textViewRSOtherError = findViewById(R.id.textViewRSOtherError)
        buttonSubmit = findViewById(R.id.buttonSubmit)
        editTextMessage = findViewById(R.id.editTextMessage)
        relativeLayoutCallDriver = findViewById(R.id.relativeLayoutCallDriver)
        pdLoading = findViewById(R.id.pdLoading)
        val rrBackView: RelativeLayout = findViewById(R.id.rr_backView)

        // Extract intent extras
        issueHeading = intent.getStringExtra("Issue") ?: ""
        subHeading = intent.getStringExtra("description") ?: ""
        phone = intent.getStringExtra("phone") ?: ""
        engagementID = intent.getStringExtra("engagementID") ?: ""
        rideCancel = intent.getStringExtra("rideCancel") ?: ""
        supportID = intent.getStringExtra("supportID") ?: ""
        date = intent.getStringExtra("date") ?: ""

        // Setup toolbar
        tvToolbarTitle.text = getString(R.string.support_main_title)
        rrBackView.setOnClickListener { finish() }

        // Set initial text
        textViewSubtitle.text = issueHeading
        textViewDescription.text = subHeading

        // Initially hide edit/error/submit, show call driver
        editTextMessage.visibility = View.GONE
        textViewRSOtherError.visibility = View.GONE
        buttonSubmit.visibility = View.GONE
        relativeLayoutCallDriver.visibility = View.VISIBLE

        // Call driver click
        relativeLayoutCallDriver.setOnClickListener {
            Utils.openCallIntent(this@RideSuccessIssueSupportActivityNew, phone)
        }

        // Text watcher — hide error when user types
        editTextMessage.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if ((s?.length ?: 0) > 0) {
                    textViewRSOtherError.visibility = View.GONE
                }
            }
        })

        // Submit button
        buttonSubmit.setOnClickListener {
            handleSubmitClick()
        }

        // Observe ViewModel
        observeSupportTicketState()
    }

    // ─────────────────────────────────────────────────────────────
    // SUBMIT FEEDBACK
    // ─────────────────────────────────────────────────────────────

    private fun handleSubmitClick() {
        val feedbackText = editTextMessage.text.toString().trim()

        if (feedbackText.isEmpty()) {
            textViewRSOtherError.visibility = View.VISIBLE
            textViewRSOtherError.text =
                getString(R.string.star_please_fill_required_information)
            return
        }

        if (feedbackText.length > 1000) {
            textViewRSOtherError.visibility = View.VISIBLE
            textViewRSOtherError.text =
                String.format(getString(R.string.support_feedback_lengthy_error_format), "1000")
            return
        }

        textViewRSOtherError.visibility = View.GONE
        submitFeedback(feedbackText)
    }

    private fun submitFeedback(feedbackText: String) {
        if (!MyApplication.getInstance().isOnline) return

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
                    pdLoading.visibility = View.VISIBLE
                }
                is BaseResult.Success -> {
                    pdLoading.visibility = View.GONE
                    val flag = result.data.flag

                    when {
                        flag == ApiResponseFlags.ACTION_RIDE.getOrdinal() -> {
                            editTextMessage.setText("")
                            showSubmitSuccessDialog()
                        }
                        flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                            com.inride.client.Utils.Utils.logoutUser(this, this)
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
                    pdLoading.visibility = View.GONE
                    somethingWentWrongDialog()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // SUCCESS DIALOG (matches original dialoLogout)
    // ─────────────────────────────────────────────────────────────

    private fun showSubmitSuccessDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_submit_issue)
        dialog.window?.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))

        val btnOk = dialog.findViewById<TextView>(R.id.btn_ok)
        btnOk?.setOnClickListener {
            dialog.dismiss()
            finish()
            overridePendingTransition(R.anim.left_in, R.anim.left_out)
        }

        dialog.show()
    }
}
