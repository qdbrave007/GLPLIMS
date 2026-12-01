package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AnimalSubject
import com.example.data.model.BiomarkerRangeStatus
import com.example.data.model.ClinPathBiomarker
import com.example.data.model.ClinPathSample
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class HematologyTrendPoint(
    val sampleId: String,
    val sampleCode: String,
    val studyDay: Long,
    val value: Double,
    val status: BiomarkerRangeStatus,
    val qaSigned: Boolean,
)

data class AnimalHematologyTrendSummary(
    val animal: AnimalSubject,
    val biomarker: ClinPathBiomarker,
    val points: List<HematologyTrendPoint>,
    val latestValue: Double?,
    val deltaFromBaseline: Double?,
    val abnormalCount: Int,
)

object AnimalHematologyTrendHelper {
    val hematologyMetrics: List<ClinPathBiomarker> =
        ClinPathBiomarker.entries.filter { it.isHematology }

    fun extractAnimalTrend(
        animal: AnimalSubject,
        samples: List<ClinPathSample>,
        biomarker: ClinPathBiomarker,
    ): AnimalHematologyTrendSummary {
        val points = samples
            .filter { sample ->
                sample.animalId == animal.id ||
                    (sample.animalId.isBlank() &&
                        sample.animalCode == animal.animalCode &&
                        sample.studyId == animal.studyId)
            }
            .mapNotNull { sample ->
                val value = biomarker.extractFrom(sample)
                if (value > 0.0) {
                    HematologyTrendPoint(
                        sampleId = sample.id,
                        sampleCode = sample.sampleCode,
                        studyDay = sample.studyDay,
                        value = value,
                        status = biomarker.evaluate(value),
                        qaSigned = sample.qaSigned,
                    )
                } else {
                    null
                }
            }
            .sortedWith(compareBy<HematologyTrendPoint> { it.studyDay }.thenBy { it.sampleCode })

        val latest = points.lastOrNull()?.value
        val baseline = points.firstOrNull()?.value
        val delta = if (points.size >= 2 && latest != null && baseline != null) {
            latest - baseline
        } else {
            null
        }
        val abnormal = points.count {
            it.status == BiomarkerRangeStatus.HIGH ||
                it.status == BiomarkerRangeStatus.LOW ||
                it.status == BiomarkerRangeStatus.OUT_OF_BOUNDS
        }

        return AnimalHematologyTrendSummary(
            animal = animal,
            biomarker = biomarker,
            points = points,
            latestValue = latest,
            deltaFromBaseline = delta,
            abnormalCount = abnormal,
        )
    }

    fun pickDefaultAnimalId(
        animals: List<AnimalSubject>,
        samples: List<ClinPathSample>,
    ): String? {
        if (animals.isEmpty()) return null
        val hemCountsByAnimal = samples
            .filter { it.wbc > 0.0 || it.rbc > 0.0 || it.hgb > 0.0 || it.plt > 0.0 }
            .groupingBy { it.animalId }
            .eachCount()
        return animals
            .sortedWith(
                compareByDescending<AnimalSubject> { hemCountsByAnimal[it.id] ?: 0 }
                    .thenBy { it.groupCode }
                    .thenBy { it.animalCode }
            )
            .firstOrNull()
            ?.id
    }
}

private fun formatMetricValue(value: Double, biomarker: ClinPathBiomarker): String {
    return when (biomarker) {
        ClinPathBiomarker.HGB, ClinPathBiomarker.PLT ->
            if (value % 1.0 == 0.0) String.format(Locale.US, "%.0f", value)
            else String.format(Locale.US, "%.1f", value)
        else -> String.format(Locale.US, "%.1f", value)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimalHematologyTrendChartCard(
    selectedAnimal: AnimalSubject?,
    availableAnimals: List<AnimalSubject> = emptyList(),
    samples: List<ClinPathSample>,
    onSelectAnimal: ((String) -> Unit)? = null,
    showAnimalSelector: Boolean = onSelectAnimal != null,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    var selectedMetric by remember { mutableStateOf(ClinPathBiomarker.WBC) }

    val trend = remember(selectedAnimal, samples, selectedMetric) {
        selectedAnimal?.let { AnimalHematologyTrendHelper.extractAnimalTrend(it, samples, selectedMetric) }
    }
    val points = trend?.points.orEmpty()

    var activePointIndex by remember(selectedAnimal?.id, selectedMetric, points.size) {
        mutableIntStateOf((points.size - 1).coerceAtLeast(0))
    }
    LaunchedEffect(points.size) {
        if (activePointIndex >= points.size) {
            activePointIndex = (points.size - 1).coerceAtLeast(0)
        }
    }

    val animalSampleCounts = remember(samples) {
        samples
            .filter { it.wbc > 0.0 || it.rbc > 0.0 || it.hgb > 0.0 || it.plt > 0.0 }
            .groupingBy { it.animalId }
            .eachCount()
    }

    val accentColor = selectedAnimal?.let { groupColorFor(it.groupCode) } ?: MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)
    val axisLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val refBandColor = LabSemanticColors.VerifiedGreen.copy(alpha = 0.13f)
    val refStrokeColor = LabSemanticColors.VerifiedGreen.copy(alpha = 0.55f)
    val surfaceBg = MaterialTheme.colorScheme.surface

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceBg),
        modifier = modifier
            .fillMaxWidth()
            .testTag("clinpath_hematology_trend_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                        imageVector = Icons.Filled.Timeline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.clinPathTrendCardTitle,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (selectedAnimal != null) {
                    StatusPill(
                        label = "${selectedAnimal.animalCode} · ${selectedAnimal.groupCode}",
                        containerColor = accentColor.copy(alpha = 0.14f),
                        contentColor = accentColor,
                    )
                }
            }

            Text(
                text = strings.clinPathTrendCardSub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Animal Selector (used on ClinPath board)
            if (showAnimalSelector && availableAnimals.isNotEmpty() && onSelectAnimal != null) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.clinPathTrendSelectAnimalLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        availableAnimals.forEach { animal ->
                            val isSel = animal.id == selectedAnimal?.id
                            val count = animalSampleCounts[animal.id] ?: 0
                            FilterChip(
                                selected = isSel,
                                onClick = { onSelectAnimal(animal.id) },
                                leadingIcon = if (isSel) {
                                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                } else null,
                                label = {
                                    val countSuffix = if (count > 0) " ($count)" else ""
                                    Text(
                                        text = "${animal.animalCode}·${animal.groupCode}$countSuffix",
                                        style = LabMonoTextStyle,
                                    )
                                },
                                modifier = Modifier.testTag("clinpath_trend_animal_chip_${animal.animalCode}"),
                            )
                        }
                    }
                }
            }

            // Hematology Metric Selector (WBC / RBC / HGB / PLT)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.clinPathTrendSelectMetricLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AnimalHematologyTrendHelper.hematologyMetrics.forEach { metric ->
                    FilterChip(
                        selected = selectedMetric == metric,
                        onClick = { selectedMetric = metric },
                        label = {
                            Text(
                                text = if (strings.isEnglish) metric.code else "${metric.code} ${metric.label.substringAfter(" ")}",
                                style = LabMonoTextStyle,
                            )
                        },
                        modifier = Modifier.testTag("clinpath_trend_metric_${metric.code}"),
                    )
                }
            }

            // Reference Range & KPI Strip
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StatusPill(
                    label = String.format(
                        Locale.US,
                        strings.summaryNormalRangeFmt,
                        formatMetricValue(selectedMetric.normalMin, selectedMetric),
                        formatMetricValue(selectedMetric.normalMax, selectedMetric),
                        selectedMetric.unit,
                    ),
                    containerColor = LabSemanticColors.VerifiedGreenBg,
                    contentColor = LabSemanticColors.VerifiedGreen,
                )
                trend?.latestValue?.let { latest ->
                    val latestStatus = selectedMetric.evaluate(latest)
                    val isBad = latestStatus == BiomarkerRangeStatus.HIGH || latestStatus == BiomarkerRangeStatus.LOW
                    StatusPill(
                        label = String.format(
                            Locale.US,
                            strings.clinPathTrendLatestFmt,
                            formatMetricValue(latest, selectedMetric),
                            selectedMetric.unit,
                        ),
                        containerColor = if (isBad) LabSemanticColors.AlertRedBg else LabSemanticColors.InLifeCyanBg,
                        contentColor = if (isBad) LabSemanticColors.AlertRed else LabSemanticColors.InLifeCyan,
                    )
                }
                trend?.deltaFromBaseline?.let { delta ->
                    val sign = if (delta >= 0.0) "+" else ""
                    StatusPill(
                        label = String.format(
                            Locale.US,
                            strings.clinPathTrendDeltaFmt,
                            "$sign${formatMetricValue(delta, selectedMetric)}",
                            selectedMetric.unit,
                        ),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                if (points.isNotEmpty()) {
                    StatusPill(
                        label = String.format(Locale.US, strings.clinPathTrendPointsCountFmt, points.size),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Chart Body
            if (selectedAnimal == null || points.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .testTag("clinpath_trend_empty_state"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = strings.clinPathTrendEmpty,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            } else {
                val minDay = points.minOf { it.studyDay }.toFloat()
                val maxDay = points.maxOf { it.studyDay }.let {
                    if (it.toFloat() <= minDay) minDay + 1f else it.toFloat()
                }
                val rawMin = min(selectedMetric.normalMin, points.minOf { it.value })
                val rawMax = max(selectedMetric.normalMax, points.maxOf { it.value })
                val minVal = (rawMin * 0.82).coerceAtLeast(0.0)
                val maxVal = (rawMax * 1.14).coerceAtLeast(minVal + 1.0)
                val spanVal = (maxVal - minVal).coerceAtLeast(1.0)

                val textMeasurer = rememberTextMeasurer()
                val density = LocalDensity.current
                var canvasSizePx by remember { mutableStateOf(Size.Zero) }
                val leftMarginPx = with(density) { 44.dp.toPx() }
                val rightMarginPx = with(density) { 14.dp.toPx() }
                val topMarginPx = with(density) { 12.dp.toPx() }
                val bottomMarginPx = with(density) { 24.dp.toPx() }

                val pointOffsets = remember(points, canvasSizePx, minDay, maxDay, minVal, spanVal) {
                    val plotW = (canvasSizePx.width - leftMarginPx - rightMarginPx).coerceAtLeast(1f)
                    val plotH = (canvasSizePx.height - topMarginPx - bottomMarginPx).coerceAtLeast(1f)
                    points.mapIndexed { idx, pt ->
                        val x = if (points.size == 1 || maxDay <= minDay) {
                            leftMarginPx + plotW / 2f
                        } else if (points.distinctBy { it.studyDay }.size == 1) {
                            leftMarginPx + (idx.toFloat() / max(1, points.size - 1)) * plotW
                        } else {
                            leftMarginPx + ((pt.studyDay.toFloat() - minDay) / (maxDay - minDay)) * plotW
                        }
                        val normY = ((pt.value - minVal) / spanVal).toFloat().coerceIn(0f, 1f)
                        val y = topMarginPx + plotH - normY * plotH
                        Offset(x, y)
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                        .onSizeChanged { sz ->
                            canvasSizePx = Size(sz.width.toFloat(), sz.height.toFloat())
                        }
                        .pointerInput(points, pointOffsets) {
                            detectTapGestures { tap ->
                                if (pointOffsets.isNotEmpty()) {
                                    var nearestIdx = 0
                                    var bestDist = Float.MAX_VALUE
                                    pointOffsets.forEachIndexed { idx, pt ->
                                        val dx = abs(tap.x - pt.x)
                                        if (dx < bestDist) {
                                            bestDist = dx
                                            nearestIdx = idx
                                        }
                                    }
                                    activePointIndex = nearestIdx
                                }
                            }
                        }
                        .testTag("clinpath_trend_line_canvas"),
                ) {
                    val w = size.width
                    val h = size.height
                    val plotW = (w - leftMarginPx - rightMarginPx).coerceAtLeast(1f)
                    val plotH = (h - topMarginPx - bottomMarginPx).coerceAtLeast(1f)
                    val plotBottom = topMarginPx + plotH
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    val labelStyle = TextStyle(
                        color = axisLabelColor,
                        fontSize = 10.sp,
                        fontFamily = LabMonoTextStyle.fontFamily,
                    )

                    // 1. Shaded Normal Reference Band
                    val refTopY = topMarginPx + plotH - (((selectedMetric.normalMax - minVal) / spanVal).toFloat().coerceIn(0f, 1f) * plotH)
                    val refBottomY = topMarginPx + plotH - (((selectedMetric.normalMin - minVal) / spanVal).toFloat().coerceIn(0f, 1f) * plotH)
                    if (refBottomY > refTopY) {
                        drawRect(
                            color = refBandColor,
                            topLeft = Offset(leftMarginPx, refTopY),
                            size = Size(plotW, refBottomY - refTopY),
                        )
                        drawLine(
                            color = refStrokeColor,
                            start = Offset(leftMarginPx, refTopY),
                            end = Offset(leftMarginPx + plotW, refTopY),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect,
                        )
                        drawLine(
                            color = refStrokeColor,
                            start = Offset(leftMarginPx, refBottomY),
                            end = Offset(leftMarginPx + plotW, refBottomY),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect,
                        )
                    }

                    // 2. Horizontal Cartesian Grid + Y-Axis Tick Labels
                    val steps = 3
                    for (i in 0..steps) {
                        val frac = i / steps.toFloat()
                        val y = topMarginPx + plotH * frac
                        drawLine(
                            color = gridColor,
                            start = Offset(leftMarginPx, y),
                            end = Offset(leftMarginPx + plotW, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = if (i < steps) dashEffect else null,
                        )
                        val tickVal = maxVal - (spanVal * frac)
                        val labelText = formatMetricValue(tickVal, selectedMetric)
                        val measured = textMeasurer.measure(labelText, style = labelStyle)
                        drawText(
                            textLayoutResult = measured,
                            topLeft = Offset(
                                x = (leftMarginPx - measured.size.width - 6.dp.toPx()).coerceAtLeast(0f),
                                y = (y - measured.size.height / 2f).coerceIn(0f, h - measured.size.height),
                            ),
                        )
                    }

                    // 3. Vertical Gridlines & X-Axis Day Labels
                    val plottedCoords = points.mapIndexed { idx, pt ->
                        val x = if (points.size == 1 || maxDay <= minDay) {
                            leftMarginPx + plotW / 2f
                        } else if (points.distinctBy { it.studyDay }.size == 1) {
                            leftMarginPx + (idx.toFloat() / max(1, points.size - 1)) * plotW
                        } else {
                            leftMarginPx + ((pt.studyDay.toFloat() - minDay) / (maxDay - minDay)) * plotW
                        }
                        val normY = ((pt.value - minVal) / spanVal).toFloat().coerceIn(0f, 1f)
                        val y = topMarginPx + plotH - normY * plotH
                        Offset(x, y)
                    }

                    plottedCoords.forEachIndexed { idx, coord ->
                        val isActive = idx == activePointIndex
                        drawLine(
                            color = if (isActive) accentColor.copy(alpha = 0.55f) else gridColor.copy(alpha = 0.45f),
                            start = Offset(coord.x, topMarginPx),
                            end = Offset(coord.x, plotBottom),
                            strokeWidth = if (isActive) 1.5.dp.toPx() else 0.8.dp.toPx(),
                            pathEffect = dashEffect,
                        )
                        val dayLabel = "D${points[idx].studyDay}"
                        val measured = textMeasurer.measure(
                            text = dayLabel,
                            style = labelStyle.copy(
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                color = if (isActive) accentColor else axisLabelColor,
                            ),
                        )
                        drawText(
                            textLayoutResult = measured,
                            topLeft = Offset(
                                x = (coord.x - measured.size.width / 2f).coerceIn(leftMarginPx, w - measured.size.width),
                                y = plotBottom + 5.dp.toPx(),
                            ),
                        )
                    }

                    // 4. Area Fill + Line Path
                    if (plottedCoords.size >= 2) {
                        val areaPath = Path().apply {
                            moveTo(plottedCoords.first().x, plotBottom)
                            plottedCoords.forEach { pt -> lineTo(pt.x, pt.y) }
                            lineTo(plottedCoords.last().x, plotBottom)
                            close()
                        }
                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(accentColor.copy(alpha = 0.22f), accentColor.copy(alpha = 0.02f)),
                                startY = topMarginPx,
                                endY = plotBottom,
                            ),
                        )

                        val linePath = Path().apply {
                            plottedCoords.forEachIndexed { idx, pt ->
                                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                            }
                        }
                        drawPath(
                            path = linePath,
                            color = accentColor,
                            style = Stroke(
                                width = 2.8.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    }

                    // 5. Data Nodes & Active Halo
                    plottedCoords.forEachIndexed { idx, pt ->
                        val status = points[idx].status
                        val dotColor = when (status) {
                            BiomarkerRangeStatus.HIGH, BiomarkerRangeStatus.OUT_OF_BOUNDS -> LabSemanticColors.AlertRed
                            BiomarkerRangeStatus.LOW -> LabSemanticColors.WarningAmber
                            else -> accentColor
                        }
                        val isActive = idx == activePointIndex
                        if (isActive) {
                            drawCircle(
                                color = dotColor.copy(alpha = 0.22f),
                                radius = 10.dp.toPx(),
                                center = pt,
                            )
                        }
                        drawCircle(
                            color = dotColor,
                            radius = if (isActive) 6.dp.toPx() else 4.8.dp.toPx(),
                            center = pt,
                        )
                        drawCircle(
                            color = Color.White,
                            radius = if (isActive) 2.5.dp.toPx() else 2.dp.toPx(),
                            center = pt,
                        )
                    }
                }

                // Interactive Day Chips for quick point selection
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    points.forEachIndexed { idx, pt ->
                        FilterChip(
                            selected = idx == activePointIndex,
                            onClick = { activePointIndex = idx },
                            label = {
                                Text(
                                    text = "D${pt.studyDay}: ${formatMetricValue(pt.value, selectedMetric)}",
                                    style = LabMonoTextStyle,
                                )
                            },
                            modifier = Modifier.testTag("clinpath_trend_point_day_${pt.studyDay}"),
                        )
                    }
                }

                // Active Point Tooltip Banner
                val activePoint = points.getOrNull(activePointIndex)
                if (activePoint != null) {
                    val (statusLabel, statusBg, statusFg) = when (activePoint.status) {
                        BiomarkerRangeStatus.HIGH -> Triple(strings.clinPathStatusHigh, LabSemanticColors.AlertRedBg, LabSemanticColors.AlertRed)
                        BiomarkerRangeStatus.LOW -> Triple(strings.clinPathStatusLow, LabSemanticColors.WarningAmberBg, LabSemanticColors.WarningAmber)
                        BiomarkerRangeStatus.OUT_OF_BOUNDS -> Triple(strings.clinPathStatusOutOfBounds, LabSemanticColors.AlertRedBg, LabSemanticColors.AlertRed)
                        else -> Triple(strings.clinPathStatusNormal, LabSemanticColors.VerifiedGreenBg, LabSemanticColors.VerifiedGreen)
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clinpath_trend_tooltip"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Day ${activePoint.studyDay} · ${activePoint.sampleCode}",
                                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "${selectedMetric.code}: ${formatMetricValue(activePoint.value, selectedMetric)} ${selectedMetric.unit}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPill(
                                    label = statusLabel,
                                    containerColor = statusBg,
                                    contentColor = statusFg,
                                )
                                if (activePoint.qaSigned) {
                                    StatusPill(
                                        label = strings.signedBadge,
                                        containerColor = LabSemanticColors.VerifiedGreenBg,
                                        contentColor = LabSemanticColors.VerifiedGreen,
                                        icon = Icons.Filled.VerifiedUser,
                                    )
                                }
                            }
                        }
                    }
                }

                if (points.size == 1) {
                    Text(
                        text = strings.clinPathTrendSinglePointHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
