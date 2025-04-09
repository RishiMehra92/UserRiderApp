package com.inride.client.adapters;

import android.content.Context;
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
import com.inride.client.R;
import com.inride.client.Utils.DiscountedFareTextView;
import com.inride.client.Utils.MyApplication;
import com.inride.client.activity.HomeActivity;
import com.inride.client.common.MyBottomSheetDialog;
import com.inride.client.common.Preferences;
import com.inride.client.mydialog.DialogPopup;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;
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
    public void onBindViewHolder(VehiclesSecondRegionAdapter.ViewHolder holder, int position) {

        Log.w("IMRAN", "QWQWWQWQWQW2121");

        Region region ;

        region = regions.get(position);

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

                    holder.tvSeatsValueHourly.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.tvVehicleFareHourly.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.textViewVehicleNameHourly.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.imgTimeHourly.setVisibility(View.VISIBLE);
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
            holder.tvSeatsValue.setText(" "+region.getMaxPeople()+""+mContext.getString(R.string.seats));

            if(region.getFare() != null){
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
                    holder.tvSeatsValue.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.tvVehicleFare.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
                    holder.textViewVehicleName.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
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

                    holder.tvSeatsValue.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.tvVehicleFare.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.textViewVehicleName.setTextColor(mContext.getResources().getColor(R.color.black));
                    holder.imgTime.setVisibility(View.VISIBLE);
                    holder.tvETA.setText(region.getNearestDriverEta() + " " + mContext.getResources().getString(R.string.min));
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
                        if(region.getPromo_applied()!=0){
                            holder.txt_fareAdjustable.setVisibility(View.GONE);

                        }else{
                            holder.txt_fareAdjustable.setVisibility(View.VISIBLE);
                        }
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

                if(buttonClick == 0){
                    buttonClick = 2;
                }if(buttonClick == 2){
                    buttonClick = 0;

                    //MyBottomSheetDialog bottomSheet = MyBottomSheetDialog.newInstance(region);
                    //bottomSheet.show(fragmentManager, "BottomSheet");

                }else{
                    buttonClick = 0;
                }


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

                     /*  if (position==0){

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

                        notifyDataSetChanged();*/


                        }
                        Log.e("clicked main button", "----------");
                    } else {
                        DialogPopup.alertPopup(mContext, "", mContext.getString(R.string.connection_lost_desc));
                    }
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

        public RelativeLayout relativeHourly;
        public ImageView imageViewTabHourly;
        public ImageView imageViewTab_newHourly;
        public ImageView imageViewSelectedHourly;
        public TextView tvETAHourly, textViewVehicleNameHourly, tvVehicleFareHourly, tvOfferTagHourly;
        ImageView imgSeatHourly,imgTimeHourly;
        TextView tvSeatsValueHourly,tvHourlyText,tvTimeHourly;
        RelativeLayout relIncrease,relDecrease;

        public ViewHolder(View itemView) {
            super(itemView);
            imgSeat =  itemView.findViewById(R.id.imgSeat);
            txt_fareAdjustable =  itemView.findViewById(R.id.txt_fareAdjustable);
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
            imageViewSelectedHourly =   itemView.findViewById(R.id.imageViewSelectedHourly);
            textViewVehicleNameHourly =  itemView.findViewById(R.id.textViewVehicleNameHourly);
            tvETAHourly = (TextView) itemView.findViewById(R.id.tvETAHourly);
            tvVehicleFareHourly =  itemView.findViewById(R.id.tvVehicleFareHourly);
            tvOfferTagHourly =  itemView.findViewById(R.id.tvOfferTagHourly);
            tvHourlyText =  itemView.findViewById(R.id.tvHourlyText);
            tvTimeHourly =  itemView.findViewById(R.id.tvTimeHourly);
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
                                regionObj.setSlot_matched(cityHourlyRates.get(i).getHourlyRate().get(j).getId());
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
            return minutes + " min";
        } else {
            return hours + " hr";
        }
    }



}
