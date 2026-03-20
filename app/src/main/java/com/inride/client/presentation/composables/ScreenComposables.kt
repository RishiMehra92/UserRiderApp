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
import androidx.compose.ui.viewinterop.AndroidView
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.squareup.picasso.Picasso
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily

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
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                label = { Text(stringResource(R.string.enter_promo_code), fontFamily = poppinsRegular) },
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

        // Search bar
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
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        painter = painterResource(R.drawable.ic_cross_internal),
                        contentDescription = "Clear",
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { onClearClick() }
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            singleLine = true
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
                    Text("Card holder", fontFamily = poppinsRegular, fontSize = 16.sp, color = Color.Gray)
                    BasicTextField(
                        value = cardHolder,
                        onValueChange = onCardHolderChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(45.dp),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = poppinsRegular, color = Color.Black)
                    )
                    Divider(color = InRideColors.DarkBlue, thickness = 1.dp)

                    Spacer(modifier = Modifier.height(10.dp))

                    // Card number
                    Text("Card number", fontFamily = poppinsRegular, fontSize = 16.sp, color = Color.Gray)
                    BasicTextField(
                        value = cardNumber,
                        onValueChange = { if (it.length <= 16) onCardNumberChange(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(45.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = poppinsRegular, color = Color.Black)
                    )
                    Divider(color = InRideColors.DarkBlue, thickness = 1.dp)

                    Spacer(modifier = Modifier.height(10.dp))

                    // Expiry & CVV row
                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Expiry date
                        Column(modifier = Modifier.width(120.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Expiry date", fontFamily = poppinsRegular, fontSize = 16.sp, color = Color.Gray, modifier = Modifier.weight(1f))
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
                                    textStyle = androidx.compose.ui.text.TextStyle(fontFamily = poppinsRegular, color = Color.Black, textAlign = TextAlign.Center)
                                )
                                Text("/", color = Color.Gray, modifier = Modifier.padding(horizontal = 4.dp))
                                BasicTextField(
                                    value = expYear,
                                    onValueChange = { if (it.length <= 2) onExpYearChange(it) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = androidx.compose.ui.text.TextStyle(fontFamily = poppinsRegular, color = Color.Black, textAlign = TextAlign.Center)
                                )
                            }
                            Divider(color = InRideColors.DarkBlue, thickness = 1.dp)
                        }

                        Spacer(modifier = Modifier.width(40.dp))

                        // CVV
                        Column(modifier = Modifier.width(120.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("CVV", fontFamily = poppinsRegular, fontSize = 16.sp, color = Color.Gray, modifier = Modifier.weight(1f))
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
                                textStyle = androidx.compose.ui.text.TextStyle(fontFamily = poppinsRegular, color = Color.Black, textAlign = TextAlign.Center)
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
                Icon(painter = painterResource(R.drawable.ic_visa), contentDescription = null, modifier = Modifier.size(width = 40.dp, height = 35.dp).padding(14.dp), tint = Color.Unspecified)
                Icon(painter = painterResource(R.drawable.ic_master), contentDescription = null, modifier = Modifier.size(width = 40.dp, height = 35.dp).padding(14.dp), tint = Color.Unspecified)
                Icon(painter = painterResource(R.drawable.ic_mada), contentDescription = null, modifier = Modifier.size(width = 40.dp, height = 35.dp).padding(14.dp), tint = Color.Unspecified)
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
