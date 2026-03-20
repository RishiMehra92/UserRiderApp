package com.inride.client.presentation.dialog

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

import com.google.android.material.bottomsheet.BottomSheetDialogFragment

import com.inride.client.R
import com.inride.client.presentation.adapters.MoreIssueReasonsAdapter
import com.inride.client.presentation.adapters.ui.BottomSheetMoreIssueBridge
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

        BottomSheetMoreIssueBridge.setupContent(
            composeView,
            mContext,
            { dismiss() }
        )

        return composeView
    }
}
