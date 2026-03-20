package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import com.mukesh.countrypicker.Country

class CountryCompose(
    private val context: Context
) {
    private var items: List<Country> = emptyList()
    private var callback: CountryCallback? = null

    fun setItems(items: List<Country>, callback: CountryCallback) {
        this.items = items
        this.callback = callback
    }

    @Composable
    fun CountryList() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items.forEach { item ->
                CountryItem(item)
            }
        }
    }

    @Composable
    private fun CountryItem(country: Country) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val position = items.indexOf(country)
                    callback?.onCountrySelected(position, country)
                }
                .background(InRideColors.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Country flag
                AsyncImage(
                    model = country.flag,
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .padding(10.dp),
                    contentScale = ContentScale.Crop
                )

                // Country name
                PoppinsText(
                    text = country.name ?: "",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = InRideColors.Black,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                )

                // Country code
                PoppinsText(
                    text = country.code ?: "",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = InRideColors.GreyIcon
                )
            }
        }
    }

    interface CountryCallback {
        fun onCountrySelected(position: Int, country: Country)
    }
}
