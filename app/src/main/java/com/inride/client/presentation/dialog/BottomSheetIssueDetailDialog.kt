package com.inride.client.presentation.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

import androidx.recyclerview.widget.LinearLayoutManager

import com.google.android.material.bottomsheet.BottomSheetDialogFragment

import com.inride.client.R
import com.inride.client.presentation.adapters.MoreReasonDetailAdapter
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
        val v = inflater.inflate(R.layout.bottomsheet_issue_detail, container, false)

        val tvMoreDetailFrom = v.findViewById<TextView>(R.id.tvMoreDetailFrom)
        tvMoreDetailFrom.text = reasonText

        val recyclerMoreIssueDetail = v.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerMoreIssueDetail)
        recyclerMoreIssueDetail.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)

        val btnDone = v.findViewById<TextView>(R.id.btnDone)
        val btnNonSelect = v.findViewById<TextView>(R.id.btn_nonSelect)

        val moreIssueReasonsAdapter = MoreReasonDetailAdapter(requireContext(), moreReasonsItem, btnDone, btnNonSelect)
        recyclerMoreIssueDetail.adapter = moreIssueReasonsAdapter

        btnDone.setOnClickListener { dismiss() }
        btnNonSelect.setOnClickListener { dismiss() }

        showButton(btnDone, btnNonSelect, moreReasonsItem)
        return v
    }

    fun showButton(btnDone: TextView, btnNonSelect: TextView, moreReasonsItem: ArrayList<Iteam>) {
        if (moreReasonsItem.size > 0) {
            val isCheck = moreReasonsItem.any { it.isChecked }
            if (isCheck) {
                btnDone.visibility = View.VISIBLE
                btnNonSelect.visibility = View.GONE
            } else {
                btnDone.visibility = View.GONE
                btnNonSelect.visibility = View.VISIBLE
            }
        }
    }
}
