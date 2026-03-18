package com.inride.client.presentation.adapters

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.data.remote.response.notification.Datum
import com.inride.client.data.remote.response.notification.Push

/**
 * Created by shubham on 20/3/25.
 */
class NotificationHeadingAdapter(
    private val activity: Context,
    private val rideHistoryItems: ArrayList<Push>,
    private var totalRides: Int
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var myNotificationAdapter: NotifyAdapter? = null

    fun setList(slots: ArrayList<Push>, totalRides: Int) {
        this.totalRides = totalRides

        if (rideHistoryItems.isNotEmpty()) {
            val lastKey = rideHistoryItems.last().key
            slots.forEach { newPush ->
                if (newPush.key == lastKey) {
                    rideHistoryItems.last().data?.add(newPush.data as Datum)
                } else {
                    rideHistoryItems.add(newPush)
                }
            }
        } else {
            rideHistoryItems.addAll(slots)
        }

        Handler(Looper.getMainLooper()).postDelayed({
            notifyDataSetChanged()
            myNotificationAdapter?.notifyDataSetChanged()
        }, 600)
    }

    override fun getItemCount(): Int = rideHistoryItems.size

    override fun onBindViewHolder(viewHolder: RecyclerView.ViewHolder, i: Int) {
        (viewHolder as? RideInfoViewHolder)?.let { holder ->
            val item = rideHistoryItems[i]
            holder.textDate_Time.text = item.key
            myNotificationAdapter = NotifyAdapter(activity, item.data as? ArrayList<Datum> ?: ArrayList(), totalRides)
            holder.recyclerInsideTrans.adapter = myNotificationAdapter
            holder.recyclerInsideTrans.isNestedScrollingEnabled = false
        }
    }

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val itemView = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.list_item_ride_history_heading_new, viewGroup, false)
        return RideInfoViewHolder(itemView)
    }

    inner class RideInfoViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val textDate_Time: TextView = v.findViewById(R.id.textDate_Time)
        val recyclerInsideTrans: RecyclerView = v.findViewById<RecyclerView>(R.id.recyclerInsideTrans).apply {
            layoutManager = LinearLayoutManager(activity)
        }
    }
}
