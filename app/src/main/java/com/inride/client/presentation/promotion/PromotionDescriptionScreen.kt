package com.inride.client.presentation.promotion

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.PoppinsFamily

/**
 * UI state for the PromotionDescription screen.
 */
data class PromotionDescriptionUiState(
    val title: String = "",
    val description: String = "",
    val promoImageUrl: String = "",
    val termsAndConditions: String = "",
    val bgColor: Color = Color.White,
    val fontColor: Color = Color(0xFF2F313E),
    val cashbackItems: List<CashbackItemUi> = emptyList()
)

data class CashbackItemUi(
    val key: String = "",
    val value: String = ""
)

@Composable
fun PromotionDescriptionScreen(
    uiState: PromotionDescriptionUiState,
    onCloseClick: () -> Unit,
    onOkClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(uiState.bgColor)
    ) {
        // ── Scrollable content ──────────────────────────────
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Close button (top-left) ─────────────────────
            Box(
                modifier = Modifier
                    .padding(start = 10.dp, top = 10.dp)
                    .size(40.dp)
                    .clickable { onCloseClick() },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.cross_button),
                    contentDescription = "Close",
                    modifier = Modifier.size(15.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Main content ────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Promo image
                if (uiState.promoImageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = uiState.promoImageUrl,
                        contentDescription = "Promo image",
                        modifier = Modifier.size(150.dp),
                        contentScale = ContentScale.Fit,
                        placeholder = painterResource(id = R.drawable.ic_driver),
                        error = painterResource(id = R.drawable.ic_driver)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Title
                Text(
                    text = uiState.title,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = uiState.fontColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Description
                Text(
                    text = uiState.description,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = uiState.fontColor
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Grey divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 7.dp)
                        .height(1.dp)
                        .background(Color(0xFFE0E0E0))
                )

                // Cashback items list
                if (uiState.cashbackItems.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(uiState.bgColor)
                    ) {
                        uiState.cashbackItems.forEach { item ->
                            CashbackRow(
                                item = item,
                                fontColor = uiState.fontColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Terms and conditions
                if (uiState.termsAndConditions.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.t_c) + uiState.termsAndConditions,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = uiState.fontColor,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // ── OK button (bottom, capsule) ─────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(80.dp))
                .background(uiState.fontColor)
                .clickable { onOkClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.ok),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CashbackRow(
    item: CashbackItemUi,
    fontColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = item.key,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = fontColor,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = item.value,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = fontColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}
