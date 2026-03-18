package com.inride.client.presentation.ridehistory.RideDetail;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.inride.client.domain.models.ridedetails.Payment;
import com.inride.client.R;

import java.util.ArrayList;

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
       String amount = listArrayList.get(position).getAmount();
       if (!amount.equals("SAR0")){
           holder.text_PayType.setText(""+listArrayList.get(position).getLable());
           holder.textViewPayAmount.setText(""+listArrayList.get(position).getAmount());
           holder.textViewPayAmount.setTextColor(mcContext.getResources().getColor(R.color.black));
           holder.text_PayType.setTextColor(mcContext.getResources().getColor(R.color.black));
       }else{
           holder.text_PayType.setText(""+listArrayList.get(position).getLable());
           holder.textViewPayAmount.setText(""+listArrayList.get(position).getAmount());
           holder.textViewPayAmount.setTextColor(mcContext.getResources().getColor(R.color.dark_blue));
           holder.text_PayType.setTextColor(mcContext.getResources().getColor(R.color.dark_blue));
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
