package com.inride.client.presentation.ridecancel

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.SettleUserDebt
import com.inride.client.R
import com.inride.client.core.util.ASSL
import com.inride.client.core.util.MyApplication
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RideCancellationActivity : BaseActivity() {

    private val TAG = RideCancellationActivity::class.java.simpleName

    private var relative: RelativeLayout? = null
    private var isROR = false

    private lateinit var listViewCancelOptions: NonScrollListView
    private lateinit var cancelOptionsListAdapter: CancelOptionsListAdapter

    private var otherChecked = false

    private lateinit var buttonCancelRide: TextView
    private lateinit var buttonnotclock: TextView

    private lateinit var scrollView: ScrollView
    private lateinit var linearLayoutMain: RelativeLayout

    private lateinit var apiInterface: ApiInterface
    private val mContext: Context = this
    private lateinit var pdLoading: ProgressBar
    private val options = ArrayList<CancelOption>()
    private lateinit var tvToolbarTitle: TextView
    private lateinit var rrBackView: RelativeLayout
    private var mReciever: BroadcastReceiver? = null

    fun broadcastIntent() {
        @Suppress("DEPRECATION")
        registerReceiver(mReciever, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cancel_ride)

        mReciever = MyReceiver(this)
        broadcastIntent()

        tvToolbarTitle = findViewById(R.id.tvToolbarTitle)
        buttonnotclock = findViewById(R.id.button_show)
        tvToolbarTitle.text = getString(R.string.oh_no_what_went_wrong)
        rrBackView = findViewById(R.id.rr_backView)
        rrBackView.setOnClickListener {
            performBackPressed()
        }

        isROR = intent.getBooleanExtra("isROR", false)

        relative = findViewById(R.id.relative)
        listViewCancelOptions = findViewById(R.id.listViewCancelOptions)
        cancelOptionsListAdapter = CancelOptionsListAdapter(this)
        listViewCancelOptions.adapter = cancelOptionsListAdapter
        pdLoading = findViewById(R.id.pdLoading)

        buttonCancelRide = findViewById(R.id.buttonCancelRide)
        scrollView = findViewById(R.id.scrollView)
        linearLayoutMain = findViewById(R.id.linearLayoutMain)

        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)

        try {
            val cancelationReasonJson = Preferences.get(mContext, Preferences.CANCELATION_REASON)
            if (!cancelationReasonJson.isNullOrEmpty()) {
                val jObj = JSONObject(cancelationReasonJson)
                val jsonArray = jObj.optJSONArray("reasons")
                if (jsonArray != null && jsonArray.length() > 0) {
                    for (i in 0 until jsonArray.length()) {
                        options.add(CancelOption(jsonArray.get(i).toString()))
                    }
                }
            }
        } catch (e: Exception) {
            options.add(CancelOption("Driver is late"))
            options.add(CancelOption("Driver denied duty"))
            options.add(CancelOption("Changed my mind"))
            options.add(CancelOption("Booked another auto"))
            e.printStackTrace()
        }

        if (options.isEmpty()) {
            options.add(CancelOption("Driver is late"))
            options.add(CancelOption("Driver denied duty"))
            options.add(CancelOption("Changed my mind"))
            options.add(CancelOption("Booked another auto"))
        }

        buttonCancelRide.setOnClickListener {
            val selectedOption = options.find { it.checked }
            if (selectedOption == null) {
                Toast.makeText(this, getString(R.string.please_select_one_reason), Toast.LENGTH_SHORT).show()
            } else {
                cancelRideAPI(this, selectedOption.name ?: "", "")
            }
        }

        setCancellationOptions()
    }

    private fun setCancellationOptions() {
        try {
            if (options.isNotEmpty()) {
                for (option in options) {
                    option.checked = false
                }
                otherChecked = false
                updateCheckBoxes()
            } else {
                performBackPressed()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            performBackPressed()
        }
    }

    fun performBackPressed() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }

    override fun onBackPressed() {
        performBackPressed()
        @Suppress("DEPRECATION")
        super.onBackPressed()
    }

    override fun onDestroy() {
        super.onDestroy()
        ASSL.closeActivity(relative)
        try {
            if (mReciever != null) unregisterReceiver(mReciever)
        } catch (_: Exception) {
        }
        System.gc()
    }

    private class ViewHolderCancelOption {
        var textViewCancelOption: TextView? = null
        var imageViewCancelOptionCheck: ImageView? = null
        var relative: LinearLayout? = null
        var id: Int = 0
    }

    private inner class CancelOptionsListAdapter(private val context: Context) : BaseAdapter() {
        private val mInflater: LayoutInflater = LayoutInflater.from(context)

        override fun getCount(): Int = options.size

        override fun getItem(position: Int): Any = position

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            var view = convertView
            val holder: ViewHolderCancelOption
            if (view == null) {
                view = mInflater.inflate(R.layout.list_item_cancel_option, parent, false)
                holder = ViewHolderCancelOption()
                holder.textViewCancelOption = view.findViewById(R.id.textViewCancelOption)
                holder.imageViewCancelOptionCheck = view.findViewById(R.id.imageViewCancelOptionCheck)
                holder.relative = view.findViewById(R.id.relative)
                view.tag = holder
            } else {
                holder = view.tag as ViewHolderCancelOption
            }

            holder.id = position
            val option = options[position]

            holder.textViewCancelOption?.text = option.name

            if (option.checked) {
                holder.relative?.setBackgroundColor(Color.WHITE)
                holder.imageViewCancelOptionCheck?.setImageResource(R.drawable.ic_selected_radio)
            } else {
                holder.relative?.setBackgroundColor(Color.TRANSPARENT)
                holder.imageViewCancelOptionCheck?.setImageResource(R.drawable.ic_radio_button)
            }

            holder.relative?.setOnClickListener {
                buttonnotclock.visibility = View.GONE
                buttonCancelRide.visibility = View.VISIBLE
                
                for (i in options.indices) {
                    options[i].checked = (i == position)
                }
                otherChecked = false
                updateCheckBoxes()
            }

            return view!!
        }
    }

    private fun updateCheckBoxes() {
        cancelOptionsListAdapter.notifyDataSetChanged()
    }

    private fun cancelRideAPI(activity: Activity, reasons: String, addtionalReason: String) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
                buttonCancelRide.text = ""
                pdLoading.visibility = View.VISIBLE
                
                val params = HashMap<String, String>()
                params["access_token"] = accessToken ?: ""
                params["reasons"] = reasons
                params["addn_reason"] = addtionalReason

                val lastEngagementData = Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA)
                if (!lastEngagementData.isNullOrEmpty()) {
                    val gson = GsonBuilder().create()
                    val lastEngagementInfo: LastEngagementInfo = gson.fromJson(
                        lastEngagementData,
                        object : TypeToken<LastEngagementInfo>() {}.type
                    )

                    params["op_drop_latitude"] = lastEngagementInfo.opDropLatitude.toString()
                    params["op_drop_longitude"] = lastEngagementInfo.opDropLongitude.toString()
                }

                val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
                val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
                params["latitude"] = lat
                params["longitude"] = lng
                if (isROR) {
                    params["is_ror"] = "1"
                }
                HomeUtil().putDefaultParams(params)
                Log.i("OTPparams", JSONObject(params as Map<*, *>).toString())
                
                apiInterface.cancelRideByCustomer(params).enqueue(object : Callback<SettleUserDebt> {
                    override fun onResponse(call: Call<SettleUserDebt>, response: Response<SettleUserDebt>) {
                        val body = response.body() ?: return
                        val successResponse = Gson().toJson(body)
                        Log.i("OTPparams", successResponse)
                        
                        try {
                            val flag = body.flag
                            if (ApiResponseFlags.ACTION_FAILED.getOrdinal() == flag) {
                                pdLoading.visibility = View.GONE
                                Toast.makeText(activity, body.error ?: "Action Failed", Toast.LENGTH_SHORT).show()
                            } else if (ApiResponseFlags.RIDE_CANCELLED_BY_CUSTOMER.getOrdinal() == flag) {
                                val intent = Intent(mContext, HomeActivityNew::class.java).apply {
                                    putExtra("RideCancel", "Yes")
                                }
                                startActivity(intent)
                                finishAffinity()
                                pdLoading.visibility = View.GONE
                            } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                buttonCancelRide.text = getString(R.string.cancel_ride)
                                pdLoading.visibility = View.GONE
                                com.inride.client.core.util.Utils.logoutUser(mContext, this@RideCancellationActivity)
                            } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                buttonCancelRide.text = getString(R.string.cancel_ride)
                                somethingWentWrongDialog()
                                pdLoading.visibility = View.GONE
                            } else {
                                val intent = Intent(mContext, HomeActivityNew::class.java).apply {
                                    putExtra("RideCancel", "Yes")
                                }
                                startActivity(intent)
                                finishAffinity()
                                pdLoading.visibility = View.GONE
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            pdLoading.visibility = View.GONE
                        }
                    }

                    override fun onFailure(call: Call<SettleUserDebt>, t: Throwable) {
                        pdLoading.visibility = View.GONE
                        buttonCancelRide.text = getString(R.string.cancel_ride)
                        somethingWentWrongDialog()
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
                buttonCancelRide.text = getString(R.string.cancel_ride)
                Toast.makeText(mContext, "Exception", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
