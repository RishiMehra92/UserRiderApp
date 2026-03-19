package com.inride.client.presentation.ridehistory.RideDetail

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.domain.models.ridedetails.Payment
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Compose-based adapter for displaying payment breakdown in ride details.
 * Replaces the RecyclerView-based PaymentTypeAdapter.
 * Shows payment type on left and amount on right.
 * Colors: black for non-zero amounts, dark_blue for "SAR0" (zero amounts).
 */
class PaymentTypeAdapter(
    private val context: Context
) {
    private val payments: MutableState<ArrayList<Payment>> = mutableStateOf(ArrayList())
    private var currency: String = ""

    fun setPaymentList(paymentList: ArrayList<Payment>, currencyCode: String) {
        payments.value = paymentList
        currency = currencyCode
    }

    @Composable
    fun PaymentList() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            payments.value.forEach { payment ->
                PaymentRow(payment = payment)
            }
        }
    }

    @Composable
    private fun PaymentRow(payment: Payment) {
        val amount = payment.amount ?: ""
        val isZeroAmount = amount == "SAR0"
        val textColor = if (isZeroAmount) InRideColors.DarkBlue else InRideColors.Black

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(InRideColors.White)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Payment Type Label (Left)
            PoppinsText(
                text = payment.lable ?: "",
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                fontSize = 18.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                color = textColor
            )

            // Payment Amount (Right)
            PoppinsText(
                text = amount,
                modifier = Modifier.padding(start = 8.dp),
                fontSize = 18.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                color = textColor
            )
        }
    }
}
