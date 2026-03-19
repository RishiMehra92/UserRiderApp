package com.inride.client.presentation.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.promotion.Pmodel.Promotion
import com.inride.client.presentation.promotion.PromotionDescriptionActivityNew
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PromotionList(
    promotions: List<Promotion>,
    context: Context = LocalContext.current
) {
    LazyColumn(modifier = Modifier.fillMaxWidth()) {
        itemsIndexed(promotions) { index, promotion ->
            PromotionItem(promotion = promotion, index = index, context = context)
        }
    }
}

@Composable
private fun PromotionItem(
    promotion: Promotion,
    index: Int,
    context: Context
) {
    val daysLeft = remember { mutableStateOf(false) }
    val cashbackKeyList = promotion.cashbackeyList
    val maxText = if (!cashbackKeyList.isNullOrEmpty()) {
        cashbackKeyList[0].key ?: ""
    } else {
        stringResource(R.string.maximum_cashback)
    }
    val timeValue = calculateTimeLeft(promotion.endOn ?: "", daysLeft)
    val currency = Preferences.get(context, Preferences.CURRENCY)
    val isFirst = index == 0
    val backgroundColor = if (isFirst) InRideColors.DarkBlue else InRideColors.GreyLight
    val textColor = if (isFirst) InRideColors.White else InRideColors.Black

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 5.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable {
                Intent(context, PromotionDescriptionActivityNew::class.java).apply {
                    putExtra("title", promotion.title)
                    putExtra("description", promotion.subDesc)
                    putExtra("promoImage", promotion.promoImage)
                    putExtra("discountMax", promotion.discountMaximum)
                    putExtra("expiryDate", promotion.endOn)
                    putExtra("usedPromo", promotion.userUsedPromo)
                    putExtra("perUserLimit", promotion.perUserLimit)
                    putExtra("rideArea", promotion.rideArea)
                    putExtra("bg_color", promotion.bgColor)
                    putExtra("font_color", promotion.fontColor ?: "#2F313E")
                    putExtra("terms_n_conds", promotion.termsNConds)
                    val list = promotion.cashbackeyList
                    if (!list.isNullOrEmpty()) {
                        putExtra("cashBackList", Gson().toJson(list))
                    } else {
                        putExtra("cashBackList", "")
                    }
                    context.startActivity(this)
                }
            }
            .padding(8.dp)
    ) {
        PoppinsText(
            text = promotion.title ?: "",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
        Spacer(modifier = Modifier.height(5.dp))
        PoppinsText(
            text = "$maxText ${promotion.discountMaximum ?: 0} $currency",
            fontSize = 12.sp,
            color = textColor
        )
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).height(1.dp).background(InRideColors.White))
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (!isFirst) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painter = painterResource(R.drawable.next), contentDescription = null, modifier = Modifier.size(20.dp, 14.dp), tint = Color.Unspecified)
                    PoppinsText(text = stringResource(R.string.next_promotion), fontSize = 12.sp, color = InRideColors.GreyIcon, modifier = Modifier.padding(start = 5.dp))
                }
            }
            if (promotion.isSelected == 1) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painter = painterResource(R.drawable.check_mark), contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Unspecified)
                    PoppinsText(text = stringResource(R.string.applied), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.padding(start = 5.dp))
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            val timeLeftText = if (daysLeft.value) "$timeValue ${stringResource(R.string.day_left)}" else "$timeValue ${stringResource(R.string.hours_left)}"
            PoppinsText(text = timeLeftText, fontSize = 12.sp, color = textColor)
        }
    }
}

@SuppressLint("SimpleDateFormat")
private fun calculateTimeLeft(scheduleDate: String, daysLeft: androidx.compose.runtime.MutableState<Boolean>): Long {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.000'Z'", Locale.getDefault())
    return try {
        val d1 = Date()
        val d2 = sdf.parse(scheduleDate) ?: return 0
        val diff = d2.time - d1.time
        val hours = (diff / (1000 * 60 * 60)) % 24
        val days = (diff / (1000 * 60 * 60 * 24)) % 365
        if (days == 0L) { daysLeft.value = false; hours } else { daysLeft.value = true; days }
    } catch (e: ParseException) { e.printStackTrace(); 0 }
}
