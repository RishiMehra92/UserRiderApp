package com.inride.client.presentation.wallet.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.noRippleClickable

data class TransferHistoryItem(
    val id: Int,
    val label: String,
    val name: String,
    val mobile: String,
    val amount: String,
    val date: String,
    val time: String,
    val transactionId: String = "",
    val statusText: String?,
    val showButtons: Boolean,
    val isAcceptLoading: Boolean = false,
    val isRejectLoading: Boolean = false
)

data class TransferHistoryUiState(
    val items: List<TransferHistoryItem> = emptyList(),
    val isSentTab: Boolean = true,
    val isLoading: Boolean = false
)

@Composable
fun TransferHistoryScreen(
    uiState: TransferHistoryUiState,
    onBackClick: () -> Unit,
    onSentTabClick: () -> Unit,
    onReceivedTabClick: () -> Unit,
    onAcceptClick: (Int) -> Unit,
    onRejectClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White)
                .noRippleClickable { onBackClick() }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_back_black_new),
                    contentDescription = "Back",
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = stringResource(R.string.transfer_history),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InRideColors.Black,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // Tab selector - capsule/pill design
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(Color(0xFFF2F2F2))
                .padding(3.dp)
        ) {
            // Sent Credits tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(25.dp))
                    .background(
                        if (uiState.isSentTab) InRideColors.DarkBlue else Color.Transparent
                    )
                    .clickable { onSentTabClick() }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.sent_credits),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = if (uiState.isSentTab) Color.White else Color(0xFF999999)
                )
            }

            // Request Credits tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(25.dp))
                    .background(
                        if (!uiState.isSentTab) InRideColors.DarkBlue else Color.Transparent
                    )
                    .clickable { onReceivedTabClick() }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.request_credits),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = if (!uiState.isSentTab) Color.White else Color(0xFF999999)
                )
            }
        }

        // Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 15.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> {
                    val composition by rememberLottieComposition(
                        LottieCompositionSpec.RawRes(R.raw.loader)
                    )
                    LottieAnimation(
                        composition = composition,
                        iterations = LottieConstants.IterateForever,
                        modifier = Modifier.size(50.dp)
                    )
                }

                uiState.items.isEmpty() -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_no_items),
                            contentDescription = null,
                            modifier = Modifier.size(width = 100.dp, height = 120.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.no_transactions_currently),
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 5.dp)
                    ) {
                        items(uiState.items, key = { it.id }) { item ->
                            TransactionHistoryCard(
                                item = item,
                                onAcceptClick = { onAcceptClick(item.id) },
                                onRejectClick = { onRejectClick(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionHistoryCard(
    item: TransferHistoryItem,
    onAcceptClick: () -> Unit,
    onRejectClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Row 1: Label + Status + Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.label,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = InRideColors.Black
                )

                if (item.statusText != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    val statusColor = when {
                        item.statusText.equals("Success", ignoreCase = true) ||
                                item.statusText.equals("Approved", ignoreCase = true) -> Color(0xFF32BB78)
                        item.statusText.equals("Pending", ignoreCase = true) -> Color(0xFFFF9800)
                        item.statusText.equals("Reject", ignoreCase = true) ||
                                item.statusText.equals("Rejected", ignoreCase = true) -> Color(0xFFE00000)
                        item.statusText.equals("Timeout", ignoreCase = true) -> Color(0xFF999999)
                        else -> Color(0xFF999999)
                    }
                    Text(
                        text = item.statusText,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = statusColor
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = item.amount,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = InRideColors.Black
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row 2: Name + Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.name,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = InRideColors.Black,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
                Text(
                    text = item.date,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = Color(0xFF999999)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Row 3: Mobile + Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.mobile,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = Color(0xFF999999),
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
                Text(
                    text = item.time,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = Color(0xFF999999)
                )
            }

            // Row 4: Transaction ID
            if (item.transactionId.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Transaction ID: ${item.transactionId}",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )
            }

            // Accept / Reject buttons
            if (item.showButtons) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Accept button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(InRideColors.Green)
                            .clickable(enabled = !item.isAcceptLoading) { onAcceptClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.isAcceptLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.accept),
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }

                    // Reject button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(InRideColors.Red)
                            .clickable(enabled = !item.isRejectLoading) { onRejectClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.isRejectLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.reject),
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
