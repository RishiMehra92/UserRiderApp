package com.inride.client.presentation.adapters

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.data.remote.response.reasonModel.MoreReason
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Compose-based adapter for displaying issue reasons with icon and text.
 * Replaces the RecyclerView-based MoreIssueReasonsAdapter.
 */
class MoreIssueReasonsAdapter {
    private val feedbackReasons: MutableState<ArrayList<MoreReason>> = mutableStateOf(ArrayList())
    private var onDismissCallback: (() -> Unit)? = null

    fun setReasons(reasons: ArrayList<MoreReason>) {
        feedbackReasons.value = reasons
    }

    fun setOnDismissCallback(callback: () -> Unit) {
        onDismissCallback = callback
    }

    @Composable
    fun MoreIssueReasonsList() {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White),
            verticalArrangement = Arrangement.Top
        ) {
            items(feedbackReasons.value, key = { it.regionId ?: it.reasonText.hashCode() }) { reason ->
                MoreIssueReasonItem(reason = reason) {
                    reason.iteam?.forEach { it.isChecked = false }
                    onDismissCallback?.invoke()
                }
            }
        }
    }

    @Composable
    private fun MoreIssueReasonItem(
        reason: MoreReason,
        onItemClick: () -> Unit
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onItemClick() }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                AsyncImage(
                    model = reason.icon,
                    contentDescription = reason.reasonText,
                    modifier = Modifier.size(24.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                PoppinsText(
                    text = reason.reasonText,
                    color = InRideColors.Black,
                    modifier = Modifier.weight(1f)
                )
            }

            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = "Navigate",
                tint = InRideColors.Black,
                modifier = Modifier.size(24.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.GreyLight)
        )
    }

    interface FeedbackReasonsListEventHandler {
        fun onLastItemSelected(selected: Boolean, name: String)
    }
}
