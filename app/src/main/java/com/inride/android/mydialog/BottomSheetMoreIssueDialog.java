package com.inride.android.mydialog;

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

import com.inride.android.R;
import com.inride.android.adapters.MoreIssueReasonsAdapter;
import com.inride.android.responseModel.reasonModel.MoreReason;


public class BottomSheetMoreIssueDialog extends BottomSheetDialogFragment   {

    Context mContext;
    ArrayList<MoreReason> moreReasons = new ArrayList<>();
    public BottomSheetMoreIssueDialog(Context mContext, ArrayList<MoreReason> moreReasons) {
        this.mContext = mContext;
        this.moreReasons = moreReasons;
    }



    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable
                                                      ViewGroup container, @Nullable Bundle savedInstanceState)
    {

        View v = inflater.inflate(R.layout.bottomsheet_select_more_isssue,
                                  container, false);
  
        RecyclerView recyclerMoreIssue = v.findViewById(R.id.recyclerMoreIssue);
        recyclerMoreIssue.setLayoutManager(new LinearLayoutManager(mContext,
                LinearLayoutManager.VERTICAL, false));

        TextView btnClose = v.findViewById(R.id.btnClose);
        MoreIssueReasonsAdapter moreIssueReasonsAdapter =  new MoreIssueReasonsAdapter(mContext, moreReasons,BottomSheetMoreIssueDialog.this);
        recyclerMoreIssue.setAdapter(moreIssueReasonsAdapter);

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                dismiss();
            }
        });

        return v;
    }


}