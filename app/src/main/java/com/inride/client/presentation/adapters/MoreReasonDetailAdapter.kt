package com.inride.client.presentation.adapters

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.inride.client.data.remote.response.reasonModel.Iteam
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Compose-based adapter for displaying feedback reason chips with togglable selection.
 * Replaces the RecyclerView-based MoreReasonDetailAdapter.
 */
class MoreReasonDetailAdapter {
    private val feedbackReasons: MutableState<ArrayList<Iteam>> = mutableStateOf(ArrayList())
    private var onSelectionChangedCallback: ((ArrayList<Iteam>) -> Unit)? = null

    fun setReasons(reasons: ArrayList<Iteam>) {
        feedbackReasons.value = reasons
    }

    fun setOnSelectionChangedCallback(callback: (ArrayList<Iteam>) -> Unit) {
        onSelectionChangedCallback = callback
    }

    fun getSelectedReasons(): String {
        return feedbackReasons.value
            .filter { it.isChecked }
            .joinToString(",") { it.reasonText }
    }

    fun isLastSelected(): Boolean {
        return feedbackReasons.value.lastOrNull()?.isChecked ?: false
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun ReasonDetailList() {
        FlowRow(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            feedbackReasons.value.forEach { reason ->
                ReasonChip(
                    reason = reason,
                    onChipClick = {
                        reason.isChecked = !reason.isChecked
                        onSelectionChangedCallback?.invoke(feedbackReasons.value)
                    }
                )
            }
        }
    }

    @Composable
    private fun ReasonChip(
        reason: Iteam,
        onChipClick: () -> Unit
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = if (reason.isChecked) InRideColors.DarkBlue else Color.Transparent,
                    shape = RoundedCornerShape(24.dp)
                )
                .border(
                    width = 1.dp,
                    color = if (reason.isChecked) InRideColors.DarkBlue else InRideColors.Black,
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable { onChipClick() }
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            PoppinsText(
                text = reason.reasonText,
                color = if (reason.isChecked) InRideColors.White else InRideColors.Black
            )
        }
    }

    interface FeedbackReasonsListEventHandler {
        fun onLastItemSelected(selected: Boolean, name: String)
    }
}
