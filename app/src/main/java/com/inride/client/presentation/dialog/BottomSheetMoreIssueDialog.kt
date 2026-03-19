package com.inride.client.presentation.dialog

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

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

        val recyclerMoreIssue = v.findViewById<ViewGroup>(R.id.recyclerMoreIssue)

        val btnClose = v.findViewById<TextView>(R.id.btnClose)
        val moreIssueReasonsAdapter = MoreIssueReasonsAdapter()
        moreIssueReasonsAdapter.setReasons(moreReasons)
        moreIssueReasonsAdapter.setOnDismissCallback {
            dismiss()
        }

        val composeView = ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                moreIssueReasonsAdapter.MoreIssueReasonsList()
            }
        }
        val parent = recyclerMoreIssue.parent as ViewGroup
        val index = parent.indexOfChild(recyclerMoreIssue)
        parent.removeView(recyclerMoreIssue)
        parent.addView(composeView, index, recyclerMoreIssue.layoutParams)

        btnClose.setOnClickListener { dismiss() }

        return v
    }
}
