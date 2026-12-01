package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Primary Clinical Precision Teal
val ClinicalTeal = Color(0xFF0B6E75)
val ClinicalTealLight = Color(0xFF22D3EE)
val ClinicalTealContainer = Color(0xFFC7F2F4)
val OnClinicalTealContainer = Color(0xFF043338)
val DarkClinicalTealContainer = Color(0xFF0D4A54)
val OnDarkClinicalTealContainer = Color(0xFFA5F3FC)

// Secondary Laboratory Slate Navy
val LabNavy = Color(0xFF1E3A5F)
val LabNavyLight = Color(0xFF7DD3FC)
val LabNavyContainer = Color(0xFFDBEAFE)
val OnLabNavyContainer = Color(0xFF0F2544)
val DarkLabNavyContainer = Color(0xFF1E3A5F)
val OnDarkLabNavyContainer = Color(0xFFE0F2FE)

// Tertiary Bio-Emerald
val BioEmerald = Color(0xFF0F766E)
val BioEmeraldLight = Color(0xFF5EEAD4)
val BioEmeraldContainer = Color(0xFFCCFBF1)
val OnBioEmeraldContainer = Color(0xFF042F2E)

// Surfaces & Neutrals (Clean Lab Bench Light & Telemetry Dark)
val LabLightBackground = Color(0xFFF4F7F9)
val LabLightSurface = Color(0xFFFFFFFF)
val LabLightSurfaceVariant = Color(0xFFE7EEF3)
val LabLightOnSurface = Color(0xFF0F172A)
val LabLightOnSurfaceVariant = Color(0xFF475569)
val LabLightOutline = Color(0xFFCBD5E1)

val LabDarkBackground = Color(0xFF08141E)
val LabDarkSurface = Color(0xFF0F2130)
val LabDarkSurfaceVariant = Color(0xFF183145)
val LabDarkOnSurface = Color(0xFFF1F5F9)
val LabDarkOnSurfaceVariant = Color(0xFF94A3B8)
val LabDarkOutline = Color(0xFF2B465C)

// Semantic GLP Status & Toxicology Dose Group Palette
object LabSemanticColors {
    val VerifiedGreen = Color(0xFF059669)
    val VerifiedGreenBg = Color(0xFFD1FAE5)
    val InLifeCyan = Color(0xFF0891B2)
    val InLifeCyanBg = Color(0xFFCFFAFE)
    val WarningAmber = Color(0xFFD97706)
    val WarningAmberBg = Color(0xFFFEF3C7)
    val AlertRed = Color(0xFFDC2626)
    val AlertRedBg = Color(0xFFFEE2E2)
    val LockedSlate = Color(0xFF475569)
    val LockedSlateBg = Color(0xFFE2E8F0)
    val HeroDeepBg = Color(0xFF092E41)

    // Dose Cohort Color Progression (Vehicle -> High Dose)
    val DoseGroupColors = listOf(
        Color(0xFF64748B), // G1 Vehicle
        Color(0xFF0891B2), // G2 Low
        Color(0xFFD97706), // G3 Mid
        Color(0xFFDC2626), // G4 High
        Color(0xFF7C3AED), // G5 Recovery / Extra
    )
}
