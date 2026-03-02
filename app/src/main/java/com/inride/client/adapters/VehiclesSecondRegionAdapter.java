package com.inride.client.adapters;

import android.content.Context;
import android.graphics.drawable.Drawable;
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
import com.inride.client.R;
import com.inride.client.Utils.DiscountedFareTextView;
import com.inride.client.Utils.MyApplication;
import com.inride.client.presentation.home.HomeActivity;
import com.inride.client.common.MyBottomSheetDialog;
import com.inride.client.common.Preferences;
import com.inride.client.mydialog.DialogPopup;
import com.squareup.picasso.Picasso;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;


public class VehiclesSecondRegionAdapter extends RecyclerView.Adapter<VehiclesSecondRegionAdapter.ViewHolder>  {

    private ArrayList<Region> regions = new ArrayList<>();
    private ArrayList<Region> Oldregions = new ArrayList<>();
    private ArrayList<Region> newregions = new ArrayList<>();
    private boolean showRegionFares;
    Context mContext;
    private FragmentManager fragmentManager;
    private int buttonClick = 0;

    String currency;
    BottomSheetBehavior behaviorConfirm;
    boolean isScheduleON;
    public VehiclesSecondRegionAdapter(Context mContext, FragmentManager fragmentManager, ArrayList<Region> regions, String currency , BottomSheetBehavior behaviorConfirm
            , ArrayList<Region> Oldregions , ArrayList<Region> newregions,boolean isScheduleON  ) {
        this.regions = regions;
        this.mContext = mContext;
        this.fragmentManager = fragmentManager;
        this.Oldregions = regions;
        this.newregions = newregions;
        this.isScheduleON = isScheduleON;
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
           // ((HomeActivity)mContext).changeTimeInMarkerRegion(regions,0);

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
          //  ((HomeActivity)mContext).changeTimeInMarkerRegion(regions,0);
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
    public void onBindViewHolder(VehiclesSecondRegionAdapter.ViewHolder holder, int position) {

        Log.w("IMRAN", "QWQWWQWQWQW2121");

        Region region ;

        region = regions.get(position);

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
            holder.tvVehicleFareHourly.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);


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


            /*SpannableStringBuilder ssb = new SpannableStringBuilder(" Hello world!");
            ssb.setSpan(new ImageSpan(mContext, R.drawable.saudi_riyal), 0, 1, Spannable.SPAN_INCLUSIVE_INCLUSIVE);
            holder.tvVehicleFareHourly.setText(ssb, TextView.BufferType.SPANNABLE);*/

            Double hourLyTime = checkTime(regions.get(position));
            holder.tvTimeHourly.setText(convertHoursToMinutesIfBelowOne(hourLyTime));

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

            if (!isScheduleON) {
                if (region.isSelected()) {
                    holder.tvSeatsValueHourly.setVisibility(View.VISIBLE);
                    holder.imgSeatHourly.setVisibility(View.VISIBLE);
                    if (region.getBusy()) {
                        holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_unselected));
                        holder.relative_Shedow.setVisibility(View.VISIBLE);
                    } else {
                        holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg_selected));
                    }

                    ((HomeActivity)mContext).changeTimeInMarkerRegion("6",regions,position);
                } else {
                    // holder.tvSeatsValue.setVisibility(View.GONE);
                    //  holder.imgSeat.setVisibility(View.GONE);
                    holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg));
                    holder.relative_Shedow.setVisibility(View.GONE);

                    //   holder.relOfferFare.setVisibility(View.GONE);
                }
                holder.imgTimeHourly.setVisibility(View.VISIBLE);
                holder.tvETAHourly.setVisibility(View.VISIBLE);
                if (region.getBusy()) {
                    holder.relDecrease.setAlpha(0.5F);
                    holder.relIncrease.setAlpha(0.5F);
                    holder.tvTimeHourly.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.tvSeatsValueHourly.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.tvVehicleFareHourly.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.textViewVehicleNameHourly.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    //  holder.imgTime.setVisibility(View.GONE);
                    holder.tvETAHourly.setText(mContext.getString(R.string.busy));
                    if (region.isSelected()) {
                        // ((HomeActivity) mContext).changeTimeInMarkerRegion("5",regions, position);

                    }
                    holder.imgTimeHourly.setImageResource(R.drawable.ic_grey_time_new);
                    //  holder.relative_Shedow.setVisibility(View.VISIBLE);
                    holder.imgSeatHourly.setImageResource(R.drawable.ic_seat_new);
                    //  holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_grey_filled));
                } else {
                    holder.relDecrease.setAlpha(1F);
                    holder.relIncrease.setAlpha(1F);
                    holder.tvTimeHourly.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.tvSeatsValueHourly.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.tvVehicleFareHourly.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.textViewVehicleNameHourly.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.imgTimeHourly.setVisibility(View.VISIBLE);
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

                } else {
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

            if(region.getFare() != null){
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
                    }else{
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
            }

            if (!isScheduleON) {
                if (region.isSelected()) {
                    holder.tvSeatsValue.setVisibility(View.VISIBLE);
                    holder.imgSeat.setVisibility(View.VISIBLE);
                    if (region.getBusy()) {
                        holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_unselected));
                        holder.relative_Shedow.setVisibility(View.VISIBLE);
                    } else {
                        holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg_selected));
                    }

                    ((HomeActivity)mContext).changeTimeInMarkerRegion("6",regions,position);

                    //  holder.relOfferFare.setVisibility(View.VISIBLE);
                } else {
                    // holder.tvSeatsValue.setVisibility(View.GONE);
                    //  holder.imgSeat.setVisibility(View.GONE);
                    holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg));
                    holder.relative_Shedow.setVisibility(View.GONE);

                    //   holder.relOfferFare.setVisibility(View.GONE);
                }
                holder.imgTime.setVisibility(View.VISIBLE);
                holder.tvETA.setVisibility(View.VISIBLE);
                if (region.getBusy()) {
                    holder.tvSeatsValue.setText(region.getMaxPeople()+"");
                    holder.tvSeatsValue.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.tvVehicleFare.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.textViewVehicleName.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.tvETA.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.imgInfo.setAlpha(0.5f);

                    holder.txt_fareAdjustable.setTextColor(mContext.getColor(R.color.greyText));
                    holder.txt_fareAdjustable.setBackground(mContext.getDrawable(R.drawable.button_capsule_gray));


                    //  holder.imgTime.setVisibility(View.GONE);
                    holder.tvETA.setText(mContext.getString(R.string.busy));
                    if (region.isSelected()) {
                        // ((HomeActivity) mContext).changeTimeInMarkerRegion("5",regions, position);

                    }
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

                    holder.tvSeatsValue.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.tvVehicleFare.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.textViewVehicleName.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.tvETA.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.imgTime.setVisibility(View.VISIBLE);
                    holder.tvETA.setText(region.getNearestDriverEta() + " " + mContext.getResources().getString(R.string.min)+" "+mContext.getResources().getString(R.string.away));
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
                        //((HomeActivity) mContext).changeTimeInMarkerRegion(regions, position);

                    } else {
                        holder.txt_fareAdjustable.setVisibility(View.VISIBLE);
                        // ((HomeActivity) mContext).changeTimeInMarkerRegion("6",regions, position);
                        holder.imgTime.setImageResource(R.drawable.ic_grey_time_new);
                        holder.imgSeat.setImageResource(R.drawable.ic_seat_new);
                        holder.imageViewTab.setVisibility(View.VISIBLE);
                        holder.imageViewTab_new.setVisibility(View.GONE);
                        holder.relative.setBackground(mContext.getResources().getDrawable(R.drawable.vehicle_list_bg));
                    }
                }
            }
            else{
                holder.imgTime.setVisibility(View.GONE);
                holder.tvETA.setVisibility(View.GONE);
                if (region.isSelected()) {
                    holder.tvSeatsValue.setVisibility(View.VISIBLE);
                    holder.imgSeat.setVisibility(View.VISIBLE);
                    holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg_selected));
                    holder.imgTime.setImageResource(R.drawable.ic_time_pink_new);
                    holder.imgSeat.setImageResource(R.drawable.ic_people_new);

                } else {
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
                if(!region.getBusy()) {
                    if (getHourlyRateSize(region) == (region.getHourlyPos() + 1)) {
                        regions.get(position).setIsIncreaseDec(2);
                    } else {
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
                if(!region.getBusy()) {
                    if (region.getHourlyPos() == setSelectedHour(region)) {
                        regions.get(position).setIsIncreaseDec(1);
                    } else {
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

                if (position==2){
                    behaviorConfirm.setState(BottomSheetBehavior.STATE_EXPANDED);
                }else{
                    if (MyApplication.getInstance().isOnline()) {

                        if (region.isSelected()) {
                            // estimateDialog.show(mContext, regions.get(position));
                        } else {
                            for (int i = 0; i < regions.size(); i++) {
                                regions.get(i).setSelected(false);

                            }
                            for (int i = 0; i < newregions.size(); i++) {
                                newregions.get(i).setSelected(false);
                            }

                            region.setSelected(true);


                            /*for (int i = 0; i <newregions.size() ; i++) {
                                boolean selected = newregions.get(i).isSelected();
                                int  id = newregions.get(i).getRegionId();
                                for (int j = 0; j <regions.size() ; j++) {
                                    boolean Oldselected = regions.get(j).isSelected();
                                    int  Oldid = regions.get(j).getRegionId();

                                    if (id == Oldid){
                                        newregions.get(i).setSelected(Oldselected);
                                    }
                                }

                            }*/


                            ((HomeActivity)mContext).changeConfirmButtonName(regions.get(position).getRegionName());
                            ((HomeActivity)mContext).changeTimeInMarkerRegion("8",regions,position);
                            notifyDataSetChanged();

                        }
                        Log.e("clicked main button", "----------");
                    } else {
                        DialogPopup.alertPopup(mContext, "", mContext.getString(R.string.connection_lost_desc));
                    }
                }

            }
        });

        holder.relativeHourly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (position==2){
                    behaviorConfirm.setState(BottomSheetBehavior.STATE_EXPANDED);
                }else{
                    if (MyApplication.getInstance().isOnline()) {

                        if (region.isSelected()) {
                            // estimateDialog.show(mContext, regions.get(position));
                        } else {
                            for (int i = 0; i < regions.size(); i++) {
                                regions.get(i).setSelected(false);

                            }
                            for (int i = 0; i < newregions.size(); i++) {
                                newregions.get(i).setSelected(false);
                            }

                            region.setSelected(true);

                            ((HomeActivity)mContext).changeConfirmButtonName(regions.get(position).getRegionName());
                            ((HomeActivity)mContext).changeTimeInMarkerRegion("8",regions,position);
                            notifyDataSetChanged();

                        }
                        Log.e("clicked main button", "----------");
                    } else {
                        DialogPopup.alertPopup(mContext, "", mContext.getString(R.string.connection_lost_desc));
                    }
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
        if(regions != null && regions.size()>2){
            return  3;
        }else {
            return  regions.size();
        }
    }

    public Region getSelectedRegion() {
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
        TextView tvSeatsValueHourly,tvHourlyText,tvTimeHourly;
        RelativeLayout relIncrease,relDecrease;
        FrameLayout frameForClickHourly;
        FrameLayout frameForClick;


        public ViewHolder(View itemView) {
            super(itemView);
            imgSeat =  itemView.findViewById(R.id.imgSeat);
            txt_fareAdjustable =  itemView.findViewById(R.id.txt_fareAdjustable);
            imgTime =  itemView.findViewById(R.id.imgTime);
            tvSeatsValue =  itemView.findViewById(R.id.tvSeatsValue);
            imgInfo =  itemView.findViewById(R.id.imgInfo);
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
            frameForClick =  itemView.findViewById(R.id.frameForClick);


            imgSeatHourly =  itemView.findViewById(R.id.imgSeatHourly);
            imgTimeHourly =  itemView.findViewById(R.id.imgTimeHourly);
            tvSeatsValueHourly =  itemView.findViewById(R.id.tvSeatsValueHourly);
            relativeHourly = (RelativeLayout) itemView.findViewById(R.id.relativeHourly);
            imageViewTabHourly = (ImageView) itemView.findViewById(R.id.imageViewTabHourly);
            imageViewTab_newHourly = (ImageView) itemView.findViewById(R.id.imageViewTab_newHourly);
            imageViewSelectedHourly =   itemView.findViewById(R.id.imageViewSelectedHourly);
            textViewVehicleNameHourly =  itemView.findViewById(R.id.textViewVehicleNameHourly);
            tvETAHourly = (TextView) itemView.findViewById(R.id.tvETAHourly);
            tvVehicleFareHourly =  itemView.findViewById(R.id.tvVehicleFareHourly);
            tvHourlyText =  itemView.findViewById(R.id.tvHourlyText);
            tvTimeHourly =  itemView.findViewById(R.id.tvTimeHourly);
            relIncrease =  itemView.findViewById(R.id.relIncrease);
            relDecrease =  itemView.findViewById(R.id.relDecrease);
            frameForClickHourly =  itemView.findViewById(R.id.frameForClickHourly);


        }
    }

    public String checkHoursTimeDistance(Region regionObj){
        ArrayList<CityHourlyRate> cityHourlyRates   = new ArrayList<>();
        Gson gsonList = new GsonBuilder().create();
        cityHourlyRates = gsonList.fromJson(Preferences.get(mContext,Preferences.HOURLY_LIST), new TypeToken<List<CityHourlyRate>>(){}.getType());

        String finalFare = "NA";
        if(cityHourlyRates != null && cityHourlyRates.size()>0){
            for (int i=0;i<cityHourlyRates.size();i++){
                if(Objects.equals(cityHourlyRates.get(i).getRegionId(), regionObj.getRegionId())){
                    if(cityHourlyRates.get(i).getHourlyRate() !=  null && cityHourlyRates.get(i).getHourlyRate().size() > 0){
                        for (int j=0; j < cityHourlyRates.get(i).getHourlyRate().size();j++){
                            if(regionObj.getHourlyPos() == j){
                                String getFare = cityHourlyRates.get(i).getHourlyRate().get(j).getFare()+" "+currency+" • "+convertHoursToMinutesIfBelowOne(cityHourlyRates.get(i).getHourlyRate().get(j).getHours())+" • "+cityHourlyRates.get(i).getHourlyRate().get(j).getMaxDistance()+" "+mContext.getString(R.string.km);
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
                                regionObj.setSelected_slot_matched(cityHourlyRates.get(i).getHourlyRate().get(j).getId());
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




}
