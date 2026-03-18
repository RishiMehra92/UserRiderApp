package com.inride.client.presentation.adapters

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.presentation.activity.NotificationImageActivity
import com.inride.client.data.remote.response.notification.Datum
import com.squareup.picasso.Picasso

class NotifyAdapter(
    private val context: Context,
    private val notificationList: ArrayList<Datum>,
    private val totalRides: Int
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_notification, parent, false)
        return ViewHolder(view, context)
    }

    override fun onBindViewHolder(viewholder: RecyclerView.ViewHolder, position: Int) {
        val notification = notificationList[position]

        if (viewholder is ViewHolder && notification != null) {
            val holder = viewholder

            holder.textViewTitle.text = notification.title
            holder.textViewDescription.text = notification.message
            Log.i("NotifiationAdapter", "onBindViewHolder : description : ${notification.message}")
            Log.i("NotifiationAdapter", "onBindViewHolder : title : ${notification.title}")

            holder.linearRoot.tag = position
            holder.linearLayoutText.tag = position

            val launchNotificationDetails = {
                val imageUrl = if (!notification.image.isNullOrEmpty()) notification.notification_image else ""
                Intent(context, NotificationImageActivity::class.java).apply {
                    putExtra("imageUrl", imageUrl)
                    putExtra("title", notification.title)
                    putExtra("desc", notification.message)
                    context.startActivity(this)
                }
            }

            holder.relMainData.setOnClickListener {
                launchNotificationDetails()
            }

            if (!notification.image.isNullOrEmpty()) {
                holder.imgNotification.visibility = View.VISIBLE
                Picasso.get()
                    .load(notification.image)
                    .error(R.color.white)
                    .placeholder(R.color.white)
                    .into(holder.imgNotification)
            } else {
                holder.imgNotification.visibility = View.GONE
            }

            if (notification.isExpanded) {
                holder.textViewDescription.maxLines = Integer.MAX_VALUE
                holder.tvReadMore.setText(R.string.read_less)
            } else {
                holder.textViewDescription.maxLines = 2
                holder.tvReadMore.setText(R.string.read_more)
            }

            holder.textViewDescription.post {
                holder.tvReadMore.visibility = if (holder.textViewDescription.lineCount > 2) View.VISIBLE else View.GONE
            }

            holder.tvReadMore.setOnClickListener {
                launchNotificationDetails()
            }
        }
    }

    override fun getItemCount(): Int = notificationList.size

    inner class ViewHolder(convertView: View, context: Context) : RecyclerView.ViewHolder(convertView) {
        val linearRoot: LinearLayout = itemView.findViewById(R.id.linearRoot)
        val linearLayoutText: LinearLayout = itemView.findViewById(R.id.linearLayoutText)
        val textViewTitle: TextView = itemView.findViewById(R.id.textViewTitle)
        val textViewDescription: TextView = itemView.findViewById(R.id.textViewDescription)
        val imgNotification: ImageView = itemView.findViewById(R.id.imgNotification)
        val tvReadMore: TextView = itemView.findViewById(R.id.tv_read_more)
        val relMainData: RelativeLayout = itemView.findViewById(R.id.relMainData)
    }

    interface Callback {
        fun onShowMoreClick()
    }
}
