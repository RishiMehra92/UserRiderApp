package com.inride.client.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import com.inride.client.R;
import com.inride.client.mydialog.BottomSheetIssueDetailDialog;
import com.inride.client.responseModel.reasonModel.Iteam;


public class MoreReasonDetailAdapter extends  RecyclerView.Adapter<MoreReasonDetailAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Iteam> feedbackReasons;
    TextView btnDone ;
    TextView btn_nonSelect ;
    boolean isCdheck = false;

    public MoreReasonDetailAdapter(Context context, ArrayList<Iteam> feedbackReasons,TextView btnDone,TextView btn_nonSelect) {
        this.context = context;
        this.feedbackReasons = feedbackReasons;
        this.btnDone = btnDone;
        this.btn_nonSelect = btn_nonSelect;
    }



    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View convertView = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_feedback_reason, parent, false);
        return new ViewHolder(convertView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Iteam feedbackReason =  feedbackReasons.get(position);
        holder.textViewFeedbackReason.setText(feedbackReason.getReasonText());

        if (feedbackReason.isChecked()) {
            holder.textViewFeedbackReason.setBackgroundResource(R.drawable.button_capsule);
            holder.textViewFeedbackReason.setTextColor(context.getResources().getColor(R.color.white));
        } else {
            holder.textViewFeedbackReason.setBackgroundResource(R.drawable.capsule_white_stroke);
            holder.textViewFeedbackReason.setTextColor(context.getResources().getColor(R.color.text_color));
        }


        holder.textViewFeedbackReason.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArrayList<Iteam> currentList = feedbackReasons;
                try {
                    if (currentList.get(position).isChecked()) {
                        currentList.get(position).setChecked(false);
                    } else {
                        currentList.get(position).setChecked(true);
                    }
                    notifyDataSetChanged();
                    BottomSheetIssueDetailDialog addToQueueDialog = new BottomSheetIssueDetailDialog();
                    addToQueueDialog.showButton(btnDone,btn_nonSelect, feedbackReasons);
                    //feedbackReasonsListEventHandler.onLastItemSelected(isLastSelected(), currentList.get(position).getReasonText());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }


    public class ViewHolder extends RecyclerView.ViewHolder {
        public LinearLayout relative;
        public TextView textViewFeedbackReason;

        public ViewHolder(View convertView) {
            super(convertView);
            textViewFeedbackReason = convertView.findViewById(R.id.textViewFeedbackReason);
            textViewFeedbackReason =  convertView.findViewById(R.id.textViewFeedbackReason);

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



    public String getSelectedReasons() {
        ArrayList<Iteam> currentList = feedbackReasons;
        String reasons = "";
        if (currentList != null && currentList.size() > 0) {
            for (int i = 0; i < currentList.size(); i++) {
                if (currentList.get(i).isChecked()) {
                    reasons = reasons + currentList.get(i).getReasonText() + ",";
                }
            }
            if (!reasons.equalsIgnoreCase("")) {
                reasons = reasons.substring(0, reasons.length() - 1);
            }
        }
        return reasons;
    }

    public boolean isLastSelected() {
        ArrayList<Iteam> currentList = feedbackReasons;
        if (currentList != null && currentList.size() > 0) {
            return currentList.get(currentList.size() - 1).isChecked();
        } else {
            return false;
        }
    }


    public interface FeedbackReasonsListEventHandler {
        void onLastItemSelected(boolean selected, String name);
    }


}

