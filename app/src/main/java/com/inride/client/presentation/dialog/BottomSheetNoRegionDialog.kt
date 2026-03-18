package com.inride.client.presentation.dialog

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout

import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

import com.inride.client.R
import com.inride.client.presentation.home.HomeActivityNew


class BottomSheetNoRegionDialog(
    private val mContext: Context,
    private val activity: Activity
) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v = inflater.inflate(R.layout.bottomsheet_no_region, container, false)

        val imgBack = v.findViewById<android.widget.ImageView>(R.id.imgBack)
        val btnConfirm = v.findViewById<Button>(R.id.btnConfirm)

        btnConfirm.setOnClickListener { dismiss() }

        imgBack.setOnClickListener {
            dismiss()
            val i = Intent(mContext, HomeActivityNew::class.java)
            startActivity(i)
            activity.finishAffinity()
        }

        return v
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = BottomSheetDialog(requireActivity())
        dialog.setContentView(R.layout.bottomsheet_no_region)
        dialog.setOnShowListener { dialogInterface ->
            val d = dialogInterface as BottomSheetDialog
            val bottomSheet = d.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let { BottomSheetBehavior.from(it).state = BottomSheetBehavior.STATE_EXPANDED }
        }
        return dialog
    }
}
