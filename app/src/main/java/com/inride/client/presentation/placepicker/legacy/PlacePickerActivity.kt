package com.inride.client.presentation.placepicker.legacy

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.content.res.ColorStateList
import android.graphics.Color
import android.location.Address
import android.net.ConnectivityManager
import android.os.AsyncTask
import android.os.Build
import android.os.Bundle
import android.os.Handler
import com.inride.client.core.util.AppLogger
import android.view.View
import android.view.WindowManager
import android.view.animation.AnimationUtils
import android.view.animation.OvershootInterpolator
import android.widget.*
import androidx.annotation.RequiresPermission
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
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
import com.inride.client.core.util.LocaleHelper
import com.inride.client.core.util.setSafeOnClickListener
import org.json.JSONObject
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseActivity
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.placepicker.legacy.CurrentModel.GetCurrenCityModel
import com.inride.client.core.common.MapStateListener
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.TouchableMapFragment
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


class PlacePickerActivity : BaseActivity(), OnMapReadyCallback{

  override val logger = AppLogger.create<PlacePickerActivity>()

  private lateinit var map: GoogleMap
  private lateinit var placeAutocomplete: AutocompleteSupportFragment
  private var googleApiKey: String? = null
  private var searchBarEnable: Boolean = false

  private lateinit var markerImage: ImageView
  private lateinit var markerSadowImageView: ImageView
  private lateinit var myLocationFab: ImageView
  private lateinit var placeNameTextView: TextView
  private lateinit var placeAddressTextView: TextView
  private lateinit var infoLayout: FrameLayout
  private lateinit var shimmerViewLayout: ConstraintLayout
  private lateinit var btnConfirmDestination: TextView
  private lateinit var text_message: TextView
  private lateinit var txt_Subtext: TextView
  private lateinit var placeProgressBar: ProgressBar
  private lateinit var btnBack: ImageView
  private lateinit var btnBackWhenNoInternet: ImageView
  private lateinit var relInternet: RelativeLayout
  private lateinit var btn_confirm_Regiondestination: TextView
  private lateinit var ll_showLocationRegion: LinearLayout
  private lateinit var ll_Success: LinearLayout

  private var latitude = Constants.DEFAULT_LATITUDE
  private var longitude = Constants.DEFAULT_LONGITUDE

  private var destinationLatitude = Constants.DEFAULT_LATITUDE
  private var destinationLongitude = Constants.DEFAULT_LONGITUDE

  private var initLatitude = Constants.DEFAULT_LATITUDE
  private var initLongitude = Constants.DEFAULT_LONGITUDE

  private var newLatitude = Constants.DEFAULT_LATITUDE
  private var newtLongitude = Constants.DEFAULT_LONGITUDE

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
  private var isSource: Int = 0
  private var isEditDestination: Boolean = false
  private var myaddress: String = ""
  private var newFullAddress: String = ""
  private var newshortAddress: String = ""
  var mapTouchFragment: TouchableMapFragment? = null
  private var mReciever: BroadcastReceiver? = null
  fun broadcastIntent() {
    registerReceiver(mReciever, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
  }

  fun setStatusBarColor() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
      val window = window
      window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
      window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
      window.statusBarColor = ContextCompat.getColor(this, R.color.white)
      getWindow().navigationBarColor = Color.WHITE
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    setStatusBarColor();
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_place_picker)
    getIntentData()

    mReciever = MyReceiver(this)
    broadcastIntent()

    if (searchBarEnable) {
      showSearchBar()
    }

    bindViews()

    // Obtain the SupportMapFragment and get notified when the map is ready to be used.
    val mapFragment = supportFragmentManager
      .findFragmentById(R.id.map) as SupportMapFragment
    mapFragment.getMapAsync(this)



    myLocationFab.setSafeOnClickListener {

      var currentLatitude = Preferences.get(this, Preferences.KEY_LATITUDE).toDouble()
      var currentLongitude = Preferences.get(this, Preferences.KEY_LONGITUDE).toDouble()


      if(this::map.isInitialized) {
        if(isSource == 1){
          map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(
              LatLng(currentLatitude, currentLongitude),
              sourcezoom
            ),300,null
          )
        }else{
          map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(
              LatLng(currentLatitude, currentLongitude),
              zoom
            ),300,null
          )
        }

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
          if(isSource == 1)
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), sourcezoom))
          else if(isSource == 2)
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), zoom))
          else
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), zoom))
        }
      }

      override fun onError(error: Status) {
        logger.d("Place selection error: $error")
      }
    })
  }

  fun endActivity(){
    val intent = Intent(applicationContext, HomeActivity::class.java)
    startActivity(intent)
  }
  private fun bindViews() {
    markerImage = findViewById(R.id.marker_image_view)
    markerSadowImageView = findViewById(R.id.marker_shadow_image_view)
    myLocationFab = findViewById(R.id.my_location_button)
    placeNameTextView = findViewById(R.id.text_view_place_name)
    placeAddressTextView = findViewById(R.id.text_view_place_address)
    btnConfirmDestination = findViewById(R.id.btn_confirm_destination)
    text_message = findViewById(R.id.text_message)
    txt_Subtext = findViewById(R.id.txt_Subtext)

    mapTouchFragment =
      supportFragmentManager.findFragmentById(R.id.map) as TouchableMapFragment?

    btn_confirm_Regiondestination = findViewById(R.id.btn_confirm_Regiondestination)
    if(isSource == 1)
      btnConfirmDestination.text = getString(R.string.confirm_location)
    else  if(isSource == 2)
      btnConfirmDestination.text = getString(R.string.confirm_destination)
    else
      btnConfirmDestination.text = getString(R.string.saved_location)

    infoLayout = findViewById(R.id.info_layout_view)
    shimmerViewLayout = findViewById(R.id.shimmer_view_dialog)
    placeProgressBar = findViewById(R.id.progress_bar_place)
    btnBack = findViewById(R.id.btnBack)
    btnBackWhenNoInternet = findViewById(R.id.btnBackWhenNoInternet)
    ll_showLocationRegion = findViewById(R.id.ll_showLocationRegion)
    ll_Success = findViewById(R.id.ll_Success)

    if (isSource == 1) {
      markerImage.setImageResource(R.drawable.ic_source_pin);
    }else if (isSource == 2) {
      markerImage.setImageResource(R.drawable.ic_destination_pin);
    }else{
      markerImage.setImageResource(R.drawable.ic_destination_pin);
    }

    btnBack.setSafeOnClickListener {
      finish()
    }

    btnBackWhenNoInternet.setSafeOnClickListener {
      finish()
    }
    btnConfirmDestination.setSafeOnClickListener {
      if (fullAddress != null) {
        if(isSource == 1){
          val returnIntent = Intent()
          returnIntent.putExtra("sourceLatitude",latitude)
          returnIntent.putExtra("sourceLongitude",longitude)
          returnIntent.putExtra("fullAddress",fullAddress)
          returnIntent.putExtra("shortAddress",Utils.shorAddres(fullAddress))
          setResult(RESULT_OK, returnIntent)
          finish()
        }else if(isSource == 2){
//          val returnIntent = Intent(this@PlacePickerActivity, FindADriverActivity::class.java)
//          returnIntent.putExtra("sourceLatitude",latitude)
//          returnIntent.putExtra("sourceLongitude",longitude)
//          returnIntent.putExtra("destinationLatitude",destinationLatitude)
//          returnIntent.putExtra("destinationLongitude",destinationLongitude)
//          returnIntent.putExtra("fullAddress",fullAddress)
//          returnIntent.putExtra("shortAddress",Utils.shorAddres(fullAddress))
//
//          Preferences.save(this,Preferences.KEY_SOURCE_LAT,latitude.toString());
//          Preferences.save(this,Preferences.KEY_SOURCE_LONG,longitude.toString());
//          Preferences.save(this,Preferences.KEY_DESTINATION_LAT,destinationLatitude.toString());
//          Preferences.save(this,Preferences.KEY_DESTINATION_LONG,destinationLongitude.toString());
//          Preferences.save(this,Preferences.KEY_DESTINATION_NAME,fullAddress);
//
//          startActivity(returnIntent)
        }else{
          val returnIntent = Intent()
          returnIntent.putExtra("sourceLatitude",latitude)
          returnIntent.putExtra("sourceLongitude",longitude)
          returnIntent.putExtra("fullAddress",fullAddress)
          returnIntent.putExtra("shortAddress",Utils.shorAddres(fullAddress))
          setResult(RESULT_OK, returnIntent)
          finish()
        }



      } else {
        Toast.makeText(this@PlacePickerActivity, R.string.no_address, Toast.LENGTH_LONG)
          .show()
        val returnIntent = Intent()
        returnIntent.putExtra(Constants.ADDRESS_INTENT, "")
        setResult(RESULT_CANCELED, returnIntent)
        finish()
      }
    }



  }

 /* private fun sendOnlyCoordinates() {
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
    isSource = intent.getIntExtra(Constants.IS_SOURCE, 0)
    isEditDestination = intent.getBooleanExtra(Constants.IS_EditDestination, false)

  }

  private fun setIntentCustomization() {
    markerSadowImageView.visibility = if (hideMarkerShadow) View.GONE else View.VISIBLE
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
      placeNameTextView.setTextColor(ContextCompat.getColor(this, primaryTextColorRes))
    }
    if (secondaryTextColorRes != -1) {
      placeAddressTextView.setTextColor(ContextCompat.getColor(this, secondaryTextColorRes))
    }
    if (bottomViewColorRes !=-1) {
      // infoLayout.setBackgroundColor(ContextCompat.getColor(this, bottomViewColorRes))
    }
    myLocationFab.visibility = if(hideLocationButton) View.INVISIBLE else View.VISIBLE
  }

  @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
  override fun onMapReady(googleMap: GoogleMap) {
    map = googleMap

    map.setMyLocationEnabled(false);
    map.getUiSettings().setMyLocationButtonEnabled(false);

    map.setOnCameraMoveStartedListener {
      markerSadowImageView.visibility = View.VISIBLE
      logger.d("Map camera move started")
      if (markerImage.translationY == 0f && !disableMarkerAnimation) {
        markerImage.animate()
          .translationY(-25f)
          .setInterpolator(OvershootInterpolator())
          .setDuration(250)
          .start()
      }
    }

    var currentLatitude = Preferences.get(this, Preferences.KEY_LATITUDE).toDouble()
    var currentLongitude = Preferences.get(this, Preferences.KEY_LONGITUDE).toDouble()

    object : MapStateListener(map, mapTouchFragment!!, this@PlacePickerActivity) {
      override fun onMapTouched() {
      }

      override fun onMapReleased() {
        // Map released
      }

      override fun onMapUnsettled() {
        // Map unsettled
      }

      override fun onMapSettled() {
        // Map settled
        val dis =  Utils.distanceFrom_in_Km(
          currentLatitude,
          currentLongitude,
          map.cameraPosition.target.latitude,
          map.cameraPosition.target.longitude
        )
        logger.v("Map settled. Distance from current: $dis km")
        if (dis > 10) {
          myLocationFab.setVisibility(View.VISIBLE)
        } else {
          myLocationFab.setVisibility(View.VISIBLE)
        }
      }
    }


    map.setOnCameraIdleListener {
      markerSadowImageView.visibility = View.GONE
      logger.d("Map camera idle")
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

        //bouncingMarket(markerImage)
        runOnUiThread { setPlaceDetails(latitude, longitude, shortAddress, fullAddress) }
      }
    }

    if(isSource == 1){

      map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), Constants.DEFAULT_SOURCE_ZOOM))

      val handler = Handler()
      handler.postDelayed(Runnable {
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), Constants.SOURCE_ZOOM),400,null)
      }, 750)

    }
    else if(isSource == 2){
      map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), Constants.DEFAULT_ZOOM_ANIMATION))
      val handler = Handler()
      handler.postDelayed(Runnable {
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), zoom),400,null)
      }, 750)


    }

    else
      map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), sourcezoom))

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
    placeNameTextView.text = ""
    placeAddressTextView.text = ""
    placeProgressBar.visibility = View.VISIBLE
  }

  private fun setPlaceDetails(
    latitude: Double,
    longitude: Double,
    shortAddress: String,
    fullAddress: String
  ) {

    shimmerViewLayout.visibility= View.VISIBLE
    infoLayout.visibility= View.GONE

    if (latitude == -1.0 || longitude == -1.0) {
      placeNameTextView.text = ""
      placeAddressTextView.text = ""
      placeProgressBar.visibility = View.VISIBLE
      return
    }
    placeProgressBar.visibility = View.INVISIBLE

    placeNameTextView.text = if (shortAddress.isEmpty()) "Dropped Pin" else Utils.shorAddres(shortAddress)
    placeAddressTextView.text = fullAddress
    getCurrentCity(latitude, longitude,shortAddress)
  }



  private fun setAddress(
    latitude: Double,
    longitude: Double
  ) {
    runOnUiThread {
      callApiOpenStreetGeoCode(LatLng(latitude,longitude));
    }

    /*val geoCoder = Geocoder(this, Locale.getDefault())
    try {
      val addresses = geoCoder.getFromLocation(latitude, longitude, 1)
      this.addresses = addresses
      return if (addresses != null && addresses.size != 0) {
        fullAddress = address ?: ""es[0].getAddressLine(
            0
        ) // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
        shortAddress = generateFinalAddress(fullAddress).trim()
      } else {
        shortAddress = ""
        fullAddress = ""
      }
    } catch (e: Exception) {
      //Time Out in getting address
      e.message?.let { logger.e(it, e) }
      shortAddress = ""
      fullAddress = ""
      addresses = null
    }*/
  }

  private fun generateFinalAddress(
    address: String
  ): String {
    val s = address.split(",")
    return if (s.size >= 3) s[1] + "," + s[2] else if (s.size == 2) s[1] else s[0]
  }


  private fun callApiOpenStreetGeoCode(currentLatLng: LatLng) {

    placeNameTextView.text = ""
    placeAddressTextView.visibility=View.VISIBLE
    placeAddressTextView.text = ""
    placeAddressTextView.setHint(R.string.getting_address)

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

              setPlaceDetails(currentLatLng.latitude,currentLatLng.longitude,shortAddress,fullAddress)

            } catch (e: java.lang.Exception) {
              logger.e("geoCodeNew response parse error", e)
            }
          }

          override fun onFailure(call: Call<JsonObject>, t: Throwable) {
            Toast.makeText(
              this@PlacePickerActivity,
              getString(R.string.we_are_unable_to_process_your_request),
              Toast.LENGTH_SHORT
            ).show()
          }
        })
      } catch (e: java.lang.Exception) {
        logger.e("callApiOpenStreetGeoCode exception", e)
      }
    } else {
      Toast.makeText(
        this,
        this.getString(R.string.connection_lost_please_try_again),
        Toast.LENGTH_SHORT
      ).show()
    }
  }


  fun getCurrentCity(latitude: Double, longitude: Double,  shortAddress: String) {
    try {
      destinationLatitude = 0.0
      destinationLongitude = 0.0
      if (MyApplication.getInstance().isOnline()) {

        try {

          placeProgressBar.visibility = View.VISIBLE

          val params = HashMap<String, String>()
          params["access_token"] = Preferences.get(this,Preferences.ACCESS_TOKEN)
          if(isSource == 1){
            params[ "to_lat"] = "" + latitude.toString()
            params[ "to_long"] = "" + longitude.toString()
          }else if(isSource == 2){
            newLatitude = latitude
            newtLongitude = longitude

            params[ "from_lat"] = "" + initLatitude.toString()
            params[ "from_long"] = "" + initLongitude.toString()
            params[ "to_lat"] = "" + latitude.toString()
            params[ "to_long"] = "" + longitude.toString()
          }
          else{
            params[ "to_lat"] = "" + latitude.toString()
            params[ "to_long"] = "" + longitude.toString()
          }

          logger.d("getCurrentCity params: ${JSONObject(params as Map<*, *>?)}")

          val apiInterface = ApiClient.client.create(
            ApiInterface::class.java
          )
          val resultCall = apiInterface.getCurrentCityCallback(params)
          resultCall.enqueue(object : Callback<GetCurrenCityModel> {
            override fun onResponse(call: Call<GetCurrenCityModel>, response: Response<GetCurrenCityModel>) {
              shimmerViewLayout.visibility= View.GONE
              infoLayout.visibility= View.VISIBLE
              placeProgressBar.visibility = View.GONE
              try {

                   if(response.body()?.flag == 143){

                     destinationLatitude = latitude
                     destinationLongitude = longitude

                   ll_showLocationRegion.visibility = View.INVISIBLE
                   ll_Success.visibility = View.VISIBLE
                   placeAddressTextView.visibility = View.GONE

                   if (isSource == 2){
                     val fromaddress = response.body()?.fromAddressName ?: ""
                     newFullAddress  = fromaddress ?: ""
                     newshortAddress  = fromaddress ?: ""
                     val currency = response.body()?.matchCity?.currency ?: ""
                     val regionName = response.body()?.activeCity?.get(0)?.region?.get(0)?.regionName ?: ""

                     try{
                       val address = response.body()?.fromAddressName ?: ""
                       fullAddress = address ?: ""
                       placeNameTextView.text=address
                     }
                     catch (exception: Exception){
                       logger.e("getCurrentCity fromAddressName parse error", exception)
                     }
                   }
                     if (isSource == 1){
                       try{
                         val address = response.body()?.toAddressName ?: ""
                         placeNameTextView.text=address
                         fullAddress = address ?: ""
                       }
                       catch (exception: Exception){
                         logger.e("toAddressName parse error", exception)
                       }
                     }
                   else{
                       try{
                         val address = response.body()?.toAddressName ?: ""
                         placeNameTextView.text=address
                         fullAddress = address ?: ""
                       }
                       catch (exception: Exception){
                         logger.e("toAddressName parse error", exception)
                       }
                   }
                 }else if(response.body()?.flag == 151){
                   ll_Success.visibility = View.INVISIBLE
                   ll_showLocationRegion.visibility = View.VISIBLE

                   text_message.text=getString(R.string.bee_not_available)
                   txt_Subtext.text=getString(R.string.bee_select_another_resion)
                   if (isSource == 1){
                     btn_confirm_Regiondestination.text=getString(R.string.confirm_location)
                   }else if (isSource == 2){
                       btn_confirm_Regiondestination.text=getString(R.string.confirm_destination)
                   }else{
                       btn_confirm_Regiondestination.text="Saved Location"
                   }
                 }else if(response.body()?.flag == 143){
                   ll_Success.visibility = View.INVISIBLE
                   ll_showLocationRegion.visibility = View.VISIBLE
                   text_message.text=getString(R.string.long_distance)
                   txt_Subtext.text=getString(R.string.another_location)
                   if (isSource == 1){
                     btn_confirm_Regiondestination.text=getString(R.string.confirm_location)
                   }else  if (isSource == 2){
                     btn_confirm_Regiondestination.text=getString(R.string.confirm_destination)
                   }else{
                     btn_confirm_Regiondestination.text=getString(R.string.saved_location)
                   }
                 }

              } catch (e: java.lang.Exception) {
                logger.e("getCurrentCity result parse error", e)
                ll_showLocationRegion.visibility = View.VISIBLE
                ll_Success.visibility = View.INVISIBLE
                placeProgressBar.visibility = View.GONE
                text_message.text=getString(R.string.bee_not_available)
                txt_Subtext.text=getString(R.string.bee_select_another_resion)
                if (isSource == 1){
                  btn_confirm_Regiondestination.text=getString(R.string.confirm_location)
                }else  if (isSource == 2){
                  btn_confirm_Regiondestination.text=getString(R.string.confirm_destination)
                }else{
                  btn_confirm_Regiondestination.text=getString(R.string.saved_location)
                }
              }
            }

            override fun onFailure(call: Call<GetCurrenCityModel>, t: Throwable) {
              logger.e("getCurrentCity failure", t)
              placeProgressBar.visibility = View.GONE
              Toast.makeText(
                this@PlacePickerActivity,
                getString(R.string.we_are_unable_to_process_your_request),
                Toast.LENGTH_SHORT
              ).show()
            }
          })
        } catch (e: java.lang.Exception) {
          logger.e("getCurrentCity exception", e)
        }
      }

    } catch (e: Exception) {
      logger.e("getCurrentCity outer exception", e)
      // DialogPopup.dismissLoadingDialog()
    }

  }

  public fun  bouncingMarket(ivLocationMarker:ImageView) {
    ivLocationMarker.clearAnimation()
    val anim = AnimationUtils.loadAnimation(this, R.anim.bounce_view)
    ivLocationMarker.startAnimation(anim)
  }


}
