package com.inride.client.presentation.adapters

import android.content.Context
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.data.remote.response.notification.Push
import com.inride.client.data.remote.response.changelangugage.LocaleSet
import com.inride.client.domain.models.fetchaddress.SavedAddress
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.domain.models.chatscreen.ChatListModel
import com.inride.client.domain.models.Datum1
import com.inride.client.domain.models.ridedetails.Payment
import com.inride.client.presentation.ridehistory.RideDetail.PaymentTypeAdapter
import com.mukesh.countrypicker.Country
import com.inride.client.presentation.adapters.ui.CancelOptionsCompose
import com.inride.client.presentation.adapters.ui.CancelOption
import com.inride.client.presentation.adapters.ui.CountryCompose
import com.inride.client.presentation.adapters.ui.ImageCardCompose
import com.inride.client.presentation.adapters.ui.ImageCard
import com.inride.client.presentation.adapters.ui.PayoutHistoryCompose
import com.inride.client.presentation.adapters.ui.RideHistoryCompose
import com.inride.client.presentation.adapters.ui.RideTransactionCompose
import com.inride.client.presentation.adapters.ui.SaveCardCompose
import com.inride.client.presentation.adapters.ui.SaveCard
import com.inride.client.presentation.adapters.ui.ScheduleRideCompose
import com.inride.client.presentation.adapters.ui.ShowMoreFooterCompose
import com.inride.client.presentation.adapters.ui.SupportFaqCompose
import com.inride.client.presentation.adapters.ui.SupportRideTransactionCompose
import com.inride.client.presentation.adapters.ui.TransactionHistoryCompose
import com.inride.client.presentation.adapters.ui.VehicleRegionCompose
import com.inride.client.presentation.adapters.ui.WalletTransactionsCompose

/**
 * Helper object to bridge Java callers with Compose-based adapters.
 * Provides static methods that can be called from Java to set up ComposeView
 * with the appropriate Compose content.
 */
object ComposeAdapterHelper {

    /**
     * Set up NotificationHeadingAdapter as a Compose-based list in a RecyclerView
     */
    @JvmStatic
    fun setupNotificationHeadingAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: ArrayList<Push>,
        totalRides: Int
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = NotificationHeadingAdapter(context)
                adapter.setList(items, totalRides)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.NotificationHeadingList()
                    }
                }
            }
        }
    }

    /**
     * Update NotificationHeadingAdapter with new data
     */
    @JvmStatic
    fun updateNotificationHeadingAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: ArrayList<Push>,
        totalRides: Int
    ) {
        val adapter = NotificationHeadingAdapter(context)
        adapter.setList(items, totalRides)
        if (recyclerView.adapter is ComposeRecyclerAdapter) {
            (recyclerView.adapter as ComposeRecyclerAdapter).setContent {
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.NotificationHeadingList()
                    }
                }
            }
        }
    }

    /**
     * Set up LanguagesAdapter as Compose content in a RecyclerView
     */
    @JvmStatic
    fun setupLanguagesAdapter(
        recyclerView: RecyclerView,
        context: Context,
        locales: ArrayList<LocaleSet>
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = LanguagesAdapter(context, locales)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.ComposeAdapter()
                    }
                }
            }
        }
    }

    /**
     * Set up SavedLocationListAdapter as Compose content in a RecyclerView
     */
    @JvmStatic
    fun setupSavedLocationListAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: List<SavedAddress>,
        onRefreshData: Runnable
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = SavedLocationListAdapter(context)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.SavedLocationListScreen(
                            items,
                            onRefreshData = { onRefreshData.run() }
                        )
                    }
                }
            }
        }
    }

    /**
     * Set up SelfSearchAutocompleteAdapter as Compose content in a RecyclerView
     */
    @JvmStatic
    fun setupSelfSearchAutocompleteAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: List<SelfServerSearchModel?>,
        sourceType: String?
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = SelfSearchAutocompleteAdapter(context, sourceType)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.SearchAutocompleteListScreen(items)
                    }
                }
            }
        }
    }

    /**
     * Update SelfSearchAutocompleteAdapter with new search results
     */
    @JvmStatic
    fun updateSelfSearchResults(
        recyclerView: RecyclerView,
        context: Context,
        items: List<SelfServerSearchModel?>,
        sourceType: String?
    ) {
        val adapter = SelfSearchAutocompleteAdapter(context, sourceType)
        if (recyclerView.adapter is ComposeRecyclerAdapter) {
            (recyclerView.adapter as ComposeRecyclerAdapter).setContent {
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.SearchAutocompleteListScreen(items)
                    }
                }
            }
        }
    }

    /**
     * Set up GoogleMapAutocompleteAdapter as Compose content in a RecyclerView
     */
    @JvmStatic
    fun setupGoogleMapAutocompleteAdapter(
        recyclerView: RecyclerView,
        context: Context,
        results: java.util.ArrayList<com.inride.client.data.remote.response.autocompleteResponse.Prediction?>?,
        sourceType: String?
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = GoogleMapAutocompleteAdapter(context, sourceType)
                if (results != null) {
                    adapter.setList(results)
                }
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.ComposeAdapter()
                    }
                }
            }
        }
    }

    /**
     * Set up CustomAdapter (Country List) as Compose content in a RecyclerView
     */
    @JvmStatic
    fun setupCustomCountryAdapter(
        recyclerView: RecyclerView,
        context: Context,
        countries: List<Country>,
        selectCountryActivity: Any // SelectCountryActivity
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        @Suppress("UNCHECKED_CAST")
                        CustomCountryList(
                            countries,
                            context,
                            selectCountryActivity as com.inride.client.presentation.activity.SelectCountryActivityNew
                        )
                    }
                }
            }
        }
    }

    /**
     * Update CustomAdapter (Country List) with filtered countries
     */
    @JvmStatic
    fun updateCustomCountryAdapter(
        recyclerView: RecyclerView,
        context: Context,
        countries: List<Country>,
        selectCountryActivity: Any
    ) {
        if (recyclerView.adapter is ComposeRecyclerAdapter) {
            (recyclerView.adapter as ComposeRecyclerAdapter).setContent {
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        @Suppress("UNCHECKED_CAST")
                        CustomCountryList(
                            countries,
                            context,
                            selectCountryActivity as com.inride.client.presentation.activity.SelectCountryActivityNew
                        )
                    }
                }
            }
        }
    }

    /**
     * Set up ChatAdapter as Compose content in a RecyclerView
     */
    @JvmStatic
    fun setupChatAdapter(
        recyclerView: RecyclerView,
        context: Context,
        messages: MutableList<ChatListModel?>,
        customerName: String? = null
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        ChatList(messages, context, customerName)
                    }
                }
            }
        }
    }

    /**
     * Update ChatAdapter with new messages
     */
    @JvmStatic
    fun updateChatAdapter(
        recyclerView: RecyclerView,
        context: Context,
        messages: MutableList<ChatListModel?>,
        customerName: String? = null
    ) {
        if (recyclerView.adapter is ComposeRecyclerAdapter) {
            (recyclerView.adapter as ComposeRecyclerAdapter).setContent {
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        ChatList(messages, context, customerName)
                    }
                }
            }
        }
    }

    /**
     * Set up ShortMessageAdapter (horizontal message templates) as Compose content in a RecyclerView
     */
    @JvmStatic
    fun setupShortMessageAdapter(
        recyclerView: RecyclerView,
        context: Context,
        messages: List<String>,
        onMessageClick: (String) -> Unit = {}
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        ShortMessageAdapter(messages, onMessageClick = onMessageClick)
                    }
                }
            }
        }
    }

    /**
     * Set up TicketListAdapter as Compose content in a RecyclerView
     */
    @JvmStatic
    fun setupTicketListAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: List<Datum1>
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        TicketListAdapterCompose(items, context)
                    }
                }
            }
        }
    }

    /**
     * Update TicketListAdapter with new items
     */
    @JvmStatic
    fun updateTicketListAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: List<Datum1>
    ) {
        if (recyclerView.adapter is ComposeRecyclerAdapter) {
            (recyclerView.adapter as ComposeRecyclerAdapter).setContent {
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        TicketListAdapterCompose(items, context)
                    }
                }
            }
        }
    }

    /**
     * Set up PaymentTypeAdapter as Compose content in a RecyclerView
     */
    @JvmStatic
    fun setupPaymentTypeAdapter(
        recyclerView: RecyclerView,
        context: Context,
        payments: ArrayList<Payment>,
        currency: String
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = PaymentTypeAdapter(context)
                adapter.setPaymentList(payments, currency)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.PaymentList()
                    }
                }
            }
        }
    }

    /**
     * Set up SupportFaqCompose adapter for FAQ list
     */
    @JvmStatic
    fun setupSupportFaqAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: ArrayList<com.inride.client.data.remote.response.rideissue.Datum>,
        callback: SupportFaqCompose.SupportFaqCallback
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = SupportFaqCompose(context)
                adapter.setItems(items, callback)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.SupportFaqList()
                    }
                }
            }
        }
    }

    /**
     * Set up RideHistoryCompose adapter for ride transactions list
     */
    @JvmStatic
    fun setupRideHistoryAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: ArrayList<com.inride.client.domain.models.rideHistory.Datum__1>,
        callback: RideHistoryCompose.RideHistoryCallback
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = RideHistoryCompose(context)
                adapter.setItems(items, callback)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.RideHistoryList()
                    }
                }
            }
        }
    }

    /**
     * Set up TransactionHistoryCompose adapter for transaction history
     */
    @JvmStatic
    fun setupTransactionHistoryAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: ArrayList<com.inride.client.presentation.wallet.TransactionModel.Tnx>
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = TransactionHistoryCompose(context)
                adapter.setItems(items)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.TransactionHistoryList()
                    }
                }
            }
        }
    }

    /**
     * Set up ScheduleRideCompose adapter for upcoming rides
     */
    @JvmStatic
    fun setupScheduleRideAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: List<com.inride.client.presentation.ridehistory.UpcomingRide>,
        callback: ScheduleRideCompose.ScheduleRideCallback
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = ScheduleRideCompose(context)
                adapter.setItems(items, callback)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.ScheduleRideList()
                    }
                }
            }
        }
    }

    /**
     * Set up VehicleRegionCompose adapter for vehicle regions
     */
    @JvmStatic
    fun setupVehicleRegionAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: List<com.inride.client.data.remote.response.finddriver.Region>,
        callback: VehicleRegionCompose.VehicleRegionCallback
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = VehicleRegionCompose(context)
                adapter.setItems(items, callback)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.VehicleRegionList()
                    }
                }
            }
        }
    }

    /**
     * Set up WalletTransactionsCompose adapter for wallet transactions
     */
    @JvmStatic
    fun setupWalletTransactionsAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: ArrayList<com.inride.client.presentation.wallet.Transaction.Tmodel.Datum__1>
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = WalletTransactionsCompose(context)
                adapter.setItems(items)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.WalletTransactionsList()
                    }
                }
            }
        }
    }

    /**
     * Set up CancelOptionsCompose adapter for ride cancellation options
     */
    @JvmStatic
    fun setupCancelOptionsAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: ArrayList<CancelOption>,
        callback: CancelOptionsCompose.CancelOptionsCallback
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = CancelOptionsCompose(context)
                adapter.setItems(items, callback)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.CancelOptionsList()
                    }
                }
            }
        }
    }

    /**
     * Set up PayoutHistoryCompose adapter for payout history
     */
    @JvmStatic
    fun setupPayoutHistoryAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: ArrayList<com.inride.client.presentation.wallet.payoutlist.PayloutListResponse.Datum>,
        callback: PayoutHistoryCompose.PayoutHistoryCallback
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = PayoutHistoryCompose(context)
                adapter.setItems(items, callback)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.PayoutHistoryList()
                    }
                }
            }
        }
    }

    /**
     * Set up RideTransactionCompose adapter for ride transactions
     */
    @JvmStatic
    fun setupRideTransactionAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: ArrayList<com.inride.client.domain.models.rideHistory.Datum__1>,
        callback: RideTransactionCompose.RideTransactionCallback
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = RideTransactionCompose(context)
                adapter.setItems(items, callback)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.RideTransactionList()
                    }
                }
            }
        }
    }

    /**
     * Set up SupportRideTransactionCompose adapter for support ride transactions
     */
    @JvmStatic
    fun setupSupportRideTransactionAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: ArrayList<com.inride.client.domain.models.rideHistory.Datum__1>,
        callback: SupportRideTransactionCompose.SupportRideTransactionCallback
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = SupportRideTransactionCompose(context)
                adapter.setItems(items, callback)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.SupportRideTransactionList()
                    }
                }
            }
        }
    }

    /**
     * Set up CountryCompose adapter for country list
     */
    @JvmStatic
    fun setupCountryAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: List<com.mukesh.countrypicker.Country>,
        callback: CountryCompose.CountryCallback
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = CountryCompose(context)
                adapter.setItems(items, callback)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.CountryList()
                    }
                }
            }
        }
    }

    /**
     * Set up ImageCardCompose adapter for image cards
     */
    @JvmStatic
    fun setupImageCardAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: ArrayList<ImageCard>,
        callback: ImageCardCompose.ImageCardCallback
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = ImageCardCompose(context)
                adapter.setItems(items, callback)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.ImageCardList()
                    }
                }
            }
        }
    }

    /**
     * Set up SaveCardCompose adapter for saved cards
     */
    @JvmStatic
    fun setupSaveCardAdapter(
        recyclerView: RecyclerView,
        context: Context,
        items: ArrayList<SaveCard>,
        callback: SaveCardCompose.SaveCardCallback
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = SaveCardCompose(context)
                adapter.setItems(items, callback)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.SaveCardList()
                    }
                }
            }
        }
    }

    /**
     * Set up ShowMoreFooterCompose footer
     */
    @JvmStatic
    fun setupShowMoreFooter(
        recyclerView: RecyclerView,
        context: Context,
        callback: ShowMoreFooterCompose.ShowMoreCallback
    ) {
        if (recyclerView.adapter == null) {
            recyclerView.adapter = ComposeRecyclerAdapter {
                val adapter = ShowMoreFooterCompose(context)
                adapter.setCallback(callback)
                ComposeView(context).apply {
                    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                    setContent {
                        adapter.ShowMoreFooter()
                    }
                }
            }
        }
    }
}

/**
 * Simple RecyclerView adapter that holds a single ComposeView for the entire list.
 * This bridges the gap between RecyclerView and Compose.
 */
private class ComposeRecyclerAdapter(
    val contentProvider: () -> ComposeView
) : RecyclerView.Adapter<ComposeRecyclerAdapter.ComposeViewHolder>() {

    private var currentContent: ComposeView? = null

    fun setContent(provider: () -> ComposeView) {
        currentContent = provider()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComposeViewHolder {
        return ComposeViewHolder(currentContent ?: contentProvider())
    }

    override fun onBindViewHolder(holder: ComposeViewHolder, position: Int) {
        // Content is already set in the view
    }

    override fun getItemCount(): Int = 1

    class ComposeViewHolder(itemView: ComposeView) : RecyclerView.ViewHolder(itemView)
}
