package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

class DateTitleCompose(
    private val context: Context
) {
    private var items: ArrayList<DateTitleItem> = arrayListOf()

    data class DateTitleItem(
        val dateMonth: String?,
        val transactionItems: List<Any>? = null
    )

    fun setItems(items: ArrayList<DateTitleItem>) {
        this.items = items
    }

    @Composable
    fun DateTitleList() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items.forEach { item ->
                DateTitleItemView(item)
            }
        }
    }

    @Composable
    private fun DateTitleItemView(item: DateTitleItem) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
                .padding(vertical = 5.dp)
        ) {
            PoppinsText(
                text = item.dateMonth ?: "",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.GreyText,
                modifier = Modifier.padding(start = 20.dp, top = 10.dp, bottom = 5.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(horizontal = 5.dp, vertical = 5.dp)
            ) {
                // Placeholder for nested RecyclerView with transaction items
                // In a full Compose migration, this would be replaced with a Composable list
            }
        }
    }
}
