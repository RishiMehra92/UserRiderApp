package com.inride.client.presentation.home.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText
import kotlinx.coroutines.flow.distinctUntilChanged
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

/**
 * Data class holding the selected date-time from the picker.
 */
data class SchedulePickerResult(
    val displayText: String,      // e.g. "Mon 09 Mar 5:00 PM"
    val formattedDateTime: String  // e.g. "2026-03-09 17:00:00"
)

/**
 * Compose bottom sheet content for "Select your pickup time" picker.
 * Replicates the curved wheel-style picker from schedule_dialog_layout.xml.
 *
 * @param isScheduleOn Whether a schedule is already active (changes cancel button text)
 * @param onConfirm Called with the selected date/time when user taps "Select this date & time"
 * @param onCancel Called when user taps cancel / "Set to current date and time"
 */
@Composable
fun SchedulePickerSheet(
    isScheduleOn: Boolean,
    onConfirm: (SchedulePickerResult) -> Unit,
    onCancel: () -> Unit
) {
    // Generate items starting 2 hours from now, rounded UP to the next 15-minute boundary.
    // Rounding up ensures the default wheel position is always a valid selection —
    // without this, a minute remainder (e.g. 4:06 → 6:06) causes the minute wheel to
    // default to "00" which is 6 minutes short of the 2-hour threshold and shows the
    // error message immediately on open.
    //   4:06 PM → +2h = 6:06 → round up → 6:15 PM  ✓
    //   4:00 PM → +2h = 6:00 → already on boundary → 6:00 PM  ✓
    //   4:46 PM → +2h = 6:46 → round up → 7:00 PM  ✓
    val minCalendar = remember {
        Calendar.getInstance().apply {
            add(Calendar.HOUR, 2)
            val remainder = get(Calendar.MINUTE) % 15
            if (remainder > 0) add(Calendar.MINUTE, 15 - remainder)
        }
    }

    // ── Day items (31 days) ──
    val dayItems = remember(minCalendar) {
        val today = Calendar.getInstance()
        val items = mutableListOf<DayItem>()
        val cal = minCalendar.clone() as Calendar
        for (i in 0 until 31) {
            val isTodayDate = cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
                    && cal.get(Calendar.YEAR) == today.get(Calendar.YEAR)
            val dayLabel = if (isTodayDate) "Today" else {
                SimpleDateFormat("EEE", Locale.ENGLISH).format(cal.time)
            }
            val dateLabel = SimpleDateFormat("d MMM", Locale.ENGLISH).format(cal.time)
            items.add(
                DayItem(
                    label = "$dayLabel $dateLabel",
                    calendar = cal.clone() as Calendar
                )
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        items
    }

    // ── Hour items (1–12) ──
    val hourItems = remember { (1..12).map { it.toString() } }

    // ── Minute items (00, 15, 30, 45) ──
    val minuteItems = remember { listOf("00", "15", "30", "45") }

    // ── AM/PM ──
    val amPmItems = remember { listOf("AM", "PM") }

    // Default selections from minCalendar
    val defaultHour12 = remember {
        val h = minCalendar.get(Calendar.HOUR)
        if (h == 0) 12 else h
    }
    val defaultMinuteIdx = remember {
        val m = minCalendar.get(Calendar.MINUTE)
        val idx = (m / 15)
        if (idx >= 4) 0 else idx
    }
    val defaultAmPmIdx = remember {
        if (minCalendar.get(Calendar.AM_PM) == Calendar.AM) 0 else 1
    }

    var selectedDayIdx by remember { mutableIntStateOf(0) }
    var selectedHourIdx by remember { mutableIntStateOf(defaultHour12 - 1) }
    var selectedMinuteIdx by remember { mutableIntStateOf(defaultMinuteIdx) }
    var selectedAmPmIdx by remember { mutableIntStateOf(defaultAmPmIdx) }

    // Build the result
    val result by remember {
        derivedStateOf {
            buildPickerResult(
                dayItems, selectedDayIdx,
                hourItems, selectedHourIdx,
                minuteItems, selectedMinuteIdx,
                amPmItems, selectedAmPmIdx
            )
        }
    }

    // Refresh "now" every time a wheel changes so the validation is always current.
    // We track currentTimeMs as a mutableLongState so recomposition triggers correctly.
    var currentTimeMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(selectedDayIdx, selectedHourIdx, selectedMinuteIdx, selectedAmPmIdx) {
        currentTimeMs = System.currentTimeMillis()
    }

    // Minimum allowed time = now + 2 hours (in milliseconds).
    // The day column starts at this offset already, but the hour/minute/AM-PM wheels
    // are free-scrolling, so we enforce the same rule here to prevent the user from
    // dialling back to a time that is too close (< 2 hours away).
    val twoHoursMs = 2L * 60L * 60L * 1000L

    val isValidSelection by remember {
        derivedStateOf {
            try {
                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
                val selectedDate = sdf.parse(result.formattedDateTime)
                selectedDate != null && selectedDate.time >= (currentTimeMs + twoHoursMs)
            } catch (e: Exception) {
                false
            }
        }
    }

    val highlightColor = Color(0xFFF2F2F2)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color.White)
            .padding(top = 8.dp)
    ) {
        // ── Handle bar ───────────────────────────────────────
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFFD0D0D0))
                .align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // ── Title ────────────────────────────────────────────
        PoppinsText(
            text = stringResource(R.string.set_your_pickup_time),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 2.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // ── Wheel Picker Row ─────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(ITEM_HEIGHT_DP.dp * VISIBLE_ITEMS)
                .padding(horizontal = 8.dp)
        ) {
            // Selection highlight band (center row)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ITEM_HEIGHT_DP.dp)
                    .align(Alignment.Center)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(highlightColor)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ITEM_HEIGHT_DP.dp * VISIBLE_ITEMS),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Day column (wider)
                WheelColumn(
                    items = dayItems.map { it.label },
                    initialIndex = 0,
                    modifier = Modifier.weight(2.2f),
                    onSelectedChanged = { selectedDayIdx = it }
                )

                // Hour column
                WheelColumn(
                    items = hourItems,
                    initialIndex = selectedHourIdx,
                    modifier = Modifier.weight(1f),
                    onSelectedChanged = { selectedHourIdx = it }
                )

                // Minute column
                WheelColumn(
                    items = minuteItems,
                    initialIndex = selectedMinuteIdx,
                    modifier = Modifier.weight(1f),
                    onSelectedChanged = { selectedMinuteIdx = it }
                )

                // AM/PM column
                WheelColumn(
                    items = amPmItems,
                    initialIndex = selectedAmPmIdx,
                    modifier = Modifier.weight(1f),
                    onSelectedChanged = { selectedAmPmIdx = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Past-time error message ───────────────────────────
        if (!isValidSelection) {
            PoppinsText(
                text = stringResource(R.string.schedule_past_time_error),
                color = Color(0xFFD32F2F),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp)
            )
        }

        // ── "Select this date & time" button ─────────────────
        PoppinsButton(
            text = stringResource(R.string.set_this_date),
            onClick = { if (isValidSelection) onConfirm(result) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .alpha(if (isValidSelection) 1f else 0.4f)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // ── Cancel / "Set to current date and time" button ───
        PoppinsButton(
            text = if (isScheduleOn) {
                stringResource(R.string.set_current_date)
            } else {
                stringResource(R.string.cancel)
            },
            onClick = onCancel,
            backgroundColor = Color.White,
            textColor = InRideColors.DarkBlue,
            borderColor = InRideColors.DarkBlue,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

// ─── Wheel Column (Curved Picker) ────────────────────────────────

private const val VISIBLE_ITEMS = 5
private const val HALF_VISIBLE = VISIBLE_ITEMS / 2
private const val ITEM_HEIGHT_DP = 40

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WheelColumn(
    items: List<String>,
    initialIndex: Int,
    modifier: Modifier = Modifier,
    onSelectedChanged: (Int) -> Unit
) {
    // Add padding items so the first/last real items can be centered
    val paddedItems = remember(items) {
        val padding = List(HALF_VISIBLE) { "" }
        padding + items + padding
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val snapLayoutInfoProvider = remember(listState) { SnapLayoutInfoProvider(listState) }
    val flingBehavior = rememberSnapFlingBehavior(snapLayoutInfoProvider)

    // Track selected index from scroll position
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { firstVisible ->
                val selected = firstVisible.coerceIn(0, items.size - 1)
                onSelectedChanged(selected)
            }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.height(ITEM_HEIGHT_DP.dp * VISIBLE_ITEMS),
        flingBehavior = flingBehavior,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(paddedItems.size) { index ->
            val isBlank = index < HALF_VISIBLE || index >= paddedItems.size - HALF_VISIBLE
            val distFromCenter = remember {
                derivedStateOf {
                    calculateDistanceFromCenter(listState, index)
                }
            }

            val distance by distFromCenter
            val alphaPct = if (isBlank) 0f else (1f - (abs(distance) * 0.35f)).coerceIn(0.2f, 1f)
            val scalePct = if (isBlank) 0f else (1f - (abs(distance) * 0.12f)).coerceIn(0.7f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ITEM_HEIGHT_DP.dp)
                    .alpha(alphaPct)
                    .graphicsLayer {
                        scaleX = scalePct
                        scaleY = scalePct
                    },
                contentAlignment = Alignment.Center
            ) {
                if (!isBlank) {
                    PoppinsText(
                        text = paddedItems[index],
                        fontSize = 14.sp,
                        fontWeight = if (abs(distance) < 0.5f) FontWeight.SemiBold else FontWeight.Normal,
                        color = InRideColors.Black,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Calculates how far an item at [index] is from the center of the visible area.
 * Returns 0f for center, ±1f for top/bottom of visible range, etc.
 */
private fun calculateDistanceFromCenter(listState: LazyListState, index: Int): Float {
    val layoutInfo = listState.layoutInfo
    val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
    val itemInfo = layoutInfo.visibleItemsInfo.find { it.index == index } ?: return 3f
    val itemCenter = itemInfo.offset + itemInfo.size / 2f
    return (itemCenter - viewportCenter) / (itemInfo.size.toFloat().coerceAtLeast(1f))
}

// ─── Data Helpers ────────────────────────────────────────────────

private data class DayItem(
    val label: String,
    val calendar: Calendar
)

private fun buildPickerResult(
    dayItems: List<DayItem>, dayIdx: Int,
    hourItems: List<String>, hourIdx: Int,
    minuteItems: List<String>, minuteIdx: Int,
    amPmItems: List<String>, amPmIdx: Int
): SchedulePickerResult {
    val safeDay = dayIdx.coerceIn(dayItems.indices)
    val safeHour = hourIdx.coerceIn(hourItems.indices)
    val safeMinute = minuteIdx.coerceIn(minuteItems.indices)
    val safeAmPm = amPmIdx.coerceIn(amPmItems.indices)

    val cal = dayItems[safeDay].calendar.clone() as Calendar
    var hour24 = hourItems[safeHour].toInt()
    val isPM = amPmItems[safeAmPm] == "PM"

    // Convert 12-hour to 24-hour
    hour24 = when {
        hour24 == 12 && !isPM -> 0    // 12 AM = 0
        hour24 == 12 && isPM -> 12    // 12 PM = 12
        isPM -> hour24 + 12           // 1-11 PM = 13-23
        else -> hour24                // 1-11 AM = 1-11
    }

    cal.set(Calendar.HOUR_OF_DAY, hour24)
    cal.set(Calendar.MINUTE, minuteItems[safeMinute].toInt())
    cal.set(Calendar.SECOND, 0)

    val displayFormat = SimpleDateFormat("d MMM, h:mm a", Locale.ENGLISH)
    val outputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)

    return SchedulePickerResult(
        displayText = displayFormat.format(cal.time),
        formattedDateTime = outputFormat.format(cal.time)
    )
}
