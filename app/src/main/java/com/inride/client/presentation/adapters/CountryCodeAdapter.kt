package com.inride.client.presentation.adapters

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.picker.Country
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun CountryCodeList(
    countries: Array<Country>,
    context: Context,
    onCountrySelected: (Country) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
    ) {
        items(
            items = countries.toList(),
            key = { it.code }
        ) { country ->
            CountryCodeItem(
                country = country,
                context = context,
                onCountrySelected = onCountrySelected
            )
        }
    }
}

@Composable
fun CountryCodeItem(
    country: Country,
    context: Context,
    onCountrySelected: (Country) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCountrySelected(country) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (country.flag != -1) {
            Icon(
                painter = painterResource(id = country.flag),
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(InRideColors.GreyLight)
                    .padding(4.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(InRideColors.GreyLight)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        PoppinsText(
            text = country.name,
            fontSize = 14.sp,
            color = InRideColors.Black,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        PoppinsText(
            text = country.dialCode,
            fontSize = 14.sp,
            color = InRideColors.GreyText
        )
    }
}
