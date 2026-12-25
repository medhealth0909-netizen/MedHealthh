package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MedHealthLightScheme = lightColorScheme(
    primary = MedicalGreenPrimary,
    onPrimary = PureWhite,
    primaryContainer = MedicalGreenContainer,
    onPrimaryContainer = OnMedicalGreenContainer,
    secondary = MedicalBlueSecondary,
    onSecondary = PureWhite,
    secondaryContainer = MedicalBlueContainer,
    onSecondaryContainer = OnMedicalBlueContainer,
    tertiary = WellnessTealTertiary,
    onTertiary = PureWhite,
    tertiaryContainer = WellnessTealContainer,
    onTertiaryContainer = OnWellnessTealContainer,
    background = ClinicalBackground,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = ClinicalSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = ClinicalBackground,
    surfaceContainer = ColorTokens.surfaceContainer,
    surfaceContainerHigh = ClinicalSurfaceVariant,
    surfaceContainerHighest = ColorTokens.surfaceContainerHighest,
    outline = ClinicalOutline,
    outlineVariant = ClinicalOutlineVariant,
    error = ClinicalError,
    onError = PureWhite,
    errorContainer = ClinicalErrorContainer,
    onErrorContainer = OnClinicalErrorContainer,
)

private object ColorTokens {
    val surfaceContainer = androidx.compose.ui.graphics.Color(0xFFEDF5F3)
    val surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFFDCE8E5)
}

private val MedHealthDarkScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkPrimary,
    onTertiary = DarkOnPrimary,
    tertiaryContainer = DarkPrimaryContainer,
    onTertiaryContainer = DarkOnPrimaryContainer,
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceVariant,
)

val MedHealthShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MedHealthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isHindi: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Keep MedHealth's signature Medical Green, White, and Light Blue brand palette consistent
    val colorScheme = if (darkTheme) MedHealthDarkScheme else MedHealthLightScheme
    // Suppress unused warning on Build.VERSION check while keeping theme brand-faithful
    val _apiLevel = Build.VERSION.SDK_INT
    MaterialTheme(
        colorScheme = colorScheme,
        typography = medHealthTypography(isHindi = isHindi),
        shapes = MedHealthShapes,
        content = content,
    )
}
