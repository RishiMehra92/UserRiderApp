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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun IssueRegionSubmitView(
    onSupportCaseClick: () -> Unit = {},
    onRideOneClick: () -> Unit = {},
    onRideTwoClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Support case section
        PoppinsText(
            text = "Support case",
            fontSize = 12.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.Black,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        SupportCaseRow(
            icon = R.drawable.ic_supportcase,
            title = "Inbox",
            subtitle = "View open chats",
            onClick = onSupportCaseClick
        )

        // Get help with recent ride section
        PoppinsText(
            text = "Get help with recent ride",
            fontSize = 12.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = InRideColors.Black,
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
        )

        RideRow(
            icon = R.drawable.ic_white_circle,
            location = "Main Gate,Tala Mall",
            time = "Mar 25 at 3:28 PM",
            status = "Cancelled",
            onClick = onRideOneClick
        )

        RideRow(
            icon = R.drawable.ic_white_circle,
            location = "Main Gate,Tala Mall",
            time = "Mar 25 at 3:28 PM",
            status = "Cancelled",
            onClick = onRideTwoClick,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
fun SupportCaseRow(
    icon: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(
                color = InRideColors.GreyLight3,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = "Icon",
            modifier = Modifier.size(35.dp),
            tint = InRideColors.Black
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 15.dp)
        ) {
            PoppinsText(
                text = title,
                fontSize = 14.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                color = InRideColors.Black,
                maxLines = 1
            )

            PoppinsText(
                text = subtitle,
                fontSize = 11.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                color = InRideColors.GreyText,
                modifier = Modifier.padding(top = 5.dp),
                maxLines = 1
            )
        }

        Icon(
            painter = painterResource(id = R.drawable.ic_right_arrow),
            contentDescription = "Next",
            modifier = Modifier.size(15.dp, 20.dp),
            tint = InRideColors.Black
        )
    }
}

@Composable
fun RideRow(
    icon: Int,
    location: String,
    time: String,
    status: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = InRideColors.GreyLight3,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = "Icon",
            modifier = Modifier.size(35.dp),
            tint = InRideColors.Black
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 15.dp)
        ) {
            PoppinsText(
                text = location,
                fontSize = 14.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                color = InRideColors.Black,
                maxLines = 1
            )

            PoppinsText(
                text = time,
                fontSize = 11.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                color = InRideColors.GreyText,
                modifier = Modifier.padding(top = 5.dp),
                maxLines = 1
            )
        }

        PoppinsText(
            text = status,
            fontSize = 14.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
            color = InRideColors.GreyText
        )
    }
}
