package com.inride.client.presentation.composables

import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.squareup.picasso.Picasso
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.PoppinsTextField
import com.inride.client.presentation.theme.noRippleClickable

private val poppinsRegular = FontFamily(Font(R.font.poppins_regular))
private val poppinsMedium = FontFamily(Font(R.font.poppins_medium))
private val poppinsBold = FontFamily(Font(R.font.poppins_bold))
private val poppinsSemiBold = FontFamily(Font(R.font.poppins_semibold))

// ─── Cancel Ride Screen ─────────────────────────────────────────

data class CancelOptionUiModel(
    val name: String,
    val isChecked: Boolean
)

@Composable
fun CancelRideScreen(
    toolbarTitle: String,
    options: List<CancelOptionUiModel>,
    isCancelEnabled: Boolean,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    onOptionClick: (Int) -> Unit,
    onCancelRideClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Toolbar
        TopBarComposable(
            title = toolbarTitle,
            onBackClick = onBackClick
        )

        // Options list in scroll
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(10.dp)
        ) {
            Spacer(modifier = Modifier.height(15.dp))
            options.forEachIndexed { index, option ->
                CancelOptionItem(
                    optionText = option.name,
                    isSelected = option.isChecked,
                    onClick = { onOptionClick(index) }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // Bottom button area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = InRideColors.DarkBlue)
            } else {
                Text(
                    text = stringResource(R.string.cancel_ride),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontFamily = poppinsBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .height(62.dp)
                        .clip(RoundedCornerShape(31.dp))
                        .background(if (isCancelEnabled) InRideColors.DarkBlue else Color.Gray)
                        .clickable(enabled = isCancelEnabled) { onCancelRideClick() }
                        .wrapContentHeight(Alignment.CenterVertically)
                )
            }
        }
    }
}

// ─── Top Bar Composable (replaces topbar.xml include) ───────────

@Composable
fun TopBarComposable(
    title: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable({ onBackClick() })
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_back_black_new),
            contentDescription = "Back",
            tint = Color.Unspecified,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = 18.sp,
            fontFamily = poppinsBold,
            color = Color.Black
        )
    }
}

// ─── Enter Promocode Screen ─────────────────────────────────────

@Composable
fun EnterPromocodeScreen(
    promocode: String,
    onPromocodeChange: (String) -> Unit,
    resultMessage: String,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    onApplyClick: () -> Unit,
    onClearClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TopBarComposable(
            title = stringResource(R.string.enter_promo_code),
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 15.dp, vertical = 20.dp)
        ) {
            // Promocode input
            OutlinedTextField(
                value = promocode,
                onValueChange = onPromocodeChange,
                label = {
                    Text(
                        stringResource(R.string.enter_promo_code),
                        fontFamily = poppinsRegular
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    if (promocode.isNotEmpty()) {
                        Icon(
                            painter = painterResource(R.drawable.ic_cross_internal),
                            contentDescription = "Clear",
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { onClearClick() }
                        )
                    }
                }
            )

            if (resultMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(15.dp))
                Text(
                    text = resultMessage,
                    fontSize = 14.sp,
                    fontFamily = poppinsRegular,
                    color = Color.Gray
                )
            }
        }

        // Apply button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = InRideColors.DarkBlue)
            } else {
                Text(
                    text = stringResource(R.string.apply),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontFamily = poppinsBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(31.dp))
                        .background(InRideColors.DarkBlue)
                        .clickable { onApplyClick() }
                        .padding(vertical = 13.dp)
                )
            }
        }
    }
}

// ─── Select Country Screen ──────────────────────────────────────

@Composable
fun SelectCountryScreen(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onClearClick: () -> Unit,
    listContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TopBarComposable(
            title = stringResource(R.string.search_for_a_country),
            onBackClick = onBackClick
        )

        // Search bar — PoppinsTextField for consistent styling
        PoppinsTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = stringResource(R.string.search_for_a_country),
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.search),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = InRideColors.GreyIcon
                )
            },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    Icon(
                        painter = painterResource(R.drawable.ic_cross_internal),
                        contentDescription = "Clear",
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onClearClick() },
                        tint = Color.Unspecified
                    )
                }
            } else null,
            minHeight = 42.dp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 0.dp)
        )

        // Country list
        listContent()
    }
}

// ─── Call Driver Screen ─────────────────────────────────────────

@Composable
fun CallDriverScreen(
    driverName: String,
    driverImageUrl: String?,
    callStatus: String,
    isIncomingCall: Boolean,
    isCallConnected: Boolean,
    isSpeakerOn: Boolean,
    isMuted: Boolean,
    onAcceptCall: () -> Unit,
    onRejectCall: () -> Unit,
    onEndCall: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleMute: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        // Driver image
        PicassoImage(
            imageUrl = driverImageUrl,
            placeholderRes = R.drawable.placeholder,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Driver name
        Text(
            text = driverName,
            fontSize = 16.sp,
            fontFamily = poppinsSemiBold,
            color = InRideColors.DarkBlue
        )

        Spacer(modifier = Modifier.weight(1f))

        // Call status
        Text(
            text = callStatus,
            fontSize = 14.sp,
            fontFamily = poppinsRegular,
            color = InRideColors.DarkBlue,
            modifier = Modifier.padding(bottom = 15.dp)
        )

        // Call controls
        if (isCallConnected) {
            // Speaker, End, Mute
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 50.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CallControlButton(
                    iconRes = R.drawable.speaker_mic,
                    label = stringResource(R.string.speaker),
                    onClick = onToggleSpeaker
                )
                CallControlButton(
                    iconRes = R.drawable.callrejected,
                    label = stringResource(R.string.end_call),
                    onClick = onEndCall
                )
                CallControlButton(
                    iconRes = R.drawable.mute,
                    label = stringResource(R.string.mute),
                    onClick = onToggleMute
                )
            }
        } else if (isIncomingCall) {
            // Accept / Reject
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 50.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Icon(
                    painter = painterResource(R.drawable.callaccpeted),
                    contentDescription = "Accept",
                    modifier = Modifier
                        .size(50.dp)
                        .clickable { onAcceptCall() },
                    tint = Color.Unspecified
                )
                Icon(
                    painter = painterResource(R.drawable.callrejected),
                    contentDescription = "Reject",
                    modifier = Modifier
                        .size(50.dp)
                        .clickable { onRejectCall() },
                    tint = Color.Unspecified
                )
            }
        }
    }
}

@Composable
private fun CallControlButton(
    @DrawableRes iconRes: Int,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            modifier = Modifier.size(50.dp),
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontFamily = poppinsRegular,
            color = Color.Black
        )
    }
}

// ─── Chat Screen ────────────────────────────────────────────────

@Composable
fun ChatScreen(
    driverName: String,
    driverDetail: String,
    driverImageUrl: String?,
    chatInstruction: String,
    messageText: String,
    onMessageChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onBackClick: () -> Unit,
    chatListContent: @Composable () -> Unit,
    shortMessageContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Chat toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back button
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clickable { onBackClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.baseline_arrow_back_24),
                    contentDescription = "Back",
                    modifier = Modifier.size(30.dp),
                    tint = Color.Unspecified
                )
            }

            // Profile image
            PicassoImage(
                imageUrl = driverImageUrl,
                placeholderRes = R.drawable.default_user,
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = driverName,
                    fontSize = 18.sp,
                    fontFamily = poppinsMedium,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = driverDetail,
                    fontSize = 14.sp,
                    fontFamily = poppinsRegular,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Shadow divider
        Divider(color = Color.LightGray, thickness = 1.dp)

        // Chat content area
        Column(
            modifier = Modifier
                .weight(1f)
                .background(Color(0xFFF5F5F5))
        ) {
            Box(modifier = Modifier.weight(1f)) {
                chatListContent()
            }

            // Bottom fixed messages
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(10.dp)
            ) {
                if (chatInstruction.isNotEmpty()) {
                    Text(
                        text = chatInstruction,
                        fontSize = 14.sp,
                        fontFamily = poppinsRegular,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 5.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
                shortMessageContent()
            }
        }

        // Message input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = messageText,
                onValueChange = onMessageChange,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 15.dp, vertical = 5.dp),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 18.sp,
                    fontFamily = poppinsRegular,
                    color = Color.Black
                ),
                decorationBox = { innerTextField ->
                    if (messageText.isEmpty()) {
                        Text(
                            text = stringResource(R.string.type_your_message),
                            fontSize = 18.sp,
                            fontFamily = poppinsRegular,
                            color = Color.Gray
                        )
                    }
                    innerTextField()
                }
            )

            Icon(
                painter = painterResource(R.drawable.ic_send_icon),
                contentDescription = "Send",
                modifier = Modifier
                    .size(35.dp)
                    .padding(end = 10.dp)
                    .clickable { onSendClick() },
                tint = Color.Unspecified
            )
        }
    }
}

// ─── Custom UI / Payment Card Screen ────────────────────────────

@Composable
fun PaymentCardScreen(
    cardHolder: String,
    onCardHolderChange: (String) -> Unit,
    cardNumber: String,
    onCardNumberChange: (String) -> Unit,
    expMonth: String,
    onExpMonthChange: (String) -> Unit,
    expYear: String,
    onExpYearChange: (String) -> Unit,
    cvv: String,
    onCvvChange: (String) -> Unit,
    payButtonText: String,
    isSecureInfoVisible: Boolean,
    verifyOrderText: String,
    onBackClick: () -> Unit,
    onPayClick: () -> Unit,
    onExpInfoClick: () -> Unit,
    onCvvInfoClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TopBarComposable(title = "", onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp)
        ) {
            if (isSecureInfoVisible) {
                Row(
                    modifier = Modifier.padding(top = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lock),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Your payment info is stored securely",
                        fontFamily = poppinsRegular,
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }
            }

            // Card form
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Card holder
                    Text(
                        "Card holder",
                        fontFamily = poppinsRegular,
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                    BasicTextField(
                        value = cardHolder,
                        onValueChange = onCardHolderChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(45.dp),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = poppinsRegular,
                            color = Color.Black
                        )
                    )
                    Divider(color = InRideColors.DarkBlue, thickness = 1.dp)

                    Spacer(modifier = Modifier.height(10.dp))

                    // Card number
                    Text(
                        "Card number",
                        fontFamily = poppinsRegular,
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                    BasicTextField(
                        value = cardNumber,
                        onValueChange = { if (it.length <= 16) onCardNumberChange(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(45.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = poppinsRegular,
                            color = Color.Black
                        )
                    )
                    Divider(color = InRideColors.DarkBlue, thickness = 1.dp)

                    Spacer(modifier = Modifier.height(10.dp))

                    // Expiry & CVV row
                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Expiry date
                        Column(modifier = Modifier.width(120.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Expiry date",
                                    fontFamily = poppinsRegular,
                                    fontSize = 16.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    painter = painterResource(R.drawable.ic_info_icon),
                                    contentDescription = "Info",
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { onExpInfoClick() },
                                    tint = Color.Unspecified
                                )
                            }
                            Row(
                                modifier = Modifier.height(45.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BasicTextField(
                                    value = expMonth,
                                    onValueChange = { if (it.length <= 2) onExpMonthChange(it) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        fontFamily = poppinsRegular,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center
                                    )
                                )
                                Text(
                                    "/",
                                    color = Color.Gray,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                BasicTextField(
                                    value = expYear,
                                    onValueChange = { if (it.length <= 2) onExpYearChange(it) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        fontFamily = poppinsRegular,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                            Divider(color = InRideColors.DarkBlue, thickness = 1.dp)
                        }

                        Spacer(modifier = Modifier.width(40.dp))

                        // CVV
                        Column(modifier = Modifier.width(120.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "CVV",
                                    fontFamily = poppinsRegular,
                                    fontSize = 16.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    painter = painterResource(R.drawable.ic_info_icon),
                                    contentDescription = "Info",
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { onCvvInfoClick() },
                                    tint = Color.Unspecified
                                )
                            }
                            BasicTextField(
                                value = cvv,
                                onValueChange = { if (it.length <= 3) onCvvChange(it) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(45.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontFamily = poppinsRegular,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center
                                )
                            )
                            Divider(color = InRideColors.DarkBlue, thickness = 1.dp)
                        }
                    }
                }
            }

            // Card brand images
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_visa),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 40.dp, height = 35.dp)
                        .padding(14.dp),
                    tint = Color.Unspecified
                )
                Icon(
                    painter = painterResource(R.drawable.ic_master),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 40.dp, height = 35.dp)
                        .padding(14.dp),
                    tint = Color.Unspecified
                )
                Icon(
                    painter = painterResource(R.drawable.ic_mada),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 40.dp, height = 35.dp)
                        .padding(14.dp),
                    tint = Color.Unspecified
                )
            }

            if (verifyOrderText.isNotEmpty()) {
                Text(
                    text = verifyOrderText,
                    fontFamily = poppinsRegular,
                    fontSize = 16.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp)
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            // Pay button
            Text(
                text = payButtonText,
                color = Color.White,
                fontSize = 16.sp,
                fontFamily = poppinsMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(31.dp))
                    .background(InRideColors.DarkBlue)
                    .clickable { onPayClick() }
                    .padding(vertical = 11.dp)
            )
        }
    }
}

// ─── Scheduled Ride List Screen ─────────────────────────────────

@Composable
fun ScheduledRideListScreen(
    showTopBar: Boolean = true,
    showShimmer: Boolean,
    showNoData: Boolean,
    onBackClick: () -> Unit,
    onGetRideClick: () -> Unit,
    shimmerContent: @Composable () -> Unit,
    listContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        if (showTopBar) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.back_image_new_new),
                    contentDescription = "Back",
                    modifier = Modifier
                        .size(35.dp)
                        .clickable { onBackClick() },
                    tint = Color.Unspecified
                )
                Text(
                    text = stringResource(R.string.scheduled_rides),
                    fontSize = 22.sp,
                    fontFamily = poppinsBold,
                    color = Color.Black,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (showShimmer) {
                shimmerContent()
            } else if (showNoData) {
                // No data layout
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ridehistory_ic),
                        contentDescription = null,
                        tint = Color.Unspecified
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.you_have_no_scheduleride),
                        fontSize = 18.sp,
                        fontFamily = poppinsMedium,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = stringResource(R.string.lets_schedule_ride),
                        fontSize = 14.sp,
                        fontFamily = poppinsMedium,
                        color = Color.Gray
                    )
                }
            } else {
                listContent()
            }
        }
    }
}

// ─── Shimmer placeholder for schedule ride list ─────────────────

@Composable
fun ShimmerScheduleRideList() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        repeat(5) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE0E0E0))
            )
        }
    }
}

// ─── Ride Transactions Screen ───────────────────────────────────

@Composable
fun RideTransactionsScreen(
    showShimmer: Boolean,
    showNoData: Boolean,
    isLoadingMore: Boolean,
    onGetRideClick: () -> Unit,
    shimmerContent: @Composable () -> Unit,
    listContent: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        if (showShimmer) {
            shimmerContent()
        } else if (showNoData) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(R.drawable.ridehistory_ic),
                    contentDescription = null,
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.you_have_no_ride),
                    fontSize = 18.sp,
                    fontFamily = poppinsMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = stringResource(R.string.lets_ride),
                    fontSize = 14.sp,
                    fontFamily = poppinsMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(30.dp))
                Text(
                    text = stringResource(R.string.get_a_ride),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontFamily = poppinsBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .width(200.dp)
                        .height(50.dp)
                        .clip(RoundedCornerShape(25.dp))
                        .background(InRideColors.DarkBlue)
                        .clickable { onGetRideClick() }
                        .wrapContentHeight(Alignment.CenterVertically)
                )
            }
        } else {
            listContent()
        }

        // Loading more indicator at bottom
        if (isLoadingMore) {
            Text(
                text = "Loading . . .",
                fontSize = 14.sp,
                fontFamily = poppinsMedium,
                color = InRideColors.DarkBlue,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color.White)
                    .padding(5.dp)
            )
        }
    }
}

// ─── WebView Screen (shared for Terms, WebView, PDF activities) ──

@Composable
fun WebViewScreen(
    title: String,
    onBackClick: () -> Unit,
    showLoading: Boolean,
    webViewContent: @Composable () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Toolbar row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.back_image_new_new),
                contentDescription = "Back",
                modifier = Modifier
                    .size(35.dp)
                    .clickable { onBackClick() },
                tint = Color.Unspecified
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                fontSize = 18.sp,
                fontFamily = poppinsBold,
                color = Color.Black,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            trailingContent?.invoke()
        }
        Divider(color = Color.LightGray, thickness = 0.5.dp)

        Box(modifier = Modifier.fillMaxSize()) {
            webViewContent()
            if (showLoading) {
                CircularProgressIndicator(
                    color = InRideColors.DarkBlue,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

// ─── Ride Cancel Issue Screen ────────────────────────────────────

@Composable
fun RideCancelIssueScreen(
    onBackClick: () -> Unit,
    listContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TopBarComposable(
            title = stringResource(R.string.support),
            onBackClick = onBackClick
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            shape = RoundedCornerShape(3.dp)
        ) {
            listContent()
        }
    }
}

// ─── Change Drop Location Screen ─────────────────────────────────

@Composable
fun ChangeDropLocationScreen(
    pickupAddress: String,
    destinationQuery: String,
    onDestinationChange: (String) -> Unit,
    isSearching: Boolean,
    noRegionFound: Boolean,
    onBackClick: () -> Unit,
    searchResultContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TopBarComposable(
            title = stringResource(R.string.change_drop_location),
            onBackClick = onBackClick
        )

        // Pickup location display (read-only)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF32BB78))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = pickupAddress,
                fontSize = 14.sp,
                fontFamily = poppinsRegular,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        Divider(color = Color.LightGray)

        // Destination search field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.destination_circle_ic),
                contentDescription = null,
                modifier = Modifier.size(10.dp),
                tint = Color.Unspecified
            )
            Spacer(modifier = Modifier.width(12.dp))
            BasicTextField(
                value = destinationQuery,
                onValueChange = onDestinationChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 14.sp,
                    fontFamily = poppinsRegular,
                    color = Color.Black
                ),
                decorationBox = { innerTextField ->
                    if (destinationQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.text_where_to_go),
                            fontSize = 14.sp,
                            fontFamily = poppinsRegular,
                            color = Color.Gray
                        )
                    }
                    innerTextField()
                }
            )
        }

        Divider(color = Color.LightGray)

        if (noRegionFound) {
            Text(
                text = stringResource(R.string.no_results_found),
                fontSize = 14.sp,
                fontFamily = poppinsRegular,
                color = Color.Red,
                modifier = Modifier.padding(16.dp)
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            searchResultContent()
            if (isSearching) {
                CircularProgressIndicator(
                    color = InRideColors.DarkBlue,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                )
            }
        }
    }
}

// ─── Country Picker Screen (for dialog/bottom sheet) ─────────────

@Composable
fun CountryPickerScreen(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    showNoData: Boolean,
    onBackClick: (() -> Unit)? = null,
    listContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        if (onBackClick != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.back_image_new_new),
                    contentDescription = "Back",
                    modifier = Modifier
                        .size(30.dp)
                        .clickable { onBackClick() },
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.select_forur_a_country),
                    fontSize = 18.sp,
                    fontFamily = poppinsBold,
                    color = Color.Black
                )
            }
        }

        // Search field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
                Text(
                    stringResource(R.string.search_for_a_country),
                    fontFamily = poppinsRegular,
                    color = Color.Gray
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.search),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            singleLine = true
        )

        if (showNoData) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(R.drawable.ridehistory_ic),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "No result found",
                    fontSize = 14.sp,
                    fontFamily = poppinsMedium,
                    color = Color.Gray
                )
            }
        } else {
            listContent()
        }
    }
}

// ─── Navigation Drawer Header ────────────────────────────────────

@Composable
fun NavigationHeaderContent(
    userName: String,
    ratingText: String,
    profileImageUrl: String?,
    onEditProfileClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PicassoImage(
                imageUrl = profileImageUrl,
                placeholderRes = R.drawable.placeholder,
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = userName,
                    fontSize = 16.sp,
                    fontFamily = poppinsMedium,
                    color = InRideColors.DarkBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.edit_profile),
                    fontSize = 12.sp,
                    fontFamily = poppinsRegular,
                    color = Color.Gray,
                    modifier = Modifier.clickable { onEditProfileClick() }
                )
            }
            // Rating
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.star_ic),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = ratingText,
                    fontSize = 14.sp,
                    fontFamily = poppinsMedium,
                    color = InRideColors.DarkBlue
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Divider(color = Color(0xFFE0E0E0))
    }
}

// ─── Offer Fare View ─────────────────────────────────────────────

@Composable
fun OfferFareViewContent(
    currencySymbol: String,
    fareAmount: String,
    onFareChange: (String) -> Unit,
    recommendedText: String,
    offerReasonText: String,
    isLoading: Boolean,
    onRequestNow: () -> Unit,
    onBackClick: () -> Unit,
    onCollapseClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(16.dp)
    ) {
        // Collapse handle
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.LightGray)
                .clickable { onCollapseClick() }
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.offer_your_fare),
            fontSize = 18.sp,
            fontFamily = poppinsBold,
            color = InRideColors.DarkBlue
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Fare input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currencySymbol,
                fontSize = 22.sp,
                fontFamily = poppinsBold,
                color = InRideColors.DarkBlue
            )
            Spacer(modifier = Modifier.width(8.dp))
            BasicTextField(
                value = fareAmount,
                onValueChange = onFareChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 22.sp,
                    fontFamily = poppinsBold,
                    color = InRideColors.DarkBlue
                )
            )
        }
        Divider(
            modifier = Modifier.padding(vertical = 8.dp),
            color = InRideColors.DarkBlue,
            thickness = 1.dp
        )

        if (recommendedText.isNotEmpty()) {
            Text(
                text = recommendedText,
                fontSize = 12.sp,
                fontFamily = poppinsRegular,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        if (offerReasonText.isNotEmpty()) {
            Text(
                text = offerReasonText,
                fontSize = 12.sp,
                fontFamily = poppinsRegular,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator(
                color = InRideColors.DarkBlue,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            // Request Now button
            Text(
                text = stringResource(R.string.request_now),
                color = Color.White,
                fontSize = 16.sp,
                fontFamily = poppinsBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(31.dp))
                    .background(InRideColors.DarkBlue)
                    .clickable { onRequestNow() }
                    .padding(vertical = 14.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.back),
                fontSize = 14.sp,
                fontFamily = poppinsMedium,
                color = InRideColors.DarkBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onBackClick() }
                    .padding(vertical = 8.dp)
            )
        }
    }
}

// ─── Schedule Search Pickup Screen ───────────────────────────────

@Composable
fun ScheduleSearchPickupScreen(
    sourceQuery: String,
    onSourceChange: (String) -> Unit,
    destQuery: String,
    onDestChange: (String) -> Unit,
    isSourceFocused: Boolean,
    onSourceFocus: () -> Unit,
    onDestFocus: () -> Unit,
    isSearching: Boolean,
    onBackClick: () -> Unit,
    onSetOnMapClick: () -> Unit,
    onCurrentLocationClick: () -> Unit,
    tabContent: @Composable () -> Unit,
    searchResultContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Top bar with source/dest fields
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(10.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.back_image_new_new),
                contentDescription = "Back",
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onBackClick() },
                tint = Color.Unspecified
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Source field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .clickable { onSourceFocus() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF32BB78))
                )
                Spacer(modifier = Modifier.width(12.dp))
                if (isSourceFocused) {
                    BasicTextField(
                        value = sourceQuery,
                        onValueChange = onSourceChange,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 14.sp,
                            fontFamily = poppinsRegular,
                            color = Color.Black
                        ),
                        decorationBox = { innerTextField ->
                            if (sourceQuery.isEmpty()) {
                                Text(
                                    stringResource(R.string.pickup_location),
                                    fontSize = 14.sp,
                                    fontFamily = poppinsRegular,
                                    color = Color.Gray
                                )
                            }
                            innerTextField()
                        }
                    )
                } else {
                    Text(
                        text = sourceQuery.ifEmpty { stringResource(R.string.pickup_location) },
                        fontSize = 14.sp,
                        fontFamily = poppinsRegular,
                        color = if (sourceQuery.isEmpty()) Color.Gray else Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Divider(
                modifier = Modifier.padding(vertical = 6.dp, horizontal = 20.dp),
                color = Color.LightGray
            )

            // Destination field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .clickable { onDestFocus() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.destination_circle_ic),
                    contentDescription = null,
                    modifier = Modifier.size(10.dp),
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.width(12.dp))
                if (!isSourceFocused) {
                    BasicTextField(
                        value = destQuery,
                        onValueChange = onDestChange,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 14.sp,
                            fontFamily = poppinsRegular,
                            color = Color.Black
                        ),
                        decorationBox = { innerTextField ->
                            if (destQuery.isEmpty()) {
                                Text(
                                    stringResource(R.string.text_where_to_go),
                                    fontSize = 14.sp,
                                    fontFamily = poppinsRegular,
                                    color = Color.Gray
                                )
                            }
                            innerTextField()
                        }
                    )
                } else {
                    Text(
                        text = destQuery.ifEmpty { stringResource(R.string.text_where_to_go) },
                        fontSize = 14.sp,
                        fontFamily = poppinsRegular,
                        color = if (destQuery.isEmpty()) Color.Gray else Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Divider(color = Color.LightGray, thickness = 1.dp)

        // Action buttons row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.set_location_on_map),
                fontSize = 14.sp,
                fontFamily = poppinsMedium,
                color = InRideColors.DarkBlue,
                modifier = Modifier.clickable { onSetOnMapClick() }
            )
            Text(
                text = stringResource(R.string.current_location),
                fontSize = 14.sp,
                fontFamily = poppinsMedium,
                color = InRideColors.DarkBlue,
                modifier = Modifier.clickable { onCurrentLocationClick() }
            )
        }

        Divider(color = Color.LightGray)

        // Tab content (Recent / Saved tabs + lists) or search results
        Box(modifier = Modifier.fillMaxSize()) {
            if (isSearching) {
                searchResultContent()
            } else {
                tabContent()
            }
        }
    }
}

// ─── Home Toolbar (Menu + InRide heading) ────────────────────────

@Composable
fun HomeToolbar(
    isMenuVisible: Boolean,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isMenuVisible) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp, top = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Menu button with shadow circle background
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onMenuClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.new_side_menu),
                contentDescription = "Menu",
                modifier = Modifier.size(30.dp),
                tint = Color.Unspecified
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "InRide",
            fontSize = 26.sp,
            fontFamily = poppinsBold,
            color = InRideColors.DarkBlue
        )
        Spacer(modifier = Modifier.weight(1f))
        // Invisible spacer to balance the menu button
        Spacer(modifier = Modifier.size(50.dp))
    }
}

// ─── Map Icon Overlay (Current Location + Google Logo) ───────────

@Composable
fun MapIconOverlay(
    isVisible: Boolean,
    bottomPaddingDp: Int,
    onCurrentLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isVisible) return
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = bottomPaddingDp.dp)
    ) {
        // Google logo - bottom start
        Icon(
            painter = painterResource(R.drawable.map_logo_ic),
            contentDescription = "Google",
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp)
                .width(80.dp)
                .height(30.dp),
            tint = Color.Unspecified
        )
        // Current location button - bottom end
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp)
                .size(50.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onCurrentLocationClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_my_location),
                contentDescription = "Current location",
                modifier = Modifier.size(30.dp),
                tint = Color.Unspecified
            )
        }
    }
}

// ─── Internet Banner (offline/online) ────────────────────────────

@Composable
fun InternetBanner(
    isOffline: Boolean,
    message: String,
    modifier: Modifier = Modifier
) {
    if (!isOffline) return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(Color.Red),
        contentAlignment = Alignment.BottomStart
    ) {
        Text(
            text = message,
            fontSize = 16.sp,
            fontFamily = poppinsBold,
            color = Color.White,
            modifier = Modifier.padding(start = 20.dp, bottom = 5.dp)
        )
    }
}

// ─── Navigation Drawer Content ───────────────────────────────────

@Composable
fun DrawerContent(
    userName: String,
    ratingText: String,
    profileImageUrl: String?,
    onProfileClick: () -> Unit,
    menuContent: @Composable () -> Unit,
    onInstagramClick: () -> Unit,
    onTwitterClick: () -> Unit,
    onFacebookClick: () -> Unit,
    onBecomeDriverClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(top = 60.dp)
    ) {
        // ── Profile Header ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onProfileClick() }
                .padding(start = 20.dp, end = 20.dp, top = 5.dp, bottom = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PicassoImage(
                    imageUrl = profileImageUrl,
                    placeholderRes = R.drawable.nav_profile_img,
                    modifier = Modifier
                        .size(55.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    PoppinsText(
                        text = userName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.TextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    PoppinsText(
                        text = stringResource(R.string.edit_profile),
                        color = InRideColors.TextColor
                    )

                }
            }
            Spacer(modifier = Modifier.height(15.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.baseline_star_24),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = InRideColors.DarkBlue
                )
                Spacer(modifier = Modifier.width(3.dp))
                PoppinsText(
                    text = ratingText,
                   // fontSize = 11.sp,
                    //fontFamily = poppinsMedium,
                    color = InRideColors.TextColor
                )
            }
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(Color(0xFFF0F0F0))
        )

        // ── Menu items (Compose adapter content) ──
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                menuContent()

                // Divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(Color(0xFFF0F0F0))
                )

                Spacer(modifier = Modifier.height(10.dp))
                // Follow Us header
                SocialRow(
                    iconRes = R.drawable.follow_us_new,
                    label = stringResource(R.string.follow_us),
                    isBold = true,
                    onClick = {}
                )
                SocialRow(
                    iconRes = R.drawable.insta_new,
                    label = stringResource(R.string.instagram),
                    isBold = false,
                    onClick = onInstagramClick
                )
                SocialRow(
                    iconRes = R.drawable.x_new,
                    label = stringResource(R.string.twitter),
                    isBold = false,
                    onClick = onTwitterClick
                )
                SocialRow(
                    iconRes = R.drawable.face,
                    label = stringResource(R.string.facebook),
                    isBold = false,
                    onClick = onFacebookClick
                )
            }
        }

        // ── Become a Driver banner ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                .height(75.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFDBDCF0))
                .clickable { onBecomeDriverClick() },
            contentAlignment = Alignment.CenterStart
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp)) {
                PoppinsText(
                    text = stringResource(R.string.become_a_driver),
                    maxLines = 1,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.BlueLight
                )
                PoppinsText(
                    text = stringResource(R.string.earn_money_on_your_schedule),
                    maxLines = 1,
                    fontSize = 13.sp,
                    color = InRideColors.BlueLight
                )
//                Text(
//                    text = stringResource(R.string.become_a_driver),
//                    fontSize = 12.sp,
//                    fontFamily = poppinsBold,
//                    color = Color(0xFF7074C2),
//                    maxLines = 1
//                )
//                Text(
//                    text = stringResource(R.string.earn_money_on_your_schedule),
//                    fontSize = 10.sp,
//                    fontFamily = poppinsMedium,
//                    color = Color(0xFF7074C2),
//                    maxLines = 1
//                )
            }
        }
    }
}

@Composable
private fun SocialRow(
    @DrawableRes iconRes: Int,
    label: String,
    isBold: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != {}) { onClick() }
            .padding(start = 20.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(12.dp))
        PoppinsText(
            text = label,
            fontSize = 18.sp,
            fontWeight = FontWeight.Normal,
            color = InRideColors.TextColor
        )
//        Text(
//            text = label,
//            fontSize = 18.sp,
//            fontWeight = poppinsMedium,
//            fontFamily = if (isBold) poppinsBold else poppinsRegular,
//            color = InRideColors.TextColor
//        )
    }
}
