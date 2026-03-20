package com.inride.client.presentation.shimmer

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

// ─── Primitive helpers ──────────────────────────────────────────

@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
    val brush = shimmerBrush()
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(brush)
    )
}

@Composable
fun ShimmerCircle(modifier: Modifier = Modifier) {
    val brush = shimmerBrush()
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(brush)
    )
}

// ─── Composite layouts ──────────────────────────────────────────

/**
 * Simple thumbnail + two text lines (mirrors layout_shimmer.xml).
 * Used in ScheduleConfirmRequest vehicle list shimmer.
 */
@Composable
fun ShimmerSimpleItem(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerBox(Modifier.size(50.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerBox(Modifier.fillMaxWidth(0.6f).height(14.dp))
            Spacer(Modifier.height(8.dp))
            ShimmerBox(Modifier.fillMaxWidth(0.4f).height(12.dp))
        }
    }
}

/**
 * Ride transaction shimmer row (mirrors layout_shimmer_ride_transaction.xml).
 * Icon circle + two text lines on left, price box on right.
 */
@Composable
fun ShimmerRideTransactionItem(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerCircle(Modifier.size(40.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerBox(Modifier.fillMaxWidth(0.7f).height(14.dp))
            Spacer(Modifier.height(8.dp))
            ShimmerBox(Modifier.fillMaxWidth(0.5f).height(12.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            ShimmerBox(Modifier.width(50.dp).height(14.dp))
            Spacer(Modifier.height(8.dp))
            ShimmerBox(Modifier.width(35.dp).height(12.dp))
        }
    }
}

/**
 * Schedule ride transaction shimmer (mirrors layout_shimmer_scheduleride_transaction.xml).
 */
@Composable
fun ShimmerScheduleRideTransactionItem(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerCircle(Modifier.size(40.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerBox(Modifier.fillMaxWidth(0.65f).height(14.dp))
            Spacer(Modifier.height(8.dp))
            ShimmerBox(Modifier.fillMaxWidth(0.45f).height(12.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            ShimmerBox(Modifier.width(55.dp).height(14.dp))
            Spacer(Modifier.height(8.dp))
            ShimmerBox(Modifier.width(40.dp).height(12.dp))
        }
    }
}

/**
 * Car list shimmer item (mirrors layout_shimmer_carlist.xml).
 * Car icon placeholder + name + price on right.
 */
@Composable
fun ShimmerCarListItem(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerBox(Modifier.width(35.dp).height(25.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerBox(Modifier.fillMaxWidth(0.5f).height(14.dp))
            Spacer(Modifier.height(6.dp))
            ShimmerBox(Modifier.fillMaxWidth(0.35f).height(12.dp))
        }
        Spacer(Modifier.width(12.dp))
        ShimmerBox(Modifier.width(50.dp).height(16.dp))
    }
}

/**
 * Bottom dialog shimmer for place picker (mirrors bottom_dialog_shimmer.xml).
 * Location info placeholder with place name, address, fare, vehicle details.
 */
@Composable
fun ShimmerBottomDialog(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Place name
        ShimmerBox(Modifier.fillMaxWidth(0.6f).height(16.dp))
        Spacer(Modifier.height(10.dp))
        // Address
        ShimmerBox(Modifier.fillMaxWidth(0.85f).height(14.dp))
        Spacer(Modifier.height(8.dp))
        ShimmerBox(Modifier.fillMaxWidth(0.7f).height(14.dp))
        Spacer(Modifier.height(16.dp))
        // Fare row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ShimmerBox(Modifier.width(80.dp).height(14.dp))
            ShimmerBox(Modifier.width(60.dp).height(14.dp))
        }
        Spacer(Modifier.height(16.dp))
        // Button placeholder
        ShimmerBox(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
        )
    }
}

/**
 * Find-driver dialog shimmer (mirrors bottom_dialog__finddriver_shimmer.xml).
 * Driver icon + location details + confirm button.
 */
@Composable
fun ShimmerFindDriverDialog(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ShimmerCircle(Modifier.size(60.dp))
        Spacer(Modifier.height(12.dp))
        ShimmerBox(Modifier.fillMaxWidth(0.5f).height(14.dp))
        Spacer(Modifier.height(8.dp))
        ShimmerBox(Modifier.fillMaxWidth(0.7f).height(12.dp))
        Spacer(Modifier.height(8.dp))
        ShimmerBox(Modifier.fillMaxWidth(0.6f).height(12.dp))
        Spacer(Modifier.height(16.dp))
        ShimmerBox(
            Modifier
                .fillMaxWidth(0.7f)
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
        )
    }
}

/**
 * Category item shimmer (mirrors layout_shimmer_categroy.xml).
 */
@Composable
fun ShimmerCategoryItem(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerCircle(Modifier.size(44.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerBox(Modifier.fillMaxWidth(0.5f).height(14.dp))
            Spacer(Modifier.height(6.dp))
            ShimmerBox(Modifier.fillMaxWidth(0.35f).height(12.dp))
        }
        ShimmerBox(Modifier.width(50.dp).height(14.dp))
    }
}

/**
 * Category header shimmer (mirrors layout_shimmer_categroy_head.xml).
 */
@Composable
fun ShimmerCategoryHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerCircle(Modifier.size(56.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerBox(Modifier.fillMaxWidth(0.6f).height(16.dp))
            Spacer(Modifier.height(8.dp))
            ShimmerBox(Modifier.fillMaxWidth(0.4f).height(12.dp))
        }
        Column(horizontalAlignment = Alignment.End) {
            ShimmerBox(Modifier.width(60.dp).height(14.dp))
            Spacer(Modifier.height(6.dp))
            ShimmerBox(Modifier.width(40.dp).height(12.dp))
        }
    }
}

/**
 * Saved location shimmer (mirrors layout_shimmer_saved_location.xml).
 */
@Composable
fun ShimmerSavedLocationItem(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerCircle(Modifier.size(40.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerBox(Modifier.fillMaxWidth(0.55f).height(14.dp))
            Spacer(Modifier.height(8.dp))
            ShimmerBox(Modifier.fillMaxWidth(0.8f).height(12.dp))
        }
        Spacer(Modifier.width(8.dp))
        ShimmerBox(Modifier.size(24.dp))
    }
}

// ─── List composables ───────────────────────────────────────────

/**
 * Repeats [content] [count] times inside a Column.
 * Convenience for replacing multiple `<include>` tags in XML.
 */
@Composable
fun ShimmerList(
    count: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier) {
        repeat(count) { content() }
    }
}

/** 4× simple items — matches ScheduleConfirmRequest shimmer. */
@Composable
fun ShimmerSimpleList(modifier: Modifier = Modifier, count: Int = 4) {
    ShimmerList(count = count, modifier = modifier) { ShimmerSimpleItem() }
}

/** 8× ride-transaction items — matches fragment_ride_transactions shimmer. */
@Composable
fun ShimmerRideTransactionList(modifier: Modifier = Modifier, count: Int = 8) {
    ShimmerList(count = count, modifier = modifier) { ShimmerRideTransactionItem() }
}

/** 9× schedule ride transaction items — matches home/scheduled-ride shimmer. */
@Composable
fun ShimmerScheduleRideList(modifier: Modifier = Modifier, count: Int = 9) {
    ShimmerList(count = count, modifier = modifier) { ShimmerScheduleRideTransactionItem() }
}

/** 7× car list items — matches find-driver shimmer. */
@Composable
fun ShimmerCarList(modifier: Modifier = Modifier, count: Int = 7) {
    ShimmerList(count = count, modifier = modifier) { ShimmerCarListItem() }
}
