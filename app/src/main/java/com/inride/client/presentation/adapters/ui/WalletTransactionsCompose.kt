package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.wallet.Transaction.Tmodel.Datum__1
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

class WalletTransactionsCompose(
    private val context: Context
) {
    private var items: ArrayList<Datum__1> = arrayListOf()

    fun setItems(items: ArrayList<Datum__1>) {
        this.items = items
    }

    @Composable
    fun WalletTransactionsList() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items.forEach { item ->
                WalletTransactionItem(item)
            }
        }
    }

    @Composable
    private fun WalletTransactionItem(item: Datum__1) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    PoppinsText(
                        text = item.txnDate ?: "",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.Black
                    )

                    PoppinsText(
                        text = item.txnTime ?: "",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF8E8D99),
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }

                Column(
                    modifier = Modifier,
                    horizontalAlignment = Alignment.End
                ) {
                    PoppinsText(
                        text = item.data2?.getOrNull(0)?.let {
                            val reason = it.reason ?: ""
                            val txnId = it.txnId ?: ""
                            if (reason.isNotEmpty()) "$reason #$txnId" else "#$txnId"
                        } ?: "#",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF8E8D99),
                        maxLines = 1
                    )

                    PoppinsText(
                        text = item.data2?.getOrNull(0)?.let {
                            val amount = it.amount ?: "0"
                            val txnType = it.txnType ?: 0
                            val sign = if (txnType == 2) "-" else "+"
                            val currency = item.currency ?: "RS"
                            "$sign$currency$amount"
                        } ?: "",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = item.data2?.getOrNull(0)?.let {
                            if ((it.txnType ?: 0) == 2) InRideColors.RedNew else InRideColors.Black
                        } ?: InRideColors.Black,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }

            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .padding(horizontal = 15.dp)
                    .background(Color(0xFFD9D9D9))
            )
        }
    }
}
