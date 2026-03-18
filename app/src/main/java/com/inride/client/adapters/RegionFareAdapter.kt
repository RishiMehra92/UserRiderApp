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

import com.inride.client.Models.regionfare.RegionDetail;
import com.inride.client.R;
import com.inride.client.activity.NotificationImageActivity;
import com.inride.client.responseModel.notification.Datum;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class RegionFareAdapter extends RecyclerView.Adapter<RegionFareAdapter.ViewHolder> {


    private Context context;
    private ArrayList<RegionDetail> regionDetails;
    int toalRides = 0;

    public RegionFareAdapter(Context context, ArrayList<RegionDetail> regionDetails) {
        this.context = context;
        this.regionDetails = regionDetails;

     }



    @Override
    public RegionFareAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bottom_region, parent, false);
        return new ViewHolder(v, context);

    }


    @Override
    public void onBindViewHolder(ViewHolder viewholder, int position) {
        RegionDetail regionDetail = regionDetails.get(position);
        viewholder.tvKey.setText(regionDetail.getKey());
        viewholder.tvValue.setText(regionDetail.getValue());
    }

    @Override
    public int getItemCount() {
        return regionDetails.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvKey,tvValue;

        public ViewHolder(View convertView, Context context) {
            super(convertView);
            tvValue = (TextView) itemView.findViewById(R.id.tvValue);
            tvKey = (TextView) itemView.findViewById(R.id.tvKey);
        }
    }


}
