package com.inride.client.presentation.rating

import android.content.Intent
import android.os.Bundle
import com.inride.client.core.util.AppLogger
import android.widget.Toast
import com.inride.client.core.util.CurrencyUtils.formatCurrencyAmount
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.domain.models.verifyOTP.ChasingPromotion
import com.google.maps.android.PolyUtil
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.LoginOtp.LastRide
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.shimmer.shimmerBrush
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.core.database.LocationModel
import com.inride.client.core.fcm.GCMIntentService
import com.inride.client.data.remote.response.reasonModel.Iteam
import com.inride.client.data.remote.response.reasonModel.MoreReason
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.hyper.activity.BaseActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlin.jvm.java

@AndroidEntryPoint
class RatingScreenActivity : BaseActivity() {

    private val logger = AppLogger.create<RatingScreenActivity>()
    private val viewModel: RatingViewModel by viewModels()

    private var lastRide: LastRide? = null
    private var engagementId = ""
    private var driverID = ""
    private var driverName by mutableStateOf("")
    private var driverImage by mutableStateOf("")
    private var fare by mutableStateOf(0.0)
    private var amountToPay by mutableStateOf<Int?>(0)
    private var currency by mutableStateOf("")
    private var paymentPreference by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        parseLastRideData()
        GCMIntentService.clearNotifications(this)
        fetchReasons()

        setContent {
            InRideTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    RatingScreenContent()
                }
            }
        }
    }

    // Navigation is handled immediately in submitRating() — no observer needed.

    private fun parseLastRideData() {
        val lastRideJson = Preferences.get(this, Preferences.LAST_RIDE_DATA)
        if (!lastRideJson.isNullOrEmpty()) {
            try {
                val gson = GsonBuilder().create()
                lastRide = gson.fromJson(lastRideJson, object : TypeToken<LastRide>() {}.type)

                lastRide?.let { ride ->
                    engagementId = ride.engagementId?.toString() ?: ""
                    driverID = ride.driverInfo?.id?.toString() ?: ""
                    driverName = ride.driverInfo?.name ?: ride.driverName ?: ""
                    driverImage = ride.driverInfo?.userImage ?:  ""
                    fare = ride.fare ?: 0.0
                    amountToPay = ride.toPay
                    currency = ride.currency ?: ""
                    paymentPreference = ride.paymentPreference ?: 0
                }
            } catch (e: Exception) {
                logger.e("Failed to parse LastRide", e)
            }
        }
    }

    private fun fetchReasons() {
        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        val locale = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: ""
        viewModel.fetchRideReasons(accessToken, locale)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun RatingScreenContent() {
        val moreReasons by viewModel.moreReasons.observeAsState(emptyList())
        val reasonsState by viewModel.reasonsState.observeAsState()
        var selectedRating by remember { mutableIntStateOf(3) }

        // Bottom sheet state — which reason category is currently open
        var bottomSheetReason by remember { mutableStateOf<MoreReason?>(null) }
        // Force recomposition counter when sub-items toggled
        var refreshKey by remember { mutableIntStateOf(0) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // ── Driver image ────────────────────────────────────
            AsyncImage(
                model = driverImage.ifEmpty { null },
                contentDescription = "Driver",
                placeholder = painterResource(R.drawable.ic_profile),
                error = painterResource(R.drawable.ic_profile),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ── Title (Combined localized question) ──────────────
            PoppinsText(
                text = stringResource(R.string.how_was_your_experience, driverName),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── Star rating ─────────────────────────────────────
            StarRatingBar(
                rating = selectedRating,
                onRatingChanged = { rating ->
                    selectedRating = rating
                    viewModel.setRating(rating)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── Fare section ────────────────────────────────────
            FareSection()

            Spacer(modifier = Modifier.height(20.dp))

            // ── Done button (centered, not full width) ──────────
            PoppinsButton(
                text = stringResource(R.string.done),
                onClick = {
                    if (selectedRating == 0) {
                        Toast.makeText(
                            this@RatingScreenActivity,
                            getString(R.string.we_take_your_feedback_seriously),
                            Toast.LENGTH_SHORT
                        ).show()
                        return@PoppinsButton
                    }
                    submitRating(selectedRating)
                },
                isEnabled = selectedRating > 0,
                modifier = Modifier
                    .padding(horizontal = 60.dp),
                backgroundColor = InRideColors.DarkBlue,
                textColor = InRideColors.White,
                height = 48.dp,
                cornerRadius = 24.dp,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            // ── Feedback section (always shown when reasons loaded, not just rating 1-4) ──
            if (moreReasons.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))

                // Gray divider bar (thick like screenshot)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(Color(0xFFF4F4F6))
                )

                Spacer(modifier = Modifier.height(20.dp))

                // "What can be improved?" heading
                PoppinsText(
                    text = stringResource(R.string.whatwecanimprove),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // "Select one or more issues" subtitle
                PoppinsText(
                    text = stringResource(R.string.select_one_issue),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF8E8E93),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // ── Category rows ────────────────────────────────
                // Use refreshKey to trigger recomposition when sub-items change
                @Suppress("UNUSED_EXPRESSION")
                refreshKey

                moreReasons.forEach { reason ->
                    ReasonCategoryRow(
                        reason = reason,
                        onClick = { bottomSheetReason = reason }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            } else if (reasonsState is BaseResult.Loading) {
                // Show Shimmer loading while fetch is in progress
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(Color(0xFFF4F4F6))
                )
                Spacer(modifier = Modifier.height(20.dp))
                
                // Skeleton rows
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .height(24.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmerBrush())
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // ── Bottom sheet for sub-items ──────────────────────────
        bottomSheetReason?.let { reason ->
            IssueDetailBottomSheet(
                reason = reason,
                onDismiss = {
                    bottomSheetReason = null
                    refreshKey++ // force recomposition to update badge counts
                }
            )
        }
    }

    // ── Star Rating ─────────────────────────────────────────────
    @Composable
    private fun StarRatingBar(rating: Int, onRatingChanged: (Int) -> Unit) {
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            for (i in 1..5) {
                Icon(
                    painter = painterResource(
                        if (i <= rating) R.drawable.star_ic else R.drawable.empty_star_ic
                    ),
                    contentDescription = "Star $i",
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onRatingChanged(i) }
                        .padding(4.dp)
                )
            }
        }
    }

    // ── Fare Section ────────────────────────────────────────────
    @Composable
    private fun FareSection() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp)
        ) {
            // Total ride fare row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(
                    text = stringResource(R.string.total_ride_fare),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Black
                )
                PoppinsText(
                    text = formatCurrencyAmount(this@RatingScreenActivity, String.format("%.1f", fare), currency),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Black
                )
            }

            // Divider
            Divider(color = Color(0xFFE8E8EA), thickness = 1.dp)

            // Cash/Wallet payment row
            val paymentLabel = if (paymentPreference == 1) {
                stringResource(R.string.cash_payment)
            } else {
                stringResource(R.string.wallet_payment)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(
                    text = paymentLabel,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Black
                )
                PoppinsText(
                    text = formatCurrencyAmount(this@RatingScreenActivity, String.format("%.1f", fare), currency),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Black
                )
            }

            // Amount to be paid (only if different)
            if (paymentPreference != 1 && amountToPay?.toDouble() != fare && amountToPay?.toDouble() != 0.0) {
                Divider(color = Color(0xFFE8E8EA), thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PoppinsText(
                        text = stringResource(R.string.amount_to_be_paid),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.Black
                    )
                    PoppinsText(
                        text = formatCurrencyAmount(this@RatingScreenActivity, String.format("%.1f", amountToPay?.toDouble() ?: 0.0), currency),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.Black
                    )
                }
            }
        }
    }

    // ── Reason Category Row (with chevron + badge) ──────────────
    @Composable
    private fun ReasonCategoryRow(
        reason: MoreReason,
        onClick: () -> Unit
    ) {
        val selectedCount = reason.iteam?.count { it.isChecked } ?: 0

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Reason text
            PoppinsText(
                text = reason.reasonText ?: "",
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = InRideColors.Black,
                modifier = Modifier.weight(1f)
            )

            // Selected count badge
            if (selectedCount > 0) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(InRideColors.DarkBlue.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    PoppinsText(
                        text = selectedCount.toString(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            // Chevron arrow (auto-mirrored icon)
            Icon(
                painter = painterResource(R.drawable.baseline_keyboard_arrow_right_24),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = Color(0xFFC7C7CC)
            )
        }
    }

    // ── Bottom Sheet for Issue Detail ────────────────────────────
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun IssueDetailBottomSheet(
        reason: MoreReason,
        onDismiss: () -> Unit
    ) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val items = reason.iteam ?: return

        // Local toggle tracking for recomposition
        var toggleKey by remember { mutableIntStateOf(0) }

        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title
                PoppinsText(
                    text = reason.reasonText ?: "",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRideColors.DarkBlue,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Force recomposition on toggle
                @Suppress("UNUSED_EXPRESSION")
                toggleKey

                // Sub-item rows with circle toggle
                items.forEachIndexed { index, item ->
                    SubItemRow(
                        item = item,
                        onToggle = {
                            item.isChecked = !item.isChecked
                            toggleKey++
                        }
                    )
                    if (index < items.size - 1) {
                        Divider(
                            color = Color(0xFFF0F0F0),
                            thickness = 1.dp,
                            modifier = Modifier.padding(start = 0.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Done button
                val hasSelection = items.any { it.isChecked }
                PoppinsButton(
                    text = stringResource(R.string.done),
                    onClick = onDismiss,
                    modifier = Modifier.padding(horizontal = 40.dp),
                    backgroundColor = if (hasSelection) InRideColors.DarkBlue else Color(0xFFCCCCCC),
                    textColor = if (hasSelection) InRideColors.White else InRideColors.Black,
                    height = 48.dp,
                    cornerRadius = 24.dp,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    isEnabled = true
                )
            }
        }
    }

    // ── Sub-item row with circle radio button ───────────────────
    @Composable
    private fun SubItemRow(
        item: Iteam,
        onToggle: () -> Unit
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle() }
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = item.reasonText ?: "",
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = InRideColors.Black,
                modifier = Modifier.weight(1f)
            )

            // Circle toggle indicator
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .then(
                        if (item.isChecked) {
                            Modifier.background(InRideColors.DarkBlue)
                        } else {
                            Modifier
                                .background(Color.White)
                                .then(
                                    Modifier.clip(CircleShape)
                                )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (item.isChecked) {
                    // Inner white dot for selected state
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                } else {
                    // Empty circle border
                    Surface(
                        modifier = Modifier.size(24.dp),
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(2.dp, InRideColors.DarkBlue.copy(alpha = 0.5f))
                    ) {}
                }
            }
        }
    }

    // ── Business logic ──────────────────────────────────────────

    /**
     * Called when the user taps "Done".
     *
     * Navigation happens immediately — the user is sent to [HomeActivity] right
     * away without waiting for the network. Both [rate_the_driver] and the
     * polyline update are fired as fire-and-forget calls on GlobalScope so they
     * complete in the background even after this Activity is destroyed.
     */
    private fun submitRating(givenRating: Int) {
        if (!MyApplication.getInstance().isOnline()) {
            Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            return
        }

        val (feedbackReasons, feedbackReasonIds) = viewModel.getSelectedFeedback()

        val params = HashMap<String, String>()
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["given_rating"] = givenRating.toString()
        params["engagement_id"] = engagementId
        params["driver_id"] = driverID

        if (givenRating == 5) {
            params["feedback"] = ""
            params["feedback_reasons"] = ""
            params["feedback_reason_ids"] = ""
        } else {
            params["feedback"] = ""
            params["feedback_reasons"] = feedbackReasons
            params["feedback_reason_ids"] = feedbackReasonIds
        }

        HomeUtil().putDefaultParams(params)

        // ── Fire APIs in background — must happen before finish() ──────────
        viewModel.submitRatingFireAndForget(params)
        firePolyLineUpdateAsync()

        // ── Clear selected reasons from memory ──────────
        viewModel.clearSelectedFeedback()

        // ── Clear ride state and navigate immediately ───────────────────────
        Preferences.save(this, Preferences.LAST_RIDE_DATA, "")
        Preferences.save(this, Preferences.KEY_DESTINATION_LAT, "")
        Preferences.save(this, Preferences.KEY_DESTINATION_LONG, "")
        Preferences.save(this, Preferences.KEY_DESTINATION_NAME, "")
        Preferences.save(this, Preferences.KEY_DESTINATION_NAME_SHORT, "")
        GCMIntentService.clearNotifications(this)

        // Increment ride_count in every chasing_promotion tier so the banner
        // shows the updated counter (e.g. 5/9 → 6/9) when HomeActivity opens.
        incrementChasingRideCount()

        // Call the login_using_access_token API in background
        com.inride.client.presentation.home.helper.ApiHelper.refreshLoginDataInBackground(this, "RATING_DONE")

        val intent = Intent(this, HomeActivity::class.java).apply {
            putExtra("isFromRatingScreen", true)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(intent)
        finish()
    }

    /**
     * Increments [ChasingPromotion.rideCount] by 1 in every tier stored in
     * [Preferences.KEY_CHASING_PROMOTION] and writes the updated list back to prefs.
     *
     * ride_count is the user's total completed-ride counter — it's the same value
     * across all tiers and is the numerator shown in the ride-status counter
     * (e.g. "5/9" → "6/9" after this ride).
     *
     * Called synchronously inside [submitRating] before navigating to [HomeActivity]
     * so the banner already shows the fresh count when it recomposes.
     */
    private fun incrementChasingRideCount() {
        try {
            val json = Preferences.get(this, Preferences.KEY_CHASING_PROMOTION)
            if (json.isNullOrBlank()) return

            val gson = GsonBuilder().create()
            val type = object : TypeToken<List<ChasingPromotion>>() {}.type
            val tiers: List<ChasingPromotion> = gson.fromJson(json, type) ?: return
            if (tiers.isEmpty()) return

            val updated = tiers.map { it.copy(rideCount = it.rideCount + 1) }
            Preferences.save(this, Preferences.KEY_CHASING_PROMOTION, gson.toJson(updated))

            android.util.Log.d(
                "CHASING_PROMO",
                "incrementChasingRideCount: rideCount ${tiers.first().rideCount} → ${tiers.first().rideCount + 1}"
            )
        } catch (e: Exception) {
            logger.e("incrementChasingRideCount failed", e)
        }
    }

    /**
     * Builds the polyline params from the local location DB and hands them to
     * [RatingViewModel.updatePolyLineFireAndForget] so the upload completes
     * even after this Activity finishes.
     */
    private fun firePolyLineUpdateAsync() {
        try {
            val locationModel = LocationModel(this)
            if (locationModel.latLngArray.size > 0) {
                val encodedPath = PolyUtil.encode(locationModel.latLngArray)
                logger.d("Encoded polyline: $encodedPath")

                val params = HashMap<String, String>()
                params["client_id"] = "EEBUOvQq7RRJBxJm"
                params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
                params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                params["engagement_id"] = engagementId
                params["action_type"] = "CLIENT"
                params["encoded_path"] = encodedPath
                params["polygon_type"] = "DROP"

                HomeUtil().putDefaultParams(params)
                viewModel.updatePolyLineFireAndForget(params)
            }
        } catch (e: Exception) {
            logger.e("Polyline update failed", e)
        }
    }

    /** Exposes FragmentManager for legacy adapters (e.g. RatingReasonAdapter). */
    fun mFragmentManager(): FragmentManager = supportFragmentManager

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        val startMain = Intent(Intent.ACTION_MAIN)
        startMain.addCategory(Intent.CATEGORY_HOME)
        startMain.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(startMain)
        finishAffinity()
    }
}
