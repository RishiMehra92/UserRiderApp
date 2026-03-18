package com.inride.client.presentation.dialog

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

import androidx.recyclerview.widget.LinearLayoutManager

import com.google.android.material.bottomsheet.BottomSheetDialogFragment

import com.inride.client.R
import com.inride.client.presentation.adapters.MoreIssueReasonsAdapter
import com.inride.client.data.remote.response.reasonModel.MoreReason


class BottomSheetMoreIssueDialog(
    private val mContext: Context,
    private val moreReasons: ArrayList<MoreReason> = arrayListOf()
) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v = inflater.inflate(R.layout.bottomsheet_select_more_isssue, container, false)

        val recyclerMoreIssue = v.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerMoreIssue)
        recyclerMoreIssue.layoutManager = LinearLayoutManager(mContext, LinearLayoutManager.VERTICAL, false)

        val btnClose = v.findViewById<TextView>(R.id.btnClose)
        val moreIssueReasonsAdapter = MoreIssueReasonsAdapter(mContext, moreReasons, this)
        recyclerMoreIssue.adapter = moreIssueReasonsAdapter

        btnClose.setOnClickListener { dismiss() }

        return v
    }
}
