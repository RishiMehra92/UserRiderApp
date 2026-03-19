package com.inride.client.presentation.adapters

import android.content.Context
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.inride.client.R
import com.inride.client.data.remote.response.reasonModel.Iteam
import com.inride.client.data.remote.response.reasonModel.MoreReason
import com.inride.client.presentation.dialog.BottomSheetIssueDetailDialog
import com.inride.client.presentation.rating.RatingScreenActivityNew
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun RatingReasonList(
    feedbackReasons: ArrayList<MoreReason>,
    context: Context = LocalContext.current
) {
    val reasonsList = remember { mutableStateOf(feedbackReasons) }

    LazyColumn(modifier = Modifier.fillMaxWidth()) {
        itemsIndexed(reasonsList.value) { _, feedbackReason ->
            RatingReasonItem(
                feedbackReason = feedbackReason,
                context = context,
                onReasonUpdated = {
                    reasonsList.value = ArrayList(reasonsList.value)
                }
            )
        }
    }
}

@Composable
private fun RatingReasonItem(
    feedbackReason: MoreReason,
    context: Context,
    onReasonUpdated: () -> Unit
) {
    val selectedCount = countSelectedReason(feedbackReason)
    val showCount = selectedCount != "0"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable {
                if (context is RatingScreenActivityNew) {
                    val bottomSheet = BottomSheetIssueDetailDialog.newInstance(
                        feedbackReason.iteam as? ArrayList<Iteam> ?: ArrayList(),
                        feedbackReason.reasonText
                    )
                    bottomSheet.isCancelable = true
                    bottomSheet.show(context.mFragmentManager(), "ModalBottomSheet")

                    bottomSheet.lifecycle.addObserver(LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_DESTROY) {
                            Log.e("RatingReason", "Dismiss")
                            onReasonUpdated()
                        }
                    })
                }
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(feedbackReason.icon.takeIf { !it.isNullOrEmpty() } ?: R.drawable.ic_rating_vehicle_icon)
                    .crossfade(true)
                    .build(),
                contentDescription = "Feedback Icon",
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                PoppinsText(
                    text = feedbackReason.reasonText ?: "",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.Black
                )
            }

            if (showCount) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .background(color = InRideColors.DarkBlue, shape = CircleShape)
                        .size(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = selectedCount,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

private fun countSelectedReason(moreReason: MoreReason): String {
    var cnt = 0
    moreReason.iteam?.let { items ->
        if (items.isNotEmpty()) {
            cnt = items.count { it.isChecked }
        }
    }
    return cnt.toString()
}
