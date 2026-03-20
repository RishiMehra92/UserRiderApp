package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

data class CancelOption(val name: String?, var checked: Boolean = false)

class CancelOptionsCompose(
    private val context: Context
) {
    private var items: ArrayList<CancelOption> = arrayListOf()
    private var callback: CancelOptionsCallback? = null

    fun setItems(items: ArrayList<CancelOption>, callback: CancelOptionsCallback) {
        this.items = items
        this.callback = callback
    }

    @Composable
    fun CancelOptionsList() {
        val selectedIndex = remember { mutableStateOf(-1) }

        // Update selected index based on items state
        items.forEachIndexed { index, item ->
            if (item.checked && selectedIndex.value != index) {
                selectedIndex.value = index
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items.forEachIndexed { index, item ->
                CancelOptionItem(
                    option = item,
                    isSelected = selectedIndex.value == index,
                    onSelect = {
                        items.forEach { it.checked = false }
                        items[index].checked = true
                        selectedIndex.value = index
                        callback?.onOptionSelected(index, item)
                    }
                )
            }
        }
    }

    @Composable
    private fun CancelOptionItem(
        option: CancelOption,
        isSelected: Boolean,
        onSelect: () -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelect() }
                .background(InRideColors.White)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                PoppinsText(
                    text = option.name ?: "",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                    color = InRideColors.Black,
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                )

                Icon(
                    painter = painterResource(
                        id = if (isSelected) R.drawable.ic_selected_radio else R.drawable.ic_radio_button
                    ),
                    contentDescription = null,
                    tint = InRideColors.DarkBlue,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                )
            }

            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .padding(horizontal = 15.dp)
                    .background(InRideColors.GreyLight2)
            )
        }
    }

    interface CancelOptionsCallback {
        fun onOptionSelected(position: Int, option: CancelOption)
    }
}
