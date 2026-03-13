package com.inride.client.presentation.home.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Compose replacement for the XML destination search bar at the top of find driver screen.
 * Matches the iOS-style design: [← Back] [Destination Text...] [Edit]
 */
@Composable
fun DestinationSearchBar(
    destinationText: String,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp)
            .clip(RoundedCornerShape(0.dp))
            .background(Color.White)
            .padding(horizontal = 5.dp, vertical = 10.dp),
    ) {
        // Back icon - aligned to start
        Image(
            painter = painterResource(R.drawable.ic_back_black_new),
            contentDescription = "Back",
            modifier = Modifier
                .size(20.dp)
                .align(Alignment.CenterStart)
                .clickable { onBackClick() }
        )

        // Destination text - truly centered
        PoppinsText(
            text = destinationText,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = InRideColors.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 48.dp) // prevent overlap with icons
                .clickable { onEditClick() }
        )

        // Edit text - aligned to end
        PoppinsText(
            text = "Edit",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = InRideColors.DarkBlue,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clickable { onEditClick() }
        )
    }
}
