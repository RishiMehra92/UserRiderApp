package com.inride.client.presentation.adapters

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.presentation.activity.SelectCountryActivity
import com.inride.client.core.common.Preferences
import com.mukesh.countrypicker.Country
import java.io.ByteArrayOutputStream

class CustomAdapter(
    private var listArrayList: List<Country>,
    private val selectCountryActivity: SelectCountryActivity
) : RecyclerView.Adapter<CustomAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_country_layout, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val country = listArrayList[position]

        holder.editTextCountry.text = country.name
        holder.ivCountryCode.text = country.dialCode
        holder.ivFlag.setImageResource(country.flag)

        holder.rlCountry.setOnClickListener {
            val bm = (holder.ivFlag.drawable as BitmapDrawable).bitmap
            val baos = ByteArrayOutputStream()
            bm.compress(Bitmap.CompressFormat.PNG, 100, baos)
            val b = baos.toByteArray()
            val imgFlag = Base64.encodeToString(b, Base64.DEFAULT)

            Preferences.save(it.context, Preferences.COUNTRY_FLAG, imgFlag)
            Preferences.save(it.context, Preferences.COUNTRY_CODE, country.dialCode)

            Intent().apply {
                putExtra("countryCode", country.dialCode.toString())
                putExtra("flag", country.flag)
                selectCountryActivity.setResult(100, this)
            }

            selectCountryActivity.finish()
        }
    }

    override fun getItemCount(): Int = listArrayList.size

    fun filterList(newList: List<Country>) {
        listArrayList = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val editTextCountry: TextView = itemView.findViewById(R.id.editTextCountry)
        val ivFlag: ImageView = itemView.findViewById(R.id.iv_flag)
        val ivCountryCode: TextView = itemView.findViewById(R.id.iv_countryCode)
        val rlCountry: RelativeLayout = itemView.findViewById(R.id.rlCountry)
    }
}
