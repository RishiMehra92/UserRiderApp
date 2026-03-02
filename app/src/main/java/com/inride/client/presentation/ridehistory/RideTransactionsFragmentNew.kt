package com.inride.client.presentation.ridehistory

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.facebook.shimmer.Shimmer
import com.facebook.shimmer.ShimmerFrameLayout
import com.inride.client.Models.rideHistory.Datum
import com.inride.client.Models.rideHistory.Datum__1
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.Wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.retrofit.ApiResponseFlags
import com.squareup.picasso.Picasso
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
    private lateinit var linearLayoutNoRides: LinearLayout
    private lateinit var buttonGetRide: TextView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var shimmerContainer: ShimmerFrameLayout
    private lateinit var rrProgress: RelativeLayout
    private lateinit var layoutManager: LinearLayoutManager

    private var rideHistoryList = ArrayList<Datum>()
    private var totalRides = 0
    private var page = 1
    private var pageSize = 20
    private var loading = true

    private lateinit var rideTransactionsAdapter: RideTransactionsAdapterNew

    companion object {
        private const val TAG = "RideTransactionsNew"
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_ride_transactions, container, false)

        // Init views
        recyclerView = rootView.findViewById(R.id.recyclerViewRideTransactions)
        swipeRefreshLayout = rootView.findViewById(R.id.swipeRefreshLayout)
        shimmerContainer = rootView.findViewById(R.id.shimmer_view_container)
        rrProgress = rootView.findViewById(R.id.rr_progress)
        linearLayoutNoRides = rootView.findViewById(R.id.linearLayoutNoRides)
        buttonGetRide = rootView.findViewById(R.id.buttonGetRide)

        shimmerContainer.setShimmer(Shimmer.AlphaHighlightBuilder().setDuration(2000L).build())

        // SwipeRefresh setup
        swipeRefreshLayout.setOnRefreshListener(this)
        swipeRefreshLayout.setColorSchemeResources(R.color.white)
        swipeRefreshLayout.setProgressBackgroundColorSchemeResource(R.color.grey_icon_color)
        swipeRefreshLayout.setSize(SwipeRefreshLayout.DEFAULT)

        // RecyclerView setup
        layoutManager = LinearLayoutManager(requireActivity())
        recyclerView.layoutManager = layoutManager

        linearLayoutNoRides.visibility = View.GONE

        // Scroll listener for pagination
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0) {
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val pastVisiblesItems = layoutManager.findFirstVisibleItemPosition()
                    if (loading && (visibleItemCount + pastVisiblesItems) >= totalItemCount) {
                        loading = false
                        rrProgress.visibility = View.VISIBLE
                        pageSize += 20
                        fetchRecentRides(false)
                    }
                }
            }
        })

        // "Get a ride" button
        buttonGetRide.setOnClickListener {
            val intent = Intent(requireContext(), HomeActivity::class.java)
            intent.putExtra("comesFrom", "ride")
            startActivity(intent)
            requireActivity().finish()
        }

        // Setup adapter with callbacks
        rideTransactionsAdapter = RideTransactionsAdapterNew(
            historyData = rideHistoryList,
            totalRides = totalRides,
            fromTickit = 1,
            onItemClick = { _, rideInfo ->
                try {
                    val intent = Intent(requireContext(), RideDetailActivityNew::class.java)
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

        // Observe ViewModel
        observeRecentRidesState()

        // Fetch data
        fetchRecentRides(true)

        return rootView
    }

    private fun fetchRecentRides(refresh: Boolean) {
        if (!MyApplication.getInstance().isOnline) return
        try {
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
                latitude = Preferences.get(requireContext(), Preferences.KEY_LATITUDE)?.toDoubleOrNull() ?: 0.0
                longitude = Preferences.get(requireContext(), Preferences.KEY_LONGITUDE)?.toDoubleOrNull() ?: 0.0
            }
            viewModel.getRecentRides(params)
        } catch (e: Exception) {
            loading = false
            shimmerContainer.stopShimmer()
            shimmerContainer.visibility = View.GONE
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
                        shimmerContainer.stopShimmer()
                        shimmerContainer.visibility = View.GONE
                    }, 1000)

                    swipeRefreshLayout.isRefreshing = false
                    val response = result.data

                    // Check session expiry via HTTP code patterns
                    // The response model should contain flag for session handling
                    Handler(Looper.getMainLooper()).postDelayed({
                        try {
                            rrProgress.visibility = View.GONE
                            val data = response.data
                            if (data != null && data.size > 0) {
                                linearLayoutNoRides.visibility = View.GONE
                                recyclerView.visibility = View.VISIBLE
                                loading = true
                                rideHistoryList = ArrayList(data)
                                totalRides = data.size
                                rideTransactionsAdapter.notifyList(totalRides, rideHistoryList)
                                updateListData()
                            } else {
                                linearLayoutNoRides.visibility = View.VISIBLE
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
                    shimmerContainer.stopShimmer()
                    loading = false
                    shimmerContainer.visibility = View.GONE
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
            linearLayoutNoRides.visibility = View.VISIBLE
        } else {
            linearLayoutNoRides.visibility = View.GONE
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
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.list_item_show_more, parent, false)
            FooterViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.list_item_date_title, parent, false)
            ItemViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        if (holder is ItemViewHolder && item != null) {
            if (fromTickit == 0) {
                holder.txtMonth.visibility = View.GONE
            } else {
                holder.txtMonth.visibility = View.VISIBLE
                holder.txtMonth.text = item.key
                holder.txtMonth.visibility = if (item.key != null) View.VISIBLE else View.GONE
            }

            // Create inner adapter with same callbacks
            val innerAdapter = RideHistoryAdapterNew(
                historyData = ArrayList(item.data ?: emptyList()),
                fromTickit = fromTickit,
                onItemClick = onItemClick
            )
            holder.recyclerInsideTrans.adapter = innerAdapter

        } else if (holder is FooterViewHolder) {
            holder.showMoreLayout.setOnClickListener { onShowMoreClick() }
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

    class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtMonth: TextView = view.findViewById(R.id.txt_Month)
        val recyclerInsideTrans: RecyclerView = view.findViewById<RecyclerView>(R.id.recyclerInsideTrans).apply {
            layoutManager = LinearLayoutManager(view.context)
        }
    }

    class FooterViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val showMoreLayout: LinearLayout = view.findViewById(R.id.relativeLayoutShowMore)
        init {
            view.findViewById<TextView>(R.id.textViewShowMore)?.text =
                view.context.getString(R.string.show_more)
        }
    }
}

// ─────────────────────────────────────────────────────────────
// RideHistoryAdapterNew — nested ride items adapter
// Replaces old RideHistoryAdapter.java with lambda callbacks
// ─────────────────────────────────────────────────────────────

class RideHistoryAdapterNew(
    private val historyData: ArrayList<Datum__1>,
    private val fromTickit: Int,
    private val onItemClick: (Int, Datum__1) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_ITEM = 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val layoutRes = if (fromTickit == 0) {
            R.layout.list_item_supportride_transaction
        } else {
            R.layout.list_item_ride_transaction
        }
        val view = LayoutInflater.from(parent.context).inflate(layoutRes, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder !is ItemViewHolder) return
        val item = historyData[position]

        if (fromTickit == 0) {
            // Support ticket mode — hide amount
        } else {
            holder.textViewAmount?.visibility = View.VISIBLE
            holder.textViewAmount?.text = "${item.amount} ${item.currency}"
        }

        holder.textViewFromValue?.text = item.dropLocationAddress

        // Load vehicle icon
        val icon = item.historyIcon
        if (!icon.isNullOrEmpty()) {
            Picasso.get()
                .load(icon)
                .error(R.drawable.ic_driver)
                .placeholder(R.drawable.ic_driver)
                .into(holder.imageViewProductType)
        } else {
            Picasso.get()
                .load(icon)
                .error(R.drawable.ic_car_white)
                .placeholder(R.drawable.ic_car_white)
                .into(holder.imageViewProductType)
        }

        holder.textViewStatusValue?.text = item.statusText
        holder.textViewDetailsValue?.text = item.dateV2

        holder.relative?.setOnClickListener {
            onItemClick(position, item)
        }

        holder.tvBookAgain?.setOnClickListener {
            val context = holder.itemView.context
            Preferences.save(context, Preferences.KEY_DESTINATION_NAME, item.dropLocationAddress)
            Preferences.save(context, Preferences.KEY_SOURCE_NAME, item.pickupLocationAddress)

            val intent = Intent(context, HomeActivity::class.java)
            intent.putExtra("isFromBookAgain", true)
            if (item.dropLatitude != 0.0) {
                intent.putExtra("dropLatitude", item.dropLatitude)
                intent.putExtra("dropLongitude", item.dropLongitude)
            } else {
                intent.putExtra("dropLatitude", item.op_drop_latitude)
                intent.putExtra("dropLongitude", item.op_drop_longitude)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = historyData.size

    class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textViewFromValue: TextView? = view.findViewById(R.id.textViewFromValue)
        val textViewDetailsValue: TextView? = view.findViewById(R.id.textViewDetailsValue)
        val textViewAmount: TextView? = view.findViewById(R.id.textViewAmount)
        val textViewStatusValue: TextView? = view.findViewById(R.id.textViewStatusValue)
        val imageViewProductType: ImageView? = view.findViewById(R.id.imageViewProductType)
        val relative: RelativeLayout? = view.findViewById(R.id.relative)
        val tvBookAgain: TextView? = view.findViewById(R.id.tvBookAgain)
    }
}
