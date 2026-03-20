package com.inride.client.presentation.ridehistory

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.facebook.shimmer.Shimmer
import com.facebook.shimmer.ShimmerFrameLayout
import com.inride.client.R
import com.inride.client.presentation.ridehistory.UpcomingRide
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of MyScheduleRideFragment (MVVM + Hilt migration).
 * Old MyScheduleRideFragment.java is NOT modified or deleted.
 *
 * Displays upcoming/scheduled rides list.
 */
@AndroidEntryPoint
class MyScheduleRideFragmentNew : Fragment() {

    private val viewModel: RideHistoryViewModel by viewModels()

    private lateinit var recyclerView: RecyclerView
    private lateinit var noDataLayout: LinearLayout
    private lateinit var shimmerContainer: ShimmerFrameLayout
    private var page = 1

    companion object {
        private const val TAG = "MyScheduleRideNew"
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.activity_scheduled_ride, container, false)

        recyclerView = rootView.findViewById(R.id.rv_scheduleRide)
        val topBar: LinearLayout = rootView.findViewById(R.id.topBar)
        topBar.visibility = View.GONE
        shimmerContainer = rootView.findViewById(R.id.shimmer_view_container)
        shimmerContainer.setShimmer(Shimmer.AlphaHighlightBuilder().setDuration(2000L).build())
        noDataLayout = rootView.findViewById(R.id.lay_no_data)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        observeUpcomingRidesState()

        return rootView
    }

    override fun onResume() {
        super.onResume()
        requireActivity().runOnUiThread {
            fetchUpcomingRides()
        }
    }

    private fun fetchUpcomingRides() {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val params = RequestTransactionHistoryModel().apply {
                accessToken = Preferences.get(requireContext(), Preferences.ACCESS_TOKEN)
                appVersion = MyApplication.getInstance().appVersion().toString()
                clientId = "EEBUOvQq7RRJBxJm"
                operatorToken = "249469694e7e17f335cf23e203dd64ba"
                loginType = "1"
                deviceType = "1"
                locale = Preferences.get(requireActivity(), Preferences.KEY_LANGUAGE)
                setPage(page)
                parPageLimit = 30
                latitude = Preferences.get(requireContext(), Preferences.KEY_LATITUDE)?.toDoubleOrNull() ?: 0.0
                longitude = Preferences.get(requireContext(), Preferences.KEY_LONGITUDE)?.toDoubleOrNull() ?: 0.0
            }
            viewModel.getUpcomingRides(params)
        } catch (e: Exception) {
            shimmerContainer.stopShimmer()
            shimmerContainer.visibility = View.GONE
            e.printStackTrace()
        }
    }

    private fun observeUpcomingRidesState() {
        viewModel.upcomingRidesState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is BaseResult.Loading -> { /* shimmer already running */ }
                is BaseResult.Success -> {
                    Handler(Looper.getMainLooper()).postDelayed({
                        shimmerContainer.stopShimmer()
                        shimmerContainer.visibility = View.GONE
                    }, 1000)

                    Handler(Looper.getMainLooper()).postDelayed({
                        val response = result.data
                        val flag = response.flag

                        when {
                            flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                com.inride.client.core.util.Utils.logoutUser(requireContext(), requireActivity())
                            }
                            else -> {
                                // Show data if list is available, regardless of flag value
                                val list = response.list
                                if (!list.isNullOrEmpty()) {
                                    recyclerView.visibility = View.VISIBLE
                                    noDataLayout.visibility = View.GONE
                                    updateData(list)
                                } else {
                                    recyclerView.visibility = View.GONE
                                    noDataLayout.visibility = View.VISIBLE
                                }
                            }
                        }
                    }, 1000)
                }
                is BaseResult.Error -> {
                    shimmerContainer.stopShimmer()
                    shimmerContainer.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun updateData(list: List<UpcomingRide>) {
        val adapter = ScheduleRideAdapterNew(requireContext(), list)
        recyclerView.adapter = adapter
    }
}

// ─────────────────────────────────────────────────────────────
// ScheduleRideAdapterNew — upcoming scheduled rides adapter
// Replaces old ScheduleRideAdapter.java
// Navigates to ScheduleRideDetailsActivityNew instead of old activity
// ─────────────────────────────────────────────────────────────

class ScheduleRideAdapterNew(
    private val context: android.content.Context,
    private val list: List<UpcomingRide>
) : RecyclerView.Adapter<ScheduleRideAdapterNew.ComposeViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComposeViewHolder {
        val composeView = androidx.compose.ui.platform.ComposeView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return ComposeViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: ComposeViewHolder, position: Int) {
        val ride = list[position]
        val icon = ride.scheduledIcon
        val defaultIcon = if (!icon.isNullOrEmpty()) R.drawable.ic_driver else R.drawable.ic_car_white

        holder.composeView.setContent {
            com.inride.client.presentation.composables.UpcomingRideItem(
                imageUrl = icon,
                defaultImageRes = defaultIcon,
                fromText = ride.pickUpAddress ?: "",
                detailsText = ride.pickUpTime ?: "",
                statusText = ride.status_text ?: "",
                amountText = ride.fare?.toString() ?: "",
                onItemClick = {
                    val intent = Intent(context, ScheduleRideDetailsActivityNew::class.java).apply {
                        putExtra("pickup_id", ride.engagementId)
                        putExtra("latitude", ride.latitude)
                        putExtra("longitude", ride.longitude)
                        putExtra("op_drop_latitude", ride.op_drop_latitude)
                        putExtra("op_drop_longitude", ride.op_drop_longitude)
                        putExtra("pickup_location_address", ride.pickUpAddress)
                        putExtra("drop_location_address", ride.pickUpAddress)
                        putExtra("pickup_time", ride.pickUpTime)
                        putExtra("vehical_type", ride.vehicleName)
                        putExtra("status", ride.getRideStatus())
                        putExtra("fare", ride.fare)
                        putExtra("driverName", ride.driver_name)
                        putExtra("vehicle_no", ride.vehicle_no)
                        putExtra("color_text", ride.color_text)
                        putExtra("phone_no", ride.phone_no)
                        putExtra("brand", ride.brand_text)
                        putExtra("model", ride.model_text)
                        putExtra("dImage", ride.driver_image)
                    }
                    context.startActivity(intent)
                }
            )
        }
    }

    override fun getItemCount(): Int = list.size

    class ComposeViewHolder(val composeView: androidx.compose.ui.platform.ComposeView) :
        RecyclerView.ViewHolder(composeView)
}
