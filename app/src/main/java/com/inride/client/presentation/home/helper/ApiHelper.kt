package com.inride.client.presentation.home.helper

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import com.inride.client.core.util.AppLogger
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.google.android.material.bottomsheet.BottomSheetBehavior
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.PolylineOptions
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.LocationGuard
import com.inride.client.core.util.LocaleHelper
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.domain.models.fetchaddress.FetchAddress
import com.inride.client.domain.models.hometab.HomeTabListModel
import com.inride.client.domain.models.isInRide.IsInRideModel
import com.inride.client.domain.models.regionfare.Driver
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.domain.models.regionfare.RegionFareModel
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.domain.models.settingModel.SettingResponse
import com.inride.client.domain.models.verifyOTP.MapPriority
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority
import com.inride.client.presentation.schedule.ScheduleNewModel
import com.inride.client.R
import com.inride.client.core.util.EncryptionUtils
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.BiddingTextHelper
import com.inride.client.core.util.Utils
import com.inride.client.presentation.adapters.GoogleMapAutocompleteAdapter
import com.inride.client.presentation.adapters.SelfSearchAutocompleteAdapter
import com.inride.client.presentation.adapters.ViewPager2Adapter
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.wallet.AddDifferenceWalletActivity
import com.inride.client.core.common.ZoomIcon
import com.inride.client.data.cache.FindDriverSessionCache
 import com.inride.client.presentation.rating.RatingScreenActivity
import com.inride.client.presentation.startbid.StartBidActivity
import com.inride.client.data.remote.response.autocompleteResponse.PlacesAutocompleteResponse
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.inride.client.core.util.AddressUtil
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.data.cache.ApiCacheManager
import com.inride.client.core.network.socket.SocketSessionController

import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.home.ui.PromoBannerUiState

import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class ApiHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<ApiHelper>()

    /**
     * Returns latitude/longitude as non-zero String, falling back to Preferences if the
     * activity value is 0.0 (not yet set from lastEngagementInfo or location picker).
     */
    private fun safeCoordinate(value: Double, prefKey: String, isLatitude: Boolean): String? {
        val direct = value.toString()
        val directValid = if (isLatitude) {
            LocationGuard.isValidLatitude(direct)
        } else {
            LocationGuard.isValidLongitude(direct)
        }
        if (directValid) return direct

        val saved = Preferences.get(activity.mContext, prefKey)
        val savedValid = if (isLatitude) {
            LocationGuard.isValidLatitude(saved)
        } else {
            LocationGuard.isValidLongitude(saved)
        }
        return if (savedValid) saved else null
    }

    private fun putCoordinatePairOrAbort(
        params: MutableMap<String, String>,
        latitudeParamKey: String,
        longitudeParamKey: String,
        latitude: Double,
        longitude: Double,
        latitudePrefKey: String,
        longitudePrefKey: String,
        apiName: String
    ): Boolean {
        val validLatitude = safeCoordinate(latitude, latitudePrefKey, isLatitude = true)
        val validLongitude = safeCoordinate(longitude, longitudePrefKey, isLatitude = false)
        return if (LocationGuard.putIfValid(params, latitudeParamKey, longitudeParamKey, validLatitude, validLongitude)) {
            true
        } else {
            logger.w("$apiName blocked: invalid coordinates for $latitudeParamKey/$longitudeParamKey")
            false
        }
    }

    private fun putStoredCurrentLocationOrAbort(
        params: MutableMap<String, String>,
        latitudeParamKey: String,
        longitudeParamKey: String,
        apiName: String
    ): Boolean {
        val coordinates = HomeUtil.getValidatedCurrentCoordinates(activity.mContext)
        return if (coordinates != null &&
            LocationGuard.putIfValid(params, latitudeParamKey, longitudeParamKey, coordinates.latitude, coordinates.longitude)
        ) {
            true
        } else {
            logger.w("$apiName blocked: stored current location is invalid or unavailable")
            false
        }
    }

    /**
     * Returns the actual pickup address for API calls.
     * If KEY_SOURCE_NAME contains "Current Location" label text (for display),
     * returns the real geocoded address from KEY_CURRENT_LOCATION instead.
     * Never returns the literal "Current Location" label to the API.
     */
    /**
     * Retrieves the pickup address from preferences, ensuring it's not a server-side placeholder.
     * If a placeholder (like "NO_PICKUP_ADDRESS") is found, it falls back to the geocoded current location.
     */
    /**
     * Returns the actual pickup address for API calls.
     * If KEY_SOURCE_NAME contains "Current Location" label text (for display) or a server placeholder,
     * returns the real geocoded address from KEY_CURRENT_LOCATION instead.
     * Never returns literal placeholders like "NO_PICKUP_ADDRESS" to the API.
     */
    fun safePickupAddress(): String {
        // Priority 1: In-memory selected location (set by SearchResultClick/Map/History)
        val mem = activity.selectedSourceLocation?.address ?: ""
        if (mem.isNotEmpty() && !AddressUtil.isPlaceHolderLabel(mem, activity.mContext)) {
            return mem
        }
        
        // Priority 2: Preference-based resolution
        return AddressUtil.getActualPickupAddress(activity.mContext)
    }

    fun safeDropAddress(): String {
        // Priority 1: In-memory selected location
        val mem = activity.selectedDestinationLocation?.address ?: ""
        if (mem.isNotEmpty() && !AddressUtil.isPlaceHolderLabel(mem, activity.mContext)) {
            return mem
        }
        
        // Priority 2: Preference-based resolution
        return AddressUtil.getActualDropAddress(activity.mContext)
    }

    fun callFetchAddress(type: String) {
        logger.d("callFetchAddress type: $type")
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                if (!putStoredCurrentLocationOrAbort(params, "latitude", "longitude", "callFetchAddress")) {
                    return
                }
                HomeUtil().putDefaultParams(params)
                @Suppress("UNCHECKED_CAST")
                logger.i("CallFetchAddress Request: ${JSONObject(params as Map<Any, Any>)}")

                val resultCall = apiInterface.fetchUserAddressNew(params)
                resultCall.enqueue(object : Callback<FetchAddress?> {
                    override fun onResponse(
                        call: Call<FetchAddress?>,
                        response: Response<FetchAddress?>
                    ) {
                        try {
                            logger.i("CallFetchAddress Response: ${response.body()}")
                            if (response.body()!!.flag == 401 || response.body()!!.flag == 101) {
                                activity.logoutUser()
                            } else {
                                if (response.body()!!.flag == 200) {
                                    val timeStampFormat = java.text.SimpleDateFormat("dd/MM/yyyy")
                                    val myDate = java.util.Date()
                                    val currentDate = timeStampFormat.format(myDate)
                                    Preferences.save(
                                        activity.mContext,
                                        Preferences.KEY_LAST_SYNC_DATE,
                                        currentDate
                                    )
                                    logger.d("Last sync date saved: $currentDate")

                                    activity.homeTabListModel!!.clear()
                                    Preferences.save(activity.mContext, Preferences.KEY_HOME_TAB_LIST, "")
                                    activity.setupRecentLocationOnHome(
                                        response.body()!!.data?.savedAddress?.toMutableList() ?: mutableListOf(),
                                        response.body()!!.data?.recent?.toMutableList() ?: mutableListOf()
                                    )
                                } else if (response.body()!!.flag == 401) {
                                    activity.logoutUser()
                                } else if (response.body()!!.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                    if (!activity.isDialodShow()) {
                                        activity.somethingWentWrongDialog()
                                    }
                                } else {
                                    callHomeTabList()
                                }
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }

                    override fun onFailure(call: Call<FetchAddress?>, t: Throwable) {
                        logger.e("Throwable occurred", t)
                        if (!activity.isDialodShow()) {
                            activity.somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callHomeTabList() {
        activity.binding!!.includeHomeInitial.shimmerViewHome.startShimmer()
        activity.binding!!.includeHomeInitial.shimmerViewHome.visibility = View.VISIBLE
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                if (!putStoredCurrentLocationOrAbort(params, "latitude", "longitude", "callHomeTabList")) {
                    activity.binding!!.includeHomeInitial.shimmerViewHome.stopShimmer()
                    activity.binding!!.includeHomeInitial.shimmerViewHome.visibility = View.GONE
                    return
                }
                HomeUtil().putDefaultParams(params)
                @Suppress("UNCHECKED_CAST")
                logger.i("FindADriver Params: ${JSONObject(params as Map<Any, Any>)}")

                val resultCall = apiInterface.callHomeTabListCallback(params)
                resultCall.enqueue(object : Callback<HomeTabListModel?> {
                    override fun onResponse(
                        call: Call<HomeTabListModel?>,
                        response: Response<HomeTabListModel?>
                    ) {
                        try {
                            if (response.code() == 401 || response.code() == 401) {
                                activity.logoutUser()
                            } else {
                                if (response.body()!!.flag == 200) {
                                    activity.binding!!.includeHomeInitial.shimmerViewHome.stopShimmer()
                                    activity.binding!!.includeHomeInitial.shimmerViewHome.visibility = View.GONE
                                    activity.homeTabListModel!!.clear()
                                    activity.binding!!.includeHomeInitial.tabs.removeAllTabs()
                                    activity.binding!!.includeHomeInitial.tabsInside.removeAllTabs()
                                    activity.homeTabListModel!!.addAll(response.body()!!.data ?: emptyList())

                                    if (activity.homeTabListModel != null && activity.homeTabListModel!!.size > 0) {
                                        for (i in activity.homeTabListModel!!.indices) {
                                            val mHomeTabInside = activity.homeTabListModel!!.get(i)!!.list?.toMutableList() ?: mutableListOf()
                                            mHomeTabInside.removeAll {
                                                it.addressName == activity.getString(R.string.current_location) || it.addressName == "Set On Map"
                                            }
                                            val mTabList = com.inride.client.domain.models.hometab.List()
                                            mTabList.addressName = activity.getString(R.string.current_location)
                                            mTabList.addressDes = "Set your current location"
                                            mHomeTabInside.add(0, mTabList)

                                            val mTabList1 = com.inride.client.domain.models.hometab.List()
                                            mTabList1.addressName = "Set On Map"
                                            mTabList1.addressDes = "Set location on map"
                                            mHomeTabInside.add(1, mTabList1)
                                            
                                            activity.homeTabListModel!!.get(i)!!.list = mHomeTabInside
                                        }
                                    }
                                    val gson = GsonBuilder().create()
                                    val myJson = gson.toJson(activity.homeTabListModel)
                                    Preferences.save(activity.mContext, Preferences.KEY_HOME_TAB_LIST, myJson)

                                    @Suppress("DEPRECATION")
                                    activity.viewPagerAdapter = ViewPager2Adapter(
                                        activity.mContext,
                                        activity.supportFragmentManager,
                                        androidx.fragment.app.FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                                        activity.homeTabListModel!!.size,
                                        activity.homeTabListModel,
                                        "1",
                                        activity.lifecycle
                                    )

                                    for (i in 0..<activity.viewPagerAdapter!!.itemCount) {
                                        activity.binding!!.includeHomeInitial.tabs.addTab(
                                            activity.binding!!.includeHomeInitial.tabs.newTab().setText(activity.homeTabListModel!!.get(i)!!.typeName)
                                        )
                                    }

                                    activity.binding!!.includeHomeInitial.tabs.setTabGravity(com.google.android.material.tabs.TabLayout.GRAVITY_FILL)
                                    activity.binding!!.includeHomeInitial.viewPager.setAdapter(activity.viewPagerAdapter)

                                    @Suppress("DEPRECATION")
                                    activity.viewPagerAdapterInside = ViewPager2Adapter(
                                        activity.mContext,
                                        activity.supportFragmentManager,
                                        androidx.fragment.app.FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                                        activity.homeTabListModel!!.size,
                                        activity.homeTabListModel,
                                        "2",
                                        activity.lifecycle
                                    )

                                    for (i in 0..<activity.viewPagerAdapterInside!!.itemCount) {
                                        activity.binding!!.includeHomeInitial.tabsInside.addTab(
                                            activity.binding!!.includeHomeInitial.tabsInside.newTab().setText(activity.homeTabListModel!!.get(i)!!.typeName)
                                        )
                                    }
                                    activity.binding!!.includeHomeInitial.tabsInside.setTabGravity(com.google.android.material.tabs.TabLayout.GRAVITY_FILL)
                                    activity.binding!!.includeHomeInitial.viewPagerInside.setAdapter(activity.viewPagerAdapterInside)

                                    // Sync tab data to Compose Where-To UI
                                    activity.refreshWhereToTabs()
                                } else if (response.body()!!.flag == 401) {
                                    activity.logoutUser()
                                } else if (response.body()!!.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                    if (!activity.isDialodShow()) {
                                        activity.somethingWentWrongDialog()
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }

                    override fun onFailure(call: Call<HomeTabListModel?>, t: Throwable) {
                        logger.e("Throwable occurred", t)
                        if (!activity.isDialodShow()) {
                            activity.somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callGetSetting() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                if (!putStoredCurrentLocationOrAbort(params, "latitude", "longitude", "callGetSetting")) {
                    return
                }
                HomeUtil().putDefaultParams(params)
                @Suppress("UNCHECKED_CAST")
                logger.i("callGetSetting Params: ${JSONObject(params as Map<Any, Any>)}")

                val resultCall = apiInterface.getSettingCallback(params)
                resultCall.enqueue(object : Callback<SettingResponse?> {
                    override fun onResponse(
                        call: Call<SettingResponse?>,
                        response: Response<SettingResponse?>
                    ) {
                        try {
                            if (response.body()!!.flag == 200) {
                                val gson2 = Gson()
                                if (Preferences.get(activity.mContext, Preferences.ENCRYPTION_URLS).orEmpty().contains("get_settings")) {
                                    val decryptedData = EncryptionUtils.decrypt(response.body()!!.encryptData ?: "")
                                    val settingResponse = gson2.fromJson<com.inride.client.domain.models.settingModel.Data?>(
                                        decryptedData,
                                        com.inride.client.domain.models.settingModel.Data::class.java
                                    )
                                    logger.d("Decrypted Setting Data: $decryptedData")
                                    response.body()!!.data = settingResponse
                                } else if (response.body()!!.data == null && !response.body()!!.encryptData.isNullOrEmpty()) {
                                    // Fallback: server sent encrypted data but ENCRYPTION_URLS doesn't list get_settings
                                    try {
                                        val decryptedData = EncryptionUtils.decrypt(response.body()!!.encryptData ?: "")
                                        if (!decryptedData.isNullOrEmpty()) {
                                            val settingResponse = gson2.fromJson<com.inride.client.domain.models.settingModel.Data?>(
                                                decryptedData,
                                                com.inride.client.domain.models.settingModel.Data::class.java
                                            )
                                            response.body()!!.data = settingResponse
                                            logger.d("get_settings: fallback decryption succeeded")
                                        }
                                    } catch (e: Exception) {
                                        logger.e("get_settings: fallback decryption failed", e)
                                    }
                                }

                                Preferences.save(
                                    activity.mContext,
                                    Preferences.KEY_GOOGLE_MAP_KEY,
                                    response.body()!!.data?.mapKey ?: ""
                                )

                                val g_son = GsonBuilder().create()
                                val myJson = g_son.toJson(response.body())
                                logger.i("RegionCarResponse: $myJson")
                                activity.regionImages = response.body()!!.data?.regionImages?.toMutableList() ?: mutableListOf()

                                var last_message: String? = ""
                                var un_read_message_count = ""
                                if (response.body()!!.data?.last_message != null) {
                                    last_message = response.body()!!.data?.last_message
                                }
                                val unReadCount = response.body()!!.data?.un_read_message_count
                                if (unReadCount != null) {
                                    un_read_message_count = unReadCount
                                }

                                Preferences.save(activity.mContext, Preferences.LAST_MESSAGE, last_message ?: "")

                                // Delegate menu list setup to SideDrawerHelper
                                logger.d("get_settings: data=${response.body()!!.data != null}, encryptData=${response.body()!!.encryptData?.take(30)}, sideMenus=${response.body()!!.data?.sideMenus?.size}")
                                val sideMenus = response.body()!!.data?.sideMenus
                                if (sideMenus != null) {
                                    activity.sideDrawerHelper.setupMenuList(sideMenus, un_read_message_count)
                                }
                                Preferences.save(
                                    activity.mContext,
                                    Preferences.CURRENCY,
                                    response.body()!!.data?.cityData?.currency ?: ""
                                )
                                Preferences.save(
                                    activity.mContext,
                                    Preferences.SharingUrl,
                                    response.body()!!.data?.sharingUrl ?: ""
                                )

                                val gson = Gson()
                                BiddingTextHelper.saveBiddingText(
                                    context = activity.mContext,
                                    biddingText = response.body()!!.data?.biddingText,
                                    source = "get_settings",
                                    locale = com.inride.client.core.util.LocaleHelper.getLanguage(activity.mContext) ?: "en"
                                )
                                val cancellationReason = gson.toJson(response.body()!!.data?.cancellation)
                                Preferences.save(activity.mContext, Preferences.CANCELATION_REASON, cancellationReason)

                                activity.regionHourlyRate = response.body()!!.data?.cityHourlyRateList as? ArrayList<com.inride.client.domain.models.settingModel.CityHourlyRate?>?
                                val gsonList = GsonBuilder().create()
                                val hourlyRateList = gsonList.toJson(response.body()!!.data?.cityHourlyRateList)
                                Preferences.save(activity.mContext, Preferences.HOURLY_LIST, hourlyRateList)

                                if (response.body()!!.data?.cityData != null) {
                                    Preferences.save(
                                        activity.mContext,
                                        Preferences.CusetomerSupportNumber,
                                        response.body()!!.data?.cityData?.customer_support_number ?: ""
                                    )
                                    Preferences.save(
                                        activity.mContext,
                                        Preferences.Support_Chat,
                                        response.body()!!.data?.cityData?.whatApp_chat_number ?: ""
                                    )
                                }

                                // promoSetting field not available on SettingResponse.Data model
                                // Promo settings are read from Preferences.KEY_PROMO_SETTING elsewhere
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }

                    override fun onFailure(call: Call<SettingResponse?>, t: Throwable) {
                        logger.e("Throwable occurred", t)
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callGoogleMapAutoCompleteApi(searchKey: String?, sourceType: String?) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val lat = Preferences.get(activity, Preferences.KEY_LATITUDE)
                val longt = Preferences.get(activity, Preferences.KEY_LONGITUDE)
                val langugage = Preferences.get(activity, Preferences.KEY_LANGUAGE)
                val googleMapKey = Preferences.get(activity, Preferences.KEY_GOOGLE_MAP_KEY)
                val apiInterface =
                    ApiClient.googleMapClient.create<ApiInterface>(ApiInterface::class.java)

                val location = lat + "," + longt
                val local = LocaleHelper.getLanguage(MyApplication.getInstance())

                val resultCall = apiInterface.getAutoCompleteApi(
                    searchKey,
                    location,
                    "100",
                    langugage,
                    googleMapKey,
                    local
                )
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val g_son = GsonBuilder().create()
                            val myJson = g_son.toJson(mObj.toString())
                            logger.i("Search Response: $myJson")
                            val placesAutocompleteResponse = GsonBuilder().create().fromJson<PlacesAutocompleteResponse>(
                                mObj.toString(),
                                PlacesAutocompleteResponse::class.java
                            )

                            val googleMapAutocompleteAdapter = GoogleMapAutocompleteAdapter(
                                activity.mContext,
                                sourceType
                            )
                            googleMapAutocompleteAdapter.setList(
                                (placesAutocompleteResponse.predictions ?: arrayListOf()) as ArrayList<com.inride.client.data.remote.response.autocompleteResponse.Prediction?>
                            )
                            replaceRecyclerWithCompose(
                                activity.binding!!.includeHomeInitial.recyclerAutoCompleteSearch!!,
                                googleMapAutocompleteAdapter
                            )
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        logger.e("Throwable occurred", t)
                        if (!activity.isDialodShow()) {
                            activity.somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callCurrentLocation() {
        if (!MyApplication.getInstance().isOnline()) return

        val lat = Preferences.get(activity, Preferences.KEY_LATITUDE) ?: ""
        val longt = Preferences.get(activity, Preferences.KEY_LONGITUDE) ?: ""
        val local = LocaleHelper.getLanguage(MyApplication.getInstance()) ?: "en"

        // Use the standardized fallback mechanism
        performStandardReverseGeocode(
            lat = lat,
            longt = longt,
            local = local,
            onSuccess = { splitName ->
                Preferences.save(activity.mContext, Preferences.KEY_CURRENT_LOCATION, splitName)
                AddressUtil.syncPickupAddress(activity.mContext, splitName)
                activity.binding!!.includeHomeInitial.editTextSearchInitial.setText(splitName)
                activity.whereToState = activity.whereToState.copy(sourceText = splitName)
                activity.binding!!.includeHomeInitial.editTextSearchDestInitial.requestFocus()
                // Refresh SearchHelper cache so isCurrentLocationText() uses the new address
                activity.searchHelper.refreshCurrentLocationCache()
            },
            onFailure = {
                logger.e("All geocode attempts failed for callCurrentLocation")
            }
        )
    }

    private fun performStandardReverseGeocode(
        lat: String,
        longt: String,
        local: String,
        onSuccess: (String) -> Unit,
        onFailure: () -> Unit
    ) {
        // 1. Try primary REVERSE_GEOCODE_URL
        performGeocodeRequest(
            baseUrl = Constants.REVERSE_GEOCODE_URL,
            lat = lat,
            longt = longt,
            local = local,
            onSuccess = onSuccess,
            onFailure = {
                // 2. Fallback to public Nominatim
                logger.w("Primary geocode failed, attempting fallback to public Nominatim")
                performGeocodeRequest(
                    baseUrl = "https://nominatim.openstreetmap.org/reverse",
                    lat = lat ?: "",
                    longt = longt ?: "",
                    local = local ?: "en",
                    onSuccess = onSuccess,
                    onFailure = onFailure
                )
            }
        )
    }

    private fun performGeocodeRequest(
        baseUrl: String,
        lat: String,
        longt: String,
        local: String,
        onSuccess: (String) -> Unit,
        onFailure: () -> Unit
    ) {
        try {
            val apiInterface = ApiClient.openStreetClient.create(ApiInterface::class.java)
            val separator = if (baseUrl.contains("?")) "&" else "?"
            val finalUrl = "${baseUrl}${separator}lat=$lat&lon=$longt&zoom=18&format=jsonv2&accept-language=$local"

            logger.d("Requesting Geocode URL: $finalUrl")

            val resultCall = apiInterface.getGoogleDirection(finalUrl)
            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    try {
                        val body = response.body()
                        if (!response.isSuccessful || body == null) {
                            onFailure()
                            return
                        }

                        val mObj = JSONObject(body.toString())
                        if (mObj.has("error")) {
                            onFailure()
                            return
                        }

                        val splitName = mObj.optString("display_name", "")
                        if (splitName.isNotEmpty()) {
                            onSuccess(splitName)
                        } else {
                            onFailure()
                        }
                    } catch (e: Exception) {
                        logger.e("GeoCodeAPI parse error", e)
                        onFailure()
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    logger.e("GeoCodeAPI network failure", t)
                    onFailure()
                }
            })
        } catch (e: Exception) {
            logger.e("Exception in performGeocodeRequest", e)
            onFailure()
        }
    }

    fun callCurrentLocationFromSelfServer() {
        callCurrentLocation() // Now uses the same standardized fallback mechanism
    }

    fun callApiOpenStreetPolyline(linePosition: Int, modify: ArrayList<MapPriority?>) {
        logger.d("callApiOpenStreetPolyline started")
        if (MyApplication.getInstance().isOnline()) {
            try {
                // Always use default OSRM URL for OpenStreet fallback
                // Remote config ORS URL is handled separately by callSelfDirection()
                val baseUrl = Constants.ensureTrailingSlash(Constants.OPEN_STREET_POLYLINE_URL)
                val fullUrl = "${baseUrl}routed-car/route/v1/driving/" +
                    "${activity.sourceLongitude},${activity.sourceLatitude}" +
                    ";${activity.destinationLongitude},${activity.destinationLatitude}" +
                    "?overview=false&geometries=polyline&steps=true"
                logger.d("OpenStreet OSRM fullUrl=$fullUrl")

                val apiInterface = ApiClient.client
                    .create<ApiInterface>(ApiInterface::class.java)
                LocaleHelper.getLanguage(MyApplication.getInstance())
                logger.d("Requesting OpenStreet Polyline")
                val resultCall = apiInterface.getGoogleDirection(fullUrl)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        logger.d("OpenStreet onResponse: code=${response.code()}, url=${call.request().url}, isFromDriver=${activity.isFromDriver}, isToLong=${activity.isToLong}")
                        try {
                            if (!activity.isToLong) {
                                if (response.code() == 400) {
                                    val mObj = JSONObject(response.errorBody()!!.string())
                                    if (mObj.getString("code") == "NoRoute") {
                                    } else {
                                        Toast.makeText(activity.mContext, response.errorBody()!!.string(), Toast.LENGTH_SHORT).show()
                                    }
                                    activity.callPolylineAterFail(linePosition, modify)
                                } else {
                                    activity.lifecycleScope.launch {
                                        try {
                                            android.util.Log.d("ANR_TRACE", "polyline_parse_start")
                                            val parseStart = System.currentTimeMillis()
                                            
                                            val mLatLongListForPolyline = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                val mObj = JSONObject(response.body().toString())
                                                if (mObj.getString("code") == "NoRoute") {
                                                    throw Exception("NoRoute")
                                                }
                                                val responseBody = response.body().toString()
                                                val points: List<LatLng>
                                                if (mObj.has("routes")) {
                                                    mObj.getJSONArray("routes").getJSONObject(0)
                                                    points = Utils.getLatLngListFromOSM(responseBody)
                                                    logger.d("OpenStreet parsed as OSRM format, points=${points.size}")
                                                } else if (mObj.has("features")) {
                                                    points = Utils.extractLatLngFromSelfServer(responseBody)
                                                    logger.d("OpenStreet parsed as GeoJSON/ORS format, points=${points.size}")
                                                } else {
                                                    logger.e("OpenStreet unknown response format: ${responseBody.take(200)}")
                                                    throw Exception("Unknown format")
                                                }
                                                points
                                            }
                                            
                                            val parseDuration = System.currentTimeMillis() - parseStart
                                            android.util.Log.d("ANR_TRACE", "polyline_parse_done durationMs=$parseDuration")

                                            if (mLatLongListForPolyline.isNotEmpty()) {
                                                android.util.Log.d("ANR_TRACE", "polyline_ui_draw_start")
                                                val drawStart = System.currentTimeMillis()
                                                
                                                if (activity.pathToDropLocationPolyline != null) {
                                                    activity.pathToDropLocationPolyline!!.remove()
                                                }
                                                activity.pathToDropLocationPolylineOptions = PolylineOptions()

                                                activity.pathToDropLocationPolylineOptions!!.color(
                                                    androidx.core.content.ContextCompat.getColor(
                                                        activity.mContext,
                                                        R.color.dark_blue
                                                    )
                                                ).geodesic(true).zIndex(0f)

                                                activity.pathToDropLocationPolylineOptions!!.width(10f)

                                                for (z in mLatLongListForPolyline.indices) {
                                                    activity.pathToDropLocationPolylineOptions!!.add(mLatLongListForPolyline.get(z)!!)
                                                }

                                                if (activity.pathToDropLocationPolyline != null) {
                                                    activity.pathToDropLocationPolyline!!.remove()
                                                }
                                                activity.pathToDropLocationPolyline = activity.mMap!!.addPolyline(activity.pathToDropLocationPolylineOptions!!)

                                                activity.builder = LatLngBounds.Builder()
                                                activity.builder!!.include(mLatLongListForPolyline.get(0)!!).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size - 1)!!)

                                                activity.setupGoogleMap(800)
                                                
                                                val drawDuration = System.currentTimeMillis() - drawStart
                                                android.util.Log.d("ANR_TRACE", "polyline_ui_draw_done durationMs=$drawDuration")
                                            } else {
                                                activity.callPolylineAterFail(linePosition, modify)
                                            }
                                        } catch (e: Exception) {
                                            logger.e("Exception occurred in async polyline parsing", e)
                                            if (e.message == "NoRoute") {
                                                val mObj = JSONObject(response.body().toString())
                                                Toast.makeText(activity.mContext, mObj.getString("message"), Toast.LENGTH_SHORT).show()
                                            }
                                            activity.callPolylineAterFail(linePosition, modify)
                                        }
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                            activity.callPolylineAterFail(linePosition, modify)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        logger.e("OpenStreet onFailure: url=${call.request().url}, error=${t.message}")
                        activity.callPolylineAterFail(linePosition, modify)
                        if (t.message!!.lowercase(java.util.Locale.getDefault()).contains("failed to connect")) {
                            Toast.makeText(activity.mContext, activity.getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(activity.mContext, activity.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                        }
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
                activity.callPolylineAterFail(linePosition, modify)
            }
        }
    }

    fun callScheduleRideApi(selectedRegion: Region) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                activity.binding!!.includeFindDriver.RRLoader.visibility = View.VISIBLE
                activity.binding!!.includeFindDriver.buttonConfirmSchedule.isClickable = false
                activity.binding!!.includeFindDriver.buttonConfirmSchedule.isEnabled = false
                logger.i("Schedule Ride pickup time (Formate): ${activity.scheduleDateTimeFormate}")

                val utcScheduleDateTime = ConvertInUtc(activity.scheduleDateTimeFormate)
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                params["drop_location_address"] = safeDropAddress()
                params["pickup_location_address"] = AddressUtil.getActualPickupAddress(activity.mContext)
                params["promo_to_apply"] = "-1"
                params["pickup_time"] = utcScheduleDateTime
                params["region_id"] = (selectedRegion.regionId ?: 0).toString()
                params["preferred_payment_mode"] = "1"
                params["ride_distance"] = (selectedRegion.rideDistance ?: 0.0).toString()
                params["vehicle_type"] = (selectedRegion.vehicleType ?: 0).toString()
                val roundedFare = (selectedRegion.fare ?: 0.0).toString().toDoubleOrNull()?.let { kotlin.math.round(it).toLong().toString() } ?: (selectedRegion.fare ?: 0).toString()
                params["fare"] = roundedFare

                if (utcScheduleDateTime.isBlank()) {
                    logger.e("ScheduleRide error: pickup_time is empty (failed to convert ${activity.scheduleDateTimeFormate})")
                    activity.errorDialog("Fail", "Invalid pickup time format")
                    return
                }

                if (!putCoordinatePairOrAbort(
                        params,
                        "latitude",
                        "longitude",
                        activity.sourceLatitude,
                        activity.sourceLongitude,
                        Preferences.KEY_SOURCE_LAT,
                        Preferences.KEY_SOURCE_LONG,
                        "callScheduleRideApi"
                    ) || !putCoordinatePairOrAbort(
                        params,
                        "op_drop_latitude",
                        "op_drop_longitude",
                        activity.destinationLatitude,
                        activity.destinationLongitude,
                        Preferences.KEY_DESTINATION_LAT,
                        Preferences.KEY_DESTINATION_LONG,
                        "callScheduleRideApi"
                    )
                ) {
                    activity.binding!!.includeFindDriver.RRLoader.visibility = View.GONE
                    activity.binding!!.includeFindDriver.buttonConfirmSchedule.isClickable = true
                    activity.binding!!.includeFindDriver.buttonConfirmSchedule.isEnabled = true
                    return
                }

                HomeUtil().putDefaultParams(params)
                @Suppress("UNCHECKED_CAST")
                logger.i("ScheduleRide Request Params: ${JSONObject(params as Map<Any, Any>)}")

                val resultCall = apiInterface.scheduleNewRideCallback(params)
                resultCall.enqueue(object : Callback<ScheduleNewModel?> {
                    override fun onResponse(
                        call: Call<ScheduleNewModel?>,
                        response: Response<ScheduleNewModel?>
                    ) {
                        val gson = Gson()
                        val selectedRegionData = gson.toJson(response.body())
                        logger.i("ScheduleRide Response: $selectedRegionData")
                        if (response.body()!!.flag == 143 || response.body()!!.flag == 200) {
                            activity.isScheduleON = false
                            activity.ConfirmScheduleDialog(response)
                        } else if (response.body()!!.flag == 103) {
                            activity.errorDialog("Fail", response.body()!!.error)
                        } else if (response.body()!!.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            response.body()!!.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                        ) {
                            Utils.logoutUser(activity.mContext, activity)
                            activity.cancelFindDriverETATime()
                        } else if (response.body()!!.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                            activity.binding!!.includeFindDriver.RRLoader.visibility = View.GONE
                            activity.binding!!.includeFindDriver.buttonConfirmSchedule.isClickable = true
                            activity.binding!!.includeFindDriver.buttonConfirmSchedule.isEnabled = true
                            if (!activity.isDialodShow()) {
                                activity.somethingWentWrongDialog()
                            }
                        } else {
                            activity.binding!!.includeFindDriver.RRLoader.visibility = View.GONE
                            activity.binding!!.includeFindDriver.buttonConfirmSchedule.isClickable = true
                            activity.binding!!.includeFindDriver.buttonConfirmSchedule.isEnabled = true
                            if (!activity.isDialodShow()) {
                                activity.somethingWentWrongDialog()
                            }
                        }
                    }

                    override fun onFailure(call: Call<ScheduleNewModel?>, t: Throwable) {
                        activity.binding!!.includeFindDriver.RRLoader.visibility = View.GONE
                        activity.binding!!.includeFindDriver.buttonConfirmSchedule.isClickable = true
                        activity.binding!!.includeFindDriver.buttonConfirmSchedule.isEnabled = true
                        logger.e("Throwable occurred", t)
                        if (!activity.isDialodShow()) {
                            activity.somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                Constants.BASE_URL = Preferences.get(activity.mContext, Preferences.REMOTE_BASE_URL)
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callApiWhereToNearMe() {
        if (activity.isSingleMapRidePanelActive() || activity.isFromDriver) {
            logger.d("callApiWhereToNearMe skipped: ride is active or FindDriver is already open")
            return
        }
        logger.w("callApiWhereToNearMe internal debug")
        activity.mMap!!.clear()
        activity.activeRideMapHelper.resetMarkerReferences()
        activity.pathToDropLocationPolyline = null
        MarkerHelper().clearCustomerMarkers(activity.markersCustomers)

        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                params["drop_location_address"] = safeDropAddress()
                params["ride_distance"] = "0"
                params["pickup_location_address"] = AddressUtil.getActualPickupAddress(activity.mContext)
                params["promo_to_apply"] = "-1"
                params["ride_time"] = "0"
                params["requestType"] = "SEARCH"
                if (!putCoordinatePairOrAbort(
                        params,
                        "latitude",
                        "longitude",
                        activity.currentLatitude,
                        activity.currentLongitude,
                        Preferences.KEY_LATITUDE,
                        Preferences.KEY_LONGITUDE,
                        "callApiWhereToNearMe"
                    ) || !putCoordinatePairOrAbort(
                        params,
                        "op_drop_latitude",
                        "op_drop_longitude",
                        activity.currentLatitude,
                        activity.currentLongitude,
                        Preferences.KEY_LATITUDE,
                        Preferences.KEY_LONGITUDE,
                        "callApiWhereToNearMe"
                    )
                ) {
                    return
                }

                HomeUtil().putDefaultParams(params)
                @Suppress("UNCHECKED_CAST")
                logger.i("FindADriver-callApiWhereToNearMe Params: ${JSONObject(params as Map<Any, Any>)}")

                val resultCall = apiInterface.getRegionFareCallback(params)
                resultCall.enqueue(object : Callback<RegionFareModel?> {
                    override fun onResponse(
                        call: Call<RegionFareModel?>,
                        response: Response<RegionFareModel?>
                    ) {
                        if (!activity.isFromDriver) {
                            try {
                                if (response.body()!!.flag == 200) {
                                    val zoomLevel = activity.mMap!!.cameraPosition.zoom.toInt()
                                }
                            } catch (e: Exception) {
                                logger.e("Exception occurred", e)
                            }
                        }
                    }

                    override fun onFailure(call: Call<RegionFareModel?>, t: Throwable) {
                        logger.e("Throwable occurred", t)
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callApiWhereToDriverLookUpLoop() {
        // Note: Removed clearCustomerMarkers() that was destroying source/dest markers every 10s
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                params["drop_location_address"] = safeDropAddress()
                params["ride_distance"] = "0"
                params["pickup_location_address"] = AddressUtil.getActualPickupAddress(activity.mContext)
                params["promo_to_apply"] = "-1"
                params["ride_time"] = "0"
                params["requestType"] = "LOOP"
                if (!putCoordinatePairOrAbort(
                        params,
                        "latitude",
                        "longitude",
                        activity.currentLatitude,
                        activity.currentLongitude,
                        Preferences.KEY_LATITUDE,
                        Preferences.KEY_LONGITUDE,
                        "callApiWhereToDriverLookUpLoop"
                    ) || !putCoordinatePairOrAbort(
                        params,
                        "op_drop_latitude",
                        "op_drop_longitude",
                        activity.destinationLatitude,
                        activity.destinationLongitude,
                        Preferences.KEY_DESTINATION_LAT,
                        Preferences.KEY_DESTINATION_LONG,
                        "callApiWhereToDriverLookUpLoop"
                    )
                ) {
                    return
                }
                HomeUtil().putDefaultParams(params)
                @Suppress("UNCHECKED_CAST")
                logger.i("FindADriver-callApiWhereToNearMeLoop Params: ${JSONObject(params as Map<Any, Any>)}")

                val resultCall = apiInterface.getDriverLookUpCallback(params)
                resultCall.enqueue(object : Callback<com.inride.client.data.remote.response.driverLook.DriverLookUpModel?> {
                    override fun onResponse(
                        call: Call<com.inride.client.data.remote.response.driverLook.DriverLookUpModel?>,
                        response: Response<com.inride.client.data.remote.response.driverLook.DriverLookUpModel?>
                    ) {
                        try {
                            if (response.body()?.flag != 200) return

                            val responseBody = response.body()!!
                            val zoomLevel = activity.mMap?.cameraPosition?.zoom?.toInt() ?: 15

                            if (activity.isFromDriver) {
                                // On find-driver screen: update busy status from activeRegions
                                val activeRegions = responseBody.data?.activeRegions
                                logger.d("WhereToLoop isFromDriver=true, activeRegions=${activeRegions?.size}, drivers=${responseBody.data?.drivers?.size}")
                                if (activeRegions != null && activeRegions.size > 0) {
                                    // Update regions busy status
                                    if (activity.regions.isNotEmpty()) {
                                        for (i in activity.regions.indices) {
                                            val region = activity.regions[i] ?: continue
                                            val regId = region.regionId
                                            val isOldSelected = region.isSelected
                                            var isFoundInActiveRegions = false

                                            for (j in activeRegions.indices) {
                                                if (regId == activeRegions[j].regionId) {
                                                    isFoundInActiveRegions = true
                                                    region.isSelected = isOldSelected
                                                    val eta = activeRegions[j].nearestDriverEta
                                                    region.busy = eta == 0
                                                    region.nearestDriverEta = eta
                                                    region.nearestDriverDistance = activeRegions[j].nearestDriverDistance
                                                }
                                            }
                                            if (!isFoundInActiveRegions) {
                                                region.isSelected = isOldSelected
                                                region.busy = true
                                                region.nearestDriverEta = 0
                                                region.nearestDriverDistance = "0"
                                            }
                                        }
                                    }
                                    // Update Oldregions busy status
                                    if (activity.Oldregions.isNotEmpty()) {
                                        for (i in activity.Oldregions.indices) {
                                            val region = activity.Oldregions[i] ?: continue
                                            val regId = region.regionId
                                            val isOldSelected = region.isSelected
                                            var isFoundInActiveRegions = false

                                            for (j in activeRegions.indices) {
                                                if (regId == activeRegions[j].regionId) {
                                                    isFoundInActiveRegions = true
                                                    region.isSelected = isOldSelected
                                                    val eta = activeRegions[j].nearestDriverEta
                                                    region.busy = eta == 0
                                                    region.nearestDriverEta = eta
                                                    region.nearestDriverDistance = activeRegions[j].nearestDriverDistance
                                                }
                                            }
                                            if (!isFoundInActiveRegions) {
                                                region.isSelected = isOldSelected
                                                region.busy = true
                                                region.nearestDriverEta = 0
                                                region.nearestDriverDistance = "0"
                                            }
                                        }
                                    }
                                    // Update Secondregions busy status
                                    if (activity.Secondregions.isNotEmpty()) {
                                        for (i in activity.Secondregions.indices) {
                                            val region = activity.Secondregions[i] ?: continue
                                            val regId = region.regionId
                                            val isOldSelected = region.isSelected
                                            var isFoundInActiveRegions = false

                                            for (j in activeRegions.indices) {
                                                if (regId == activeRegions[j].regionId) {
                                                    isFoundInActiveRegions = true
                                                    region.isSelected = isOldSelected
                                                    val eta = activeRegions[j].nearestDriverEta
                                                    region.busy = eta == 0
                                                    region.nearestDriverEta = eta
                                                    region.nearestDriverDistance = activeRegions[j].nearestDriverDistance
                                                }
                                            }
                                            if (!isFoundInActiveRegions) {
                                                region.isSelected = isOldSelected
                                                region.busy = true
                                                region.nearestDriverEta = 0
                                                region.nearestDriverDistance = "0"
                                            }
                                        }
                                    }
                                } else {
                                    // No active regions — mark all as busy
                                    for (region in activity.regions.filterNotNull()) {
                                        region.nearestDriverEta = 0
                                        region.nearestDriverDistance = "0"
                                        region.busy = true
                                    }
                                    for (region in activity.Oldregions.filterNotNull()) {
                                        region.nearestDriverEta = 0
                                        region.nearestDriverDistance = "0"
                                        region.busy = true
                                    }
                                    for (region in activity.Secondregions.filterNotNull()) {
                                        region.nearestDriverEta = 0
                                        region.nearestDriverDistance = "0"
                                        region.busy = true
                                    }
                                }

                                // Refresh driver list from response
                                if (responseBody.data?.drivers != null) {
                                    if (activity.mDriverList != null) {
                                        for (driver in activity.mDriverList!!) {
                                            driver?.marker?.remove()
                                        }
                                        activity.mDriverList!!.clear()
                                    } else {
                                        activity.mDriverList = ArrayList()
                                    }
                                    for (i in responseBody.data.drivers.indices) {
                                        val mRegionDriver = Driver()
                                        mRegionDriver.bearing = responseBody.data.drivers[i].bearing
                                        mRegionDriver.driverId = responseBody.data.drivers[i].driverId
                                        mRegionDriver.distance = responseBody.data.drivers[i].distance
                                        mRegionDriver.region_id = responseBody.data.drivers[i].regionId
                                        mRegionDriver.historyIcon = responseBody.data.drivers[i].historyIcon
                                        mRegionDriver.latitude = responseBody.data.drivers[i].latitude
                                        mRegionDriver.longitude = responseBody.data.drivers[i].longitude
                                        mRegionDriver.vehicleType = responseBody.data.drivers[i].vehicleType
                                        activity.mDriverList!!.add(mRegionDriver)
                                    }
                                } else {
                                    if (activity.mDriverList != null) {
                                        for (driver in activity.mDriverList!!) {
                                            driver?.marker?.remove()
                                        }
                                        activity.mDriverList!!.clear()
                                    } else {
                                        activity.mDriverList = ArrayList()
                                    }
                                }

                                // Refresh vehicle list UI and map markers
                                activity.refreshVehicleLists(); activity.saveRegionCache()
                                activity.refreshDriverMarkers()
                            } else {
                                // Not on find-driver screen: basic driver population (first time only)
                                if (activity.mDriverList != null && activity.mDriverList!!.size == 0) {
                                    if (responseBody.data.drivers.size > 0) {
                                        for (i in responseBody.data.drivers.indices) {
                                            val mRegionDriver = Driver()
                                            mRegionDriver.bearing = responseBody.data.drivers[i].bearing
                                            mRegionDriver.driverId = responseBody.data.drivers[i].driverId
                                            mRegionDriver.distance = responseBody.data.drivers[i].distance
                                            mRegionDriver.region_id = responseBody.data.drivers[i].regionId
                                            mRegionDriver.historyIcon = responseBody.data.drivers[i].historyIcon
                                            mRegionDriver.latitude = responseBody.data.drivers[i].latitude
                                            mRegionDriver.longitude = responseBody.data.drivers[i].longitude
                                            mRegionDriver.vehicleType = responseBody.data.drivers[i].vehicleType
                                            activity.mDriverList!!.add(mRegionDriver)
                                        }
                                    }

                                    for (i in activity.mDriverList!!.indices) {
                                        if (activity.mDriverList!![i]!!.vehicleType === activity.mDriverList!![0]!!.vehicleType) {
                                            activity.mDriverList!![i]!!.marker = MarkerHelper().addCarMarkerAndGet(
                                                LatLng(activity.mDriverList!![i]!!.latitude ?: 0.0, activity.mDriverList!![i]!!.longitude ?: 0.0),
                                                activity.mMap, activity.mContext
                                            )
                                            ZoomIcon.setIconAsPerZoomLevelCategory(
                                                "3",
                                                activity.mContext,
                                                zoomLevel,
                                                activity.mDriverList!![i]!!,
                                                null,
                                                null
                                            )
                                        }
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }

                    override fun onFailure(
                        call: Call<com.inride.client.data.remote.response.driverLook.DriverLookUpModel?>,
                        t: Throwable
                    ) {
                        logger.e("Throwable occurred", t)
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
            }
        }
    }

    private fun stopRegionFareLoadingUi() {
        activity.shimmerLayout?.stopShimmer()
        activity.binding!!.includeFindDriver.shimmerViewContainerCarList.stopShimmer()
        activity.shimmer_view_container_two?.stopShimmer()
        activity.shimmerLayout?.visibility = View.GONE
        activity.binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.GONE
        activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.GONE
        activity.isRegionFareLoading = false
        activity.fareValidationState = com.inride.client.presentation.home.HomeActivity.FareValidationState.VALID
        android.util.Log.d("FIND_DRIVER_CTA", "stopRegionFareLoadingUi: cta_state_changed_to_valid")
        // Also restore confirm button — this function is called on in-flight-duplicate skip,
        // which hid buttons via the shimmer-start block but never gets an API response to
        // re-show them.
        activity.binding!!.includeFindDriver.btnConfirmRequestDisabled.visibility = View.GONE
        if (activity.isScheduleON) {
            activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.GONE
        } else {
            activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.GONE
        }
        android.util.Log.d("CONFIRM_BTN", "stopRegionFareLoadingUi → shimmer stopped, confirm button restored, isScheduleON=${activity.isScheduleON}")
    }

    private fun buildFindDriverRouteKey(
        sourceLat: Double,
        sourceLng: Double,
        destinationLat: Double,
        destinationLng: Double,
        pickupAddress: String,
        dropAddress: String
    ): String {
        return FindDriverSessionCache.buildRouteKey(
            sourceLat = sourceLat,
            sourceLng = sourceLng,
            destinationLat = destinationLat,
            destinationLng = destinationLng,
            pickupAddress = pickupAddress,
            dropAddress = dropAddress
        )
    }

    private fun buildCurrentFindDriverRouteKey(): String {
        val srcLat = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_LAT).toDoubleOrNull()
            ?: activity.sourceLatitude
        val srcLng = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_LONG).toDoubleOrNull()
            ?: activity.sourceLongitude
        val dstLat = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_LAT).toDoubleOrNull()
            ?: activity.destinationLatitude
        val dstLng = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_LONG).toDoubleOrNull()
            ?: activity.destinationLongitude
        return buildFindDriverRouteKey(
            sourceLat = srcLat,
            sourceLng = srcLng,
            destinationLat = dstLat,
            destinationLng = dstLng,
            pickupAddress = safePickupAddress(),
            dropAddress = safeDropAddress()
        )
    }

    private fun applyWalletJson(body: JsonObject) {
        val jObj = JSONObject(body.toString())
        val flag = jObj.optInt("flag", ApiResponseFlags.SUCCESS_FLAG.getOrdinal())
        if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
            val jObjData = jObj.optJSONObject("data")
            val walletBalanceValue = jObjData?.optString("wallet_balance")
                ?: jObjData?.optString("wallet_balace")
                ?: "0"
            // Robust parsing: remove all characters except digits, dot, and minus sign
            val cleanBalance = walletBalanceValue.replace(Regex("[^-0-9.]"), "")
            val walletBalanceFloat = cleanBalance.toFloatOrNull() ?: 0f
            Preferences.save(activity.mContext, Preferences.WALLET_BALANCE, walletBalanceValue)
            activity.promoHelper.refreshBanners()
        }
    }

    private fun applyCachedRegionFare(
        cachedResponse: RegionFareModel,
        savedSelectedIndex: Int
    ) {
        if (!activity.isFromDriver || cachedResponse.flag != 200) return

        stopRegionFareLoadingUi()

        activity.updateNativeRecenterVisibility(true)

        activity.binding!!.includeMapIcon.googleLogo.visibility = View.GONE
        activity.rideTime = cachedResponse.customerrideTime.toString()
        activity.rideDistance = cachedResponse.customerRideDistance.toString()
        activity.mCurrency = cachedResponse.currency

        val currentState = activity.behaviorConfirm?.state
        if (currentState == BottomSheetBehavior.STATE_HALF_EXPANDED ||
            currentState == BottomSheetBehavior.STATE_EXPANDED
        ) {
            activity.recyclerViewVehicle!!.visibility = View.VISIBLE
            activity.recyclerViewVehicleSecond!!.visibility = View.GONE
        } else {
            activity.recyclerViewVehicle!!.visibility = View.GONE
            activity.recyclerViewVehicleSecond!!.visibility = View.VISIBLE
        }
        activity.binding!!.includeFindDriver.rrPaymentView.visibility = View.VISIBLE
        activity.binding!!.includeFindDriver.btnConfirmRequestDisabled.visibility = View.GONE
        if (activity.isScheduleON) {
            activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.GONE
        } else {
            activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.GONE
        }

        // Update cache metadata for Find Driver screen optimization
        activity.lastDriverLookupTimestamp = System.currentTimeMillis()
        activity.lastLookupLatitude = activity.sourceLatitude
        activity.lastLookupLongitude = activity.sourceLongitude

        // Make CTA clickable on cache hit
        activity.fareValidationState = com.inride.client.presentation.home.HomeActivity.FareValidationState.VALID
        android.util.Log.d("FIND_DRIVER_CTA", "applyCachedRegionFare: cta_state_changed_to_valid")

        val gson = Gson()
        val regionsList = cachedResponse.regions ?: emptyList()
        activity.regions.clear()
        activity.Oldregions.clear()
        activity.Secondregions.clear()

        regionsList.forEachIndexed { index, region ->
            val regionJson = gson.toJson(region)
            val regionForMain = gson.fromJson(regionJson, Region::class.java)
            val regionForOld = gson.fromJson(regionJson, Region::class.java)
            val regionForSecond = gson.fromJson(regionJson, Region::class.java)
            regionForMain.busy = (regionForMain.nearestDriverEta == 0)
            regionForOld.busy = (regionForOld.nearestDriverEta == 0)
            regionForSecond.busy = (regionForSecond.nearestDriverEta == 0)
            activity.regions.add(index, regionForMain)
            activity.Oldregions.add(index, regionForOld)
            if (index <= 2) activity.Secondregions.add(index, regionForSecond)
        }

        if (activity.regions.isNotEmpty()) {
            var selectedIndex = savedSelectedIndex
            if (selectedIndex !in activity.regions.indices) selectedIndex = 0
            activity.regions.forEachIndexed { i, region -> region?.isSelected = i == selectedIndex }
            activity.Oldregions.forEachIndexed { i, region -> region?.isSelected = i == selectedIndex }
            activity.Secondregions.forEachIndexed { i, region -> region?.isSelected = i == selectedIndex }
            activity.changeConfirmButtonName(activity.regions[selectedIndex]?.regionName)
        }

        if (cachedResponse.drivers != null) {
            if (activity.mDriverList != null) {
                activity.mDriverList!!.forEach { it?.marker?.remove() }
                activity.mDriverList!!.clear()
            }
            activity.mDriverList = ArrayList(cachedResponse.drivers)
            activity.refreshDriverMarkers()
        } else {
            var selectedIndex = activity.regions.indexOfFirst { it?.isSelected == true }
            if (selectedIndex < 0 && activity.regions.isNotEmpty()) selectedIndex = 0
            if (selectedIndex >= 0) activity.changeTimeInMarkerRegion("1", activity.regions, selectedIndex)
        }

        activity.setupVehicleComposeLists()
        activity.refreshVehicleLists(); activity.saveRegionCache()
        activity.filterPolylineData()
        activity.startMarkerWatcher()
        activity.setupCurrentLocationButton()
        activity.startDriverLookupPolling()
    }

    @JvmOverloads
    fun callApiGetRegionFare(showShimmer: Boolean = true) {
        logger.i("JOURNEY_LOG: ApiHelper.callApiGetRegionFare(showShimmer=$showShimmer) started")
        if (activity.isSingleMapRidePanelActive()) {
            logger.w("JOURNEY_LOG: RegionFareAPI aborted - active ride panel=${activity.rideStateManager.currentPanel}")
            return
        }
        // PROMO_VISIBILITY: promo_strip_kept_on_location_change
        android.util.Log.d("PROMO_VISIBILITY", "promo_strip_kept_on_location_change: callApiGetRegionFare")
        // Save selected region index before API call to preserve selection
        val savedSelectedIndex = activity.regions.indexOfFirst { it?.isSelected == true }
        if (MyApplication.getInstance().isOnline()) {
            // If we already have vehicle types from cache, the user can see and interact with the
            // list immediately. Only show the full shimmer (covering both the vehicle list AND the
            // confirm button) when there is no existing data at all. When we have cached regions,
            // fetch prices silently in the background — do not cover the list or disable the button.
            val hasCachedRegions = activity.regions.isNotEmpty()

            // ── Confirm-button shimmer diagnostic ──────────────────────────────────────
            val confirmShimmerVis = when (activity.shimmer_view_dialogFindDriverConfirm?.visibility) {
                View.VISIBLE -> "VISIBLE"
                View.GONE    -> "GONE"
                View.INVISIBLE -> "INVISIBLE"
                else -> "null"
            }
            val confirmBtnVis = when (activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility) {
                View.VISIBLE -> "VISIBLE"
                View.GONE    -> "GONE"
                View.INVISIBLE -> "INVISIBLE"
                else -> "unknown"
            }
            android.util.Log.d(
                "CONFIRM_BTN",
                "callApiGetRegionFare START → showShimmer=$showShimmer, " +
                "hasCachedRegions=$hasCachedRegions, isFromDriver=${activity.isFromDriver}, " +
                "isScheduleON=${activity.isScheduleON}, " +
                "shimmer_confirm_vis=$confirmShimmerVis, " +
                "buttonConfirmRequest_vis=$confirmBtnVis, " +
                "selectedVehicle=${activity.selectedVehicleNameState}"
            )
            // ───────────────────────────────────────────────────────────────────────────

            if (showShimmer) {
                // Flag prevents bottom sheet callbacks from re-showing vehicle lists during shimmer
                activity.isRegionFareLoading = true
                activity.resetFareValidationState()

                if (!hasCachedRegions) {
                    // No existing data — show full shimmer covering both list and confirm button
                    activity.shimmerLayout?.visibility = View.VISIBLE
                    activity.binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.VISIBLE
                    activity.binding!!.includeFindDriver.shimmerViewContainerCarList.startShimmer()
                    activity.shimmer_view_container_two?.startShimmer()
                    activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.VISIBLE
                    // Hide confirm button + payment area while loading from scratch
                    activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.GONE
                    activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.GONE
                    activity.binding!!.includeFindDriver.btnConfirmRequestDisabled.visibility = View.GONE
                    activity.binding!!.includeFindDriver.llPaymentDialog.visibility = View.GONE
                    activity.binding!!.includeFindDriver.llPromoCode.visibility = View.GONE
                    activity.recyclerViewVehicle!!.visibility = View.GONE
                    activity.recyclerViewVehicleSecond!!.visibility = View.GONE
                    android.util.Log.d("CONFIRM_BTN", "callApiGetRegionFare → NO cache: showing full shimmer, hiding confirm button")
                }
            }

            // ── Always ensure confirm-area shimmer is hidden when we have cached data ──
            // This must run regardless of showShimmer, because:
            //   1) showShimmer=false callers (ReferralHelper, ScheduleHelper) skip the
            //      if (showShimmer) block entirely, and
            //   2) shimmer_view_dialogFindDriverConfirm starts VISIBLE in XML so it
            //      must be explicitly hidden whenever we don't need it.
            if (hasCachedRegions) {
                activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.GONE
                activity.shimmer_view_container_two?.stopShimmer()
                activity.binding!!.includeFindDriver.btnConfirmRequestDisabled.visibility = View.GONE
                if (activity.isScheduleON) {
                    activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.VISIBLE
                    activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.GONE
                } else {
                    activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.VISIBLE
                    activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.GONE
                }
                android.util.Log.d(
                    "CONFIRM_BTN",
                    "callApiGetRegionFare → HAS cache: confirm shimmer→GONE, " +
                    "isScheduleON=${activity.isScheduleON} → showing correct confirm button"
                )
            }
            var routeCacheKey = ""
            try {
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                params["ride_distance"] = "0"
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                params["pickup_location_address"] = if (activity.selectedSourceLocation != null && !activity.selectedSourceLocation?.address.isNullOrBlank()) activity.selectedSourceLocation?.address!! else AddressUtil.getActualPickupAddress(activity.mContext)
                params["drop_location_address"] = if (activity.selectedDestinationLocation != null && !activity.selectedDestinationLocation?.address.isNullOrBlank()) activity.selectedDestinationLocation?.address!! else safeDropAddress()
                logger.d("RegionFareAPI params: op_drop_lat=${params["op_drop_latitude"]}, op_drop_lng=${params["op_drop_longitude"]}")
                params["ride_time"] = "0"
                params["requestType"] = "SEARCH"

                val finalPickupLat = if (activity.selectedSourceLocation != null && activity.selectedSourceLocation?.lat != 0.0) activity.selectedSourceLocation?.lat!! else activity.sourceLatitude
                val finalPickupLng = if (activity.selectedSourceLocation != null && activity.selectedSourceLocation?.lng != 0.0) activity.selectedSourceLocation?.lng!! else activity.sourceLongitude
                val finalDropLat = if (activity.selectedDestinationLocation != null && activity.selectedDestinationLocation?.lat != 0.0) activity.selectedDestinationLocation?.lat!! else activity.destinationLatitude
                val finalDropLng = if (activity.selectedDestinationLocation != null && activity.selectedDestinationLocation?.lng != 0.0) activity.selectedDestinationLocation?.lng!! else activity.destinationLongitude

                if (!putCoordinatePairOrAbort(
                        params,
                        "latitude",
                        "longitude",
                        finalPickupLat,
                        finalPickupLng,
                        Preferences.KEY_SOURCE_LAT,
                        Preferences.KEY_SOURCE_LONG,
                        "callApiGetRegionFare"
                    ) || !putCoordinatePairOrAbort(
                        params,
                        "op_drop_latitude",
                        "op_drop_longitude",
                        finalDropLat,
                        finalDropLng,
                        Preferences.KEY_DESTINATION_LAT,
                        Preferences.KEY_DESTINATION_LONG,
                        "callApiGetRegionFare"
                    )
                ) {
                    activity.isRegionFareLoading = false
                    activity.fareValidationState = com.inride.client.presentation.home.HomeActivity.FareValidationState.INVALID
                    activity.shimmerLayout?.stopShimmer()
                    activity.shimmerLayout?.visibility = View.GONE
                    activity.binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.GONE
                    activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.GONE
                    android.util.Log.d("FIND_DRIVER_CTA", "callApiGetRegionFare aborted (missing coords) -> state INVALID")
                    return
                }

                logger.d("CREATE_RIDE_REQUEST: SRC='${params["pickup_location_address"]}' ($finalPickupLat,$finalPickupLng), DST='${params["drop_location_address"]}' ($finalDropLat,$finalDropLng)")

                if (activity.isScheduleON) {
                    params["start_date"] = activity.scheduleDateTimeFormate
                    params["promo_to_apply"] = "-1"
                    params["promo_applied"] = "0"
                } else {
                    if (activity.appliedPromo != 0) {
                        params["promo_to_apply"] = activity.appliedPromo.toString() + ""
                        params["promo_applied"] = "1"
                    } else {
                        // PROMO_PRICE: blocked_auto_apply_during_loading
                        android.util.Log.d("PROMO_PRICE", "blocked_auto_apply_during_loading: appliedPromo is 0")
                        params["promo_to_apply"] = "-1"
                        params["promo_applied"] = "0"
                    }
                }

                val sourceLatForKey = params["latitude"]?.toDoubleOrNull() ?: activity.sourceLatitude
                val sourceLngForKey = params["longitude"]?.toDoubleOrNull() ?: activity.sourceLongitude
                val destinationLatForKey = params["op_drop_latitude"]?.toDoubleOrNull() ?: activity.destinationLatitude
                val destinationLngForKey = params["op_drop_longitude"]?.toDoubleOrNull() ?: activity.destinationLongitude
                val pickupAddressForKey = params["pickup_location_address"].orEmpty()
                val dropAddressForKey = params["drop_location_address"].orEmpty()
                routeCacheKey = buildFindDriverRouteKey(
                    sourceLat = sourceLatForKey,
                    sourceLng = sourceLngForKey,
                    destinationLat = destinationLatForKey,
                    destinationLng = destinationLngForKey,
                    pickupAddress = pickupAddressForKey,
                    dropAddress = dropAddressForKey
                ) + "|promo=${params["promo_applied"]}:${params["promo_to_apply"]}|schedule=${params["start_date"].orEmpty()}"

                if (activity.isFromDriver) {
                    FindDriverSessionCache.getRegionFare(routeCacheKey)?.let { cached ->
                        logger.d("RegionFare cache HIT routeKey=$routeCacheKey")
                        applyCachedRegionFare(cached, savedSelectedIndex)
                        return
                    }

                    if (!FindDriverSessionCache.markRegionFareInFlight(routeCacheKey)) {
                        logger.d("RegionFare request skipped (already in-flight) routeKey=$routeCacheKey")
                        android.util.Log.d("CONFIRM_BTN", "RegionFare in-flight duplicate → stopRegionFareLoadingUi (will restore confirm button)")
                        stopRegionFareLoadingUi()
                        return
                    }
                }

                HomeUtil().putDefaultParams(params)
                @Suppress("UNCHECKED_CAST")
                logger.i("FindADriver-callApiGetRegionFare Params: ${JSONObject(params as Map<Any, Any>)}")

                val resultCall = apiInterface.getRegionFareCallback(params)
                resultCall.enqueue(object : Callback<RegionFareModel?> {
                    override fun onResponse(
                        call: Call<RegionFareModel?>,
                        response: Response<RegionFareModel?>
                    ) {
                        val gson = Gson()
                        val selectedRegionData = gson.toJson(response.body())
                        logger.i("FindADriver-Response: $selectedRegionData")
                        android.util.Log.d(
                            "CONFIRM_BTN",
                            "onResponse → isFromDriver=${activity.isFromDriver}, " +
                            "flag=${response.body()?.flag}, " +
                            "regions_before=${activity.regions.size}, " +
                            "shimmer_confirm_vis=${activity.shimmer_view_dialogFindDriverConfirm?.visibility}, " +
                            "buttonConfirmRequest_vis=${activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility}"
                        )
                        if (activity.isFromDriver) {
                            if (routeCacheKey.isNotEmpty()) FindDriverSessionCache.clearRegionFareInFlight(routeCacheKey)
                        }

                        if (activity.isFromDriver) {
                            activity.shimmerLayout?.stopShimmer()
                            activity.binding!!.includeFindDriver.shimmerViewContainerCarList.stopShimmer()
                            activity.shimmer_view_container_two?.stopShimmer()

                            activity.shimmerLayout?.visibility = View.GONE
                            activity.binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.GONE
                            activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.GONE
                            // Allow bottom sheet callbacks to manage vehicle list visibility again
                            activity.isRegionFareLoading = false
                            val gsons = Gson()
                            val successResponses = gsons.toJson(response.body())
                            logger.i("RegionFare Result: $successResponses")

                            try {
                                if (response.body()!!.flag == 200) {
                                    // Update cache metadata for Find Driver screen optimization
                                    activity.fareValidationState = com.inride.client.presentation.home.HomeActivity.FareValidationState.VALID
                                    android.util.Log.d("FIND_DRIVER_CTA", "get_region_fare_success_cta_enabled")
                                    android.util.Log.d("FIND_DRIVER_CTA", "cta_state_changed_to_valid")
                                    
                                    activity.lastDriverLookupTimestamp = System.currentTimeMillis()
                                    activity.lastLookupLatitude = activity.sourceLatitude
                                    activity.lastLookupLongitude = activity.sourceLongitude

                                    // Ensure the ComposeView always has its content set before
                                    // any region updates. After a process kill the Activity is
                                    // recreated but setupVehicleComposeLists() is only called
                                    // inside applyCachedRegionFare() or the "Oldregions empty"
                                    // block — neither of which runs on the cache-hit merge path.
                                    // Without setContent{} the vehicle list stays blank regardless
                                    // of what is in `regions`. Calling it here is idempotent:
                                    // ComposeView replaces its previous composition, which is fine.
                                    activity.setupVehicleComposeLists()

                                    if (activity.isFromDriver) {
                                        response.body()?.let { fresh ->
                                            FindDriverSessionCache.putRegionFare(routeCacheKey, fresh)
                                            logger.d("RegionFare cache STORE routeKey=$routeCacheKey")
                                        }
                                    }
                                    android.util.Log.i("BOOK_AGAIN_PERF", "region_fare_api_completed: ${System.currentTimeMillis()}")

                                    // ETA_FIX: Enforce dropLocationInfo.eta as the source of truth for rideTime in all regions
                                    val finalEta = response.body()?.dropLocationInfo?.eta
                                    if (finalEta != null && finalEta > 0) {
                                        response.body()?.regions?.forEach { it?.rideTime = finalEta }
                                        activity.regions.forEach { it?.rideTime = finalEta }
                                        activity.Oldregions.forEach { it?.rideTime = finalEta }
                                        activity.Secondregions.forEach { it?.rideTime = finalEta }
                                    }

                                    val rideTimeVal = (response.body()!!.dropLocationInfo?.eta
                                        ?: response.body()!!.customerrideTime)

                                    if (activity.regions.isNotEmpty()) {
                                        for (i in 0 until activity.regions.size) {
                                            if (activity.regions[i] != null) {
                                                activity.regions[i]!!.rideTime = response.body()!!.dropLocationInfo?.eta ?: rideTimeVal
                                            }
                                        }
                                    }

                                    if (activity.Oldregions.isNotEmpty()) {
                                        for (i in 0 until activity.Oldregions.size) {
                                            if (activity.Oldregions[i] != null) {
                                                activity.Oldregions[i]!!.rideTime = response.body()!!.dropLocationInfo?.eta ?: rideTimeVal
                                            }
                                        }
                                    }

                                    if (activity.Secondregions.isNotEmpty()) {
                                        for (i in 0 until activity.Secondregions.size) {
                                            if (activity.Secondregions[i] != null) {
                                                activity.Secondregions[i]!!.rideTime = response.body()!!.dropLocationInfo?.eta ?: rideTimeVal
                                            }
                                        }
                                    }

                                    activity.updateNativeRecenterVisibility(true)
                                    activity.binding!!.includeMapIcon.googleLogo.visibility = View.GONE

                                    activity.rideTime = (response.body()!!.dropLocationInfo?.eta ?: response.body()!!.customerrideTime).toString() + ""
                                    activity.rideDistance = response.body()!!.customerRideDistance.toString() + ""
                                    activity.mCurrency = response.body()!!.currency
                                    // Show correct vehicle list based on current sheet state
                                    val currentState = activity.behaviorConfirm?.state
                                    if (currentState == BottomSheetBehavior.STATE_HALF_EXPANDED ||
                                        currentState == BottomSheetBehavior.STATE_EXPANDED) {
                                        activity.recyclerViewVehicle!!.visibility = View.VISIBLE
                                        activity.recyclerViewVehicleSecond!!.visibility = View.GONE
                                    } else {
                                        activity.recyclerViewVehicle!!.visibility = View.GONE
                                        activity.recyclerViewVehicleSecond!!.visibility = View.VISIBLE
                                    }
                                    activity.binding!!.includeFindDriver.rrPaymentView.visibility = View.VISIBLE

                                    // Cashback handling
                                    val cashback = response.body()?.cashback
                                    if (cashback != null) {
                                        if (cashback.title != null) {
                                            activity.isPromoVisible = true
                                            activity.setCashbackVisibility(true)
                                            
                                            // UI_FIX: Only show cashback if we are NOT in an active ride
                                            if (activity.rideStateManager.currentPanel == HomeRidePanel.IDLE || 
                                                activity.rideStateManager.currentPanel == HomeRidePanel.FIND_DRIVER) {
                                                activity.setCashbackVisibility(true)
                                            } else {
                                                activity.setCashbackVisibility(false)
                                            }
                                            
                                            activity.binding!!.includeFindDriver.txtCashbackTitleDriver.text = cashback.title
                                            android.util.Log.i("BOOK_AGAIN_PERF", "promo_loaded: ${System.currentTimeMillis()}")
                                            activity.binding!!.includeFindDriver.txtDescriptionDriver.text = cashback.subDesc

                                            val cashbackList = cashback.cashbackeyList
                                            if (cashbackList != null && cashbackList.isNotEmpty()) {
                                                for (i in cashbackList.indices) {
                                                    if (cashbackList[i]?.key == "Ride Left") {
                                                        activity.binding!!.includeFindDriver.txtRideLeftDriver.text = cashbackList[i]?.values
                                                    }
                                                }
                                            }
                                        } else {
                                            // cashback.title is null — hide only the old XML cashback strip.
                                            // Do NOT touch composePromoBanner; let refreshBanners() manage it.
                                            activity.binding!!.includeFindDriver.swipeLayoutDriver.visibility = android.view.View.GONE
                                            activity.binding!!.includeFindDriver.llCashBackDriver.visibility = android.view.View.GONE
                                            activity.binding!!.includeFindDriver.txtCashbackTitleDriver.text = ""
                                            activity.binding!!.includeFindDriver.txtDescriptionDriver.text = ""
                                            activity.binding!!.includeFindDriver.txtRideLeftDriver.text = ""
                                            activity.updateBusyBannerPosition("CASHBACK_STRIP_HIDDEN")
                                            activity.promoHelper.refreshBanners()
                                        }
                                    } else {
                                        // cashback is null — hide only the old XML cashback strip.
                                        // Do NOT touch composePromoBanner; let refreshBanners() manage it.
                                        activity.binding!!.includeFindDriver.swipeLayoutDriver.visibility = android.view.View.GONE
                                        activity.binding!!.includeFindDriver.llCashBackDriver.visibility = android.view.View.GONE
                                        activity.binding!!.includeFindDriver.txtCashbackTitleDriver.text = ""
                                        activity.binding!!.includeFindDriver.txtDescriptionDriver.text = ""
                                        activity.binding!!.includeFindDriver.txtRideLeftDriver.text = ""
                                        activity.updateBusyBannerPosition("CASHBACK_STRIP_HIDDEN")
                                        activity.promoHelper.refreshBanners()
                                    }

                                    // Region updates
                                    val regionsList = response.body()?.regions ?: emptyList()
                                    if (regionsList.isNotEmpty()) {
                                        if (activity.regions.isNotEmpty()) {
                                            for (i in activity.regions.indices) {
                                                val regId = activity.regions[i]!!.regionId
                                                val isOldSelected = activity.regions[i]!!.isSelected
                                                var isFoundInActiveRegions = false

                                                for (j in regionsList.indices) {
                                                    val id = regionsList[j].regionId
                                                    val rideTimeVal = regionsList[j].rideTime
                                                    val resionCar = regionsList[j].nearestDriverEta
                                                    val maxppl = regionsList[j].maxPeople
                                                    val fare = regionsList[j].fare
                                                    val fare_min = regionsList[j].minFare
                                                    val fare_max = regionsList[j].maxFare
                                                    val promo_applied = regionsList[j].promo_applied
                                                    var promo_fare = 0.0
                                                    if (regionsList[j].after_promo_fare != null) {
                                                        promo_fare = regionsList[j].after_promo_fare ?: 0.0
                                                    }
                                                    if (regId == id) {
                                                        isFoundInActiveRegions = true
                                                        activity.regions[i]!!.isSelected = isOldSelected
                                                        activity.regions[i]!!.rideTime = response.body()?.dropLocationInfo?.eta ?: rideTimeVal
                                                        activity.regions[i]!!.maxPeople = maxppl
                                                        activity.regions[i]!!.fare = fare
                                                        activity.regions[i]!!.minFare = fare_min
                                                        activity.regions[i]!!.maxFare = fare_max
                                                        activity.regions[i]!!.promo_applied = promo_applied
                                                        activity.regions[i]!!.after_promo_fare = promo_fare
                                                        // Logic: Only use ETA/Busy from API if driver_lookup (socket) is UNKNOWN.
                                                        // If we have a fresh socket response, it is the source of truth for availability.
                                                        if (activity.driverLookupState.driverListCount == -1) {
                                                            activity.regions[i]!!.busy = false
                                                            activity.regions[i]!!.nearestDriverEta = resionCar
                                                        } else {
                                                            // Socket state exists - only update price/time from API, keep socket's busy state
                                                            activity.regions[i]!!.nearestDriverEta = if (activity.driverLookupState.isDriverAvailable) {
                                                                if ((resionCar ?: 0) > 0) resionCar else 1 // Show at least 1 min if socket says available
                                                            } else 0
                                                            // region.busy remains as set by processDriverLookupResponse
                                                        }
                                                    }
                                                }
                                                if (!isFoundInActiveRegions) {
                                                    activity.regions[i]!!.isSelected = isOldSelected
                                                    activity.regions[i]!!.busy = false
                                                    activity.regions[i]!!.nearestDriverEta = 0
                                                }
                                            }
                                            activity.refreshVehicleLists(); activity.saveRegionCache()
                                            android.util.Log.i("BOOK_AGAIN_PERF", "categories_rendered: ${System.currentTimeMillis()}")
                                            // Note: markers are refreshed once at the end of this
                                            // callback to avoid double source/destination markers.
                                        }
                                        if (activity.Oldregions.isNotEmpty()) {
                                            for (i in activity.Oldregions.indices) {
                                                val regId = activity.Oldregions[i]!!.regionId
                                                val isOldSelected = activity.Oldregions[i]!!.isSelected
                                                var isFoundInActiveRegions = false

                                                for (j in regionsList.indices) {
                                                    val id = regionsList[j].regionId
                                                    val rideTimeVal = regionsList[j].rideTime
                                                    val resionCar = regionsList[j].nearestDriverEta
                                                    val maxppl = regionsList[j].maxPeople
                                                    val fare = regionsList[j].fare
                                                    val fare_min = regionsList[j].minFare
                                                    val fare_max = regionsList[j].maxFare
                                                    val promo_applied = regionsList[j].promo_applied
                                                    var promo_fare = 0.0
                                                    if (regionsList[j].after_promo_fare != null) {
                                                        promo_fare = regionsList[j].after_promo_fare ?: 0.0
                                                    }
                                                    if (regId == id) {
                                                        isFoundInActiveRegions = true
                                                        activity.Oldregions[i]!!.isSelected = isOldSelected
                                                        activity.Oldregions[i]!!.rideTime = response.body()?.dropLocationInfo?.eta ?: rideTimeVal
                                                        activity.Oldregions[i]!!.maxPeople = maxppl
                                                        activity.Oldregions[i]!!.fare = fare
                                                        activity.Oldregions[i]!!.minFare = fare_min
                                                        activity.Oldregions[i]!!.maxFare = fare_max
                                                        activity.Oldregions[i]!!.promo_applied = promo_applied
                                                        activity.Oldregions[i]!!.after_promo_fare = promo_fare
                                                        // Respect driver_lookup socket state — only use API ETA/busy if socket is UNKNOWN
                                                        if (activity.driverLookupState.driverListCount == -1) {
                                                            activity.Oldregions[i]!!.busy = false
                                                            activity.Oldregions[i]!!.nearestDriverEta = resionCar
                                                        } else {
                                                            // Socket state exists — keep socket's busy state, blend ETA
                                                            activity.Oldregions[i]!!.nearestDriverEta = if (activity.driverLookupState.isDriverAvailable) {
                                                                if ((resionCar ?: 0) > 0) resionCar else 1
                                                            } else 0
                                                            // busy remains as set by processDriverLookupResponse
                                                        }
                                                    }
                                                }
                                                if (!isFoundInActiveRegions) {
                                                    activity.Oldregions[i]!!.isSelected = isOldSelected
                                                    activity.Oldregions[i]!!.busy = activity.driverLookupState.driverListCount != -1 && !activity.driverLookupState.isDriverAvailable
                                                    activity.Oldregions[i]!!.nearestDriverEta = 0
                                                }
                                            }
                                        }
                                        if (activity.Secondregions.isNotEmpty()) {
                                            for (i in activity.Secondregions.indices) {
                                                val regId = activity.Secondregions[i]!!.regionId
                                                val isOldSelected = activity.Secondregions[i]!!.isSelected
                                                var isFoundInActiveRegions = false

                                                for (j in regionsList.indices) {
                                                    val id = regionsList[j].regionId
                                                    val rideTimeVal = regionsList[j].rideTime
                                                    val resionCar = regionsList[j].nearestDriverEta
                                                    val maxppl = regionsList[j].maxPeople
                                                    val fare = regionsList[j].fare
                                                    val fare_min = regionsList[j].minFare
                                                    val fare_max = regionsList[j].maxFare
                                                    val promo_applied = regionsList[j].promo_applied
                                                    var promo_fare = 0.0
                                                    if (regionsList[j].after_promo_fare != null) {
                                                        promo_fare = regionsList[j].after_promo_fare ?: 0.0
                                                    }
                                                    if (regId == id) {
                                                        isFoundInActiveRegions = true
                                                        activity.Secondregions[i]!!.isSelected = isOldSelected
                                                        activity.Secondregions[i]!!.rideTime = response.body()?.dropLocationInfo?.eta ?: rideTimeVal
                                                        activity.Secondregions[i]!!.maxPeople = maxppl
                                                        activity.Secondregions[i]!!.fare = fare
                                                        activity.Secondregions[i]!!.minFare = fare_min
                                                        activity.Secondregions[i]!!.maxFare = fare_max
                                                        activity.Secondregions[i]!!.promo_applied = promo_applied
                                                        activity.Secondregions[i]!!.after_promo_fare = promo_fare
                                                        // Respect driver_lookup socket state — only use API ETA/busy if socket is UNKNOWN
                                                        if (activity.driverLookupState.driverListCount == -1) {
                                                            activity.Secondregions[i]!!.busy = false
                                                            activity.Secondregions[i]!!.nearestDriverEta = resionCar
                                                        } else {
                                                            // Socket state exists — keep socket's busy state, blend ETA
                                                            activity.Secondregions[i]!!.nearestDriverEta = if (activity.driverLookupState.isDriverAvailable) {
                                                                if ((resionCar ?: 0) > 0) resionCar else 1
                                                            } else 0
                                                            // busy remains as set by processDriverLookupResponse
                                                        }
                                                    }
                                                }
                                                if (!isFoundInActiveRegions) {
                                                    activity.Secondregions[i]!!.isSelected = isOldSelected
                                                    activity.Secondregions[i]!!.busy = activity.driverLookupState.driverListCount != -1 && !activity.driverLookupState.isDriverAvailable
                                                    activity.Secondregions[i]!!.nearestDriverEta = 0
                                                }
                                            }
                                            activity.refreshVehicleLists(); activity.saveRegionCache()
                                            // Note: driver/customer markers are refreshed once below
                                            // after the driver list is rebuilt — no need to do it here
                                            // to avoid double source/destination markers on the map.
                                        }

                                        // Initial population when Oldregions is empty
                                        if (activity.Oldregions.isEmpty()) {
                                            val innerRegionsList = response.body()?.regions ?: emptyList()
                                            val hasValidSocketState = activity.driverLookupState.driverListCount != -1
                                            for (i in innerRegionsList.indices) {
                                                val region = innerRegionsList[i]
                                                // ETA_FIX: Enforce dropLocationInfo.eta
                                                region.rideTime = response.body()!!.dropLocationInfo?.eta ?: region.rideTime

                                                if (hasValidSocketState) {
                                                    // DRIVER_LOOKUP_STATE: default_state_blocked
                                                    // Socket has a definitive answer — do NOT override with API ETA-based busy
                                                    android.util.Log.d("DRIVER_LOOKUP_STATE", "default_state_blocked: REGION_INIT blocked by socket state, isAvailable=${activity.driverLookupState.isDriverAvailable}, count=${activity.driverLookupState.driverListCount}")
                                                    region.busy = !activity.driverLookupState.isDriverAvailable
                                                    region.nearestDriverEta = if (activity.driverLookupState.isDriverAvailable) {
                                                        if ((region.nearestDriverEta ?: 0) > 0) region.nearestDriverEta else 1
                                                    } else 0
                                                } else {
                                                    region.busy = (region.nearestDriverEta == 0)
                                                }
                                                activity.Oldregions.add(i, region)
                                                activity.regions.add(i, region)
                                            }
                                            for (i in innerRegionsList.indices) {
                                                if (i <= 2) {
                                                    activity.Secondregions.add(i, innerRegionsList[i])
                                                }
                                            }

                                            // Default select first region (Economy)
                                            if (activity.regions.isNotEmpty() && activity.regions.none { it?.isSelected == true }) {
                                                activity.regions[0]!!.isSelected = true
                                                activity.Oldregions[0]!!.isSelected = true
                                                if (activity.Secondregions.isNotEmpty()) {
                                                    activity.Secondregions[0]!!.isSelected = true
                                                }
                                                activity.changeConfirmButtonName(activity.regions[0]!!.regionName)
                                            }

                                            // setupVehicleComposeLists() already called unconditionally
                                            // at the top of the flag==200 block — no need to repeat it.
                                            activity.refreshVehicleLists(); activity.saveRegionCache()
                                        }
                                    }

                                    // Restore selection if it was lost during API refresh
                                    if (savedSelectedIndex >= 0 && activity.regions.none { it?.isSelected == true }) {
                                        if (savedSelectedIndex in activity.regions.indices) {
                                            activity.regions[savedSelectedIndex]!!.isSelected = true
                                        }
                                        if (savedSelectedIndex in activity.Oldregions.indices) {
                                            activity.Oldregions[savedSelectedIndex]!!.isSelected = true
                                        }
                                        if (savedSelectedIndex in activity.Secondregions.indices) {
                                            activity.Secondregions[savedSelectedIndex]!!.isSelected = true
                                        }
                                        activity.refreshVehicleLists(); activity.saveRegionCache()
                                    }

                                    // Safety guard: if regions is still empty after processing
                                    // (e.g. cache/update path ran but no regions matched), retry
                                    // the API call once after a short delay so the list is never
                                    // silently blank. This covers the side-menu-navigation edge case.
                                    if (activity.regions.isEmpty() && !activity.isSingleMapRidePanelActive()) {
                                        logger.w("callApiGetRegionFare: regions empty after response — scheduling one retry in 1s")
                                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                            if (activity.regions.isEmpty() && !activity.isSingleMapRidePanelActive()) {
                                                logger.w("callApiGetRegionFare: retry fired, regions still empty")
                                                activity.callApiGetRegionFare(showShimmer = true)
                                            }
                                        }, 1000)
                                    }

                                    // Button management
                                    activity.binding!!.includeFindDriver.btnConfirmRequestDisabled.visibility = View.GONE
                                    if (activity.isScheduleON) {
                                        activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.VISIBLE
                                        activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.GONE
                                    } else {
                                        activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.VISIBLE
                                        activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.GONE
                                    }
                                    android.util.Log.d(
                                        "CONFIRM_BTN",
                                        "API response flag=200 → confirm buttons set, isScheduleON=${activity.isScheduleON}, " +
                                        "shimmer_confirm=${activity.shimmer_view_dialogFindDriverConfirm?.visibility}, " +
                                        "selectedVehicle=${activity.selectedVehicleNameState}, " +
                                        "regions=${activity.regions.size}"
                                    )

                                    // Map updates — update markers exactly ONCE to avoid
                                    // double source/destination markers on the map.
                                    val zoomLevel = activity.mMap!!.cameraPosition.zoom.toInt()
                                    logger.i("mDriverListSize: ${activity.mDriverList?.size ?: 0}")

                                    if (response.body()!!.drivers != null) {
                                        // Always refresh driver list and markers to ensure drivers appearing online are shown
                                        if (activity.mDriverList != null) {
                                            for (driver in activity.mDriverList!!) {
                                                driver?.marker?.remove()
                                            }
                                            activity.mDriverList!!.clear()
                                        }
                                        activity.mDriverList = ArrayList(response.body()!!.drivers)

                                        // Use Compose-aware marker update with selected region + busy check
                                        // This handles BOTH driver markers AND customer (source/dest) markers
                                        activity.refreshDriverMarkers("GET_REGION_FARE")
                                    } else {
                                        // No drivers available — still need to update customer markers (source/dest)
                                        var selectedIndex = activity.regions.indexOfFirst { it?.isSelected == true }
                                        if (selectedIndex < 0 && activity.regions.isNotEmpty()) selectedIndex = 0
                                        if (selectedIndex >= 0) {
                                            activity.changeTimeInMarkerRegion("1", activity.regions, selectedIndex, "GET_REGION_FARE")
                                        }
                                    }

                                    // Always draw polyline after region fare loads — the initial
                                    // 1500ms delay in DriverHelper may fire before map/coords are ready.
                                    activity.filterPolylineData()

                                    // Start the marker watcher to auto-detect busy changes
                                    activity.startMarkerWatcher()

                                    // Update My Location button position based on current sheet state
                                    activity.setupCurrentLocationButton()
                                    
                                    // Trigger Driver Lookup polling immediately to refresh ETA and Distance (Issue 2)
                                    activity.startDriverLookupPolling()
                                } else if (response.body()!!.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body()!!.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    com.inride.client.core.util.Utils.logoutUser(activity.mContext, activity)
                                    activity.cancelFindDriverETATime()
                                } else if (response.body()!!.flag == 204 || response.body()!!.flag == 205 || response.body()!!.flag == 206) {
                                    // Reset UI state to offline (Requirement)
                                    if (activity.regions.isNotEmpty()) {
                                        for (region in activity.regions.filterNotNull()) {
                                            region.nearestDriverEta = 0
                                            region.nearestDriverDistance = "0"
                                            region.busy = true
                                        }
                                    }
                                    if (activity.mDriverList != null) {
                                        for (driver in activity.mDriverList!!) {
                                            driver?.marker?.remove()
                                        }
                                        activity.mDriverList = ArrayList()
                                    }
                                    activity.refreshVehicleLists(); activity.saveRegionCache()
                                    activity.refreshDriverMarkers("GET_REGION_FARE")

                                    // Only show the dialog if it isn't already visible — prevents
                                    // duplicate dialogs from rapid or overlapping API calls
                                    activity.shimmerLayout?.stopShimmer()
                                    activity.binding!!.includeFindDriver.shimmerViewContainerCarList.stopShimmer()
                                    activity.shimmer_view_container_two?.stopShimmer()
                                    activity.shimmerLayout?.visibility = View.GONE
                                    activity.binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.GONE
                                    activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.GONE
                                    activity.isRegionFareLoading = false
                                    activity.fareValidationState = com.inride.client.presentation.home.HomeActivity.FareValidationState.INVALID
                                    android.util.Log.d("FIND_DRIVER_CTA", "get_region_fare_invalid_region")
                                    android.util.Log.d("FIND_DRIVER_CTA", "cta_state_changed_to_invalid")
                                    
                                    if (!activity.noRegionDriverHelper.isVisible) {
                                        activity.isToLong = true
                                        activity.updateNativeRecenterVisibility(false)
                                        activity.noRegionDriverHelper.show(
                                            title = response.body()!!.message ?: "InRide does not operate in this area",
                                            targetHeightPx = activity.behaviorConfirm?.peekHeight ?: 0
                                        )
                                        val sydney1 = LatLng(activity.sourceLatitude, activity.sourceLongitude)
                                        val sydney2 = LatLng(activity.destinationLatitude, activity.destinationLongitude)
                                        activity.showCurvedPolyline(sydney1, sydney2, 5.0)
                                    } else {
                                        logger.d("NoRegionDriver dialog already visible — skipping duplicate show")
                                    }
                                } else if (response.body()!!.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                    if (!activity.isDialodShow()) {
                                        activity.somethingWentWrongDialog()
                                    }
                                }
                            } catch (e: Exception) {
                                logger.e("Exception occurred", e)
                            }
                        }
                    }

                    override fun onFailure(call: Call<RegionFareModel?>, t: Throwable) {
                        if (activity.isFromDriver) {
                            if (routeCacheKey.isNotEmpty()) FindDriverSessionCache.clearRegionFareInFlight(routeCacheKey)
                        }
                        activity.shimmerLayout?.stopShimmer()
                        activity.binding!!.includeFindDriver.shimmerViewContainerCarList.stopShimmer()
                        activity.shimmer_view_container_two?.stopShimmer()
                        activity.shimmerLayout?.visibility = View.GONE
                        activity.binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.GONE
                        activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.GONE
                        activity.isRegionFareLoading = false
                        activity.fareValidationState = com.inride.client.presentation.home.HomeActivity.FareValidationState.INVALID
                        android.util.Log.d("FIND_DRIVER_CTA", "get_region_fare_invalid_region")
                        android.util.Log.d("FIND_DRIVER_CTA", "cta_state_changed_to_invalid")
                        logger.e("Throwable occurred", t)
                        if (!activity.isDialodShow()) {
                            activity.somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                if (activity.isFromDriver) {
                    if (routeCacheKey.isNotEmpty()) FindDriverSessionCache.clearRegionFareInFlight(routeCacheKey)
                }
                activity.isRegionFareLoading = false
                Constants.BASE_URL = Preferences.get(activity.mContext, Preferences.REMOTE_BASE_URL)
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callApiGetRegionFareFromSchedule() {
        if (MyApplication.getInstance().isOnline()) {
            // Show shimmer / hide vehicle lists while loading — same as callApiGetRegionFare()
            activity.isRegionFareLoading = true
            activity.resetFareValidationState()
            activity.shimmerLayout?.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.shimmerViewContainerCarList.startShimmer()
            activity.shimmer_view_container_two?.startShimmer()
            activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.GONE
            activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.GONE
            activity.binding!!.includeFindDriver.btnConfirmRequestDisabled.visibility = View.GONE
            activity.binding!!.includeFindDriver.llPaymentDialog.visibility = View.GONE
            activity.binding!!.includeFindDriver.llPromoCode.visibility = View.GONE
            activity.recyclerViewVehicle!!.visibility = View.GONE
            activity.recyclerViewVehicleSecond!!.visibility = View.GONE
            try {
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                params["drop_location_address"] = safeDropAddress()
                params["ride_distance"] = "0"
                params["pickup_location_address"] = AddressUtil.getActualPickupAddress(activity.mContext)
                params["ride_time"] = "0"
                params["requestType"] = "SEARCH"

                if (activity.isScheduleON) {
                    params["start_date"] = activity.scheduleDateTimeFormate
                    params["promo_to_apply"] = "-1"
                    params["promo_applied"] = "0"
                } else {
                    if (activity.appliedPromo != 0) {
                        params["promo_to_apply"] = activity.appliedPromo.toString() + ""
                        params["promo_applied"] = "1"
                    } else {
                        params["promo_to_apply"] = "-1"
                        params["promo_applied"] = "0"
                    }
                }

                if (!putCoordinatePairOrAbort(
                        params,
                        "latitude",
                        "longitude",
                        activity.sourceLatitude,
                        activity.sourceLongitude,
                        Preferences.KEY_SOURCE_LAT,
                        Preferences.KEY_SOURCE_LONG,
                        "callApiGetRegionFareMini"
                    ) || !putCoordinatePairOrAbort(
                        params,
                        "op_drop_latitude",
                        "op_drop_longitude",
                        activity.destinationLatitude,
                        activity.destinationLongitude,
                        Preferences.KEY_DESTINATION_LAT,
                        Preferences.KEY_DESTINATION_LONG,
                        "callApiGetRegionFareMini"
                    )
                ) {
                    activity.isRegionFareLoading = false
                    activity.fareValidationState = com.inride.client.presentation.home.HomeActivity.FareValidationState.INVALID
                    activity.shimmerLayout?.stopShimmer()
                    activity.binding!!.includeFindDriver.shimmerViewContainerCarList.stopShimmer()
                    activity.shimmer_view_container_two?.stopShimmer()
                    activity.shimmerLayout?.visibility = View.GONE
                    activity.binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.GONE
                    activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.GONE
                    return
                }

                HomeUtil().putDefaultParams(params)
                @Suppress("UNCHECKED_CAST")
                logger.i("FindADriver-callApiGetRegionFare Params: ${JSONObject(params as Map<Any, Any>)}")

                val resultCall = apiInterface.getRegionFareCallback(params)
                resultCall.enqueue(object : Callback<RegionFareModel?> {
                    override fun onResponse(
                        call: Call<RegionFareModel?>,
                        response: Response<RegionFareModel?>
                    ) {
                        val gson = Gson()
                        val selectedRegionData = gson.toJson(response.body())
                        logger.i("FindADriver-Response: $selectedRegionData")

                        if (activity.isFromDriver) {
                            activity.shimmerLayout?.stopShimmer()
                            activity.binding!!.includeFindDriver.shimmerViewContainerCarList.stopShimmer()
                            activity.shimmer_view_container_two?.stopShimmer()

                            activity.shimmerLayout?.visibility = View.GONE
                            activity.binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.GONE
                            activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.GONE
                            activity.isRegionFareLoading = false
                            val gsons = Gson()
                            val successResponses = gsons.toJson(response.body())
                            logger.i("RegionFare Result: $successResponses")

                            try {
                                if (response.body()!!.flag == 200) {
                                    activity.updateNativeRecenterVisibility(true)
                                    activity.binding!!.includeMapIcon.googleLogo.visibility = View.GONE
                                    activity.rideTime = (response.body()!!.dropLocationInfo?.eta ?: response.body()!!.customerrideTime).toString() + ""
                                    activity.rideDistance = response.body()!!.customerRideDistance.toString() + ""
                                    activity.mCurrency = response.body()!!.currency

                                    // Show correct vehicle list based on current sheet state
                                    val currentState2 = activity.behaviorConfirm?.state
                                    if (currentState2 == BottomSheetBehavior.STATE_HALF_EXPANDED ||
                                        currentState2 == BottomSheetBehavior.STATE_EXPANDED) {
                                        activity.recyclerViewVehicle!!.visibility = View.VISIBLE
                                        activity.recyclerViewVehicleSecond!!.visibility = View.GONE
                                    } else {
                                        activity.recyclerViewVehicle!!.visibility = View.GONE
                                        activity.recyclerViewVehicleSecond!!.visibility = View.VISIBLE
                                    }
                                    activity.binding!!.includeFindDriver.rrPaymentView.visibility = View.VISIBLE

                                    // ── Region processing (same as callApiGetRegionFare) ──
                                    val regionsList = response.body()?.regions ?: emptyList()
                                    if (regionsList.isNotEmpty()) {
                                        // For schedule rides, the API's nearestDriverEta reflects a future-booking
                                        // time slot and may be 0 even when drivers are currently online.
                                        // Use driver_lookup socket availability as the source of truth for busy state.
                                        // - driverListCount > 0 → drivers confirmed → not busy
                                        // - driverListCount == 0 → no drivers confirmed → busy
                                        // - driverListCount == -1 (UNKNOWN) → don't block schedule, show as available
                                        val scheduleSocketBusy: Boolean = when {
                                            activity.driverLookupState.driverListCount > 0 -> false
                                            activity.driverLookupState.driverListCount == 0 -> true
                                            else -> false // UNKNOWN — don't block schedule
                                        }
                                        android.util.Log.d("SCHEDULE_MARKER_STATE", "schedule_mode_selected: socketCount=${activity.driverLookupState.driverListCount}, socketAvailable=${activity.driverLookupState.isDriverAvailable}, scheduleSocketBusy=$scheduleSocketBusy")
                                        // Log when we block what would have been a busy marker because drivers ARE available
                                        if (!scheduleSocketBusy && activity.driverLookupState.driverListCount > 0) {
                                            android.util.Log.d("SCHEDULE_MARKER_STATE", "schedule_busy_marker_blocked_available_vehicle: scheduleApiWouldHaveSetBusy=true, socketConfirmsAvailable=true, driverCount=${activity.driverLookupState.driverListCount}")
                                        }

                                        if (activity.regions.isNotEmpty()) {
                                            for (i in activity.regions.indices) {
                                                val regId = activity.regions[i]!!.regionId
                                                val isOldSelected = activity.regions[i]!!.isSelected
                                                var isFoundInActiveRegions = false
                                                for (j in regionsList.indices) {
                                                    val id = regionsList[j].regionId
                                                    if (regId == id) {
                                                        isFoundInActiveRegions = true
                                                        activity.regions[i]!!.isSelected = isOldSelected
                                                        activity.regions[i]!!.rideTime = response.body()?.dropLocationInfo?.eta ?: regionsList[j].rideTime
                                                        activity.regions[i]!!.maxPeople = regionsList[j].maxPeople
                                                        activity.regions[i]!!.fare = regionsList[j].fare
                                                        activity.regions[i]!!.minFare = regionsList[j].minFare
                                                        activity.regions[i]!!.maxFare = regionsList[j].maxFare
                                                        activity.regions[i]!!.promo_applied = regionsList[j].promo_applied
                                                        activity.regions[i]!!.after_promo_fare = regionsList[j].after_promo_fare ?: 0.0
                                                        val eta = regionsList[j].nearestDriverEta
                                                        // Use socket availability, not API eta, for busy state in schedule mode
                                                        activity.regions[i]!!.busy = scheduleSocketBusy
                                                        activity.regions[i]!!.nearestDriverEta = eta
                                                    }
                                                }
                                                if (!isFoundInActiveRegions) {
                                                    activity.regions[i]!!.isSelected = isOldSelected
                                                    activity.regions[i]!!.busy = scheduleSocketBusy
                                                    activity.regions[i]!!.nearestDriverEta = 0
                                                }
                                            }
                                            activity.refreshVehicleLists(); activity.saveRegionCache()
                                            activity.refreshDriverMarkers()
                                        }
                                        if (activity.Oldregions.isNotEmpty()) {
                                            for (i in activity.Oldregions.indices) {
                                                val regId = activity.Oldregions[i]!!.regionId
                                                val isOldSelected = activity.Oldregions[i]!!.isSelected
                                                var isFoundInActiveRegions = false
                                                for (j in regionsList.indices) {
                                                    val id = regionsList[j].regionId
                                                    if (regId == id) {
                                                        isFoundInActiveRegions = true
                                                        activity.Oldregions[i]!!.isSelected = isOldSelected
                                                        activity.Oldregions[i]!!.rideTime = response.body()?.dropLocationInfo?.eta ?: regionsList[j].rideTime
                                                        activity.Oldregions[i]!!.maxPeople = regionsList[j].maxPeople
                                                        activity.Oldregions[i]!!.fare = regionsList[j].fare
                                                        activity.Oldregions[i]!!.minFare = regionsList[j].minFare
                                                        activity.Oldregions[i]!!.maxFare = regionsList[j].maxFare
                                                        activity.Oldregions[i]!!.promo_applied = regionsList[j].promo_applied
                                                        activity.Oldregions[i]!!.after_promo_fare = regionsList[j].after_promo_fare ?: 0.0
                                                        val eta = regionsList[j].nearestDriverEta
                                                        activity.Oldregions[i]!!.busy = scheduleSocketBusy
                                                        activity.Oldregions[i]!!.nearestDriverEta = eta
                                                    }
                                                }
                                                if (!isFoundInActiveRegions) {
                                                    activity.Oldregions[i]!!.isSelected = isOldSelected
                                                    activity.Oldregions[i]!!.busy = scheduleSocketBusy
                                                    activity.Oldregions[i]!!.nearestDriverEta = 0
                                                }
                                            }
                                        }
                                        if (activity.Secondregions.isNotEmpty()) {
                                            for (i in activity.Secondregions.indices) {
                                                val regId = activity.Secondregions[i]!!.regionId
                                                val isOldSelected = activity.Secondregions[i]!!.isSelected
                                                var isFoundInActiveRegions = false
                                                for (j in regionsList.indices) {
                                                    val id = regionsList[j].regionId
                                                    if (regId == id) {
                                                        isFoundInActiveRegions = true
                                                        activity.Secondregions[i]!!.isSelected = isOldSelected
                                                        activity.Secondregions[i]!!.rideTime = response.body()?.dropLocationInfo?.eta ?: regionsList[j].rideTime
                                                        activity.Secondregions[i]!!.maxPeople = regionsList[j].maxPeople
                                                        activity.Secondregions[i]!!.fare = regionsList[j].fare
                                                        activity.Secondregions[i]!!.minFare = regionsList[j].minFare
                                                        activity.Secondregions[i]!!.maxFare = regionsList[j].maxFare
                                                        activity.Secondregions[i]!!.promo_applied = regionsList[j].promo_applied
                                                        activity.Secondregions[i]!!.after_promo_fare = regionsList[j].after_promo_fare ?: 0.0
                                                        val eta = regionsList[j].nearestDriverEta
                                                        activity.Secondregions[i]!!.busy = scheduleSocketBusy
                                                        activity.Secondregions[i]!!.nearestDriverEta = eta
                                                    }
                                                }
                                                if (!isFoundInActiveRegions) {
                                                    activity.Secondregions[i]!!.isSelected = isOldSelected
                                                    activity.Secondregions[i]!!.busy = scheduleSocketBusy
                                                    activity.Secondregions[i]!!.nearestDriverEta = 0
                                                }
                                            }
                                            activity.refreshVehicleLists(); activity.saveRegionCache()
                                            activity.refreshDriverMarkers()
                                        }

                                        // Initial population when Oldregions is empty
                                        if (activity.Oldregions.isEmpty()) {
                                            val innerRegionsList2 = response.body()?.regions ?: emptyList()
                                            for (i in innerRegionsList2.indices) {
                                                val region = innerRegionsList2[i]
                                                region.rideTime = response.body()?.dropLocationInfo?.eta ?: region.rideTime
                                                region.busy = scheduleSocketBusy
                                                activity.Oldregions.add(i, region)
                                                activity.regions.add(i, region)
                                            }
                                            for (i in innerRegionsList2.indices) {
                                                if (i <= 2) {
                                                    activity.Secondregions.add(i, innerRegionsList2[i])
                                                }
                                            }
                                            if (activity.regions.isNotEmpty() && activity.regions.none { it?.isSelected == true }) {
                                                activity.regions[0]!!.isSelected = true
                                                activity.Oldregions[0]!!.isSelected = true
                                                if (activity.Secondregions.isNotEmpty()) {
                                                    activity.Secondregions[0]!!.isSelected = true
                                                }
                                                activity.changeConfirmButtonName(activity.regions[0]!!.regionName)
                                            }
                                            activity.setupVehicleComposeLists()
                                            activity.refreshVehicleLists(); activity.saveRegionCache()
                                        }
                                    }

                                    // ── Button management ──
                                    activity.binding!!.includeFindDriver.btnConfirmRequestDisabled.visibility = View.GONE
                                    if (activity.isScheduleON) {
                                        activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.VISIBLE
                                        activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.GONE
                                    } else {
                                        activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.VISIBLE
                                        activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.GONE
                                    }

                                    // ── Driver + polyline updates ──
                                    if (response.body()!!.drivers != null) {
                                        if (activity.mDriverList != null) {
                                            for (driver in activity.mDriverList!!) {
                                                driver?.marker?.remove()
                                            }
                                            activity.mDriverList!!.clear()
                                        }
                                        activity.mDriverList = ArrayList(response.body()!!.drivers)
                                        activity.refreshDriverMarkers()
                                    }

                                    if (activity.pathToDropLocationPolyline == null) {
                                        activity.filterPolylineData()
                                    }
                                } else {
                                    // Handle non-200 flags in loop by marking as offline (Requirement)
                                    logger.w("WhereToDriverLookUpLoop: Non-200 flag (${response.body()?.flag}) — resetting UI state")
                                    if (activity.regions.isNotEmpty()) {
                                        for (region in activity.regions.filterNotNull()) {
                                            region.nearestDriverEta = 0
                                            region.nearestDriverDistance = "0"
                                            region.busy = true
                                        }
                                    }
                                    if (activity.mDriverList != null) {
                                        for (driver in activity.mDriverList!!) {
                                            driver?.marker?.remove()
                                        }
                                        activity.mDriverList = ArrayList()
                                    }
                                    activity.refreshVehicleLists(); activity.saveRegionCache()
                                    activity.refreshDriverMarkers()
                                }
                            } catch (e: Exception) {
                                logger.e("Exception occurred", e)
                            }
                        }
                    }

                    override fun onFailure(call: Call<RegionFareModel?>, t: Throwable) {
                        activity.shimmerLayout?.stopShimmer()
                        activity.binding!!.includeFindDriver.shimmerViewContainerCarList.stopShimmer()
                        activity.shimmer_view_container_two?.stopShimmer()
                        activity.shimmerLayout?.visibility = View.GONE
                        activity.binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.GONE
                        activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.GONE
                        activity.isRegionFareLoading = false
                        logger.e("Throwable occurred", t)
                    }
                })
            } catch (e: Exception) {
                activity.isRegionFareLoading = false
                Constants.BASE_URL = Preferences.get(activity.mContext, Preferences.REMOTE_BASE_URL)
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callGetDriverLookUpLoop() {
        logger.w("callGetRegionFareLoop (internal debug)")

        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val pickupCoords = activity.getValidPickupCoordinates()
                if (pickupCoords == null) {
                    android.util.Log.d("DRIVER_LOOKUP_STATE", "driver_lookup_blocked_invalid_pickup")
                    return
                }

                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                params["drop_location_address"] = safeDropAddress()
                params["ride_distance"] = activity.rideDistance
                params["pickup_location_address"] = AddressUtil.getActualPickupAddress(activity.mContext)
                params["ride_time"] = activity.rideTime
                params["requestType"] = "LOOP"
                params["latitude"] = pickupCoords.first.toString()
                params["longitude"] = pickupCoords.second.toString()

                if (!putCoordinatePairOrAbort(
                        params,
                        "op_drop_latitude",
                        "op_drop_longitude",
                        activity.destinationLatitude,
                        activity.destinationLongitude,
                        Preferences.KEY_DESTINATION_LAT,
                        Preferences.KEY_DESTINATION_LONG,
                        "callGetDriverLookUpLoop"
                    )
                ) {
                    return
                }

                if (activity.isScheduleON) {
                    params["start_date"] = activity.scheduleDateTimeFormate
                    params["promo_to_apply"] = "-1"
                    params["promo_applied"] = "0"
                } else {
                    if (activity.appliedPromo != 0) {
                        params["promo_to_apply"] = activity.appliedPromo.toString() + ""
                        params["promo_applied"] = "1"
                    } else {
                        params["promo_to_apply"] = "-1"
                        params["promo_applied"] = "0"
                    }
                }

                HomeUtil().putDefaultParams(params)
                @Suppress("UNCHECKED_CAST")
                logger.i("FindADriver-Prams (Loop): ${JSONObject(params as Map<Any, Any>)}")

                val resultCall = apiInterface.getDriverLookUpCallback(params)
                resultCall.enqueue(object : Callback<com.inride.client.data.remote.response.driverLook.DriverLookUpModel?> {
                    override fun onResponse(
                        call: Call<com.inride.client.data.remote.response.driverLook.DriverLookUpModel?>,
                        response: Response<com.inride.client.data.remote.response.driverLook.DriverLookUpModel?>
                    ) {
                        val gson = Gson()
                        val selectedRegionData = gson.toJson(response.body())
                        logger.i("FindADriver-Response (Loop): $selectedRegionData")
                        if (activity.isFromDriver) {
                            try {
                                    val responseBody = response.body()
                                    if (responseBody?.flag == 200) {
                                        val data = responseBody.data
                                        logger.d("GetDriverLookUpLoop: activeRegions=${data?.activeRegions?.size}, drivers=${data?.drivers?.size}")
                                        val activeRegionsList = data?.activeRegions
                                        if (activeRegionsList != null && activeRegionsList.size > 0) {
                                            if (activity.regions.size > 0) {
                                                for (i in activity.regions.indices) {
                                                    val regId = activity.regions.get(i)!!.regionId
                                                    val isOldSelected = activity.regions.get(i)!!.isSelected
                                                    var isFoundInActiveRegions = false

                                                    for (j in activeRegionsList.indices) {
                                                        val id = activeRegionsList[j].regionId
                                                        val resionCar = activeRegionsList[j].nearestDriverEta
                                                        val distCar = activeRegionsList[j].nearestDriverDistance

                                                    if (regId == id) {
                                                        isFoundInActiveRegions = true
                                                        activity.regions.get(i)!!.isSelected = isOldSelected
                                                        activity.regions.get(i)!!.nearestDriverDistance = distCar
                                                        if (resionCar == 0) {
                                                            activity.regions.get(i)!!.busy = true
                                                            activity.regions.get(i)!!.nearestDriverEta = resionCar
                                                        } else {
                                                            activity.regions.get(i)!!.busy = false
                                                            activity.regions.get(i)!!.nearestDriverEta = resionCar
                                                        }
                                                    }
                                                }
                                                if (!isFoundInActiveRegions) {
                                                    activity.regions.get(i)!!.isSelected = isOldSelected
                                                    activity.regions.get(i)!!.busy = true
                                                    activity.regions.get(i)!!.nearestDriverEta = 0
                                                    activity.regions.get(i)!!.nearestDriverDistance = "0"
                                                }
                                            }
                                            activity.refreshVehicleLists(); activity.saveRegionCache()
                                        }
                                        if (activity.Oldregions.size > 0) {
                                            for (i in activity.Oldregions.indices) {
                                                val regId = activity.Oldregions.get(i)!!.regionId
                                                val isOldSelected = activity.Oldregions.get(i)!!.isSelected
                                                var isFoundInActiveRegions = false

                                                    for (j in activeRegionsList.indices) {
                                                        val id = activeRegionsList[j].regionId
                                                        val resionCar = activeRegionsList[j].nearestDriverEta
                                                        val distCar = activeRegionsList[j].nearestDriverDistance

                                                        if (regId == id) {
                                                            isFoundInActiveRegions = true
                                                            activity.Oldregions.get(i)!!.isSelected = isOldSelected
                                                            activity.Oldregions.get(i)!!.nearestDriverDistance = distCar
                                                            if (resionCar == 0) {
                                                                activity.Oldregions.get(i)!!.busy = true
                                                                activity.Oldregions.get(i)!!.nearestDriverEta = resionCar
                                                            } else {
                                                                activity.Oldregions.get(i)!!.busy = false
                                                                activity.Oldregions.get(i)!!.nearestDriverEta = resionCar
                                                            }
                                                        }
                                                    }
                                                if (!isFoundInActiveRegions) {
                                                    activity.Oldregions.get(i)!!.isSelected = isOldSelected
                                                    activity.Oldregions.get(i)!!.busy = true
                                                    activity.Oldregions.get(i)!!.nearestDriverEta = 0
                                                    activity.Oldregions.get(i)!!.nearestDriverDistance = "0"
                                                }
                                            }
                                        }
                                        if (activity.Secondregions.size > 0) {
                                            for (i in activity.Secondregions.indices) {
                                                val regId = activity.Secondregions.get(i)!!.regionId
                                                val isOldSelected = activity.Secondregions.get(i)!!.isSelected
                                                var isFoundInActiveRegions = false

                                                    for (j in activeRegionsList.indices) {
                                                        val id = activeRegionsList[j].regionId
                                                        val resionCar = activeRegionsList[j].nearestDriverEta
                                                        val distCar = activeRegionsList[j].nearestDriverDistance

                                                        if (regId == id) {
                                                            isFoundInActiveRegions = true
                                                            activity.Secondregions.get(i)!!.isSelected = isOldSelected
                                                            activity.Secondregions.get(i)!!.nearestDriverDistance = distCar
                                                            if (resionCar == 0) {
                                                                activity.Secondregions.get(i)!!.busy = true
                                                                activity.Secondregions.get(i)!!.nearestDriverEta = resionCar
                                                            } else {
                                                                activity.Secondregions.get(i)!!.busy = false
                                                                activity.Secondregions.get(i)!!.nearestDriverEta = resionCar
                                                            }
                                                        }
                                                    }
                                                if (!isFoundInActiveRegions) {
                                                    activity.Secondregions.get(i)!!.isSelected = isOldSelected
                                                    activity.Secondregions.get(i)!!.busy = true
                                                    activity.Secondregions.get(i)!!.nearestDriverEta = 0
                                                    activity.Secondregions.get(i)!!.nearestDriverDistance = "0"
                                                }
                                            }
                                            activity.refreshVehicleLists(); activity.saveRegionCache()
                                        }
                                    } else {
                                        if (activity.regions.isNotEmpty()) {
                                            for (region in activity.regions.filterNotNull()) {
                                                region.nearestDriverEta = 0
                                                region.nearestDriverDistance = "0"
                                                region.busy = true
                                            }
                                        }
                                        if (activity.Oldregions.isNotEmpty()) {
                                            for (region in activity.Oldregions.filterNotNull()) {
                                                region.nearestDriverEta = 0
                                                region.nearestDriverDistance = "0"
                                                region.busy = true
                                            }
                                        }
                                        if (activity.Secondregions.isNotEmpty()) {
                                            for (region in activity.Secondregions.filterNotNull()) {
                                                region.nearestDriverEta = 0
                                                region.nearestDriverDistance = "0"
                                                region.busy = true
                                            }
                                        }
                                        activity.refreshVehicleLists(); activity.saveRegionCache()
                                        activity.refreshDriverMarkers()
                                    }
                                    activity.binding!!.includeFindDriver.btnConfirmRequestDisabled.visibility = View.GONE
                                    if (activity.isScheduleON) {
                                        activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.VISIBLE
                                        activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.GONE
                                    } else {
                                        activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.VISIBLE
                                        activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.GONE
                                    }

                                    if (activity.pathToDropLocationPolyline != null && activity.pathToDropLocationPolyline!!.isVisible) {
                                        logger.i("pathToDropLocationPolyline state is 1")
                                    } else {
                                        logger.i("pathToDropLocationPolyline state is 4")
                                    }

                                    val zoomLevel = activity.mMap!!.cameraPosition.zoom.toInt()
                                    if (response.body()!!.data.drivers != null) {
                                        if (activity.mDriverList != null) {
                                            for (driver in activity.mDriverList!!) {
                                                driver?.marker?.remove()
                                            }
                                            activity.mDriverList!!.clear()
                                        } else {
                                            activity.mDriverList = ArrayList()
                                        }

                                        for (i in response.body()!!.data.drivers.indices) {
                                            val mRegionDriver = Driver()
                                            mRegionDriver.bearing = response.body()!!.data.drivers.get(i).bearing
                                            mRegionDriver.driverId = response.body()!!.data.drivers.get(i).driverId
                                            mRegionDriver.distance = response.body()!!.data.drivers.get(i).distance
                                            mRegionDriver.region_id = response.body()!!.data.drivers.get(i).regionId
                                            mRegionDriver.historyIcon = response.body()!!.data.drivers.get(i).historyIcon
                                            mRegionDriver.latitude = response.body()!!.data.drivers.get(i).latitude
                                            mRegionDriver.longitude = response.body()!!.data.drivers.get(i).longitude
                                            mRegionDriver.vehicleType = response.body()!!.data.drivers.get(i).vehicleType
                                            activity.mDriverList!!.add(mRegionDriver)
                                        }
                                    } else {
                                        if (activity.mDriverList != null) {
                                            for (driver in activity.mDriverList!!) {
                                                driver?.marker?.remove()
                                            }
                                            activity.mDriverList!!.clear()
                                        } else {
                                            activity.mDriverList = ArrayList()
                                        }
                                    }
                                    activity.refreshDriverMarkers()

                                    // Ensure polyline is drawn if it's missing in loop
                                    if (activity.pathToDropLocationPolyline == null) {
                                        activity.filterPolylineData()
                                    }
                                    } else {
                                        // Handle non-200 flags (e.g. 204, 205, etc.) by marking as offline
                                        logger.w("GetDriverLookUpLoop: Non-200 flag (${responseBody?.flag}) — resetting UI state")
                                        if (activity.regions.isNotEmpty()) {
                                            for (region in activity.regions.filterNotNull()) {
                                                region.nearestDriverEta = 0
                                                region.nearestDriverDistance = "0"
                                                region.busy = true
                                            }
                                        }
                                        if (activity.Oldregions.isNotEmpty()) {
                                            for (region in activity.Oldregions.filterNotNull()) {
                                                region.nearestDriverEta = 0
                                                region.nearestDriverDistance = "0"
                                                region.busy = true
                                            }
                                        }
                                        if (activity.Secondregions.isNotEmpty()) {
                                            for (region in activity.Secondregions.filterNotNull()) {
                                                region.nearestDriverEta = 0
                                                region.nearestDriverDistance = "0"
                                                region.busy = true
                                            }
                                        }
                                        if (activity.mDriverList != null) {
                                            for (driver in activity.mDriverList!!) {
                                                driver?.marker?.remove()
                                            }
                                            activity.mDriverList!!.clear()
                                        }
                                        
                                        activity.refreshVehicleLists(); activity.saveRegionCache()
                                        activity.refreshDriverMarkers()
                                    }
                            } catch (e: Exception) {
                                logger.e("Exception occurred", e)
                            }
                        }
                    }

                    override fun onFailure(
                        call: Call<com.inride.client.data.remote.response.driverLook.DriverLookUpModel?>,
                        t: Throwable
                    ) {
                        logger.e("Throwable occurred", t)
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callCheckStatus() {
        logger.w("callCheckStatus triggered")

        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                if (!putCoordinatePairOrAbort(
                        params,
                        "latitude",
                        "longitude",
                        activity.currentLatitude,
                        activity.currentLongitude,
                        Preferences.KEY_LATITUDE,
                        Preferences.KEY_LONGITUDE,
                        "callCheckStatus"
                    )
                ) {
                    return
                }

                HomeUtil().putDefaultParams(params)
                @Suppress("UNCHECKED_CAST")
                logger.i("FindADriver Params: ${JSONObject(params as Map<Any, Any>)}")

                val resultCall = apiInterface.isInRideCallback(params)
                resultCall.enqueue(object : Callback<IsInRideModel?> {
                    override fun onResponse(
                        call: Call<IsInRideModel?>,
                        response: Response<IsInRideModel?>
                    ) {
                        try {
                            if (response.body()?.flag == 200) {
                                if (response.body()?.data?.isInRide == true) {
                                    callApiLoginAccessToken()
                                }
                            } else if (response.body()!!.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                response.body()!!.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                Utils.logoutUser(activity.mContext, activity)
                                activity.cancelFindDriverETATime()
                            } else if (response.body()!!.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                if (!activity.isDialodShow()) {
                                    activity.somethingWentWrongDialog()
                                }
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }

                    override fun onFailure(call: Call<IsInRideModel?>, t: Throwable) {
                        logger.e("Throwable occurred", t)
                        if (!activity.isDialodShow()) {
                            activity.somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callApiLoginAccessToken() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_restore_api_called")
                val params = HashMap<String, String>()
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                params["device_name"] = MyApplication.getInstance().deviceName()
                params["os_version"] = MyApplication.getInstance().osVersion()
                params["country"] = MyApplication.getInstance().country()
                params["login_type"] = "0"
                params["pickup_location_address"] = AddressUtil.getActualPickupAddress(activity.mContext)

                if (!putStoredCurrentLocationOrAbort(params, "latitude", "longitude", "callApiLoginAccessToken")) {
                    return
                }

                HomeUtil().putDefaultParams(params)
                @Suppress("UNCHECKED_CAST")
                logger.i("OTP Params: ${JSONObject(params as Map<Any, Any>)}")
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val resultCall = apiInterface.getUserCurrentStatusCallback(params)
                resultCall.enqueue(object : Callback<RideStatusResponse?> {
                    override fun onResponse(
                        call: Call<RideStatusResponse?>,
                        response: Response<RideStatusResponse?>
                    ) {
                        val body = response.body() ?: return
                        val flag = body.flag ?: 0
                        val engagementInfo = body.lastEngagementInfo
                        
                        // Handle restored updated_fare popup after app kill
                        val updatedFare = body.lastEngagementInfo?.firstOrNull()?.updatedFare
                        android.util.Log.d("FARE_UPDATE_DEBUG", "ApiHelper onResponse get_current_user_status. Flag: $flag, updatedFare obj present: ${updatedFare != null}, fare value: ${updatedFare?.fare}, message: ${updatedFare?.message}")
                        
                        if ((flag == 132 || flag == 105 || flag == 304 || flag == 131) && updatedFare != null && !updatedFare.fare.isNullOrBlank()) {
                            val currency = body.currency ?: ""
                            android.util.Log.d("FARE_UPDATE_DEBUG", "Triggering showFareUpdatePremiumDialog from ApiHelper with currency: $currency, fare: ${updatedFare.fare}")
                            activity.showFareUpdatePremiumDialog(currency, updatedFare.fare!!)
                        } else {
                            android.util.Log.d("FARE_UPDATE_DEBUG", "Dismissing fare update dialog from ApiHelper")
                            activity.dismissFareUpdatePremiumDialog()
                        }
                        
                        val rebookedAfterCancel = body.rebooked_after_cancel ?: engagementInfo?.firstOrNull()?.rebooked_after_cancel ?: 0
                        val sessionStarted = body.sessionStarted ?: 0
                        val isPushSayingReallocation = activity.pendingRideCancelIntent?.getBooleanExtra("is_reallocation_push", false) == true
                        
                        // --- REALLOCATION GUARDS ---
                        val isWaitingOrReallocationFlag = flag == 105 || flag == 402 || flag == 131
                        if (isWaitingOrReallocationFlag) {
                            val uiState = activity.arrivingViewModel.uiState.value
                            val eventSessionId = body.sessionId?.toString() ?: ""
                            
                            val isArrivingOrActive = uiState.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.ACCEPTED || 
                                    uiState.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.STARTED || 
                                    uiState.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.RIDE_ON_RIDE || 
                                    uiState.ridePhase == com.inride.client.presentation.arriving.model.RidePhase.ARRIVED
                            
                            if (isArrivingOrActive) {
                                logger.w("REALLOCATION_GUARD: looking_for_another_driver_blocked_active_ride_exists. phase=${uiState.ridePhase}")
                                return
                            }
                            if (uiState.retryInProgress) {
                                logger.w("REALLOCATION_GUARD: looking_for_another_driver_blocked_retry_in_progress")
                                return
                            }
                            if (uiState.sessionId.isNotBlank() && eventSessionId.isNotBlank() && eventSessionId != uiState.sessionId) {
                                logger.w("REALLOCATION_GUARD: looking_for_another_driver_blocked_old_generation. eventSessionId=$eventSessionId, currentSessionId=${uiState.sessionId}")
                                return
                            }
                            logger.i("REALLOCATION_GUARD: looking_for_another_driver_allowed")
                        }
                        // ---------------------------
                        
                        // Active Ride Override: If the backend sends rebooked_after_cancel=1 but the engagement
                        // already has an active driver and status, it means the retry succeeded and we should NOT
                        // treat it as a cancelled reallocation. We must let it fall through to flag 132 processing.
                        val firstEngagement = engagementInfo?.firstOrNull()
                        val hasActiveDriver = firstEngagement?.driverId != null && firstEngagement.driverId != 0
                        val isActiveStatus = firstEngagement?.status == 1 || firstEngagement?.status == 14 || firstEngagement?.status == 2 || firstEngagement?.status == 20
                        val isTrulyActiveRide = hasActiveDriver && isActiveStatus
                        
                        val effectiveRebookedAfterCancel = if (isTrulyActiveRide) {
                            logger.w("REALLOCATION_GUARD: Backend sent rebookedAfterCancel=1, but engagement is ACTIVE (status=${firstEngagement?.status}, driver=${firstEngagement?.driverId}). IGNORING rebookedAfterCancel.")
                            0
                        } else {
                            rebookedAfterCancel
                        }
                        
                        if (effectiveRebookedAfterCancel == 1 || isPushSayingReallocation) {
                            if (flag != 402) {
                                val pickupAddress = body.pickupLocationAddress
                                val dropAddress = body.dropLocationAddress
                                val pickupLat = body.pickupLatitude
                                val pickupLng = body.pickupLongitude
                                val dropLat = body.opDropLatitude
                                val dropLng = body.opDropLongitude
                                val fare = body.finalSettledFare
                                val currency = body.currency
                                val paymentDesc = body.payment_description
                                val warning = body.customer_ride_warning
                                val timerDuration = body.sessionRequestTime ?: body.sessionTimer ?: 30
                                val sessionId = body.sessionId?.toString() ?: ""
                                val engagementId = engagementInfo?.firstOrNull()?.engagementId?.toString() ?: body.sessionId?.toString() ?: ""
                                
                                logger.d("RIDE_REALLOCATION_LOG ApiHelper: Reallocation active (flag=$flag, sessionStarted=$sessionStarted, rebookedAfterCancel=1) with engagementId=$engagementId")
                                activity.handleDriverCancelledRide(
                                    message = "Looking for driver...",
                                    engagementId = engagementId,
                                    source = "API_HELPER",
                                    userReallocation = 1,
                                    flag = 105, // Force flag to 105 so UI treats it as an active search
                                    pickupAddress = pickupAddress,
                                    dropAddress = dropAddress,
                                    pickupLat = pickupLat,
                                    pickupLng = pickupLng,
                                    dropLat = dropLat,
                                    dropLng = dropLng,
                                    fare = fare,
                                    currency = currency,
                                    paymentDesc = paymentDesc,
                                    warning = warning,
                                    timerDuration = timerDuration,
                                    sessionId = sessionId,
                                    showTimeoutImmediately = false,
                                    sessionStarted = sessionStarted,
                                    rebookedAfterCancel = true
                                )
                                return
                            }
                            if (flag == 402) {
                                val pickupAddress = body.pickupLocationAddress
                                val dropAddress = body.dropLocationAddress
                                val pickupLat = body.pickupLatitude
                                val pickupLng = body.pickupLongitude
                                val dropLat = body.opDropLatitude
                                val dropLng = body.opDropLongitude
                                val fare = body.finalSettledFare
                                val currency = body.currency
                                val paymentDesc = body.payment_description
                                val warning = body.customer_ride_warning
                                val timerDuration = body.sessionRequestTime ?: body.sessionTimer ?: 30
                                val sessionId = body.sessionId?.toString() ?: ""
                                val engagementId = engagementInfo?.firstOrNull()?.engagementId?.toString() ?: body.sessionId?.toString() ?: ""

                                logger.d("RIDE_REALLOCATION_LOG ApiHelper: Reallocation timeout (flag=402, rebookedAfterCancel=1) with engagementId=$engagementId")
                                activity.handleDriverCancelledRide(
                                    message = "Timeout",
                                    engagementId = engagementId,
                                    source = "API_HELPER",
                                    userReallocation = 1,
                                    flag = flag,
                                    pickupAddress = pickupAddress,
                                    dropAddress = dropAddress,
                                    pickupLat = pickupLat,
                                    pickupLng = pickupLng,
                                    dropLat = dropLat,
                                    dropLng = dropLng,
                                    fare = fare,
                                    currency = currency,
                                    paymentDesc = paymentDesc,
                                    warning = warning,
                                    timerDuration = timerDuration,
                                    sessionId = sessionId,
                                    showTimeoutImmediately = true,
                                    sessionStarted = sessionStarted,
                                    rebookedAfterCancel = true
                                )
                                return
                            }
                        }

                        if (activity.isRideCancelByUser == "Yes" && !isPushSayingReallocation) {
                            logger.w("RideCancelLaunch: API returned flag=$flag, rebookedAfterCancel=$rebookedAfterCancel. Falling back to normal cancel UI.")
                            activity.fallbackToNormalRideCancel()
                            return
                        }

                        // ── Non-reallocation WAITING_SESSION handling ──────────────────────────
                        // Flags 105/402/131 that are NOT part of a rebookedAfterCancel reallocation
                        // must update the arriving ViewModel directly. The old Activity-based code
                        // below does not handle these correctly (105 falls through silently,
                        // 402 navigates to Home, 131 does nothing).
                        if (rebookedAfterCancel != 1) {
                            when (flag) {
                                105, 402 -> {
                                    val duration = body.sessionRequestTime ?: body.sessionTimer ?: 0
                                    val elapsed = body.sessionStarted ?: 0
                                    logger.i("LOOKING_TIMER ApiHelper: flag=$flag → WAITING_SESSION. duration=$duration elapsed=$elapsed")
                                    activity.arrivingViewModel.updateWaitingSession(
                                        sessionId = body.sessionId?.toString() ?: "",
                                        duration = duration,
                                        elapsed = elapsed
                                    )
                                    return
                                }
                                131 -> {
                                    logger.w("LOOKING_TIMER ApiHelper: flag=131 → no driver found")
                                    Preferences.save(activity.mContext, Preferences.LAST_SESSION_DATA, "")
                                    activity.arrivingViewModel.onLookingTimedOut()
                                    return
                                }
                            }
                        }

                        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == response.body()!!.flag || response.body()!!.flag == 402 || response.body()!!.flag == 328 || response.body()!!.flag == 304) {
                            val gson = Gson()
                            gson.toJson(response.body())
                            Preferences.save(activity.mContext, Preferences.LAST_RIDE_DATA, "")
                            
                            android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_restore_response_received")
                            android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_restore_flag=" + response.body()!!.flag)

                            if (engagementInfo != null && engagementInfo.isNotEmpty() &&
                                (response.body()!!.flag == 132 || response.body()!!.flag == 105 || response.body()!!.flag == 304)
                            ) {
                                val lastEngagementInfo = engagementInfo[0]
                                android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_restore_engagement_id=" + lastEngagementInfo.engagementId)
                                android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_restore_driver_id=" + lastEngagementInfo.driverId)
                                android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_restore_status=" + lastEngagementInfo.status)

                                val ps = lastEngagementInfo.plateStructure
                                if (ps != null) {
                                    logger.i("PLATE_STRUCTURE: ride_creation_plate_structure_received")
                                    logger.d("PLATE_STRUCTURE: plate_structure_alphabets_count - ${ps.alphabets?.size ?: 0}")
                                    logger.d("PLATE_STRUCTURE: plate_structure_numbers_count - ${ps.numbers?.size ?: 0}")
                                } else {
                                    logger.w("PLATE_STRUCTURE: plate_structure_missing")
                                }

                                val mLastEngagmentData = gson.toJson(lastEngagementInfo)

                                if (com.inride.client.domain.models.EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.status ||
                                    com.inride.client.domain.models.EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.status ||
                                    com.inride.client.domain.models.EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.status ||
                                    com.inride.client.domain.models.EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.status
                                ) {
                                    val isReallocating = activity.arrivingViewModel.uiState.value.isReallocating
                                    val oldEngagementId = activity.arrivingViewModel.uiState.value.engagementId
                                    val newEngagementId = lastEngagementInfo.engagementId?.toString()
                                    val isNewEngagement = newEngagementId != null && newEngagementId != oldEngagementId && newEngagementId.isNotBlank() && newEngagementId != "null"
                                    val driverAvailable = lastEngagementInfo.driverId != null && lastEngagementInfo.driverId != 0
                                    
                                    if (isReallocating && !isNewEngagement && !driverAvailable) {
                                        logger.d("ApiHelper: Reallocating active, ignoring old status reconnect for engagementId=$newEngagementId")
                                        android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_restore_failed_reason=reallocating")
                                        return
                                    }

                                    activity.cancelFindDriverETATime()
                                    Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData)
                                    android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_restore_success")
                                    activity.rideStateManager.restoreFromEngagement(lastEngagementInfo.status)
                                } else {
                                    android.util.Log.d("UPDATED_FARE_PUSH", "active_ride_restore_failed_reason=status_not_active")
                                    activity.cancelFindDriverETATime()
                                    Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                    Handler(Looper.getMainLooper()).postDelayed(Runnable {
                                        val intent = Intent(activity.mContext, HomeActivity::class.java)
                                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        activity.startActivity(intent)
                                    }, 1000)
                                }
                            } else if (response.body() != null && response.body()!!.flag == 134) {
                                activity.cancelFindDriverETATime()
                                Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                val lastRide = response.body()!!.lastRide
                                val mLastRideData = gson.toJson(lastRide)
                                Preferences.save(activity.mContext, Preferences.LAST_RIDE_DATA, mLastRideData)


                                val intent = Intent(activity.mContext, RatingScreenActivity::class.java)
                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                activity.startActivity(intent)
                            } else {
                                activity.cancelFindDriverETATime()
                                Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                                Handler(Looper.getMainLooper()).postDelayed(Runnable {
                                    val intent = Intent(activity.mContext, HomeActivity::class.java)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    activity.startActivity(intent)
                                }, 1000)
                            }
                        } else if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == (if (response.body() != null) response.body()!!.flag else null)) {
                            val gson = Gson()
                            val encryptData = response.body()?.encryptData ?: ""
                            if (Preferences.get(activity.mContext, Preferences.ENCRYPTION_URLS).orEmpty().contains("get_current_user_status")) {
                                val decryptedData = EncryptionUtils.decrypt(encryptData)
                                val mDataResponse = gson.fromJson<RideStatusResponse>(decryptedData, RideStatusResponse::class.java)
                                logger.d("Decrypted check-status data: $decryptedData")
                                activity.decryptedDataGetCurrentUserStatus(mDataResponse)
                            } else if (encryptData.isNotEmpty()) {
                                // Fallback: server sent encrypted data but ENCRYPTION_URLS doesn't list it
                                try {
                                    val decryptedData = EncryptionUtils.decrypt(encryptData)
                                    if (!decryptedData.isNullOrEmpty()) {
                                        val mDataResponse = gson.fromJson<RideStatusResponse>(decryptedData, RideStatusResponse::class.java)
                                        activity.decryptedDataGetCurrentUserStatus(mDataResponse)
                                        logger.d("get_current_user_status: fallback decryption succeeded")
                                    }
                                } catch (e: Exception) {
                                    logger.e("get_current_user_status: fallback decryption failed", e)
                                }
                            }
                        } else if (response.body() != null && response.body()!!.flag == 134) {
                            activity.cancelFindDriverETATime()
                            val gson = Gson()
                            Preferences.save(activity.mContext, Preferences.LAST_ENGAGEMENT_DATA, "")
                            val lastRide = response.body()!!.lastRide
                            val mLastRideData = gson.toJson(lastRide)
                            Preferences.save(activity.mContext, Preferences.LAST_RIDE_DATA, mLastRideData)

                            val intent = Intent(activity.mContext, RatingScreenActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            activity.startActivity(intent)
                        } else if (response.body()!!.flag == 101 || response.body()!!.flag == 401) {
                            activity.cancelFindDriverETATime()
                            Toast.makeText(activity.mContext, response.body()!!.error, Toast.LENGTH_SHORT).show()
                            val intent = Intent(activity.mContext, ChooseLoginActivity::class.java)
                            intent.putExtra("no_anim", "yes")
                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            activity.mContext.startActivity(intent)
                        }
                    }

                    override fun onFailure(call: Call<RideStatusResponse?>, t: Throwable) {
                        logger.e("Throwable occurred", t)
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callSearchOpenPremises(
        position: Int,
        modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?,
        sourceType: String?
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.searchAutoCompleteOpenPremisesCallback(urlToCall)

                resultCall.enqueue(object : Callback<JsonArray?> {
                    override fun onResponse(
                        call: Call<JsonArray?>,
                        response: Response<JsonArray?>
                    ) {
                        try {
                            val jsonArray = JSONArray(response.body().toString())
                            val selfServerSearchList = ArrayList<SelfServerSearchModel?>()
                            if (jsonArray.length() == 0) {
                            } else {
                                for (i in 0..<jsonArray.length()) {
                                    val jsonObject = jsonArray.getJSONObject(i)
                                    val selfServerSearchModel = SelfServerSearchModel()
                                    selfServerSearchModel.address_name = jsonObject.getString("display_name")
                                    selfServerSearchModel.lat = jsonObject.getString("lat")
                                    selfServerSearchModel.lon = jsonObject.getString("lon")
                                    selfServerSearchList.add(selfServerSearchModel)
                                }
                            }
                            // Update Compose inline search results FIRST (before XML which may fail)
                            activity.updateComposeSearchResultsFromSelf(selfServerSearchList, sourceType ?: "")
                            val selfSearchAutocompleteAdapter = SelfSearchAutocompleteAdapter(
                                activity.mContext,
                                sourceType
                            )
                            replaceRecyclerWithComposeSelf(
                                activity.binding!!.includeHomeInitial.recyclerAutoCompleteSearch!!,
                                selfSearchAutocompleteAdapter,
                                selfServerSearchList
                            )
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                            callSearchAfterFail(position, modify, urlToCall, sourceType)
                        }
                    }

                    override fun onFailure(call: Call<JsonArray?>, t: Throwable) {
                        Toast.makeText(
                            activity.mContext,
                            activity.getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                        callSearchAfterFail(position, modify, urlToCall, sourceType)
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
                callSearchAfterFail(position, modify, urlToCall, sourceType)
            }
        }
    }

    fun callSearchSelfServer(
        position: Int,
        modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?,
        sourceType: String?
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.searchAutoCompleteCallback(urlToCall)

                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val selfServerSearchList = ArrayList<SelfServerSearchModel?>()
                            val mObj = JSONObject(response.body().toString())
                            val jsonArray = mObj.getJSONArray("data")
                            if (jsonArray.length() == 0) {
                            } else {
                                for (i in 0..<jsonArray.length()) {
                                    val jsonObject = jsonArray.getJSONObject(i)
                                    val selfServerSearchModel = SelfServerSearchModel()
                                    selfServerSearchModel.address_name = jsonObject.getString("display_name")
                                    selfServerSearchModel.lat = jsonObject.getString("lat")
                                    selfServerSearchModel.lon = jsonObject.getString("lon")
                                    selfServerSearchList.add(selfServerSearchModel)
                                }
                            }
                            // Update Compose inline search results FIRST (before XML which may fail)
                            activity.updateComposeSearchResultsFromSelf(selfServerSearchList, sourceType ?: "")
                            val selfSearchAutocompleteAdapter = SelfSearchAutocompleteAdapter(
                                activity.mContext,
                                sourceType
                            )
                            replaceRecyclerWithComposeSelf(
                                activity.binding!!.includeHomeInitial.recyclerAutoCompleteSearch!!,
                                selfSearchAutocompleteAdapter,
                                selfServerSearchList
                            )
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                            callSearchAfterFail(position, modify, urlToCall, sourceType)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        logger.e("Throwable occurred", t)
                        Toast.makeText(
                            activity.mContext,
                            activity.getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                        callSearchAfterFail(position, modify, urlToCall, sourceType)
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
                callSearchAfterFail(position, modify, urlToCall, sourceType)
            }
        }
    }

    fun callSearchAfterFail(
        linePosition: Int,
        modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?,
        sourceType: String?
    ) {
        val updatePosition = linePosition + 1
        if (updatePosition >= modify.size) {
            logger.w("Search fail position $updatePosition is greater than the list size.")
        } else {
            val mapName = modify.get(updatePosition)!!.mapName
            if (mapName.equals("ONPREMISES", ignoreCase = true)) {
                logger.d("filterSearch: transition to ONPREMISES")
                callSearchOpenPremises(updatePosition, modify, urlToCall, sourceType)
            } else if (mapName.equals("GOOGLE", ignoreCase = true)) {
                logger.d("filterSearch: transition to GoogleAPI")
                callGoogleMapAutoComplete(linePosition, modify, urlToCall, sourceType)
            } else if (mapName.equals("SELFSERVER", ignoreCase = true)) {
                callSearchSelfServer(updatePosition, modify, urlToCall, sourceType)
                logger.d("filterSearch: transition to SELFAPI")
            }
        }
    }

    /**
     * Called from Compose search result click — fetches Google Place details by placeId,
     * saves lat/lng to preferences, and navigates appropriately.
     */
    fun callGooglePlaceDetailForCompose(placeId: String, sourceType: String) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val googleMapKey = Preferences.get(activity.mContext, Preferences.KEY_GOOGLE_MAP_KEY)
                val apiInterface = ApiClient.googleMapClient.create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.getGooglePlaceApi(placeId, googleMapKey)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val placeDetailsResponse = GsonBuilder().create().fromJson(
                                mObj.toString(),
                                com.inride.client.data.remote.response.placeDetail.PlaceDetailsResponse::class.java
                            )
                            if (placeDetailsResponse.status == "OK" && placeDetailsResponse.result != null) {
                                val lat = placeDetailsResponse.result.geometry.location.lat
                                val lng = placeDetailsResponse.result.geometry.location.lng

                                if (sourceType == "source") {
                                    Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LAT, lat.toString())
                                    Preferences.save(activity.mContext, Preferences.KEY_SOURCE_LONG, lng.toString())
                                    activity.updatePickupManualSelection(true)
                                    activity.sourceLatitude = lat
                                    activity.sourceLongitude = lng
                                    activity.selectedSourceLocation = com.inride.client.domain.models.LocationModel(
                                        address = activity.whereToState.sourceText,
                                        lat = lat,
                                        lng = lng,
                                        placeId = placeId,
                                        source = com.inride.client.domain.models.LocationSource.SEARCH
                                    )
                                    // If destination is already selected (e.g. after swap), proceed directly.
                                    // Otherwise, move focus to destination input.
                                    if (!activity.tryProceedAfterSourceSelection("COMPOSE_SEARCH_RESULT_SOURCE_GOOGLE")) {
                                        activity.currentEditFocus = true
                                        activity.whereToState = activity.whereToState.copy(requestDestinationFocus = true)
                                        activity.binding?.includeHomeInitial?.editTextSearchDestInitial?.requestFocus()
                                    }
                                } else {
                                    Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_LAT, lat.toString())
                                    Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_LONG, lng.toString())
                                    Preferences.save(activity.mContext, Preferences.KEY_SELECTED_DEST_LAT, lat.toString())
                                    Preferences.save(activity.mContext, Preferences.KEY_SELECTED_DEST_LNG, lng.toString())
                                    Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_SOURCE, "SEARCH_RESULT")

                                    val dispName = Preferences.get(activity.mContext, "KEY_SELECTED_DEST_DISPLAY_NAME")
                                    val fullAddr = Preferences.get(activity.mContext, "KEY_SELECTED_DEST_FULL_ADDRESS")
                                    android.util.Log.d(
                                        "DESTINATION_SELECTION_FLOW",
                                        "source=SEARCH_RESULT\n" +
                                        "place_name=$dispName\n" +
                                        "selected_destination_address=$fullAddr\n" +
                                        "lat=$lat\n" +
                                        "lng=$lng\n" +
                                        "reverse_geocode_allowed=false"
                                    )

                                    activity.destinationLatitude = lat
                                    activity.destinationLongitude = lng
                                    activity.selectedDestinationLocation = com.inride.client.domain.models.LocationModel(
                                        address = activity.whereToState.destinationText,
                                        lat = lat,
                                        lng = lng,
                                        placeId = placeId,
                                        source = com.inride.client.domain.models.LocationSource.SEARCH
                                    )

                                    // Validate source before proceeding
                                    val srcLat = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_LAT) ?: "0.0"
                                    val srcName = activity.whereToState.sourceText
                                    if ((srcLat == "0.0" || srcLat.isEmpty()) && srcName.isEmpty()) {
                                        // Source not set — ask user for start address
                                        activity.currentEditFocus = false
                                        activity.binding?.includeHomeInitial?.editTextSearchInitial?.setText("")
                                        activity.binding?.includeHomeInitial?.editTextSearchInitial?.requestFocus()
                                        android.widget.Toast.makeText(activity.mContext, activity.mContext.getString(com.inride.client.R.string.please_enter_start_location), android.widget.Toast.LENGTH_SHORT).show()
                                    } else {
                                        if (ActivityCompat.checkSelfPermission(
                                                activity.mContext,
                                                Manifest.permission.ACCESS_FINE_LOCATION
                                            ) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(
                                                activity.mContext,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            ) != PackageManager.PERMISSION_GRANTED
                                        ) {
                                            // TODO: Consider calling
                                            //    ActivityCompat#requestPermissions
                                            // here to request the missing permissions, and then overriding
                                            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                            //                                          int[] grantResults)
                                            // to handle the case where the user grants the permission. See the documentation
                                            // for ActivityCompat#requestPermissions for more details.
                                            return
                                        }
                                        if (ActivityCompat.checkSelfPermission(
                                                activity.mContext,
                                                Manifest.permission.ACCESS_FINE_LOCATION
                                            ) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(
                                                activity.mContext,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            ) != PackageManager.PERMISSION_GRANTED
                                        ) {
                                            // TODO: Consider calling
                                            //    ActivityCompat#requestPermissions
                                            // here to request the missing permissions, and then overriding
                                            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                            //                                          int[] grantResults)
                                            // to handle the case where the user grants the permission. See the documentation
                                            // for ActivityCompat#requestPermissions for more details.
                                            return
                                        }
                                        activity.openFindADriverScreen("COMPOSE_SEARCH_RESULT")
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }
                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        logger.e("Throwable occurred", t)
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
            }
        }
    }

    /**
     * Called when the user taps save on a Google search result.
     * Fetches lat/lng for the placeId and then calls back to launch AddPlaceActivity.
     */
    fun callGooglePlaceDetailForSave(placeId: String, address: String, onResult: (lat: Double, lng: Double) -> Unit) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val googleMapKey = Preferences.get(activity.mContext, Preferences.KEY_GOOGLE_MAP_KEY)
                val apiInterface = ApiClient.googleMapClient.create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.getGooglePlaceApi(placeId, googleMapKey)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val placeDetailsResponse = GsonBuilder().create().fromJson(
                                mObj.toString(),
                                com.inride.client.data.remote.response.placeDetail.PlaceDetailsResponse::class.java
                            )
                            if (placeDetailsResponse.status == "OK" && placeDetailsResponse.result != null) {
                                val lat = placeDetailsResponse.result.geometry.location.lat
                                val lng = placeDetailsResponse.result.geometry.location.lng
                                onResult(lat, lng)
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }
                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        logger.e("Throwable occurred", t)
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callGoogleMapAutoComplete(
        linePosition: Int,
        modify: ArrayList<ReverseApiPriority?>,
        urlToCall: String?,
        sourceType: String?
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface = ApiClient.googleMapClient.create<ApiInterface>(ApiInterface::class.java)
                val resultCall = apiInterface.searchAutoCompleteCallback(urlToCall)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val g_son = GsonBuilder().create()
                            val myJson = g_son.toJson(mObj.toString())
                            logger.i("Search Response: $myJson")
                            val placesAutocompleteResponse = GsonBuilder().create().fromJson<PlacesAutocompleteResponse>(
                                mObj.toString(),
                                PlacesAutocompleteResponse::class.java
                            )

                            val predictions = (placesAutocompleteResponse.predictions ?: arrayListOf()) as ArrayList<com.inride.client.data.remote.response.autocompleteResponse.Prediction?>
                            // Update Compose inline search results FIRST (before XML which may fail)
                            activity.updateComposeSearchResults(predictions, sourceType ?: "")
                            val googleMapAutocompleteAdapter = GoogleMapAutocompleteAdapter(
                                activity.mContext,
                                sourceType
                            )
                            googleMapAutocompleteAdapter.setList(predictions)
                            replaceRecyclerWithCompose(
                                activity.binding!!.includeHomeInitial.recyclerAutoCompleteSearch!!,
                                googleMapAutocompleteAdapter
                            )
                        } catch (e: Exception) {
                            callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
                            logger.e("Exception occurred", e)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        logger.e("Throwable occurred", t)
                        callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
                    }
                })
            } catch (e: Exception) {
                callSearchAfterFail(linePosition, modify, urlToCall, sourceType)
                logger.e("Exception occurred", e)
            }
        }
    }

    fun callApiEnterPromoCode(
        bottomSheetDialog: BottomSheetDialog,
        tvError: TextView,
        progressBar: ProgressBar,
        btnApplyCode: TextView,
        mCode: String?
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                progressBar.visibility = View.VISIBLE
                btnApplyCode.visibility = View.GONE
                tvError.visibility = View.GONE
                val params = HashMap<String, String>()
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                params["code"] = mCode ?: ""
                HomeUtil().putDefaultParams(params)
                @Suppress("UNCHECKED_CAST")
                logger.i("OTP Params: ${JSONObject(params as Map<Any, Any>)}")
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val resultCall = apiInterface.enterPromoCode(params)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        progressBar.visibility = View.GONE
                        btnApplyCode.visibility = View.VISIBLE

                        try {
                            val jObj = JSONObject(response.body().toString())
                            if (jObj.getInt("flag") == 200) {
                                jObj.getString("message")
                                val jsonObject = jObj.getJSONObject("data")
                                activity.appliedPromo = jsonObject.getInt("applied_promo_id")
                                activity.binding!!.includeFindDriver.tvEnterCode.text = activity.mContext.getString(R.string.coupon_applied_new)
                                activity.binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
                                activity.promoHelper.hidePromoBanner()
                                tvError.setTextColor(activity.mContext.getColor(R.color.green))
                                tvError.visibility = View.VISIBLE
                                tvError.text = jObj.getString("message")
                                bottomSheetDialog.dismiss()
                                activity.showFireAnimation()
                                callApiGetRegionFare()
                            } else if (jObj.getInt("flag") == 103) {
                                tvError.setTextColor(activity.mContext.getColor(R.color.red))
                                tvError.visibility = View.VISIBLE
                                tvError.text = jObj.getString("message")
                            } else if (jObj.getInt("flag") == 101 || jObj.getInt("flag") == 401) {
                                Toast.makeText(activity.mContext, activity.mContext.getString(com.inride.client.R.string.session_expired), Toast.LENGTH_SHORT).show()
                                val intent = Intent(activity.mContext, ChooseLoginActivity::class.java)
                                intent.putExtra("no_anim", "yes")
                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                activity.mContext.startActivity(intent)
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        progressBar.visibility = View.GONE
                        btnApplyCode.visibility = View.VISIBLE
                        logger.e("Throwable occurred", t)
                    }
                })
            } catch (e: Exception) {
                logger.e("Exception occurred", e)
            }
        }
    }

    fun handleWalletValidation(
        region: Region,
        fare: Double,
        button: TextView?,
        onSuccess: () -> Unit
    ) {
        val paymentPref = Preferences.get(activity.mContext, Preferences.KEY_PAYMENT_PREFERENCE)
        if (paymentPref == "2") { // Wallet
            val walletBala = Preferences.getDouble(activity.mContext, Preferences.WALLET_BALANCE)
            if (walletBala >= fare) {
                onSuccess()
            } else {
                // Redirect to Add Funds
                val amountToBeAdd = fare - walletBala
                val mAmt = kotlin.math.ceil(amountToBeAdd).toInt()
                
                android.util.Log.d("WALLET_VAL", "Insufficient balance for Wallet payment. Fare: $fare, Balance: $walletBala. Redirecting to Add Funds with difference: $mAmt")
                
                val intent = Intent(activity.mContext, AddDifferenceWalletActivity::class.java).apply {
                    putExtra("amountAdd", "$mAmt")
                    putExtra("isRequiredAmountFlow", true)
                    putExtra("rideDistance", "${region.rideDistance}")
                    putExtra("sourceLatitude", "${activity.sourceLatitude}")
                    putExtra("sourceLongitude", "${activity.sourceLongitude}")
                    putExtra("destinationLatitude", "${activity.destinationLatitude}")
                    putExtra("destinationLongitude", "${activity.destinationLongitude}")
                    putExtra("regionId", "${region.regionId}")
                    putExtra("vehicleTax", "${region.vehicleTax}")
                    putExtra("customerBaseFare", "${region.fare}")
                    putExtra("fare", "$fare")
                    putExtra("biddingStructure", "${region.bidding_structure}")
                    putExtra("nearestDriverEta", "$mAmt")
                    putExtra("maxFare", "${region.maxFare}")
                    putExtra("minFare", "${region.minFare}")
                    putExtra("mCurrency", activity.mCurrency)
                    putExtra("fareInterval", "${region.fareInterval}")
                    putExtra("appliedPromo", activity.appliedPromo)
                    putExtra("isHourly", region.isHourly)
                    putExtra("slot_matched", "${region.selected_slot_matched}")
                    putExtra("slot_hour", "${region.slot_hour}")
                }
                activity.startActivity(intent)
            }
        } else {
            // Cash or other
            onSuccess()
        }
    }

    fun callApiStartBid(
        mRegionObj: Region,
        enteredAmount: Double?,
        buttonConfirmRequest: TextView
    ) {
        handleWalletValidation(mRegionObj, enteredAmount ?: 0.0, buttonConfirmRequest) {
            executeStartBidApi(mRegionObj, enteredAmount, buttonConfirmRequest)
        }
    }

    private fun executeStartBidApi(
        mRegionObj: Region,
        enteredAmount: Double?,
        buttonConfirmRequest: TextView
    ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                val destSource = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_SOURCE)
                if (destSource == "SEARCH_RESULT") {
                    val fullAddr = Preferences.get(activity.mContext, Preferences.KEY_SELECTED_DEST_FULL_ADDRESS)
                    params["drop_location_address"] = fullAddr.ifEmpty { safeDropAddress() }
                    
                    val dispName = Preferences.get(activity.mContext, Preferences.KEY_SELECTED_DEST_DISPLAY_NAME)
                    params["short_drop_address"] = dispName.ifEmpty { params["drop_location_address"] ?: "" }
                } else {
                    params["drop_location_address"] = safeDropAddress()
                    if (Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME_SHORT).equals("", ignoreCase = true)) {
                        params["short_drop_address"] = safeDropAddress()
                    } else {
                        params["short_drop_address"] = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME_SHORT) + ""
                    }
                }
                params["ride_distance"] = mRegionObj.rideDistance.toString() + ""
                val sourceSource = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_SOURCE)
                if (sourceSource == "SEARCH_RESULT") {
                    val fullAddr = Preferences.get(activity.mContext, Preferences.KEY_SELECTED_SOURCE_FULL_ADDRESS)
                    params["pickup_location_address"] = fullAddr.ifEmpty { safePickupAddress() }
                    
                    val dispName = Preferences.get(activity.mContext, Preferences.KEY_SELECTED_SOURCE_DISPLAY_NAME)
                    params["short_picup_address"] = dispName.ifEmpty { params["pickup_location_address"] ?: "" }
                } else {
                    params["pickup_location_address"] = safePickupAddress()
                    val shortSrc = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_NAME_SHORT) ?: ""
                    params["short_picup_address"] = if (shortSrc.isEmpty()) safePickupAddress() else shortSrc
                }

                if (activity.appliedPromo != 0) {
                    params["promo_to_apply"] = activity.appliedPromo.toString() + ""
                    params["promo_applied"] = "1"
                } else {
                    params["promo_to_apply"] = "-1"
                    params["promo_applied"] = "0"
                }
                params["ride_time"] = "20"
                params["region_id"] = mRegionObj.regionId.toString() + ""
                params["customer_vat"] = mRegionObj.vehicleTax.toString() + ""
                val roundedFare = if (enteredAmount != null) kotlin.math.round(enteredAmount).toLong().toString() else "0"
                params["fare"] = roundedFare
                params["customer_base_fare"] = mRegionObj.fare.toString() + ""
                params["payment_preference"] = Preferences.get(activity.mContext, Preferences.KEY_PAYMENT_PREFERENCE) + ""
                if (mRegionObj.bidding_structure != null && mRegionObj.bidding_structure != "") {
                    params["bidding_structure"] = mRegionObj.bidding_structure + ""
                }

                if (!putCoordinatePairOrAbort(
                        params,
                        "latitude",
                        "longitude",
                        activity.sourceLatitude,
                        activity.sourceLongitude,
                        Preferences.KEY_SOURCE_LAT,
                        Preferences.KEY_SOURCE_LONG,
                        "callApiStartBid"
                    ) || !putCoordinatePairOrAbort(
                        params,
                        "op_drop_latitude",
                        "op_drop_longitude",
                        activity.destinationLatitude,
                        activity.destinationLongitude,
                        Preferences.KEY_DESTINATION_LAT,
                        Preferences.KEY_DESTINATION_LONG,
                        "callApiStartBid"
                    ) || !putStoredCurrentLocationOrAbort(
                        params,
                        "current_latitude",
                        "current_longitude",
                        "callApiStartBid"
                    )
                ) {
                    buttonConfirmRequest.visibility = View.VISIBLE
                    return
                }

                HomeUtil().putDefaultParams(params)
                
                android.util.Log.d("REALLOC_TIMER", "new_booking_timer_state_reset_apihelper")
                Preferences.save(activity.mContext, Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
                Preferences.save(activity.mContext, Preferences.KEY_REALLOCATION_DURATION_SEC, "0")
                
                try {
                    Preferences.save(activity.mContext, "LAST_START_BID_PARAMS", Gson().toJson(params))
                } catch (e: Exception) {
                    logger.e("Failed to save LAST_START_BID_PARAMS: ${e.message}")
                }
                @Suppress("UNCHECKED_CAST")
                logger.i("FindADriver Params: ${JSONObject(params as Map<Any, Any>)}")

                android.util.Log.d(
                    "START_BID_PARAMS",
                    "drop_location_address=${params["drop_location_address"]}\n" +
                    "short_drop_address=${params["short_drop_address"]}\n" +
                    "destination_source=${Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_SOURCE)}\n" +
                    "op_drop_latitude=${activity.destinationLatitude}\n" +
                    "op_drop_longitude=${activity.destinationLongitude}"
                )

                val resultCall = apiInterface.startBidCallback(params)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val jObj = JSONObject(response.body().toString())
                            if (jObj.getInt("flag") == 200) {
                                val mJSonObj = jObj.getJSONObject("data")
                                val sessionId = mJSonObj.getInt("session_id")
                                val engagementId = mJSonObj.optString("engagement_id", "0")
                                
                                                                
                                val i = Intent(activity.mContext, StartBidActivity::class.java)
                                i.putExtra("isFromFindDriver", true)
                                i.putExtra("sessionId", sessionId)
                                i.putExtra("drop_location_address", safeDropAddress())
                                i.putExtra("ride_distance", mRegionObj.rideDistance.toString() + "")
                                i.putExtra("latitude", activity.sourceLatitude)
                                i.putExtra("op_drop_latitude", activity.destinationLatitude)
                                i.putExtra("pickup_location_address", params["pickup_location_address"])
                                i.putExtra("ride_time", mRegionObj.rideTime.toString() + "")
                                i.putExtra("driver_eta_time", mRegionObj.nearestDriverEta.toString() + "")
                                i.putExtra("op_drop_longitude", activity.destinationLongitude)
                                i.putExtra("longitude", activity.sourceLongitude)
                                i.putExtra("maxFare", (mRegionObj.maxFare?.toDouble() ?: 0.0))
                                i.putExtra("minFare", (mRegionObj.minFare ?: 0.0))
                                i.putExtra("enteredAmount", enteredAmount)
                                i.putExtra("fare_interval", mRegionObj.fareInterval)
                                i.putExtra("mainFare", mRegionObj.fare.toString() + "")
                                i.putExtra("currency", activity.mCurrency)
                                i.putExtra("region_id", mRegionObj.regionId)
                                if (activity.appliedPromo != 0) {
                                    i.putExtra("promo_to_apply", activity.appliedPromo.toString() + "")
                                    i.putExtra("promo_applied", "1")
                                } else {
                                    i.putExtra("promo_to_apply", "-1")
                                    i.putExtra("promo_applied", "0")
                                }

                                if (mRegionObj.bidding_structure != null && mRegionObj.bidding_structure != "") {
                                    i.putExtra("bidding_structure", mRegionObj.bidding_structure)
                                }

                                activity.startActivity(i)
                            } else if (jObj.getInt("flag") == 426) {
                                buttonConfirmRequest.visibility = View.VISIBLE
                                val `in` = Intent()
                                `in`.putExtra("msg", jObj.getString("message") + "")
                                activity.setResult(1001, `in`)
                            } else if (jObj.getInt("flag") == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                jObj.getInt("flag") == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                Utils.logoutUser(activity.mContext, activity)
                            } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                buttonConfirmRequest.visibility = View.VISIBLE
                                if (!activity.isDialodShow()) {
                                    activity.somethingWentWrongDialog()
                                }
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        buttonConfirmRequest.visibility = View.VISIBLE
                        Constants.BASE_URL = Preferences.get(activity.mContext, Preferences.REMOTE_BASE_URL)
                        logger.e("Throwable occurred", t)
                        if (!activity.isDialodShow()) {
                            activity.somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                buttonConfirmRequest.visibility = View.VISIBLE
                logger.e("Exception occurred", e)
                if (!activity.isDialodShow()) {
                    activity.somethingWentWrongDialog()
                }
            }
        }
    }

    fun callApiStartBidHourly(mRegionObj: Region, buttonConfirmRequest: TextView) {
        val fare = mRegionObj.slot_fare?.toDoubleOrNull() ?: 0.0
        handleWalletValidation(mRegionObj, fare, buttonConfirmRequest) {
            executeStartBidHourlyApi(mRegionObj, buttonConfirmRequest)
        }
    }

    private fun executeStartBidHourlyApi(mRegionObj: Region, buttonConfirmRequest: TextView) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface = ApiClient.client.create<ApiInterface>(ApiInterface::class.java)

                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                val destSource = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_SOURCE)
                if (destSource == "SEARCH_RESULT") {
                    val fullAddr = Preferences.get(activity.mContext, Preferences.KEY_SELECTED_DEST_FULL_ADDRESS)
                    params["drop_location_address"] = fullAddr.ifEmpty { safeDropAddress() }
                    
                    val dispName = Preferences.get(activity.mContext, Preferences.KEY_SELECTED_DEST_DISPLAY_NAME)
                    params["short_drop_address"] = dispName.ifEmpty { params["drop_location_address"] ?: "" }
                } else {
                    params["drop_location_address"] = safeDropAddress()
                    if (Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME_SHORT).equals("", ignoreCase = true)) {
                        params["short_drop_address"] = safeDropAddress()
                    } else {
                        params["short_drop_address"] = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME_SHORT) + ""
                    }
                }
                params["ride_distance"] = mRegionObj.rideDistance.toString() + ""
                params["pickup_location_address"] = safePickupAddress()
                params["promo_to_apply"] = "-1"
                params["promo_applied"] = "0"

                params["ride_time"] = "20"
                params["region_id"] = mRegionObj.regionId.toString() + ""
                params["customer_vat"] = mRegionObj.vehicleTax.toString() + ""
                params["customer_base_fare"] = mRegionObj.fare.toString() + ""
                params["payment_preference"] = Preferences.get(activity.mContext, Preferences.KEY_PAYMENT_PREFERENCE) + ""
                if (mRegionObj.bidding_structure != null && mRegionObj.bidding_structure != "") {
                    params["bidding_structure"] = mRegionObj.bidding_structure + ""
                }

                val roundedSlotFare = mRegionObj.slot_fare?.toDoubleOrNull()?.let { kotlin.math.round(it).toLong().toString() } ?: (mRegionObj.slot_fare ?: "0")
                params["fare"] = roundedSlotFare
                params["slot_matched"] = mRegionObj.selected_slot_matched.toString() + ""
                params["slot_hour"] = mRegionObj.slot_hour + ""

                val sourceSource = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_SOURCE)
                if (sourceSource == "SEARCH_RESULT") {
                    val fullAddr = Preferences.get(activity.mContext, Preferences.KEY_SELECTED_SOURCE_FULL_ADDRESS)
                    params["pickup_location_address"] = fullAddr.ifEmpty { safePickupAddress() }
                    
                    val dispName = Preferences.get(activity.mContext, Preferences.KEY_SELECTED_SOURCE_DISPLAY_NAME)
                    params["short_picup_address"] = dispName.ifEmpty { params["pickup_location_address"] ?: "" }
                } else {
                    params["pickup_location_address"] = safePickupAddress()
                    val shortSrc = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_NAME_SHORT) ?: ""
                    params["short_picup_address"] = if (shortSrc.isEmpty()) safePickupAddress() else shortSrc
                }

                if (!putCoordinatePairOrAbort(
                        params,
                        "latitude",
                        "longitude",
                        activity.sourceLatitude,
                        activity.sourceLongitude,
                        Preferences.KEY_SOURCE_LAT,
                        Preferences.KEY_SOURCE_LONG,
                        "callApiStartBidHourly"
                    ) || !putCoordinatePairOrAbort(
                        params,
                        "op_drop_latitude",
                        "op_drop_longitude",
                        activity.destinationLatitude,
                        activity.destinationLongitude,
                        Preferences.KEY_DESTINATION_LAT,
                        Preferences.KEY_DESTINATION_LONG,
                        "callApiStartBidHourly"
                    ) || !putStoredCurrentLocationOrAbort(
                        params,
                        "current_latitude",
                        "current_longitude",
                        "callApiStartBidHourly"
                    )
                ) {
                    buttonConfirmRequest.visibility = View.VISIBLE
                    return
                }

                HomeUtil().putDefaultParams(params)
                
                android.util.Log.d("REALLOC_TIMER", "new_booking_timer_state_reset_apihelper_hourly")
                Preferences.save(activity.mContext, Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
                Preferences.save(activity.mContext, Preferences.KEY_REALLOCATION_DURATION_SEC, "0")
                
                try {
                    Preferences.save(activity.mContext, "LAST_START_BID_PARAMS", Gson().toJson(params))
                } catch (e: Exception) {
                    logger.e("Failed to save LAST_START_BID_PARAMS (Hourly): ${e.message}")
                }
                @Suppress("UNCHECKED_CAST")
                logger.i("FindADriver Params: ${JSONObject(params as Map<Any, Any>)}")

                android.util.Log.d(
                    "START_BID_PARAMS",
                    "drop_location_address=${params["drop_location_address"]}\n" +
                    "short_drop_address=${params["short_drop_address"]}\n" +
                    "destination_source=${Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_SOURCE)}\n" +
                    "op_drop_latitude=${activity.destinationLatitude}\n" +
                    "op_drop_longitude=${activity.destinationLongitude}"
                )

                val resultCall = apiInterface.startBidCallback(params)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val jObj = JSONObject(response.body().toString())
                            if (jObj.getInt("flag") == 200) {
                                val mJSonObj = jObj.getJSONObject("data")
                                val sessionId = mJSonObj.getInt("session_id")
                                val engagementId = mJSonObj.optString("engagement_id", "0")

                                                                
                                val i = Intent(activity.mContext, StartBidActivity::class.java)
                                i.putExtra("isFromFindDriver", true)
                                i.putExtra("sessionId", sessionId)
                                i.putExtra("drop_location_address", safeDropAddress())
                                i.putExtra("ride_distance", mRegionObj.rideDistance.toString() + "")
                                i.putExtra("latitude", activity.sourceLatitude)
                                i.putExtra("op_drop_latitude", activity.destinationLatitude)
                                i.putExtra("pickup_location_address", params["pickup_location_address"])
                                i.putExtra("ride_time", mRegionObj.rideTime.toString() + "")
                                i.putExtra("driver_eta_time", mRegionObj.nearestDriverEta.toString() + "")
                                i.putExtra("op_drop_longitude", activity.destinationLongitude)
                                i.putExtra("longitude", activity.sourceLongitude)
                                i.putExtra("maxFare", (mRegionObj.maxFare?.toDouble() ?: 0.0))
                                i.putExtra("minFare", (mRegionObj.minFare ?: 0.0))
                                i.putExtra("enteredAmount", mRegionObj.slot_fare?.toDouble() ?: 0.0)
                                i.putExtra("slot_matched", mRegionObj.selected_slot_matched)
                                i.putExtra("slot_hour", mRegionObj.slot_hour)

                                i.putExtra("fare_interval", mRegionObj.fareInterval)
                                i.putExtra("mainFare", mRegionObj.fare.toString() + "")
                                i.putExtra("currency", activity.mCurrency)
                                i.putExtra("region_id", mRegionObj.regionId)
                                i.putExtra("promo_to_apply", "-1")
                                i.putExtra("promo_applied", "0")

                                if (mRegionObj.bidding_structure != null && mRegionObj.bidding_structure != "") {
                                    i.putExtra("bidding_structure", mRegionObj.bidding_structure)
                                }

                                activity.startActivity(i)
                            } else if (jObj.getInt("flag") == 426) {
                                buttonConfirmRequest.visibility = View.VISIBLE
                                val `in` = Intent()
                                `in`.putExtra("msg", jObj.getString("message") + "")
                                activity.setResult(1001, `in`)
                            } else if (jObj.getInt("flag") == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                jObj.getInt("flag") == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                Utils.logoutUser(activity.mContext, activity)
                            } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                buttonConfirmRequest.visibility = View.VISIBLE
                                if (!activity.isDialodShow()) {
                                    activity.somethingWentWrongDialog()
                                }
                            }
                        } catch (e: Exception) {
                            logger.e("Exception occurred", e)
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        buttonConfirmRequest.visibility = View.VISIBLE
                        Constants.BASE_URL = Preferences.get(activity.mContext, Preferences.REMOTE_BASE_URL)
                        logger.e("Throwable occurred", t)
                        if (!activity.isDialodShow()) {
                            activity.somethingWentWrongDialog()
                        }
                    }
                })
            } catch (e: Exception) {
                buttonConfirmRequest.visibility = View.VISIBLE
                logger.e("Exception occurred", e)
                if (!activity.isDialodShow()) {
                    activity.somethingWentWrongDialog()
                }
            }
        }
    }

    fun fetchWalletBalance() {
        if (MyApplication.getInstance().isOnline()) {
            val access_token = Preferences.get(
                activity.mContext,
                Preferences.ACCESS_TOKEN
            )
            if (access_token.isBlank()) {
                logger.w("fetchWalletBalance skipped: access token is empty")
                return
            }
            val routeCacheKey = buildCurrentFindDriverRouteKey()
            if (activity.isFromDriver) {
                FindDriverSessionCache.getWallet(routeCacheKey)?.let { cached ->
                    logger.d("Wallet cache HIT routeKey=$routeCacheKey")
                    try {
                        applyWalletJson(cached)
                    } catch (e: Exception) {
                        logger.e("Wallet cache parse failure routeKey=$routeCacheKey", e)
                    }
                    return
                }
                if (!FindDriverSessionCache.markWalletInFlight(routeCacheKey)) {
                    logger.d("Wallet request skipped (already in-flight) routeKey=$routeCacheKey")
                    return
                }
            }
            val apiInterface =
                ApiClient.client.create<ApiInterface>(ApiInterface::class.java)
            val params = HashMap<String, String>()
            params["access_token"] = access_token
            if (!putStoredCurrentLocationOrAbort(params, "latitude", "longitude", "fetchWalletBalance")) {
                if (activity.isFromDriver) {
                    FindDriverSessionCache.clearWalletInFlight(routeCacheKey)
                }
                return
            }
            HomeUtil().putDefaultParams(params)
            val resultCall = apiInterface.fetchWalletBalanceCallback(params)
            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(
                    call: Call<JsonObject?>,
                    response: Response<JsonObject?>
                ) {
                    if (activity.isFromDriver) {
                        FindDriverSessionCache.clearWalletInFlight(routeCacheKey)
                    }
                    try {
                        val body = response.body()
                        if (body != null) {
                            applyWalletJson(body)
                            if (activity.isFromDriver) {
                                val jObj = JSONObject(body.toString())
                                val flag = jObj.optInt("flag", ApiResponseFlags.SUCCESS_FLAG.getOrdinal())
                                if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                                    FindDriverSessionCache.putWallet(routeCacheKey, body)
                                    logger.d("Wallet cache STORE routeKey=$routeCacheKey")
                                }
                            }
                        }
                    } catch (exception: Exception) {
                        logger.e("Exception occurred", exception)
                        if (activity.isFromDriver) {
                            FindDriverSessionCache.getWallet(routeCacheKey)?.let { fallback ->
                                runCatching { applyWalletJson(fallback) }
                            }
                        }
                    }
                }

                override fun onFailure(
                    call: Call<JsonObject?>,
                    t: Throwable
                ) {
                    if (activity.isFromDriver) {
                        FindDriverSessionCache.clearWalletInFlight(routeCacheKey)
                        FindDriverSessionCache.getWallet(routeCacheKey)?.let { fallback ->
                            logger.d("Wallet cache FALLBACK routeKey=$routeCacheKey")
                            runCatching { applyWalletJson(fallback) }
                        }
                    }
                }
            })
        }
    }


    fun ConvertInUtc(dateTime: String): String {
        val inputDateString = dateTime
        // Define input and output date formats
        val inputDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
        val outputDateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH)
        outputDateFormat.timeZone = TimeZone.getTimeZone("UTC") // Set output timezone to UTC

        try {
            // Parse input string to Date
            val date = inputDateFormat.parse(inputDateString)

            // Format date to output format
            val outputDateString = outputDateFormat.format(date)
            return outputDateString
        } catch (e: ParseException) {
            logger.e("Exception occurred", e)
        }
        return ""
    }

    private fun replaceRecyclerWithCompose(
        recyclerView: androidx.recyclerview.widget.RecyclerView,
        adapter: GoogleMapAutocompleteAdapter
    ) {
        try {
            // Skip if Compose handles search UI — avoid removing RecyclerView twice
            if (recyclerView.parent == null) return
            val parent = recyclerView.parent as ViewGroup
            val index = parent.indexOfChild(recyclerView)
            if (index < 0) return
            val layoutParams = recyclerView.layoutParams

            parent.removeView(recyclerView)

            val composeView = ComposeView(activity.mContext).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                setViewTreeLifecycleOwner(activity)
                setViewTreeSavedStateRegistryOwner(activity)
                setContent {
                    adapter.ComposeAdapter()
                }
            }
            parent.addView(composeView, index, layoutParams)
        } catch (e: Exception) {
            logger.w("replaceRecyclerWithCompose skipped: ${e.message}")
        }
    }

    private fun replaceRecyclerWithComposeSelf(
        recyclerView: androidx.recyclerview.widget.RecyclerView,
        adapter: SelfSearchAutocompleteAdapter,
        searchResults: ArrayList<SelfServerSearchModel?>
    ) {
        try {
            // Skip if Compose handles search UI — avoid removing RecyclerView twice
            if (recyclerView.parent == null) return
            val parent = recyclerView.parent as ViewGroup
            val index = parent.indexOfChild(recyclerView)
            if (index < 0) return
            val layoutParams = recyclerView.layoutParams

            parent.removeView(recyclerView)

            val composeView = ComposeView(activity.mContext).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                setViewTreeLifecycleOwner(activity)
                setViewTreeSavedStateRegistryOwner(activity)
                setContent {
                    adapter.SearchAutocompleteListScreen(searchResults)
                }
            }
            parent.addView(composeView, index, layoutParams)
        } catch (e: Exception) {
            logger.w("replaceRecyclerWithComposeSelf skipped: ${e.message}")
        }
    }

    /**
     * Synchronizes the user profile (promos, wallet, etc.) by calling the login_using_access_token API.
     * Reuses the exact logic from SplashScreenActivity to ensure consistency.
     */
    fun syncUserProfile() {
        if (!MyApplication.getInstance().isOnline()) return

        val accessToken = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN) ?: return
        val lat = Preferences.get(activity.mContext, Preferences.KEY_LATITUDE) ?: ""
        val lng = Preferences.get(activity.mContext, Preferences.KEY_LONGITUDE) ?: ""
        val deviceToken = Preferences.get(activity.mContext, Preferences.KEY_DEVICE_TOKEN) ?: ""

        val params = HashMap<String, String>()
        params["access_token"] = accessToken
        params["device_name"] = MyApplication.getInstance().deviceName()
        params["os_version"] = MyApplication.getInstance().osVersion()
        params["country"] = MyApplication.getInstance().country()
        params["latitude"] = lat
        params["longitude"] = lng
        params["login_type"] = "0"
        params["initial_login_after_restart"] = "0" // Not a restart sync
        params["device_token"] = deviceToken

        HomeUtil.addDefaultParams(params)
        logger.d("syncUserProfile: Requesting refresh for user $accessToken")

        val apiInterface = ApiClient.client.create(ApiInterface::class.java)
        val call = apiInterface.loginUsingAccessTokenCallback(params)

        call.enqueue(object : Callback<VerifyOTPResponse?> {
            override fun onResponse(call: Call<VerifyOTPResponse?>, response: Response<VerifyOTPResponse?>) {
                val body = response.body() ?: return
                if (body.flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                    processSyncSuccess(body)
                } else if (body.flag == 401) {
                    activity.logoutUser()
                }
            }

            override fun onFailure(call: Call<VerifyOTPResponse?>, t: Throwable) {
                logger.e("syncUserProfile: API failure", t)
            }
        })
    }

    private fun processSyncSuccess(response: VerifyOTPResponse) {
        activity.lifecycleScope.launch(Dispatchers.Default) {
            val gson = Gson()
            val encryptionUrls = Preferences.get(activity.mContext, Preferences.ENCRYPTION_URLS).orEmpty()
            
            // Decrypt if needed
            if (encryptionUrls.contains("login_using_access_token") || response.data == null) {
                try {
                    val encrypted = response.encryptedData
                    if (!encrypted.isNullOrEmpty()) {
                        val decryptedData = EncryptionUtils.decrypt(encrypted)
                        if (!decryptedData.isNullOrEmpty()) {
                            val datum = gson.fromJson(decryptedData, com.inride.client.domain.models.verifyOTP.Datum::class.java)
                            response.data = datum
                        }
                    }
                } catch (e: Exception) {
                    logger.e("processSyncSuccess: decryption failed", e)
                }
            }

            val data = response.data ?: return@launch

            withContext(Dispatchers.Main) {
                val batch = HashMap<String, Any>()
                
                // 1. Promo Settings
                if (data.promo_code_setting != null) {
                    // PROMO_VISIBILITY: login_promo_setting_received
                    android.util.Log.d("PROMO_VISIBILITY", "login_promo_setting_received: promo_id=${data.promo_code_setting?.promo_id}")

                    val promoToSave = data.promo_code_setting!!.copy(
                        rides_taken = data.promo_code_setting!!.rides_taken ?: 0,
                        max_per_user = data.promo_code_setting!!.max_per_user ?: 0
                    )

                    batch[Preferences.KEY_PROMO_SETTING] = gson.toJson(promoToSave)
                    android.util.Log.d(
                        "PROMO_USAGE_FLOW",
                        "source=login_using_access_token\n" +
                        "promo_code=${promoToSave.promo_code ?: ""}\n" +
                        "rides_taken=${promoToSave.rides_taken}\n" +
                        "max_per_user=${promoToSave.max_per_user}\n" +
                        "saved_to_preferences=true"
                    )
                } else {
                    batch[Preferences.KEY_PROMO_SETTING] = ""
                }
                activity.isPromoApplied = false
                batch[Preferences.KEY_NEW_USER_PROMO_ELIGIBLE] = data.new_user_promo_eligible
                // Chasing promotion tiers (campaign for returning users)
                if (!data.chasingPromotion.isNullOrEmpty()) {
                    batch[Preferences.KEY_CHASING_PROMOTION] = gson.toJson(data.chasingPromotion)
                    android.util.Log.d("CHASING_PROMO", "chasing_promotion_saved: count=${data.chasingPromotion!!.size}")
                } else {
                    batch[Preferences.KEY_CHASING_PROMOTION] = ""
                }
                
                // 2. Wallet & Payment
                batch[Preferences.KEY_IS_WALLET_ENABLE] = data.is_wallet_enabled ?: 0
                batch[Preferences.WALLET_BALANCE] = data.money_in_wallet?.toString() ?: "0.0"
                if (data.is_wallet_enabled == 0) {
                    batch[Preferences.KEY_PAYMENT_PREFERENCE] = "1"
                }
                
                // 3. User info
                batch[Preferences.USER_IMAGE] = data.userImage ?: ""
                batch[Preferences.USER_NAME] = data.userName ?: ""
                batch[Preferences.USER_PHONE] = data.phoneNo ?: ""
                val ratingString = "%.1f".format(java.util.Locale.US, data.rating ?: 0.0)
                batch[Preferences.USER_RATING] = ratingString
                
                // 4. Other flags
                batch[Preferences.IS_NEW_PROMO] = data.is_new_promo ?: 0
                batch[Preferences.KEY_INVITE_MESSAGE] = data.invite_message ?: ""
                
                val inAppPopupData = data.inAppPopupData
                if (inAppPopupData != null) {
                    val newSize = inAppPopupData.popupData?.size ?: 0
                    val rawPrevious = Preferences.get(activity.mContext, Preferences.KEY_INAPP_POPUP_DATA)
                    val previousSize = try {
                        val prevObj = gson.fromJson(rawPrevious, com.inride.client.domain.models.verifyOTP.InAppPopupData::class.java)
                        prevObj?.popupData?.size ?: 0
                    } catch (e: Exception) { 0 }

                    if (newSize > previousSize) {
                        Preferences.save(activity.mContext, "KEY_VIEWED_STORY_COUNT", "0")
                    }
                    batch[Preferences.KEY_INAPP_POPUP_DATA] = gson.toJson(inAppPopupData)
                } else {
                    batch[Preferences.KEY_INAPP_POPUP_DATA] = ""
                }
                
                Preferences.saveBatch(activity.mContext, batch)
                
                // Update timestamps
                Preferences.save(activity.mContext, ApiCacheManager.KEY_LOGIN_DATA_TIMESTAMP, System.currentTimeMillis().toString())

                // Refresh Home UI elements
                com.inride.client.presentation.home.helper.ChasingPromotionManager.refresh(activity.mContext)
                activity.promoHelper.refreshBanners() // Re-evaluates promos
                activity.updatePaymentState()
                activity.sideDrawerHelper.setProfileData() // Updates name/rating/image
                
                logger.d("processSyncSuccess: User profile successfully synchronized after ride")
            }
        }
    }

    companion object {
        fun refreshLoginDataInBackground(context: android.content.Context, source: String) {
            val logger = AppLogger.create<ApiHelper>()
            if (!com.inride.client.core.util.MyApplication.getInstance().isOnline()) return

            val accessToken = Preferences.get(context, Preferences.ACCESS_TOKEN) ?: return
            val lat = Preferences.get(context, Preferences.KEY_LATITUDE) ?: ""
            val lng = Preferences.get(context, Preferences.KEY_LONGITUDE) ?: ""
            val deviceToken = Preferences.get(context, Preferences.KEY_DEVICE_TOKEN) ?: ""

            val params = HashMap<String, String>()
            params["access_token"] = accessToken
            params["device_name"] = com.inride.client.core.util.MyApplication.getInstance().deviceName()
            params["os_version"] = com.inride.client.core.util.MyApplication.getInstance().osVersion()
            params["country"] = com.inride.client.core.util.MyApplication.getInstance().country()
            params["latitude"] = lat
            params["longitude"] = lng
            params["login_type"] = "0"
            params["initial_login_after_restart"] = "0"
            params["device_token"] = deviceToken

            com.inride.client.core.util.HomeUtil.addDefaultParams(params)
            logger.d("refreshLoginDataInBackground: called with source=$source")

            android.util.Log.d(
                "PROMO_REFRESH_FLOW",
                "source=$source\n" +
                "login_using_access_token_called=true\n" +
                "api_completed=false\n" +
                "promo_code=\n" +
                "rides_taken=\n" +
                "max_per_user=\n" +
                "promo_setting_saved=false"
            )

            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            val call = apiInterface.loginUsingAccessTokenCallback(params)

            call.enqueue(object : retrofit2.Callback<VerifyOTPResponse?> {
                override fun onResponse(call: retrofit2.Call<VerifyOTPResponse?>, response: retrofit2.Response<VerifyOTPResponse?>) {
                    val body = response.body() ?: return
                    if (body.flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                        val gson = com.google.gson.Gson()
                        val encryptionUrls = Preferences.get(context, Preferences.ENCRYPTION_URLS).orEmpty()
                        
                        if (encryptionUrls.contains("login_using_access_token") || body.data == null) {
                            try {
                                val encrypted = body.encryptedData
                                if (!encrypted.isNullOrEmpty()) {
                                    val decryptedData = com.inride.client.core.util.EncryptionUtils.decrypt(encrypted)
                                    if (!decryptedData.isNullOrEmpty()) {
                                        val datum = gson.fromJson(decryptedData, com.inride.client.domain.models.verifyOTP.Datum::class.java)
                                        body.data = datum
                                    }
                                }
                            } catch (e: Exception) {
                                logger.e("refreshLoginDataInBackground: decryption failed", e)
                            }
                        }

                        val data = body.data ?: return
                        val batch = HashMap<String, Any>()
                        
                        if (data.promo_code_setting != null) {
                            val promoToSave = data.promo_code_setting!!.copy(
                                rides_taken = data.promo_code_setting!!.rides_taken ?: 0,
                                max_per_user = data.promo_code_setting!!.max_per_user ?: 0
                            )
                            batch[Preferences.KEY_PROMO_SETTING] = gson.toJson(promoToSave)
                            
                            android.util.Log.d(
                                "PROMO_REFRESH_FLOW",
                                "source=$source\n" +
                                "login_using_access_token_called=true\n" +
                                "api_completed=true\n" +
                                "promo_code=${promoToSave.promo_code ?: ""}\n" +
                                "rides_taken=${promoToSave.rides_taken}\n" +
                                "max_per_user=${promoToSave.max_per_user}\n" +
                                "promo_setting_saved=true"
                            )
                        } else {
                            batch[Preferences.KEY_PROMO_SETTING] = ""
                            android.util.Log.d(
                                "PROMO_REFRESH_FLOW",
                                "source=$source\n" +
                                "api_completed=true\n" +
                                "promo_setting_available=false\n" +
                                "promo_setting_cleared=true"
                            )
                        }
                        
                        batch[Preferences.KEY_NEW_USER_PROMO_ELIGIBLE] = data.new_user_promo_eligible ?: 0
                        if (!data.chasingPromotion.isNullOrEmpty()) {
                            batch[Preferences.KEY_CHASING_PROMOTION] = gson.toJson(data.chasingPromotion)
                        } else {
                            batch[Preferences.KEY_CHASING_PROMOTION] = ""
                        }
                        
                        batch[Preferences.KEY_IS_WALLET_ENABLE] = data.is_wallet_enabled ?: 0
                        batch[Preferences.WALLET_BALANCE] = data.money_in_wallet?.toString() ?: "0.0"
                        if (data.is_wallet_enabled == 0) {
                            batch[Preferences.KEY_PAYMENT_PREFERENCE] = "1"
                        }
                        
                        batch[Preferences.USER_IMAGE] = data.userImage ?: ""
                        batch[Preferences.USER_NAME] = data.userName ?: ""
                        batch[Preferences.USER_PHONE] = data.phoneNo ?: ""
                        val ratingString = "%.1f".format(java.util.Locale.US, data.rating ?: 0.0)
                        batch[Preferences.USER_RATING] = ratingString
                        batch[Preferences.IS_NEW_PROMO] = data.is_new_promo ?: 0
                        batch[Preferences.KEY_INVITE_MESSAGE] = data.invite_message ?: ""
                        
                        val inAppPopupData = data.inAppPopupData
                        if (inAppPopupData != null) {
                            val newSize = inAppPopupData.popupData?.size ?: 0
                            val rawPrevious = Preferences.get(context, Preferences.KEY_INAPP_POPUP_DATA)
                            val previousSize = try {
                                val prevObj = gson.fromJson(rawPrevious, com.inride.client.domain.models.verifyOTP.InAppPopupData::class.java)
                                prevObj?.popupData?.size ?: 0
                            } catch (e: Exception) { 0 }
        
                            if (newSize > previousSize) {
                                Preferences.save(context, "KEY_VIEWED_STORY_COUNT", "0")
                            }
                            batch[Preferences.KEY_INAPP_POPUP_DATA] = gson.toJson(inAppPopupData)
                        } else {
                            batch[Preferences.KEY_INAPP_POPUP_DATA] = ""
                        }
                        
                        Preferences.saveBatch(context, batch)
                        Preferences.save(context, ApiCacheManager.KEY_LOGIN_DATA_TIMESTAMP, System.currentTimeMillis().toString())
                        
                        com.inride.client.presentation.home.helper.ChasingPromotionManager.refresh(context)
                    }
                }

                override fun onFailure(call: retrofit2.Call<VerifyOTPResponse?>, t: Throwable) {
                    logger.e("refreshLoginDataInBackground: API failure", t)
                }
            })
        }
    }
}
