package com.inride.client.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import com.inride.client.Models.Datum1;
import com.inride.client.R;
import com.inride.client.RideIssueSupport.SupportRideIssuesActivity;
import com.inride.client.TicketDetailsActivity;
import com.inride.client.Utils.DateOperations;
import com.inride.client.activity.SupportChatActivity;

public class TicketListAdapter extends RecyclerView.Adapter<TicketListAdapter.ViewHolder>{
    List<Datum1> userData;
    Context context;


    public TicketListAdapter(List<Datum1> userData, Context activity) {
        this.userData = userData;
        this.context = activity;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.ticket_list_item,parent,false);
        ViewHolder viewHolder = new ViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Datum1 userDataDataList = userData.get(position);

        holder.tvTitle.setText(context.getString(R.string.team_inride)+" #"+userDataDataList.getEngagementId());

        if(userDataDataList.getMessage() != null){
            if(userDataDataList.getMessage_type().equalsIgnoreCase("1")){
                holder.tvLastMessage.setText(userDataDataList.getMessage());
                holder.imgMic.setVisibility(View.GONE);
            }else{
                holder.tvLastMessage.setText(R.string.voice_note);
                holder.imgMic.setVisibility(View.VISIBLE);
            }

        }else{
            holder.tvLastMessage.setText("--");
        }
        if(userDataDataList.getLast_message_on() != null){
            holder.tvTime.setText(formatDate(userDataDataList.getLast_message_on()));
        }else{
            holder.tvTime.setText("--");
        }

        if(userDataDataList.getTicket_status() != null &&  userDataDataList.getTicket_status() == 1){
            holder.tvStatus.setText(context.getResources().getString(R.string.status_closed));
        }else {
            holder.tvStatus.setText(context.getResources().getString(R.string.status_pending));
        }

        if(userDataDataList.getUn_read_message() == 0){
            holder.tvUnreadCount.setVisibility(View.GONE);
        }else{
            holder.tvUnreadCount.setText(userDataDataList.getUn_read_message()+"");
            holder.tvUnreadCount.setVisibility(View.VISIBLE);
        }


        holder.llRelativeMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                /*Intent in = new Intent(context, TicketDetailsActivity.class);
                in.putExtra("status",userDataDataList.getStatus());
                in.putExtra("subject",userDataDataList.getSubject());
                in.putExtra("description",userDataDataList.getDescription());
                in.putExtra("Comment",userDataDataList.getComment());
                context.startActivity(in);*/

                Intent in = new Intent(context, SupportChatActivity.class);
                in.putExtra("Issue",userDataDataList.getSubject());
                in.putExtra("support_id",userDataDataList.getSupportId());
                in.putExtra("engagementID",userDataDataList.getEngagementId()+"");
                in.putExtra("ticket_status",userDataDataList.getTicket_status());
                in.putExtra("supportID", String.valueOf(userDataDataList.getSupportId()));
                in.putExtra("date", String.valueOf(userDataDataList.getUpdatedAt()));
                context.startActivity(in);


            }
        });

    }

    @Override
    public int getItemCount() {
        return userData.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        TextView tvStatus;
        TextView tvTime;
        TextView tvLastMessage;
        TextView tvTitle;
        LinearLayout llRelativeMain;
        TextView tvUnreadCount;
        ImageView imgMic;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvLastMessage = itemView.findViewById(R.id.tvLastMessage);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            llRelativeMain = itemView.findViewById(R.id.llRelativeMain);
            tvUnreadCount = itemView.findViewById(R.id.tvUnreadCount);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            imgMic = itemView.findViewById(R.id.imgMic);
        }
    }


    public static String formatDate(String isoDate) {
        try {
            // Parse the input ISO date (UTC)
            SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
            isoFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = isoFormat.parse(isoDate);

            // Get current date and calendar instances
            Calendar now = Calendar.getInstance();
            Calendar inputCal = Calendar.getInstance();
            inputCal.setTime(date);

            // Format for time (e.g., 08:00 am)
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());

            // Check if the date is today
            if (isSameDay(now, inputCal)) {
                return "Today " + timeFormat.format(date);
            }

            // Check if the date is yesterday
            Calendar yesterday = (Calendar) now.clone();
            yesterday.add(Calendar.DATE, -1);
            if (isSameDay(yesterday, inputCal)) {
                return "Yesterday " + timeFormat.format(date);
            }

            // Else show full date and time
            SimpleDateFormat fullFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
            return fullFormat.format(date);

        } catch (ParseException e) {
            e.printStackTrace();
            return isoDate;
        }
    }

    private static boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }



}