package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CohortTrendDayPoint
import com.example.data.model.CohortTrendsHelper
import com.example.data.model.CohortTrendsSummary
import com.example.data.model.InLifeRecord
import com.example.data.model.AnimalSubject
import com.example.data.model.Study
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private val animalPalette = listOf(
    Color(0xFF0EA5E9),
    Color(0xFFEC4899),
    Color(0xFF10B981),
    Color(0xFFF59E0B),
    Color(0xFF8B5CF6),
    Color(0xFFEF4444),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CohortTrendsDashboardCard(
    study: Study,
    animals: List<AnimalSubject>,
    inLifeRecords: List<InLifeRecord>,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val cohorts = remember(study.id, study.doseGroupLabels, animals) {
        CohortTrendsHelper.availableCohorts(study, animals)
    }

    var selectedGroupCode by remember(study.id, cohorts) {
        mutableStateOf(
            cohorts.firstOrNull { it.animalCount > 0 }?.groupCode
                ?: cohorts.firstOrNull()?.groupCode
                ?: "G1"
        )
    }
    LaunchedEffect(cohorts) {
        if (cohorts.isNotEmpty() && cohorts.none { it.groupCode == selectedGroupCode }) {
            selectedGroupCode = cohorts.firstOrNull { it.animalCount > 0 }?.groupCode ?: cohorts.first().groupCode
        }
    }

    var showIndividualAnimals by remember { mutableStateOf(false) }

    val summary = remember(study, selectedGroupCode, animals, inLifeRecords) {
        CohortTrendsHelper.computeCohortTrends(
            study = study,
            groupCode = selectedGroupCode,
            animals = animals,
            inLifeRecords = inLifeRecords,
        )
    }

    var inspectedDay by remember(study.id, selectedGroupCode, summary.dayPoints) {
        mutableStateOf(summary.dayPoints.lastOrNull()?.studyDay)
    }
    LaunchedEffect(summary.dayPoints) {
        val days = summary.dayPoints.map { it.studyDay }
        if (days.isEmpty()) {
            inspectedDay = null
        } else if (inspectedDay == null || inspectedDay !in days) {
            inspectedDay = days.last()
        }
    }

    val cohortColor = groupColorFor(summary.groupCode)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .testTag("cohort_trends_dashboard_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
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
                        imageVector = Icons.Filled.ShowChart,
                        contentDescription = null,
                        tint = cohortColor,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = strings.cohortTrendsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = strings.cohortTrendsSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                StatusPill(
                    label = "${summary.groupCode} (${summary.animalCount})",
                    containerColor = cohortColor.copy(alpha = 0.14f),
                    contentColor = cohortColor,
                )
            }

            // Cohort Selector Chips
            if (cohorts.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.cohortTrendsSelectCohortLabel,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        cohorts.forEach { option ->
                            FilterChip(
                                selected = option.groupCode == summary.groupCode,
                                onClick = { selectedGroupCode = option.groupCode },
                                label = {
                                    Text(
                                        text = "${option.groupCode} (${option.animalCount})",
                                        style = LabMonoTextStyle,
                                    )
                                },
                                modifier = Modifier.testTag("cohort_chip_${option.groupCode}"),
                            )
                        }
                    }
                    Text(
                        text = summary.groupLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = cohortColor,
                    )
                }
            }

            // View Mode Toggle (Cohort Mean vs Individual Animals)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FilterChip(
                    selected = !showIndividualAnimals,
                    onClick = { showIndividualAnimals = false },
                    label = { Text(strings.cohortTrendsViewMeanBtn, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("cohort_view_mean"),
                )
                FilterChip(
                    selected = showIndividualAnimals,
                    onClick = { showIndividualAnimals = true },
                    label = { Text(strings.cohortTrendsViewIndividualBtn, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("cohort_view_individual"),
                )
            }

            // Cohort KPI Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CohortMetricTile(
                    label = strings.cohortTrendsSubjectsLabel,
                    value = "${summary.animalCount}",
                    sub = summary.groupCode,
                    accent = cohortColor,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cohort_kpi_subjects"),
                )
                val wtText = summary.meanLatestWeightG?.let { String.format(Locale.US, "%.1fg", it) } ?: "—"
                val wtDelta = summary.meanWeightChangePct?.let {
                    val sign = if (it >= 0) "+" else ""
                    String.format(Locale.US, "%s%.1f%%", sign, it)
                } ?: "—"
                CohortMetricTile(
                    label = strings.cohortTrendsMeanWeightLabel,
                    value = wtText,
                    sub = wtDelta,
                    accent = if ((summary.meanWeightChangePct ?: 0.0) <= -8.0) LabSemanticColors.AlertRed else LabSemanticColors.InLifeCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cohort_kpi_weight"),
                )
                val foodText = summary.meanDailyFoodG?.let { String.format(Locale.US, "%.1fg/d", it) } ?: "—"
                CohortMetricTile(
                    label = strings.cohortTrendsMeanFoodLabel,
                    value = foodText,
                    sub = "${summary.dayPoints.count { it.meanFoodConsumedG != null }}d",
                    accent = LabSemanticColors.VerifiedGreen,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cohort_kpi_food"),
                )
            }

            // Interactive Study Day Chips (synchronized across both charts)
            if (summary.dayPoints.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.cohortTrendsInspectDayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        summary.dayPoints.forEach { dp ->
                            FilterChip(
                                selected = inspectedDay == dp.studyDay,
                                onClick = { inspectedDay = dp.studyDay },
                                label = { Text("D${dp.studyDay}", style = LabMonoTextStyle) },
                                modifier = Modifier.testTag("cohort_day_chip_${dp.studyDay}"),
                            )
                        }
                    }
                }
            }

            // Individual Animal Legend when Individual mode is active
            if (showIndividualAnimals && summary.animalTrajectories.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    summary.animalTrajectories.forEachIndexed { idx, traj ->
                        val color = animalPalette[idx % animalPalette.size]
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(color),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${traj.animal.animalCode} (${traj.animal.sex})",
                                style = LabMonoTextStyle,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            // Chart 1: Longitudinal Body Weight
            CohortLongitudinalChartSection(
                title = strings.cohortTrendsWeightChartTitle,
                subtitle = strings.cohortTrendsWeightChartSub,
                icon = Icons.Filled.MonitorWeight,
                unit = "g",
                emptyMessage = strings.cohortTrendsEmptyWeight,
                summary = summary,
                isWeightMetric = true,
                showIndividualAnimals = showIndividualAnimals,
                cohortColor = cohortColor,
                inspectedDay = inspectedDay,
                onSelectDay = { inspectedDay = it },
                canvasTestTag = "cohort_weight_chart_canvas",
                tooltipTestTag = "cohort_weight_tooltip",
                tooltipFormatter = { dp ->
                    String.format(
                        Locale.US,
                        strings.cohortTrendsTooltipWeightFmt,
                        dp.studyDay,
                        dp.meanBodyWeightG ?: 0.0,
                        dp.minBodyWeightG ?: 0.0,
                        dp.maxBodyWeightG ?: 0.0,
                        dp.weightSampleCount,
                    )
                },
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            // Chart 2: Longitudinal Food Consumption
            CohortLongitudinalChartSection(
                title = strings.cohortTrendsFoodChartTitle,
                subtitle = strings.cohortTrendsFoodChartSub,
                icon = Icons.Filled.Restaurant,
                unit = "g/d",
                emptyMessage = strings.cohortTrendsEmptyFood,
                summary = summary,
                isWeightMetric = false,
                showIndividualAnimals = showIndividualAnimals,
                cohortColor = LabSemanticColors.VerifiedGreen,
                inspectedDay = inspectedDay,
                onSelectDay = { inspectedDay = it },
                canvasTestTag = "cohort_food_chart_canvas",
                tooltipTestTag = "cohort_food_tooltip",
                tooltipFormatter = { dp ->
                    String.format(
                        Locale.US,
                        strings.cohortTrendsTooltipFoodFmt,
                        dp.studyDay,
                        dp.meanFoodConsumedG ?: 0.0,
                        dp.minFoodConsumedG ?: 0.0,
                        dp.maxFoodConsumedG ?: 0.0,
                        dp.foodSampleCount,
                    )
                },
            )
        }
    }
}

@Composable
private fun CohortMetricTile(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.09f),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
            )
            Text(
                text = sub,
                style = LabMonoTextStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CohortLongitudinalChartSection(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    unit: String,
    emptyMessage: String,
    summary: CohortTrendsSummary,
    isWeightMetric: Boolean,
    showIndividualAnimals: Boolean,
    cohortColor: Color,
    inspectedDay: Long?,
    onSelectDay: (Long) -> Unit,
    canvasTestTag: String,
    tooltipTestTag: String,
    tooltipFormatter: (CohortTrendDayPoint) -> String,
) {
    val metricDays = remember(summary, isWeightMetric) {
        summary.dayPoints.filter { dp ->
            if (isWeightMetric) dp.meanBodyWeightG != null else dp.meanFoodConsumedG != null
        }
    }
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
    val selectedMarkerColor = MaterialTheme.colorScheme.primary

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = cohortColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (metricDays.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return
        }

        val allValues = buildList {
            metricDays.forEach { dp ->
                if (isWeightMetric) {
                    dp.minBodyWeightG?.let { add(it) }
                    dp.maxBodyWeightG?.let { add(it) }
                    dp.meanBodyWeightG?.let { add(it) }
                } else {
                    dp.minFoodConsumedG?.let { add(it) }
                    dp.maxFoodConsumedG?.let { add(it) }
                    dp.meanFoodConsumedG?.let { add(it) }
                }
            }
            if (showIndividualAnimals) {
                summary.animalTrajectories.forEach { traj ->
                    val pts = if (isWeightMetric) traj.weightPoints else traj.foodPoints
                    pts.forEach { add(it.second) }
                }
            }
        }
        val rawMin = allValues.minOrNull() ?: 0.0
        val rawMax = allValues.maxOrNull() ?: 10.0
        val span = max(rawMax - rawMin, max(rawMax * 0.15, 4.0))
        val yMin = max(0.0, rawMin - span * 0.16)
        val yMax = rawMax + span * 0.16
        val yRange = max(yMax - yMin, 1.0)

        val minDay = metricDays.minOf { it.studyDay }
        val maxDay = metricDays.maxOf { it.studyDay }
        val dayRange = max(1L, maxDay - minDay).toFloat()

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.width(46.dp).height(156.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                Text(String.format(Locale.US, "%.0f%s", yMax, unit), style = LabMonoTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(String.format(Locale.US, "%.0f", (yMin + yMax) / 2.0), style = LabMonoTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(String.format(Locale.US, "%.0f", yMin), style = LabMonoTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(6.dp))
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(156.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f))
                    .pointerInput(metricDays) {
                        detectTapGestures { offset ->
                            val padX = 18.dp.toPx()
                            val plotW = (size.width - padX * 2f).coerceAtLeast(1f)
                            val clampedX = (offset.x - padX).coerceIn(0f, plotW)
                            val ratio = clampedX / plotW
                            val targetDay = minDay + ratio * dayRange
                            val nearest = metricDays.minByOrNull { abs(it.studyDay - targetDay) }
                            if (nearest != null) onSelectDay(nearest.studyDay)
                        }
                    }
                    .testTag(canvasTestTag),
            ) {
                val padX = 18.dp.toPx()
                val padY = 14.dp.toPx()
                val plotW = (size.width - padX * 2f).coerceAtLeast(1f)
                val plotH = (size.height - padY * 2f).coerceAtLeast(1f)

                fun xForDay(day: Long): Float {
                    return if (metricDays.size <= 1 || maxDay == minDay) {
                        padX + plotW * 0.5f
                    } else {
                        padX + ((day - minDay).toFloat() / dayRange) * plotW
                    }
                }

                fun yForVal(v: Double): Float {
                    val norm = ((v - yMin) / yRange).toFloat().coerceIn(0f, 1f)
                    return padY + (1f - norm) * plotH
                }

                // Horizontal grid lines
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                for (i in 0..3) {
                    val gy = padY + (plotH * i / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(padX, gy),
                        end = Offset(padX + plotW, gy),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = if (i in 1..2) dashEffect else null,
                    )
                }

                // Selected Day vertical guideline
                inspectedDay?.let { selDay ->
                    if (metricDays.any { it.studyDay == selDay }) {
                        val sx = xForDay(selDay)
                        drawLine(
                            color = selectedMarkerColor.copy(alpha = 0.45f),
                            start = Offset(sx, padY),
                            end = Offset(sx, padY + plotH),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = dashEffect,
                        )
                    }
                }

                if (showIndividualAnimals) {
                    summary.animalTrajectories.forEachIndexed { idx, traj ->
                        val color = animalPalette[idx % animalPalette.size]
                        val pts = (if (isWeightMetric) traj.weightPoints else traj.foodPoints)
                            .sortedBy { it.first }
                        if (pts.isNotEmpty()) {
                            val path = Path()
                            pts.forEachIndexed { pIdx, (day, value) ->
                                val px = xForDay(day)
                                val py = yForVal(value)
                                if (pIdx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                            }
                            if (pts.size >= 2) {
                                drawPath(
                                    path = path,
                                    color = color,
                                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                                )
                            }
                            pts.forEach { (day, value) ->
                                val px = xForDay(day)
                                val py = yForVal(value)
                                val isSel = day == inspectedDay
                                drawCircle(
                                    color = if (isSel) selectedMarkerColor else color,
                                    radius = if (isSel) 5.dp.toPx() else 3.5.dp.toPx(),
                                    center = Offset(px, py),
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = if (isSel) 2.2.dp.toPx() else 1.5.dp.toPx(),
                                    center = Offset(px, py),
                                )
                            }
                        }
                    }
                } else {
                    // Shaded Cohort Min-Max Spread Band
                    if (metricDays.size >= 2) {
                        val bandPath = Path()
                        metricDays.forEachIndexed { idx, dp ->
                            val maxV = (if (isWeightMetric) dp.maxBodyWeightG else dp.maxFoodConsumedG) ?: return@forEachIndexed
                            val px = xForDay(dp.studyDay)
                            val py = yForVal(maxV)
                            if (idx == 0) bandPath.moveTo(px, py) else bandPath.lineTo(px, py)
                        }
                        metricDays.asReversed().forEach { dp ->
                            val minV = (if (isWeightMetric) dp.minBodyWeightG else dp.minFoodConsumedG) ?: return@forEach
                            bandPath.lineTo(xForDay(dp.studyDay), yForVal(minV))
                        }
                        bandPath.close()
                        drawPath(path = bandPath, color = cohortColor.copy(alpha = 0.16f))
                    }

                    // Cohort Mean Line
                    val meanPath = Path()
                    metricDays.forEachIndexed { idx, dp ->
                        val meanV = (if (isWeightMetric) dp.meanBodyWeightG else dp.meanFoodConsumedG) ?: return@forEachIndexed
                        val px = xForDay(dp.studyDay)
                        val py = yForVal(meanV)
                        if (idx == 0) meanPath.moveTo(px, py) else meanPath.lineTo(px, py)
                    }
                    if (metricDays.size >= 2) {
                        drawPath(
                            path = meanPath,
                            color = cohortColor,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                    metricDays.forEach { dp ->
                        val meanV = (if (isWeightMetric) dp.meanBodyWeightG else dp.meanFoodConsumedG) ?: return@forEach
                        val px = xForDay(dp.studyDay)
                        val py = yForVal(meanV)
                        val isSel = dp.studyDay == inspectedDay
                        drawCircle(
                            color = if (isSel) selectedMarkerColor else cohortColor,
                            radius = if (isSel) 6.dp.toPx() else 4.dp.toPx(),
                            center = Offset(px, py),
                        )
                        drawCircle(
                            color = Color.White,
                            radius = if (isSel) 2.5.dp.toPx() else 1.7.dp.toPx(),
                            center = Offset(px, py),
                        )
                    }
                }
            }
        }

        // X-axis Day labels aligned under plot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 52.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            metricDays.forEach { dp ->
                Text(
                    text = "D${dp.studyDay}",
                    style = LabMonoTextStyle,
                    color = if (dp.studyDay == inspectedDay) cohortColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (dp.studyDay == inspectedDay) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }

        // Tooltip inspection banner
        val inspectedPoint = metricDays.firstOrNull { it.studyDay == inspectedDay } ?: metricDays.lastOrNull()
        if (inspectedPoint != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = cohortColor.copy(alpha = 0.10f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(tooltipTestTag),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = tooltipFormatter(inspectedPoint),
                        style = LabMonoTextStyle.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (showIndividualAnimals && summary.animalTrajectories.isNotEmpty()) {
                        val animalReadings = summary.animalTrajectories.mapNotNull { traj ->
                            val pts = if (isWeightMetric) traj.weightPoints else traj.foodPoints
                            val v = pts.firstOrNull { it.first == inspectedPoint.studyDay }?.second
                            v?.let { "${traj.animal.animalCode}: ${String.format(Locale.US, "%.1f", it)}$unit" }
                        }
                        if (animalReadings.isNotEmpty()) {
                            Text(
                                text = animalReadings.joinToString(" · "),
                                style = LabMonoTextStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
