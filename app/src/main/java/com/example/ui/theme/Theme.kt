package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = ClinicalTealLight,
    onPrimary = Color(0xFF04262B),
    primaryContainer = DarkClinicalTealContainer,
    onPrimaryContainer = OnDarkClinicalTealContainer,
    secondary = LabNavyLight,
    onSecondary = Color(0xFF062038),
    secondaryContainer = DarkLabNavyContainer,
    onSecondaryContainer = OnDarkLabNavyContainer,
    tertiary = BioEmeraldLight,
    onTertiary = Color(0xFF042F2E),
    background = LabDarkBackground,
    onBackground = LabDarkOnSurface,
    surface = LabDarkSurface,
    onSurface = LabDarkOnSurface,
    surfaceVariant = LabDarkSurfaceVariant,
    onSurfaceVariant = LabDarkOnSurfaceVariant,
    outline = LabDarkOutline,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
)

private val LightColorScheme = lightColorScheme(
    primary = ClinicalTeal,
    onPrimary = Color.White,
    primaryContainer = ClinicalTealContainer,
    onPrimaryContainer = OnClinicalTealContainer,
    secondary = LabNavy,
    onSecondary = Color.White,
    secondaryContainer = LabNavyContainer,
    onSecondaryContainer = OnLabNavyContainer,
    tertiary = BioEmerald,
    onTertiary = Color.White,
    tertiaryContainer = BioEmeraldContainer,
    onTertiaryContainer = OnBioEmeraldContainer,
    background = LabLightBackground,
    onBackground = LabLightOnSurface,
    surface = LabLightSurface,
    onSurface = LabLightOnSurface,
    surfaceVariant = LabLightSurfaceVariant,
    onSurfaceVariant = LabLightOnSurfaceVariant,
    outline = LabLightOutline,
    error = Color(0xFFDC2626),
    onError = Color.White,
)

val LabShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun PreClinLimsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = LabShapes,
        content = content,
    )
}
