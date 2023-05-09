package com.inride.android.Wallet.Transaction;

import android.content.Context;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.gson.Gson;
import java.util.ArrayList;

import com.inride.android.R;
import com.inride.android.Wallet.Transaction.Tmodel.Datum;
import com.inride.android.Wallet.Transaction.Tmodel.TransactionModel;

public class WalletTransactionsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_FOOTER = 2;
    private static final int TYPE_ITEM = 1;
    private Context context;
    private ArrayList<com.inride.android.Wallet.Transaction.Tmodel.Datum> transactionInfoList;
    private Callback callback;
      int toalRides = 0;

    public WalletTransactionsAdapter(Context context, ArrayList<com.inride.android.Wallet.Transaction.Tmodel.Datum> transactionInfoList,
                                      Callback callback,int totalRides) {
        this.context = context;
        this.transactionInfoList = transactionInfoList;
        this.callback = callback;
        this.toalRides = totalRides;
     }

    public void notifyList(int totalRide, ArrayList<com.inride.android.Wallet.Transaction.Tmodel.Datum> mTransactionList){
        transactionInfoList.clear();
        transactionInfoList.addAll(mTransactionList);
        this.toalRides = totalRide;
        this.notifyDataSetChanged();
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == TYPE_FOOTER) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_show_more, parent, false);
            return new ViewFooterHolder(v, context);
        } else{
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_date_title, parent, false);
            return new ViewHolder(v, context);
        }
    }


    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder viewholder, int position) {
        com.inride.android.Wallet.Transaction.Tmodel.Datum transactionInfo = transactionInfoList.get(position);

        if(viewholder instanceof ViewHolder && transactionInfo != null) {
            ViewHolder holder = (ViewHolder) viewholder;

            holder.txt_Month.setText(transactionInfo.getKey());
            if(transactionInfo.getKey() != null){
                holder.txt_Month.setVisibility(View.VISIBLE);
            }else{
                holder.txt_Month.setVisibility(View.GONE);
            }

            WalletDataListAdapter walletDataListAdapter = new WalletDataListAdapter(context,(ArrayList<com.inride.android.Wallet.Transaction.Tmodel.Datum__1>) transactionInfo.getData(),callback);
            holder.recyclerInsideTrans.setAdapter(walletDataListAdapter);

        }
        else if(viewholder instanceof ViewFooterHolder){
            ViewFooterHolder holder = (ViewFooterHolder) viewholder;
            holder.relativeLayoutShowMore.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    callback.onShowMoreClick();
                }
            });
        }

    }

    @Override
    public int getItemCount() {
        if (transactionInfoList == null || transactionInfoList.size() == 0) {
            return 0;
        } else {
            if (toalRides > transactionInfoList.size()) {
                return transactionInfoList.size() + 1;
            } else {
                return transactionInfoList.size();
            }
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (isPositionFooter(position)) {
            return TYPE_FOOTER;
        }
        return TYPE_ITEM;
    }

    private boolean isPositionFooter(int position) {
        return position == transactionInfoList.size();
    }

    private com.inride.android.Wallet.Transaction.Tmodel.Datum getItem(int position) {
        if (isPositionFooter(position)) {
            return null;
        }
        return transactionInfoList.get(position);
    }



    public class ViewHolder extends RecyclerView.ViewHolder {
        public TextView txt_Month;
        RecyclerView recyclerInsideTrans;

        public ViewHolder(View convertView, Context context) {
            super(convertView);
            recyclerInsideTrans =  convertView.findViewById(R.id.recyclerInsideTrans);
            recyclerInsideTrans.setLayoutManager(new LinearLayoutManager(context));
            txt_Month = (TextView) convertView.findViewById(R.id.txt_Month);
        }
    }


    public class ViewFooterHolder extends RecyclerView.ViewHolder {
        public LinearLayout relativeLayoutShowMore;
        public TextView textViewShowMore;
        public ViewFooterHolder(View convertView, Context context) {
            super(convertView);
            relativeLayoutShowMore =  convertView.findViewById(R.id.relativeLayoutShowMore);
            textViewShowMore = (TextView) convertView.findViewById(R.id.textViewShowMore);
            textViewShowMore.setText(context.getResources().getString(R.string.show_more));
        }
    }

    public interface Callback{
        void onShowMoreClick();
    }

}
