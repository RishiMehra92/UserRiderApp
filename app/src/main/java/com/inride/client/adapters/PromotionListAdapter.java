package com.inride.client.adapters;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.inride.client.Promotion.Pmodel.Cashbackey;
import com.inride.client.Promotion.Pmodel.Promotion;
import com.inride.client.Promotion.PromotionCashbackAdapter;
import com.inride.client.Promotion.PromotionDescriptionActivity;
import com.inride.client.R;
import com.inride.client.common.Preferences;

public class PromotionListAdapter extends RecyclerView.Adapter<PromotionListAdapter.ViewHolder>{
    List<Promotion> userData;
    Context context;

    boolean daysLedt = false;
    public PromotionListAdapter(List<Promotion> userData, Context activity) {
        this.userData = userData;
        this.context = activity;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.list_item_promotion,parent,false);
        ViewHolder viewHolder = new ViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Promotion promotion = userData.get(position);


        String mx = context.getString(R.string.maximum_cashback);
        if (promotion.getCashbackeyList().size()>0){
            mx = promotion.getCashbackeyList().get(0).getKey();
        }

        holder.tvTitle.setText(promotion.getTitle());
        holder.tvMaxPromo.setText(mx+" "+promotion.getDiscountMaximum()+" "+Preferences.get(context,Preferences.CURRENCY));
        daysLedt = false;
        long time =  getCurretDateAndTimeForRide(promotion.getEndOn());
        Log.e("daysLedt",daysLedt+"");
        if (daysLedt){
            if (time==1){
                holder.txt_time_left.setText(""+time+" "+context.getString(R.string.day_left));
            } else if (time>1) {
                holder.txt_time_left.setText(""+time+" "+context.getString(R.string.day_left));
            }
        }else{
            holder.txt_time_left.setText(""+time+" "+context.getString(R.string.hours_left));
        }


        try {
            if(promotion.getIsSelected() == 1){
                holder.llApplied.setVisibility(View.VISIBLE);
            }else{
                holder.llApplied.setVisibility(View.GONE);
            }
        }catch (Exception e){

        }





        holder.llMaster.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {



                Intent i = new Intent(context, PromotionDescriptionActivity.class);
                i.putExtra("title",promotion.getTitle());
                i.putExtra("description",promotion.getSubDesc());
                i.putExtra("promoImage",promotion.getPromoImage());
                i.putExtra("discountMax",promotion.getDiscountMaximum());
                i.putExtra("expiryDate",promotion.getEndOn());
                i.putExtra("usedPromo",promotion.getUserUsedPromo());
                i.putExtra("perUserLimit",promotion.getPerUserLimit());
                i.putExtra("rideArea",promotion.getRideArea());
                i.putExtra("bg_color",promotion.getBgColor());
                if (promotion.getFontColor() != null) {
                    i.putExtra("font_color",promotion.getFontColor());
                }else{
                    i.putExtra("font_color","#2F313E");

                }
                i.putExtra("terms_n_conds",promotion.getTermsNConds());

                if (promotion.getCashbackeyList().size()>0){
                    String json = new Gson().toJson(promotion.getCashbackeyList());
                    i.putExtra("cashBackList",json);
                }else{
                    i.putExtra("cashBackList","");
                }

                context.startActivity(i);

            }
        });


        if(position == 0){
            holder.llMaster.setBackground(context.getResources().getDrawable(R.drawable.background_blue));
            holder.tvTitle.setTextColor(context.getColor(R.color.white));
            holder.tvMaxPromo.setTextColor(context.getColor(R.color.white));
            holder.txt_time_left.setTextColor(context.getColor(R.color.white));
            holder.llNextPromotion.setVisibility(View.GONE);
        }else{
            holder.llNextPromotion.setVisibility(View.VISIBLE);
            holder.llMaster.setBackground(context.getResources().getDrawable(R.drawable.background_grey));
            holder.tvTitle.setTextColor(context.getColor(R.color.icon_tint));
            holder.tvMaxPromo.setTextColor(context.getColor(R.color.icon_tint));
            holder.txt_time_left.setTextColor(context.getColor(R.color.icon_tint));
        }

    }

    public long getCurretDateAndTimeForRide(String scheduleDate){
        SimpleDateFormat currentdate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.000'Z'", Locale.getDefault());
        String cdate = currentdate.format(new Date());
        String start_date = cdate;
        String end_date =   scheduleDate;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.000'Z'");
        try {
            Date d1 = sdf.parse(start_date);
            Date d2 = sdf.parse(end_date);
            long difference_In_Time
                    = d2.getTime() - d1.getTime();
            // Calculate time difference in
            // seconds, minutes, hours, years,
            // and days

            long difference_In_Minutes = (difference_In_Time / (1000 * 60)) % 60;

            long difference_In_Hours = (difference_In_Time / (1000 * 60 * 60)) % 24;

            long difference_In_Years = (difference_In_Time / (1000l * 60 * 60 * 24 * 365));

            long difference_In_Days = (difference_In_Time / (1000 * 60 * 60 * 24)) % 365;

            // Print the date difference in
            // years, in days, in hours, in
            // minutes, and in seconds

            if (difference_In_Days==0){
                daysLedt = false;
                return difference_In_Hours;
            }else{
                daysLedt = true;
                return difference_In_Days;
            }

           /* else if (difference_In_Days==0 && difference_In_Hours==0){
                return difference_In_Minutes;
            } else if (difference_In_Hours==0) {
                return difference_In_Minutes;
            }else{

            }*/


        }
        catch (ParseException e) {
            e.printStackTrace();
        }
        return 0;
    }
    @Override
    public int getItemCount() {
        return userData.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        TextView tvTitle,tvMaxPromo,txt_time_left;
        LinearLayout llMaster,llApplied,llNextPromotion;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            llMaster = itemView.findViewById(R.id.llMaster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvMaxPromo = itemView.findViewById(R.id.tvMaxPromo);
            txt_time_left = itemView.findViewById(R.id.txt_time_left);
            llApplied = itemView.findViewById(R.id.llApplied);
            llNextPromotion = itemView.findViewById(R.id.llNextPromotion);
        }
    }



}