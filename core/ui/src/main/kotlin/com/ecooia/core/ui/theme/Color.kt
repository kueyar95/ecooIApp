package com.ecooia.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Material3 light
val PrimaryLight = Color(0xFF1A5276)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFD1E4FF)
val OnPrimaryContainerLight = Color(0xFF001D36)
val SecondaryLight = Color(0xFF7B2D8E)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFF2DAFF)
val OnSecondaryContainerLight = Color(0xFF2E004E)
val TertiaryLight = Color(0xFF28A745)
val OnTertiaryLight = Color(0xFFFFFFFF)
val ErrorLight = Color(0xFFDC3545)
val OnErrorLight = Color(0xFFFFFFFF)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceLight = Color(0xFF1C1B1F)
val SurfaceVariantLight = Color(0xFFF0F0F5)
val OnSurfaceVariantLight = Color(0xFF44474F)
val BackgroundLight = Color(0xFFF8F9FA)
val OnBackgroundLight = Color(0xFF1C1B1F)
val OutlineLight = Color(0xFF74777F)

// Material3 dark
val PrimaryDark = Color(0xFF4A9BD9)
val OnPrimaryDark = Color(0xFFFFFFFF)
val PrimaryContainerDark = Color(0xFF1A5276)
val OnPrimaryContainerDark = Color(0xFFD1E4FF)
val SecondaryDark = Color(0xFFB06CC5)
val OnSecondaryDark = Color(0xFFFFFFFF)
val SecondaryContainerDark = Color(0xFF7B2D8E)
val OnSecondaryContainerDark = Color(0xFFF2DAFF)
val TertiaryDark = Color(0xFF5DD97E)
val OnTertiaryDark = Color(0xFF003910)
val ErrorDark = Color(0xFFFF6B7A)
val OnErrorDark = Color(0xFF690005)
val SurfaceDark = Color(0xFF1A1A2E)
val OnSurfaceDark = Color(0xFFE3E2E6)
val SurfaceVariantDark = Color(0xFF252538)
val OnSurfaceVariantDark = Color(0xFFC4C6D0)
val BackgroundDark = Color(0xFF121220)
val OnBackgroundDark = Color(0xFFE3E2E6)
val OutlineDark = Color(0xFF8E9099)

@Immutable
data class EcooiaCustomColors(
    val warning: Color,
    val onWarning: Color,
    val riskLow: Color,
    val riskMedium: Color,
    val riskHigh: Color,
    val riskCritical: Color,
    val aiAccent: Color
)

val LightCustomColors = EcooiaCustomColors(
    warning = Color(0xFFFFC107),
    onWarning = Color(0xFF1C1B1F),
    riskLow = Color(0xFF28A745),
    riskMedium = Color(0xFFFFC107),
    riskHigh = Color(0xFFDC3545),
    riskCritical = Color(0xFF8B0000),
    aiAccent = Color(0xFF7B2D8E)
)

val DarkCustomColors = EcooiaCustomColors(
    warning = Color(0xFFFFD54F),
    onWarning = Color(0xFF1C1B1F),
    riskLow = Color(0xFF5DD97E),
    riskMedium = Color(0xFFFFD54F),
    riskHigh = Color(0xFFFF6B7A),
    riskCritical = Color(0xFFFF4444),
    aiAccent = Color(0xFFB06CC5)
)

val LocalEcooiaColors = staticCompositionLocalOf { LightCustomColors }
