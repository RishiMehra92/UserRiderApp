package com.inride.client.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

@Composable
fun CountryPickerLayout(
    onSearch: (String) -> Unit = {},
    countries: List<String> = emptyList(),
    onCountrySelected: (String) -> Unit = {},
    showNoData: Boolean = false
) {
    var searchText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(InRideColors.White)
    ) {
        // Search bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(50.dp)
                .background(
                    color = InRideColors.GreyLight3,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_search),
                contentDescription = "Search",
                modifier = Modifier
                    .size(20.dp)
                    .padding(end = 10.dp),
                tint = InRideColors.GreyIcon
            )

            BasicTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                    onSearch(it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 5.dp),
                decorationBox = { innerTextField ->
                    if (searchText.isEmpty()) {
                        PoppinsText(
                            text = "Search",
                            fontSize = 14.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                            color = InRideColors.GreyText
                        )
                    }
                    innerTextField()
                }
            )
        }

        // Countries list
        if (countries.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                items(countries.size) { index ->
                    PoppinsText(
                        text = countries[index],
                        fontSize = 14.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                        color = InRideColors.Black,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }
            }
        }

        // No data
        if (showNoData) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_no_result_found),
                    contentDescription = "No Results",
                    modifier = Modifier.size(80.dp),
                    tint = InRideColors.GreyIcon
                )

                PoppinsText(
                    text = "No country found",
                    fontSize = 10.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                    color = InRideColors.GreyText,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}
