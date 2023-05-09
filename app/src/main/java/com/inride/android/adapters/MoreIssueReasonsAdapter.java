package com.inride.android.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import com.inride.android.R;
import com.inride.android.activity.RatingScreenActivity;
import com.inride.android.mydialog.BottomSheetIssueDetailDialog;
import com.inride.android.mydialog.BottomSheetMoreIssueDialog;
import com.inride.android.responseModel.reasonModel.Iteam;
import com.inride.android.responseModel.reasonModel.MoreReason;


public class MoreIssueReasonsAdapter extends  RecyclerView.Adapter<MoreIssueReasonsAdapter.ViewHolder> {

    private LayoutInflater mInflater;
    private Context context;
    private ArrayList<MoreReason> feedbackReasons;
    private ArrayList<MoreReason> positiveReasons;
    private FeedbackReasonsListEventHandler feedbackReasonsListEventHandler;
    BottomSheetMoreIssueDialog bottomSheetMoreIssueDialog;

    public MoreIssueReasonsAdapter(Context context, ArrayList<MoreReason> feedbackReasons, BottomSheetMoreIssueDialog bottomSheetMoreIssueDialog) {
        this.context = context;
        this.mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.feedbackReasons = feedbackReasons;
    }




    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View convertView = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_more_issue, parent, false);
        return new ViewHolder(convertView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final MoreReason feedbackReason = feedbackReasons.get(position);
        holder.tvMoreIssueReason.setText(feedbackReason.getReasonText());

        Picasso.get().load(feedbackReason.getIcon())
                .placeholder(R.drawable.ic_fresh_item_placeholder)
                .into(holder.imgIcon);



        holder.llMaster.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(feedbackReasons.get(position).getIteam() != null && feedbackReasons.get(position).getIteam().size() > 0){
                    for (int i=0;i<feedbackReasons.get(position).getIteam().size();i++){
                        feedbackReasons.get(position).getIteam().get(i).setChecked(false);
                    }
                }
                bottomSheetMoreIssueDialog.dismiss();

            }
        });
    }


    public class ViewHolder extends RecyclerView.ViewHolder {
        public LinearLayout llMaster;
        public TextView tvMoreIssueReason;
        ImageView imgIcon;

        public ViewHolder(View convertView) {
            super(convertView);
            tvMoreIssueReason = convertView.findViewById(R.id.tvMoreIssueReason);
            llMaster =  convertView.findViewById(R.id.llMaster);
            imgIcon =  convertView.findViewById(R.id.imgIcon);
        }
    }



    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemCount() {
        return feedbackReasons.size();

    }




    public interface FeedbackReasonsListEventHandler {
        void onLastItemSelected(boolean selected, String name);
    }


}

