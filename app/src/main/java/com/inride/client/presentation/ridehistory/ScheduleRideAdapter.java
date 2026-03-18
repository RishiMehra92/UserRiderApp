package com.inride.client.presentation.ridehistory;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.inride.client.presentation.ridehistory.ScheduleRideDetailsActivityNew;
import com.squareup.picasso.Picasso;

import java.util.List;

import com.inride.client.R;

public class ScheduleRideAdapter extends RecyclerView.Adapter<ScheduleRideAdapter.MyViewHolder> {

    ScheduleRideAdapterInterface scheduleRideAdapterInterface;
    List<UpcomingRide> list;
    Context context;
    public ScheduleRideAdapter(Context context, List<UpcomingRide> list)
    {
        // this.scheduleRideAdapterInterface = scheduleRideAdapterInterface;
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_upcoming_ride,parent,false);

        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

            UpcomingRide m = list.get(position);
            Log.i("ScheduleRideAdapter","onBindViewHolder : "+m.getVehicleName());
            Log.i("ScheduleRideAdapter","onBindViewHolder : "+m.getStatus());
            Log.i("ScheduleRideAdapter","onBindViewHolder : "+m.getEngagementId());
            Log.i("ScheduleRideAdapter","onBindViewHolder : "+m.getEngagementId());
            holder.tv_date.setText(m.getPickUpTime());

            holder.tv_pickup_address.setText(m.getPickUpAddress());

            holder.tv_drop_address.setText(m.getDestinationAddress());
            holder.tv_vehicle_type.setText("Vehicle Type: "+m.getVehicleName());
            holder.tv_ride_status.setText(m.getRideStatus());
//new
            holder.textViewFromValue.setText(m.getPickUpAddress());
            holder.textViewDetailsValue.setText(m.getPickUpTime());
            holder.textViewStatusValue.setText(m.getStatus_text());
            if(m.getStatus_text() != null && m.getStatus_text().equals("Ride Scheduled"))
            {
                holder.iv_delete.setVisibility(View.VISIBLE);
            }else{
                holder.iv_delete.setVisibility(View.GONE);
            }

            holder.iv_delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    scheduleRideAdapterInterface.onClickDelete(m.getEngagementId());
                }
            });

            if (m.getScheduledIcon() != null && !m.getScheduledIcon().equals("")){
                Picasso.get()
                        .load(m.getScheduledIcon())
                        .error(R.drawable.ic_driver)
                        .placeholder(R.drawable.ic_driver)
                        .into(holder.imageViewProductType);
            }else{
                Picasso.get()
                        .load(m.getScheduledIcon())
                        .error(R.drawable.ic_car_white)
                        .placeholder(R.drawable.ic_car_white)
                        .into(holder.imageViewProductType);
            }




            holder.relative.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               Intent in = new Intent(context, ScheduleRideDetailsActivityNew.class);
                in.putExtra("pickup_id",m.getEngagementId());
                in.putExtra("latitude",m.getLatitude());
                in.putExtra("longitude",m.getLongitude());
                in.putExtra("op_drop_latitude",m.getOp_drop_latitude());
                in.putExtra("op_drop_longitude",m.getOp_drop_longitude());
                in.putExtra("pickup_location_address",m.getPickUpAddress());
                in.putExtra("drop_location_address",m.getPickUpAddress());
                in.putExtra("pickup_time",m.getPickUpTime());
                in.putExtra("vehical_type",m.getVehicleName());
                in.putExtra("status",m.getRideStatus());
                in.putExtra("fare",m.getFare());
                in.putExtra("driverName",m.getDriver_name());
                in.putExtra("vehicle_no",m.getVehicle_no());
                in.putExtra("color_text",m.getColor_text());
                in.putExtra("phone_no",m.getPhone_no());
                in.putExtra("brand",m.getBrand_text());
                in.putExtra("model",m.getModel_text());
                in.putExtra("dImage",m.getDriver_image());
                context.startActivity(in);

            }
        });


    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView tv_date,tv_pickup_address,tv_drop_address,tv_vehicle_type,tv_ride_status;
        TextView textViewFromValue,textViewDetailsValue,textViewStatusValue;
        ImageView iv_delete,imageViewProductType;
        RelativeLayout relative;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tv_date = itemView.findViewById(R.id.tv_date);
            tv_pickup_address = itemView.findViewById(R.id.tv_pickup_address);
            tv_drop_address = itemView.findViewById(R.id.tv_drop_address);
            tv_vehicle_type = itemView.findViewById(R.id.tv_vehicle_type);
            tv_ride_status = itemView.findViewById(R.id.tv_ride_status);
            iv_delete = itemView.findViewById(R.id.iv_delete);
            imageViewProductType = itemView.findViewById(R.id.imageViewProductType);
            textViewFromValue = itemView.findViewById(R.id.textViewFromValue);
            textViewDetailsValue = itemView.findViewById(R.id.textViewDetailsValue);
            textViewStatusValue = itemView.findViewById(R.id.textViewStatusValue);
            relative = itemView.findViewById(R.id.relative);

        }
    }
}

interface ScheduleRideAdapterInterface
{
    void onClickDelete(String pickup_id);
}
