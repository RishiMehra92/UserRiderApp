package com.inride.client.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.presentation.supportchat.SupportChatActivityNew

class SupportMessageAdapter(
    private val names: ArrayList<String>,
    private val supportChatActivity: SupportChatActivityNew
) : RecyclerView.Adapter<SupportMessageAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val txtShotMessage: TextView = itemView.findViewById(R.id.txt_shotMessage)

        fun bind(message: String) {
            txtShotMessage.text = message
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_chat_short_messages, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(names[position])
    }

    override fun getItemCount(): Int = names.size
}
