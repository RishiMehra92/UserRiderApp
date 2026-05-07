package com.inride.client.presentation.ridehistory

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.inride.client.domain.models.rideHistory.Datum
import com.inride.client.domain.models.rideHistory.Datum__1
import com.inride.client.R
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.home.HomeActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of RideTransactionsFragment (MVVM + Hilt migration).
 * Old RideTransactionsFragment.java is NOT modified or deleted.
 *
 * Displays recent ride history list with pagination and pull-to-refresh.
 */
@AndroidEntryPoint
class RideTransactionsFragmentNew : Fragment(), SwipeRefreshLayout.OnRefreshListener {

    private val viewModel: RideHistoryViewModel by viewModels()

    private lateinit var recyclerView: RecyclerView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var layoutManager: LinearLayoutManager

    private var rideHistoryList = ArrayList<Datum>()
    private var totalRides = 0
    private var page = 1
    private var pageSize = 20
    private var loading = true

    private lateinit var rideTransactionsAdapter: RideTransactionsAdapterNew

    // Compose state
    private var showShimmer by mutableStateOf(true)
    private var showNoData by mutableStateOf(false)
    private var isLoadingMore by mutableStateOf(false)

    companion object {
        private const val TAG = "RideTransactionsNew"
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return ComposeView(requireContext()).apply {
            setContent {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Android SwipeRefreshLayout + RecyclerView wrapped in AndroidView
                    androidx.compose.ui.viewinterop.AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            // Create SwipeRefreshLayout with RecyclerView
                            swipeRefreshLayout = SwipeRefreshLayout(context).apply {
                                setOnRefreshListener(this@RideTransactionsFragmentNew)
                                setColorSchemeResources(R.color.white)
                                setProgressBackgroundColorSchemeResource(R.color.grey_icon_color)
                                setSize(SwipeRefreshLayout.DEFAULT)
                            }

                            // Create RecyclerView
                            recyclerView = RecyclerView(context).apply {
                                layoutManager = LinearLayoutManager(context)
                            }

                            // Add RecyclerView to SwipeRefreshLayout
                            swipeRefreshLayout.addView(recyclerView)

                            // Setup adapter
                            rideTransactionsAdapter = RideTransactionsAdapterNew(
                                historyData = rideHistoryList,
                                totalRides = totalRides,
                                fromTickit = 1,
                                onItemClick = { _, rideInfo ->
                                    try {
                                        val intent = Intent(context, RideDetailActivity::class.java)
                                        intent.putExtra("E_id", rideInfo.engagementId)
                                        intent.putExtra("status", "${rideInfo.status}")
                                        startActivity(intent)
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                },
                                onShowMoreClick = {
                                    page += 1
                                    fetchRecentRides(false)
                                }
                            )
                            recyclerView.adapter = rideTransactionsAdapter

                            // Scroll listener for pagination
                            layoutManager = recyclerView.layoutManager as LinearLayoutManager
                            recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                                    if (dy > 0) {
                                        val visibleItemCount = layoutManager.childCount
                                        val totalItemCount = layoutManager.itemCount
                                        val pastVisiblesItems = layoutManager.findFirstVisibleItemPosition()
                                        if (loading && (visibleItemCount + pastVisiblesItems) >= totalItemCount) {
                                            loading = false
                                            isLoadingMore = true
                                            pageSize += 20
                                            fetchRecentRides(false)
                                        }
                                    }
                                }
                            })

                            swipeRefreshLayout
                        }
                    )
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe ViewModel
        observeRecentRidesState()

        // Fetch data
        fetchRecentRides(true)
    }

    private fun fetchRecentRides(refresh: Boolean) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val coordinates = HomeUtil.getValidatedCurrentCoordinates(requireContext()) ?: run {
                loading = false
                showShimmer = false
                swipeRefreshLayout.isRefreshing = false
                updateListData()
                return
            }
            val params = RequestTransactionHistoryModel().apply {
                accessToken = Preferences.get(requireContext(), Preferences.ACCESS_TOKEN)
                appVersion = MyApplication.getInstance().appVersion().toString()
                clientId = "EEBUOvQq7RRJBxJm"
                operatorToken = "249469694e7e17f335cf23e203dd64ba"
                loginType = "1"
                deviceType = "1"
                setPage(page)
                locale = Preferences.get(requireActivity(), Preferences.KEY_LANGUAGE)
                parPageLimit = pageSize
                latitude = coordinates.latitude.toDouble()
                longitude = coordinates.longitude.toDouble()
            }
            viewModel.getRecentRides(params)
        } catch (e: Exception) {
            loading = false
            showShimmer = false
            swipeRefreshLayout.isRefreshing = false
            updateListData()
        }
    }

    private fun observeRecentRidesState() {
        viewModel.recentRidesState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is BaseResult.Loading -> { /* shimmer already shown */ }
                is BaseResult.Success -> {
                    Handler(Looper.getMainLooper()).postDelayed({
                        showShimmer = false
                    }, 1000)

                    swipeRefreshLayout.isRefreshing = false
                    val response = result.data

                    // Check session expiry via HTTP code patterns
                    // The response model should contain flag for session handling
                    Handler(Looper.getMainLooper()).postDelayed({
                        try {
                            isLoadingMore = false
                            val data = response.data
                            if (data != null && data.size > 0) {
                                showNoData = false
                                recyclerView.visibility = View.VISIBLE
                                loading = true
                                rideHistoryList = ArrayList(data)
                                totalRides = data.size
                                rideTransactionsAdapter.notifyList(totalRides, rideHistoryList)
                                updateListData()
                            } else {
                                showNoData = true
                                recyclerView.visibility = View.GONE
                                loading = false
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            updateListData()
                        }
                    }, 1000)
                }
                is BaseResult.Error -> {
                    showShimmer = false
                    loading = false
                    swipeRefreshLayout.isRefreshing = false
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                    updateListData()
                }
            }
        }
    }

    private fun updateListData() {
        if (page == 1 && rideHistoryList.isEmpty()) {
            showNoData = true
        } else {
            showNoData = false
        }
    }

    override fun onRefresh() {
        fetchRecentRides(true)
    }
}

// ─────────────────────────────────────────────────────────────
// RideTransactionsAdapterNew — date-grouped master adapter with footer
// Replaces old RideTransactionsAdapter.java with lambda callbacks
// ─────────────────────────────────────────────────────────────

class RideTransactionsAdapterNew(
    private var historyData: ArrayList<Datum>,
    private var totalRides: Int,
    private val fromTickit: Int,
    private val onItemClick: (Int, Datum__1) -> Unit,
    private val onShowMoreClick: () -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_ITEM = 1
        private const val TYPE_FOOTER = 2
    }

    fun notifyList(totalRides: Int, data: ArrayList<Datum>) {
        historyData.clear()
        this.totalRides = totalRides
        historyData.addAll(data)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_FOOTER) {
            val composeView = androidx.compose.ui.platform.ComposeView(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            FooterViewHolder(composeView)
        } else {
            // DateTitle needs both a month header and an inner RecyclerView
            val container = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            val monthCompose = androidx.compose.ui.platform.ComposeView(parent.context)
            val recycler = RecyclerView(parent.context).apply {
                layoutManager = LinearLayoutManager(parent.context)
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            container.addView(monthCompose)
            container.addView(recycler)
            ItemViewHolder(container, monthCompose, recycler)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        if (holder is ItemViewHolder && item != null) {
            val showMonth = fromTickit != 0 && item.key != null
            holder.monthCompose.setContent {
                if (showMonth) {
                    com.inride.client.presentation.composables.DateTitleItem(
                        monthText = item.key ?: ""
                    )
                }
            }

            // Create inner adapter with same callbacks
            val innerAdapter = RideHistoryAdapterNew(
                historyData = ArrayList(item.data ?: emptyList()),
                fromTickit = fromTickit,
                onItemClick = onItemClick
            )
            holder.recyclerInsideTrans.adapter = innerAdapter

        } else if (holder is FooterViewHolder) {
            val ctx = holder.itemView.context
            holder.composeView.setContent {
                com.inride.client.presentation.composables.ShowMoreItem(
                    text = ctx.getString(R.string.show_more),
                    onClick = { onShowMoreClick() }
                )
            }
        }
    }

    override fun getItemCount(): Int {
        if (historyData.isEmpty()) return 0
        return if (totalRides > historyData.size) historyData.size + 1 else historyData.size
    }

    override fun getItemViewType(position: Int): Int {
        return if (position == historyData.size) TYPE_FOOTER else TYPE_ITEM
    }

    private fun getItem(position: Int): Datum? {
        return if (position >= historyData.size) null else historyData[position]
    }

    class ItemViewHolder(
        container: View,
        val monthCompose: androidx.compose.ui.platform.ComposeView,
        val recyclerInsideTrans: RecyclerView
    ) : RecyclerView.ViewHolder(container)

    class FooterViewHolder(val composeView: androidx.compose.ui.platform.ComposeView) :
        RecyclerView.ViewHolder(composeView)
}

// ─────────────────────────────────────────────────────────────
// RideHistoryAdapterNew — nested ride items adapter
// Replaces old RideHistoryAdapter.java with lambda callbacks
// ─────────────────────────────────────────────────────────────

class RideHistoryAdapterNew(
    private val historyData: ArrayList<Datum__1>,
    private val fromTickit: Int,
    private val onItemClick: (Int, Datum__1) -> Unit
) : RecyclerView.Adapter<RideHistoryAdapterNew.ComposeViewHolder>() {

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
        val item = historyData[position]
        val context = holder.composeView.context
        val icon = item.historyIcon
        val defaultIcon = if (!icon.isNullOrEmpty()) R.drawable.ic_driver else R.drawable.ic_car_white

        holder.composeView.setContent {
            if (fromTickit == 0) {
                com.inride.client.presentation.composables.SupportRideTransactionItem(
                    imageUrl = icon,
                    defaultImageRes = defaultIcon,
                    detailsText = item.dateV2 ?: "",
                    fromText = item.dropLocationAddress ?: "",
                    statusText = item.statusText ?: "",
                    bookAgainText = context.getString(R.string.book_again),
                    onItemClick = { onItemClick(position, item) },
                    onBookAgainClick = {
                        handleBookAgain(context, item)
                    }
                )
            } else {
                com.inride.client.presentation.composables.RideTransactionItem(
                    imageUrl = icon,
                    defaultImageRes = defaultIcon,
                    detailsText = item.dateV2 ?: "",
                    fromText = item.dropLocationAddress ?: "",
                    statusText = item.statusText ?: "",
                    amountText = "${item.amount} ${item.currency}",
                    bookAgainText = context.getString(R.string.book_again),
                    onItemClick = { onItemClick(position, item) },
                    onBookAgainClick = {
                        handleBookAgain(context, item)
                    }
                )
            }
        }
    }

    private fun handleBookAgain(context: android.content.Context, item: Datum__1) {
        // Resolve the effective drop coordinates (prefer dropLatitude if available)
        val effectiveDropLat = (if (item.dropLatitude != null && item.dropLatitude != 0.0) item.dropLatitude else item.op_drop_latitude) ?: 0.0
        val effectiveDropLng = (if (item.dropLatitude != null && item.dropLatitude != 0.0) item.dropLongitude else item.op_drop_longitude) ?: 0.0

        val intent = Intent(context, HomeActivity::class.java)
        intent.putExtra("isFromBookAgain", true)
        intent.putExtra("dropLatitude", effectiveDropLat)
        intent.putExtra("dropLongitude", effectiveDropLng)
        intent.putExtra("pickupLatitude", item.pickupLatitude ?: 0.0)
        intent.putExtra("pickupLongitude", item.pickupLongitude ?: 0.0)
        intent.putExtra("pickupAddress", item.pickupLocationAddress ?: "")
        intent.putExtra("dropAddress", item.dropLocationAddress ?: "")
        context.startActivity(intent)
    }

    override fun getItemCount(): Int = historyData.size

    class ComposeViewHolder(val composeView: androidx.compose.ui.platform.ComposeView) :
        RecyclerView.ViewHolder(composeView)
}
