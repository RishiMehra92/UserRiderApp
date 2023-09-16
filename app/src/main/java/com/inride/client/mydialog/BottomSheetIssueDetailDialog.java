package com.inride.client.mydialog;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;

import com.inride.client.R;
import com.inride.client.adapters.MoreReasonDetailAdapter;
import com.inride.client.responseModel.reasonModel.Iteam;


public class BottomSheetIssueDetailDialog extends BottomSheetDialogFragment   {

    Context mContext;
    String reasonText;
    ArrayList<Iteam> moreReasonsItem = new ArrayList<>();
     public BottomSheetIssueDetailDialog(Context mContext, ArrayList<Iteam> moreReasonsItem, String reasonText) {
        this.mContext = mContext;
        this.moreReasonsItem = moreReasonsItem;
        this.reasonText = reasonText;
     }



    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable
                                                      ViewGroup container, @Nullable Bundle savedInstanceState)
    {

        View v = inflater.inflate(R.layout.bottomsheet_issue_detail,
                                  container, false);
  
        TextView tvMoreDetailFrom = v.findViewById(R.id.tvMoreDetailFrom);
        tvMoreDetailFrom.setText(reasonText);
        RecyclerView recyclerMoreIssueDetail = v.findViewById(R.id.recyclerMoreIssueDetail);
        recyclerMoreIssueDetail.setLayoutManager(new LinearLayoutManager(mContext,
                LinearLayoutManager.VERTICAL, false));

        TextView btnDone = v.findViewById(R.id.btnDone);
         MoreReasonDetailAdapter moreIssueReasonsAdapter =  new MoreReasonDetailAdapter(mContext, moreReasonsItem);
        recyclerMoreIssueDetail.setAdapter(moreIssueReasonsAdapter);



        btnDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {

                dismiss();
            }
        });

        return v;
    }


}