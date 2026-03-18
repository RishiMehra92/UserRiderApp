package com.inride.client.presentation.schedule

import androidx.annotation.NonNull
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.util.DisplayMetrics
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.animation.TranslateAnimation
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast

import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.gson.JsonObject

import org.json.JSONArray
import org.json.JSONObject

import java.util.Calendar
import java.util.HashMap

import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.LocaleHelper
import com.inride.client.R
import com.inride.client.core.util.DateOperations
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseActivity
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.dialog.BottomSheetNoRegionDialog
import com.inride.client.presentation.ridehistory.RideTransactionsActivityNew
import com.inride.client.data.remote.response.finddriver.FareStructure
import com.inride.client.data.remote.response.finddriver.FindADriverResponse
import com.inride.client.data.remote.response.finddriver.Region
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ScheduleConfirmRequestActivity : BaseActivity(), OnMapReadyCallback {

    private val mContext: Context = this
    private var mMap: GoogleMap? = null
    private var sourceLatitude = 0.0
    private var destinationLatitude = 0.0
    private var sourceLongitude = 0.0
    private var destinationLongitude = 0.0
    private var screenHeight = 0
    private var destinationName = ""
    private var sourceName = ""
    private var pathToDropLocationPolylineOptions: PolylineOptions? = null
    private var pathToDropLocationPolyline: Polyline? = null
    private var distanceValue = ""
    private var timeValue = ""
    private var mScheduleTime = ""

    private lateinit var selectedDateTxtv: TextView
    private lateinit var recyclerViewVehicle: androidx.recyclerview.widget.RecyclerView
    private lateinit var buttonConfirmRequest: TextView
    private lateinit var tvBeePayment: TextView
    private lateinit var textViewOffersConfirm: TextView
    private lateinit var llNoRegionFound: RelativeLayout
    private lateinit var relBottomConfirm: RelativeLayout
    private lateinit var relativeLayoutSearchContainerNew: RelativeLayout
    private lateinit var tvNoRegionTitle: TextView
    private lateinit var tvNoRegionSubTitle: TextView
    private var homePlaceAdapter: VehiclesScheduleRegionAdapter? = null
    private lateinit var slidingLayoutConfirm: ConstraintLayout
    private lateinit var behaviorConfirm: BottomSheetBehavior<ConstraintLayout>
    private lateinit var textViewDestSearchNew: TextView
    private lateinit var imgDestinationBack: ImageView
    private lateinit var llPaymentDialog: LinearLayout
    private lateinit var llamount: LinearLayout
    private lateinit var llShimmer: ShimmerFrameLayout
    private lateinit var pdLoading: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val displayMetrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        screenHeight = displayMetrics.heightPixels
        setContentView(R.layout.activity_schedule_confirm_request)

        llShimmer = findViewById(R.id.llShimmer)
        imgDestinationBack = findViewById(R.id.imgDestinationBack)
        slidingLayoutConfirm = findViewById(R.id.slidingLayoutConfirm)
        llNoRegionFound = findViewById(R.id.llNoRegionFound)
        tvNoRegionTitle = findViewById(R.id.tvNoRegionTitle)
        relBottomConfirm = findViewById(R.id.relBottomConfirm)
        buttonConfirmRequest = findViewById(R.id.buttonConfirmRequest)
        relativeLayoutSearchContainerNew = findViewById(R.id.relativeLayoutSearchContainerNew)
        tvNoRegionSubTitle = findViewById(R.id.tvNoRegionSubTitle)
        textViewDestSearchNew = findViewById(R.id.textViewDestSearchNew)
        recyclerViewVehicle = findViewById(R.id.recyclerViewVehicle)
        recyclerViewVehicle.layoutManager = LinearLayoutManager(applicationContext)
        behaviorConfirm = BottomSheetBehavior.from(slidingLayoutConfirm)
        tvBeePayment = findViewById(R.id.tvBeePayment)
        textViewOffersConfirm = findViewById(R.id.textViewOffersConfirm)
        llPaymentDialog = findViewById(R.id.llPaymentDialog)
        llamount = findViewById(R.id.llamount)
        pdLoading = findViewById(R.id.pdLoading)
        selectedDateTxtv = findViewById(R.id.selected_date)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.googleMap) as SupportMapFragment
        mapFragment.getMapAsync(this)

        mScheduleTime = intent.getStringExtra("mScheduleTime") ?: ""

        sourceLatitude = Preferences.get(this, Preferences.KEY_SOURCE_LAT).toDouble()
        sourceLongitude = Preferences.get(this, Preferences.KEY_SOURCE_LONG).toDouble()
        destinationLatitude = Preferences.get(this, Preferences.KEY_DESTINATION_LAT).toDouble()
        destinationLongitude = Preferences.get(this, Preferences.KEY_DESTINATION_LONG).toDouble()
        destinationName = Preferences.get(this, Preferences.KEY_DESTINATION_NAME)
        sourceName = Preferences.get(this, Preferences.KEY_SOURCE_NAME)

        textViewDestSearchNew.text = destinationName
        imgDestinationBack.setOnClickListener { finish() }
        buttonConfirmRequest.setOnClickListener { callScheduleRide() }

        behaviorConfirm.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(@NonNull bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    slidingAnimation()
                } else if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    slidingUpAnimation(relBottomConfirm)
                }
            }

            override fun onSlide(@NonNull bottomSheet: View, slideOffset: Float) {
                Log.e("SHUBHAM slideOffset--", "$slideOffset")
                relativeLayoutSearchContainerNew.visibility =
                    if (slideOffset > 0.5f) View.GONE else View.VISIBLE
            }
        })
    }

    fun slidingUpAnimation(rel: RelativeLayout) {
        rel.visibility = View.VISIBLE
        val animate = TranslateAnimation(0f, 0f, rel.height.toFloat(), 0f)
        animate.duration = 500
        animate.fillAfter = true
        rel.startAnimation(animate)
    }

    fun slidingAnimation() {
        val animate = TranslateAnimation(0f, 0f, 0f, relBottomConfirm.height.toFloat())
        animate.duration = 500
        animate.fillAfter = true
        relBottomConfirm.startAnimation(animate)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap!!.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style))
        val currentLatitude = Preferences.get(mContext, Preferences.KEY_LATITUDE).toDouble()
        val currentLongitude = Preferences.get(mContext, Preferences.KEY_LONGITUDE).toDouble()
        val currentLocation = LatLng(currentLatitude, currentLongitude)
        mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12f))
        callApiOpenStreetPolyline()
        callApiFindDriver()
    }

    private fun callApiOpenStreetPolyline() {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface::class.java)
            val resultCall = apiInterface.createPolyLine(
                "$sourceLongitude", "$sourceLatitude",
                "$destinationLongitude", "$destinationLatitude",
                "false", "polyline", "true"
            )
            resultCall.enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        if (response.code() == 400) {
                            val mObj = JSONObject(response.errorBody()!!.string())
                            if (mObj.getString("code") == "NoRoute") {
                                val bottomSheetNoRegionDialog = BottomSheetNoRegionDialog(mContext, this@ScheduleConfirmRequestActivity)
                                bottomSheetNoRegionDialog.isCancelable = false
                                bottomSheetNoRegionDialog.show(supportFragmentManager, "ModalBottomSheet")
                            } else {
                                Toast.makeText(mContext, response.errorBody()!!.string(), Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            val mObj = JSONObject(response.body().toString())
                            if (mObj.getString("code") == "NoRoute") {
                                Toast.makeText(mContext, mObj.getString("message"), Toast.LENGTH_SHORT).show()
                            } else {
                                val mArray = mObj.getJSONArray("routes")
                                val routes = mArray.getJSONObject(0)
                                val mLatLongListForPolyline = Utils.getLatLngListFromOSM(response.body().toString())
                                distanceValue = routes.getDouble("distance").toString()
                                timeValue = routes.getDouble("duration").toString()

                                if (mLatLongListForPolyline.size > 0) {
                                    runOnUiThread {
                                        try {
                                            pathToDropLocationPolylineOptions = PolylineOptions()
                                            pathToDropLocationPolylineOptions!!
                                                .color(ContextCompat.getColor(mContext, R.color.google_path_polyline_color))
                                                .geodesic(true).zIndex(0f)
                                            pathToDropLocationPolylineOptions!!.width(10f)

                                            val latLngBoundsBuilderPool = LatLngBounds.Builder()
                                            mLatLongListForPolyline.forEach { point ->
                                                pathToDropLocationPolylineOptions!!.add(point)
                                                latLngBoundsBuilderPool.include(point)
                                            }

                                            pathToDropLocationPolyline?.remove()
                                            pathToDropLocationPolyline = mMap!!.addPolyline(pathToDropLocationPolylineOptions!!)

                                            Handler().postDelayed({
                                                try {
                                                    val bounds = latLngBoundsBuilderPool.build()
                                                    mMap!!.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 220))
                                                } catch (e: Exception) {
                                                    e.printStackTrace()
                                                }
                                            }, 500)
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    val msg = if (t.message?.lowercase()?.contains("failed to connect") == true) {
                        getString(R.string.some_error_occured)
                    } else {
                        getString(R.string.we_are_unable_to_process_your_request)
                    }
                    Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun callApiFindDriver() {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                put("drop_location_address", "$destinationName")
                put("ride_distance", distanceValue)
                put("latitude", "$sourceLatitude")
                put("op_drop_latitude", "$destinationLatitude")
                put("pickup_location_address", sourceName)
                put("promo_to_apply", "-1")
                put("ride_time", timeValue)
                put("op_drop_longitude", "$destinationLongitude")
                put("longitude", "$sourceLongitude")
            }
            HomeUtil().putDefaultParams(params)

            val resultCall = apiInterface.getFindADriver(params)
            resultCall.enqueue(object : Callback<FindADriverResponse> {
                override fun onResponse(call: Call<FindADriverResponse>, response: Response<FindADriverResponse>) {
                    try {
                        if (response.body()?.flag == 175) {
                            llShimmer.visibility = View.GONE
                            recyclerViewVehicle.visibility = View.VISIBLE
                            Preferences.save(mContext, Preferences.CURRENCY, response.body()!!.currency)
                            homePlaceAdapter = VehiclesScheduleRegionAdapter(
                                mContext,
                                response.body()!!.regions as ArrayList<Region>,
                                response.body()!!.fareStructure as ArrayList<FareStructure>
                            )
                            recyclerViewVehicle.adapter = homePlaceAdapter
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<FindADriverResponse>, t: Throwable) {
                    t.printStackTrace()
                    Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun callScheduleRide() {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val local = LocaleHelper.getLanguage(MyApplication.getInstance())
            val selectedRegion = homePlaceAdapter?.getSelectedRegion() ?: return
            pdLoading.visibility = View.VISIBLE

            val params = HashMap<String, String>().apply {
                put(Constants.KEY_ACCESS_TOKEN, Preferences.get(mContext, Preferences.ACCESS_TOKEN))
                put(Constants.KEY_REGION_ID, "${selectedRegion.regionId}")
                put("vehicle_type", "${selectedRegion.vehicleType}")
                put(Constants.KEY_PICKUP_TIME, "${DateOperations.localToUTC(getFormattedDateTime())}")
                put(Constants.KEY_CUSTOMER_NOTE, "")
                put(Constants.KEY_LATITUDE, "$sourceLatitude")
                put(Constants.KEY_LONGITUDE, "$sourceLongitude")
                put(Constants.KEY_PICKUP_LOCATION_ADDRESS, "$sourceName")
                put(Constants.KEY_PREFERRED_PAYMENT_MODE, "1")
                put(Constants.KEY_DROP_LOCATION_ADDRESS, "$destinationName")
                put("op_drop_latitude", "$destinationLatitude")
                put("op_drop_longitude", "$destinationLongitude")
                put("locale", local)
            }

            val resultCall = apiInterface.scheduleRide(params)
            resultCall.enqueue(object : Callback<ScheduleNewModel> {
                override fun onResponse(call: Call<ScheduleNewModel>, response: Response<ScheduleNewModel>) {
                    try {
                        pdLoading.visibility = View.GONE
                        if (response.body()?.flag == 143) {
                            slidingLayoutConfirm.visibility = View.GONE
                            relBottomConfirm.visibility = View.GONE
                            dialogCnfmRide(mScheduleTime)
                        } else {
                            Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<ScheduleNewModel>, t: Throwable) {
                    t.printStackTrace()
                    Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                    pdLoading.visibility = View.GONE
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            pdLoading.visibility = View.GONE
        }
    }

    private fun dialogCnfmRide(mScheduleTime: String) {
        val dialog = Dialog(this, R.style.DialogTheme)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setGravity(Gravity.BOTTOM)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_conf_schedule_ride)
        dialog.window?.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))

        val btnBack = dialog.findViewById<TextView>(R.id.btnBack)
        val textViewPickupTIme = dialog.findViewById<TextView>(R.id.textViewPickupTIme)
        textViewPickupTIme.text = mScheduleTime

        btnBack.setOnClickListener {
            val i = Intent(this@ScheduleConfirmRequestActivity, RideTransactionsActivityNew::class.java)
            i.putExtra("Type", "2")
            startActivity(i)
            finish()
        }

        val btnOk = dialog.findViewById<Button>(R.id.btnOk)
        btnOk.setOnClickListener {
            val i = Intent(this@ScheduleConfirmRequestActivity, HomeActivityNew::class.java)
            startActivity(i)
            finish()
        }

        dialog.show()
    }

    fun changeConfirmButtonName(name: String) {
        buttonConfirmRequest.text = "${resources.getString(R.string.select)} $name"
    }

    fun checkRegionAndShowMessage(name: String, isVisible: Boolean) {
        if (isVisible) {
            llNoRegionFound.visibility = View.VISIBLE
            tvNoRegionTitle.text = "$name ${getString(R.string.cars_busy)}"
            tvNoRegionSubTitle.text = "Lets try to select another options."
            llNoRegionFound.postDelayed({ llNoRegionFound.visibility = View.GONE }, 5000)
        } else {
            llNoRegionFound.visibility = View.GONE
        }
    }

    private fun getFormattedDateTime(): String {
        val date = DateOperations.parseDateChange(mScheduleTime)
        return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
    }
}
