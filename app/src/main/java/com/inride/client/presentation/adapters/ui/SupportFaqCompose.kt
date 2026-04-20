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
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.data.remote.response.rideissue.Datum
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

class SupportFaqCompose(
    private val context: Context
) {
    private var items: ArrayList<Datum> = arrayListOf()
    private var callback: SupportFaqCallback? = null

    fun setItems(items: ArrayList<Datum>, callback: SupportFaqCallback) {
        this.items = items
        this.callback = callback
    }

    @Composable
    fun SupportFaqList() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items.forEach { item ->
                SupportFaqItem(item)
            }
        }
    }

    @Composable
    private fun SupportFaqItem(item: Datum) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val position = items.indexOf(item)
                    callback?.onClick(position, item)
                }
                .background(InRideColors.White)
        ) {
            // Separator line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .padding(horizontal = 20.dp)
                    .background(Color(0xFFD9D9D9)) // greyview color
            )

            // Content row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(
                    text = item.text ?: "",
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    color = InRideColors.Black,
                    maxLines = 2
                )

                Icon(
                    painter = painterResource(id = R.drawable.forward_arrow_right_24),
                    contentDescription = null,
                    tint = InRideColors.Black,
                    modifier = Modifier
                        .padding(end = 20.dp)
                )
            }
        }
    }

    interface SupportFaqCallback {
        fun onClick(position: Int, item: Datum)
    }
}
