package com.inride.client.presentation.ridehistory;

import android.app.Activity;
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

import com.inride.client.presentation.home.HomeActivityNew;
import com.inride.client.core.common.Preferences;
import com.squareup.picasso.Picasso;

import java.text.DecimalFormat;
import java.util.ArrayList;

import com.inride.client.R;

public class RideHistoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_FOOTER = 2;
    private static final int TYPE_ITEM = 1;
    private Activity activity;
    private ArrayList<com.inride.client.domain.models.rideHistory.Datum__1> historyData;
    private int totalRides;

    private DecimalFormat decimalFormat = new DecimalFormat("#.#");
    private DecimalFormat decimalFormatNoDec = new DecimalFormat("#");
    private RideTransactionsAdapter.Callback callback;
    private int  fromTickit;

    public RideHistoryAdapter(ArrayList<com.inride.client.domain.models.rideHistory.Datum__1> historyData, Activity activity, RideTransactionsAdapter.Callback callback, int fromTickit) {
        this.historyData = historyData;
        this.activity = activity;
        this.callback = callback;
        this.fromTickit = fromTickit;
    }

    public void notifyList(int totalRides) {
        this.totalRides = totalRides;
        this.notifyDataSetChanged();
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == TYPE_FOOTER) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_show_more, parent, false);
            RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
            v.setLayoutParams(layoutParams);
            return new ViewFooterHolder(v, activity);
        } else {
            if (fromTickit==0){
                View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_supportride_transaction, parent, false);
                RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
                v.setLayoutParams(layoutParams);
                return new ViewHolder(v, activity);
            }else{
                View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_ride_transaction, parent, false);
                RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
                v.setLayoutParams(layoutParams);
                return new ViewHolder(v, activity);
            }
        }
    }


    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder viewholder, int position) {
        com.inride.client.domain.models.rideHistory.Datum__1 orderHistory = getItem(position);
        if (viewholder instanceof ViewHolder && orderHistory != null) {
            ViewHolder holder = (ViewHolder) viewholder;
            holder.relative.setTag(position);
            if (fromTickit==0){
              //  holder.textViewAmount.setVisibility(View.GONE);
            }else {
                holder.textViewAmount.setVisibility(View.VISIBLE);
                holder.textViewAmount.setText(""+orderHistory.getAmount() + " "+ orderHistory.getCurrency());
            }

            holder.textViewFromValue.setText(orderHistory.getDropLocationAddress());

            if (orderHistory.getHistoryIcon() != null && !orderHistory.getHistoryIcon().equals("")){
                Picasso.get()
                        .load(orderHistory.getHistoryIcon())
                        .error(R.drawable.ic_driver)
                        .placeholder(R.drawable.ic_driver)
                        .into(holder.imageViewProductType);
            }else{
                Picasso.get()
                        .load(orderHistory.getHistoryIcon())
                        .error(R.drawable.ic_car_white)
                        .placeholder(R.drawable.ic_car_white)
                        .into(holder.imageViewProductType);
            }

            holder.textViewStatusValue.setText(orderHistory.getStatusText());
            holder.textViewDetailsValue.setText(orderHistory.getDateV2());

            holder.relative.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    callback.onClick(position,orderHistory);
                }
            });

            holder.tvBookAgain.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    Preferences.save(activity, Preferences.KEY_DESTINATION_NAME,orderHistory.getDropLocationAddress());
                    Preferences.save(activity, Preferences.KEY_SOURCE_NAME,orderHistory.getPickupLocationAddress());

                    Intent i = new Intent(activity, HomeActivityNew.class);
                    i.putExtra("isFromBookAgain",true);

                    if(orderHistory.getDropLatitude() != 0.0){
                        i.putExtra("dropLatitude",orderHistory.getDropLatitude());
                        i.putExtra("dropLongitude",orderHistory.getDropLongitude());
                        Log.e("BOOKAGAIN-destinationLatitude",orderHistory.getDropLatitude()+"");
                        Log.e("BOOKAGAIN-destinationLongitude",orderHistory.getDropLongitude()+"");
                    }else{
                        i.putExtra("dropLatitude",orderHistory.getOp_drop_latitude());
                        i.putExtra("dropLongitude",orderHistory.getOp_drop_longitude());

                        Log.e("BOOKAGAIN-destinationLatitude",orderHistory.getOp_drop_latitude()+"");
                        Log.e("BOOKAGAIN-destinationLongitude",orderHistory.getOp_drop_longitude()+"");
                    }
                    Log.e("BOOKAGAIN-***************","*************");

                    activity.startActivity(i);

                }
            });

        }

    }

    @Override
    public int getItemCount() {
        if (historyData == null || historyData.size() == 0) {
            return 0;
        } else {
            if (totalRides > historyData.size()) {
                return historyData.size() + 1;
            } else {
                return historyData.size();
            }
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (isPositionFooter(position)) {
            return TYPE_FOOTER;
        }
        return TYPE_ITEM;
    }

    private boolean isPositionFooter(int position) {
        return position == historyData.size();
    }

    private com.inride.client.domain.models.rideHistory.Datum__1 getItem(int position) {
        if (isPositionFooter(position)) {
            return null;
        }
        return historyData.get(position);
    }


    public class ViewHolder extends RecyclerView.ViewHolder {
        public TextView textViewFromValue,
                textViewDetailsValue, textViewAmount, textViewStatus, textViewStatusValue;
        public ImageView imageViewProductType;
        public RelativeLayout relative;
        TextView tvBookAgain;

        public ViewHolder(View convertView, Activity context) {
            super(convertView);
            tvBookAgain = (TextView) convertView.findViewById(R.id.tvBookAgain);
            textViewStatusValue = (TextView) convertView.findViewById(R.id.textViewStatusValue);
            textViewFromValue = (TextView) convertView.findViewById(R.id.textViewFromValue);
            textViewDetailsValue = (TextView) convertView.findViewById(R.id.textViewDetailsValue);
            textViewAmount = (TextView) convertView.findViewById(R.id.textViewAmount);
            imageViewProductType = (ImageView) convertView.findViewById(R.id.imageViewProductType);
            relative = (RelativeLayout) convertView.findViewById(R.id.relative);
        }
    }


    public class ViewFooterHolder extends RecyclerView.ViewHolder {
        public LinearLayout relativeLayoutShowMore;
        public TextView textViewShowMore;

        public ViewFooterHolder(View convertView, Activity context) {
            super(convertView);
            relativeLayoutShowMore =   convertView.findViewById(R.id.relativeLayoutShowMore);
            textViewShowMore = (TextView) convertView.findViewById(R.id.textViewShowMore);
            textViewShowMore.setText(context.getResources().getString(R.string.show_more));
        }
    }



}
