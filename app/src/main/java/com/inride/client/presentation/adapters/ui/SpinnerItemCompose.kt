package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

/**
 * Composable for Spinner Dropdown Item
 * Replaces simple_spinner.xml - used as a dropdown item layout for spinners
 * Can be used with LazyColumn for dropdown menus or native Compose DropdownMenu
 */
@Composable
fun SpinnerItem(
    text: String,
    isSelected: Boolean = false,
    onItemClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp)
            .background(
                color = if (isSelected) InRideColors.BlueLight.copy(alpha = 0.1f) else InRideColors.White
            )
            .clickable { onItemClick() }
            .padding(start = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        PoppinsText(
            text = text,
            fontSize = 14.sp,
            color = InRideColors.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Alternative: Compose DropdownMenu Integration
 * Use this pattern to replace spinner dropdowns with Compose DropdownMenu
 *
 * Example usage:
 * ```
 * var expanded by remember { mutableStateOf(false) }
 * var selectedItem by remember { mutableStateOf("Item 1") }
 *
 * Box {
 *     Button(onClick = { expanded = true }) {
 *         Text(selectedItem)
 *     }
 *     DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
 *         items.forEach { item ->
 *             DropdownMenuItem(
 *                 text = { Text(item) },
 *                 onClick = {
 *                     selectedItem = item
 *                     expanded = false
 *                 }
 *             )
 *         }
 *     }
 * }
 * ```
 */
