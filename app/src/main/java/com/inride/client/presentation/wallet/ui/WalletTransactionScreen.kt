package com.inride.client.presentation.wallet.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.core.util.singleClick
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.InRideToolbar
import com.inride.client.presentation.components.PoppinsText

data class WalletTransactionItem(
    val txnId: Int,
    val reason: String,
    val amount: String,
    val amountColor: Color,
    val date: String,
    val time: String,
    val previousBalance: String = "",
    val afterBalance: String = "",
    val referenceId: String = "",
    val originalReason: String = ""
)

data class WalletTransactionGroup(
    val monthHeader: String?,
    val transactions: List<WalletTransactionItem>
)

data class WalletTransactionUiState(
    val groups: List<WalletTransactionGroup> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletTransactionScreen(
    uiState: WalletTransactionUiState,
    onBackClick: () -> Unit,
    onShowMoreClick: () -> Unit
) {
    var selectedTxn by remember { mutableStateOf<WalletTransactionItem?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ── Toolbar ──
        InRideToolbar(
            title = stringResource(R.string.wallet_transactions),
            onBackClick = onBackClick
        )

        // ── Content ──
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading && uiState.groups.isEmpty() -> {
                    CircularProgressIndicator(
                        color = InRideColors.DarkBlue,
                        modifier = Modifier.size(40.dp),
                        strokeWidth = 3.dp
                    )
                }

                uiState.groups.isEmpty() -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_no_items),
                            contentDescription = null,
                            modifier = Modifier.size(width = 100.dp, height = 120.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        PoppinsText(
                            text = stringResource(R.string.no_transactions_currently_camel_case),
                            color = Color(0xFF333333)
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        uiState.groups.forEach { group ->
                            // ── Month Header ──
                            if (!group.monthHeader.isNullOrEmpty()) {
                                item {
                                    PoppinsText(
                                        text = group.monthHeader.uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        modifier = Modifier.padding(
                                            start = 20.dp,
                                            end = 20.dp,
                                            top = 18.dp,
                                            bottom = 10.dp
                                        )
                                    )
                                }
                            }

                            // ── Transaction rows ──
                            items(group.transactions, key = { it.txnId }) { txn ->
                                TransactionRow(
                                    item = txn,
                                    onClick = {
                                        selectedTxn = txn
                                        showSheet = true
                                    }
                                )
                                // Divider between rows
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp)
                                        .height(1.dp)
                                        .background(Color(0xFFE0E0E0))
                                )
                            }
                        }

                        // ── Show More button ──
                        if (uiState.hasMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .singleClick(enabled = !uiState.isLoadingMore) {
                                            onShowMoreClick()
                                        }
                                        .padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (uiState.isLoadingMore) {
                                        CircularProgressIndicator(
                                            color = InRideColors.DarkBlue,
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        PoppinsText(
                                            text = stringResource(R.string.show_more),
                                            fontWeight = FontWeight.Medium,
                                            color = InRideColors.DarkBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── Transaction Detail Bottom Sheet ──
        if (showSheet && selectedTxn != null) {
            ModalBottomSheet(
                onDismissRequest = { showSheet = false },
                sheetState = sheetState,
                containerColor = Color.White,
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .size(width = 40.dp, height = 4.dp)
                            .background(Color(0xFFE0E0E0), shape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
                    )
                }
            ) {
                TransactionDetailBottomSheet(
                    item = selectedTxn!!,
                    onDismiss = { showSheet = false }
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Transaction Row: date + time (left), amount + arrow (right)
// ─────────────────────────────────────────────────────────────

@Composable
private fun TransactionRow(
    item: WalletTransactionItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left side: date + time stacked
        Column(modifier = Modifier.weight(1f)) {
            PoppinsText(
                text = item.date,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            PoppinsText(
                text = item.time,
                fontSize = 13.sp,
                color = Color(0xFF999999)
            )
        }

        // Right side: amount + arrow
        Row(verticalAlignment = Alignment.CenterVertically) {
            PoppinsText(
                text = item.amount,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = item.amountColor
            )
            Spacer(modifier = Modifier.width(8.dp))
            Image(
                painter = painterResource(R.drawable.baseline_keyboard_arrow_right_24),
                contentDescription = "Arrow",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun TransactionDetailBottomSheet(
    item: WalletTransactionItem,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PoppinsText(
            text = "Previous balance: ${item.previousBalance}",
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = InRideColors.DarkBlue,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        PoppinsText(
            text = "After Transaction balance: ${item.afterBalance}",
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = InRideColors.DarkBlue,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(30.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                PoppinsText(
                    text = item.originalReason.ifEmpty { "Transaction" },
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                PoppinsText(
                    text = if (item.referenceId.isNotEmpty()) "#${item.referenceId} Ride ID" else "Reference ID N/A",
                    fontSize = 14.sp,
                    color = Color(0xFF999999)
                )
            }

            PoppinsText(
                text = item.amount,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = item.amountColor
            )
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFFE0E0E0))
        )
    }
}
