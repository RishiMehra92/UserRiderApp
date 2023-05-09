package com.inride.android.NewSchedule;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import com.inride.android.R;
import com.inride.android.Utils.DiscountedFareTextView;
import com.inride.android.Utils.MyApplication;
import com.inride.android.common.Preferences;
import com.inride.android.mydialog.DialogPopup;
import com.inride.android.responseModel.finddriver.FareStructure;
import com.inride.android.responseModel.finddriver.Region;


public class VehiclesScheduleRegionAdapter extends RecyclerView.Adapter<VehiclesScheduleRegionAdapter.ViewHolder>  {

    private ArrayList<Region> regions = new ArrayList<>();
    private ArrayList<FareStructure> fareStructures = new ArrayList<>();
    private boolean showRegionFares;
    boolean isShimmerShow = false;
    Context mContext;

    public VehiclesScheduleRegionAdapter(Context mContext, ArrayList<Region> regions, ArrayList<FareStructure> fareStructures) {
        this.regions = regions;
        this.fareStructures = fareStructures;
        this.mContext = mContext;
        isShimmerShow =false;
        if(regions!= null && regions.size()>0){
            for (int i=0;i<regions.size();i++){
                if(regions.get(i).getEta()!= null){
                    regions.get(i).setBusy(true);
                }
            }
            for (int i=0;i<regions.size();i++){
                if(regions.get(i).getEta()!= null){
                    regions.get(i).setSelected(true);
                    break;
                }
            }
        }
    }


    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = null;
        v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_vehicle_region, parent, false);
        return new ViewHolder(v);
    }


    @Override
    public void onBindViewHolder(VehiclesScheduleRegionAdapter.ViewHolder holder, int position) {
        if (isShimmerShow){
            holder.relativeIn.setVisibility(View.GONE);
        }
        else {
            holder.relativeIn.setVisibility(View.VISIBLE);
        }


        Region region = regions.get(position);
        holder.relative.setTag(position);

                Picasso.get()
                .load(region.getImages().getTabNormal())
                .placeholder(R.drawable.cash)
                .into(holder.imageViewTab);

        holder.textViewVehicleName.setText(region.getRegionName());
        //holder.tvSeatsValue.setText(region.getRegionName());


        if (region.getEta() != null && !region.getEta().equals("") && !region.getEta().equals("-")) {
            holder.tvETA.setText(region.getEta() + " " + mContext.getResources().getString(R.string.min));
            holder.tvETA.setTextColor(mContext.getResources().getColor(R.color.black));
            region.setBusy(false);
        } else {
            region.setBusy(true);
            holder.tvETA.setText(R.string.busy);
            holder.tvETA.setTextColor(mContext.getResources().getColor(R.color.grey_dark));
        }


//        Picasso.get()
//                .load(region.getImages().getTabNormal())
//                .placeholder(region.getTabNormal())
//                .into(holder.imageViewTab);
//
//        Picasso.get()
//                .load(region.getImages().getTabNormal())
//                .placeholder(region.getTabNormal())
//                .into(holder.img_simmer);


        if (region.isSelected()) {
            holder.tvSeatsValue.setVisibility(View.VISIBLE);
            holder.imgSeat.setVisibility(View.VISIBLE);
            holder.relative.setBackground(mContext.getResources().getDrawable(R.drawable.vehicle_list_bg_selected));
        } else {
            holder.tvSeatsValue.setVisibility(View.GONE);
            holder.imgSeat.setVisibility(View.GONE);
            holder.relative.setBackground(mContext.getResources().getDrawable(R.drawable.vehicle_list_bg));
        }

        if (region.getBusy()) {
            holder.tvSeatsValue.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
            holder.tvVehicleFare.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
            holder.textViewVehicleName.setTextColor(mContext.getResources().getColor(R.color.text_color_light));
        } else {
            holder.tvSeatsValue.setTextColor(mContext.getResources().getColor(R.color.black));
            holder.tvVehicleFare.setTextColor(mContext.getResources().getColor(R.color.black));
            holder.textViewVehicleName.setTextColor(mContext.getResources().getColor(R.color.black));
        }


        double finalFare = 0;
        String mFinalPrice = "";
        if (region.getVehicleTax() != 0 && region.getFareRange() != 0) {
            finalFare = (getFareMinimumn(region.getVehicleType()) * region.getVehicleTax()) / 100;
            finalFare = getFareMinimumn(region.getVehicleType()) + finalFare;
            int totalFare = (int) Math.ceil(finalFare);
            Log.e("SHUBHAnnnn--", "1 " + region.getRegionName() + "--" + finalFare);
            double afterRange = finalFare + region.getFareRange();
            int totalFareRange = (int) Math.ceil(afterRange);
            mFinalPrice = totalFare + "-" + totalFareRange;
            Log.e("SHUBHAnnnn--", "1 " + mFinalPrice);

        } else if (region.getVehicleTax() != 0) {
            finalFare = (getFareMinimumn(region.getVehicleType()) * region.getVehicleTax()) / 100;
            finalFare = getFareMinimumn(region.getVehicleType()) + finalFare;
            int totalFare = (int) Math.ceil(finalFare);
            mFinalPrice = totalFare + "";
        } else if (region.getFareRange() != 0) {
            Log.e("SHUBHAnnnn--", "3 " + region.getRegionName());
            finalFare = getFareMinimumn(region.getVehicleType()) + region.getFareRange();
            int totalFare = (int) Math.ceil(finalFare);
            mFinalPrice = getFareMinimumn(region.getVehicleType()) + "-" + totalFare;
        } else {
            Log.e("SHUBHAnnnn--", "4 " + region.getRegionName());
            mFinalPrice = getFareMinimumn(region.getVehicleType()) + "";
        }

        holder.tvVehicleFare.setText(Preferences.get(mContext,Preferences.CURRENCY) + mFinalPrice + "");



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
                        ((ScheduleConfirmRequestActivity)mContext).changeConfirmButtonName(regions.get(position).getRegionName());

                        if (region.getEta() != null && !region.getEta().equals("") && !region.getEta().equals("-")) {
                            ((ScheduleConfirmRequestActivity)mContext).checkRegionAndShowMessage(region.getRegionName(), false);
                        }
                        notifyDataSetChanged();

                        //getPromoCodeValue(region);
                        //setList(regions, "9",false);
                    }
                    Log.e("clicked main button", "----------");
                } else {
                    DialogPopup.alertPopup(mContext, "", mContext.getString(R.string.connection_lost_desc));
                }

           }
        });

        visibilityForVehicleTypeForNts(holder);
    }



    public double getFareMinimumn(int vehicleType){
        if(fareStructures != null && fareStructures.size()>0){
            for (int i=0;i<fareStructures.size();i++){
                if(fareStructures.get(i).getVehicleType() == vehicleType){
                    return fareStructures.get(i).getFareMinimum();
                }
            }
        }
        return 0;
    }




    @Override
    public int getItemCount() {
        return  regions.size();
    }



    private void visibilityForVehicleTypeForNts(VehiclesScheduleRegionAdapter.ViewHolder holder) {
        holder.tvVehicleFare.setVisibility(View.VISIBLE);
        holder.tvETA.setVisibility(View.VISIBLE);
    }

    public Region getSelectedRegion() {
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
        public ImageView imageViewSelected;
        public TextView tvETA, textViewVehicleName, tvVehicleFare, tvOfferTag;
        public DiscountedFareTextView tvVehicleFareStrike;
        public RelativeLayout relativeIn;
        ImageView imgSeat;
        TextView tvSeatsValue;

        public ViewHolder(View itemView) {
            super(itemView);
            imgSeat =  itemView.findViewById(R.id.imgSeat);
            tvSeatsValue =  itemView.findViewById(R.id.tvSeatsValue);
            relative = (RelativeLayout) itemView.findViewById(R.id.relative);
            imageViewTab = (ImageView) itemView.findViewById(R.id.imageViewTab);
            imageViewSelected = (ImageView) itemView.findViewById(R.id.imageViewSelected);
            textViewVehicleName = (TextView) itemView.findViewById(R.id.textViewVehicleName);
            tvETA = (TextView) itemView.findViewById(R.id.tvETA);
            tvVehicleFare = (TextView) itemView.findViewById(R.id.tvVehicleFare);
            tvOfferTag = (TextView) itemView.findViewById(R.id.tvOfferTag);
            tvVehicleFareStrike = (DiscountedFareTextView) itemView.findViewById(R.id.tvVehicleFareStrike);
            relativeIn = itemView.findViewById(R.id.relativeIn);

        }
    }

    public String getRegionSelectedFare() {
        Region region = getSelectedRegion();
        double finalFare = 0;
        String mFinalPrice = "";
        if (region.getVehicleTax() != 0 && region.getFareRange() != 0) {
            finalFare = (getFareMinimumn(region.getVehicleType()) * region.getVehicleTax()) / 100;
            finalFare = getFareMinimumn(region.getVehicleType()) + finalFare;
            int totalFare = (int) Math.ceil(finalFare);
            Log.e("SHUBHAnnnn--", "1 " + region.getRegionName() + "--" + finalFare);
            double afterRange = finalFare + region.getFareRange();
            int totalFareRange = (int) Math.ceil(afterRange);
            mFinalPrice = totalFare + "-" + totalFareRange;

            Log.e("SHUBHAnnnn--", "1 " + mFinalPrice);

        } else if (region.getVehicleTax() != 0) {
            finalFare = (getFareMinimumn(region.getVehicleType()) * region.getVehicleTax()) / 100;
            finalFare = getFareMinimumn(region.getVehicleType())+ finalFare;
            int totalFare = (int) Math.ceil(finalFare);
            mFinalPrice = totalFare + "";
        } else if (region.getFareRange() != 0) {
            Log.e("SHUBHAnnnn--", "3 " + region.getRegionName());
            finalFare = getFareMinimumn(region.getVehicleType()) + region.getFareRange();
            int totalFare = (int) Math.ceil(finalFare);
            mFinalPrice = getFareMinimumn(region.getVehicleType()) + "-" + totalFare;
        } else {
            Log.e("SHUBHAnnnn--", "4 " + region.getRegionName());
            mFinalPrice = getFareMinimumn(region.getVehicleType()) + "";
        }

        return Preferences.get(mContext,Preferences.CURRENCY) + "" + mFinalPrice + "";
    }




}
