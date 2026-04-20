package com.inride.client.presentation.auth.account.changelanguage.ui

import com.inride.client.core.util.AppLogger
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.components.InRideRadioButton
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable

/**
 * UI state for the Change Language screen.
 */

private val logger = AppLogger.create<ChangeLanguageScreenLogger>()
private class ChangeLanguageScreenLogger
data class ChangeLanguageUiState(
    val languages: List<LanguageItem> = emptyList(),
    val selectedLocale: String = "",
    val isLoading: Boolean = false
)

data class LanguageItem(
    val locale: String,
    val name: String
)

@Composable
fun ChangeLanguageScreen(
    uiState: ChangeLanguageUiState,
    onBackClick: () -> Unit,
    onLanguageSelected: (String) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {

        Column(modifier = Modifier.fillMaxSize()) {

            // ── Toolbar ──────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Color.White)
                    .noRippleClickable { onBackClick() }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back_black_new),
                        contentDescription = stringResource(R.string.back),
                        tint = InRideColors.Black,
                        modifier = Modifier.size(24.dp)
                    )
                }
                PoppinsText(
                    text = stringResource(R.string.change_language),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            // ── Language List ─────────────────────────────────────
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 20.dp)
            ) {
                itemsIndexed(uiState.languages) { _, language ->
                    LanguageRow(
                        language = language,
                        isSelected = language.locale == uiState.selectedLocale,
                        onClick = { onLanguageSelected(language.locale) }
                    )
                }
            }
        }

        // ── Loading overlay ──────────────────────────────────────
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(50.dp),
                    color = InRideColors.DarkBlue
                )
            }
        }
    }
}

@Composable
private fun LanguageRow(
    language: LanguageItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    logger.d("isSelected=== $isSelected")

    val greyView = Color(0xFFE0E0E0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(75.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Flag icon
            Image(
                painter = painterResource(
                    id = if (language.locale == "en") R.drawable.flag_english
                    else R.drawable.saudi_arabia
                ),
                contentDescription = language.name,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(15.dp))

            // Language name
            PoppinsText(
                text = language.name,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )

            // Radio button (selected / unselected)
            InRideRadioButton(
                isSelected = isSelected,
                size = 20.dp
            )
        }

        // Bottom divider
        Divider(
            color = greyView,
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
    }
}
