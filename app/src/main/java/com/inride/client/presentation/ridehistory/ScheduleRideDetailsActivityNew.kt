package com.inride.client.presentation.ridehistory

import android.app.Dialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.Window
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.activity.BaseActivity
import com.inride.client.common.Preferences
import com.inride.client.common.Utils
import com.inride.client.core.base.BaseResult
import com.inride.client.retrofit.ApiResponseFlags
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint
import de.hdodenhof.circleimageview.CircleImageView

/**
 * NEW Kotlin version of ScheduleRideDetailsActivity (MVVM + Hilt migration).
 * Old ScheduleRideDetailsActivity.java is NOT modified or deleted.
 *
 * Displays scheduled ride details with map, cancel option, and call support.
 */
@AndroidEntryPoint
class ScheduleRideDetailsActivityNew : BaseActivity() {

    private val viewModel: RideHistoryViewModel by viewModels()

    private lateinit var tvToolbarTitle: TextView
    private lateinit var textCallSupport: TextView
    private lateinit var textCancelRide: TextView
    private lateinit var textViewEndRideDriverName: TextView
    private lateinit var textViewDetailsValue: TextView
    private lateinit var imgViewProfileImage: CircleImageView
    private lateinit var imgCall: ImageView
    private lateinit var rrBackView: RelativeLayout

    private var mapLite: GoogleMap? = null
    private var phoneNo = ""

    companion object {
        private const val TAG = "ScheduleRideDetailsNew"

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
        setContentView(R.layout.activity_rides_schedule_detail)

        // Initialize views
        rrBackView = findViewById(R.id.rr_backView)
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle)
        textCallSupport = findViewById(R.id.text_call_support)
        textCancelRide = findViewById(R.id.text_cancelRide)
        textViewDetailsValue = findViewById(R.id.textViewDetailsValue)
        textViewEndRideDriverName = findViewById(R.id.textViewEndRideDriverName)
        imgViewProfileImage = findViewById(R.id.img_ViewProfileImage)
        imgCall = findViewById(R.id.imgCall)

        // Extract intent extras
        val pickupId = intent.getStringExtra("pickup_id") ?: ""
        val latitude = intent.getDoubleExtra("latitude", 0.0)
        val longitude = intent.getDoubleExtra("longitude", 0.0)
        val opDropLatitude = intent.getDoubleExtra("op_drop_latitude", 0.0)
        val opDropLongitude = intent.getDoubleExtra("op_drop_longitude", 0.0)
        val pickupLocationAddress = intent.getStringExtra("pickup_location_address") ?: ""
        val dropLocationAddress = intent.getStringExtra("drop_location_address") ?: ""
        val pickupTime = intent.getStringExtra("pickup_time") ?: ""
        val vehicalType = intent.getStringExtra("vehical_type") ?: ""
        val status = intent.getStringExtra("status") ?: ""
        val fare = intent.getIntExtra("fare", 0).toString()
        val driverName = intent.getStringExtra("driverName") ?: ""
        val vehicleNo = intent.getStringExtra("vehicle_no") ?: ""
        val colorText = intent.getStringExtra("color_text") ?: ""
        val driverImage = intent.getStringExtra("dImage")
        val brandName = intent.getStringExtra("brand") ?: ""
        val modelName = intent.getStringExtra("model") ?: ""
        phoneNo = intent.getStringExtra("phone_no") ?: ""

        // Load driver image
        if (!driverImage.isNullOrEmpty()) {
            Picasso.get()
                .load(driverImage)
                .error(R.drawable.ic_driver)
                .placeholder(R.drawable.ic_driver)
                .into(imgViewProfileImage)
        }

        // Source and destination coordinates
        val source = LatLng(latitude, longitude)
        val destination = LatLng(opDropLatitude, opDropLongitude)

        // Setup toolbar
        tvToolbarTitle.text = pickupTime

        // Ride info
        val currency = Preferences.get(this, Preferences.CURRENCY) ?: ""
        textViewEndRideDriverName.text = "$vehicalType ($status) - $fare $currency"

        // Status-based UI
        when (status) {
            "Ride Scheduled" -> {
                textCancelRide.isClickable = true
                textCancelRide.isEnabled = true
                textCancelRide.text = getString(R.string.cancel_ride)
                textCancelRide.setTextColor(resources.getColor(R.color.theme_red_color, null))
                textViewDetailsValue.visibility = View.VISIBLE
                imgCall.visibility = View.GONE
            }
            "Cancelled" -> {
                textCancelRide.isClickable = false
                textCancelRide.isEnabled = false
                textCancelRide.text = status
                textCancelRide.setTextColor(resources.getColor(R.color.grey_dark, null))
                textViewDetailsValue.visibility = View.VISIBLE
                imgCall.visibility = View.GONE
            }
            else -> {
                textCancelRide.isClickable = true
                textCancelRide.isEnabled = true
                textCancelRide.text = getString(R.string.cancel_ride)
                textViewDetailsValue.text = "$driverName - $modelName\n$brandName, $colorText, $vehicleNo"
                textViewDetailsValue.visibility = View.VISIBLE
                imgCall.visibility = View.VISIBLE
            }
        }

        // Click listeners
        rrBackView.setOnClickListener { finish() }

        textCallSupport.setOnClickListener {
            val supportNumber = Preferences.get(this, Preferences.CusetomerSupportNumber)
            Utils.openCallIntent(this, supportNumber)
        }

        textCancelRide.setOnClickListener {
            showCancelDialog(pickupId)
        }

        imgCall.setOnClickListener {
            Utils.openCallIntent(this, phoneNo)
        }

        // Observe delete state
        observeDeleteScheduleState()

        // Setup map with delay (matching original behavior)
        Handler(Looper.getMainLooper()).postDelayed({
            val mapFragment = supportFragmentManager.findFragmentById(R.id.mapLite) as? SupportMapFragment
            mapFragment?.getMapAsync { googleMap ->
                mapLite = googleMap
                mapLite?.apply {
                    uiSettings.setAllGesturesEnabled(false)
                    uiSettings.isZoomControlsEnabled = false
                    uiSettings.isTiltGesturesEnabled = false
                    uiSettings.isMyLocationButtonEnabled = false
                    mapType = GoogleMap.MAP_TYPE_NORMAL
                    setOnMarkerClickListener { true }

                    // Add markers
                    addMarker(
                        MarkerOptions()
                            .position(source)
                            .icon(getBitmapFromVector(applicationContext, R.drawable.ic_ride_complete_source))
                    )
                    addMarker(
                        MarkerOptions()
                            .position(destination)
                            .icon(getBitmapFromVector(applicationContext, R.drawable.ic_ride_complete_destination))
                    )

                    // Camera bounds
                    val builder = LatLngBounds.Builder()
                    builder.include(source)
                    builder.include(destination)
                    val bounds = builder.build()
                    val cu = CameraUpdateFactory.newLatLngBounds(bounds, 100, 100, 5)
                    moveCamera(cu)
                }
            }
        }, 1000)
    }

    // ─────────────────────────────────────────────────────────────
    // CANCEL DIALOG
    // ─────────────────────────────────────────────────────────────

    private fun showCancelDialog(pickupId: String) {
        val dialog = Dialog(this, R.style.DialogTheme)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setGravity(Gravity.BOTTOM)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_cancel_schedule_ride)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val btnBack = dialog.findViewById<TextView>(R.id.btnBack)
        val pdLoadingView = dialog.findViewById<ProgressBar>(R.id.pdLoading_view)
        val btnCancel = dialog.findViewById<TextView>(R.id.brnCancel)

        btnBack.setOnClickListener { dialog.dismiss() }

        btnCancel.setOnClickListener {
            deleteUpcomingRide(pickupId, dialog, pdLoadingView, btnCancel)
        }

        dialog.show()
    }

    private fun deleteUpcomingRide(
        pickupId: String,
        dialog: Dialog,
        pdLoadingView: ProgressBar,
        btnCancel: TextView
    ) {
        if (!MyApplication.getInstance().isOnline) return

        btnCancel.text = ""
        btnCancel.isClickable = false
        btnCancel.isEnabled = false
        pdLoadingView.visibility = View.VISIBLE

        val params = HashMap<String, String>().apply {
            put("access_token", Preferences.get(this@ScheduleRideDetailsActivityNew, Preferences.ACCESS_TOKEN) ?: "")
            put("pickup_id", pickupId)
        }

        // Store dialog references for observer
        currentDialog = dialog
        currentPdLoading = pdLoadingView
        currentBtnCancel = btnCancel

        viewModel.deleteScheduleRide(params)
    }

    // Temporary references for dialog state management
    private var currentDialog: Dialog? = null
    private var currentPdLoading: ProgressBar? = null
    private var currentBtnCancel: TextView? = null

    private fun observeDeleteScheduleState() {
        viewModel.deleteScheduleState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> { /* handled in deleteUpcomingRide */ }
                is BaseResult.Success -> {
                    try {
                        val flag = result.data.flag
                        when {
                            flag == 143 -> {
                                currentDialog?.dismiss()
                                finish()
                            }
                            flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                com.inride.client.Utils.Utils.logoutUser(this, this)
                            }
                            else -> {
                                resetCancelButton()
                                Toast.makeText(
                                    this,
                                    getString(R.string.we_are_unable_to_process_your_request),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        resetCancelButton()
                        Toast.makeText(
                            this,
                            getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                is BaseResult.Error -> {
                    resetCancelButton()
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun resetCancelButton() {
        currentBtnCancel?.text = "Yes, cancel"
        currentBtnCancel?.isClickable = true
        currentBtnCancel?.isEnabled = true
        currentPdLoading?.visibility = View.GONE
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        finish()
    }
}
