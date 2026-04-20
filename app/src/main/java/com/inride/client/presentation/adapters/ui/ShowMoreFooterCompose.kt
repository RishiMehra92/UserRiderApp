package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

class ShowMoreFooterCompose(
    private val context: Context
) {
    private var callback: ShowMoreCallback? = null

    fun setCallback(callback: ShowMoreCallback) {
        this.callback = callback
    }

    @Composable
    fun ShowMoreFooter() {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    callback?.onShowMoreClick()
                }
                .background(InRideColors.White)
                .padding(10.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(
                    text = context.getString(R.string.show_more_camel_case),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.GreyButton,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                )

                repeat(3) { index ->
                    Icon(
                        painter = painterResource(id = R.drawable.ellipse),
                        contentDescription = null,
                        tint = InRideColors.GreyButton,
                        modifier = Modifier
                            .size(10.dp)
                            .padding(start = if (index > 0) 5.dp else 0.dp)
                    )
                }
            }
        }
    }

    interface ShowMoreCallback {
        fun onShowMoreClick()
    }
}
