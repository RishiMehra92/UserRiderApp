package com.inride.android.adapters;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.TypeEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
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

import com.google.maps.android.projection.Point;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import com.inride.android.R;
import com.inride.android.Utils.DiscountedFareTextView;
import com.inride.android.Utils.MyApplication;
import com.inride.android.activity.FindADriverActivity;
import com.inride.android.mydialog.DialogPopup;


public class VehiclesRegionAdapter extends RecyclerView.Adapter<VehiclesRegionAdapter.ViewHolder>  {

    private ArrayList<com.inride.android.Models.regionfare.Region> regions = new ArrayList<>();
    private boolean showRegionFares;
    Context mContext;
    String currency;

    public VehiclesRegionAdapter(Context mContext, ArrayList<com.inride.android.Models.regionfare.Region> regions,String currency ) {
        this.regions = regions;
        if(regions != null && regions.size()>0){
            for (int i=0; i<regions.size();i++){
                if(i==0){
                    regions.get(i).setSelected(true);
                }else{
                    regions.get(i).setSelected(false);
                }
            }
            ((FindADriverActivity)mContext).changeConfirmButtonName(regions.get(0).getRegionName());
        }
        this.mContext = mContext;
        this.currency = currency;
    }


    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = null;
        v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_vehicle_region, parent, false);
        return new ViewHolder(v);
    }


    @Override
    public void onBindViewHolder(VehiclesRegionAdapter.ViewHolder holder, int position) {

        com.inride.android.Models.regionfare.Region region = regions.get(position);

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

        holder.tvETA.setText(region.getRideTime() + " " + mContext.getResources().getString(R.string.min));


        holder.tvVehicleFare.setText(currency+" "+region.getMinFare()+"");

        if (region.isSelected()) {
            holder.relOfferFare.setVisibility(View.VISIBLE);
            holder.relative.setBackground(mContext.getResources().getDrawable(R.drawable.vehicle_list_bg_selected));
            holder.imgTime.setImageResource(R.drawable.ic_time_pink_new);
            holder.imgSeat.setImageResource(R.drawable.ic_people_new);

            AnimatorSet animSetXY = new AnimatorSet();


//            Animation animation = new TranslateAnimation(0, 300,-0, -300);
//            animation.setDuration(2000);
//            animation.setFillAfter(true);
//            holder.imageViewTab.startAnimation(animation);
//            holder.imageViewTab.setVisibility(0);


            Animation move = AnimationUtils.loadAnimation(mContext,R.anim.slide_in_left);
            move.setAnimationListener(new Animation.AnimationListener() {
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
            });
            holder.imageViewTab.startAnimation(move);

        }
        else {
            holder.imgTime.setImageResource(R.drawable.ic_grey_time_new);
            holder.imgSeat.setImageResource(R.drawable.ic_seat_new);
            holder.relOfferFare.setVisibility(View.GONE);
            holder.imageViewTab.setVisibility(View.VISIBLE);
            holder.imageViewTab_new.setVisibility(View.GONE);
            holder.relative.setBackground(mContext.getResources().getDrawable(R.drawable.vehicle_list_bg));


        }


        holder.relative.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getInstance().isOnline()) {
                    if (region.isSelected()) {
                        // estimateDialog.show(mContext, regions.get(position));
                    } else {
                        for (int i = 0; i < regions.size(); i++) {
                            regions.get(i).setSelected(false);
                        }

                        region.setSelected(true);
                        ((FindADriverActivity)mContext).changeConfirmButtonName(regions.get(position).getRegionName());
                        notifyDataSetChanged();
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
                ((FindADriverActivity)mContext).openOfferFareDialog(regions.get(position),currency);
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
        RelativeLayout relOfferFare;
        public ImageView imageViewTab_new;
        public ImageView imageViewSelected;
        public TextView tvETA, textViewVehicleName, tvVehicleFare, tvOfferTag;
        public DiscountedFareTextView tvVehicleFareStrike;
        public RelativeLayout relativeIn;
        ImageView imgSeat,imgTime;
        TextView tvSeatsValue;


        public ViewHolder(View itemView) {
            super(itemView);
            imgSeat =  itemView.findViewById(R.id.imgSeat);
            imgTime =  itemView.findViewById(R.id.imgTime);
            tvSeatsValue =  itemView.findViewById(R.id.tvSeatsValue);
            relOfferFare =  itemView.findViewById(R.id.relOfferFare);
            relative = (RelativeLayout) itemView.findViewById(R.id.relative);
            imageViewTab = (ImageView) itemView.findViewById(R.id.imageViewTab);
            imageViewTab_new = (ImageView) itemView.findViewById(R.id.imageViewTab_new);
            imageViewSelected = (ImageView) itemView.findViewById(R.id.imageViewSelected);
            textViewVehicleName = (TextView) itemView.findViewById(R.id.textViewVehicleName);
            tvETA = (TextView) itemView.findViewById(R.id.tvETA);
            tvVehicleFare = (TextView) itemView.findViewById(R.id.tvVehicleFare);
            tvOfferTag = (TextView) itemView.findViewById(R.id.tvOfferTag);
            tvVehicleFareStrike = (DiscountedFareTextView) itemView.findViewById(R.id.tvVehicleFareStrike);
            relativeIn = itemView.findViewById(R.id.relativeIn);

        }
    }

}
