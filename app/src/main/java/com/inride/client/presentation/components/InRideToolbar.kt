package com.inride.client.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import java.util.Locale
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.noRippleClickable


@Composable
fun InRideToolbar(
    title: String,
    onBackClick: () -> Unit,
    showEditButton: Boolean = false,
    onEditProfileClick: (() -> Unit)? = null,
    onTitleClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .noRippleClickable{onBackClick() }
            .background(Color.White)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button
        val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        if (isRtl) {
            android.util.Log.i("RTL_DEBUG", "toolbar_arrow_mirrored")
        }
        val backIcon = R.drawable.ic_back_black_new

        Box(
            modifier = Modifier
                .size(40.dp),
           // .noRippleClickable { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = backIcon),
                contentDescription = "Back",
                modifier = Modifier.size(18.dp)
            )
        }

        // Title — weight(1f) so it takes remaining space and edit stays at end
        PoppinsText(
            text = title,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            color = InRideColors.DarkBlue,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp)
                .noRippleClickable { onTitleClick?.invoke() }
        )

        // Edit button — only show when showEditButton = true
        if (showEditButton) {
            PoppinsText(
                text = stringResource(R.string.edit),
                fontSize = 16.sp,
                color = InRideColors.DarkBlue,
                modifier = Modifier
                    .noRippleClickable { onEditProfileClick?.invoke() }
                    .padding(8.dp)
            )
        }
    }
}
