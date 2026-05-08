package com.inride.client.presentation.composables

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText

// ─── Coil AsyncImage (URL-based image loading in Compose) ──────────

@Composable
fun PicassoImage(
    imageUrl: String?,
    @DrawableRes placeholderRes: Int,
    @DrawableRes errorRes: Int = placeholderRes,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(if (!imageUrl.isNullOrEmpty()) imageUrl else placeholderRes)
            .crossfade(true)
            .build(),
        contentDescription = null,
        placeholder = painterResource(placeholderRes),
        error = painterResource(errorRes),
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

// ─── Cancel Option Item (list_item_cancel_option) ───────────────

@Composable
fun CancelOptionItem(
    optionText: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = optionText,
                color = Color.Black,
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            Image(
                painter = painterResource(
                    if (isSelected) R.drawable.ic_selected_radio
                    else R.drawable.ic_radio_button
                ),
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )
        }
        Divider(
            modifier = Modifier.padding(horizontal = 15.dp),
            thickness = 1.dp,
            color = colorResource(R.color.grey_light_new)
        )
    }
}

// ─── Ride Transaction Item (list_item_ride_transaction) ─────────

@Composable
fun RideTransactionItem(
    imageUrl: String?,
    @DrawableRes defaultImageRes: Int,
    detailsText: String,
    fromText: String,
    statusText: String,
    amountText: String,
    bookAgainText: String,
    onItemClick: () -> Unit,
    onBookAgainClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onItemClick)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PicassoImage(
                imageUrl = imageUrl,
                placeholderRes = defaultImageRes,
                modifier = Modifier.size(30.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                PoppinsText(
                    text = detailsText,
                    color = colorResource(R.color.editprofile),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                PoppinsText(
                    text = fromText,
                    color = Color.Black,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                PoppinsText(
                    text = statusText,
                    color = colorResource(R.color.editprofile),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PoppinsText(
                    text = amountText,
                    color = Color.Black,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(Modifier.height(6.dp))
                PoppinsButton(
                    text = bookAgainText,
                    onClick = onBookAgainClick,
                    backgroundColor = InRideColors.DarkBlue,
                    textColor = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    height = 28.dp,
                    cornerRadius = 4.dp
                )
            }
        }
        Divider(
            modifier = Modifier.padding(horizontal = 25.dp),
            thickness = 1.dp,
            color = colorResource(R.color.greyview)
        )
    }
}

// ─── Support Ride Transaction Item (list_item_supportride_transaction) ──

@Composable
fun SupportRideTransactionItem(
    imageUrl: String?,
    @DrawableRes defaultImageRes: Int,
    detailsText: String,
    fromText: String,
    statusText: String,
    bookAgainText: String,
    onItemClick: () -> Unit,
    onBookAgainClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onItemClick)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PicassoImage(
                imageUrl = imageUrl,
                placeholderRes = defaultImageRes,
                modifier = Modifier.size(30.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                PoppinsText(
                    text = detailsText,
                    color = colorResource(R.color.editprofile),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                PoppinsText(
                    text = fromText,
                    color = Color.Black,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                PoppinsText(
                    text = statusText,
                    color = colorResource(R.color.editprofile),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            PoppinsButton(
                text = bookAgainText,
                onClick = onBookAgainClick,
                backgroundColor = InRideColors.DarkBlue,
                textColor = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                height = 28.dp,
                cornerRadius = 4.dp
            )
        }
        Divider(
            modifier = Modifier.padding(horizontal = 25.dp),
            thickness = 1.dp,
            color = colorResource(R.color.greyview)
        )
    }
}

// ─── Show More Item (list_item_show_more) ───────────────────────

@Composable
fun ShowMoreItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PoppinsText(
            text = text,
            color = colorResource(R.color.grey_black_light),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(end = 10.dp)
        )
        repeat(3) { i ->
            Image(
                painter = painterResource(R.drawable.ellipse),
                contentDescription = null,
                modifier = Modifier
                    .size(10.dp)
                    .then(if (i > 0) Modifier.padding(start = 5.dp) else Modifier)
            )
        }
    }
}

// ─── Date Title Item (list_item_date_title) ─────────────────────

@Composable
fun DateTitleItem(
    monthText: String,
    modifier: Modifier = Modifier,
    innerContent: @Composable () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        PoppinsText(
            text = monthText,
            color = colorResource(R.color.text_color),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(start = 20.dp, top = 10.dp)
        )
        innerContent()
    }
}

// ─── Upcoming Ride Item (list_item_upcoming_ride) ───────────────

@Composable
fun UpcomingRideItem(
    imageUrl: String?,
    @DrawableRes defaultImageRes: Int,
    fromText: String,
    detailsText: String,
    statusText: String,
    amountText: String,
    onItemClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onItemClick)
                .padding(horizontal = 20.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PicassoImage(
                imageUrl = imageUrl,
                placeholderRes = defaultImageRes,
                modifier = Modifier.size(30.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                PoppinsText(
                    text = fromText,
                    color = colorResource(R.color.text_color),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                PoppinsText(
                    text = detailsText,
                    color = colorResource(R.color.editprofile),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                PoppinsText(
                    text = statusText,
                    color = colorResource(R.color.editprofile),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            PoppinsText(
                text = amountText,
                color = colorResource(R.color.text_color),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                textAlign = TextAlign.End
            )
        }
        Divider(
            modifier = Modifier.padding(horizontal = 25.dp),
            thickness = 1.dp,
            color = colorResource(R.color.greyview)
        )
    }
}

// ─── Support FAQ Item (list_item_support_faq) ───────────────────

@Composable
fun SupportFaqItem(
    faqName: String,
    showSeparator: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable(onClick = onClick)
    ) {
        if (showSeparator) {
            Divider(
                modifier = Modifier.padding(horizontal = 20.dp),
                thickness = 1.dp,
                color = colorResource(R.color.greyview)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = faqName,
                color = Color.Black,
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 2,
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
            )
            Image(
                painter = painterResource(R.drawable.forward_arrow_right_24),
                contentDescription = null,
                modifier = Modifier.size(23.dp, 30.dp)
            )
        }
    }
}

// ─── Vehicle Region Item (list_item_vehicle_region) ─────────────

@Composable
fun VehicleRegionItem(
    vehicleName: String,
    imageUrl: String?,
    @DrawableRes defaultImageRes: Int,
    etaText: String,
    seatsText: String,
    fareText: String,
    strikeFareText: String = "",
    offerTagText: String = "",
    isSelected: Boolean,
    isBusy: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = if (isBusy) colorResource(R.color.text_color_light) else colorResource(R.color.black)
    val etaColor = if (isBusy) colorResource(R.color.grey_dark) else colorResource(R.color.black)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(7.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PicassoImage(
                    imageUrl = imageUrl,
                    placeholderRes = defaultImageRes,
                    modifier = Modifier.size(50.dp, 30.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PoppinsText(
                            text = vehicleName,
                            color = textColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(3.dp))
                        Image(
                            painter = painterResource(R.drawable.info),
                            contentDescription = null,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_time_pink_new),
                            contentDescription = null,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        PoppinsText(
                            text = etaText,
                            color = etaColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                    if (isSelected) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.ic_people_new),
                                contentDescription = null,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            PoppinsText(
                                text = seatsText,
                                color = textColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(end = 17.dp)
                ) {
                    PoppinsText(
                        text = fareText,
                        color = textColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    if (strikeFareText.isNotEmpty()) {
                        PoppinsText(
                            text = strikeFareText,
                            color = colorResource(R.color.text_color_light),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
                if (offerTagText.isNotEmpty()) {
                    PoppinsText(
                        text = offerTagText,
                        color = Color.White,
                        fontSize = 7.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .size(20.dp)
                            .background(
                                color = InRideColors.DarkBlue,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                }
            }
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(InRideColors.DarkBlue)
                )
            }
        }
    }
}

// ─── Cashback Item (cashback_item) ───────────────────────────────

@Composable
fun CashbackItem(
    label: String,
    value: String,
    fontColor: Color = Color.Black,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PoppinsText(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = fontColor
        )
        PoppinsText(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = fontColor
        )
    }
}

// ─── Country Item (item_country) ─────────────────────────────────

@Composable
fun CountryItem(
    flagResId: Int,
    countryName: String,
    countryCode: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(flagResId),
            contentDescription = null,
            modifier = Modifier.size(30.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        PoppinsText(
            text = countryName,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        PoppinsText(
            text = countryCode,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = Color.Gray
        )
    }
}

// ─── Google Search Place Item (adapter_item_google_search) ───────

@Composable
fun GoogleSearchPlaceItem(
    placeName: String,
    placeAddress: String,
    @DrawableRes iconRes: Int = R.drawable.search,
    showSaveButton: Boolean = false,
    onItemClick: () -> Unit,
    onSaveClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onItemClick() }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp),

            )
            Spacer(modifier = Modifier.width(14.dp))
            val isRtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
            Column(modifier = Modifier.weight(1f).padding(top = if (isRtl) 3.dp else 0.dp)) {
                PoppinsText(
                    text = placeName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                PoppinsText(
                    text = placeAddress,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (showSaveButton && onSaveClick != null) {
                Image(
                    painter = painterResource(R.drawable.new_saved_location),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),

                    )
//                Icon(
//                    painter = painterResource(R.drawable.new_saved_location),
//                    contentDescription = "Save",
//                    modifier = Modifier
//                        .size(24.dp)
//                        .clickable { onSaveClick() },
//                    tint = Color.Unspecified
//                )
            }
        }
        Divider(
            color = Color(0xFFE0E0E0),
            modifier = Modifier.padding(horizontal = 50.dp)
        )
    }
}

// ─── Saved Place Item (adapter_item_saved_place) ─────────────────

@Composable
fun SavedPlaceItem(
    placeName: String,
    placeAddress: String,
    @DrawableRes iconRes: Int,
    showDeleteButton: Boolean = false,
    showDistanceText: String? = null,
    onItemClick: () -> Unit,
    onDeleteClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onItemClick() }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
               // colorFilter = ColorFilter.tint(Color.Gray)
            )
            Spacer(modifier = Modifier.width(14.dp))
            val isRtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
            Column(modifier = Modifier.weight(1f).padding(top = if (isRtl) 3.dp else 0.dp)) {
                PoppinsText(
                    text = placeName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (placeAddress.isNotEmpty()) {
                    PoppinsText(
                        text = placeAddress,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (showDeleteButton && onDeleteClick != null) {
                Icon(
                    painter = painterResource(R.drawable.new_saved_location),
                    contentDescription = "Delete",
                    modifier = Modifier
                        .size(20.dp),
                      //  .clickable { onDeleteClick() },
                   tint = Color.Unspecified
                )
            }
            if (showDistanceText != null) {
                PoppinsText(
                    text = showDistanceText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.Gray
                )
            }
        }
        Divider(
            color = Color(0xFFE0E0E0),
            modifier = Modifier.padding(horizontal = 50.dp)
        )
    }
}
