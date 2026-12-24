package com.eslam.privguard.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * هوية PrivGuard البصرية المقاسة من الأيقونة والصورة الترويجية والغلاف:
 * خلفية كحلي غامق، سماوي/تركوازي مضيء، أخضر أمان، بطاقات داكنة متناسقة.
 * كل أدوار Material محددة صراحة حتى لا تتسرب أي ألوان افتراضية (بنفسجي).
 */
object PrivGuardColors {
    val Bg = Color(0xFF081426)
    val Surface = Color(0xFF0F2340)
    val Card = Color(0xFF122A4A)
    val CardHigh = Color(0xFF18355C)
    val Cyan = Color(0xFF22D3EE)
    val CyanBright = Color(0xFF5EEAD4)
    val Teal = Color(0xFF14B8C4)
    val Green = Color(0xFF2EE6A8)
    val Text = Color(0xFFF2F8FF)
    val Muted = Color(0xFFA9C2D8)
    val Outline = Color(0xFF2A4A6B)
    val Danger = Color(0xFFFF6B6B)
    val Warning = Color(0xFFFFB020)
    val OnCyan = Color(0xFF04222E)
}

private val PrivGuardScheme = darkColorScheme(
    primary = PrivGuardColors.Cyan,
    onPrimary = PrivGuardColors.OnCyan,
    primaryContainer = Color(0xFF0E3A4D),
    onPrimaryContainer = Color(0xFFA5F3FC),
    secondary = PrivGuardColors.Green,
    onSecondary = Color(0xFF04301F),
    secondaryContainer = Color(0xFF0C3B2E),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = PrivGuardColors.Teal,
    onTertiary = PrivGuardColors.OnCyan,
    tertiaryContainer = Color(0xFF0B3542),
    onTertiaryContainer = Color(0xFF99F6E4),
    background = PrivGuardColors.Bg,
    onBackground = PrivGuardColors.Text,
    surface = PrivGuardColors.Surface,
    onSurface = PrivGuardColors.Text,
    surfaceVariant = PrivGuardColors.Card,
    onSurfaceVariant = PrivGuardColors.Muted,
    surfaceTint = PrivGuardColors.Cyan,
    inverseSurface = PrivGuardColors.Text,
    inverseOnSurface = PrivGuardColors.Bg,
    inversePrimary = Color(0xFF0369A1),
    error = PrivGuardColors.Danger,
    onError = Color(0xFF3B0A0A),
    errorContainer = Color(0xFF4A1414),
    onErrorContainer = Color(0xFFFECACA),
    outline = PrivGuardColors.Outline,
    outlineVariant = Color(0xFF1E3A5C),
    scrim = Color(0xFF020A14),
    surfaceBright = PrivGuardColors.CardHigh,
    surfaceDim = PrivGuardColors.Bg,
    surfaceContainerLowest = Color(0xFF050E1C),
    surfaceContainerLow = Color(0xFF0C1E38),
    surfaceContainer = PrivGuardColors.Card,
    surfaceContainerHigh = PrivGuardColors.CardHigh,
    surfaceContainerHighest = Color(0xFF1E4066)
)

@Composable
fun PrivGuardTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = PrivGuardScheme, content = content)
}
