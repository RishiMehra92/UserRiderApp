package com.inride.android.RideHistory;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.ArrayList;

import com.inride.android.Models.rideHistory.Datum;
import com.inride.android.Models.rideHistory.RideHistoryModel;
import com.inride.android.R;

public class RideTransactionsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_FOOTER = 2;
    private static final int TYPE_ITEM = 1;
    private Activity activity;
    private ArrayList<com.inride.android.Models.rideHistory.Datum> historyData;
    private int totalRides;
    private Callback callback;
    private Boolean isTitleVisible;

    private DecimalFormat decimalFormat = new DecimalFormat("#.#");
    private DecimalFormat decimalFormatNoDec = new DecimalFormat("#");
    private int fromTickit;

    public RideTransactionsAdapter(ArrayList<com.inride.android.Models.rideHistory.Datum> historyData, Activity activity, Callback callback,
                                   int totalRides,int fromTickit) {
        this.historyData = historyData;
        this.activity = activity;
        this.callback = callback;
        this.totalRides = totalRides;
        this.totalRides = totalRides;
        this.fromTickit = fromTickit;
    }

    public void notifyList(int totalRides,ArrayList<com.inride.android.Models.rideHistory.Datum> mHistoryData) {
        historyData.clear();
        this.totalRides = totalRides;
        historyData.addAll(mHistoryData);
        this.notifyDataSetChanged();
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == TYPE_FOOTER) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_show_more, parent, false);
            RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
            v.setLayoutParams(layoutParams);
            return new ViewFooterHolder(v, activity);
        } else {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_date_title, parent, false);
            RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
            v.setLayoutParams(layoutParams);
            return new ViewHolder(v, activity);
        }
    }


    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder viewholder, int position) {
        com.inride.android.Models.rideHistory.Datum orderHistory = getItem(position);
        if (viewholder instanceof ViewHolder && orderHistory != null) {
            ViewHolder holder = (ViewHolder) viewholder;
            if (fromTickit==0){
                holder.txt_Month.setVisibility(View.GONE);
            }else {
                holder.txt_Month.setVisibility(View.VISIBLE);
                holder.txt_Month.setText(orderHistory.getKey());
                if(orderHistory.getKey() != null){
                    holder.txt_Month.setVisibility(View.VISIBLE);
                }else{
                    holder.txt_Month.setVisibility(View.GONE);
                }
            }




            RideHistoryAdapter rideHistoryAdapter = new RideHistoryAdapter((ArrayList<com.inride.android.Models.rideHistory.Datum__1>) orderHistory.getData(), activity,callback,fromTickit);
            holder.recyclerInsideTrans.setAdapter(rideHistoryAdapter);

        } else if (viewholder instanceof ViewFooterHolder) {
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
        if (historyData == null || historyData.size() == 0) {
            return 0;
        } else {
            if (totalRides > historyData.size()) {
                return historyData.size() + 1;
            } else {
                return historyData.size();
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
        return position == historyData.size();
    }

    private com.inride.android.Models.rideHistory.Datum getItem(int position) {
        if (isPositionFooter(position)) {
            return null;
        }
        return historyData.get(position);
    }


    public class ViewHolder extends RecyclerView.ViewHolder {
        public TextView txt_Month;
        RecyclerView recyclerInsideTrans;

        public ViewHolder(View convertView, Activity context) {
            super(convertView);
            recyclerInsideTrans =  convertView.findViewById(R.id.recyclerInsideTrans);
            recyclerInsideTrans.setLayoutManager(new LinearLayoutManager(activity));
            txt_Month = (TextView) convertView.findViewById(R.id.txt_Month);
        }
    }


    public class ViewFooterHolder extends RecyclerView.ViewHolder {
        public LinearLayout relativeLayoutShowMore;
        public TextView textViewShowMore;

        public ViewFooterHolder(View convertView, Activity context) {
            super(convertView);
            relativeLayoutShowMore =   convertView.findViewById(R.id.relativeLayoutShowMore);
            textViewShowMore = (TextView) convertView.findViewById(R.id.textViewShowMore);
            textViewShowMore.setText(context.getResources().getString(R.string.show_more));
        }
    }

    public interface Callback {
        void onClick(int position, com.inride.android.Models.rideHistory.Datum__1 rideInfo);

        void onShowMoreClick();

    }


}
