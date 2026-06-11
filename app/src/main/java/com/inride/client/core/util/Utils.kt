package com.inride.client.core.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.DisplayMetrics
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.core.app.ActivityCompat
import com.google.android.gms.maps.model.LatLng
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.domain.models.hometab.Datum
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.presentation.picker.Country
import com.inride.client.presentation.picker.CountryPicker
import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.data.remote.response.RecentSearchModel
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.presentation.home.HomeActivity
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

object Utils {
    const val CLIENT_SHARED_SECRET = "gJJi0mlw2iVU5Syu58ImglbNYm0tJKyB"

    @JvmStatic
    fun hideSoftKeyboard(activity: Activity, searchET: View) {
        try {
            val mgr = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            mgr.hideSoftInputFromWindow(searchET.windowToken, 0)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @JvmStatic
    fun isEmailValid(email: CharSequence): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }


    @JvmStatic
    fun showKeyboard(activity: Activity, editText: EditText?) {
        val inputMethodManager =
            activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.showSoftInput(editText, InputMethodManager.SHOW_FORCED)
    }

    @JvmStatic
    fun logoutUser(context: Context, activity: Activity) {
        try {
            MyApplication.getInstance().getSocketManager()?.disconnectSocket()
            MyApplication.getInstance().getSocketRequestManager()?.disconnectSocket()
            Preferences.clearAllPreferences(context)
            activity.runOnUiThread {
                val intent = Intent(context, ChooseLoginActivity::class.java).apply {
                    putExtra("no_anim", "yes")
                    putExtra(ChooseLoginActivity.EXTRA_SKIP_STARTUP_RETRY_DIALOG, true)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                context.startActivity(intent)
                activity.finish()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @JvmStatic
    fun retrieveOTPFromSMS(message: String): String {
        val arr = message.split(" ".toRegex()).toTypedArray()
        for (iarr in arr) {
            val cleaned = iarr.replace(".", "")
            if (cleaned.length >= 3 && checkIfOnlyDigits(cleaned)) {
                return cleaned
            }
        }
        return ""
    }

    @JvmStatic
    fun showSoftKeyboard(activity: Activity, searchET: View?) {
        try {
            val keyboard = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            keyboard.showSoftInput(searchET, 0)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @JvmStatic
    fun hideKeyboard(activity: Activity) {
        val view = activity.currentFocus
        if (view != null) {
            val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    @JvmStatic
    fun checkIfOnlyDigits(strTocheck: String): Boolean {
        val regex = "[0-9+]+"
        return strTocheck.matches(regex.toRegex())
    }

    @JvmStatic
    fun retrievePhoneNumberTenChars(phoneNo: String, countryCode: String): String {
        var result = phoneNo.replace(" ", "")
            .replace("(", "")
            .replace("/", "")
            .replace(")", "")
            .replace("N", "")
            .replace(",", "")
            .replace("*", "")
            .replace(";", "")
            .replace("#", "")
            .replace("-", "")
            .replace(".", "")
            .replace(countryCode, "")
            .replace("+", "")
        return result
    }

    @JvmStatic
    fun validPhoneNumber(phoneNo: String): Boolean {
        return if (phoneNo.length in 7..14 && checkIfOnlyDigits(phoneNo)) {
            isPhoneValid(phoneNo)
        } else {
            false
        }
    }

    @JvmStatic
    fun isPhoneValid(phone: CharSequence): Boolean {
        return android.util.Patterns.PHONE.matcher(phone).matches()
    }

    @JvmStatic
    fun getCountry(context: Context): Country? {
        return CountryPicker.getCountryFromSIM(context)
    }

    @JvmStatic
    fun getCountryLocale(context: Context): Country? {
        return CountryPicker.getCountryLocale(context)
    }

    @JvmStatic
    fun shorAddres(address: String): String {
        if (address.isEmpty()) return ""
        return try {
            val delimiter = if (address.contains(",")) "," else if (address.contains("،")) "،" else null
            if (delimiter != null) {
                val parts = address.split(delimiter.toRegex()).toTypedArray()
                if (parts.size >= 2) {
                    "${parts[0]}, ${parts[1]}"
                } else {
                    address
                }
            } else {
                address
            }
        } catch (e: Exception) {
            address
        }
    }

    @JvmStatic
    fun isDeviceRooted(): Boolean {
        return checkRootMethod1() || checkRootMethod2() || checkRootMethod3()
    }

    private fun checkRootMethod1(): Boolean {
        val buildTags = android.os.Build.TAGS
        return buildTags != null && buildTags.contains("test-keys")
    }

    private fun checkRootMethod2(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk", "/sbin/su", "/system/bin/su", "/system/xbin/su",
            "/data/local/xbin/su", "/data/local/bin/su", "/system/sd/xbin/su",
            "/system/bin/failsafe/su", "/data/local/su"
        )
        for (path in paths) {
            if (File(path).exists()) return true
        }
        return false
    }

    private fun checkRootMethod3(): Boolean {
        var process: Process? = null
        return try {
            process = Runtime.getRuntime().exec(arrayOf("/system/xbin/which", "su"))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            reader.readLine() != null
        } catch (t: Throwable) {
            false
        } finally {
            process?.destroy()
        }
    }

    @JvmStatic
    fun setRecentList(context: Context, list: Prediction) {
        val recentSearchJson = Preferences.get(context, Preferences.KEY_RECENT_SEARCH)
        val gson = GsonBuilder().create()
        val mRecentArray: ArrayList<RecentSearchModel>
        
        if (recentSearchJson.isNullOrEmpty()) {
            mRecentArray = ArrayList()
        } else {
            mRecentArray = gson.fromJson(recentSearchJson, object : TypeToken<List<RecentSearchModel>>() {}.type) ?: ArrayList()
        }

        val isAlreadyAdded = mRecentArray.any { it.latitude == list.lat }

        if (!isAlreadyAdded) {
            if (mRecentArray.size >= 10) {
                mRecentArray.removeAt(0)
            }
            val mRecentSearchModel = RecentSearchModel().apply {
                latitude = list.lat
                name = list.description?.let {
                    if (it.contains(",")) it.split(",")[0] else it
                }
                longitude = list.lng
                placeId = list.placeId
                address = list.description
                type = "recent"
            }
            mRecentArray.add(mRecentSearchModel)
            Preferences.save(context, Preferences.KEY_RECENT_SEARCH, gson.toJson(mRecentArray))
        }
    }

    @JvmStatic
    fun setRecentListFromSelfServer(context: Context, list: SelfServerSearchModel) {
        val recentSearchJson = Preferences.get(context, Preferences.KEY_RECENT_SEARCH)
        val gson = GsonBuilder().create()
        val mRecentArray: ArrayList<RecentSearchModel>

        if (recentSearchJson.isNullOrEmpty()) {
            mRecentArray = ArrayList()
        } else {
            mRecentArray = gson.fromJson(recentSearchJson, object : TypeToken<List<RecentSearchModel>>() {}.type) ?: ArrayList()
        }

        val isAlreadyAdded = mRecentArray.any { it.latitude?.toString() == list.lat }

        if (!isAlreadyAdded) {
            if (mRecentArray.size >= 10) {
                mRecentArray.removeAt(0)
            }
            val mRecentSearchModel = RecentSearchModel().apply {
                latitude = list.lat?.toDoubleOrNull() ?: 0.0
                name = list.address_name?.let {
                    if (it.contains(",")) it.split(",")[0] else it
                }
                longitude = list.lon?.toDoubleOrNull() ?: 0.0
                placeId = ""
                address = list.address_name
                type = "recent"
            }
            mRecentArray.add(mRecentSearchModel)
            Preferences.save(context, Preferences.KEY_RECENT_SEARCH, gson.toJson(mRecentArray))
        }
    }

    /**
     * Adds a search result to the local recent searches list (limit 10).
     * If already exists, moves it to the end (most recent).
     */
    @JvmStatic
    fun addRecentSearch(context: Context, name: String, address: String, lat: Double, lng: Double) {
        if (lat == 0.0 || lng == 0.0 || name.isEmpty()) return
        
        val recentSearchJson = Preferences.get(context, Preferences.KEY_RECENT_SEARCH)
        val gson = GsonBuilder().create()
        val mRecentArray: ArrayList<RecentSearchModel>
        
        if (recentSearchJson.isNullOrEmpty()) {
            mRecentArray = ArrayList()
        } else {
            mRecentArray = gson.fromJson(recentSearchJson, object : TypeToken<List<RecentSearchModel>>() {}.type) ?: ArrayList()
        }

        // Check for duplicates by coordinates or name
        val existingIndex = mRecentArray.indexOfFirst { 
            (Math.abs(it.latitude - lat) < 0.0001 && Math.abs(it.longitude - lng) < 0.0001) || it.name == name
        }

        if (existingIndex != -1) {
            // Already exists - move to top (most recent)
            val existing = mRecentArray.removeAt(existingIndex)
            mRecentArray.add(0, existing)
        } else {
            // New record - limit to 10
            if (mRecentArray.size >= 10) {
                mRecentArray.removeAt(mRecentArray.size - 1)
            }
            val mRecentSearchModel = RecentSearchModel().apply {
                this.latitude = lat
                this.longitude = lng
                this.name = if (name.contains(",")) name.split(",")[0] else name
                this.address = address
                this.type = "recent"
            }
            mRecentArray.add(0, mRecentSearchModel)
        }
        Preferences.save(context, Preferences.KEY_RECENT_SEARCH, gson.toJson(mRecentArray))
    }


    @JvmStatic
    fun setSavedAddressOnLocalHomeTab(context: Context, list: com.inride.client.domain.models.hometab.List, typee: String) {
        val homeTabListJson = Preferences.get(context, Preferences.KEY_HOME_TAB_LIST)
        if (!homeTabListJson.isNullOrEmpty()) {
            val gson = GsonBuilder().create()
            val mHomeTabList: ArrayList<Datum> = gson.fromJson(homeTabListJson, object : TypeToken<List<Datum>>() {}.type) ?: return
            
            var isAlreadyAdded = false
            for (datum in mHomeTabList) {
                if (datum.typeName.equals(typee, ignoreCase = true)) {
                    datum.list?.let { datumList ->
                        for (item in datumList) {
                            if (item.latitude == list.latitude) {
                                isAlreadyAdded = true
                                break
                            }
                        }
                    }
                }
            }

            if (!isAlreadyAdded) {
                var isSavedAvailable = false
                var mHomeTabInside: MutableList<com.inride.client.domain.models.hometab.List>? = null
                
                for (datum in mHomeTabList) {
                    if (datum.typeName.equals(typee, ignoreCase = true)) {
                        isSavedAvailable = true
                        mHomeTabInside = datum.list as? MutableList<com.inride.client.domain.models.hometab.List>
                        break
                    }
                }

                if (isSavedAvailable && mHomeTabInside != null) {
                    val isCurrentLocationAdded = mHomeTabInside.any { it.addressName == "Current Location" }

                    if (!isCurrentLocationAdded) {
                        mHomeTabInside.add(0, com.inride.client.domain.models.hometab.List().apply {
                            addressName = context.getString(com.inride.client.R.string.current_location)
                            addressDes = context.getString(com.inride.client.R.string.set_your_current_location)
                        })
                        mHomeTabInside.add(1, com.inride.client.domain.models.hometab.List().apply {
                            addressName = context.getString(com.inride.client.R.string.set_on_map)
                            addressDes = context.getString(com.inride.client.R.string.set_location_on_map)
                        })
                    }
                    mHomeTabInside.add(0, list)
                } else {
                    val newInside = mutableListOf<com.inride.client.domain.models.hometab.List>().apply {
                        add(com.inride.client.domain.models.hometab.List().apply {
                            addressName = context.getString(com.inride.client.R.string.current_location)
                            addressDes = context.getString(com.inride.client.R.string.set_your_current_location)
                        })
                        add(com.inride.client.domain.models.hometab.List().apply {
                            addressName = context.getString(com.inride.client.R.string.set_on_map)
                            addressDes = context.getString(com.inride.client.R.string.set_location_on_map)
                        })
                        add(list)
                    }
                    val homeTabMasterList = Datum().apply {
                        typeId = -1
                        typeName = typee
                        this.list = newInside
                    }
                    if (typee == "Recent") {
                        mHomeTabList.add(1, homeTabMasterList)
                    } else {
                        mHomeTabList.add(0, homeTabMasterList)
                    }
                }
                Preferences.save(context, Preferences.KEY_HOME_TAB_LIST, gson.toJson(mHomeTabList))
            }
        }
    }

    @JvmStatic
    fun deleteSavedAddres(context: Context, addressID: Int, typee: String) {
        val homeTabListJson = Preferences.get(context, Preferences.KEY_HOME_TAB_LIST)
        if (!homeTabListJson.isNullOrEmpty()) {
            val gson = GsonBuilder().create()
            val mHomeTabList: ArrayList<Datum> = gson.fromJson(homeTabListJson, object : TypeToken<List<Datum>>() {}.type) ?: return
            
            for (i in mHomeTabList.indices.reversed()) {
                val datum = mHomeTabList[i]
                if (datum.typeName.equals(typee, ignoreCase = true)) {
                    datum.list?.toMutableList()?.let { mutableList ->
                        for (j in mutableList.indices.reversed()) {
                            if (mutableList[j].addressID == addressID) {
                                mutableList.removeAt(j)
                                datum.list = mutableList
                                if (mutableList.size == 2) {
                                    mHomeTabList.removeAt(i)
                                }
                                break
                            }
                        }
                    }
                }
            }
            Preferences.save(context, Preferences.KEY_HOME_TAB_LIST, gson.toJson(mHomeTabList))
        }
    }

    @JvmStatic
    fun getSavedAddres(context: Context): List<com.inride.client.domain.models.hometab.List> {
        val mSavedLocationList = ArrayList<com.inride.client.domain.models.hometab.List>()
        val homeTabListJson = Preferences.get(context, Preferences.KEY_HOME_TAB_LIST)
        if (!homeTabListJson.isNullOrEmpty()) {
            val gson = GsonBuilder().create()
            val mHomeTabList: ArrayList<Datum> = gson.fromJson(homeTabListJson, object : TypeToken<List<Datum>>() {}.type) ?: return mSavedLocationList
            val excludedNames = setOf(
                context.getString(com.inride.client.R.string.current_location).lowercase(),
                context.getString(com.inride.client.R.string.set_on_map).lowercase(),
                "current location",
                "set on map"
            )
            for (datum in mHomeTabList) {
                if (datum.typeName.equals("Saved", ignoreCase = true)) {
                    datum.list?.let { listItems ->
                        for (item in listItems) {
                            val name = item.addressName?.trim().orEmpty()
                            if (name.lowercase() !in excludedNames) {
                                mSavedLocationList.add(item)
                            }
                        }
                    }
                }
            }
        }
        return mSavedLocationList
    }

    @JvmStatic
    fun getLatLngListFromOSM(result: String): List<LatLng> {
        return try {
            val json = JSONObject(result)
            val routeArray = json.getJSONArray("routes")
            val routes = routeArray.getJSONObject(0)
            val legs = routes.getJSONArray("legs")
            val legs0 = legs.getJSONObject(0)
            val steps = legs0.getJSONArray("steps")
            val list = ArrayList<LatLng>()
            if (steps != null && steps.length() > 0) {
                for (i in 0 until steps.length()) {
                    val insideStep = steps.getJSONObject(i)
                    val maneuver = insideStep.getJSONObject("maneuver")
                    val mLocationArray = maneuver.getJSONArray("location")
                    list.add(LatLng(mLocationArray.getDouble(1), mLocationArray.getDouble(0)))

                    val intersect = insideStep.optJSONArray("intersections")
                    if (intersect != null && intersect.length() > 0) {
                        for (j in 0 until intersect.length()) {
                            val insideIntersect = intersect.getJSONObject(j)
                            val mInsideLocationArray = insideIntersect.getJSONArray("location")
                            list.add(LatLng(mInsideLocationArray.getDouble(1), mInsideLocationArray.getDouble(0)))
                        }
                    }
                }
            }
            list
        } catch (e: Exception) {
            e.printStackTrace()
            ArrayList()
        }
    }

    @JvmStatic
    fun decodePoly(encoded: String): List<LatLng> {
        val poly = ArrayList<LatLng>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].toInt() - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlat = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lat += dlat

            shift = 0
            result = 0
            do {
                b = encoded[index++].toInt() - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlng = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lng += dlng

            val p = LatLng(lat.toDouble() / 1E5, lng.toDouble() / 1E5)
            poly.add(p)
        }
        return poly
    }

    @JvmStatic
    fun extractLatLngFromSelfServer(jsonData: String): List<LatLng> {
        return try {
            val latLngList = ArrayList<LatLng>()
            val jsonObject = JSONObject(jsonData)
            val coordinatesArray = jsonObject.getJSONArray("features")
                .getJSONObject(0)
                .getJSONObject("geometry")
                .getJSONArray("coordinates")

            for (i in 0 until coordinatesArray.length()) {
                val coordinate = coordinatesArray.getJSONArray(i)
                latLngList.add(LatLng(coordinate.getDouble(1), coordinate.getDouble(0)))
            }
            latLngList
        } catch (e: Exception) {
            e.printStackTrace()
            ArrayList()
        }
    }

    @JvmStatic
    fun makeURLForSelf(url: String, sourcelat: Double, sourcelog: Double, destlat: Double, destlog: Double): String {
        val resolvedUrl = com.inride.client.core.network.retrofit.Constants.resolveBaseUrl(url)
        val separator = if (resolvedUrl.contains("?")) "&" else "?"
        return "${resolvedUrl}${separator}start=$sourcelog,$sourcelat&end=$destlog,$destlat"
    }

    @JvmStatic
    fun makeURL(google_key: String, sourcelat: Double, sourcelog: Double, destlat: Double, destlog: Double): String {
        return "//maps.googleapis.com/maps/api/directions/json?origin=$sourcelat,$sourcelog&destination=$destlat,$destlog&sensor=true&mode=driving&alternatives=true&key=$google_key"
    }

    @JvmStatic
    fun dpToPx(context: Context, dp: Int): Int {
        val displayMetrics = context.resources.displayMetrics
        return Math.round(dp * (displayMetrics.xdpi / DisplayMetrics.DENSITY_DEFAULT))
    }

    @JvmStatic
    fun hasPermissions(context: Context, vararg permissions: String): Boolean {
        for (permission in permissions) {
            if (ActivityCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }
        return true
    }

    @JvmStatic
    fun parseDateToyyyMMdd(time: String): String? {
        val inputPattern = "yyyy-MM-dd hh:mm:ss a"
        val outputPattern = "yyyy-MM-dd HH:mm:ss"
        val locale = Locale.ENGLISH

        val inputFormat = SimpleDateFormat(inputPattern, locale)
        val outputFormat = SimpleDateFormat(outputPattern, locale)

        return try {
            val date = inputFormat.parse(time)
            outputFormat.format(date)
        } catch (e: ParseException) {
            e.printStackTrace()
            null
        }
    }

    @JvmStatic
    fun getCurrentTime(): String {
        val date = Date(System.currentTimeMillis())
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
        return formatter.format(date)
    }

    @JvmStatic
    fun getTimeDifferenceInMillis(time1: String?, time2: String?): Long {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
        return try {
            if (time1 != null && time2 != null) {
                val date1 = sdf.parse(time1)
                val date2 = sdf.parse(time2)
                date2.time - date1.time
            } else {
                0
            }
        } catch (e: ParseException) {
            0
        }
    }


//    @JvmStatic
//    fun hideKeyboard(activity: Activity) {
//        val view = activity.currentFocus
//        if (view != null) {
//            val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
//            imm.hideSoftInputFromWindow(view.windowToken, 0)
//        }
//    }

    @JvmStatic
    fun vibration(context: Context) {
        val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            v.vibrate(200)
        }
    }

    @JvmStatic
    fun openCallIntent(activity: Activity, phoneNumber: String) {
        val callIntent = Intent(Intent.ACTION_VIEW)
        callIntent.data = Uri.parse("tel:$phoneNumber")
        activity.startActivity(callIntent)
    }

//    @JvmStatic
//    fun hideSoftKeyboard(activity: Activity, searchET: View) {
//        try {
//            val mgr = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
//            mgr.hideSoftInputFromWindow(searchET.windowToken, 0)
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }

    @JvmStatic
    fun distanceFrom_in_Km(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Float {
        if (lat1 == 0.0 || lng1 == 0.0 || lat2 == 0.0 || lng2 == 0.0) {
            return 0f
        }

        val earthRadius = 6371000.0 // meters
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLng / 2) * Math.sin(dLng / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return (earthRadius * c).toFloat()
    }

    @JvmStatic
    fun getBearing(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val deltaLambda = Math.toRadians(lon2 - lon1)
        val y = Math.sin(deltaLambda) * Math.cos(phi2)
        val x = Math.cos(phi1) * Math.sin(phi2) - Math.sin(phi1) * Math.cos(phi2) * Math.cos(deltaLambda)
        val theta = Math.atan2(y, x)
        return (Math.toDegrees(theta) + 360) % 360
    }

    @JvmStatic

    fun saveAddress(context: Context, params: HashMap<String, String>, onPlaceUpdated: (() -> Unit)? = null) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = com.inride.client.core.network.retrofit.ApiClient.client.create( ApiInterface::class.java)
            val resultCall = apiInterface.addSavedLocationCallback(params)
            resultCall.enqueue(object : retrofit2.Callback<com.google.gson.JsonObject> {
                override fun onResponse(call: retrofit2.Call<com.google.gson.JsonObject>, response: retrofit2.Response<com.google.gson.JsonObject>) {
                    try {
                        if (response.code() == 200) {
                            val addressType = params["type"] ?: "RECENT"

                            if (addressType.equals("SAVED", ignoreCase = true)) {
                                // Only update the saved-address cache for SAVED type.
                                // RECENT addresses must NOT appear in "Favourite locations".
                                val mList = com.inride.client.domain.models.hometab.List().apply {
                                    isFavorite = true
                                    latitude = params["latitude"]?.toDouble() ?: 0.0
                                    longitude = params["longitude"]?.toDouble() ?: 0.0
                                    addressName = params["address"]
                                    addressDes = params["instructions"]
                                    addressID = response.body()?.getAsJsonObject("data")?.get("insertedId")?.asInt ?: 0
                                }
                                setSavedAddressOnLocalHomeTab(context, mList, "Saved")

                                val savedJson = Preferences.get(context, "KEY_API_SAVED_ADDRESSES")
                                val gson = GsonBuilder().create()
                                val listType = object : TypeToken<List<com.inride.client.domain.models.fetchaddress.SavedAddress>>() {}.type
                                val apiList: MutableList<com.inride.client.domain.models.fetchaddress.SavedAddress> = if (savedJson.isNotEmpty()) {
                                    try {
                                        gson.fromJson(savedJson, listType) ?: mutableListOf()
                                    } catch (_: Exception) { mutableListOf() }
                                } else {
                                    mutableListOf()
                                }

                                val newItem = com.inride.client.domain.models.fetchaddress.SavedAddress().apply {
                                    id = mList.addressID
                                    instr = mList.addressDes
                                    addr = mList.addressName
                                    lat = mList.latitude
                                    lng = mList.longitude
                                }
                                apiList.add(0, newItem)
                                Preferences.save(context, "KEY_API_SAVED_ADDRESSES", gson.toJson(apiList))

                                (context as? HomeActivity)?.updateTabAddress()
                            }

                            onPlaceUpdated?.invoke()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                override fun onFailure(call: retrofit2.Call<com.google.gson.JsonObject>, t: Throwable) {
                    t.printStackTrace()
                   // Toast.makeText(context, context.getString(com.inride.client.R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @JvmStatic
    fun getLocalizedTime(context: Context, time: String): String {
        if (time.isEmpty()) return "0${context.getString(com.inride.client.R.string.min)}"
        val numberRegex = """([0-9.,]+)""".toRegex()
        val matchResult = numberRegex.find(time)
        return if (matchResult != null) {
            val number = matchResult.value
            "$number${context.getString(com.inride.client.R.string.min)}"
        } else {
            time
        }
    }

    @JvmStatic
    fun getLocalizedDistance(context: Context, distance: String): String {
        if (distance.isEmpty()) return "0.0 ${context.getString(com.inride.client.R.string.km)}"
        val numberRegex = """([0-9.,]+)""".toRegex()
        val matchResult = numberRegex.find(distance)
        return if (matchResult != null) {
            val number = matchResult.value
            "$number ${context.getString(com.inride.client.R.string.km)}"
        } else {
            distance
        }
    }

    fun String.toCapitalized(): String {
        return replaceFirstChar {
            if (it.isLowerCase()) {
                it.titlecase()
            } else {
                it.toString()
            }
        }
    }
}
