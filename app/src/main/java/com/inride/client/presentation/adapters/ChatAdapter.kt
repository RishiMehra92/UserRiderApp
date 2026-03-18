package com.inride.client.presentation.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.domain.models.chatscreen.ChatListModel
import com.inride.client.R
import com.inride.client.core.util.DateOperations
import com.inride.client.core.common.Preferences

class ChatAdapter(
    private val mContext: Context,
    private val customerName: String?,
    private val mMessageList: MutableList<ChatListModel?>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            1 -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.chat_message_item, parent, false)
                ViewHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.recive_layout, parent, false)
                RecieveViewHolder(view)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = mMessageList[position] as ChatListModel
        when (holder.itemViewType) {
            1 -> (holder as ViewHolder).bind(message)
            2 -> (holder as RecieveViewHolder).bind(message)
        }
    }

    override fun getItemCount(): Int {
        return mMessageList.size
    }

    override fun getItemViewType(position: Int): Int {
        val message = mMessageList[position] as ChatListModel
        return if (message.getSenderId().toString() == Preferences.get(
                mContext,
                Preferences.KEY_USER_ID
            )
        ) {
            1
        } else {
            2
        }
    }

    open inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var tvTime: TextView
        var dateLayout: LinearLayout? = null
        var messageText: TextView

        init {
            messageText = itemView.findViewById(R.id.tvMessage)
            tvTime = itemView.findViewById(R.id.tv_time)
        }

        open fun bind(message: ChatListModel) {
            messageText.text = message.getMessage()
            val time = DateOperations.parseChatDateChange(message.getCreatedAt())
            tvTime.text = time
        }
    }

    inner class RecieveViewHolder(view: View) : ViewHolder(view) {
        var tvMessageRecive: TextView
        var tvTimeReceive: TextView
        var nameText: TextView

        init {
            tvMessageRecive = view.findViewById(R.id.tvMessage)
            nameText = view.findViewById(R.id.tv_name)
            tvTimeReceive = view.findViewById(R.id.tv_time)
        }

        override fun bind(message: ChatListModel) {
            messageText.text = message.getMessage()
            val time = DateOperations.parseChatDateChange(message.getCreatedAt())
            tvTimeReceive.text = time
        }
    }
}
