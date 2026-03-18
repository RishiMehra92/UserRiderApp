package com.inride.client.presentation.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.domain.models.Datum1
import com.inride.client.R
import com.inride.client.presentation.activity.SupportChatActivity
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class TicketListAdapter(
    private val userData: List<Datum1>,
    private val context: Context
) : RecyclerView.Adapter<TicketListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.ticket_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val userDataItem = userData[position]

        holder.tvTitle.text = "${context.getString(R.string.team_inride)} #${userDataItem.engagementId}"

        userDataItem.message?.let {
            if (userDataItem.message_type.equals("1", ignoreCase = true)) {
                holder.tvLastMessage.text = it
                holder.imgMic.visibility = View.GONE
            } else {
                holder.tvLastMessage.setText(R.string.voice_note)
                holder.imgMic.visibility = View.VISIBLE
            }
        } ?: run {
            holder.tvLastMessage.text = "--"
        }

        userDataItem.last_message_on?.let {
            holder.tvTime.text = formatDate(it)
        } ?: run {
            holder.tvTime.text = "--"
        }

        userDataItem.ticket_status?.let {
            holder.tvStatus.setText(if (it == 1) R.string.status_closed else R.string.status_pending)
        } ?: run {
            holder.tvStatus.setText(R.string.status_pending)
        }

        holder.tvUnreadCount.visibility = if (userDataItem.un_read_message == 0) View.GONE else View.VISIBLE
        if (userDataItem.un_read_message > 0) {
            holder.tvUnreadCount.text = "${userDataItem.un_read_message}"
        }

        holder.llRelativeMain.setOnClickListener {
            Intent(context, SupportChatActivity::class.java).apply {
                putExtra("Issue", userDataItem.subject)
                putExtra("support_id", userDataItem.supportId)
                putExtra("engagementID", "${userDataItem.engagementId}")
                putExtra("ticket_status", userDataItem.ticket_status)
                putExtra("supportID", "${userDataItem.supportId}")
                putExtra("date", "${userDataItem.updatedAt}")
                context.startActivity(this)
            }
        }
    }

    override fun getItemCount(): Int = userData.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val tvLastMessage: TextView = itemView.findViewById(R.id.tvLastMessage)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val llRelativeMain: LinearLayout = itemView.findViewById(R.id.llRelativeMain)
        val tvUnreadCount: TextView = itemView.findViewById(R.id.tvUnreadCount)
        val imgMic: ImageView = itemView.findViewById(R.id.imgMic)
    }

    companion object {
        fun formatDate(isoDate: String): String {
            return try {
                val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                isoFormat.timeZone = TimeZone.getTimeZone("UTC")
                val date = isoFormat.parse(isoDate) ?: return isoDate

                val now = Calendar.getInstance()
                val inputCal = Calendar.getInstance()
                inputCal.time = date

                val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

                when {
                    isSameDay(now, inputCal) -> "Today ${timeFormat.format(date)}"
                    isSameDay(now.apply { add(Calendar.DATE, -1) }, inputCal) -> "Yesterday ${timeFormat.format(date)}"
                    else -> {
                        val fullFormat = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault())
                        fullFormat.format(date)
                    }
                }
            } catch (e: ParseException) {
                e.printStackTrace()
                isoDate
            }
        }

        private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
            return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                    cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
        }
    }
}
