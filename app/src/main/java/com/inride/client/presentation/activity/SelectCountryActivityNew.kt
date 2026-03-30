package com.inride.client.presentation.activity

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.util.Base64
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.composables.SelectCountryScreen
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import com.mukesh.countrypicker.Country
import java.io.ByteArrayOutputStream
import com.inride.client.core.base.BaseComposeActivity

class SelectCountryActivityNew : BaseComposeActivity() {

    private var countries: List<Country> = ArrayList()
    private var searchQuery by mutableStateOf("")
    private var filteredList by mutableStateOf<List<Country>>(ArrayList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        countries = Country.getAllCountries()
        filteredList = countries

        androidx.compose.ui.platform.ComposeView(this).apply {
            setContent {
                SelectCountryScreen(
                    searchQuery = searchQuery,
                    onSearchChange = { newQuery ->
                        searchQuery = newQuery
                        filter(newQuery)
                    },
                    onBackClick = {
                        finish()
                    },
                    onClearClick = {
                        searchQuery = ""
                        filteredList = countries
                    },
                    listContent = {
                        // Direct LazyColumn — no RecyclerView wrapper needed
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(InRideColors.White)
                        ) {
                            items(
                                items = filteredList,
                                key = { it.name }
                            ) { country ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onCountrySelected(country) }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (country.flag != 0) {
                                        Image(
                                            painter = painterResource(id = country.flag),
                                            contentDescription = country.name,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .padding(4.dp),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Spacer(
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
                        }
                    }
                )
            }
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }.also { setContentView(it) }
    }

    private fun onCountrySelected(country: Country) {
        val bm = resources.getDrawable(country.flag, null)

        if (bm is BitmapDrawable) {
            val bitmap = bm.bitmap
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos)
            val b = baos.toByteArray()
            val imgFlag = Base64.encodeToString(b, Base64.DEFAULT)

            Preferences.save(this, Preferences.COUNTRY_FLAG, imgFlag)
            Preferences.save(this, Preferences.COUNTRY_CODE, country.dialCode)

            Intent().apply {
                putExtra("countryCode", country.dialCode.toString())
                putExtra("flag", country.flag)
                setResult(100, this)
            }
        }

        finish()
    }

    private fun filter(text: String) {
        filteredList = if (text.isEmpty()) {
            countries
        } else {
            countries.filter { it.name.lowercase().contains(text.lowercase()) }
        }
    }
}
