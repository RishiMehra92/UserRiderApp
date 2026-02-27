package com.inride.client.presentation.rideissuesupport

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.Models.ridedetails.Data
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.Wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.activity.BaseActivity
import com.inride.client.activity.SupportChatActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.FragmentSupportRideIssuesBinding
import com.inride.client.responseModel.rideissue.Datum
import com.inride.client.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of SupportRideIssuesActivity (MVVM + Hilt migration).
 * Old SupportRideIssuesActivity.java is NOT modified or deleted.
 *
 * Displays ride summary info and FAQ issue list for support.
 */
@AndroidEntryPoint
class SupportRideIssuesActivityNew : BaseActivity() {

    private lateinit var binding: FragmentSupportRideIssuesBinding
    private val viewModel: RideIssueSupportViewModel by viewModels()

    private var engagementID = ""
    private var status = ""
    private var ticketStatus = 0
    private var rideDetailModel: Data? = null

    companion object {
        private const val TAG = "SupportRideIssuesNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_support_ride_issues)
        binding = FragmentSupportRideIssuesBinding.bind(
            (findViewById<ViewGroup>(android.R.id.content)).getChildAt(0)
        )

        // Get intent extras
        engagementID = intent.getStringExtra("E_id") ?: ""
        status = intent.getStringExtra("status") ?: ""
        ticketStatus = intent.getIntExtra("ticket_status", 0)

        // Setup toolbar (layout has direct views, not included topbar)
        binding.tool.tvToolbarTitle.text = getString(R.string.get_help)
        binding.tool.imageViewBack.setOnClickListener { finish() }

        // Load ride detail from preferences
        loadRideDetailModel()
        populateRideInfoViews()

        // Setup RecyclerView
        binding.recyclerViewSupportFaq.layoutManager = LinearLayoutManager(this)

        // Observe states
        observeRideIssueState()
        observeRideDetailsState()

        // Fetch ride issues
        fetchRideIssues()
    }

    // ─────────────────────────────────────────────────────────────
    // RIDE DETAIL (from saved Preferences)
    // ─────────────────────────────────────────────────────────────

    private fun loadRideDetailModel() {
        try {
            val gson = GsonBuilder().create()
            val json = Preferences.get(this, Preferences.RIDE_DETAIL_RESPONSE)
            if (!json.isNullOrEmpty()) {
                rideDetailModel = gson.fromJson(json, object : TypeToken<Data>() {}.type)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun populateRideInfoViews() {
        rideDetailModel?.let { model ->
            binding.rideShortInfo.textViewDriverName.text = model.driver_name ?: ""
            binding.rideShortInfo.textViewDriverCarNumber.text = "${model.driverId ?: ""}"
            binding.rideShortInfo.textViewStartValue.text = model.pickupAddress ?: ""
            binding.rideShortInfo.textViewEndValue.text = model.dropAddress ?: ""
            binding.rideShortInfo.textViewStart.text = "${getString(R.string.start)} ${model.pickup_time ?: "-"}"
            binding.rideShortInfo.textViewEnd.text = "${getString(R.string.end)} ${model.drop_time ?: "-"}"
            binding.rideShortInfo.textViewDate.text = "Date : ${model.dateV2 ?: ""}"
            binding.rideShortInfo.textViewTripTotalValue.text = "${model.currency ?: ""}${model.amount ?: ""}"
        }
    }


    private fun buildRequestParams(): RequestTransactionHistoryModel {
        return RequestTransactionHistoryModel().apply {
            accessToken = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.ACCESS_TOKEN)
            appVersion = MyApplication.getInstance().appVersion().toString()
            clientId = "EEBUOvQq7RRJBxJm"
            operatorToken = "249469694e7e17f335cf23e203dd64ba"
            loginType = "1"
            locale = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.KEY_LANGUAGE)
            deviceType = "1"
            category = if (status.equals("3", ignoreCase = true)) "2" else "3"
            latitude = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.KEY_LATITUDE)?.toDoubleOrNull() ?: 0.0
            longitude = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.KEY_LONGITUDE)?.toDoubleOrNull() ?: 0.0
        }
    }

    private fun fetchRideIssues() {
        if (!MyApplication.getInstance().isOnline) return
        viewModel.getRideIssue(buildRequestParams())
    }

    private fun fetchRideDetails() {
        if (!MyApplication.getInstance().isOnline) return
        val params = RequestTransactionHistoryModel().apply {
            accessToken = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.ACCESS_TOKEN)
            appVersion = MyApplication.getInstance().appVersion().toString()
            clientId = "EEBUOvQq7RRJBxJm"
            operatorToken = "249469694e7e17f335cf23e203dd64ba"
            loginType = "1"
            deviceType = "1"
            locale = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.KEY_LANGUAGE)
            parPageLimit = 10
            latitude = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.KEY_LATITUDE)?.toDoubleOrNull() ?: 0.0
            longitude = Preferences.get(this@SupportRideIssuesActivityNew, Preferences.KEY_LONGITUDE)?.toDoubleOrNull() ?: 0.0
            ride_id = engagementID
        }
        viewModel.getRideDetails(params)
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeRideIssueState() {
        viewModel.rideIssueState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    binding.pdLoading.visibility = View.VISIBLE
                }
                is BaseResult.Success -> {
                    binding.pdLoading.visibility = View.GONE
                    val flag = result.data.flag ?: 0
                    when {
                        flag == 200 -> {
                            val data = result.data.data ?: emptyList()
                            val adapter = SupportFaqAdapter(ArrayList(data)) { _, item ->
                                handleFaqItemClick(item)
                            }
                            binding.recyclerViewSupportFaq.adapter = adapter
                        }
                        flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                            com.inride.client.Utils.Utils.logoutUser(this, this)
                        }
                        flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                            somethingWentWrongDialog()
                        }
                        else -> {
                            Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                is BaseResult.Error -> {
                    binding.pdLoading.visibility = View.GONE
                    somethingWentWrongDialog()
                }
            }
        }
    }

    private fun observeRideDetailsState() {
        viewModel.rideDetailsState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> {
                    try {
                        val data = result.data.data
                        if (data?.last_message_on != null) {
                            ticketStatus = data.ticket_status
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                else -> { /* ignore */ }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // FAQ ITEM CLICK HANDLER
    // ─────────────────────────────────────────────────────────────

    private fun handleFaqItemClick(item: Datum) {
        if (item.supportId == 6) {
            val intent = Intent(this, RideSuccessIssueSupportActivityNew::class.java).apply {
                putExtra("Issue", item.text)
                putExtra("description", item.items?.text ?: "")
                putExtra("phone", Preferences.get(this@SupportRideIssuesActivityNew, Preferences.USER_PHONE))
                putExtra("engagementID", engagementID)
                putExtra("rideCancel", "0")
                putExtra("supportID", item.items?.supportId?.toString() ?: "")
                putExtra("date", rideDetailModel?.date?.toString() ?: "")
            }
            startActivity(intent)
            overridePendingTransition(R.anim.right_in, R.anim.right_out)
        } else {
            val intent = Intent(this, SupportChatActivity::class.java).apply {
                putExtra("Issue", item.text)
                putExtra("support_id", item.supportId ?: 0)
                putExtra("engagementID", engagementID)
                putExtra("ticket_status", ticketStatus)
                putExtra("date", rideDetailModel?.date?.toString() ?: "")
            }
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        MyApplication.REF_SMART_APPLICATION.socketRequestManager.connectSocket(this)
        fetchRideDetails()
    }
}

// ─────────────────────────────────────────────────────────────
// SupportFaqAdapter — uses existing list_item_support_faq layout
// Replaces old SupportFAQItemsAdapter.java with lambda callbacks
// ─────────────────────────────────────────────────────────────

class SupportFaqAdapter(
    private val items: ArrayList<Datum>,
    private val onItemClick: (Int, Datum) -> Unit
) : RecyclerView.Adapter<SupportFaqAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_support_faq, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.textViewFaqItemName.text = item.text
        holder.root.setOnClickListener {
            onItemClick(position, item)
        }
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val root: RelativeLayout = itemView.findViewById(R.id.root)
        val textViewFaqItemName: TextView = itemView.findViewById(R.id.textViewFaqItemName)
        val imageViewSep: ImageView = itemView.findViewById(R.id.imageViewSep)
    }
}
