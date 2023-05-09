package com.inride.android.RideIssueSupport;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import com.inride.android.R;
import com.inride.android.RideHistory.RideSummaryModel._2;

public class SupportFAQItemsAdapter extends RecyclerView.Adapter<SupportFAQItemsAdapter.ViewHolder> {

    private Activity activity;
    private int rowLayout;
    private ArrayList<com.inride.android.responseModel.rideissue.Datum> items = new ArrayList<>();
    private Callback callback;

    public SupportFAQItemsAdapter(ArrayList<com.inride.android.responseModel.rideissue.Datum> items, Activity activity, int rowLayout, Callback callback) {
        if(items != null){
            this.items = items;
        }
        this.activity = activity;
        this.rowLayout = rowLayout;
        this.callback = callback;
    }

    public void setResults(ArrayList<com.inride.android.responseModel.rideissue.Datum> items){
        this.items = items;
        notifyDataSetChanged();
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(rowLayout, parent, false);

        RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT);
        v.setLayoutParams(layoutParams);

        //ASSL.DoMagic(v);
        return new ViewHolder(v, activity);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        com.inride.android.responseModel.rideissue.Datum supportFAq = items.get(position);
        holder.textViewFaqItemName.setText(supportFAq.getText());
        holder.root.setTag(position);
        holder.root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int clickedPosition = (int) v.getTag();
                callback.onClick(clickedPosition, items.get(clickedPosition));
            }
        });

        if(position == getItemCount()-1){
            holder.imageViewSep.setVisibility(View.GONE);
        }
        else{
            holder.imageViewSep.setVisibility(View.VISIBLE);
        }

	}

    @Override
    public int getItemCount() {
        return items == null ? 0 : items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        public RelativeLayout root;
        public TextView textViewFaqItemName;
        public ImageView imageViewSep;
        public ViewHolder(View itemView, Activity activity) {
            super(itemView);
            root =   itemView.findViewById(R.id.root);
            textViewFaqItemName = (TextView)itemView.findViewById(R.id.textViewFaqItemName);

            imageViewSep = (ImageView) itemView.findViewById(R.id.imageViewSep);
        }
    }

    public interface Callback{
        void onClick(int position, com.inride.android.responseModel.rideissue.Datum supportFAq);
    }

}
