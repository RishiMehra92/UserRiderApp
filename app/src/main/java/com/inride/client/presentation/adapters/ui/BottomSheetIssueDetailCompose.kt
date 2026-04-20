package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

class BottomSheetIssueDetailCompose(
    private val context: Context,
    private val reasonText: String = "More Details"
) {
    private var onDoneClick: () -> Unit = {}
    private var onCloseClick: () -> Unit = {}

    fun setCallbacks(
        onDone: () -> Unit,
        onClose: () -> Unit
    ) {
        this.onDoneClick = onDone
        this.onCloseClick = onClose
    }

    @Composable
    fun BottomSheetIssueDetailContent() {
        val selectedCount = remember { mutableStateOf(0) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header line
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.15f)
                    .height(7.dp)
                    .background(
                        color = Color(0xFFCCCCCC),
                        shape = RoundedCornerShape(3.5.dp)
                    )
                    .padding(bottom = 8.dp)
            )

            // Title
            PoppinsText(
                text = reasonText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(15.dp, 8.dp),
                fontSize = 15.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center
            )

            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFFE8E8E8))
                    .padding(top = 8.dp)
            )

            // Recycler content area (placeholder - would contain actual recycler items in real impl)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 8.dp)
            )

            // Done button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp)
                    .padding(60.dp, 20.dp)
                    .background(
                        color = InRideColors.BlueLight,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onDoneClick() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "Done",
                    fontSize = 16.sp,
                    color = InRideColors.White
                )
            }

            // Close button (gray variant)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp)
                    .padding(60.dp, 20.dp)
                    .background(
                        color = Color(0xFFEEEEEE),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onCloseClick() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "Close",
                    fontSize = 16.sp,
                    color = InRideColors.Black
                )
            }
        }
    }
}
