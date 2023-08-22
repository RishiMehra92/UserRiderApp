package com.inride.android.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.inride.android.Models.ridedetails.Payment;
import com.inride.android.Promotion.Pmodel.Promotion;
import com.inride.android.Promotion.PromotionDescriptionActivity;
import com.inride.android.R;
import com.inride.android.common.Preferences;

public class PromotionListAdapter extends RecyclerView.Adapter<PromotionListAdapter.ViewHolder>{
    List<Promotion> userData;
    Context context;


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

        holder.tvTitle.setText(promotion.getTitle());
        holder.tvMaxPromo.setText(" Maximum cashback"+promotion.getDiscountMaximum()+" "+Preferences.get(context,Preferences.CURRENCY));
        if(promotion.getIsSelected() == 1){
            holder.llApplied.setVisibility(View.VISIBLE);
        }else{
            holder.llApplied.setVisibility(View.GONE);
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
                i.putExtra("font_color",promotion.getFontColor());

                if (promotion.getCashbackeyList().size()>0){
                    String json = new Gson().toJson(promotion.getCashbackeyList());
                    i.putExtra("cashBackList",json);
                }else{
                    i.putExtra("cashBackList","");
                }

                context.startActivity(i);

            }
        });

    }

    @Override
    public int getItemCount() {
        return userData.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        TextView tvTitle,tvMaxPromo;
        LinearLayout llMaster,llApplied;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            llMaster = itemView.findViewById(R.id.llMaster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvMaxPromo = itemView.findViewById(R.id.tvMaxPromo);
            llApplied = itemView.findViewById(R.id.llApplied);
        }
    }



}