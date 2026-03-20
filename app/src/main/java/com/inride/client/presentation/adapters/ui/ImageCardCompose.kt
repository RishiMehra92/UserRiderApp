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
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.inride.client.R

data class ImageCard(
    val imageUrl: String?,
    val isSelected: Boolean = false
)

class ImageCardCompose(
    private val context: Context
) {
    private var items: ArrayList<ImageCard> = arrayListOf()
    private var callback: ImageCardCallback? = null

    fun setItems(items: ArrayList<ImageCard>, callback: ImageCardCallback) {
        this.items = items
        this.callback = callback
    }

    @Composable
    fun ImageCardList() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
        ) {
            items.forEach { item ->
                ImageCardItem(item)
            }
        }
    }

    @Composable
    private fun ImageCardItem(imageCard: ImageCard) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .height(150.dp)
                .clickable {
                    val position = items.indexOf(imageCard)
                    callback?.onImageCardClick(position, imageCard)
                },
            contentAlignment = Alignment.TopStart
        ) {
            AsyncImage(
                model = imageCard.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentScale = ContentScale.Crop
            )

            if (imageCard.isSelected) {
                Icon(
                    painter = painterResource(id = R.drawable.selected),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 14.dp, top = 8.dp)
                )
            }
        }
    }

    interface ImageCardCallback {
        fun onImageCardClick(position: Int, imageCard: ImageCard)
    }
}
