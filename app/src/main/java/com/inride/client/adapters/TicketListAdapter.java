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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.inride.client.Models.Datum1;
import com.inride.client.R;
import com.inride.client.TicketDetailsActivity;
import com.inride.client.Utils.DateOperations;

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

        holder.tvSubject.setText("Subject :");
        holder.tvDescription.setText("Description :");
        holder.tvEngagmentId.setText("ID:");
        holder.subject.setText(userDataDataList.getSubject());

        if(userDataDataList.getDescription().contains("https://")){
            holder.description.setText(context.getString(R.string.voice_ticket));

        }else{
            holder.description.setText(userDataDataList.getDescription());

        }

        //holder.engagmentId.setText(String.valueOf(userDataDataList.getEngagementId()));
        holder.engagmentId.setText(String.valueOf(DateOperations.convertDateViaFormatTZ(userDataDataList.getCreatedAt())));

        if(userDataDataList.getStatus() == 2){
            holder.tvStatus.setText(context.getResources().getString(R.string.status_pending));
            holder.tvStatus.setTextColor(context.getColor(R.color.theme_red_color));
        }else if(userDataDataList.getStatus() == 3){
            holder.tvStatus.setText(context.getResources().getString(R.string.status_pending));
            holder.tvStatus.setTextColor(context.getColor(R.color.theme_red_color));
        }else if(userDataDataList.getStatus() == 4){
            holder.tvStatus.setText(context.getResources().getString(R.string.status_closed));
            holder.tvStatus.setTextColor(context.getColor(R.color.green));
        }else if(userDataDataList.getStatus() == 5){
            holder.tvStatus.setText(context.getResources().getString(R.string.status_closed));
            holder.tvStatus.setTextColor(context.getColor(R.color.green));
        }

       /* if(userDataDataList.getStatus()==2){
            holder.tvShowMore.setVisibility(View.GONE);
            holder.imgArrow.setVisibility(View.GONE);
        }else{
            holder.tvShowMore.setVisibility(View.VISIBLE);
            holder.imgArrow.setVisibility(View.VISIBLE);
        }*/
        holder.tvReply.setText("Reply");
        //holder.tvReply.setText(userDataDataList.getComment());
        holder.tvName.setText("name");
//        if(userDataDataList.getCommentDate() != null){
//            holder.tvDateTime.setText(printDifference(userDataDataList.getCreatedAt(),userDataDataList.getCommentDate()));
//        }else{
//            holder.tvDateTime.setText("NA");
//        }

        holder.tvShowMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(userDataDataList.getStatus() == 2){

                }else{
                    if(holder.llShowMore.getVisibility() == View.VISIBLE){
                        holder.imgArrow.setVisibility(View.VISIBLE);
                        holder.tvShowMore.setVisibility(View.VISIBLE);
                        holder.llShowMore.setVisibility(View.GONE);
                    }else{
                        holder.imgArrow.setVisibility(View.GONE);
                        holder.tvShowMore.setVisibility(View.GONE);
                        holder.llShowMore.setVisibility(View.VISIBLE);
                    }
                }
            }
        });

        holder.relMainData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent in = new Intent(context, TicketDetailsActivity.class);
                in.putExtra("status",userDataDataList.getStatus());
                in.putExtra("subject",userDataDataList.getSubject());
                in.putExtra("description",userDataDataList.getDescription());
                in.putExtra("Comment",userDataDataList.getComment());
                context.startActivity(in);

            }
        });

    }

    @Override
    public int getItemCount() {
        return userData.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        TextView tvSubject;
        TextView subject;
        TextView description;
        TextView engagmentId;
        TextView tvShowLess;
        TextView tvStatus;
        TextView tvShowMore;
        TextView tvEngagmentId;
        TextView tvDescription,tvReply,tvName,tvDateTime;
        LinearLayout llShowMore;
        ImageView imgArrow;
        ImageView imgArrowLess;
        RelativeLayout relMainData;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            subject = itemView.findViewById(R.id.subject);
            description = itemView.findViewById(R.id.description);
            engagmentId = itemView.findViewById(R.id.engagmentId);
            tvShowMore = itemView.findViewById(R.id.tvShowMore);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvEngagmentId = itemView.findViewById(R.id.tvEngagmentId);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvReply = itemView.findViewById(R.id.tvReply);
            tvName = itemView.findViewById(R.id.tvName);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            llShowMore = itemView.findViewById(R.id.llShowMore);
            imgArrow = itemView.findViewById(R.id.imgArrow);
            relMainData = itemView.findViewById(R.id.relMainData);
            tvShowLess = itemView.findViewById(R.id.tvShowLess);
            imgArrowLess = itemView.findViewById(R.id.imgArrowLess);
        }
    }


    public String printDifference(String startDate, String endDate) {


        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        Date date1 = null;
        Date date2 = null;
        try {
            date1 = simpleDateFormat.parse(startDate);
            date2 = simpleDateFormat.parse(endDate);

            //milliseconds
            long different = date2.getTime() - date1.getTime();

            System.out.println("startDate : " + startDate);
            System.out.println("endDate : "+ endDate);
            System.out.println("different : " + different);

            long secondsInMilli = 1000;
            long minutesInMilli = secondsInMilli * 60;
            long hoursInMilli = minutesInMilli * 60;
            long daysInMilli = hoursInMilli * 24;

            long elapsedDays = different / daysInMilli;
            different = different % daysInMilli;

            long elapsedHours = different / hoursInMilli;
            different = different % hoursInMilli;

            long elapsedMinutes = different / minutesInMilli;
            different = different % minutesInMilli;

            long elapsedSeconds = different / secondsInMilli;

            System.out.printf(
                    "%d days, %d hours, %d minutes, %d seconds%n",
                    elapsedDays, elapsedHours, elapsedMinutes, elapsedSeconds);

            String finalTime = "NA";
            if(elapsedDays!=0 && elapsedHours != 0 && elapsedMinutes != 0){
                finalTime = elapsedDays+"day "+elapsedHours+" hr "+elapsedMinutes+" min";
            }else if(elapsedHours != 0 && elapsedMinutes != 0){
                finalTime = elapsedHours+" hr "+elapsedMinutes+" min";
            }else if(elapsedMinutes != 0){
                finalTime = elapsedMinutes+" min";
            }else if(elapsedSeconds != 0){
                finalTime = elapsedSeconds+" sec";
            }
            return finalTime;

        } catch (Exception e) {
            e.printStackTrace();
            return "NA";
        }
    }


}