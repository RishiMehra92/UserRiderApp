package com.inride.android.Promotion;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.inride.android.Models.ridedetails.Payment;
import com.inride.android.Promotion.Pmodel.Cashbackey;
import com.inride.android.R;

import java.util.ArrayList;

public class PromotionCashbackAdapter extends RecyclerView.Adapter<PromotionCashbackAdapter.ViewHolder> {

    ArrayList<Cashbackey> listArrayList;
    Context mcContext;
    String font_color;

    public PromotionCashbackAdapter(ArrayList <Cashbackey> listArrayList, Context mcContext, String font_color) {
        this.listArrayList = listArrayList;
        this.mcContext = mcContext;
        this.font_color = font_color;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.cashback_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        holder.lblMaxPromo.setText(listArrayList.get(position).getKey());
        holder.tvMaxPromo.setText(listArrayList.get(position).getValues());

        if (!font_color.equalsIgnoreCase("")) {
            holder.lblMaxPromo.setTextColor(Color.parseColor(font_color));
            holder.tvMaxPromo.setTextColor(Color.parseColor(font_color));
        }

    }

    @Override
    public int getItemCount() {
        return listArrayList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView lblMaxPromo;
        TextView tvMaxPromo;
        ViewHolder(View itemView) {
            super(itemView);
            lblMaxPromo = (TextView) itemView.findViewById(R.id.lblMaxPromo);
            tvMaxPromo = (TextView) itemView.findViewById(R.id.tvMaxPromo);
        }
    }
}
