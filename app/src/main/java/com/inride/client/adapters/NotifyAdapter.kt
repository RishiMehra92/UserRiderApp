package com.inride.client.adapters;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;


import com.inride.client.R;
import com.inride.client.activity.NotificationImageActivity;
import com.inride.client.responseModel.notification.Datum;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class NotifyAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    private Context context;
    private ArrayList<Datum> notificationList;
    int toalRides = 0;

    public NotifyAdapter(Context context, ArrayList<Datum> notificationList, int totalRides) {
        this.context = context;
        this.notificationList = notificationList;

        this.toalRides = totalRides;
    }



    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_notification, parent, false);
        return new ViewHolder(v, context);

    }


    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder viewholder, int position) {
        Datum notification = notificationList.get(position);

        if(viewholder instanceof ViewHolder && notification != null) {

            ViewHolder holder = (ViewHolder) viewholder;

            holder.textViewTitle.setText(notification.getTitle());
            holder.textViewDescription.setText(notification.getMessage());
            Log.i("NotifiationAdapter","onBindViewHolder : description : "+notification.getMessage());
            Log.i("NotifiationAdapter","onBindViewHolder : title : "+notification.getTitle());

             holder.linearRoot.setTag(position);
            holder.linearLayoutText.setTag(position);

            holder.relMainData.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(notificationList.get(position).getImage() != null && !notificationList.get(position).getImage().equalsIgnoreCase("")){
                        Intent i = new Intent(context, NotificationImageActivity.class);
                        i.putExtra("imageUrl",notificationList.get(position).getNotification_image());
                        i.putExtra("title",notificationList.get(position).getTitle());
                        i.putExtra("desc",notificationList.get(position).getMessage());
                        context.startActivity(i);
                    }else{
                        Intent i = new Intent(context, NotificationImageActivity.class);
                        i.putExtra("imageUrl","");
                        i.putExtra("title",notificationList.get(position).getTitle());
                        i.putExtra("desc",notificationList.get(position).getMessage());
                        context.startActivity(i);
                    }
                }
            });


            if(notificationList.get(position).getImage() != null && !notificationList.get(position).getImage().equalsIgnoreCase("")){
                holder.imgNotification.setVisibility(View.VISIBLE);
                Picasso.get()
                        .load(notificationList.get(position).getImage())
                        .error(R.color.white)
                        .placeholder(R.color.white)
                        .into(holder.imgNotification);

            }else{
                holder.imgNotification.setVisibility(View.GONE);
            }

            if (notificationList.get(position).isExpanded()) {
                holder.textViewDescription.setMaxLines(Integer.MAX_VALUE);
                holder.tvReadMore.setText(R.string.read_less);
            } else {
                holder.textViewDescription.setMaxLines(2);
                holder.tvReadMore.setText(R.string.read_more);
            }

            // Measure text and show "Read More" only if needed
            holder.textViewDescription.post(() -> {
                if (holder.textViewDescription.getLineCount() > 2) {
                    holder.tvReadMore.setVisibility(View.VISIBLE);
                } else {
                    holder.tvReadMore.setVisibility(View.GONE);
                }
            });

            // Click listener to toggle expansion
            holder.tvReadMore.setOnClickListener(v -> {
                if(notificationList.get(position).getImage() != null && !notificationList.get(position).getImage().equalsIgnoreCase("")){
                    Intent i = new Intent(context, NotificationImageActivity.class);
                    i.putExtra("imageUrl",notificationList.get(position).getNotification_image());
                    i.putExtra("title",notificationList.get(position).getTitle());
                    i.putExtra("desc",notificationList.get(position).getMessage());
                    context.startActivity(i);
                }else{
                    Intent i = new Intent(context, NotificationImageActivity.class);
                    i.putExtra("imageUrl","");
                    i.putExtra("title",notificationList.get(position).getTitle());
                    i.putExtra("desc",notificationList.get(position).getMessage());
                    context.startActivity(i);
                }

                //notificationList.get(position).setExpanded(!notificationList.get(position).isExpanded());  // Toggle expansion
                //notifyItemChanged(position); // Refresh item
            });

        }
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public LinearLayout linearRoot, linearLayoutText ;
        public TextView textViewTitle, textViewDescription;
        ImageView imgNotification;
        TextView tvReadMore;
        RelativeLayout relMainData;

        public ViewHolder(View convertView, Context context) {
            super(convertView);
            linearRoot = (LinearLayout) itemView.findViewById(R.id.linearRoot);
            linearLayoutText = (LinearLayout) itemView.findViewById(R.id.linearLayoutText);
            textViewTitle = (TextView) itemView.findViewById(R.id.textViewTitle);
             textViewDescription = (TextView) itemView.findViewById(R.id.textViewDescription);
            imgNotification =   itemView.findViewById(R.id.imgNotification);
            tvReadMore =   itemView.findViewById(R.id.tv_read_more);
            relMainData =   itemView.findViewById(R.id.relMainData);
        }
    }

    public interface Callback{
        void onShowMoreClick();
    }

}
