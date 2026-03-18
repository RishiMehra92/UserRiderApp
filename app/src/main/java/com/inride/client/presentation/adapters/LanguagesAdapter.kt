package com.inride.client.presentation.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.presentation.account.ChangeLanguageActivity
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.data.remote.response.changelangugage.LocaleSet

class LanguagesAdapter(
    private val context: Context,
    private val locales: ArrayList<LocaleSet>
) : RecyclerView.Adapter<LanguagesAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val convertView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_language, parent, false)
        return MyViewHolder(convertView)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val locale = locales[position]
        holder.textView.text = locale.name

        holder.imgTick.visibility = if (Preferences.get(context, Preferences.KEY_LANGUAGE) == locale.locale) {
            View.VISIBLE
        } else {
            View.GONE
        }

        val flagDrawable = when (locale.locale) {
            "en" -> context.getResources().getDrawable(R.drawable.flag_english)
            else -> context.getResources().getDrawable(R.drawable.saudi_arabia)
        }
        holder.imgFlag.background = flagDrawable

        holder.llLanguageMaster.setOnClickListener {
            (context as? ChangeLanguageActivity)?.callChangeLanguage(locale.locale)
        }
    }

    override fun getItemCount(): Int = locales.size

    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textView: TextView = itemView.findViewById(R.id.textView)
        val imgTick: ImageView = itemView.findViewById(R.id.imgTick)
        val imgFlag: ImageView = itemView.findViewById(R.id.imgFlag)
        val llLanguageMaster: RelativeLayout = itemView.findViewById(R.id.llLanguageMaster)
    }
}
