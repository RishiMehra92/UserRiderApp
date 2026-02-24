package com.inride.client.presentation.ridehistory

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.gson.Gson
import com.inride.client.Models.ridedetails.Payment
import com.inride.client.Models.ridedetails.RideHistoryDetails
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.Wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.activity.BaseActivity
import com.inride.client.activity.HomeActivity
import com.inride.client.activity.SupportChatActivity
import com.inride.client.activity.WebViewInvoiceActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.rideissuesupport.SupportRideIssuesActivityNew
import com.inride.client.retrofit.ApiResponseFlags
import com.makeramen.roundedimageview.RoundedImageView
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of RideDetailActivity (MVVM + Hilt migration).
 * Old RideDetailActivity.java is NOT modified or deleted.
 *
 * Displays full ride details with map, payment breakdown, and invoice.
 */
@AndroidEntryPoint
class RideDetailActivityNew : BaseActivity(), OnMapReadyCallback {

    private val viewModel: RideHistoryViewModel by viewModels()

    // Views (layout uses viewBindingIgnore=false but many views need getElementById patterns)
    private lateinit var imgViewProfileImage: RoundedImageView
    private lateinit var textViewEndRideDriverName: TextView
    private lateinit var textViewPayAmount: TextView
    private lateinit var textViewDetailsValue: TextView
    private lateinit var buttonNeedHelp: TextView
    private lateinit var tvPickup2: TextView
    private lateinit var textPickupTime: TextView
    private lateinit var tvDropLoc: TextView
    private lateinit var textDropTime: TextView
    private lateinit var pdLoading: LottieAnimationView
    private lateinit var llPaymentModeView: LinearLayout
    private lateinit var rrMain: RelativeLayout
    private lateinit var rrBackView: RelativeLayout
    private lateinit var rrMenu: RelativeLayout
    private lateinit var rrPaymentStructure: RecyclerView
    private lateinit var llInvoice: LinearLayout
    private lateinit var btnBookAgain: TextView

    private var mapLite: GoogleMap? = null
    private var engagementID = ""
    private var status = ""
    private var invoiceURL: String? = null
    private var ticketStatus = -1
    private var sourceLatitude: Double? = null
    private var sourceLongitude: Double? = null
    private var dropLatitude: Double? = null
    private var dropLongitude: Double? = null

    companion object {
        private const val TAG = "RideDetailNew"

        fun getBitmapFromVector(context: Context, @DrawableRes vectorResourceId: Int): BitmapDescriptor {
            val vectorDrawable = ContextCompat.getDrawable(context, vectorResourceId)!!
            val bitmap = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            vectorDrawable.setBounds(0, 0, canvas.width, canvas.height)
            vectorDrawable.draw(canvas)
            return BitmapDescriptorFactory.fromBitmap(bitmap)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ride_detail)

        // Initialize views
        llInvoice = findViewById(R.id.llInvoice)
        btnBookAgain = findViewById(R.id.btnBookAgain)
        imgViewProfileImage = findViewById(R.id.img_ViewProfileImage)
        textViewEndRideDriverName = findViewById(R.id.textViewEndRideDriverName)
        textViewDetailsValue = findViewById(R.id.textViewDetailsValue)
        textViewPayAmount = findViewById(R.id.textViewPayAmount)
        buttonNeedHelp = findViewById(R.id.buttonneedHelp)
        tvPickup2 = findViewById(R.id.tvPickup2)
        textPickupTime = findViewById(R.id.textPickupTime)
        tvDropLoc = findViewById(R.id.tvDropLoc)
        textDropTime = findViewById(R.id.textDropTime)
        llPaymentModeView = findViewById(R.id.ll_PaymentModeView)
        pdLoading = findViewById(R.id.pdLoading)
        rrMain = findViewById(R.id.rr_main)
        rrBackView = findViewById(R.id.rr_backView)
        rrMenu = findViewById(R.id.rr_menu)
        rrPaymentStructure = findViewById(R.id.rr_payment_structure)

        // Get intent extras
        engagementID = intent.getIntExtra("E_id", 0).toString()
        status = intent.getStringExtra("status") ?: ""

        llInvoice.visibility = if (status == "3") View.VISIBLE else View.GONE

        // Invoice button
        val btnInvoice: TextView = findViewById(R.id.btnInvoice)
        btnInvoice.setOnClickListener {
            invoiceURL?.let { url ->
                val intent = Intent(this, WebViewInvoiceActivity::class.java)
                intent.putExtra("invoiceURL", url)
                startActivity(intent)
            }
        }

        // Setup map
        val mapFragment = supportFragmentManager.findFragmentById(R.id.mapLite) as SupportMapFragment
        mapFragment.getMapAsync(this)

        rrMain.visibility = View.GONE

        // Back button
        rrBackView.setOnClickListener { finish() }

        // Need help / Chat
        buttonNeedHelp.isClickable = false
        buttonNeedHelp.setOnClickListener {
            if (ticketStatus != -1) {
                val intent = Intent(this, SupportChatActivity::class.java)
                intent.putExtra("engagementID", "$engagementID")
                intent.putExtra("ticket_status", ticketStatus)
                startActivity(intent)
            } else {
                val intent = Intent(this, SupportRideIssuesActivityNew::class.java)
                intent.putExtra("E_id", engagementID)
                intent.putExtra("status", status)
                intent.putExtra("ticket_status", ticketStatus)
                startActivity(intent)
            }
        }

        // Book again
        btnBookAgain.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.putExtra("isFromBookAgain", true)
            intent.putExtra("dropLatitude", dropLatitude)
            intent.putExtra("dropLongitude", dropLongitude)
            startActivity(intent)
        }

        // Menu (invoice)
        rrMenu.setOnClickListener {
            invoiceURL?.let { url ->
                val intent = Intent(this, WebViewInvoiceActivity::class.java)
                intent.putExtra("invoiceURL", url)
                startActivity(intent)
            }
        }

        // Observe ViewModel
        observeRideDetailsState()
        observeRideDetailsRefreshState()

        // Fetch ride summary
        fetchRideSummary()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mapLite = googleMap
        mapLite?.apply {
            uiSettings.setAllGesturesEnabled(false)
            uiSettings.isZoomControlsEnabled = false
            uiSettings.isTiltGesturesEnabled = false
            uiSettings.isMyLocationButtonEnabled = false
            mapType = GoogleMap.MAP_TYPE_NORMAL
            setOnMarkerClickListener { true }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshRideDetails()
    }

    // ─────────────────────────────────────────────────────────────
    // API CALLS
    // ─────────────────────────────────────────────────────────────

    private fun buildBaseParams(): RequestTransactionHistoryModel {
        return RequestTransactionHistoryModel().apply {
            accessToken = Preferences.get(this@RideDetailActivityNew, Preferences.ACCESS_TOKEN)
            appVersion = MyApplication.getInstance().appVersion().toString()
            clientId = "EEBUOvQq7RRJBxJm"
            operatorToken = "249469694e7e17f335cf23e203dd64ba"
            loginType = "1"
            deviceType = "1"
            locale = Preferences.get(this@RideDetailActivityNew, Preferences.KEY_LANGUAGE)
            parPageLimit = 10
            latitude = Preferences.get(this@RideDetailActivityNew, Preferences.KEY_LATITUDE)?.toDoubleOrNull() ?: 0.0
            longitude = Preferences.get(this@RideDetailActivityNew, Preferences.KEY_LONGITUDE)?.toDoubleOrNull() ?: 0.0
            ride_id = engagementID
        }
    }

    private fun fetchRideSummary() {
        if (!MyApplication.getInstance().isOnline) return
        viewModel.getRideDetails(buildBaseParams())
    }

    private fun refreshRideDetails() {
        if (!MyApplication.getInstance().isOnline) return
        viewModel.refreshRideDetails(buildBaseParams())
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeRideDetailsState() {
        viewModel.rideDetailsState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    pdLoading.visibility = View.VISIBLE
                }
                is BaseResult.Success -> {
                    pdLoading.visibility = View.GONE
                    buttonNeedHelp.isClickable = true
                    handleRideSummaryResponse(result.data)
                }
                is BaseResult.Error -> {
                    pdLoading.visibility = View.GONE
                    buttonNeedHelp.isClickable = true
                    somethingWentWrongDialog()
                    rrMain.visibility = View.GONE
                }
            }
        }
    }

    private fun observeRideDetailsRefreshState() {
        viewModel.rideDetailsRefreshState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> {
                    try {
                        val data = result.data.data
                        if (data?.last_message_on != null) {
                            ticketStatus = data.ticket_status
                            buttonNeedHelp.text = if (ticketStatus == -1)
                                getString(R.string.need_help) else getString(R.string.chat_with_us)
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
    // HANDLE RIDE SUMMARY RESPONSE
    // ─────────────────────────────────────────────────────────────

    private fun handleRideSummaryResponse(response: RideHistoryDetails) {
        try {
            rrMain.visibility = View.VISIBLE
            val data = response.data ?: return

            // Save ride detail to preferences
            val json = Gson().toJson(data)
            Preferences.save(this, Preferences.RIDE_DETAIL_RESPONSE, json)

            // Extract fields
            val driverImage = data.driver_image
            val driverName = data.driver_name
            val rideAmount = data.amount?.toString() ?: ""
            val pickupAdd = data.pickupAddress
            val pickupTime = "${data.pickup_time ?: ""}"
            val dropAdd = data.dropAddress
            val dropTime = "${data.drop_time ?: ""}"
            invoiceURL = data.invoice_url

            // Ticket status
            if (data.last_message_on != null) {
                ticketStatus = data.ticket_status
            }
            buttonNeedHelp.text = if (ticketStatus == -1)
                getString(R.string.need_help) else getString(R.string.chat_with_us)

            // Determine if ride was cancelled
            val rideCancelled = data.dropLatitude == 0.0 && data.dropLongitude == 0.0

            // Driver image
            if (driverImage != null) {
                Picasso.get().load(driverImage).into(imgViewProfileImage)
            }

            // Payment list
            val paymentList = data.paymentList
            if (paymentList != null && paymentList.size > 0) {
                rrPaymentStructure.setHasFixedSize(true)
                rrPaymentStructure.layoutManager = LinearLayoutManager(this)
                rrPaymentStructure.adapter = PaymentTypeAdapterNew(
                    ArrayList(paymentList),
                    this,
                    data.currency ?: ""
                )
                rrPaymentStructure.isNestedScrollingEnabled = false
            }

            // Populate views
            tvPickup2.text = pickupAdd
            tvDropLoc.text = dropAdd

            if (rideCancelled) {
                textViewDetailsValue.visibility = View.VISIBLE
                textViewEndRideDriverName.text = getString(R.string.ride_cancelled)
                textViewDetailsValue.text = data.dateV2
                textPickupTime.visibility = View.INVISIBLE
                textDropTime.visibility = View.GONE
                textViewPayAmount.text = "${data.currency ?: ""}$rideAmount"
            } else {
                textViewEndRideDriverName.text = "${getString(R.string.ride_with)} $driverName"
                textViewDetailsValue.visibility = View.VISIBLE
                textViewDetailsValue.text = data.dateV2
                tvDropLoc.visibility = View.VISIBLE
                textPickupTime.text = pickupTime
                textDropTime.text = dropTime
                textViewPayAmount.text = "${data.currency ?: ""}$rideAmount"
            }

            // Coordinates
            sourceLatitude = data.pickupLatitude
            sourceLongitude = data.pickupLongitude
            dropLatitude = if (data.dropLatitude != 0.0) data.dropLatitude else data.op_drop_latitude
            dropLongitude = if (data.dropLongitude != 0.0) data.dropLongitude else data.op_drop_longitude

            Preferences.save(this, Preferences.KEY_DESTINATION_NAME, data.dropAddress)
            Preferences.save(this, Preferences.KEY_SOURCE_NAME, data.pickupAddress)

            // Map markers
            val pickupLatLng = LatLng(data.pickupLatitude, data.pickupLongitude)
            val dropLatLng = LatLng(data.dropLatitude, data.dropLongitude)

            mapLite?.addMarker(
                MarkerOptions()
                    .position(pickupLatLng)
                    .icon(getBitmapFromVector(applicationContext, R.drawable.ic_ride_complete_source))
            )

            val builder = LatLngBounds.Builder()
            builder.include(pickupLatLng)

            if (data.dropLatitude > 0) {
                mapLite?.addMarker(
                    MarkerOptions()
                        .position(dropLatLng)
                        .icon(getBitmapFromVector(applicationContext, R.drawable.ic_ride_complete_destination))
                )
                builder.include(dropLatLng)
            }

            val bounds = builder.build()
            val cu = CameraUpdateFactory.newLatLngBounds(bounds, 100, 100, 5)
            mapLite?.moveCamera(cu)

        } catch (e: Exception) {
            e.printStackTrace()
            rrMain.visibility = View.GONE
        }
    }

}

// ─────────────────────────────────────────────────────────────
// PaymentTypeAdapterNew — simple payment breakdown adapter
// Replaces old PaymentTypeAdapter.java (no activity casting)
// ─────────────────────────────────────────────────────────────

class PaymentTypeAdapterNew(
    private val paymentList: ArrayList<Payment>,
    private val context: Context,
    private val currency: String
) : RecyclerView.Adapter<PaymentTypeAdapterNew.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.ride_payment_list, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val payment = paymentList[position]
        val amount = payment.amount ?: ""

        holder.textPayType.text = "${payment.lable ?: ""}"
        holder.textViewPayAmount.text = "$amount"

        val colorRes = if (amount != "SAR0") R.color.black else R.color.dark_blue
        holder.textPayType.setTextColor(context.getColor(colorRes))
        holder.textViewPayAmount.setTextColor(context.getColor(colorRes))
    }

    override fun getItemCount(): Int = paymentList.size

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textPayType: TextView = view.findViewById(R.id.text_PayType)
        val textViewPayAmount: TextView = view.findViewById(R.id.textViewPayAmount)
    }
}
