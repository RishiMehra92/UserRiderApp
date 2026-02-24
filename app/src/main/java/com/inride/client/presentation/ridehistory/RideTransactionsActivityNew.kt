package com.inride.client.presentation.ridehistory

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.inride.client.R
import com.inride.client.activity.BaseActivity
import com.inride.client.common.Utils
import com.inride.client.databinding.ActivityRideTransactionsBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of RideTransactionsActivity (MVVM + Hilt migration).
 * Old RideTransactionsActivity.java is NOT modified or deleted.
 *
 * Container activity with Recent Rides / Schedule Rides tabs using Fragment transactions.
 */
@AndroidEntryPoint
class RideTransactionsActivityNew : BaseActivity() {

    private lateinit var binding: ActivityRideTransactionsBinding
    private var isRecentRideSelected = false

    companion object {
        private const val TAG = "RideTransactionsNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRideTransactionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup toolbar
        binding.toolBar.tvToolbarTitle.text = getString(R.string.myride)
        binding.toolBar.tvToolbarTitle.visibility = View.VISIBLE
        binding.toolBar.rrBackView.setOnClickListener { performBackPressed() }

        // Check intent for tab type
        val type = intent.getStringExtra("type")
        if (type != null && type == "2") {
            showScheduleTab()
        } else {
            showRecentTab()
        }

        // Tab click listeners
        binding.llRecentRide.setOnClickListener {
            if (!isRecentRideSelected) {
                showRecentTab()
            }
        }

        binding.llScheduleRide.setOnClickListener {
            if (isRecentRideSelected) {
                showScheduleTab()
            }
        }
    }

    private fun showRecentTab() {
        isRecentRideSelected = true
        binding.llRecentRide.setBackgroundResource(R.drawable.button_tab_bg)
        binding.llScheduleRide.background = null
        binding.textViewSavedPlaces.setTextColor(getColor(R.color.mylocationcolor))
        binding.textViewRecentAddresses.setTextColor(getColor(R.color.dark_blue))

        supportFragmentManager.beginTransaction()
            .replace(
                binding.relativeLayoutContainer.id,
                RideTransactionsFragmentNew(),
                RideTransactionsFragmentNew::class.java.name
            )
            .addToBackStack(RideTransactionsFragmentNew::class.java.name)
            .commit()
    }

    private fun showScheduleTab() {
        isRecentRideSelected = false
        binding.llScheduleRide.setBackgroundResource(R.drawable.button_tab_bg)
        binding.llRecentRide.background = null
        binding.textViewRecentAddresses.setTextColor(getColor(R.color.mylocationcolor))
        binding.textViewSavedPlaces.setTextColor(getColor(R.color.dark_blue))

        supportFragmentManager.beginTransaction()
            .replace(
                binding.relativeLayoutContainer.id,
                MyScheduleRideFragmentNew(),
                MyScheduleRideFragmentNew::class.java.name
            )
            .addToBackStack(MyScheduleRideFragmentNew::class.java.name)
            .commit()
    }

    fun performBackPressed() {
        if (binding.CardViewTab.visibility == View.VISIBLE) {
            finish()
        } else {
            if (supportFragmentManager.backStackEntryCount > 1) {
                supportFragmentManager.popBackStack()
                if (supportFragmentManager.backStackEntryCount == 2) {
                    binding.CardViewTab.visibility = View.VISIBLE
                }
            } else {
                finish()
            }
        }
        Utils.hideSoftKeyboard(this, binding.relativeLayoutContainer)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        performBackPressed()
    }
}
