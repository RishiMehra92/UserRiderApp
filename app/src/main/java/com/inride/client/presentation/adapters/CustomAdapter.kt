package com.inride.client.presentation.adapters

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.activity.SelectCountryActivityNew
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import com.mukesh.countrypicker.Country
import java.io.ByteArrayOutputStream

@Composable
fun CustomCountryList(
    countries: List<Country>,
    context: Context,
    selectCountryActivity: SelectCountryActivityNew
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
    ) {
        items(
            items = countries,
            key = { it.name }
        ) { country ->
            CustomCountryItem(
                country = country,
                context = context,
                selectCountryActivity = selectCountryActivity
            )
        }
    }
}

@Composable
fun CustomCountryItem(
    country: Country,
    context: Context,
    selectCountryActivity: SelectCountryActivityNew
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val bm = context.resources.getDrawable(country.flag, null)

                if (bm is BitmapDrawable) {
                    val bitmap = bm.bitmap
                    val baos = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos)
                    val b = baos.toByteArray()
                    val imgFlag = Base64.encodeToString(b, Base64.DEFAULT)

                    Preferences.save(context, Preferences.COUNTRY_FLAG, imgFlag)
                    Preferences.save(context, Preferences.COUNTRY_CODE, country.dialCode)

                    Intent().apply {
                        putExtra("countryCode", country.dialCode.toString())
                        putExtra("flag", country.flag)
                        selectCountryActivity.setResult(100, this)
                    }
                }

                selectCountryActivity.finish()
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = country.flag),
            contentDescription = null,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(InRideColors.GreyLight)
                .padding(4.dp)
        )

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
