package com.inride.client.presentation.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.domain.models.startbid.RideRequestDriverList
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.startbid.StartBidActivityNew
import com.squareup.picasso.Picasso
import de.hdodenhof.circleimageview.CircleImageView

class DriverListAdapter(
    private val context: Context,
    private var rideRequestDriverLists: ArrayList<RideRequestDriverList>
) : RecyclerView.Adapter<DriverListAdapter.HomePlaceHolder>() {

    fun addAll(rideRequestDriverListsUpdate: ArrayList<RideRequestDriverList>) {
        rideRequestDriverLists = rideRequestDriverListsUpdate
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomePlaceHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_driver_request, parent, false)
        return HomePlaceHolder(view)
    }

    @SuppressLint("RecyclerView")
    override fun onBindViewHolder(holder: HomePlaceHolder, position: Int) {
        val driver = rideRequestDriverLists[position]

        holder.tvBrandName.text = "${driver.brand}-${driver.model}"
        holder.tvDriverName.text = "${driver.driverName} (${driver.total_ride_taken} ${context.getString(R.string.rides)})"
        holder.tvRating.text = "${driver.rating}"
        holder.tvPriceName.text = "${driver.driverFare} ${Preferences.get(context, Preferences.CURRENCY)}"
        holder.tvTime.text = driver.pickupTime
        holder.tvDistance.text = driver.pickupDistance
        holder.btnAcceptProgress.max = driver.driverActualTimer
        holder.btnAcceptProgress.progress = driver.driverTimer

        if (driver.isSamePrice) {
            holder.tvPriceName.setTextColor(ContextCompat.getColor(context, R.color.green))
        }

        if (!driver.driverImage.isNullOrEmpty()) {
            Picasso.get()
                .load(driver.driverImage)
                .error(R.drawable.ic_driver)
                .placeholder(R.drawable.ic_driver)
                .into(holder.imageViewTab)
        } else {
            Picasso.get()
                .load(R.drawable.ic_driver)
                .error(R.drawable.ic_driver)
                .placeholder(R.drawable.ic_driver)
                .into(holder.imageViewTab)
        }

        if (driver.isAcceptclick) {
            holder.frameAccept.visibility = View.GONE
            holder.btnLoading.visibility = View.VISIBLE
        } else {
            holder.btnLoading.visibility = View.GONE
            holder.frameAccept.visibility = View.VISIBLE
        }

        if (driver.provider_name.isEmpty()) {
            holder.rrProvider.visibility = View.GONE
        } else {
            holder.rrProvider.visibility = View.VISIBLE
            holder.txtProvider.text = "${context.getString(R.string.provided_by)} ${driver.provider_name}"
        }

        holder.btnDeclined.setOnClickListener {
            try {
                driver.driverTimer = 0
                (context as StartBidActivityNew).callDeclinedApi(driver.driverID, driver.driverFare)
            } catch (e: Exception) {
                Toast.makeText(context, context.getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }

        holder.btnAccept.setOnClickListener {
            (context as StartBidActivityNew).callAcceptRide(driver.driverID, driver.driverFare)
            driver.setAcceptclick(true)
            notifyDataSetChanged()
        }
    }

    override fun getItemCount(): Int = rideRequestDriverLists.size

    fun getUpdatedDriverList(): ArrayList<RideRequestDriverList> = rideRequestDriverLists

    class HomePlaceHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvBrandName: TextView = v.findViewById(R.id.tvBrandName)
        val tvDriverName: TextView = v.findViewById(R.id.tvDriverName)
        val imageViewTab: CircleImageView = v.findViewById(R.id.imageViewTab)
        val tvRating: TextView = v.findViewById(R.id.tvRating)
        val tvPriceName: TextView = v.findViewById(R.id.tvPriceName)
        val tvTime: TextView = v.findViewById(R.id.tvTime)
        val tvDistance: TextView = v.findViewById(R.id.tvDistance)
        val btnDeclined: TextView = v.findViewById(R.id.btnDeclined)
        val btnAccept: TextView = v.findViewById(R.id.btnAccept)
        val btnLoading: TextView = v.findViewById(R.id.btnLoading)
        val rrProvider: RelativeLayout = v.findViewById(R.id.rr_provider)
        val txtProvider: TextView = v.findViewById(R.id.txt_profiver)
        val btnAcceptProgress: ProgressBar = v.findViewById(R.id.btnAcceptProgress)
        val frameAccept: FrameLayout = v.findViewById(R.id.frameAccept)
    }
}
