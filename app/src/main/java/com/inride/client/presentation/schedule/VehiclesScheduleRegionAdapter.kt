package com.inride.client.presentation.schedule

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView

import androidx.recyclerview.widget.RecyclerView

import com.squareup.picasso.Picasso

import com.inride.client.R
import com.inride.client.core.util.DiscountedFareTextView
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.dialog.DialogPopup
import com.inride.client.data.remote.response.finddriver.FareStructure
import com.inride.client.data.remote.response.finddriver.Region


class VehiclesScheduleRegionAdapter(
    private val mContext: Context,
    private var regions: ArrayList<Region> = arrayListOf(),
    private var fareStructures: ArrayList<FareStructure> = arrayListOf()
) : RecyclerView.Adapter<VehiclesScheduleRegionAdapter.ViewHolder>() {

    var isShimmerShow: Boolean = false

    init {
        isShimmerShow = false
        if (regions.isNotEmpty()) {
            regions.forEach { region ->
                if (region.eta != null) region.setBusy(true)
            }
            val first = regions.firstOrNull { it.eta != null }
            first?.setSelected(true)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.list_item_vehicle_region, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.relativeIn.visibility = if (isShimmerShow) View.GONE else View.VISIBLE

        val region = regions[position]
        holder.relative.tag = position

        Picasso.get()
            .load(region.images.tabNormal)
            .placeholder(R.drawable.cash_new)
            .into(holder.imageViewTab)

        holder.textViewVehicleName.text = region.regionName

        if (!region.eta.isNullOrEmpty() && region.eta != "-") {
            holder.tvETA.text = "${region.eta} ${mContext.resources.getString(R.string.min)}"
            holder.tvETA.setTextColor(mContext.resources.getColor(R.color.black))
            region.setBusy(false)
        } else {
            region.setBusy(true)
            holder.tvETA.setText(R.string.busy)
            holder.tvETA.setTextColor(mContext.resources.getColor(R.color.grey_dark))
        }

        if (region.isSelected) {
            holder.tvSeatsValue.visibility = View.VISIBLE
            holder.imgSeat.visibility = View.VISIBLE
            holder.relative.background = mContext.resources.getDrawable(R.drawable.vehicle_list_bg_selected)
        } else {
            holder.tvSeatsValue.visibility = View.GONE
            holder.imgSeat.visibility = View.GONE
            holder.relative.background = mContext.resources.getDrawable(R.drawable.vehicle_list_bg)
        }

        if (region.getBusy()) {
            holder.tvSeatsValue.setTextColor(mContext.resources.getColor(R.color.text_color_light))
            holder.tvVehicleFare.setTextColor(mContext.resources.getColor(R.color.text_color_light))
            holder.textViewVehicleName.setTextColor(mContext.resources.getColor(R.color.text_color_light))
        } else {
            holder.tvSeatsValue.setTextColor(mContext.resources.getColor(R.color.black))
            holder.tvVehicleFare.setTextColor(mContext.resources.getColor(R.color.black))
            holder.textViewVehicleName.setTextColor(mContext.resources.getColor(R.color.black))
        }

        val mFinalPrice = computeFareString(region)
        holder.tvVehicleFare.text = "${Preferences.get(mContext, Preferences.CURRENCY)}$mFinalPrice"

        holder.relative.setOnClickListener {
            if (MyApplication.getInstance().isOnline()) {
                if (!region.isSelected) {
                    regions.forEach { it.setSelected(false) }
                    region.setSelected(true)
                    (mContext as ScheduleConfirmRequestActivityNew).changeConfirmButtonName(regions[position].regionName)
                    if (!region.eta.isNullOrEmpty() && region.eta != "-") {
                        mContext.checkRegionAndShowMessage(region.regionName, false)
                    }
                    notifyDataSetChanged()
                }
                Log.e("clicked main button", "----------")
            } else {
                DialogPopup.alertPopup(mContext, "", mContext.getString(R.string.connection_lost_desc))
            }
        }

        visibilityForVehicleTypeForNts(holder)
    }

    override fun getItemCount(): Int = regions.size

    fun getFareMinimumn(vehicleType: Int): Double {
        fareStructures.forEach {
            if (it.vehicleType == vehicleType) return it.fareMinimum
        }
        return 0.0
    }

    private fun computeFareString(region: Region): String {
        val minFare = getFareMinimumn(region.vehicleType)
        return when {
            region.vehicleTax != 0 && region.fareRange != 0 -> {
                var finalFare = (minFare * region.vehicleTax) / 100
                finalFare = minFare + finalFare
                val totalFare = Math.ceil(finalFare).toInt()
                val afterRange = finalFare + region.fareRange
                val totalFareRange = Math.ceil(afterRange).toInt()
                "$totalFare-$totalFareRange"
            }
            region.vehicleTax != 0 -> {
                var finalFare = (minFare * region.vehicleTax) / 100
                finalFare = minFare + finalFare
                Math.ceil(finalFare).toInt().toString()
            }
            region.fareRange != 0 -> {
                val finalFare = minFare + region.fareRange
                val totalFare = Math.ceil(finalFare).toInt()
                "$minFare-$totalFare"
            }
            else -> minFare.toString()
        }
    }

    private fun visibilityForVehicleTypeForNts(holder: ViewHolder) {
        holder.tvVehicleFare.visibility = View.VISIBLE
        holder.tvETA.visibility = View.VISIBLE
    }

    fun getSelectedRegion(): Region {
        return regions.firstOrNull { it.isSelected } ?: regions.getOrNull(0) ?: Region()
    }

    fun getRegionSelectedFare(): String {
        val region = getSelectedRegion()
        val mFinalPrice = computeFareString(region)
        return "${Preferences.get(mContext, Preferences.CURRENCY)}$mFinalPrice"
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
