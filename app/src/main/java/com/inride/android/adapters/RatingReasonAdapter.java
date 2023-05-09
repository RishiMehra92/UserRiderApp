package com.inride.android.adapters;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import com.inride.android.R;
import com.inride.android.activity.RatingScreenActivity;
import com.inride.android.mydialog.BottomSheetIssueDetailDialog;
import com.inride.android.mydialog.BottomSheetMoreIssueDialog;
import com.inride.android.responseModel.reasonModel.Iteam;
import com.inride.android.responseModel.reasonModel.MoreReason;
import com.inride.android.responseModel.reasonModel.Reason;
import com.squareup.picasso.Picasso;


public class RatingReasonAdapter extends RecyclerView.Adapter<RatingReasonAdapter.HomePlaceHolder>{

    private Context context;

    private ArrayList<MoreReason> searchResults;
    BottomSheetMoreIssueDialog bottomSheetMoreIssueDialog;


    public RatingReasonAdapter(Context context, ArrayList<MoreReason> searchResults)
            throws IllegalStateException{
        if(context instanceof Activity) {
            this.context = context;
            this.searchResults = searchResults;
            this.bottomSheetMoreIssueDialog = bottomSheetMoreIssueDialog;

        }
        else{
            throw new IllegalStateException("context passed is not of Activity type");
        }
    }

    public static class HomePlaceHolder extends RecyclerView.ViewHolder {

        TextView textViewFeedbackReason,tvSelectedCount;
        RelativeLayout frameClick;
        ImageView imgIcon;

        public HomePlaceHolder(View v) {
            super(v);
            textViewFeedbackReason = v.findViewById(R.id.textViewFeedbackReason);
            frameClick = v.findViewById(R.id.frameClick);
            imgIcon = v.findViewById(R.id.imgIcon);
            tvSelectedCount = v.findViewById(R.id.tvSelectedCount);
        }

    }

    public void setList(ArrayList<MoreReason> searchResults){
        this.searchResults = searchResults;
        notifyDataSetChanged();
    }


    @Override
    public HomePlaceHolder onCreateViewHolder(ViewGroup parent,
                                                                     int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_feedback_reason, parent, false);
        HomePlaceHolder vh = new HomePlaceHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull HomePlaceHolder holder, int position) {

        MoreReason feedbackReason = searchResults.get(position);
        holder.textViewFeedbackReason.setText(feedbackReason.getReasonText());

        if(countSelectedReason(feedbackReason).equals("0")){
            holder.tvSelectedCount.setVisibility(View.GONE);
        }else{
            holder.tvSelectedCount.setVisibility(View.VISIBLE);
        }

        holder.tvSelectedCount.setText(countSelectedReason(feedbackReason));

        if(feedbackReason.getIcon() != null && !feedbackReason.getIcon().equals("")){
            Picasso.get()
                    .load(feedbackReason.getIcon())
                    .placeholder(R.drawable.ic_rating_vehicle_icon)
                    .into(holder.imgIcon);
        }else{
            Picasso.get()
                    .load(R.drawable.ic_rating_vehicle_icon)
                    .placeholder(R.drawable.ic_rating_vehicle_icon)
                    .into(holder.imgIcon);
        }

        holder.frameClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(searchResults != null && searchResults.size()>0){

                    BottomSheetIssueDetailDialog bottomSheet = new BottomSheetIssueDetailDialog(context,
                            (ArrayList<Iteam>) searchResults.get(position).getIteam(),searchResults.get(position).getReasonText());
                    bottomSheet.setCancelable(false);
                    bottomSheet.show( ((RatingScreenActivity) context).mFragmentManager(), "ModalBottomSheet");

                    bottomSheet.getLifecycle().addObserver((LifecycleEventObserver) (source, event) -> {
                        if(event == Lifecycle.Event.ON_DESTROY)
                        {
                            Log.e("dheeeeeeeee","Dismiss");
                            notifyDataSetChanged();
                        }
                    });
                }
            }
        });

    }

    public String  countSelectedReason(MoreReason moreReason ){
        int cnt = 0;
        if(moreReason.getIteam() != null && moreReason.getIteam().size()>0){
            for (int i=0;i<moreReason.getIteam().size();i++){
                if(moreReason.getIteam().get(i).isChecked()){
                    cnt = cnt + 1;
                }
            }
        }
        return cnt+"";
    }

    @Override
    public int getItemCount() {
        return searchResults.size();
    }

}
