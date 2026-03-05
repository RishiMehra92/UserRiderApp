package com.inride.client.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.inride.client.R

/**
 * A reusable custom radio button using app drawable assets.
 *
 * @param isSelected  Whether this radio button is currently selected.
 * @param onClick     Callback when the radio button is tapped. Pass null to disable click.
 * @param modifier    Optional modifier for the image.
 * @param size        Size of the radio button icon. Default 24.dp.
 */
@Composable
fun InRideRadioButton(
    isSelected: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    val icon = if (isSelected) R.drawable.cash_selected else R.drawable.un_cash_selected

    Image(
        painter = painterResource(id = icon),
        contentDescription = if (isSelected) "Selected" else "Not selected",
        modifier = modifier
            .size(size)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onClick() }
                } else {
                    Modifier
                }
            )
    )
}
