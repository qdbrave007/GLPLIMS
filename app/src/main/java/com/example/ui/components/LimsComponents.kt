package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ESignErrorCode
import com.example.data.model.ESignVerifyResult
import com.example.data.model.InLifeRecord
import com.example.data.model.InLifeRecordType
import com.example.data.model.ObsSeverity
import com.example.data.model.StudyStatus
import com.example.ui.adaptive.DisplayScaleSpecControl
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppThemeMode
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.ScreenOrientationMode
import com.example.ui.i18n.ViewportPreset
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

fun formatTimestamp(ts: Timestamp?): String {
    val date = (ts ?: Timestamp.now()).toDate()
    return SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(date)
}

fun formatExactTimestamp(ts: Timestamp?): String {
    if (ts == null) return ""
    return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(ts.toDate())
}

fun groupColorFor(groupCode: String): Color {
    val idx = when {
        groupCode.startsWith("G1") -> 0
        groupCode.startsWith("G2") -> 1
        groupCode.startsWith("G3") -> 2
        groupCode.startsWith("G4") -> 3
        else -> 4
    }
    return LabSemanticColors.DoseGroupColors[idx % LabSemanticColors.DoseGroupColors.size]
}

@Composable
fun AppearanceSettingsCard(
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
    viewportPreset: ViewportPreset = ViewportPreset.AUTO,
    onViewportPresetChange: ((ViewportPreset) -> Unit)? = null,
    uiScale: Float = 1.0f,
    onUiScaleChange: ((Float) -> Unit)? = null,
    orientationMode: ScreenOrientationMode = ScreenOrientationMode.AUTO,
    onOrientationModeChange: ((ScreenOrientationMode) -> Unit)? = null,
) {
    val strings = LocalStrings.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = strings.appearanceSettingsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.themeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    AppThemeMode.entries.forEachIndexed { idx, mode ->
                        val (label, icon, tag) = when (mode) {
                            AppThemeMode.SYSTEM -> Triple(strings.themeSystem, Icons.Filled.BrightnessAuto, "theme_system")
                            AppThemeMode.LIGHT -> Triple(strings.themeLight, Icons.Filled.LightMode, "theme_light")
                            AppThemeMode.DARK -> Triple(strings.themeDark, Icons.Filled.DarkMode, "theme_dark")
                        }
                        SegmentedButton(
                            selected = themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = AppThemeMode.entries.size),
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier.testTag(tag),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.languageLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SingleChoiceSegmentedButtonRow {
                    AppLanguage.entries.forEachIndexed { idx, lang ->
                        val tag = if (lang == AppLanguage.ZH) "lang_zh" else "lang_en"
                        SegmentedButton(
                            selected = language == lang,
                            onClick = { onLanguageChange(lang) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = AppLanguage.entries.size),
                            label = {
                                Text(
                                    text = lang.nativeLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                )
                            },
                            modifier = Modifier.testTag(tag),
                        )
                    }
                }
            }

            if (onViewportPresetChange != null && onUiScaleChange != null) {
                HorizontalDivider()
                DisplayScaleSpecControl(
                    viewportPreset = viewportPreset,
                    onViewportPresetChange = onViewportPresetChange,
                    uiScale = uiScale,
                    onUiScaleChange = onUiScaleChange,
                    orientationMode = orientationMode,
                    onOrientationModeChange = onOrientationModeChange,
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun StudyStatusBadge(status: StudyStatus, qaSigned: Boolean) {
    val strings = LocalStrings.current
    val (bg, fg, icon) = when (status) {
        StudyStatus.PROTOCOL -> Triple(
            LabSemanticColors.WarningAmberBg,
            LabSemanticColors.WarningAmber,
            null,
        )
        StudyStatus.IN_LIFE -> Triple(
            LabSemanticColors.InLifeCyanBg,
            LabSemanticColors.InLifeCyan,
            null,
        )
        StudyStatus.REPORTING -> Triple(
            LabSemanticColors.VerifiedGreenBg,
            LabSemanticColors.VerifiedGreen,
            null,
        )
        StudyStatus.LOCKED -> Triple(
            LabSemanticColors.LockedSlateBg,
            LabSemanticColors.LockedSlate,
            Icons.Filled.Lock,
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        StatusPill(label = strings.studyStatus(status), containerColor = bg, contentColor = fg, icon = icon)
        if (qaSigned) {
            StatusPill(
                label = strings.signedBadge,
                containerColor = LabSemanticColors.VerifiedGreenBg,
                contentColor = LabSemanticColors.VerifiedGreen,
                icon = Icons.Filled.VerifiedUser,
            )
        }
    }
}

@Composable
fun SeverityBadge(severity: ObsSeverity) {
    val strings = LocalStrings.current
    val (bg, fg) = when (severity) {
        ObsSeverity.NONE -> LabSemanticColors.VerifiedGreenBg to LabSemanticColors.VerifiedGreen
        ObsSeverity.MILD -> LabSemanticColors.InLifeCyanBg to LabSemanticColors.InLifeCyan
        ObsSeverity.MODERATE -> LabSemanticColors.WarningAmberBg to LabSemanticColors.WarningAmber
        ObsSeverity.SEVERE -> LabSemanticColors.AlertRedBg to LabSemanticColors.AlertRed
    }
    StatusPill(label = strings.severity(severity), containerColor = bg, contentColor = fg)
}

@Composable
fun MetricKpiCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = LabMonoTextStyle.fontFamily),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BodyWeightTrendChart(
    records: List<InLifeRecord>,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val weightRecords = remember(records) {
        records.filter { it.parsedType == InLifeRecordType.BODY_WEIGHT && it.bodyWeightG > 0.0 }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = strings.weightChartTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = strings.weightChartSub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            if (weightRecords.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = strings.weightChartEmpty,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                return@Column
            }

            // Compute mean weight per (groupCode, studyDay)
            val grouped = remember(weightRecords) {
                weightRecords
                    .groupBy { it.groupCode }
                    .toSortedMap()
                    .mapValues { (_, list) ->
                        list.groupBy { it.studyDay }
                            .toSortedMap()
                            .map { (day, dayRecords) ->
                                day to (dayRecords.map { it.bodyWeightG }.average())
                            }
                    }
            }
            val allPoints = grouped.values.flatten()
            val minDay = (allPoints.minOfOrNull { it.first } ?: 1L).toFloat()
            val maxDay = (allPoints.maxOfOrNull { it.first } ?: 1L).let { if (it <= minDay) minDay + 1f else it.toFloat() }
            val minWeight = ((allPoints.minOfOrNull { it.second } ?: 150.0) * 0.92).toFloat()
            val maxWeight = ((allPoints.maxOfOrNull { it.second } ?: 250.0) * 1.06).let {
                if (it <= minWeight) minWeight + 20f else it.toFloat()
            }

            val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                val w = size.width
                val h = size.height
                // Draw 4 horizontal gridlines
                for (i in 0..3) {
                    val y = h * (i / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                grouped.forEach { (groupCode, points) ->
                    val color = groupColorFor(groupCode)
                    val path = Path()
                    val coords = points.map { (day, avgW) ->
                        val x = ((day.toFloat() - minDay) / (maxDay - minDay)) * w
                        val y = h - (((avgW.toFloat() - minWeight) / (maxWeight - minWeight)) * h)
                        Offset(x, y)
                    }
                    coords.forEachIndexed { idx, pt ->
                        if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                    }
                    if (coords.size >= 2) {
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                    coords.forEach { pt ->
                        drawCircle(color = color, radius = 4.5.dp.toPx(), center = pt)
                        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Day ${minDay.toInt()} (${minWeight.toInt()}g)",
                    style = LabMonoTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Day ${maxDay.toInt()} (${maxWeight.toInt()}g)",
                    style = LabMonoTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                grouped.keys.forEach { groupCode ->
                    val lastAvg = grouped[groupCode]?.lastOrNull()?.second ?: 0.0
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(groupColorFor(groupCode)),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "$groupCode (${String.format(Locale.US, "%.1f", lastAvg)}g)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ESignDialog(
    targetTitle: String,
    allowLockOption: Boolean = false,
    signerName: String = "",
    signerId: String = "",
    operationSummary: String = "",
    expectedUsernameHint: String = "",
    needsPasswordSetup: Boolean = false,
    requireCredentialConfirmation: Boolean = true,
    requireAttestation: Boolean = true,
    initialReason: String? = null,
    onAuthenticate: (suspend (username: String, password: String, confirmPassword: String) -> ESignVerifyResult)? = null,
    onDismiss: () -> Unit,
    onConfirm: (verifiedUsername: String, meaning: String, reason: String, lockStudy: Boolean) -> Unit,
) {
    val strings = LocalStrings.current
    val coroutineScope = rememberCoroutineScope()
    val meanings = strings.eSignMeanings
    var selectedMeaning by remember(strings.isEnglish) { mutableStateOf(meanings.first()) }
    var reason by remember(strings.isEnglish, initialReason) {
        mutableStateOf(initialReason?.takeIf { it.isNotBlank() } ?: strings.eSignDefaultReason)
    }
    var lockStudy by remember { mutableStateOf(false) }

    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<ESignErrorCode?>(null) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var isVerifying by remember { mutableStateOf(false) }
    var attested by remember { mutableStateOf(false) }
    val previewTimestamp = remember(targetTitle) { formatExactTimestamp(Timestamp.now()) }

    val resolvedName = signerName.ifBlank { strings.defaultResearcher }
    val resolvedId = signerId.ifBlank { "GLP-OP" }
    val resolvedHint = expectedUsernameHint.ifBlank {
        signerId.takeIf { it == "demo_local_user" }?.let { "demo" } ?: signerName.ifBlank { "demo" }
    }

    val isUsernameFilled = !requireCredentialConfirmation || usernameInput.trim().isNotEmpty()
    val isPasswordFilled = !requireCredentialConfirmation || passwordInput.isNotEmpty()
    val isConfirmFilled = !requireCredentialConfirmation || !needsPasswordSetup || confirmPasswordInput.isNotEmpty()
    val isAttestedValid = !requireAttestation || attested
    val canClickConfirm = reason.isNotBlank() &&
        isUsernameFilled &&
        isPasswordFilled &&
        isConfirmFilled &&
        isAttestedValid &&
        !isVerifying

    val authErrorText = when (authError) {
        ESignErrorCode.EMPTY_USERNAME -> strings.eSignErrEmptyUsername
        ESignErrorCode.USERNAME_MISMATCH -> strings.eSignErrUsernameMismatch
        ESignErrorCode.EMPTY_PASSWORD -> strings.eSignErrEmptyPassword
        ESignErrorCode.PASSWORD_TOO_SHORT -> strings.eSignErrPasswordTooShort
        ESignErrorCode.CONFIRM_PASSWORD_MISMATCH -> strings.eSignErrConfirmMismatch
        ESignErrorCode.WRONG_PASSWORD -> strings.eSignErrWrongPassword
        ESignErrorCode.CREDENTIAL_NOT_ENROLLED -> strings.eSignErrEnrollFailed
        ESignErrorCode.ENROLL_FAILED -> strings.eSignErrEnrollFailed
        null -> ""
    }

    AlertDialog(
        onDismissRequest = { if (!isVerifying) onDismiss() },
        modifier = Modifier.testTag("glp_esign_dialog"),
        icon = {
            Icon(
                imageVector = Icons.Filled.VerifiedUser,
                contentDescription = strings.eSignAction,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = strings.eSignDialogTitle,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(modifier = Modifier.testTag("esign_part11_badge")) {
                            StatusPill(
                                label = strings.eSignPart11Badge,
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                contentColor = MaterialTheme.colorScheme.primary,
                                icon = Icons.Filled.VerifiedUser,
                            )
                        }
                        Text(
                            text = "${strings.eSignTargetPrefix}$targetTitle",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = String.format(Locale.US, strings.eSignOperatorLabelFmt, resolvedName, resolvedId),
                            style = LabMonoTextStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = String.format(Locale.US, strings.eSignTimestampPreviewFmt, previewTimestamp),
                            style = LabMonoTextStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("esign_timestamp_preview"),
                        )
                        if (operationSummary.isNotBlank()) {
                            Text(
                                text = "${strings.eSignSummaryLabel}: $operationSummary",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                Text(
                    text = strings.eSignMeaningPrompt,
                    style = MaterialTheme.typography.labelMedium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    meanings.forEach { m ->
                        FilterChip(
                            selected = selectedMeaning == m,
                            onClick = { selectedMeaning = m },
                            label = { Text(m, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
                if (allowLockOption) {
                    FilterChip(
                        selected = lockStudy,
                        onClick = { lockStudy = !lockStudy },
                        leadingIcon = {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = {
                            Text(
                                text = if (lockStudy) strings.eSignLockOn else strings.eSignLockOff,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(strings.eSignReasonLabel) },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("esign_reason_input"),
                )

                if (requireCredentialConfirmation) {
                    if (needsPasswordSetup) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("esign_setup_banner"),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = strings.eSignSetupBannerTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Text(
                                    text = strings.eSignSetupBannerDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = {
                            usernameInput = it
                            authError = null
                        },
                        label = { Text(strings.eSignUsernameLabel) },
                        placeholder = { Text(resolvedHint) },
                        supportingText = {
                            Text(
                                text = String.format(Locale.US, strings.eSignUsernameHintFmt, resolvedHint),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        isError = authError == ESignErrorCode.EMPTY_USERNAME ||
                            authError == ESignErrorCode.USERNAME_MISMATCH,
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Filled.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("esign_username_input"),
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            authError = null
                        },
                        label = { Text(strings.eSignPasswordLabel) },
                        supportingText = {
                            Text(
                                text = strings.eSignPasswordHint,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        isError = authError == ESignErrorCode.EMPTY_PASSWORD ||
                            authError == ESignErrorCode.PASSWORD_TOO_SHORT ||
                            authError == ESignErrorCode.WRONG_PASSWORD,
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { showPassword = !showPassword },
                                modifier = Modifier.testTag("esign_password_toggle"),
                            ) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showPassword) strings.hidePassword else strings.showPassword,
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("esign_password_input"),
                    )

                    if (needsPasswordSetup) {
                        OutlinedTextField(
                            value = confirmPasswordInput,
                            onValueChange = {
                                confirmPasswordInput = it
                                authError = null
                            },
                            label = { Text(strings.eSignConfirmPasswordLabel) },
                            isError = authError == ESignErrorCode.CONFIRM_PASSWORD_MISMATCH,
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("esign_confirm_password_input"),
                        )
                    }

                    if (authError != null) {
                        Surface(
                            color = LabSemanticColors.AlertRedBg,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("esign_auth_error"),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = LabSemanticColors.AlertRed,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = authErrorText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LabSemanticColors.AlertRed,
                                    )
                                }
                                if (failedAttempts >= 3) {
                                    Text(
                                        text = String.format(Locale.US, strings.eSignAttemptsWarningFmt, failedAttempts),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LabSemanticColors.AlertRed,
                                        modifier = Modifier.testTag("esign_lockout_warning"),
                                    )
                                }
                            }
                        }
                    }
                }

                if (requireAttestation) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { attested = !attested },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = attested,
                                onCheckedChange = { attested = it },
                                modifier = Modifier.testTag("esign_attest_checkbox"),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.eSignAttestLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!canClickConfirm) return@Button
                    coroutineScope.launch {
                        if (!requireCredentialConfirmation) {
                            onConfirm(resolvedName, selectedMeaning, reason, lockStudy)
                            return@launch
                        }
                        isVerifying = true
                        authError = null
                        val result = try {
                            if (onAuthenticate != null) {
                                onAuthenticate(usernameInput, passwordInput, confirmPasswordInput)
                            } else {
                                val cleanUser = usernameInput.trim()
                                val allowed = listOfNotNull(
                                    expectedUsernameHint.takeIf { it.isNotBlank() },
                                    expectedUsernameHint.substringBefore('@').takeIf { expectedUsernameHint.contains('@') },
                                    signerName.takeIf { it.isNotBlank() },
                                    signerId.takeIf { it.isNotBlank() },
                                    if (signerId == "demo_local_user" || signerId.isBlank()) "demo" else null,
                                ).distinct()
                                when {
                                    cleanUser.isEmpty() -> ESignVerifyResult.Failed(ESignErrorCode.EMPTY_USERNAME)
                                    allowed.isNotEmpty() && allowed.none { it.equals(cleanUser, ignoreCase = true) } ->
                                        ESignVerifyResult.Failed(ESignErrorCode.USERNAME_MISMATCH)
                                    passwordInput.isEmpty() -> ESignVerifyResult.Failed(ESignErrorCode.EMPTY_PASSWORD)
                                    passwordInput.length < 4 -> ESignVerifyResult.Failed(ESignErrorCode.PASSWORD_TOO_SHORT)
                                    needsPasswordSetup && confirmPasswordInput != passwordInput ->
                                        ESignVerifyResult.Failed(ESignErrorCode.CONFIRM_PASSWORD_MISMATCH)
                                    else -> ESignVerifyResult.Verified(cleanUser)
                                }
                            }
                        } finally {
                            isVerifying = false
                        }
                        when (result) {
                            is ESignVerifyResult.Verified -> {
                                failedAttempts = 0
                                onConfirm(result.verifiedUsername, selectedMeaning, reason, lockStudy)
                            }
                            is ESignVerifyResult.Failed -> {
                                failedAttempts += 1
                                authError = result.errorCode
                                if (result.errorCode == ESignErrorCode.WRONG_PASSWORD) {
                                    passwordInput = ""
                                }
                            }
                        }
                    }
                },
                enabled = canClickConfirm,
                modifier = Modifier.testTag("confirm_esign_button"),
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.eSignVerifyingBtn)
                } else {
                    Text(strings.eSignConfirmBtn)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isVerifying,
            ) { Text(strings.cancel) }
        },
    )
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Science,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                Button(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}
