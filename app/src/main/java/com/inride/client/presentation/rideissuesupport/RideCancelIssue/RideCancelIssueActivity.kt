package com.inride.client.presentation.rideissuesupport.RideCancelIssue

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.inride.client.R
import com.inride.client.presentation.ridehistory.RideSummaryModel._4
import com.inride.client.core.base.BaseActivity
import com.inride.client.presentation.rideissuesupport.RideSuccessIssueSupportActivityNew
import com.inride.client.core.receiver.MyReceiver

class RideCancelIssueActivity : BaseActivity() {
    private lateinit var textViewTitle: TextView
    private lateinit var tvToolbarTitle: TextView
    private lateinit var recyclerViewSupportFaq: RecyclerView
    private lateinit var imageViewBack: ImageView
    private var supportRideCancelFaqItemsAdapter: SupportRideCancelSubAdapter? = null
    private var mReciever: BroadcastReceiver? = null

    private fun broadcastIntent() {
        @Suppress("DEPRECATION")
        registerReceiver(mReciever, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ride_cancel_issue)
        
        mReciever = MyReceiver(this)
        broadcastIntent()

        imageViewBack = findViewById(R.id.imageViewBack)
        textViewTitle = findViewById(R.id.textViewTitle)
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle)
        recyclerViewSupportFaq = findViewById(R.id.recyclerViewSupportFaq)

        tvToolbarTitle.text = resources.getString(R.string.support_main_title)

        imageViewBack.setOnClickListener {
            finish()
        }

        val intent = intent
        val issueHeading = intent.getStringExtra("Issue")
        val engagementID = intent.getStringExtra("engagementID")
        val date = intent.getStringExtra("date")
        val successResponse = intent.getStringExtra("successResponse")

        val gson = Gson()
        val listFromGson: ArrayList<_4> = gson.fromJson(
            successResponse,
            object : TypeToken<ArrayList<_4>>() {}.type
        ) ?: ArrayList()

        textViewTitle.text = issueHeading
        recyclerViewSupportFaq.layoutManager = LinearLayoutManager(this)
        recyclerViewSupportFaq.itemAnimator = DefaultItemAnimator()
        recyclerViewSupportFaq.setHasFixedSize(false)

        supportRideCancelFaqItemsAdapter = SupportRideCancelSubAdapter(
            listFromGson,
            this,
            R.layout.list_item_support_faq,
            object : SupportRideCancelSubAdapter.Callback {
                override fun onClick(position: Int, item: _4) {
                    val nextIntent = Intent(
                        this@RideCancelIssueActivity,
                        RideSuccessIssueSupportActivityNew::class.java
                    ).apply {
                        putExtra("Issue", item.items?.get(0)?.text)
                        putExtra("description", item.items?.get(0)?.items?.get(0)?.text)
                        putExtra("engagementID", engagementID)
                        putExtra("date", date)
                        putExtra("supportID", item.items?.get(0)?.items?.get(0)?.supportId.toString())
                    }
                    startActivity(nextIntent)
                }
            }
        )

        recyclerViewSupportFaq.adapter = supportRideCancelFaqItemsAdapter
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReciever != null) {
                unregisterReceiver(mReciever)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
