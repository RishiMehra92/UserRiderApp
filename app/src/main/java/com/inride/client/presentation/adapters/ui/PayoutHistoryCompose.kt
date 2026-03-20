package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.core.common.Preferences
import com.inride.client.core.util.DateOperations
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.wallet.payoutlist.PayloutListResponse

class PayoutHistoryCompose(
    private val context: Context
) {
    private var items: ArrayList<PayloutListResponse.Datum> = arrayListOf()
    private var callback: PayoutHistoryCallback? = null

    fun setItems(items: ArrayList<PayloutListResponse.Datum>, callback: PayoutHistoryCallback) {
        this.items = items
        this.callback = callback
    }

    @Composable
    fun PayoutHistoryList() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items.forEach { item ->
                PayoutHistoryItem(item)
            }
        }
    }

    @Composable
    private fun PayoutHistoryItem(item: PayloutListResponse.Datum) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 0.dp, vertical = 5.dp),
            shape = RoundedCornerShape(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            colors = CardDefaults.cardColors(containerColor = InRideColors.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InRideColors.White)
                    .padding(10.dp)
            ) {
                // Payment Request and Amount
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PoppinsText(
                        text = item.createdAt ?: "Payment Request",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.DarkBlue,
                        modifier = Modifier.weight(1f)
                    )

                    PoppinsText(
                        text = "${Preferences.get(context, Preferences.CURRENCY)} ${item.amount}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.Black
                    )
                }

                // Status and Date
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PoppinsText(
                        text = item.payout_status_text ?: "Pending",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InRideColors.DarkBlue,
                        modifier = Modifier.weight(1f)
                    )

                    PoppinsText(
                        text = DateOperations.convertDateViaFormat(item.createdAt),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        color = InRideColors.Black
                    )
                }

                // Statement
                PoppinsText(
                    text = item.adminComment ?: "",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    color = InRideColors.Black,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                )

                // Divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .padding(top = 15.dp)
                        .background(InRideColors.GreyLight)
                )
            }
        }
    }

    interface PayoutHistoryCallback {
        fun onShowMoreClick()
    }
}
