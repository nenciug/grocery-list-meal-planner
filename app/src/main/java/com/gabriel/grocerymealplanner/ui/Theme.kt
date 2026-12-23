package com.gabriel.grocerymealplanner.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Cream = Color(0xFFFFF7EA)
val CreamCard = Color(0xFFFFFFFF)
val GreenPrimary = Color(0xFF2E7D32)
val GreenSoft = Color(0xFFE3F2E1)
val OrangeAccent = Color(0xFFF57C00)
val OrangeSoft = Color(0xFFFFE8CC)
val InkBrown = Color(0xFF3E2F23)
val MutedBrown = Color(0xFF8A7A68)

private val LightColors = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = GreenSoft,
    onPrimaryContainer = Color(0xFF1B4D1E),
    secondary = OrangeAccent,
    onSecondary = Color.White,
    secondaryContainer = OrangeSoft,
    onSecondaryContainer = Color(0xFF6D3B00),
    background = Cream,
    onBackground = InkBrown,
    surface = CreamCard,
    onSurface = InkBrown,
    surfaceVariant = Color(0xFFF3E9D7),
    onSurfaceVariant = MutedBrown,
    error = Color(0xFFC62828)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF0B2E0D),
    primaryContainer = Color(0xFF1E4620),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFFFFB74D),
    onSecondary = Color(0xFF4A2A00),
    secondaryContainer = Color(0xFF5D3A00),
    onSecondaryContainer = Color(0xFFFFE0B2),
    background = Color(0xFF1B1712),
    onBackground = Color(0xFFF1E7D8),
    surface = Color(0xFF2A231B),
    onSurface = Color(0xFFF1E7D8),
    surfaceVariant = Color(0xFF3A3126),
    onSurfaceVariant = Color(0xFFCBB99F),
    error = Color(0xFFEF9A9A)
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
)

@Composable
fun AppTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
