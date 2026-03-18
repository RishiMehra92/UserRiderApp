package com.inride.client.presentation.schedule

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.core.util.DiscountedFareTextView
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.dialog.DialogPopup
import com.inride.client.data.remote.response.finddriver.FareStructure
import com.inride.client.data.remote.response.finddriver.Region
import com.squareup.picasso.Picasso

/**
 * NEW Kotlin version of VehiclesScheduleRegionAdapter.
 * Old VehiclesScheduleRegionAdapter.java is NOT modified or deleted.
 *
 * Uses lambda callbacks instead of casting to specific activity.
 */
class VehiclesScheduleRegionAdapterNew(
    private val context: Context,
    private val regions: ArrayList<Region>,
    private val fareStructures: ArrayList<FareStructure>,
    private val onRegionSelected: (regionName: String) -> Unit,
    private val onRegionNotBusy: (regionName: String, isVisible: Boolean) -> Unit
) : RecyclerView.Adapter<VehiclesScheduleRegionAdapterNew.ViewHolder>() {

    init {
        // Mark regions with ETA as not-busy, select first available
        regions.forEach { it.setBusy(it.eta == null) }
        regions.firstOrNull { it.eta != null }?.isSelected = true
    }

    val selectedRegion: Region?
        get() = regions.firstOrNull { it.isSelected } ?: regions.firstOrNull()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_vehicle_region, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val region = regions[position]
        holder.relativeIn.visibility = View.VISIBLE
        holder.relative.tag = position

        Picasso.get()
            .load(region.images.tabNormal)
            .placeholder(R.drawable.cash_new)
            .into(holder.imageViewTab)

        holder.textViewVehicleName.text = region.regionName

        if (!region.eta.isNullOrEmpty() && region.eta != "-") {
            holder.tvETA.text = "${region.eta} ${context.getString(R.string.min)}"
            holder.tvETA.setTextColor(context.resources.getColor(R.color.black))
            region.busy = false
        } else {
            region.busy = true
            holder.tvETA.setText(R.string.busy)
            holder.tvETA.setTextColor(context.resources.getColor(R.color.grey_dark))
        }

        // Selected state
        if (region.isSelected) {
            holder.tvSeatsValue.visibility = View.VISIBLE
            holder.imgSeat.visibility = View.VISIBLE
            holder.relative.background = context.resources.getDrawable(R.drawable.vehicle_list_bg_selected)
        } else {
            holder.tvSeatsValue.visibility = View.GONE
            holder.imgSeat.visibility = View.GONE
            holder.relative.background = context.resources.getDrawable(R.drawable.vehicle_list_bg)
        }

        // Busy state text colors
        val textColor = if (region.getBusy() == true) R.color.text_color_light else R.color.black
        holder.tvSeatsValue.setTextColor(context.resources.getColor(textColor))
        holder.tvVehicleFare.setTextColor(context.resources.getColor(textColor))
        holder.textViewVehicleName.setTextColor(context.resources.getColor(textColor))

        // Calculate fare
        holder.tvVehicleFare.text = "${Preferences.get(context, Preferences.CURRENCY)}${calculateFare(region)}"
        holder.tvVehicleFare.visibility = View.VISIBLE
        holder.tvETA.visibility = View.VISIBLE

        holder.relative.setOnClickListener {
            if (MyApplication.getInstance().isOnline()) {
                if (!region.isSelected) {
                    regions.forEach { it.isSelected = false }
                    region.isSelected = true
                    onRegionSelected(region.regionName)

                    if (!region.eta.isNullOrEmpty() && region.eta != "-") {
                        onRegionNotBusy(region.regionName, false)
                    }
                    notifyDataSetChanged()
                }
            } else {
                DialogPopup.alertPopup(context, "", context.getString(R.string.connection_lost_desc))
            }
        }
    }

    override fun getItemCount(): Int = regions.size

    private fun getFareMinimum(vehicleType: Int): Double {
        return fareStructures.firstOrNull { (it.vehicleType ?: -1) == vehicleType }?.fareMinimum ?: 0.0
    }

    private fun calculateFare(region: Region): String {
        val baseFare = getFareMinimum(region.vehicleType ?: 0)
        val tax = region.vehicleTax?.toDouble() ?: 0.0
        val range = region.fareRange?.toDouble() ?: 0.0

        return when {
            tax != 0.0 && range != 0.0 -> {
                val fareWithTax = baseFare + (baseFare * tax / 100)
                val totalFare = Math.ceil(fareWithTax).toInt()
                val totalFareRange = Math.ceil(fareWithTax + range).toInt()
                "$totalFare-$totalFareRange"
            }
            tax != 0.0 -> {
                val fareWithTax = baseFare + (baseFare * tax / 100)
                "${Math.ceil(fareWithTax).toInt()}"
            }
            range != 0.0 -> {
                val fareWithRange = baseFare + range
                "${baseFare.toInt()}-${Math.ceil(fareWithRange).toInt()}"
            }
            else -> "${baseFare.toInt()}"
        }
    }

    fun getRegionSelectedFare(): String {
        val region = selectedRegion ?: return ""
        return "${Preferences.get(context, Preferences.CURRENCY)}${calculateFare(region)}"
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val relative: RelativeLayout = itemView.findViewById(R.id.relative)
        val imageViewTab: ImageView = itemView.findViewById(R.id.imageViewTab)
        val imageViewSelected: ImageView = itemView.findViewById(R.id.imageViewSelected)
        val textViewVehicleName: TextView = itemView.findViewById(R.id.textViewVehicleName)
        val tvETA: TextView = itemView.findViewById(R.id.tvETA)
        val tvVehicleFare: TextView = itemView.findViewById(R.id.tvVehicleFare)
        val tvOfferTag: TextView = itemView.findViewById(R.id.tvOfferTag)
        val tvVehicleFareStrike: DiscountedFareTextView = itemView.findViewById(R.id.tvVehicleFareStrike)
        val relativeIn: RelativeLayout = itemView.findViewById(R.id.relativeIn)
        val imgSeat: ImageView = itemView.findViewById(R.id.imgSeat)
        val tvSeatsValue: TextView = itemView.findViewById(R.id.tvSeatsValue)
    }
}
