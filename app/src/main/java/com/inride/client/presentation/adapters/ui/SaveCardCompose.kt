package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

data class SaveCard(
    val cardId: String?,
    val cardNumber: String?,
    val cardIcon: Int = R.drawable.card_icon
)

class SaveCardCompose(
    private val context: Context
) {
    private var items: ArrayList<SaveCard> = arrayListOf()
    private var callback: SaveCardCallback? = null

    fun setItems(items: ArrayList<SaveCard>, callback: SaveCardCallback) {
        this.items = items
        this.callback = callback
    }

    @Composable
    fun SaveCardList() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items.forEach { item ->
                SaveCardItem(item)
            }
        }
    }

    @Composable
    private fun SaveCardItem(card: SaveCard) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val position = items.indexOf(card)
                    callback?.onCardClick(position, card)
                }
                .background(InRideColors.White)
                .padding(vertical = 25.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Card icon
                Icon(
                    painter = painterResource(id = card.cardIcon),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(35.dp, 20.dp)
                )

                // Card number
                PoppinsText(
                    text = card.cardNumber ?: "",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                    color = InRideColors.Black,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                    maxLines = 1
                )

                // Delete icon
                Icon(
                    painter = painterResource(id = R.drawable.ic_selectcard_),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(25.dp)
                )
            }
        }
    }

    interface SaveCardCallback {
        fun onCardClick(position: Int, card: SaveCard)
    }
}
