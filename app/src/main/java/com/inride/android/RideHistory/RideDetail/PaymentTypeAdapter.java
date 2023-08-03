package com.inride.android.RideHistory.RideDetail;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.inride.android.Models.ridedetails.Payment;
import com.inride.android.R;
import com.inride.android.activity.SelectCountryActivity;
import com.mukesh.countrypicker.Country;

import java.util.ArrayList;
import java.util.List;

public class PaymentTypeAdapter extends RecyclerView.Adapter<PaymentTypeAdapter.ViewHolder> {

    ArrayList<Payment> listArrayList;
    Context mcContext;
    String currency;

    public PaymentTypeAdapter(ArrayList <Payment> listArrayList, Context mcContext,String currency) {
        this.listArrayList = listArrayList;
        this.mcContext = mcContext;
        this.currency = currency;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.ride_payment_list, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
       int amount = listArrayList.get(position).getAmount();
       if (amount>0){
           holder.text_PayType.setText(""+listArrayList.get(position).getLable());
           holder.textViewPayAmount.setText(""+currency+listArrayList.get(position).getAmount());
           holder.textViewPayAmount.setTextColor(mcContext.getResources().getColor(R.color.black));
           holder.text_PayType.setTextColor(mcContext.getResources().getColor(R.color.black));
       }else{
           holder.text_PayType.setText(""+listArrayList.get(position).getLable());
           holder.textViewPayAmount.setText(""+currency+listArrayList.get(position).getAmount());
           holder.textViewPayAmount.setTextColor(mcContext.getResources().getColor(R.color.pink_new));
           holder.text_PayType.setTextColor(mcContext.getResources().getColor(R.color.pink_new));
       }
    }

    @Override
    public int getItemCount() {
        return listArrayList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView text_PayType;
        TextView textViewPayAmount;
        ViewHolder(View itemView) {
            super(itemView);
            text_PayType = (TextView) itemView.findViewById(R.id.text_PayType);
            textViewPayAmount = (TextView) itemView.findViewById(R.id.textViewPayAmount);
        }
    }
}
