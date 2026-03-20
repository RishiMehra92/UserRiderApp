package com.inride.client.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun AddCardDialogLayout(
    onCrossClick: () -> Unit = {},
    onCardSelected: (cardNumber: String) -> Unit = {},
    onNextClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(
                color = InRideColors.White,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(10.dp)
    ) {
        // Drag handle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .background(
                    color = InRideColors.GreyLight2,
                    shape = RoundedCornerShape(3.5.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp, 7.dp)
                    .background(
                        color = InRideColors.GreyLight2,
                        shape = RoundedCornerShape(3.5.dp)
                    )
            )
        }

        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = "Add Funds From",
                fontSize = 20.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = InRideColors.Black,
                modifier = Modifier.weight(1f)
            )

            Icon(
                painter = painterResource(id = R.drawable.ic_cross_internal),
                contentDescription = "Close",
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onCrossClick() },
                tint = InRideColors.Black
            )
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.GreyLight)
        )

        // Card selection
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_debit_card),
                contentDescription = "Card",
                modifier = Modifier.size(25.dp, 22.dp),
                tint = InRideColors.Black
            )

            PoppinsText(
                text = "Card",
                fontSize = 18.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                color = InRideColors.Black,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp, end = 10.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Icon(
                painter = painterResource(id = R.drawable.ic_selected_cards),
                contentDescription = "Selected",
                modifier = Modifier
                    .size(25.dp)
                    .clickable { onCardSelected("card") },
                tint = InRideColors.Black
            )
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.GreyLight)
        )

        // Next button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp, 15.dp)
                .height(50.dp)
                .background(
                    color = InRideColors.LightPink,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable { onNextClick() },
            contentAlignment = Alignment.Center
        ) {
            PoppinsText(
                text = "NEXT",
                fontSize = 15.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = InRideColors.White
            )
        }
    }
}
