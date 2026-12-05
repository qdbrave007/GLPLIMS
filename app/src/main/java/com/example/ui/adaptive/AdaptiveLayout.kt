package com.example.ui.adaptive

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppPreferences
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.ScreenOrientationMode
import com.example.ui.i18n.ViewportPreset
import com.example.ui.theme.LabMonoTextStyle
import kotlin.math.roundToInt

enum class WindowWidthTier {
    COMPACT,
    MEDIUM,
    EXPANDED,
    WIDE_TABLET,
}

enum class NavChromeType {
    BOTTOM_BAR,
    NAV_RAIL,
    IPAD_SIDEBAR,
}

@Immutable
data class AdaptiveLayoutSpec(
    val widthTier: WindowWidthTier = WindowWidthTier.COMPACT,
    val screenWidthDp: Dp = 360.dp,
    val screenHeightDp: Dp = 780.dp,
    val navChrome: NavChromeType = NavChromeType.BOTTOM_BAR,
    val viewportPreset: ViewportPreset = ViewportPreset.AUTO,
    val uiScale: Float = 1.0f,
) {
    val isCompact: Boolean get() = widthTier == WindowWidthTier.COMPACT
    val isMediumOrWider: Boolean get() = widthTier != WindowWidthTier.COMPACT
    val isTwoPane: Boolean get() = widthTier == WindowWidthTier.EXPANDED || widthTier == WindowWidthTier.WIDE_TABLET
    val isWideTablet: Boolean get() = widthTier == WindowWidthTier.WIDE_TABLET
    val isLandscape: Boolean get() = screenWidthDp > screenHeightDp
    val canShowSideBySideAuth: Boolean
        get() = screenWidthDp >= 720.dp && (isLandscape || screenWidthDp >= screenHeightDp * 0.72f)

    val kpiColumns: Int
        get() = when (widthTier) {
            WindowWidthTier.COMPACT, WindowWidthTier.MEDIUM -> 2
            WindowWidthTier.EXPANDED, WindowWidthTier.WIDE_TABLET -> 4
        }

    val quickActionColumns: Int
        get() = when (widthTier) {
            WindowWidthTier.COMPACT -> 2
            WindowWidthTier.MEDIUM -> 3
            WindowWidthTier.EXPANDED, WindowWidthTier.WIDE_TABLET -> 4
        }

    val studyGridColumns: Int
        get() = when (widthTier) {
            WindowWidthTier.COMPACT -> 1
            WindowWidthTier.MEDIUM, WindowWidthTier.EXPANDED -> 2
            WindowWidthTier.WIDE_TABLET -> 3
        }

    val horizontalPadding: Dp
        get() = when (widthTier) {
            WindowWidthTier.COMPACT -> 16.dp
            WindowWidthTier.MEDIUM -> 20.dp
            WindowWidthTier.EXPANDED, WindowWidthTier.WIDE_TABLET -> 24.dp
        }
}

fun computeAdaptiveLayoutSpec(
    widthDp: Dp,
    heightDp: Dp,
    viewportPreset: ViewportPreset = ViewportPreset.AUTO,
    uiScale: Float = 1.0f,
): AdaptiveLayoutSpec {
    val effectiveLayoutWidth = when (viewportPreset) {
        ViewportPreset.AUTO -> widthDp
        ViewportPreset.PHONE_COMPACT, ViewportPreset.PHONE_LARGE -> {
            val presetW = (viewportPreset.targetWidthDp ?: 400).dp
            minOf(widthDp, presetW)
        }
        ViewportPreset.IPAD_PORTRAIT -> maxOf(widthDp, 768.dp).coerceAtMost(1024.dp)
        ViewportPreset.IPAD_PRO_LANDSCAPE, ViewportPreset.DESKTOP_WIDE -> maxOf(widthDp, 1100.dp)
    }
    val tier = when {
        effectiveLayoutWidth >= 1100.dp && widthDp >= 720.dp -> WindowWidthTier.WIDE_TABLET
        effectiveLayoutWidth >= 840.dp && widthDp >= 720.dp -> WindowWidthTier.EXPANDED
        effectiveLayoutWidth >= 600.dp -> WindowWidthTier.MEDIUM
        else -> WindowWidthTier.COMPACT
    }
    val chrome = when (tier) {
        WindowWidthTier.COMPACT -> NavChromeType.BOTTOM_BAR
        WindowWidthTier.MEDIUM, WindowWidthTier.EXPANDED -> NavChromeType.NAV_RAIL
        WindowWidthTier.WIDE_TABLET -> NavChromeType.IPAD_SIDEBAR
    }
    return AdaptiveLayoutSpec(
        widthTier = tier,
        screenWidthDp = widthDp,
        screenHeightDp = heightDp,
        navChrome = chrome,
        viewportPreset = viewportPreset,
        uiScale = uiScale,
    )
}

val LocalAdaptiveSpec = compositionLocalOf { AdaptiveLayoutSpec() }

@Composable
fun ProvideAdaptiveViewport(
    viewportPreset: ViewportPreset,
    uiScale: Float,
    content: @Composable () -> Unit,
) {
    val baseDensity = LocalDensity.current
    val clampedScale = uiScale.coerceIn(AppPreferences.MIN_UI_SCALE, AppPreferences.MAX_UI_SCALE)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val hostWidthDp = maxWidth

        // Always render edge-to-edge full screen (never float a boxed frame inside empty margins).
        // Preset controls logical target density cleanly, while fontScale stays locked 1:1 with dp
        // so typography scales proportionally without double-shrinking.
        val presetDensityScale = when (viewportPreset) {
            ViewportPreset.AUTO -> 1.0f
            ViewportPreset.PHONE_COMPACT -> {
                val targetW = (viewportPreset.targetWidthDp ?: 360).toFloat()
                if (hostWidthDp.value > 0f) (hostWidthDp.value / targetW).coerceIn(0.85f, 1.35f) else 1.0f
            }
            ViewportPreset.PHONE_LARGE -> {
                val targetW = (viewportPreset.targetWidthDp ?: 430).toFloat()
                if (hostWidthDp.value > 0f) (hostWidthDp.value / targetW).coerceIn(0.78f, 1.15f) else 1.0f
            }
            ViewportPreset.IPAD_PORTRAIT -> {
                val targetW = (viewportPreset.targetWidthDp ?: 768).toFloat()
                if (hostWidthDp.value > 0f) (hostWidthDp.value / targetW).coerceIn(0.55f, 1.05f) else 1.0f
            }
            ViewportPreset.IPAD_PRO_LANDSCAPE, ViewportPreset.DESKTOP_WIDE -> {
                val targetW = (viewportPreset.targetWidthDp ?: 1194).toFloat()
                if (hostWidthDp.value > 0f) (hostWidthDp.value / targetW).coerceIn(0.52f, 1.0f) else 1.0f
            }
        }

        val effectiveDensityScale = (presetDensityScale * clampedScale).coerceIn(0.45f, 1.65f)
        val effectiveDensity = remember(baseDensity, effectiveDensityScale) {
            Density(
                density = baseDensity.density * effectiveDensityScale,
                fontScale = baseDensity.fontScale,
            )
        }

        CompositionLocalProvider(LocalDensity provides effectiveDensity) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val spec = remember(maxWidth, maxHeight, viewportPreset, clampedScale) {
                    computeAdaptiveLayoutSpec(
                        widthDp = maxWidth,
                        heightDp = maxHeight,
                        viewportPreset = viewportPreset,
                        uiScale = clampedScale,
                    )
                }
                CompositionLocalProvider(LocalAdaptiveSpec provides spec) {
                    content()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DisplayScaleSpecControl(
    viewportPreset: ViewportPreset,
    onViewportPresetChange: (ViewportPreset) -> Unit,
    uiScale: Float,
    onUiScaleChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    orientationMode: ScreenOrientationMode = ScreenOrientationMode.AUTO,
    onOrientationModeChange: ((ScreenOrientationMode) -> Unit)? = null,
) {
    val strings = LocalStrings.current
    val spec = LocalAdaptiveSpec.current
    val scalePct = (uiScale * 100f).roundToInt()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.AspectRatio,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = strings.displaySpecTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = "${spec.screenWidthDp.value.roundToInt()}×${spec.screenHeightDp.value.roundToInt()}dp · $scalePct% · ${strings.layoutTierLabel(spec.widthTier)}",
                    style = LabMonoTextStyle,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .testTag("display_spec_readout"),
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ViewportPreset.entries.forEach { preset ->
                val icon = when (preset) {
                    ViewportPreset.AUTO -> Icons.Filled.AspectRatio
                    ViewportPreset.PHONE_COMPACT, ViewportPreset.PHONE_LARGE -> Icons.Filled.PhoneAndroid
                    ViewportPreset.IPAD_PORTRAIT, ViewportPreset.IPAD_PRO_LANDSCAPE -> Icons.Filled.TabletMac
                    ViewportPreset.DESKTOP_WIDE -> Icons.Filled.DesktopWindows
                }
                FilterChip(
                    selected = viewportPreset == preset,
                    onClick = { onViewportPresetChange(preset) },
                    leadingIcon = {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp))
                    },
                    label = {
                        Text(
                            text = strings.viewportPresetLabel(preset),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    modifier = Modifier.testTag("viewport_preset_${preset.code}"),
                )
            }
        }

        if (onOrientationModeChange != null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.orientationLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ScreenOrientationMode.entries.forEach { mode ->
                        val (label, icon) = when (mode) {
                            ScreenOrientationMode.AUTO -> strings.orientationAuto to Icons.Filled.ScreenRotation
                            ScreenOrientationMode.PORTRAIT -> strings.orientationPortrait to Icons.Filled.StayCurrentPortrait
                            ScreenOrientationMode.LANDSCAPE -> strings.orientationLandscape to Icons.Filled.StayCurrentLandscape
                        }
                        FilterChip(
                            selected = orientationMode == mode,
                            onClick = { onOrientationModeChange(mode) },
                            leadingIcon = {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp))
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            },
                            modifier = Modifier.testTag("orientation_mode_${mode.code}"),
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ZoomIn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${strings.uiScaleLabel}: $scalePct%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (uiScale != 1.0f || viewportPreset != ViewportPreset.AUTO || orientationMode != ScreenOrientationMode.AUTO) {
                    TextButton(
                        onClick = {
                            onViewportPresetChange(ViewportPreset.AUTO)
                            onUiScaleChange(1.0f)
                            onOrientationModeChange?.invoke(ScreenOrientationMode.AUTO)
                        },
                        modifier = Modifier.testTag("ui_scale_reset_button"),
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = strings.displayResetBtn,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Slider(
                value = uiScale.coerceIn(AppPreferences.MIN_UI_SCALE, AppPreferences.MAX_UI_SCALE),
                onValueChange = { raw ->
                    val snapped = (raw * 20f).roundToInt() / 20f
                    onUiScaleChange(snapped.coerceIn(AppPreferences.MIN_UI_SCALE, AppPreferences.MAX_UI_SCALE))
                },
                valueRange = AppPreferences.MIN_UI_SCALE..AppPreferences.MAX_UI_SCALE,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ui_scale_slider"),
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf(0.8f, 0.9f, 1.0f, 1.15f, 1.3f).forEach { step ->
                    val stepPct = (step * 100f).roundToInt()
                    FilterChip(
                        selected = kotlin.math.abs(uiScale - step) < 0.03f,
                        onClick = { onUiScaleChange(step) },
                        label = {
                            Text(
                                text = "$stepPct%",
                                style = LabMonoTextStyle,
                                maxLines = 1,
                                softWrap = false,
                            )
                        },
                        modifier = Modifier.testTag("ui_scale_step_$stepPct"),
                    )
                }
            }
        }
    }
}

@Composable
fun DisplayScaleDialog(
    viewportPreset: ViewportPreset,
    onViewportPresetChange: (ViewportPreset) -> Unit,
    uiScale: Float,
    onUiScaleChange: (Float) -> Unit,
    onDismiss: () -> Unit,
    orientationMode: ScreenOrientationMode = ScreenOrientationMode.AUTO,
    onOrientationModeChange: ((ScreenOrientationMode) -> Unit)? = null,
) {
    val strings = LocalStrings.current
    val spec = LocalAdaptiveSpec.current
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("display_scale_dialog"),
        icon = {
            Icon(
                imageVector = Icons.Filled.TabletMac,
                contentDescription = strings.displaySpecTitle,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Column {
                Text(strings.displaySpecTitle, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${strings.layoutTierLabel(spec.widthTier)} · ${spec.kpiColumns} Cols KPI",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                DisplayScaleSpecControl(
                    viewportPreset = viewportPreset,
                    onViewportPresetChange = onViewportPresetChange,
                    uiScale = uiScale,
                    onUiScaleChange = onUiScaleChange,
                    orientationMode = orientationMode,
                    onOrientationModeChange = onOrientationModeChange,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_display_scale_dialog"),
            ) {
                Text(strings.confirm)
            }
        },
    )
}
