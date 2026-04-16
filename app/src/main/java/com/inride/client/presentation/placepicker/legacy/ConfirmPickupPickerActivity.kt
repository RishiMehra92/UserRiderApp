package com.inride.client.presentation.placepicker.legacy;

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.location.Address
import android.os.AsyncTask
import android.os.Bundle
import com.inride.client.core.util.AppLogger
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.*
import androidx.annotation.RequiresPermission
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.google.android.gms.common.api.Status
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.AutocompleteSupportFragment
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.LocaleHelper
import com.inride.client.core.util.setSafeOnClickListener
import com.inride.client.domain.models.RequestRideModel
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseActivity
 import com.inride.client.presentation.lookingfordriver.LookingForDriverActivity
import com.inride.client.presentation.activity.SessionExpiredActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.presentation.home.HomeActivity
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*
import kotlin.jvm.java

class ConfirmPickupPickerActivity : BaseActivity(), OnMapReadyCallback {

  override val logger = AppLogger.create<ConfirmPickupPickerActivity>()

  private lateinit var map: GoogleMap
  private lateinit var placeAutocomplete: AutocompleteSupportFragment
  private var googleApiKey: String? = null
  private var searchBarEnable: Boolean = false

  private lateinit var markerImage: ImageView
  private lateinit var markerShadowImage: ImageView
  private lateinit var myLocationFab: ImageView
  private lateinit var tvConfirmPrice: TextView
  private lateinit var tvConfirmEta: TextView
  private lateinit var tvPickupLocation: TextView
  private lateinit var infoLayout: FrameLayout
  private lateinit var btnConfirmDestination: TextView
  private lateinit var placeProgressBar: ProgressBar
  private lateinit var btnBack: ImageView
  private var destinationLatitude = Constants.DEFAULT_LATITUDE
  private var destinationLongitude = Constants.DEFAULT_LONGITUDE
  private var destinationName = ""
  private var sourceName = ""
  private var latitude = Constants.DEFAULT_LATITUDE
  private var longitude = Constants.DEFAULT_LONGITUDE
  private var initLatitude = Constants.DEFAULT_LATITUDE
  private var initLongitude = Constants.DEFAULT_LONGITUDE
  private var showLatLong = true
  private var zoom = Constants.DEFAULT_ZOOM
  private var sourcezoom = Constants.SOURCE_ZOOM
  private var addressRequired: Boolean = true
  private var shortAddress = ""
  private var fullAddress = ""
  private var hideMarkerShadow = false
  private var markerDrawableRes: Int = -1
  private var markerColorRes: Int = -1
  private var fabColorRes: Int = -1
  private var primaryTextColorRes: Int = -1
  private var secondaryTextColorRes: Int = -1
  private var bottomViewColorRes: Int = -1
  private var mapRawResourceStyleRes: Int = -1
  private var addresses: List<Address>? = null
  private var mapType: MapType = MapType.NORMAL
  private var onlyCoordinates: Boolean = false
  private var hideLocationButton: Boolean = false
  private var disableMarkerAnimation: Boolean = false
  private var isSource: Boolean = false
  private var confirmETA: String = ""
  private var confirmPrice: String = ""
  private var sourcePlace: String = ""

  private var regionID: String = ""
  private var vehicleType: String = ""
  private var newFare: String = ""
  private var vehicleTax: String = ""
  private var regionFare: String = ""
  var timerTaskRequestRide: TimerTask? = null
  var timerRequestRide: Timer? = null


  private lateinit var text_Fare: TextView



  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_confirm_pickup_picker)
    getIntentData()

    if (searchBarEnable) {
      showSearchBar()
    }

    bindViews()

    latitude = Preferences.get(this, Preferences.KEY_SOURCE_LAT).toDouble()
    longitude = Preferences.get(this, Preferences.KEY_SOURCE_LONG).toDouble()
    destinationLatitude = Preferences.get(this, Preferences.KEY_DESTINATION_LAT).toDouble()
    destinationLongitude = Preferences.get(this, Preferences.KEY_DESTINATION_LONG).toDouble()
    destinationName = Preferences.get(this, Preferences.KEY_DESTINATION_NAME)
    sourceName = Preferences.get(this, Preferences.KEY_SOURCE_NAME)

    // Obtain the SupportMapFragment and get notified when the map is ready to be used.
    val mapFragment = supportFragmentManager
        .findFragmentById(R.id.map) as SupportMapFragment
    mapFragment.getMapAsync(this)




    myLocationFab.setSafeOnClickListener {
      if(this::map.isInitialized) {
        map.animateCamera(
          CameraUpdateFactory.newLatLngZoom(
            LatLng(initLatitude, initLongitude),
            zoom
          )
        )
      }
    }
    setIntentCustomization()

  }



  private fun showSearchBar() {
    if (!Places.isInitialized()) {
      Places.initialize(applicationContext, googleApiKey!!)
    }

    findViewById<CardView>(R.id.search_bar_card_view).visibility = View.VISIBLE
    placeAutocomplete = supportFragmentManager.findFragmentById(R.id.place_autocomplete)
            as AutocompleteSupportFragment

    placeAutocomplete.setPlaceFields(
      Arrays.asList(
        Place.Field.ID,
        Place.Field.NAME,
        Place.Field.LAT_LNG,
        Place.Field.ADDRESS,
        Place.Field.ADDRESS_COMPONENTS
      )
    )
    placeAutocomplete.setOnPlaceSelectedListener(object : PlaceSelectionListener {
      override fun onPlaceSelected(place: Place) {
        latitude = place.latLng!!.latitude
        longitude = place.latLng!!.longitude
        setAddress(latitude, longitude)

        map.clear()
        map.setOnMapLoadedCallback {
          setPlaceDetails(latitude, longitude, Utils.shorAddres(shortAddress), fullAddress)
          if(isSource)
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), sourcezoom))
          else
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), zoom))
        }
      }

      override fun onError(error: Status) {
        logger.d("Place selection error: $error")
      }
    })
  }

  private fun bindViews() {
    markerImage = findViewById(R.id.marker_image_view)
    markerShadowImage = findViewById(R.id.marker_shadow_image_view)
    myLocationFab = findViewById(R.id.my_location_button)
    tvConfirmEta = findViewById(R.id.tvConfirmEta)
    tvConfirmPrice = findViewById(R.id.tvConfirmPrice)
    tvPickupLocation = findViewById(R.id.tvPickupLocation)
    btnConfirmDestination = findViewById(R.id.btn_confirm_destination)
    tvConfirmEta.text = confirmETA+" "+resources.getString(R.string.min)
    tvConfirmPrice.text = confirmPrice
    tvPickupLocation.text = sourcePlace
    if(isSource)
      btnConfirmDestination.text = getString(R.string.confirm_location)
    else
      btnConfirmDestination.text = getString(R.string.confirm_destination)

    infoLayout = findViewById(R.id.info_layout)
    placeProgressBar = findViewById(R.id.progress_bar_place)
    btnBack = findViewById(R.id.btnBack)
    btnBack.setSafeOnClickListener {
      finish()
    }
    btnConfirmDestination.setSafeOnClickListener {
      callRideRequest();
    }
  }

  /*private fun sendOnlyCoordinates() {
    val addressData = AddressData(latitude, longitude, null)
    val returnIntent = Intent()
    returnIntent.putExtra(Constants.ADDRESS_INTENT, addressData)
    setResult(RESULT_OK, returnIntent)
    finish()
  }*/

  private fun getIntentData() {
    latitude = intent.getDoubleExtra(Constants.INITIAL_LATITUDE_INTENT, Constants.DEFAULT_LATITUDE)
    longitude = intent.getDoubleExtra(Constants.INITIAL_LONGITUDE_INTENT, Constants.DEFAULT_LONGITUDE)
    initLatitude = latitude
    initLongitude = longitude
    showLatLong = intent.getBooleanExtra(Constants.SHOW_LAT_LONG_INTENT, false)
    addressRequired = intent.getBooleanExtra(Constants.ADDRESS_REQUIRED_INTENT, true)
    hideMarkerShadow = intent.getBooleanExtra(Constants.HIDE_MARKER_SHADOW_INTENT, false)
    zoom = intent.getFloatExtra(Constants.INITIAL_ZOOM_INTENT, Constants.DEFAULT_ZOOM)
    markerDrawableRes = intent.getIntExtra(Constants.MARKER_DRAWABLE_RES_INTENT, -1)
    markerColorRes = intent.getIntExtra(Constants.MARKER_COLOR_RES_INTENT, -1)
    fabColorRes = intent.getIntExtra(Constants.FAB_COLOR_RES_INTENT, -1)
    primaryTextColorRes = intent.getIntExtra(Constants.PRIMARY_TEXT_COLOR_RES_INTENT, -1)
    secondaryTextColorRes = intent.getIntExtra(Constants.SECONDARY_TEXT_COLOR_RES_INTENT, -1)
    bottomViewColorRes = intent.getIntExtra(Constants.BOTTOM_VIEW_COLOR_RES_INTENT, -1)
    mapRawResourceStyleRes = intent.getIntExtra(Constants.MAP_RAW_STYLE_RES_INTENT, -1)
    mapType = intent.getSerializableExtra(Constants.MAP_TYPE_INTENT) as MapType
    onlyCoordinates = intent.getBooleanExtra(Constants.ONLY_COORDINATES_INTENT, false)
    googleApiKey = intent.getStringExtra(Constants.GOOGLE_API_KEY)
    searchBarEnable = intent.getBooleanExtra(Constants.SEARCH_BAR_ENABLE, false)
    hideLocationButton = intent.getBooleanExtra(Constants.HIDE_LOCATION_BUTTON, false)
    disableMarkerAnimation = intent.getBooleanExtra(Constants.DISABLE_MARKER_ANIMATION, false)
    isSource = intent.getBooleanExtra(Constants.IS_SOURCE, false)
    confirmETA = intent.getStringExtra(Constants.CONFIRM_ETA)!!
    confirmPrice = intent.getStringExtra(Constants.CONFIRM_PRICE).toString()
    sourcePlace = intent.getStringExtra(Constants.SOURCE_PLACE).toString()

    regionID = intent.getStringExtra("regionID").toString()
    vehicleType = intent.getStringExtra("vehicleType").toString()
    if(intent.getStringExtra("newFare") != null){
      newFare = intent.getStringExtra("newFare").toString()
    }

    vehicleTax = intent.getStringExtra("vehicleTax").toString()
    regionFare = intent.getStringExtra("regionFare").toString()
  }

  private fun setIntentCustomization() {
    markerShadowImage.visibility = if (hideMarkerShadow) View.GONE else View.VISIBLE
    if (markerColorRes != -1) {
      markerImage.setColorFilter(ContextCompat.getColor(this, markerColorRes))
    }
    if (markerDrawableRes != -1) {
      markerImage.setImageDrawable(ContextCompat.getDrawable(this, markerDrawableRes))
    }
    if (fabColorRes != -1) {
      myLocationFab.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, fabColorRes))
    }
    if (primaryTextColorRes != -1) {
      tvPickupLocation.setTextColor(ContextCompat.getColor(this, primaryTextColorRes))
    }
    if (secondaryTextColorRes != -1) {
      tvPickupLocation.setTextColor(ContextCompat.getColor(this, secondaryTextColorRes))
    }
    if (bottomViewColorRes !=-1) {
        infoLayout.setBackgroundColor(ContextCompat.getColor(this, bottomViewColorRes))
    }
    myLocationFab.visibility = if(hideLocationButton) View.INVISIBLE else View.VISIBLE
  }

  @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
  override fun onMapReady(googleMap: GoogleMap) {
    map = googleMap
    map.setMyLocationEnabled(false);
    map.getUiSettings().setMyLocationButtonEnabled(false);
    map.setOnCameraMoveStartedListener {
      markerShadowImage.visibility = View.VISIBLE

      if (markerImage.translationY == 0f && !disableMarkerAnimation) {
        markerImage.animate()
            .translationY(-75f)
            .setInterpolator(OvershootInterpolator())
            .setDuration(250)
            .start()
      }
    }

    map.setOnCameraIdleListener {
      markerShadowImage.visibility = View.GONE
      if(!disableMarkerAnimation) {
        markerImage.animate()
          .translationY(0f)
          .setInterpolator(OvershootInterpolator())
          .setDuration(250)
          .start()
      }

      showLoadingBottomDetails()
      val latLng = map.cameraPosition.target
      latitude = latLng.latitude
      longitude = latLng.longitude
      AsyncTask.execute {
        getAddressForLocation()
        runOnUiThread { setPlaceDetails(latitude, longitude, shortAddress, fullAddress) }
      }
    }
    if(isSource)
      map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), sourcezoom))
    else
      map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), zoom))

    if (mapRawResourceStyleRes != -1) {
      map.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, mapRawResourceStyleRes))
    }
    map.mapType = when(mapType) {
      MapType.NORMAL -> GoogleMap.MAP_TYPE_NORMAL
      MapType.SATELLITE -> GoogleMap.MAP_TYPE_SATELLITE
      MapType.HYBRID -> GoogleMap.MAP_TYPE_HYBRID
      MapType.TERRAIN -> GoogleMap.MAP_TYPE_TERRAIN
      MapType.NONE -> GoogleMap.MAP_TYPE_NONE
      else -> GoogleMap.MAP_TYPE_NORMAL
    }
  }

  private fun showLoadingBottomDetails() {
    tvPickupLocation.text = ""
    placeProgressBar.visibility = View.VISIBLE
  }

  private fun setPlaceDetails(
    latitude: Double,
    longitude: Double,
    shortAddress: String,
    fullAddress: String
  ) {

    if (latitude == -1.0 || longitude == -1.0) {
      tvPickupLocation.text = ""
      placeProgressBar.visibility = View.VISIBLE
      return
    }

    Preferences.save(this,Preferences.KEY_SOURCE_LAT,latitude.toString());
    Preferences.save(this,Preferences.KEY_SOURCE_LONG,longitude.toString());


    placeProgressBar.visibility = View.INVISIBLE

    tvPickupLocation.text = Utils.shorAddres(shortAddress)
  }

  private fun getAddressForLocation() {
    setAddress(latitude, longitude)
  }

  private fun setAddress(
    latitude: Double,
    longitude: Double
  ) {

    callApiOpenStreetGeoCode(LatLng(latitude,longitude));

  }

  private fun generateFinalAddress(
    address: String
  ): String {
    val s = address.split(",")
    return if (s.size >= 3) s[1] + "," + s[2] else if (s.size == 2) s[1] else s[0]
  }

  private fun callApiOpenStreetGeoCode(currentLatLng: LatLng) {

    tvPickupLocation.text = ""
    tvPickupLocation.setHint(R.string.getting_address)

    if (MyApplication.getInstance().isOnline()) {
      try {
        val lat = currentLatLng.latitude.toString()
        val longt = currentLatLng.longitude.toString()
        val apiInterface = ApiClient.openStreetClient.create(
          ApiInterface::class.java
        )
        val local = LocaleHelper.getLanguage(MyApplication.getInstance())
        val resultCall = apiInterface.geoCodeNew("json", lat, longt,local)
        resultCall.enqueue(object : Callback<JsonObject> {
          override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
            try {
              val mObj = JSONObject(response.body().toString())

              fullAddress = mObj.getString("display_name")
              shortAddress = generateFinalAddress(fullAddress).trim()

              Preferences.save( this@ConfirmPickupPickerActivity, Preferences.KEY_SOURCE_NAME,fullAddress)
              tvPickupLocation.text = fullAddress

            } catch (e: java.lang.Exception) {
              logger.e("Exception occurred", e)
            }
          }

          override fun onFailure(call: Call<JsonObject>, t: Throwable) {
            Toast.makeText(
              this@ConfirmPickupPickerActivity,
              getString(R.string.we_are_unable_to_process_your_request),
              Toast.LENGTH_SHORT
            ).show()
          }
        })
      } catch (e: java.lang.Exception) {
        logger.e("Exception occurred", e)
      }
    }
  }


  private fun callRideRequest() {


    if (MyApplication.getInstance().isOnline()) {
      try {
        val apiInterface = ApiClient.client.create(
          ApiInterface::class.java
        )
        val params = HashMap<String, String>()
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        params["access_token"] =
          Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
        params["preferred_gender"] = "0"
        params["request_level"] = "0"
        params["reverse_bid"] = "0"
        params["duplicate_flag"] = "0"
        params["preferred_payment_mode"] = "1"
        params["is_driver_preference_enabled"] = "1"
        params["drop_location_address"] = fullAddress + ""
        params["current_latitude"] = Preferences.get(this,Preferences.KEY_SOURCE_LAT) ?: ""
        params["current_longitude"] = Preferences.get(this,Preferences.KEY_SOURCE_LONG) ?: ""
        params["latitude"] = Preferences.get(this,Preferences.KEY_SOURCE_LAT) ?: ""
        params["longitude"] =Preferences.get(this,Preferences.KEY_SOURCE_LONG) ?: ""
        params["op_drop_latitude"] = Preferences.get(this,Preferences.KEY_DESTINATION_LAT) ?: ""
        params["op_drop_longitude"] =Preferences.get(this,Preferences.KEY_DESTINATION_LONG) ?: ""
        params["drop_location_address"] = Preferences.get(this,Preferences.KEY_DESTINATION_NAME) ?: ""

        params["customer_app_fare_with_vat"] = newFare
        params["customer_app_fare"] = regionFare
        params["coupon_to_apply"] = Preferences.get(this,Preferences.PROMOTION_ID) ?: ""
        params["customer_vat"] = vehicleTax
        params["region_id"] = regionID
        params["vehicle_type"] = vehicleType
        params["driver_fare_factor"] = "1.0"
        params["customer_fare_factor"] = "1.0"


        HomeUtil().putDefaultParams(params)
        logger.i("FindADriver-Prams: ${JSONObject(params as Map<*, *>?).toString()}")
        val resultCall = apiInterface.requestARideCallback(params)
        resultCall.enqueue(object : Callback<RequestRideModel> {
          override fun onResponse(
            call: Call<RequestRideModel>,
            response: Response<RequestRideModel>
          ) {
            try {
              if(response.body()!!.flag == 105){
                val intent = Intent(this@ConfirmPickupPickerActivity, LookingForDriverActivity::class.java)
                intent.putExtra("session_id",response.body()!!.sessionId.toString())
                startActivity(intent)
              }else if(response.body()!!.flag == 101){
                logoutUser()
              }else if(response.body()!!.flag == 401){
                logoutUser()
              }else if(response.body()!!.flag == 103){
                errorDialog(response.body()!!.error ?: "")
              }else if(response.body()!!.flag == 755){
                outstandingDialog(response.body()!!.message ?: "")
              }else if(response.body()!!.flag == 408){
               somethingWentWrongDialog()
              }

            } catch (e: Exception) {
              logger.e("Exception occurred", e)
            }
          }

          override fun onFailure(call: Call<RequestRideModel>, t: Throwable) {
            logger.e("Throwable occurred", t)
            Toast.makeText(
              this@ConfirmPickupPickerActivity,
              getString(R.string.we_are_unable_to_process_your_request),
              Toast.LENGTH_SHORT
            ).show()
          }
        })
      } catch (e: Exception) {
        logger.e("Exception occurred", e)
      }
    }
  }

  fun logoutUser() {
    try {
      Preferences.clearPreference(this)
      runOnUiThread {

        val intent = Intent(this, SessionExpiredActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
       /* val builder = AlertDialog.Builder(this, AlertDialog.THEME_DEVICE_DEFAULT_LIGHT)
        builder.setMessage(this.getResources().getString(R.string.your_login_session_expired))
          .setTitle(this.getResources().getString(R.string.alert))
        builder.setCancelable(false)
        builder.setPositiveButton(
          resources.getString(R.string.ok)
        ) { dialog, which ->
          try {
            dialog.dismiss()
            val intent = Intent(this, SplashScreenActivity::class.java)
            intent.putExtra("no_anim", "yes")
            this.startActivity(intent)
            finish()
            overridePendingTransition(
              R.anim.left_in,
              R.anim.left_out
            )
          } catch (e: java.lang.Exception) {
            logger.i("excption logout: ${e.message}")
          }
        }
        val alertDialog = builder.create()
        alertDialog.show()*/
      }

      //TODO commented branch.io
//            Branch.getInstance(cont).logout();
    } catch (e: java.lang.Exception) {
      logger.e("Exception occurred", e)
    }
  }

  fun errorDialog(message:String) {
    try {
      runOnUiThread {
        val builder = AlertDialog.Builder(this)
        builder.setMessage(message)
          .setTitle(this.getResources().getString(R.string.alert))
        builder.setCancelable(false)
        builder.setPositiveButton(
          resources.getString(R.string.ok)
        ) { dialog, which ->
          try {
            dialog.dismiss()
            val intent = Intent(this,  HomeActivity::class.java)
            this.startActivity(intent)
            finish()
          } catch (e: java.lang.Exception) {
            logger.i("excption logout: ${e.message}")
          }
        }
        val alertDialog = builder.create()
        alertDialog.show()
      }

      //TODO commented branch.io
//            Branch.getInstance(cont).logout();
    } catch (e: java.lang.Exception) {
      logger.e("Exception occurred", e)
    }
  }


  fun outstandingDialog(message:String) {
    try {
      runOnUiThread {
        val builder = AlertDialog.Builder(this)
        builder.setMessage(message)
          .setTitle(this.getResources().getString(R.string.alert))
        builder.setCancelable(false)
        builder.setPositiveButton(
          resources.getString(R.string.ok)
        ) { dialog, which ->
          try {
            dialog.dismiss()
            val intent = Intent(this,  HomeActivity::class.java)
            this.startActivity(intent)
            finish()
          } catch (e: java.lang.Exception) {
            logger.i("excption logout: ${e.message}")
          }
        }
        val alertDialog = builder.create()
        alertDialog.show()
      }

      //TODO commented branch.io
//            Branch.getInstance(cont).logout();
    } catch (e: java.lang.Exception) {
      logger.e("Exception occurred", e)
    }
  }


}
