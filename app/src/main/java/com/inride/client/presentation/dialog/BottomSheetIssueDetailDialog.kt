package com.inride.client.presentation.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

import com.google.android.material.bottomsheet.BottomSheetDialogFragment

import com.inride.client.R
import com.inride.client.presentation.adapters.MoreReasonDetailAdapter
import com.inride.client.presentation.adapters.ui.BottomSheetIssueDetailBridge
import com.inride.client.data.remote.response.reasonModel.Iteam


class BottomSheetIssueDetailDialog : BottomSheetDialogFragment() {

    private var reasonText: String? = null
    private var moreReasonsItem: ArrayList<Iteam> = arrayListOf()

    companion object {
        fun newInstance(
            moreReasonsItem: ArrayList<Iteam>,
            reasonText: String
        ): BottomSheetIssueDetailDialog {
            return BottomSheetIssueDetailDialog().apply {
                this.moreReasonsItem = moreReasonsItem
                this.reasonText = reasonText
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val moreIssueReasonsAdapter = MoreReasonDetailAdapter()
        moreIssueReasonsAdapter.setReasons(moreReasonsItem)
        moreIssueReasonsAdapter.setOnSelectionChangedCallback { selectedReasons ->
            // Handle selection changes if needed
        }

        val composeView = ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                moreIssueReasonsAdapter.ReasonDetailList()
            }
        }

        BottomSheetIssueDetailBridge.setupContent(
            composeView,
            requireContext(),
            reasonText ?: "More Details",
            { dismiss() },
            { dismiss() }
        )

        return composeView
    }
}
