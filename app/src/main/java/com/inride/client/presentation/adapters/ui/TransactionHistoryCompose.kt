package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import com.inride.client.presentation.wallet.TransactionModel.Tnx
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

class TransactionHistoryCompose(
    private val context: Context
) {
    private var items: ArrayList<Tnx> = arrayListOf()

    fun setItems(items: ArrayList<Tnx>) {
        this.items = items
    }

    @Composable
    fun TransactionHistoryList() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items.forEach { item ->
                TransactionHistoryItemCard(item)
            }
        }
    }

    @Composable
    private fun TransactionHistoryItemCard(item: Tnx) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = InRideColors.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                // Header: Date and Amount
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PoppinsText(
                        text = "Send To",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF8E8D99)
                    )

                    PoppinsText(
                        text = item.tnxStatus?.toString() ?: "",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF9A426)
                    )

                    PoppinsText(
                        text = item.amount?.toString() ?: "0",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.Black
                    )
                }

                // Name and Date
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PoppinsText(
                        text = item.receiver_name ?: "",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        color = InRideColors.Black,
                        modifier = Modifier.weight(1f)
                    )

                    PoppinsText(
                        text = item.createdOn ?: "",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        color = InRideColors.Black
                    )
                }

                // Mobile
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PoppinsText(
                        text = item.receiver_no ?: "",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF8E8D99),
                        modifier = Modifier.weight(1f)
                    )

                    PoppinsText(
                        text = item.paymentNote ?: "",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF8E8D99)
                    )
                }

                // Accept/Reject Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .background(
                                color = Color(0xFFE96C90),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        PoppinsText(
                            text = "Accept",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InRideColors.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .background(
                                color = Color(0xFF4D4D4D),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        PoppinsText(
                            text = "Reject",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InRideColors.White
                        )
                    }
                }

                // Divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .padding(top = 10.dp)
                        .background(Color(0xFFD9D9D9))
                )
            }
        }
    }
}
