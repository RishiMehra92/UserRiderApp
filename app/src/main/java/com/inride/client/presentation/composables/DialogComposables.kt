package com.inride.client.presentation.composables

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.util.Log
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText

private val poppinsRegular = FontFamily(Font(R.font.poppins_regular))
private val poppinsMedium = FontFamily(Font(R.font.poppins_medium))
private val poppinsBold = FontFamily(Font(R.font.poppins_bold))
private val poppinsSemiBold = FontFamily(Font(R.font.poppins_semibold))

// ─── Timeout Dialog Content (dialog_timeout) ────────────────────

@Composable
fun TimeoutDialogContent(
    onOkClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PoppinsText(
            text = stringResource(R.string.oops),
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        PoppinsText(
            text = stringResource(R.string.no_driver_nearby_try_again),
            color = colorResource(R.color.blackupdated),
            fontSize = 14.sp,

            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        PoppinsText(
            text = stringResource(R.string.ok),
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 25.dp)
                .height(35.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(InRideColors.DarkBlue)
                .clickable(onClick = onOkClick)
                .wrapContentHeight(Alignment.CenterVertically)
        )
    }
}

// ─── Delete Address Dialog Content (dialog_delete_address) ──────

@Composable
fun DeleteAddressDialogContent(
    onNoClick: () -> Unit,
    onYesClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(27.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PoppinsText(
            text = stringResource(R.string.delete_address),
            color = Color.Black,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(15.dp))
        PoppinsText(
            text = stringResource(R.string.address_delete_confirm_message),
            color = Color.Black,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            PoppinsText(
                text = stringResource(R.string.no),
                color = colorResource(R.color.blackupdated),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(35.dp)
                    .padding(horizontal = 5.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .clickable(onClick = onNoClick)
                    .wrapContentHeight(Alignment.CenterVertically)
            )
            PoppinsText(
                text = stringResource(R.string.yes),
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(35.dp)
                    .padding(horizontal = 5.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(InRideColors.DarkBlue)
                    .clickable(onClick = onYesClick)
                    .wrapContentHeight(Alignment.CenterVertically)
            )
        }
    }
}

// ─── Fare Request Dialog Content (dialog_fare_request) ──────────

@Composable
fun FareRequestDialogContent(
    message: String,
    onDeclineClick: () -> Unit,
    onAcceptClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp),
        shape = RoundedCornerShape(6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PoppinsText(
                text = message,
                color = colorResource(R.color.text_color),
                fontSize = 14.sp,

                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(
                    text = stringResource(R.string.declined),
                    color = Color.Black,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFE0E0E0))
                        .clickable(onClick = onDeclineClick)
                        .padding(vertical = 8.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.accept),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontFamily = poppinsSemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(InRideColors.DarkBlue)
                        .clickable(onClick = onAcceptClick)
                        .padding(vertical = 8.dp)
                )
            }
        }
    }
}

// ─── Change Location Dialog Content (dialog_change_location) ────

@Composable
fun ChangeLocationDialogContent(
    pickupAddress: String,
    dropAddress: String,
    oldFare: String,
    newFare: String,
    isLoading: Boolean = false,
    onCancelClick: () -> Unit,
    onConfirmClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        // ── Title ──
        PoppinsText(
            text = stringResource(R.string.new_destination_fare),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        // ── Pickup and Drop with route line ──
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(28.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_current_location),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(InRideColors.BlueLight)
                )
                Image(
                    painter = painterResource(R.drawable.ic_search_place),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                PoppinsText(
                    text = pickupAddress,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF333333),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(36.dp))
                PoppinsText(
                    text = dropAddress,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF333333),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)

        // ── Previous fare ──
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.icon_cash),
                contentDescription = null,
                modifier = Modifier.size(24.dp, 20.dp)
            )
            Spacer(Modifier.width(10.dp))
            PoppinsText(
                text = stringResource(R.string.previous_fare),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                modifier = Modifier.weight(1f)
            )
            PoppinsText(
                text = oldFare,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
        }

        // ── New fare ──
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.icon_cash),
                contentDescription = null,
                modifier = Modifier.size(24.dp, 20.dp)
            )
            Spacer(Modifier.width(10.dp))
            PoppinsText(
                text = stringResource(R.string.new_fare),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                modifier = Modifier.weight(1f)
            )
            PoppinsText(
                text = newFare,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
        }

        Spacer(Modifier.height(14.dp))
        Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)

        // ── Confirm message ──
        Spacer(Modifier.height(16.dp))
        PoppinsText(
            text = stringResource(R.string.please_confirm_the_fare_update),
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF999999),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // ── Action Buttons ──
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Cancel — outlined button
            PoppinsButton(
                text = stringResource(R.string.cancel),
                onClick = onCancelClick,
                backgroundColor = Color.White,
                textColor = Color.Black,
                borderColor = Color(0xFF333333),
                borderWidth = 1.dp,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                height = 48.dp,
                cornerRadius = 24.dp,
                modifier = Modifier.weight(1f)
            )

            // Confirm — filled button
            PoppinsButton(
                text = stringResource(R.string.confirm),
                onClick = onConfirmClick,
                backgroundColor = InRideColors.DarkBlue,
                textColor = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                height = 48.dp,
                cornerRadius = 24.dp,
                isLoading = isLoading,
                isEnabled = !isLoading,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ─── Card Instruction Dialog Content (card_instruction_dialog) ──

@Composable
fun CardInstructionDialogContent(
    title: String = "Expiration date",
    description: String = "You can find this date on the front of your card. Usually its under your card number.",
    @DrawableRes imageRes: Int = R.drawable.ic_exp_date,
    onGotItClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(Color.White)
            .padding(horizontal = 25.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Drag handle
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.LightGray)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            color = Color.Black,
            fontSize = 18.sp,
            fontFamily = poppinsBold,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = description,
            color = Color.Black,
            fontSize = 16.sp,
            fontFamily = poppinsRegular,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        Image(
            painter = painterResource(imageRes),
            contentDescription = null,
            modifier = Modifier.size(250.dp, 150.dp)
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Got it",
            color = Color.White,
            fontSize = 16.sp,
            fontFamily = poppinsRegular,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(25.dp))
                .background(InRideColors.DarkBlue)
                .clickable(onClick = onGotItClick)
                .padding(vertical = 11.dp)
        )
    }
}

// ─── Card CVV Dialog Content (card_cvv_dialog) ──────────────────

@Composable
fun CardCvvDialogContent(
    onGotItClick: () -> Unit
) {
    CardInstructionDialogContent(
        title = "Security code",
        description = "You can find this three digit code on the back of your card.",
        imageRes = R.drawable.ic_cvv_img,
        onGotItClick = onGotItClick
    )
}

// ─── Region Detail Bottom Sheet Content (bottom_region_detail) ──

@Composable
fun RegionDetailContent(
    regionName: String,
    regionDesc: String,
    popupTopText: String,
    popupBottomText: String,
    bannerImageUrl: String?,
    @DrawableRes placeholderRes: Int = R.drawable.cash_new,
    onClose: () -> Unit = {},
    regionDetailContent: @Composable () -> Unit = {}
) {
    val resolvedImageUrl = bannerImageUrl.orEmpty()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp, max = 240.dp)
                .aspectRatio(1.9f)
                .onSizeChanged { size ->
                    Log.d(
                        "VEHICLE_DETAIL_IMAGE_FLOW",
                        "vehicle_type=$regionName\n" +
                            "image_url=$resolvedImageUrl\n" +
                            "container_width=${size.width}\n" +
                            "container_height=${size.height}\n" +
                            "scale_type=FIT_CENTER\n" +
                            "image_loaded=${resolvedImageUrl.isNotEmpty()}\n" +
                            "image_clipped=false"
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            PicassoImage(
                imageUrl = bannerImageUrl,
                placeholderRes = placeholderRes,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 240.dp)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
                    .width(42.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFD8D8E2))
            )

            Image(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = "Close",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 12.dp, top = 12.dp)
                    .size(28.dp)
                    .clickable(onClick = onClose)
            )
        }
        // Region name
        Spacer(Modifier.height(10.dp))
        Text(
            text = regionName,
            color = Color.Black,
            fontSize = 15.sp,
            fontFamily = poppinsSemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
        // Region desc
        Spacer(Modifier.height(10.dp))
        Text(
            text = regionDesc,
            color = Color.Black,
            fontSize = 13.sp,
            fontFamily = poppinsRegular,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
        // Popup top text
        Spacer(Modifier.height(10.dp))
        Text(
            text = popupTopText,
            color = Color.Black,
            fontSize = 13.sp,
            fontFamily = poppinsRegular,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
        // Region fare list (passed as composable content)
        regionDetailContent()
        // Popup bottom text
        Spacer(Modifier.height(10.dp))
        Text(
            text = popupBottomText,
            color = Color.Black,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(16.dp))
    }
}

// ─── Offer Fare Bottom Sheet Content (offer_fare_bottom_sheet_dialog_layout) ──

@Composable
fun OfferFareDialogContent(
    currency: String,
    recommendedText: String,
    reasonText: String,
    isLoading: Boolean = false,
    showBackButton: Boolean = false,
    onConfirmClick: (price: String) -> Unit,
    onBackClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    var price by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(Color.White)
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))
        // Drag handle
        Box(
            modifier = Modifier
                .width(30.dp)
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.LightGray)
        )
        Spacer(Modifier.height(10.dp))

        // Title row with cancel
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.offer_your_fare),
                color = Color.Black,
                fontSize = 16.sp,
                fontFamily = poppinsBold,
                modifier = Modifier.align(Alignment.Center)
            )
            Image(
                painter = painterResource(R.drawable.dialog_cancel_ic),
                contentDescription = "Close",
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clickable(onClick = onCancelClick)
            )
        }

        Spacer(Modifier.height(15.dp))

        // Currency + price input
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currency,
                color = Color.Black,
                fontSize = 20.sp,
                fontFamily = poppinsBold
            )
            Spacer(Modifier.width(3.dp))
            BasicTextField(
                value = price,
                onValueChange = { if (it.length <= 5) price = it },
                textStyle = TextStyle(
                    color = Color.Black,
                    fontSize = 20.sp,
                    fontFamily = poppinsBold,
                    textAlign = TextAlign.Center
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                decorationBox = { innerTextField ->
                    if (price.isEmpty()) {
                        Text(
                            text = " 0.00",
                            color = colorResource(R.color.grey_black),
                            fontSize = 20.sp,
                            fontFamily = poppinsBold
                        )
                    }
                    innerTextField()
                }
            )
        }

        Spacer(Modifier.height(5.dp))
        Divider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = Color.LightGray,
            thickness = 2.dp
        )

        // Recommended text
        Spacer(Modifier.height(10.dp))
        Text(
            text = recommendedText,
            color = colorResource(R.color.enter_code),
            fontSize = 14.sp,
            fontFamily = poppinsRegular,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 15.dp)
        )

        // Reason text
        if (reasonText.isNotEmpty()) {
            Spacer(Modifier.height(3.dp))
            Text(
                text = reasonText,
                color = colorResource(R.color.enter_code),
                fontSize = 14.sp,
                fontFamily = poppinsRegular,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 15.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        // Request Now / Loading / Back buttons
        if (!showBackButton) {
            Text(
                text = if (isLoading) stringResource(R.string.loading) else stringResource(R.string.request_now),
                color = Color.White,
                fontSize = 15.sp,
                fontFamily = poppinsSemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(55.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(InRideColors.DarkBlue)
                    .clickable(enabled = !isLoading) { onConfirmClick(price) }
                    .wrapContentHeight(Alignment.CenterVertically)
            )
        } else {
            Text(
                text = stringResource(R.string.back),
                color = Color.White,
                fontSize = 15.sp,
                fontFamily = poppinsSemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(55.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(InRideColors.DarkBlue)
                    .clickable(onClick = onBackClick)
                    .wrapContentHeight(Alignment.CenterVertically)
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}
// ─── Location Update Success Dialog Content ─────────────────────

@Composable
fun LocationUpdateSuccessDialog(
    message: String,
    onOkClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        PoppinsText(
            text = stringResource(R.string.location_updated),
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        // Message
        PoppinsText(
            text = message,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = colorResource(R.color.grey_black),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(25.dp))

        // OK Button (DarkBlue capsule)
        PoppinsButton(
            text = stringResource(R.string.ok),
            onClick = onOkClick,
            height = 38.dp,
            fontSize = 15.sp,
            modifier = Modifier.fillMaxWidth(0.5f)
        )
    }
}
// ─── Fare Update Premium Dialog Content ──────────────────────────

@Composable
fun FareUpdatePremiumDialog(
    currency: String,
    newFare: String,
    onDeclineClick: () -> Unit,
    onAcceptClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        PoppinsText(
            text = "Fare Update Request",
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        // Message
        PoppinsText(
            text = "Driver wants to update the fare to $currency $newFare. Do you accept?",
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = colorResource(R.color.grey_black),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(25.dp))

        // Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Decline Button
            PoppinsButton(
                text = "Decline",
                onClick = onDeclineClick,
                height = 38.dp,
                fontSize = 14.sp,
                backgroundColor = Color(0xFFF4F4F6),
                textColor = InRideColors.Black,
                modifier = Modifier.weight(1f)
            )

            // Accept Button
            PoppinsButton(
                text = "Accept",
                onClick = onAcceptClick,
                height = 38.dp,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
