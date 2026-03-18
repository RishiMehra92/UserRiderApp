package com.inride.client.presentation.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.inride.client.presentation.promotion.Pmodel.Promotion
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.promotion.PromotionDescriptionActivityNew
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PromotionListAdapter(
    private val userData: List<Promotion>,
    private val context: Context
) : RecyclerView.Adapter<PromotionListAdapter.ViewHolder>() {

    private var daysLeft = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_promotion, parent, false)
        return ViewHolder(view)
    }

    @SuppressLint("RecyclerView")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val promotion = userData[position]

        val cashbackeyList = promotion.cashbackeyList
        val maxText = if (cashbackeyList != null && cashbackeyList.isNotEmpty()) {
            cashbackeyList[0].key ?: ""
        } else {
            context.getString(R.string.maximum_cashback)
        }

        holder.tvTitle.text = promotion.title ?: ""
        holder.tvMaxPromo.text = "$maxText ${promotion.discountMaximum ?: 0} ${Preferences.get(context, Preferences.CURRENCY)}"

        daysLeft = false
        val time = getCurretDateAndTimeForRide(promotion.endOn ?: "")
        Log.e("daysLeft", "$daysLeft")

        holder.txtTimeLeft.text = when {
            daysLeft -> "$time ${context.getString(R.string.day_left)}"
            else -> "$time ${context.getString(R.string.hours_left)}"
        }

        try {
            holder.llApplied.visibility = if (promotion.isSelected == 1) View.VISIBLE else View.GONE
        } catch (e: Exception) {
            // Silent catch
        }

        holder.llMaster.setOnClickListener {
            Intent(context, PromotionDescriptionActivityNew::class.java).apply {
                putExtra("title", promotion.title)
                putExtra("description", promotion.subDesc)
                putExtra("promoImage", promotion.promoImage)
                putExtra("discountMax", promotion.discountMaximum)
                putExtra("expiryDate", promotion.endOn)
                putExtra("usedPromo", promotion.userUsedPromo)
                putExtra("perUserLimit", promotion.perUserLimit)
                putExtra("rideArea", promotion.rideArea)
                putExtra("bg_color", promotion.bgColor)
                putExtra("font_color", promotion.fontColor ?: "#2F313E")
                putExtra("terms_n_conds", promotion.termsNConds)

                val list = promotion.cashbackeyList
                if (list != null && list.isNotEmpty()) {
                    val json = Gson().toJson(list)
                    putExtra("cashBackList", json)
                } else {
                    putExtra("cashBackList", "")
                }

                context.startActivity(this)
            }
        }

        if (position == 0) {
            holder.llMaster.background = context.resources.getDrawable(R.drawable.background_blue)
            holder.tvTitle.setTextColor(context.getColor(R.color.white))
            holder.tvMaxPromo.setTextColor(context.getColor(R.color.white))
            holder.txtTimeLeft.setTextColor(context.getColor(R.color.white))
            holder.llNextPromotion.visibility = View.GONE
        } else {
            holder.llNextPromotion.visibility = View.VISIBLE
            holder.llMaster.background = context.resources.getDrawable(R.drawable.background_grey)
            holder.tvTitle.setTextColor(context.getColor(R.color.icon_tint))
            holder.tvMaxPromo.setTextColor(context.getColor(R.color.icon_tint))
            holder.txtTimeLeft.setTextColor(context.getColor(R.color.icon_tint))
        }
    }

    private fun getCurretDateAndTimeForRide(scheduleDate: String): Long {
        val currentDateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.000'Z'", Locale.getDefault())
        val currentDate = currentDateFormat.format(Date())
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.000'Z'", Locale.getDefault())

        return try {
            val d1 = sdf.parse(currentDate)!!
            val d2 = sdf.parse(scheduleDate)!!
            val differenceInTime = d2.time - d1.time

            val differenceInHours = (differenceInTime / (1000 * 60 * 60)) % 24
            val differenceInDays = (differenceInTime / (1000 * 60 * 60 * 24)) % 365

            when {
                differenceInDays == 0L -> {
                    daysLeft = false
                    differenceInHours
                }
                else -> {
                    daysLeft = true
                    differenceInDays
                }
            }
        } catch (e: ParseException) {
            e.printStackTrace()
            0
        }
    }

    override fun getItemCount(): Int = userData.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvMaxPromo: TextView = itemView.findViewById(R.id.tvMaxPromo)
        val txtTimeLeft: TextView = itemView.findViewById(R.id.txt_time_left)
        val llMaster: LinearLayout = itemView.findViewById(R.id.llMaster)
        val llApplied: LinearLayout = itemView.findViewById(R.id.llApplied)
        val llNextPromotion: LinearLayout = itemView.findViewById(R.id.llNextPromotion)
    }
}
