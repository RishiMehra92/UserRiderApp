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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Composable for Country Selection Dialog
 * Used by BottomSheetCountryDialog
 */
@Composable
fun CountrySelectionDialog(
    onBackClick: () -> Unit = {},
    onCountrySelected: (String) -> Unit = {}
) {
    val searchQuery = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
            .padding(16.dp)
    ) {
        // Header with back button and title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.back_icon),
                    contentDescription = "Back",
                    tint = InRideColors.Black,
                    modifier = Modifier.size(20.dp)
                )
            }

            PoppinsText(
                text = "Select Your Country",
                fontSize = 17.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            )
        }

        // Search field
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
                .padding(horizontal = 10.dp, vertical = 20.dp)
                .background(
                    color = InRideColors.GreyLight3,
                    shape = RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_search),
                    contentDescription = "Search",
                    tint = InRideColors.GreyText,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(end = 8.dp)
                )

                BasicTextField(
                    value = searchQuery.value,
                    onValueChange = { newValue ->
                        searchQuery.value = newValue
                        onCountrySelected(newValue)
                    },
                    modifier = Modifier
                        .weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 14.sp,
                        color = InRideColors.Black
                    ),
                    decorationBox = { innerTextField ->
                        if (searchQuery.value.isEmpty()) {
                            PoppinsText(
                                text = "Search for country",
                                fontSize = 14.sp,
                                color = InRideColors.GreyText
                            )
                        }
                        innerTextField()
                    },
                    maxLines = 1,
                    singleLine = true
                )

                if (searchQuery.value.isNotEmpty()) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_cross_internal),
                        contentDescription = "Clear",
                        tint = InRideColors.GreyIcon,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable {
                                searchQuery.value = ""
                            }
                    )
                }
            }
        }

        // Country list would be rendered here via RecyclerView or LazyColumn
        // Placeholder for now
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(top = 10.dp)
        )
    }
}
