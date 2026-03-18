package com.inride.client.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.presentation.activity.ChatActivity
import com.inride.client.R

class ShortMessageAdapter(
    private val names: ArrayList<String>,
    private val chatActivity: ChatActivity
) : RecyclerView.Adapter<ShortMessageAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val txtShotMessage: TextView = itemView.findViewById(R.id.txt_shotMessage)
        private val constraintMessage: ConstraintLayout = itemView.findViewById(R.id.constraintMessage)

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
