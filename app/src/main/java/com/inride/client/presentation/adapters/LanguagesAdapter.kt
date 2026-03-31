package com.inride.client.presentation.adapters

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.inride.client.presentation.auth.account.changelanguage.ChangeLanguageActivityNew
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.data.remote.response.changelangugage.LocaleSet
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Compose-based adapter for displaying available languages.
 * Shows flag, language name, and selection tick mark.
 * Handles language change when selected.
 */
class LanguagesAdapter(
    private val context: Context,
    locales: ArrayList<LocaleSet>
) {
    private val locales: MutableState<ArrayList<LocaleSet>> = mutableStateOf(locales)

    @Composable
    fun ComposeAdapter() {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            itemsIndexed(locales.value) { _, locale ->
                LanguageItem(locale = locale)
            }
        }
    }

    @Composable
    private fun LanguageItem(locale: LocaleSet) {
        val isSelected = Preferences.get(context, Preferences.KEY_LANGUAGE) == locale.locale
        val flagRes = if (locale.locale == "en") R.drawable.flag_english else R.drawable.saudi_arabia

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
                .clickable {
                    (context as? ChangeLanguageActivityNew)?.callChangeLanguage(locale.locale)
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = flagRes),
                contentDescription = locale.name,
                modifier = Modifier
                    .size(32.dp)
                    .padding(end = 12.dp),
                tint = Color.Unspecified
            )

            PoppinsText(
                text = locale.name,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                color = InRideColors.Black,
                fontSize = 14.sp
            )

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    modifier = Modifier.size(24.dp),
                    tint = InRideColors.DarkBlue
                )
            }
        }
    }
}
