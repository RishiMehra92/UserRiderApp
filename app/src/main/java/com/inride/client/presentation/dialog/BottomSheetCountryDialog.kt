package com.inride.client.presentation.dialog

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.inride.client.R
import com.inride.client.presentation.composables.CountryItem
import com.inride.client.presentation.picker.Country
import com.inride.client.presentation.picker.CountryPickerModelList


class BottomSheetCountryDialog(
    private val mContext: Context,
    private val activity: Activity
) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val composeView = ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                CountryPickerScreenDialog(
                    countries = CountryPickerModelList.COUNTRIES.toList(),
                    onCountrySelected = { dismiss() },
                    onBackClicked = { dismiss() }
                )
            }
        }
        return composeView
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = BottomSheetDialog(requireActivity())
        dialog.setOnShowListener { dialogInterface ->
            val d = dialogInterface as BottomSheetDialog
            val bottomSheet = d.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let { BottomSheetBehavior.from(it).state = BottomSheetBehavior.STATE_EXPANDED }
        }
        return dialog
    }

    @Composable
    private fun CountryPickerScreenDialog(
        countries: List<Country>,
        onCountrySelected: () -> Unit,
        onBackClicked: () -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
        ) {
            IconButton(
                onClick = onBackClicked,
                modifier = Modifier.padding(8.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.back_image_new_new),
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }

            LazyColumn {
                items(countries.size) { index ->
                    val country = countries[index]
                    country.loadFlagByCode(mContext)
                    CountryItem(
                        flagResId = if (country.flag != -1) country.flag else R.drawable.placeholder,
                        countryName = country.name,
                        countryCode = country.dialCode,
                        onClick = onCountrySelected
                    )
                }
            }
        }
    }
}
