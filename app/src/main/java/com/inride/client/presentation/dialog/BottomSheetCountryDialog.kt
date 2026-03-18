package com.inride.client.presentation.dialog

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout

import androidx.recyclerview.widget.LinearLayoutManager

import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.inride.client.R
import com.inride.client.presentation.adapters.CountryCodeAdapter
import com.inride.client.presentation.picker.CountryPickerModelList


class BottomSheetCountryDialog(
    private val mContext: Context,
    private val activity: Activity
) : BottomSheetDialogFragment() {

    private var countryCodeAdapter: CountryCodeAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v = inflater.inflate(R.layout.layout_select_country, container, false)

        val imgBack = v.findViewById<android.widget.ImageView>(R.id.imgBack)
        val recyclerCountry = v.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerCountry)
        recyclerCountry.layoutManager = LinearLayoutManager(requireActivity())

        countryCodeAdapter = CountryCodeAdapter(mContext, CountryPickerModelList.COUNTRIES)
        recyclerCountry.adapter = countryCodeAdapter

        imgBack.setOnClickListener { dismiss() }

        return v
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = BottomSheetDialog(requireActivity())
        dialog.setContentView(R.layout.layout_select_country)
        dialog.setOnShowListener { dialogInterface ->
            val d = dialogInterface as BottomSheetDialog
            val bottomSheet = d.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let { BottomSheetBehavior.from(it).state = BottomSheetBehavior.STATE_EXPANDED }
        }
        return dialog
    }
}
