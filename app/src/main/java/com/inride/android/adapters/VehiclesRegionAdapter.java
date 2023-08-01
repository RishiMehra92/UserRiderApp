package com.inride.android.adapters;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.TypeEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.maps.android.projection.Point;
import com.inride.android.Models.regionfare.Region;
import com.inride.android.activity.HomeActivity;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

import com.inride.android.R;
import com.inride.android.Utils.DiscountedFareTextView;
import com.inride.android.Utils.MyApplication;
import com.inride.android.mydialog.DialogPopup;


public class VehiclesRegionAdapter extends RecyclerView.Adapter<VehiclesRegionAdapter.ViewHolder>  {

    private ArrayList<com.inride.android.Models.regionfare.Region> regions = new ArrayList<>();
    private ArrayList<com.inride.android.Models.regionfare.Region> Oldregions = new ArrayList<>();
    private ArrayList<com.inride.android.Models.regionfare.Region> Secondregions = new ArrayList<>();
    private boolean showRegionFares;
    Context mContext;
    String currency;
    BottomSheetBehavior behaviorConfirm;
    VehiclesSecondRegionAdapter vehiclesSecondRegionAdapter;
    public VehiclesRegionAdapter(Context mContext, ArrayList<com.inride.android.Models.regionfare.Region> regions, String currency , BottomSheetBehavior behaviorConfirm
            ,ArrayList<com.inride.android.Models.regionfare.Region> Oldregions ,ArrayList<com.inride.android.Models.regionfare.Region> Secondregions ,VehiclesSecondRegionAdapter vehiclesSecondRegionAdapter ) {
        this.regions = regions;
        this.Oldregions = Oldregions;
        this.Secondregions = Secondregions;
        this.vehiclesSecondRegionAdapter = vehiclesSecondRegionAdapter;
        if(regions != null && regions.size()>0){
            for (int i=0; i<regions.size();i++){
                if(i==0){
                    regions.get(i).setSelected(true);
                }else{
                    regions.get(i).setSelected(false);
                }
                if(regions.get(i).getNearestDriverEta()==0){
                    regions.get(i).setBusy(true);
                }else{
                    regions.get(i).setBusy(false);
                }
            }
            ((HomeActivity)mContext).changeConfirmButtonName(regions.get(0).getRegionName());
            ((HomeActivity)mContext).changeTimeInMarkerRegion(regions,0);
        }

        if(Oldregions != null && Oldregions.size()>0){
            for (int i=0; i<Oldregions.size();i++){
                if(i==0){
                    Oldregions.get(i).setSelected(true);
                }else{
                    Oldregions.get(i).setSelected(false);
                }
                if(Oldregions.get(i).getNearestDriverEta()==0){
                    Oldregions.get(i).setBusy(true);
                }else{
                    Oldregions.get(i).setBusy(false);
                }
            }
            ((HomeActivity)mContext).changeConfirmButtonName(regions.get(0).getRegionName());
            ((HomeActivity)mContext).changeTimeInMarkerRegion(regions,0);
        }
        this.mContext = mContext;
        this.currency = currency;
        this.behaviorConfirm = behaviorConfirm;
    }


    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = null;
        v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_vehicle_region, parent, false);
        return new ViewHolder(v);
    }


    @Override
    public void onBindViewHolder(VehiclesRegionAdapter.ViewHolder holder, int position) {

        com.inride.android.Models.regionfare.Region region ;

        if (behaviorConfirm.getState()==BottomSheetBehavior.STATE_COLLAPSED){
            region = regions.get(position);
        }else {
            region = Oldregions.get(position);
        }



        Picasso.get()
                .load(region.getImages().getHistoryIcon())
                .placeholder(R.drawable.ic_car_white)
                .into(holder.imageViewTab);

        Picasso.get()
                .load(region.getImages().getHistoryIcon())
                .placeholder(R.drawable.ic_car_white)
                .into(holder.imageViewTab_new);

        holder.textViewVehicleName.setText(region.getRegionName());
        holder.tvSeatsValue.setText(region.getMaxPeople()+" People");

        holder.tvVehicleFare.setText(currency+" "+region.getMinFare()+"");



        if (region.isSelected()) {
            holder.tvSeatsValue.setVisibility(View.VISIBLE);
            holder.imgSeat.setVisibility(View.VISIBLE);
            if (region.getBusy()) {
                holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_unselected));
                holder.relative_Shedow.setVisibility(View.VISIBLE);
            }else{
                holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg_selected));
            }
            //  holder.relOfferFare.setVisibility(View.VISIBLE);
        } else {
            // holder.tvSeatsValue.setVisibility(View.GONE);
            //  holder.imgSeat.setVisibility(View.GONE);
            holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg));
            holder.relative_Shedow.setVisibility(View.GONE);

            //   holder.relOfferFare.setVisibility(View.GONE);
        }


        if (region.getBusy()) {
            holder.tvSeatsValue.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
            holder.tvVehicleFare.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
            holder.textViewVehicleName.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
            //  holder.imgTime.setVisibility(View.GONE);
            holder.tvETA.setText("Busy");
            holder.imgTime.setImageResource(R.drawable.ic_grey_time_new);
            //  holder.relative_Shedow.setVisibility(View.VISIBLE);
            holder.imgSeat.setImageResource(R.drawable.ic_seat_new);
            //  holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_grey_filled));
        } else {

            holder.tvSeatsValue.setTextColor(mContext.getResources().getColor(R.color.black));
            holder.tvVehicleFare.setTextColor(mContext.getResources().getColor(R.color.black));
            holder.textViewVehicleName.setTextColor(mContext.getResources().getColor(R.color.black));
            holder.imgTime.setVisibility(View.VISIBLE);
            holder.tvETA.setText(region.getNearestDriverEta() + " " + mContext.getResources().getString(R.string.min));
            holder.relative_Shedow.setVisibility(View.GONE);
            // holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_filled));
            if (region.isSelected()) {
                holder.relative.setBackground(mContext.getResources().getDrawable(R.drawable.vehicle_list_bg_selected));
                holder.imgTime.setImageResource(R.drawable.ic_time_pink_new);
                holder.imgSeat.setImageResource(R.drawable.ic_people_new);

                Animation move = AnimationUtils.loadAnimation(mContext,R.anim.slide_in_left);
               /* move.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {
                        holder.imageViewTab_new.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        // holder.imageViewTab_new.setVisibility(View.VISIBLE);
                        holder.imageViewTab.setVisibility(View.GONE);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {

                    }
                });*/
                //  holder.imageViewTab.startAnimation(move);

            }
            else {
                holder.imgTime.setImageResource(R.drawable.ic_grey_time_new);
                holder.imgSeat.setImageResource(R.drawable.ic_seat_new);
                holder.imageViewTab.setVisibility(View.VISIBLE);
                holder.imageViewTab_new.setVisibility(View.GONE);
                holder.relative.setBackground(mContext.getResources().getDrawable(R.drawable.vehicle_list_bg));
            }
        }


        holder.relative.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getInstance().isOnline()) {
                    behaviorConfirm.setState(BottomSheetBehavior.STATE_COLLAPSED);
                    if (region.isSelected()) {
                        // estimateDialog.show(mContext, regions.get(position));
                    } else {
                        for (int i = 0; i < regions.size(); i++) {
                            regions.get(i).setSelected(false);
                        }

                        region.setSelected(true);

                        if (position==0){

                            regions.clear();
                            regions.addAll(Oldregions);


                            final Handler handler = new Handler(Looper.getMainLooper());
                            handler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    ((HomeActivity)mContext).changeConfirmButtonName(regions.get(position).getRegionName());
                                    ((HomeActivity)mContext).changeTimeInMarkerRegion(regions,position);
                                }
                            }, 400);



                        }else{
                            regions.remove(region);
                            regions.add(1, region);
                            notifyDataSetChanged();
                            ((HomeActivity)mContext).changeConfirmButtonName(regions.get(1).getRegionName());
                            ((HomeActivity)mContext).changeTimeInMarkerRegion(regions,1);
                        }

                        notifyDataSetChanged();

                        Secondregions.clear();
                        Secondregions.addAll(regions);
                        final Handler handler = new Handler(Looper.getMainLooper());
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                vehiclesSecondRegionAdapter.notifyDataSetChanged();
                            }
                        }, 200);


                    }
                    Log.e("clicked main button", "----------");
                } else {
                    DialogPopup.alertPopup(mContext, "", mContext.getString(R.string.connection_lost_desc));
                }

            }
        });

        holder.relOfferFare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!region.getBusy()){
                   // ((HomeActivity)mContext).openOfferFareDialog(regions.get(position),currency);
                    ((HomeActivity)mContext). showBottomSheetDialog(regions.get(position),currency);
                }

            }
        });
    }





    @Override
    public int getItemCount() {
        return  regions.size();
    }

    public com.inride.android.Models.regionfare.Region getSelectedRegion() {
        if(regions != null && regions.size()>0){
            for (int i = 0; i < regions.size(); i++) {
                if (regions.get(i).isSelected())
                    return regions.get(i);
            }
            return regions.get(0);
        }else{
            return regions.get(0);
        }
    }



    static class ViewHolder extends RecyclerView.ViewHolder {
        public RelativeLayout relative;
        public ImageView imageViewTab;
        RelativeLayout relOfferFare,relative_Shedow;
        public ImageView imageViewTab_new;
        public ImageView imageViewSelected;
        public TextView tvETA, textViewVehicleName, tvVehicleFare, tvOfferTag;
        public DiscountedFareTextView tvVehicleFareStrike;
        ImageView imgSeat,imgTime;
        TextView tvSeatsValue;


        public ViewHolder(View itemView) {
            super(itemView);
            imgSeat =  itemView.findViewById(R.id.imgSeat);
            imgTime =  itemView.findViewById(R.id.imgTime);
            tvSeatsValue =  itemView.findViewById(R.id.tvSeatsValue);
            relOfferFare =  itemView.findViewById(R.id.relOfferFare);
            relative = (RelativeLayout) itemView.findViewById(R.id.relative);
            relative_Shedow = (RelativeLayout) itemView.findViewById(R.id.relative_Shedow);
            imageViewTab = (ImageView) itemView.findViewById(R.id.imageViewTab);
            imageViewTab_new = (ImageView) itemView.findViewById(R.id.imageViewTab_new);
            imageViewSelected = (ImageView) itemView.findViewById(R.id.imageViewSelected);
            textViewVehicleName = (TextView) itemView.findViewById(R.id.textViewVehicleName);
            tvETA = (TextView) itemView.findViewById(R.id.tvETA);
            tvVehicleFare = (TextView) itemView.findViewById(R.id.tvVehicleFare);
            tvOfferTag = (TextView) itemView.findViewById(R.id.tvOfferTag);
            tvVehicleFareStrike = (DiscountedFareTextView) itemView.findViewById(R.id.tvVehicleFareStrike);

        }
    }

}
