package com.inride.client.adapters;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.inride.client.Models.regionfare.Region;
import com.inride.client.Models.settingModel.CityHourlyRate;
import com.inride.client.activity.HomeActivity;
import com.inride.client.common.MyBottomSheetDialog;
import com.inride.client.common.Preferences;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.inride.client.R;
import com.inride.client.Utils.DiscountedFareTextView;
import com.inride.client.Utils.MyApplication;
import com.inride.client.mydialog.DialogPopup;


public class VehiclesRegionAdapter extends RecyclerView.Adapter<VehiclesRegionAdapter.ViewHolder>  {

    private ArrayList<com.inride.client.Models.regionfare.Region> regions = new ArrayList<>();
    private ArrayList<com.inride.client.Models.regionfare.Region> Oldregions = new ArrayList<>();
    private ArrayList<com.inride.client.Models.regionfare.Region> Secondregions = new ArrayList<>();
    private boolean showRegionFares;
    Context mContext;
    String currency;
    boolean isScheduleON;
    private int buttonClick = 0;
    private FragmentManager fragmentManager;


    BottomSheetBehavior behaviorConfirm;
    VehiclesSecondRegionAdapter vehiclesSecondRegionAdapter;
    public VehiclesRegionAdapter(Context mContext,FragmentManager fragmentManager, ArrayList<com.inride.client.Models.regionfare.Region> regions, String currency , BottomSheetBehavior behaviorConfirm
            , ArrayList<com.inride.client.Models.regionfare.Region> Oldregions , ArrayList<com.inride.client.Models.regionfare.Region> Secondregions , VehiclesSecondRegionAdapter vehiclesSecondRegionAdapter ,boolean isScheduleON) {
        this.regions = regions;
        this.fragmentManager = fragmentManager;
        this.Oldregions = Oldregions;
        this.Secondregions = Secondregions;
        this.isScheduleON = isScheduleON;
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
            //((HomeActivity)mContext).changeTimeInMarkerRegion(regions,0);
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
           // ((HomeActivity)mContext).changeTimeInMarkerRegion(regions,0);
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

        com.inride.client.Models.regionfare.Region region;

        if (behaviorConfirm.getState() == BottomSheetBehavior.STATE_COLLAPSED) {
            region = regions.get(position);
        } else {
            region = Oldregions.get(position);
        }


        if(region.isHourly()){

            holder.relative.setVisibility(View.GONE);
            holder.relativeHourly.setVisibility(View.VISIBLE);
            Picasso.get()
                    .load(region.getImages().getHistoryIcon())
                    .placeholder(R.drawable.ic_car_white)
                    .into(holder.imageViewTabHourly);

            Picasso.get()
                    .load(region.getImages().getHistoryIcon())
                    .placeholder(R.drawable.ic_car_white)
                    .into(holder.imageViewTab_newHourly);

            holder.textViewVehicleNameHourly.setText(region.getRegionName());
            holder.tvSeatsValueHourly.setText(" "+region.getMaxPeople()+""+mContext.getString(R.string.seats));



            String finalFareString = checkHoursTimeDistance(regions.get(position));
            holder.tvVehicleFareHourly.setText(finalFareString);

            if(regions.get(position).getIsIncreaseDec() == 1){
                holder.tvHourlyText.setText(region.getHoury_fare_desc());
                holder.tvHourlyText.setTextColor(mContext.getColor(R.color.red));
            }else if(regions.get(position).getIsIncreaseDec() == 2){
                holder.tvHourlyText.setText(region.getMax_houry_error_message());
                holder.tvHourlyText.setTextColor(mContext.getColor(R.color.red));
            }else{
                holder.tvHourlyText.setText(region.getHoury_fare_desc());
                holder.tvHourlyText.setTextColor(mContext.getColor(R.color.black));
            }

            Double hourLyTime = checkTime(regions.get(position));

            holder.tvTimeHourly.setText(convertHoursToMinutesIfBelowOne(hourLyTime));

            if (!isScheduleON) {
                holder.imgTimeHourly.setVisibility(View.VISIBLE);
                holder.tvETAHourly.setVisibility(View.VISIBLE);
                if (region.isSelected()) {
                    // if (!isScheduleON) {
                    holder.tvSeatsValueHourly.setVisibility(View.VISIBLE);
                    holder.imgSeatHourly.setVisibility(View.VISIBLE);
                    if (region.getBusy()) {
                        holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_unselected));
                        holder.relative_Shedow.setVisibility(View.VISIBLE);
                    } else {
                        holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg_selected));
                        //}
                    }

                    Log.e("HEYYYY","INNNN");

                    ((HomeActivity)mContext).changeTimeInMarkerRegion("6",regions,position);

                }
                else {
                    // holder.tvSeatsValue.setVisibility(View.GONE);
                    //  holder.imgSeat.setVisibility(View.GONE);
                    holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg));
                    holder.relative_Shedow.setVisibility(View.GONE);
                }
                if (region.getBusy()) {
                    holder.tvSeatsValueHourly.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.tvVehicleFareHourly.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.textViewVehicleNameHourly.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    //  holder.imgTime.setVisibility(View.GONE);
                    holder.tvETAHourly.setText(mContext.getString(R.string.busy));
                    holder.imgTimeHourly.setImageResource(R.drawable.ic_grey_time_new);
                    //  holder.relative_Shedow.setVisibility(View.VISIBLE);
                    holder.imgSeatHourly.setImageResource(R.drawable.ic_seat_new);
                    //  holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_grey_filled));
                }
                else {
                    holder.imgTimeHourly.setVisibility(View.VISIBLE);
                    holder.tvETAHourly.setVisibility(View.VISIBLE);
                    holder.tvSeatsValueHourly.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.tvVehicleFareHourly.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.textViewVehicleNameHourly.setTextColor(mContext.getResources().getColor(R.color.black));


                    holder.tvETAHourly.setText(region.getNearestDriverEta() + " " + mContext.getResources().getString(R.string.min));
                    holder.relative_Shedow.setVisibility(View.GONE);
                    // holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_filled));
                    if (region.isSelected()) {
                        holder.relativeHourly.setBackground(mContext.getResources().getDrawable(R.drawable.vehicle_list_bg_selected));
                        holder.imgTimeHourly.setImageResource(R.drawable.ic_time_pink_new);
                        holder.imgSeatHourly.setImageResource(R.drawable.ic_people_new);

                    } else {
                        holder.imgTimeHourly.setImageResource(R.drawable.ic_grey_time_new);
                        holder.imgSeatHourly.setImageResource(R.drawable.ic_seat_new);
                        holder.imageViewTabHourly.setVisibility(View.VISIBLE);
                        holder.imageViewTab_newHourly.setVisibility(View.GONE);
                        holder.relativeHourly.setBackground(mContext.getResources().getDrawable(R.drawable.vehicle_list_bg));
                    }
                }

            }else{
                holder.imgTimeHourly.setVisibility(View.GONE);
                holder.tvETAHourly.setVisibility(View.GONE);
                if (region.isSelected()) {
                    holder.tvSeatsValueHourly.setVisibility(View.VISIBLE);
                    holder.imgSeatHourly.setVisibility(View.VISIBLE);
                    holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg_selected));
                    holder.imgTimeHourly.setImageResource(R.drawable.ic_time_pink_new);
                    holder.imgSeatHourly.setImageResource(R.drawable.ic_people_new);

                }
                else {
                    holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg));
                    holder.relative_Shedow.setVisibility(View.GONE);
                    holder.imgTimeHourly.setImageResource(R.drawable.ic_grey_time_new);
                    holder.imgSeatHourly.setImageResource(R.drawable.ic_seat_new);
                    holder.imageViewTabHourly.setVisibility(View.VISIBLE);
                    holder.imageViewTab_newHourly.setVisibility(View.GONE);
                }
            }

        }
        else{

            holder.relative.setVisibility(View.VISIBLE);
            holder.relativeHourly.setVisibility(View.GONE);

            Picasso.get()
                    .load(region.getImages().getHistoryIcon())
                    .placeholder(R.drawable.ic_car_white)
                    .into(holder.imageViewTab);

            Picasso.get()
                    .load(region.getImages().getHistoryIcon())
                    .placeholder(R.drawable.ic_car_white)
                    .into(holder.imageViewTab_new);

            holder.textViewVehicleName.setText(region.getRegionName());
            holder.tvSeatsValue.setText(" "+region.getMaxPeople()+""+mContext.getString(R.string.seats));

            int fare = (int) Math.round(region.getFare());
            if(region.getPromo_applied()!=0){
                int promofare = (int) Math.round(region.getAfter_promo_fare());
                holder.tvVehicleFareStrike.setVisibility(View.VISIBLE);
                holder.tvVehicleFareStrike.setText(currency + " " + fare);
                holder.tvVehicleFare.setText(currency + " " + promofare + "");

            }else{
                holder.tvVehicleFareStrike.setVisibility(View.GONE);
                holder.tvVehicleFare.setText(currency + " " + fare + "");
            }

            if (!isScheduleON) {
                holder.imgTime.setVisibility(View.VISIBLE);
                holder.tvETA.setVisibility(View.VISIBLE);
                if (region.isSelected()) {
                    // if (!isScheduleON) {
                    holder.tvSeatsValue.setVisibility(View.VISIBLE);
                    holder.imgSeat.setVisibility(View.VISIBLE);
                    if (region.getBusy()) {
                        holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_unselected));
                        holder.relative_Shedow.setVisibility(View.VISIBLE);
                    } else {
                        holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg_selected));
                        //}
                    }

                    Log.e("HEYYYY","INNNN");

                    ((HomeActivity)mContext).changeTimeInMarkerRegion("6",regions,position);

                } else {
                    // holder.tvSeatsValue.setVisibility(View.GONE);
                    //  holder.imgSeat.setVisibility(View.GONE);
                    holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg));
                    holder.relative_Shedow.setVisibility(View.GONE);
                }
                if (region.getBusy()) {
                    holder.tvSeatsValue.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.tvVehicleFare.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.textViewVehicleName.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    //  holder.imgTime.setVisibility(View.GONE);
                    holder.tvETA.setText(mContext.getString(R.string.busy));
                    holder.imgTime.setImageResource(R.drawable.ic_grey_time_new);
                    //  holder.relative_Shedow.setVisibility(View.VISIBLE);
                    holder.imgSeat.setImageResource(R.drawable.ic_seat_new);
                    //  holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_grey_filled));
                } else {
                    holder.imgTime.setVisibility(View.VISIBLE);
                    holder.tvETA.setVisibility(View.VISIBLE);
                    holder.tvSeatsValue.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.tvVehicleFare.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.textViewVehicleName.setTextColor(mContext.getResources().getColor(R.color.black));


                    holder.tvETA.setText(region.getNearestDriverEta() + " " + mContext.getResources().getString(R.string.min));
                    holder.relative_Shedow.setVisibility(View.GONE);
                    // holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_filled));
                    if (region.isSelected()) {
                        holder.txt_fareAdjustable.setVisibility(View.VISIBLE);
                        holder.relative.setBackground(mContext.getResources().getDrawable(R.drawable.vehicle_list_bg_selected));
                        holder.imgTime.setImageResource(R.drawable.ic_time_pink_new);
                        holder.imgSeat.setImageResource(R.drawable.ic_people_new);

                        Animation move = AnimationUtils.loadAnimation(mContext, R.anim.slide_in_left);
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

                    } else {
                        holder.txt_fareAdjustable.setVisibility(View.GONE);
                        holder.imgTime.setImageResource(R.drawable.ic_grey_time_new);
                        holder.imgSeat.setImageResource(R.drawable.ic_seat_new);
                        holder.imageViewTab.setVisibility(View.VISIBLE);
                        holder.imageViewTab_new.setVisibility(View.GONE);
                        holder.relative.setBackground(mContext.getResources().getDrawable(R.drawable.vehicle_list_bg));
                    }
                }

            }else{
                holder.imgTime.setVisibility(View.GONE);
                holder.tvETA.setVisibility(View.GONE);
                if (region.isSelected()) {
                    holder.tvSeatsValue.setVisibility(View.VISIBLE);
                    holder.imgSeat.setVisibility(View.VISIBLE);
                    holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg_selected));
                    holder.imgTime.setImageResource(R.drawable.ic_time_pink_new);
                    holder.imgSeat.setImageResource(R.drawable.ic_people_new);

                }
                else {
                    holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg));
                    holder.relative_Shedow.setVisibility(View.GONE);
                    holder.imgTime.setImageResource(R.drawable.ic_grey_time_new);
                    holder.imgSeat.setImageResource(R.drawable.ic_seat_new);
                    holder.imageViewTab.setVisibility(View.VISIBLE);
                    holder.imageViewTab_new.setVisibility(View.GONE);
                }

            }
        }


        holder.relIncrease.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(getHourlyRateSize(region) == (region.getHourlyPos()  + 1) ){
                    regions.get(position).setIsIncreaseDec(2);
                }else{
                    regions.get(position).setIsIncreaseDec(0);
                    int updatePos = regions.get(position).getHourlyPos() + 1;
                    regions.get(position).setHourlyPos(updatePos);
                }
                notifyDataSetChanged();
            }
        });

        holder.relDecrease.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(region.getHourlyPos() == 0){
                    regions.get(position).setIsIncreaseDec(1);
                }else{
                    regions.get(position).setIsIncreaseDec(0);
                    int updatePos = regions.get(position).getHourlyPos() - 1;
                    regions.get(position).setHourlyPos(updatePos);
                }
                notifyDataSetChanged();

            }
        });

         holder.relative.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getInstance().isOnline()) {
                    behaviorConfirm.setState(BottomSheetBehavior.STATE_COLLAPSED);

                    if(buttonClick == 0){
                        buttonClick = 2;
                    }if(buttonClick == 2){
                        buttonClick = 0;

                        //MyBottomSheetDialog bottomSheet = MyBottomSheetDialog.newInstance(region);
                        //bottomSheet.show(fragmentManager, "BottomSheet");

                    }else{
                        buttonClick = 0;
                    }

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
                                    ((HomeActivity)mContext).changeTimeInMarkerRegion("3",regions,position);
                                }
                            }, 400);

                        }else{
                            regions.remove(region);
                            regions.add(1, region);
                            notifyDataSetChanged();
                            ((HomeActivity)mContext).changeConfirmButtonName(regions.get(1).getRegionName());
                            ((HomeActivity)mContext).changeTimeInMarkerRegion("4",regions,1);
                        }
                        //  holder.txt_fareAdjustable.setVisibility(View.VISIBLE);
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
                }
                else {
                    DialogPopup.alertPopup(mContext, "", mContext.getString(R.string.connection_lost_desc));
                }

            }
        });
    }

    @Override
    public int getItemCount() {
        return  regions.size();
    }

    public com.inride.client.Models.regionfare.Region getSelectedRegion() {
        if(regions != null && regions.size()>0){
            for (int i = 0; i < regions.size(); i++) {
                if (regions.get(i).isSelected())
                    return regions.get(i);
            }
            return regions.get(0);
        }else{
            return new Region();
        }
    }



    static class ViewHolder extends RecyclerView.ViewHolder {
        public RelativeLayout relative;
        public ImageView imageViewTab;
        RelativeLayout relative_Shedow;
        public ImageView imageViewTab_new;
        public ImageView imageViewSelected;
        public TextView tvETA, textViewVehicleName, tvVehicleFare, tvOfferTag;
        public DiscountedFareTextView tvVehicleFareStrike;
        ImageView imgSeat,imgTime;
        TextView tvSeatsValue,txt_fareAdjustable;


        public RelativeLayout relativeHourly;
        public ImageView imageViewTabHourly;
         public ImageView imageViewTab_newHourly;
        public ImageView imageViewSelectedHourly;
        public TextView tvETAHourly, textViewVehicleNameHourly, tvVehicleFareHourly, tvOfferTagHourly;
        ImageView imgSeatHourly,imgTimeHourly;
        TextView tvSeatsValueHourly;
        TextView tvHourlyText;
        TextView tvTimeHourly;
        RelativeLayout relIncrease,relDecrease;



        public ViewHolder(View itemView) {
            super(itemView);
            txt_fareAdjustable =  itemView.findViewById(R.id.txt_fareAdjustable);
            imgSeat =  itemView.findViewById(R.id.imgSeat);
            imgTime =  itemView.findViewById(R.id.imgTime);
            tvSeatsValue =  itemView.findViewById(R.id.tvSeatsValue);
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


             imgSeatHourly =  itemView.findViewById(R.id.imgSeatHourly);
            imgTimeHourly =  itemView.findViewById(R.id.imgTimeHourly);
            tvSeatsValueHourly =  itemView.findViewById(R.id.tvSeatsValueHourly);
            relativeHourly = (RelativeLayout) itemView.findViewById(R.id.relativeHourly);
            imageViewTabHourly = (ImageView) itemView.findViewById(R.id.imageViewTabHourly);
            imageViewTab_newHourly = (ImageView) itemView.findViewById(R.id.imageViewTab_newHourly);
            imageViewSelectedHourly = (ImageView) itemView.findViewById(R.id.imageViewSelectedHourly);
            textViewVehicleNameHourly = (TextView) itemView.findViewById(R.id.textViewVehicleNameHourly);
            tvETAHourly = (TextView) itemView.findViewById(R.id.tvETAHourly);
            tvVehicleFareHourly = (TextView) itemView.findViewById(R.id.tvVehicleFareHourly);
            tvOfferTagHourly = (TextView) itemView.findViewById(R.id.tvOfferTagHourly);
            tvHourlyText = (TextView) itemView.findViewById(R.id.tvHourlyText);
            tvTimeHourly = (TextView) itemView.findViewById(R.id.tvTimeHourly);
            relIncrease =  itemView.findViewById(R.id.relIncrease);
            relDecrease =  itemView.findViewById(R.id.relDecrease);

        }
    }


    public String checkHoursTimeDistance(Region regionObj){
        ArrayList<CityHourlyRate> cityHourlyRates   = new ArrayList<>();
        Gson gsonList = new GsonBuilder().create();
        cityHourlyRates = gsonList.fromJson(Preferences.get(mContext,Preferences.HOURLY_LIST), new TypeToken<List<CityHourlyRate>>(){}.getType());

        String finalFare = "";
        if(cityHourlyRates != null && cityHourlyRates.size()>0){
            for (int i=0;i<cityHourlyRates.size();i++){
                if(Objects.equals(cityHourlyRates.get(i).getRegionId(), regionObj.getRegionId())){
                    if(cityHourlyRates.get(i).getHourlyRate() !=  null && cityHourlyRates.get(i).getHourlyRate().size() > 0){
                        for (int j=0;i<cityHourlyRates.get(i).getHourlyRate().size();j++){
                            if(regionObj.getHourlyPos() == j){
                                String getFare = cityHourlyRates.get(i).getHourlyRate().get(j).getFare()+" "+currency+" • "+convertHoursToMinutesIfBelowOne(cityHourlyRates.get(i).getHourlyRate().get(j).getHours())+" • "+cityHourlyRates.get(i).getHourlyRate().get(j).getMaxDistance()+" KMS";
                                return  getFare;
                            }
                        }
                    }
                    break;
                }
            }
        }
        return  finalFare;

    }


    public Double checkTime(Region regionObj){
        ArrayList<CityHourlyRate> cityHourlyRates   = new ArrayList<>();
        Gson gsonList = new GsonBuilder().create();
        cityHourlyRates = gsonList.fromJson(Preferences.get(mContext,Preferences.HOURLY_LIST), new TypeToken<List<CityHourlyRate>>(){}.getType());

        Double finalFare = 0.0;
        if(cityHourlyRates != null && cityHourlyRates.size()>0){
            for (int i=0;i<cityHourlyRates.size();i++){
                if(Objects.equals(cityHourlyRates.get(i).getRegionId(), regionObj.getRegionId())){
                    if(cityHourlyRates.get(i).getHourlyRate() !=  null && cityHourlyRates.get(i).getHourlyRate().size() > 0){
                        for (int j=0; j < cityHourlyRates.get(i).getHourlyRate().size();j++){
                            if(regionObj.getHourlyPos() == j) {
                                Double getHoursInDec = cityHourlyRates.get(i).getHourlyRate().get(j).getHours();
                                regionObj.setSlot_hour(String.valueOf(getHoursInDec));
                                regionObj.setSlot_fare(String.valueOf(cityHourlyRates.get(i).getHourlyRate().get(j).getFare()));
                                regionObj.setSlot_matched(cityHourlyRates.get(i).getHourlyRate().get(j).getRegionId());
                                return getHoursInDec;
                            }
                        }
                    }
                    break;
                }
            }
        }
        return  finalFare;

    }



    public int getHourlyRateSize(Region regionObj){
        ArrayList<CityHourlyRate> cityHourlyRates   = new ArrayList<>();
        Gson gsonList = new GsonBuilder().create();
        cityHourlyRates = gsonList.fromJson(Preferences.get(mContext,Preferences.HOURLY_LIST), new TypeToken<List<CityHourlyRate>>(){}.getType());

        String finalFare = "";
        if(cityHourlyRates != null && cityHourlyRates.size()>0){
            for (int i=0;i<cityHourlyRates.size();i++){
                if(Objects.equals(cityHourlyRates.get(i).getRegionId(), regionObj.getRegionId())){
                    return  cityHourlyRates.get(i).getHourlyRate().size();
                }
            }
        }
        return  0;
    }

    public String convertHoursToMinutesIfBelowOne(double hours) {
        if (hours < 1.0) {
            int minutes = (int)(hours * 60);
            return minutes + " MIN";
        } else {
            return hours + " HRS";
        }
    }

}
