package com.inride.client.presentation.wallet.Transaction;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;

import java.util.ArrayList;

import com.inride.client.R;

public class WalletDataListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_FOOTER = 2;
    private static final int TYPE_ITEM = 1;
    private Context context;
    private ArrayList<com.inride.client.presentation.wallet.Transaction.Tmodel.Datum__1> transactionInfoList;
    private Gson gson;
    private WalletTransactionsAdapter.Callback callback;

    public WalletDataListAdapter(Context context, ArrayList<com.inride.client.presentation.wallet.Transaction.Tmodel.Datum__1> transactionInfoList,
                                 WalletTransactionsAdapter.Callback callback) {
        this.context = context;
        this.transactionInfoList = transactionInfoList;
        this.callback = callback;
        this.gson = new Gson();
    }



    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == TYPE_FOOTER) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_show_more, parent, false);
            return new ViewFooterHolder(v, context);
        } else{
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_wallet_transactions, parent, false);
            return new ViewHolder(v, context);
        }
    }


    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder viewholder, int position) {
        if(viewholder instanceof ViewHolder) {
            ViewHolder holder = (ViewHolder) viewholder;
            com.inride.client.presentation.wallet.Transaction.Tmodel.Datum__1 transactionInfo = transactionInfoList.get(position);

            String currency = transactionInfo.getCurrency();
            holder.textViewTransactionDate.setText(transactionInfo.getTxnDate());

            holder.textViewTransactionTime.setText(transactionInfo.getTxnTime());
             String resion  = transactionInfo.getData2().get(0).getReason();
           /* if (resion != null){
                holder.textViewTransactionMode.setVisibility(View.VISIBLE);
            }
            else {
                holder.textViewTransactionMode.setVisibility(View.GONE);
            }*/
            if (resion != null && !resion.isEmpty() && !resion.equals("null")){
                holder.textViewTransactionType.setText(transactionInfo.getData2().get(0).getReason()+" #"+transactionInfo.getData2().get(0).getTxnId());

            }else{
                holder.textViewTransactionType.setText(" #"+transactionInfo.getData2().get(0).getTxnId());

            }

            if (transactionInfo.getData2().get(0).getTxnType()==2){

                holder.textViewTransactionAmount.setTextColor(context.getColor(R.color.red_new));
                holder.textViewTransactionAmount.setText("-"+currency+""+transactionInfo.getData2().get(0).getAmount());

            }else if (transactionInfo.getData2().get(0).getTxnType()==9){

                holder.textViewTransactionAmount.setTextColor(context.getColor(R.color.red_new));
                holder.textViewTransactionAmount.setText(context.getString(R.string.payfail));

            }else{
                holder.textViewTransactionAmount.setTextColor(context.getColor(R.color.greennew));
                holder.textViewTransactionAmount.setText(currency+""+transactionInfo.getData2().get(0).getAmount());

            }

            holder.textViewTransactionMode.setVisibility(View.GONE);
            holder.tvStatusPay.setVisibility(View.GONE);

            holder.relative.setTag(position);
            holder.relative.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int pos = (int) v.getTag();
                }
            });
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
        return transactionInfoList.size();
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

    private com.inride.client.presentation.wallet.Transaction.Tmodel.Datum__1 getItem(int position){
        if(isPositionFooter(position)){
            return null;
        }
        return transactionInfoList.get(position);
    }


    public class ViewHolder extends RecyclerView.ViewHolder {
        public TextView textViewTransactionDate, textViewTransactionAmount, textViewTransactionTime,
                textViewTransactionType, textViewTransactionMode, tvStatusPay;
        public LinearLayout relative;
        public ViewHolder(View convertView, Context context) {
            super(convertView);
            textViewTransactionDate = (TextView) convertView.findViewById(R.id.textViewTransactionDate);
            textViewTransactionAmount = (TextView) convertView.findViewById(R.id.textViewTransactionAmount);
            textViewTransactionTime = (TextView) convertView.findViewById(R.id.textViewTransactionTime);
            textViewTransactionType = (TextView) convertView.findViewById(R.id.textViewTransactionType);
            textViewTransactionMode = (TextView) convertView.findViewById(R.id.textViewTransactionMode);
            tvStatusPay = (TextView) convertView.findViewById(R.id.tvStatusPay);
            relative = (LinearLayout) convertView.findViewById(R.id.relative);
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

}
