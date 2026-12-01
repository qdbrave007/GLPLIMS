package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AnimalSex
import com.example.data.model.AnimalSubject
import com.example.data.model.ClinPathBiomarker
import com.example.data.model.ClinPathSample
import com.example.data.model.CohortGroupHelper
import com.example.data.model.InLifeRecord
import com.example.data.model.Study
import com.example.ui.components.CohortTrendsDashboardCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import com.example.ui.components.groupColorFor
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

data class CohortDistributionStat(
    val groupCode: String,
    val groupLabel: String,
    val maleCount: Int,
    val femaleCount: Int,
) {
    val totalCount: Int get() = maleCount + femaleCount
}

data class BiomarkerTrendSeries(
    val groupCode: String,
    val points: List<Pair<Long, Double>>,
    val meanValue: Double,
    val sampleCount: Int,
    val abnormalCount: Int,
)

object SummaryAnalyticsHelper {
    fun computeCohortDistribution(
        study: Study?,
        animals: List<AnimalSubject>,
    ): List<CohortDistributionStat> {
        if (study == null) return emptyList()
        val scopedAnimals = animals.filter { it.studyId == study.id }
        val declaredOrder = study.doseGroupLabels.mapIndexed { idx, label ->
            CohortGroupHelper.extractGroupCode(label, idx) to label
        }.toMap(LinkedHashMap())

        val allGroupCodes = linkedSetOf<String>().apply {
            addAll(declaredOrder.keys)
            addAll(scopedAnimals.map { it.groupCode.ifBlank { "G1" } }.sorted())
        }

        return allGroupCodes.map { code ->
            val groupAnimals = scopedAnimals.filter { it.groupCode.ifBlank { "G1" } == code }
            CohortDistributionStat(
                groupCode = code,
                groupLabel = declaredOrder[code] ?: code,
                maleCount = groupAnimals.count { it.parsedSex == AnimalSex.M },
                femaleCount = groupAnimals.count { it.parsedSex == AnimalSex.F },
            )
        }
    }

    fun computeBiomarkerTrends(
        study: Study?,
        animals: List<AnimalSubject>,
        samples: List<ClinPathSample>,
        biomarker: ClinPathBiomarker,
    ): List<BiomarkerTrendSeries> {
        if (study == null) return emptyList()
        val animalGroupMap = animals.filter { it.studyId == study.id }
            .associate { it.id to it.groupCode.ifBlank { "G1" } }
        val studySamples = samples.filter { it.studyId == study.id }
            .mapNotNull { s ->
                val value = biomarker.extractFrom(s)
                if (value > 0.0) {
                    val grp = animalGroupMap[s.animalId] ?: "G1"
                    Triple(grp, s, value)
                } else null
            }

        return studySamples
            .groupBy { it.first }
            .toSortedMap()
            .map { (groupCode, entries) ->
                val dayPoints = entries
                    .groupBy { it.second.studyDay }
                    .toSortedMap()
                    .map { (day, dayList) ->
                        day to dayList.map { it.third }.average()
                    }
                val values = entries.map { it.third }
                val abnormalCount = values.count { v ->
                    v < biomarker.normalMin || v > biomarker.normalMax
                }
                BiomarkerTrendSeries(
                    groupCode = groupCode,
                    points = dayPoints,
                    meanValue = values.average(),
                    sampleCount = entries.size,
                    abnormalCount = abnormalCount,
                )
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SummaryAnalyticsScreen(
    studies: List<Study>,
    animals: List<AnimalSubject>,
    clinPathSamples: List<ClinPathSample>,
    inLifeRecords: List<InLifeRecord> = emptyList(),
    initialStudyId: String? = null,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val strings = LocalStrings.current

    var selectedStudyId by remember(studies, initialStudyId) {
        mutableStateOf(
            initialStudyId?.takeIf { id -> studies.any { it.id == id } }
                ?: studies.firstOrNull()?.id
        )
    }
    val activeStudy = remember(studies, selectedStudyId) {
        studies.firstOrNull { it.id == selectedStudyId } ?: studies.firstOrNull()
    }
    var selectedBiomarker by remember { mutableStateOf(ClinPathBiomarker.ALT) }

    val studyAnimals = remember(activeStudy, animals) {
        if (activeStudy == null) emptyList() else animals.filter { it.studyId == activeStudy.id }
    }
    val studySamples = remember(activeStudy, clinPathSamples) {
        if (activeStudy == null) emptyList() else clinPathSamples.filter { it.studyId == activeStudy.id }
    }
    val cohortStats = remember(activeStudy, animals) {
        SummaryAnalyticsHelper.computeCohortDistribution(activeStudy, animals)
    }
    val biomarkerSeries = remember(activeStudy, animals, clinPathSamples, selectedBiomarker) {
        SummaryAnalyticsHelper.computeBiomarkerTrends(activeStudy, animals, clinPathSamples, selectedBiomarker)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.summaryScreenTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.summaryScreenSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("summary_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backToPreviousCd)
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (activeStudy == null) {
                Box(modifier = Modifier.padding(16.dp).widthIn(max = 840.dp)) {
                    EmptyStateView(
                        title = strings.summaryNoStudiesTitle,
                        subtitle = strings.summaryNoStudiesSub,
                    )
                }
                return@Box
            }

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .testTag("summary_analytics_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Study Picker
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.summarySelectStudyLabel, style = MaterialTheme.typography.labelMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            studies.forEach { st ->
                                FilterChip(
                                    selected = st.id == activeStudy.id,
                                    onClick = { selectedStudyId = st.id },
                                    label = { Text(st.studyCode, style = LabMonoTextStyle) },
                                )
                            }
                        }
                    }
                }

                // KPI Summary Pills
                item {
                    val flaggedCount = studySamples.count { it.abnormalFlags.isNotBlank() }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StatusPill(
                            label = String.format(Locale.US, strings.summaryKpiAnimalsFmt, studyAnimals.size),
                            containerColor = LabSemanticColors.InLifeCyanBg,
                            contentColor = LabSemanticColors.InLifeCyan,
                        )
                        StatusPill(
                            label = String.format(Locale.US, strings.summaryKpiGroupsFmt, cohortStats.size),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        StatusPill(
                            label = String.format(Locale.US, strings.summaryKpiSamplesFmt, studySamples.size),
                            containerColor = LabSemanticColors.VerifiedGreenBg,
                            contentColor = LabSemanticColors.VerifiedGreen,
                        )
                        StatusPill(
                            label = String.format(Locale.US, strings.summaryKpiAbnormalFmt, flaggedCount),
                            containerColor = if (flaggedCount > 0) LabSemanticColors.AlertRedBg else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (flaggedCount > 0) LabSemanticColors.AlertRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Chart 1: Cohort Animal Distribution
                item {
                    CohortDistributionCanvasChart(cohortStats = cohortStats)
                }

                // Chart 1B: Clinical Pathology Trends (Cohort Longitudinal Body Weight & Food Consumption)
                item {
                    CohortTrendsDashboardCard(
                        study = activeStudy,
                        animals = animals,
                        inLifeRecords = inLifeRecords,
                    )
                }

                // Chart 2: Biomarker Selector + Trend Line Chart
                item {
                    ClinPathBiomarkerTrendCanvasChart(
                        selectedBiomarker = selectedBiomarker,
                        onSelectBiomarker = { selectedBiomarker = it },
                        seriesList = biomarkerSeries,
                    )
                }

                // Group Mean & Abnormal Rate Table
                if (biomarkerSeries.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "${strings.summaryGroupStatsTitle} (${selectedBiomarker.code})",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                biomarkerSeries.forEachIndexed { idx, series ->
                                    if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(groupColorFor(series.groupCode)),
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = series.groupCode,
                                                style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                        Text(
                                            text = String.format(
                                                Locale.US,
                                                strings.summaryGroupRowFmt,
                                                String.format(Locale.US, "%.1f", series.meanValue),
                                                selectedBiomarker.unit,
                                                series.sampleCount,
                                                series.abnormalCount,
                                            ),
                                            style = LabMonoTextStyle,
                                            color = if (series.abnormalCount > 0) LabSemanticColors.AlertRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CohortDistributionCanvasChart(
    cohortStats: List<CohortDistributionStat>,
) {
    val strings = LocalStrings.current
    val maleColor = LabSemanticColors.InLifeCyan
    val femaleColor = Color(0xFFEC4899)
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("summary_cohort_chart_card"),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.BarChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(strings.summaryCohortChartTitle, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = strings.summaryCohortChartSub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            if (cohortStats.isEmpty() || cohortStats.all { it.totalCount == 0 }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = strings.cohortNoAnimalsYet,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                return@Column
            }

            val maxCount = max(1, cohortStats.maxOf { max(it.maleCount, it.femaleCount) })
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                val w = size.width
                val h = size.height
                for (i in 0..3) {
                    val y = h * (i / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                val slotWidth = w / cohortStats.size.toFloat()
                val singleBarWidth = min(22.dp.toPx(), slotWidth * 0.28f)
                val gap = 4.dp.toPx()

                cohortStats.forEachIndexed { idx, stat ->
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val mHeight = (stat.maleCount.toFloat() / maxCount.toFloat()) * (h * 0.88f)
                    val fHeight = (stat.femaleCount.toFloat() / maxCount.toFloat()) * (h * 0.88f)

                    if (mHeight > 0f) {
                        drawRoundRect(
                            color = maleColor,
                            topLeft = Offset(centerX - singleBarWidth - gap / 2f, h - mHeight),
                            size = Size(singleBarWidth, mHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                    }
                    if (fHeight > 0f) {
                        drawRoundRect(
                            color = femaleColor,
                            topLeft = Offset(centerX + gap / 2f, h - fHeight),
                            size = Size(singleBarWidth, fHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                cohortStats.forEach { stat ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stat.groupCode,
                            style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                            color = groupColorFor(stat.groupCode),
                        )
                        Text(
                            text = "♂${stat.maleCount} / ♀${stat.femaleCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(maleColor))
                    Spacer(Modifier.width(5.dp))
                    Text(strings.animalSex(AnimalSex.M), style = MaterialTheme.typography.labelSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(femaleColor))
                    Spacer(Modifier.width(5.dp))
                    Text(strings.animalSex(AnimalSex.F), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClinPathBiomarkerTrendCanvasChart(
    selectedBiomarker: ClinPathBiomarker,
    onSelectBiomarker: (ClinPathBiomarker) -> Unit,
    seriesList: List<BiomarkerTrendSeries>,
) {
    val strings = LocalStrings.current
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val refBandColor = LabSemanticColors.VerifiedGreen.copy(alpha = 0.14f)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("summary_biomarker_chart_card"),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Timeline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(strings.summaryBiomarkerChartTitle, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = strings.summaryBiomarkerChartSub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ClinPathBiomarker.entries.forEach { metric ->
                    FilterChip(
                        selected = selectedBiomarker == metric,
                        onClick = { onSelectBiomarker(metric) },
                        label = { Text(metric.code, style = LabMonoTextStyle) },
                        modifier = Modifier.testTag("summary_metric_chip_${metric.code}"),
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = String.format(
                    Locale.US,
                    strings.summaryNormalRangeFmt,
                    selectedBiomarker.normalMin.toString(),
                    selectedBiomarker.normalMax.toString(),
                    selectedBiomarker.unit,
                ),
                style = LabMonoTextStyle,
                color = LabSemanticColors.VerifiedGreen,
            )
            Spacer(Modifier.height(10.dp))

            val allPoints = seriesList.flatMap { it.points }
            if (allPoints.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = strings.summaryNoBiomarkerData,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                return@Column
            }

            val minDay = (allPoints.minOf { it.first }).toFloat()
            val maxDay = (allPoints.maxOf { it.first }).let { if (it.toFloat() <= minDay) minDay + 1f else it.toFloat() }
            val minVal = min(selectedBiomarker.normalMin, allPoints.minOf { it.second }) * 0.85
            val maxVal = max(selectedBiomarker.normalMax, allPoints.maxOf { it.second }) * 1.12
            val spanVal = (maxVal - minVal).coerceAtLeast(1.0)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                val w = size.width
                val h = size.height

                // Reference normal range shaded band
                val refTopY = h - (((selectedBiomarker.normalMax - minVal) / spanVal).toFloat() * h).coerceIn(0f, h)
                val refBottomY = h - (((selectedBiomarker.normalMin - minVal) / spanVal).toFloat() * h).coerceIn(0f, h)
                if (refBottomY > refTopY) {
                    drawRect(
                        color = refBandColor,
                        topLeft = Offset(0f, refTopY),
                        size = Size(w, refBottomY - refTopY),
                    )
                }

                for (i in 0..3) {
                    val y = h * (i / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                seriesList.forEach { series ->
                    val color = groupColorFor(series.groupCode)
                    val coords = series.points.map { (day, value) ->
                        val x = if (series.points.size == 1 && allPoints.map { it.first }.distinct().size == 1) {
                            w / 2f
                        } else {
                            ((day.toFloat() - minDay) / (maxDay - minDay)) * w
                        }
                        val y = h - (((value - minVal) / spanVal).toFloat() * h)
                        Offset(x, y)
                    }
                    if (coords.size >= 2) {
                        val path = Path()
                        coords.forEachIndexed { idx, pt ->
                            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                    coords.forEach { pt ->
                        drawCircle(color = color, radius = 5.dp.toPx(), center = pt)
                        drawCircle(color = Color.White, radius = 2.2.dp.toPx(), center = pt)
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Day ${minDay.toInt()}",
                    style = LabMonoTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Day ${maxDay.toInt()}",
                    style = LabMonoTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                seriesList.forEach { s ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(groupColorFor(s.groupCode)))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${s.groupCode} (${String.format(Locale.US, "%.1f", s.meanValue)} ${selectedBiomarker.unit})",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }
}
