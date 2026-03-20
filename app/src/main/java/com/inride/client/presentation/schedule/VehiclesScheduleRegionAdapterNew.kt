package com.inride.client.presentation.schedule

import android.content.Context
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.dialog.DialogPopup
import com.inride.client.data.remote.response.finddriver.FareStructure
import com.inride.client.data.remote.response.finddriver.Region

/**
 * Kotlin Compose version of VehiclesScheduleRegionAdapter.
 * Old VehiclesScheduleRegionAdapter.kt has been deleted.
 *
 * Uses ComposeView with VehicleRegionItem composable and lambda callbacks.
 */
class VehiclesScheduleRegionAdapterNew(
    private val context: Context,
    private val regions: ArrayList<Region>,
    private val fareStructures: ArrayList<FareStructure>,
    private val onRegionSelected: (regionName: String) -> Unit,
    private val onRegionNotBusy: (regionName: String, isVisible: Boolean) -> Unit
) : RecyclerView.Adapter<VehiclesScheduleRegionAdapterNew.ComposeViewHolder>() {

    init {
        // Mark regions with ETA as not-busy, select first available
        regions.forEach { it.setBusy(it.eta == null) }
        regions.firstOrNull { it.eta != null }?.isSelected = true
    }

    val selectedRegion: Region?
        get() = regions.firstOrNull { it.isSelected } ?: regions.firstOrNull()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComposeViewHolder {
        val composeView = androidx.compose.ui.platform.ComposeView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return ComposeViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: ComposeViewHolder, position: Int) {
        val region = regions[position]
        val isBusy = region.eta.isNullOrEmpty() || region.eta == "-"
        region.busy = isBusy

        val etaText = if (!isBusy) {
            "${region.eta} ${context.getString(R.string.min)}"
        } else {
            context.getString(R.string.busy)
        }

        val fareText = "${Preferences.get(context, Preferences.CURRENCY)}${calculateFare(region)}"

        holder.composeView.setContent {
            com.inride.client.presentation.composables.VehicleRegionItem(
                vehicleName = region.regionName ?: "",
                imageUrl = region.images?.tabNormal,
                defaultImageRes = R.drawable.cash_new,
                etaText = etaText,
                seatsText = region.maxPeople?.toString() ?: "",
                fareText = fareText,
                isSelected = region.isSelected,
                isBusy = isBusy,
                onClick = {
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
            )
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

    class ComposeViewHolder(val composeView: androidx.compose.ui.platform.ComposeView) :
        RecyclerView.ViewHolder(composeView)
}
