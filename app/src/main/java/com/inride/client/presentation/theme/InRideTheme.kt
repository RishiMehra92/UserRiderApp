package com.inride.client.presentation.theme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.inride.client.R

// ─── No-ripple clickable modifier ──────────────────────────────
fun Modifier.noRippleClickable(onClick: () -> Unit): Modifier = composed {
    clickable(
        indication = null,
        interactionSource = remember { MutableInteractionSource() }
    ) { onClick() }
}

// ─── App Colors ─────────────────────────────────────────────────
object InRideColors {
        val DarkBlue = Color(0xFF1E2046)
    val BlueLight = Color(0xFF6F71C3)
    val RippleColor = Color(0xFFD1D2DF)
    val White = Color(0xFFFFFFFF)
    val Black = Color(0xFF2F313E)
    val GreyIcon = Color(0xFF595968)
    val GreyLight = Color(0xFFF2F2F2)
    val GreyLight2 = Color(0xFFCDCED8)
    val GreyLight3 = Color(0xFF818391)
    val GreyLight4 = Color(0xFFA9ABB9)
    val Green = Color(0xFF32BB78)
    val hintColor = Color(0xFFE0E0E0)
    val Red = Color(0xFFC91D2B)
    val RedNew = Color(0xFFE00000)
    val Orange = Color(0xFFF2994A)
//    val Pink = Color(0xFFFD15B3)
    val LightPink = Color(0xFFFDF0F6)
    val GreyText = Color(0xFF595968)
    val GreyButton = Color(0xFFF2F4F6)
    val TextColor = Color(0xFF2F313F)
      val LightPurple = Color(0xFFEDE7F6)

    val Transparent = Color.Transparent
}

// ─── Font Families ──────────────────────────────────────────────
val TajawalFamily = FontFamily(
    Font(R.font.tajawal_light, FontWeight.Light),
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_medium, FontWeight.Medium),
    Font(R.font.tajawal_bold, FontWeight.Bold),
    Font(R.font.tajawal_bold, FontWeight.SemiBold) // Mapping SemiBold to Tajawal Bold
)

val EnglishFontFamily = FontFamily(
    Font(R.font.poppins_light, FontWeight.Light),
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_semibold, FontWeight.SemiBold)
)

val PoppinsFamily: FontFamily
    get() = if (java.util.Locale.getDefault().language == "ar") TajawalFamily else EnglishFontFamily

// ─── Typography ─────────────────────────────────────────────────
val InRideTypography: Typography
    get() = Typography(
    displayLarge = TextStyle(
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    )
)

// ─── Color Scheme ───────────────────────────────────────────────
private val InRideLightColorScheme = lightColorScheme(
    primary = InRideColors.DarkBlue,
    onPrimary = InRideColors.White,
    secondary = InRideColors.BlueLight,
    onSecondary = InRideColors.White,
    background = InRideColors.White,
    onBackground = InRideColors.Black,
    surface = InRideColors.White,
    onSurface = InRideColors.Black,
    error = InRideColors.RedNew,
    onError = InRideColors.White,
    surfaceVariant = InRideColors.GreyLight,
    onSurfaceVariant = InRideColors.GreyIcon
)

// ─── Theme Composable ───────────────────────────────────────────
@Composable
fun InRideTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = InRideLightColorScheme,
        typography = InRideTypography,
        content = content
    )
}
