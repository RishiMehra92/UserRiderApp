package com.inride.client.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ImageSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.content.res.AppCompatResources;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.inride.client.Models.regionfare.Region;
import com.inride.client.Models.settingModel.CityHourlyRate;
import com.inride.client.presentation.home.HomeActivity;
import com.inride.client.activity.OfferYourFareActivity;
import com.inride.client.common.MyBottomSheetDialog;
import com.inride.client.common.Preferences;
import com.squareup.picasso.Picasso;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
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
        this.mContext = mContext;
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

               int se =  setSelectedHour(regions.get(i));
                regions.get(i).setHourlyPos(se);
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

                int se =  setSelectedHour(Oldregions.get(i));
                Oldregions.get(i).setHourlyPos(se);
            }
            ((HomeActivity)mContext).changeConfirmButtonName(Oldregions.get(0).getRegionName());
           // ((HomeActivity)mContext).changeTimeInMarkerRegion(regions,0);
        }
        this.currency = currency;
        this.behaviorConfirm = behaviorConfirm;
    }

    public Integer setSelectedHour(Region regionObj){
        ArrayList<CityHourlyRate> cityHourlyRates   = new ArrayList<>();
        Gson gsonList = new GsonBuilder().create();
        cityHourlyRates = gsonList.fromJson(Preferences.get(mContext,Preferences.HOURLY_LIST), new TypeToken<List<CityHourlyRate>>(){}.getType());

        String finalFare = "";
        if(cityHourlyRates != null && cityHourlyRates.size()>0){
            for (int i=0;i<cityHourlyRates.size();i++){
                if(Objects.equals(cityHourlyRates.get(i).getRegionId(), regionObj.getRegionId())){
                    if(cityHourlyRates.get(i).getHourlyRate() !=  null && cityHourlyRates.get(i).getHourlyRate().size() > 0){
                        for (int j=0; j < cityHourlyRates.get(i).getHourlyRate().size();j++){
                            if(Objects.equals(regionObj.getSlot_matched(), cityHourlyRates.get(i).getHourlyRate().get(j).getId())){
                                Log.e("SlotMatchID",regionObj.getSlot_matched()+","+cityHourlyRates.get(i).getHourlyRate().get(j).getId()+","+j);
                                return  j;
                            }
                        }
                    }
                }
            }
        }
        return  0;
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
                    .load(region.getImage_houry())
                    .placeholder(R.drawable.ic_car_white)
                    .into(holder.imageViewTabHourly);

            Picasso.get()
                    .load(region.getImage_houry())
                    .placeholder(R.drawable.ic_car_white)
                    .into(holder.imageViewTab_newHourly);

            holder.textViewVehicleNameHourly.setText(region.getRegionName());
            holder.tvSeatsValueHourly.setText(" "+region.getMaxPeople());



            if(currency.equalsIgnoreCase("SAR")){
                Drawable drawable = AppCompatResources.getDrawable(mContext, R.drawable.saudi_riyal_symbol); // SVG supported
                if (drawable != null) {
                    int width = 37;  // your desired width in pixels
                    int height = 40; // your desired height in pixels
                    drawable.setBounds(0, 0, width, height); // set custom size
                    SpannableStringBuilder finalFareString = priceWithImage(regions.get(position),drawable);
                    holder.tvVehicleFareHourly.setText(finalFareString, TextView.BufferType.SPANNABLE);
                }
            }else{
                String finalFareString = checkHoursTimeDistance(regions.get(position));
                holder.tvVehicleFareHourly.setText(finalFareString);
            }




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
                    holder.relDecrease.setAlpha(0.5F);
                    holder.relIncrease.setAlpha(0.5F);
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
                    holder.relDecrease.setAlpha(1F);
                    holder.relIncrease.setAlpha(1F);
                    holder.imgTimeHourly.setVisibility(View.VISIBLE);
                    holder.tvETAHourly.setVisibility(View.VISIBLE);
                    holder.tvSeatsValueHourly.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.tvVehicleFareHourly.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.textViewVehicleNameHourly.setTextColor(mContext.getResources().getColor(R.color.black));


                    holder.tvETAHourly.setText(region.getNearestDriverEta() + " " + mContext.getResources().getString(R.string.min)+" "+mContext.getResources().getString(R.string.away));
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

            int fare = (int) Math.round(region.getFare());
            if(region.getPromo_applied()!=0){
                int promofare = (int) Math.round(region.getAfter_promo_fare());
                holder.tvVehicleFareStrike.setVisibility(View.VISIBLE);
                holder.txt_fareAdjustable.setVisibility(View.GONE);


                if(currency.equalsIgnoreCase("SAR")){
                    Drawable drawable = AppCompatResources.getDrawable(mContext, R.drawable.saudi_riyal_symbol); // SVG supported
                    if (drawable != null) {
                        int width = 37;  // your desired width in pixels
                        int height = 40; // your desired height in pixels
                        drawable.setBounds(0, 0, width, height); // set custom size

                        SpannableStringBuilder ssb = new SpannableStringBuilder();
                        int start = ssb.length();
                        ssb.append(" "); // Important: add space first
                        int end = ssb.length();

                        ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_CENTER);
                        ssb.setSpan(imageSpan, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                        ssb.append("  "); // This space will be replaced with the image
                        ssb.append(fare+" ");

                        holder.tvVehicleFareStrike.setText(ssb, TextView.BufferType.SPANNABLE);

                        SpannableStringBuilder ssbPromo = new SpannableStringBuilder();
                        int startPromo = ssbPromo.length();
                        ssbPromo.append(" "); // Important: add space first
                        int endPromo = ssbPromo.length();

                        ssbPromo.setSpan(imageSpan, startPromo, endPromo, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                        ssbPromo.append("  "); // This space will be replaced with the image
                        ssbPromo.append(promofare+" ");

                        holder.tvVehicleFare.setText(ssbPromo, TextView.BufferType.SPANNABLE);
                    }
                }
                else{
                    holder.tvVehicleFareStrike.setText(currency + " " + fare);
                    holder.tvVehicleFare.setText(currency + " " + promofare + "");
                }
            }
            else{
                holder.tvVehicleFareStrike.setVisibility(View.GONE);
                holder.txt_fareAdjustable.setVisibility(View.VISIBLE);

                if(currency.equalsIgnoreCase("SAR")){
                    Drawable drawable = AppCompatResources.getDrawable(mContext, R.drawable.saudi_riyal_symbol); // SVG supported
                    if (drawable != null) {
                        int width = 37;  // your desired width in pixels
                        int height = 40; // your desired height in pixels
                        drawable.setBounds(0, 0, width, height); // set custom size

                        SpannableStringBuilder ssb = new SpannableStringBuilder();
                        int start = ssb.length();
                        ssb.append(" "); // Important: add space first
                        int end = ssb.length();

                        ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_CENTER);
                        ssb.setSpan(imageSpan, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                        ssb.append(" ");
                        ssb.append(fare+" ");

                        holder.tvVehicleFare.setText(ssb, TextView.BufferType.SPANNABLE);
                    }

                }else{
                    holder.tvVehicleFare.setText(currency + " " + fare + "");
                }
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

                    ((HomeActivity)mContext).changeTimeInMarkerRegion("6",regions,position);

                }
                else {
                    // holder.tvSeatsValue.setVisibility(View.GONE);
                    //  holder.imgSeat.setVisibility(View.GONE);
                    holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg));
                    holder.relative_Shedow.setVisibility(View.GONE);
                }


                if (region.getBusy()) {

                    holder.tvSeatsValue.setText(region.getMaxPeople()+"");
                    holder.imgInfo.setAlpha(0.5f);

                    holder.txt_fareAdjustable.setTextColor(mContext.getColor(R.color.greyText));
                    holder.txt_fareAdjustable.setBackground(mContext.getDrawable(R.drawable.button_capsule_gray));


                    holder.tvSeatsValue.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.tvVehicleFare.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.textViewVehicleName.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.tvETA.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    //  holder.imgTime.setVisibility(View.GONE);
                    holder.tvETA.setText(mContext.getString(R.string.busy));
                    holder.imgTime.setImageResource(R.drawable.ic_grey_time_new);
                    //  holder.relative_Shedow.setVisibility(View.VISIBLE);
                    holder.imgSeat.setImageResource(R.drawable.ic_seat_new);
                    //  holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_grey_filled));
                } else {

                    int timeToReachCustomer = 0;
                    int timeToReachDestination = 0;

                    timeToReachCustomer = regions.get(position).getNearestDriverEta();
                    timeToReachDestination = regions.get(position).getRideTime();

                    Calendar currentTimeNow = Calendar.getInstance();
                    System.out.println("Current time now : " + currentTimeNow.getTime());
                    currentTimeNow.add(Calendar.MINUTE, (timeToReachCustomer+timeToReachDestination) );
                    Date tenMinsFromNow = currentTimeNow.getTime();
                    SimpleDateFormat sdf = new SimpleDateFormat("hh:mm", Locale.getDefault());
                    String currentDateandTime = sdf.format(tenMinsFromNow);

                    holder.tvSeatsValue.setText(region.getMaxPeople()+" • "+mContext.getString(R.string.arrived_by)+" "+currentDateandTime);

                    holder.imgInfo.setAlpha(1.0f);
                    holder.txt_fareAdjustable.setTextColor(mContext.getColor(R.color.white));
                    holder.txt_fareAdjustable.setBackground(mContext.getDrawable(R.drawable.button_capsule));

                    holder.imgTime.setVisibility(View.VISIBLE);
                    holder.tvETA.setVisibility(View.VISIBLE);

                    holder.tvSeatsValue.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.tvVehicleFare.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.textViewVehicleName.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.tvETA.setTextColor(mContext.getResources().getColor(R.color.black));


                    holder.tvETA.setText(region.getNearestDriverEta() + " " + mContext.getResources().getString(R.string.min)+" "+mContext.getString(R.string.away));
                    holder.relative_Shedow.setVisibility(View.GONE);
                    // holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_filled));
                    if (region.isSelected()) {
                        if(region.getPromo_applied()!=0){
                            holder.txt_fareAdjustable.setVisibility(View.GONE);
                        }else{
                            holder.txt_fareAdjustable.setVisibility(View.VISIBLE);
                        }
                        holder.relative.setBackground(mContext.getResources().getDrawable(R.drawable.vehicle_list_bg_selected));
                        holder.imgTime.setImageResource(R.drawable.ic_time_pink_new);
                        holder.imgSeat.setImageResource(R.drawable.ic_people_new);

                    } else {

                        holder.txt_fareAdjustable.setVisibility(View.VISIBLE);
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
                if(!region.getBusy()){
                    if(getHourlyRateSize(region) == (region.getHourlyPos()  + 1) ){
                        regions.get(position).setIsIncreaseDec(2);
                    }else{
                        regions.get(position).setIsIncreaseDec(0);
                        int updatePos = regions.get(position).getHourlyPos() + 1;
                        regions.get(position).setHourlyPos(updatePos);
                    }
                    notifyDataSetChanged();
                }
            }
        });

        holder.relDecrease.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!region.getBusy()){
                    if(region.getHourlyPos() == setSelectedHour(region)){
                        regions.get(position).setIsIncreaseDec(1);
                    }else{
                        regions.get(position).setIsIncreaseDec(0);
                        int updatePos = regions.get(position).getHourlyPos() - 1;
                        regions.get(position).setHourlyPos(updatePos);
                    }
                    notifyDataSetChanged();
                }
            }
        });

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

         holder.relativeHourly.setOnClickListener(new View.OnClickListener() {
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


        holder.frameForClickHourly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.e("Selected====",region.isSelected()+"");
                if(region.isSelected()) {
                    MyBottomSheetDialog bottomSheet = MyBottomSheetDialog.newInstance(region, true);
                    bottomSheet.show(fragmentManager, "BottomSheet");
                }else{
                    for (int i = 0; i < regions.size(); i++) {
                        regions.get(i).setSelected(false);
                    }

                    region.setSelected(true);

                    ((HomeActivity)mContext).changeConfirmButtonName(regions.get(position).getRegionName());
                    ((HomeActivity)mContext).changeTimeInMarkerRegion("8",regions,position);
                    notifyDataSetChanged();

                }
            }
        });

        holder.frameForClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.e("Selected====",region.isSelected()+"");
                if(region.isSelected()){
                    MyBottomSheetDialog bottomSheet = MyBottomSheetDialog.newInstance(region,false);
                    bottomSheet.show(fragmentManager, "BottomSheet");
                }else{
                    for (int i = 0; i < regions.size(); i++) {
                        regions.get(i).setSelected(false);
                    }

                    region.setSelected(true);

                    ((HomeActivity)mContext).changeConfirmButtonName(regions.get(position).getRegionName());
                    ((HomeActivity)mContext).changeTimeInMarkerRegion("8",regions,position);
                    notifyDataSetChanged();
                }
            }
        });

        holder.txt_fareAdjustable.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(region.isSelected()){
                    ((HomeActivity)mContext).gotoOfferFareActivity(region);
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
        ImageView imgInfo;


        public RelativeLayout relativeHourly;
        public ImageView imageViewTabHourly;
         public ImageView imageViewTab_newHourly;
        public ImageView imageViewSelectedHourly;
        public TextView tvETAHourly, textViewVehicleNameHourly, tvVehicleFareHourly;
        ImageView imgSeatHourly,imgTimeHourly;
        TextView tvSeatsValueHourly;
        TextView tvHourlyText;
        TextView tvTimeHourly;
        RelativeLayout relIncrease,relDecrease;
        FrameLayout frameForClickHourly;
        FrameLayout frameForClick;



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
            frameForClick =   itemView.findViewById(R.id.frameForClick);
            imgInfo =  itemView.findViewById(R.id.imgInfo);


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
             tvHourlyText = (TextView) itemView.findViewById(R.id.tvHourlyText);
            tvTimeHourly = (TextView) itemView.findViewById(R.id.tvTimeHourly);
            relIncrease =  itemView.findViewById(R.id.relIncrease);
            relDecrease =  itemView.findViewById(R.id.relDecrease);
            frameForClickHourly =  itemView.findViewById(R.id.frameForClickHourly);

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
                        for (int j=0; j < cityHourlyRates.get(i).getHourlyRate().size();j++){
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


    public SpannableStringBuilder priceWithImage(Region regionObj,Drawable drawable){
        SpannableStringBuilder ssb = new SpannableStringBuilder();
        String LRM = "\u200E"; // Left-to-Right Mark

        ArrayList<CityHourlyRate> cityHourlyRates   = new ArrayList<>();
        Gson gsonList = new GsonBuilder().create();
        cityHourlyRates = gsonList.fromJson(Preferences.get(mContext,Preferences.HOURLY_LIST), new TypeToken<List<CityHourlyRate>>(){}.getType());

        String finalFare = "";
        if(cityHourlyRates != null && cityHourlyRates.size()>0){
            for (int i=0;i<cityHourlyRates.size();i++){
                if(Objects.equals(cityHourlyRates.get(i).getRegionId(), regionObj.getRegionId())){
                    if(cityHourlyRates.get(i).getHourlyRate() !=  null && cityHourlyRates.get(i).getHourlyRate().size() > 0){
                        for (int j=0; j < cityHourlyRates.get(i).getHourlyRate().size();j++){
                            if(regionObj.getHourlyPos() == j){


                                int start = ssb.length();
                                ssb.append(" "); // Important: add space first
                                int end = ssb.length();

                                ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_CENTER);
                                ssb.setSpan(imageSpan, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

                                ssb.append(" ");
                                ssb.append(cityHourlyRates.get(i).getHourlyRate().get(j).getFare().toString()+" ");

                                ssb.append(" • ");
                                ssb.append(convertHoursToMinutesIfBelowOne(cityHourlyRates.get(i).getHourlyRate().get(j).getHours()));
                                ssb.append(" • ");

                                ssb.append(cityHourlyRates.get(i).getHourlyRate().get(j).getMaxDistance()+" "+mContext.getString(R.string.km));

                                return  ssb;
                            }
                        }
                    }
                    break;
                }
            }
        }
        return  ssb;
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
            if(minutes > 1){
                return minutes + " "+mContext.getString(R.string.mins);
            }else{
                return minutes + " "+mContext.getString(R.string.min);
            }
        } else {
            return hours + " "+mContext.getString(R.string.hrs);
        }
    }


}
