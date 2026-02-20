package com.inride.client.presentation.savedlocation

import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.facebook.shimmer.Shimmer
import com.inride.client.HomeUtil
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.activity.BaseActivity
import com.inride.client.adapters.SavedLocationListAdapter
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityLocationListBinding
import com.inride.client.Models.fetchaddress.SavedAddress
import com.inride.client.receiver.MyReceiver
import com.inride.client.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SavedLocationActivityNew : BaseActivity() {

    private lateinit var binding: ActivityLocationListBinding
    private val viewModel: SavedLocationViewModel by viewModels()
    private var mReceiver: BroadcastReceiver? = null

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLocationListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mReceiver = MyReceiver(this)
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        setupToolbar()
        setupRecyclerView()
        setupShimmer()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        fetchAddress()
    }

    // ─────────────────────────────────────────────────────────────
    // UI SETUP
    // ─────────────────────────────────────────────────────────────

    private fun setupToolbar() {
        binding.toolBar.tvToolbarTitle.text = getString(R.string.add_location)
        binding.toolBar.rrBackView.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        binding.recyclerSavedPlace.layoutManager = LinearLayoutManager(this)
    }

    private fun setupShimmer() {
        binding.shimmerViewContainer.setShimmer(
            Shimmer.AlphaHighlightBuilder().setDuration(2000L).build()
        )
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.addressState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    // Shimmer already visible from layout default
                }
                is BaseResult.Success -> {
                    stopShimmer()
                    handleFetchAddressResponse(result.data)
                }
                is BaseResult.Error -> {
                    stopShimmer()
                    somethingWentWrongDialog()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // FETCH ADDRESS (mirrors old callFetchAddress)
    // ─────────────────────────────────────────────────────────────

    private fun fetchAddress() {
        if (!MyApplication.getInstance().isOnline) return

        val params = HashMap<String, String>().apply {
            val lat = Preferences.get(this@SavedLocationActivityNew, Preferences.KEY_LATITUDE)
            val lng = Preferences.get(this@SavedLocationActivityNew, Preferences.KEY_LONGITUDE)
            if (lat.isNotEmpty()) {
                put("latitude", lat)
                put("longitude", lng)
            }
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("access_token", Preferences.get(this@SavedLocationActivityNew, Preferences.ACCESS_TOKEN))
            HomeUtil().putDefaultParams(this)
        }
        viewModel.fetchUserAddress(params)
    }

    private fun handleFetchAddressResponse(data: com.inride.client.Models.fetchaddress.FetchAddress?) {
        try {
            if (data == null) return

            when {
                data.flag == 200 -> {
                    Handler(Looper.getMainLooper()).postDelayed({
                        val savedAddresses = data.data?.savedAddress
                        if (!savedAddresses.isNullOrEmpty()) {
                            binding.recyclerSavedPlace.visibility = View.VISIBLE
                            val adapter = SavedLocationListAdapter(
                                this,
                                ArrayList(savedAddresses)
                            )
                            binding.recyclerSavedPlace.adapter = adapter
                        } else {
                            binding.recyclerSavedPlace.visibility = View.GONE
                        }
                    }, 1000)
                }
                data.flag == 101 || data.flag == 401 -> {
                    com.inride.client.Utils.Utils.logoutUser(this, this)
                }
                data.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                    somethingWentWrongDialog()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // SHIMMER HELPER
    // ─────────────────────────────────────────────────────────────

    private fun stopShimmer() {
        Handler(Looper.getMainLooper()).postDelayed({
            binding.shimmerViewContainer.stopShimmer()
            binding.shimmerViewContainer.visibility = View.GONE
        }, 1000)
    }
}
