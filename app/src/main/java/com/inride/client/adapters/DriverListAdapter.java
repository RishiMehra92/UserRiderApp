package com.inride.client.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.inride.client.Models.startbid.RideRequestDriverList;
import com.inride.client.R;
import com.inride.client.activity.StartBidActivity;
import com.inride.client.common.Preferences;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;


public class DriverListAdapter extends RecyclerView.Adapter<DriverListAdapter.HomePlaceHolder>{

    private Context context;
    private ArrayList<RideRequestDriverList> rideRequestDriverLists;

    public void addAll(ArrayList<RideRequestDriverList> rideRequestDriverListsUpdate){
        this.rideRequestDriverLists = rideRequestDriverListsUpdate;
        notifyDataSetChanged();
    }

    public DriverListAdapter(Context context,ArrayList<RideRequestDriverList> rideRequestDriverLists)  throws IllegalStateException{
        this.context = context;
        this.rideRequestDriverLists = rideRequestDriverLists;
    }

    public static class HomePlaceHolder extends RecyclerView.ViewHolder {

        TextView tvBrandName, tvDriverName,tvRating,tvPriceName,tvTime,tvDistance,txt_profiver;
        CircleImageView imageViewTab;
        TextView btnDeclined,btnAccept,btnLoading;
         ProgressBar btnAcceptProgress;
         FrameLayout frameAccept;


        RelativeLayout rr_provider;
        public HomePlaceHolder(View v) {
            super(v);
            tvBrandName = v.findViewById(R.id.tvBrandName);
            tvDriverName = v.findViewById(R.id.tvDriverName);
            imageViewTab = v.findViewById(R.id.imageViewTab);
            tvRating = v.findViewById(R.id.tvRating);
            tvPriceName = v.findViewById(R.id.tvPriceName);
            tvTime = v.findViewById(R.id.tvTime);
            tvDistance = v.findViewById(R.id.tvDistance);
            btnDeclined = v.findViewById(R.id.btnDeclined);
            btnAccept = v.findViewById(R.id.btnAccept);
             btnLoading = v.findViewById(R.id.btnLoading);
            rr_provider = v.findViewById(R.id.rr_provider);
            txt_profiver = v.findViewById(R.id.txt_profiver);
            btnAcceptProgress = v.findViewById(R.id.btnAcceptProgress);
            frameAccept = v.findViewById(R.id.frameAccept);
        }
    }


    @Override
    public HomePlaceHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_driver_request, parent, false);
        HomePlaceHolder vh = new HomePlaceHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull HomePlaceHolder holder, int position) {

        holder.tvBrandName.setText(rideRequestDriverLists.get(position).getModel());
        holder.tvDriverName.setText(rideRequestDriverLists.get(position).getDriverName()+" ("+rideRequestDriverLists.get(position).getTotal_ride_taken()+" "+context.getString(R.string.rides)+")");
        holder.tvRating.setText(rideRequestDriverLists.get(position).getRating()+"");
        holder.tvPriceName.setText(rideRequestDriverLists.get(position).getDriverFare()+" "+Preferences.get(context, Preferences.CURRENCY));
        holder.tvTime.setText(rideRequestDriverLists.get(position).getPickupTime());
        holder.tvDistance.setText(rideRequestDriverLists.get(position).getPickupDistance());
        holder.btnAcceptProgress.setMax(rideRequestDriverLists.get(position).getDriverTimer());

        if (rideRequestDriverLists.get(position).isSamePrice()){
            holder.tvPriceName.setTextColor(ContextCompat.getColor(context, R.color.green));
        }

        if(rideRequestDriverLists.get(position).getDriverImage() != null && !rideRequestDriverLists.get(position).getDriverImage().equals("")){
            Picasso.get()
                    .load(rideRequestDriverLists.get(position).getDriverImage())
                    .error(R.drawable.ic_driver)
                    .placeholder(R.drawable.ic_driver)
                    .into(holder.imageViewTab);
        }else{
            Picasso.get()
                    .load(R.drawable.ic_driver)
                    .error(R.drawable.ic_driver)
                    .placeholder(R.drawable.ic_driver)
                    .into(holder.imageViewTab);
        }

        if(rideRequestDriverLists.get(position).isAcceptclick()){
            holder.frameAccept.setVisibility(View.GONE);
            holder.btnLoading.setVisibility(View.VISIBLE);
        }else{
            holder.btnLoading.setVisibility(View.GONE);
            holder.frameAccept.setVisibility(View.VISIBLE);
        }

        holder.tvBrandName.setText(rideRequestDriverLists.get(position).getBrand()+"-"+rideRequestDriverLists.get(position).getModel());

        holder.btnAcceptProgress.setMax(rideRequestDriverLists.get(position).getDriverActualTimer());
        holder.btnAcceptProgress.setProgress(rideRequestDriverLists.get(position).getDriverTimer());


        if (rideRequestDriverLists.get(position).getProvider_name().equals("")){
            holder.rr_provider.setVisibility(View.GONE);
        }else{
            holder.rr_provider.setVisibility(View.VISIBLE);
            holder.txt_profiver.setText(context.getString(R.string.provided_by)+" "+rideRequestDriverLists.get(position).getProvider_name());

        }

        holder.btnDeclined.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try{
                    rideRequestDriverLists.get(position).setDriverTimer(0);
                    ((StartBidActivity)context).callDeclinedApi(rideRequestDriverLists.get(position).getDriverID(),rideRequestDriverLists.get(position).getDriverFare());
                }catch (Exception e){
                    Toast.makeText(context, context.getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
            }
        });

        holder.btnAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((StartBidActivity)context).callAcceptRide(rideRequestDriverLists.get(position).getDriverID(),rideRequestDriverLists.get(position).getDriverFare());
                rideRequestDriverLists.get(position).setAcceptclick(true);
                notifyDataSetChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        if(rideRequestDriverLists!= null){
            return rideRequestDriverLists.size();
        }
        return 0;

    }

    public ArrayList<RideRequestDriverList> getUpdatedDriverList(){
        return rideRequestDriverLists;
    }


}
