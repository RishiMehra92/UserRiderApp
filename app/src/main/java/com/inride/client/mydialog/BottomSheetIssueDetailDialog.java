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
    } public BottomSheetIssueDetailDialog() {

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
        TextView btn_nonSelect = v.findViewById(R.id.btn_nonSelect);
        MoreReasonDetailAdapter moreIssueReasonsAdapter =  new MoreReasonDetailAdapter(mContext, moreReasonsItem,btnDone,btn_nonSelect);
        recyclerMoreIssueDetail.setAdapter(moreIssueReasonsAdapter);



        btnDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {

                dismiss();
            }
        });  btn_nonSelect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                dismiss();
            }
        });
        showButton(btnDone,btn_nonSelect,moreReasonsItem);
        return v;
    }
    public void showButton(TextView btnDone, TextView btn_nonSelect, ArrayList<Iteam> moreReasonsItem){
        boolean isCheck = false;
        if ( moreReasonsItem.size()>0){
            for (int i = 0; i <  moreReasonsItem.size(); i++) {
                if ( moreReasonsItem.get(i).isChecked()) {
                    isCheck = true;
                }
            }
            if (isCheck){
                btnDone.setVisibility(View.VISIBLE);
                btn_nonSelect.setVisibility(View.GONE);
            }else {
                btnDone.setVisibility(View.GONE);
                btn_nonSelect.setVisibility(View.VISIBLE);
            }
        }

    }


}