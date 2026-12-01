package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ActiveStudyOverviewItem
import com.example.data.model.StudyOverviewSummary
import com.example.data.model.StudyPhaseCounts
import com.example.data.model.StudyStatus
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import com.example.ui.viewmodel.UiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyOverviewCard(
    overviewState: UiState<StudyOverviewSummary>,
    isMutating: Boolean = false,
    onOpenStudyDetail: (String) -> Unit,
    onNavigateToStudies: () -> Unit,
    onNavigateToGrouping: ((String) -> Unit)? = null,
    onLoadDemoStudy: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("study_overview_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Card Header with Firestore Live Badge and Studies CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Assessment,
                            contentDescription = strings.studyOverviewTitle,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = strings.studyOverviewTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        LiveFirestoreSyncPill(label = strings.studyOverviewLiveBadge)
                    }
                }

                val totalCount = (overviewState as? UiState.Success)?.data?.phaseCounts?.totalCount
                Surface(
                    onClick = onNavigateToStudies,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("study_overview_view_all_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (totalCount != null) "${strings.all} ($totalCount)" else strings.all,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = strings.newOrViewStudies,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            when (overviewState) {
                is UiState.Loading -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("study_overview_loading"),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp,
                            )
                            Text(
                                text = strings.studyOverviewLoading,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                is UiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LabSemanticColors.AlertRedBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("study_overview_error"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = LabSemanticColors.AlertRed,
                            )
                            Text(
                                text = String.format(Locale.US, strings.studyOverviewErrorFmt, overviewState.message),
                                style = MaterialTheme.typography.bodySmall,
                                color = LabSemanticColors.AlertRed,
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    val summary = overviewState.data
                    if (summary.activeStudies.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("study_overview_empty"),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = strings.studyOverviewEmptyTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = strings.studyOverviewEmptySub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (onLoadDemoStudy != null) {
                                        Button(
                                            onClick = onLoadDemoStudy,
                                            enabled = !isMutating,
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                        ) {
                                            Text(strings.loadDemoStudyBtn)
                                        }
                                    }
                                    FilledTonalButton(
                                        onClick = onNavigateToStudies,
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AddCircleOutline,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.newOrViewStudies)
                                    }
                                }
                            }
                        }
                    } else {
                        var selectedStudyId by remember {
                            mutableStateOf<String?>(null)
                        }
                        val focusedItem = summary.activeStudies.firstOrNull { it.study.id == selectedStudyId }
                            ?: summary.activeStudies.first()

                        // Global active study count, total active animals, and phase distribution strip
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = String.format(
                                    Locale.US,
                                    strings.studyOverviewActiveSummaryFmt,
                                    summary.phaseCounts.activeCount,
                                    summary.totalActiveAnimals,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            PhaseDistributionStrip(
                                phaseCounts = summary.phaseCounts,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("study_overview_phase_strip"),
                            )
                        }

                        // Switcher pills when multiple active studies exist
                        if (summary.activeStudies.size > 1) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                summary.activeStudies.forEach { item ->
                                    val isSelected = item.study.id == focusedItem.study.id
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedStudyId = item.study.id },
                                        label = {
                                            Text(
                                                text = "${item.study.studyCode} (${item.animalCount})",
                                                style = LabMonoTextStyle,
                                            )
                                        },
                                        modifier = Modifier.testTag("study_overview_chip_${item.study.studyCode}"),
                                    )
                                }
                            }
                        }

                        // Focused Active Study Card
                        FocusedActiveStudyPanel(
                            item = focusedItem,
                            onOpenStudyDetail = { onOpenStudyDetail(focusedItem.study.id) },
                            onNavigateToGrouping = onNavigateToGrouping?.let { callback ->
                                { callback(focusedItem.study.id) }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveFirestoreSyncPill(label: String) {
    Surface(
        color = LabSemanticColors.VerifiedGreenBg,
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(LabSemanticColors.VerifiedGreen),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = LabSemanticColors.VerifiedGreen,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhaseDistributionStrip(
    phaseCounts: StudyPhaseCounts,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val total = phaseCounts.totalCount.coerceAtLeast(1)
    val segments = listOf(
        Triple(StudyStatus.PROTOCOL, phaseCounts.protocolCount, LabSemanticColors.WarningAmber),
        Triple(StudyStatus.IN_LIFE, phaseCounts.inLifeCount, LabSemanticColors.InLifeCyan),
        Triple(StudyStatus.REPORTING, phaseCounts.reportingCount, LabSemanticColors.VerifiedGreen),
        Triple(StudyStatus.LOCKED, phaseCounts.lockedCount, LabSemanticColors.LockedSlate),
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            segments.forEach { (_, count, color) ->
                if (count > 0) {
                    Box(
                        modifier = Modifier
                            .weight(count.toFloat() / total.toFloat())
                            .height(7.dp)
                            .background(color),
                    )
                }
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            segments.forEach { (status, count, color) ->
                if (count > 0 || status != StudyStatus.LOCKED) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color),
                        )
                        Text(
                            text = "${strings.studyStatus(status)} $count",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FocusedActiveStudyPanel(
    item: ActiveStudyOverviewItem,
    onOpenStudyDetail: () -> Unit,
    onNavigateToGrouping: (() -> Unit)?,
) {
    val strings = LocalStrings.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("study_overview_focus_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Study code + Current Phase Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Biotech,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = item.study.studyCode,
                        style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StudyStatusBadge(status = item.currentPhase, qaSigned = item.study.qaSigned)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.study.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${item.study.species} · ${strings.studyType(item.study.parsedType)} · ${strings.glpStatus(item.study.parsedGlp)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Current Study Phase Stepper
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.studyOverviewCurrentPhaseLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = strings.studyStatus(item.currentPhase),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = phaseColor(item.currentPhase),
                        modifier = Modifier.testTag("study_overview_current_phase"),
                    )
                }
                StudyPhaseStepper(
                    currentPhase = item.currentPhase,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("study_overview_phase_stepper"),
                )
            }

            // Summary Metrics: Animal Count + Study Day Timeline + Records & Alerts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Animal Count Tile
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("study_overview_animal_count"),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Pets,
                                contentDescription = strings.studyOverviewAnimalCountLabel,
                                tint = LabSemanticColors.VerifiedGreen,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = strings.studyOverviewAnimalCountLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "${item.animalCount}",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = String.format(Locale.US, strings.studyOverviewCohortsFmt, item.cohortCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 3.dp),
                            )
                        }
                        Text(
                            text = String.format(
                                Locale.US,
                                strings.studyOverviewAnimalSplitFmt,
                                item.activeAnimalCount,
                                item.quarantineAnimalCount,
                                item.maleCount,
                                item.femaleCount,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Study Day Progress Tile
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("study_overview_timeline"),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = strings.studyOverviewDayProgressLabel,
                                tint = LabSemanticColors.InLifeCyan,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = strings.studyOverviewDayProgressLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = String.format(
                                Locale.US,
                                strings.studyOverviewDayRatioFmt,
                                item.currentStudyDay,
                                item.durationDays,
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        LinearProgressIndicator(
                            progress = { item.progressFraction },
                            color = LabSemanticColors.InLifeCyan,
                            trackColor = LabSemanticColors.InLifeCyanBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                    }
                }
            }

            // Records & Alerts Summary Bar
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("study_overview_records"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Science,
                            contentDescription = strings.studyOverviewRecordsLabel,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                strings.studyOverviewRecordsValueFmt,
                                item.inLifeRecordCount,
                                item.clinPathSampleCount,
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    StatusPill(
                        label = if (item.alertCount > 0) {
                            String.format(Locale.US, strings.studyOverviewAlertsFmt, item.alertCount)
                        } else {
                            strings.studyOverviewNoAlerts
                        },
                        containerColor = if (item.alertCount > 0) LabSemanticColors.AlertRedBg else LabSemanticColors.VerifiedGreenBg,
                        contentColor = if (item.alertCount > 0) LabSemanticColors.AlertRed else LabSemanticColors.VerifiedGreen,
                        icon = if (item.alertCount > 0) Icons.Filled.WarningAmber else Icons.Filled.CheckCircle,
                    )
                }
            }

            // Action Buttons Row (minHeight = 48.dp for accessibility)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (onNavigateToGrouping != null) {
                    OutlinedButton(
                        onClick = onNavigateToGrouping,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("study_overview_manage_groups_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(strings.studyOverviewManageGroupsBtn)
                    }
                }
                Button(
                    onClick = onOpenStudyDetail,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("study_overview_open_detail_button"),
                ) {
                    Text(strings.studyOverviewOpenDetailBtn)
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StudyPhaseStepper(
    currentPhase: StudyStatus,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val stages = listOf(
        StudyStatus.PROTOCOL,
        StudyStatus.IN_LIFE,
        StudyStatus.REPORTING,
        StudyStatus.LOCKED,
    )
    val activeIdx = stages.indexOf(currentPhase).coerceAtLeast(0)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        stages.forEachIndexed { index, stage ->
            val isCompleted = index < activeIdx
            val isCurrent = index == activeIdx
            val stageColor = phaseColor(stage)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (index == 0) Color.Transparent
                                else if (index <= activeIdx) stageColor.copy(alpha = 0.65f)
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .size(if (isCurrent) 24.dp else 18.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrent -> stageColor
                                    isCompleted -> stageColor.copy(alpha = 0.22f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = stageColor,
                                modifier = Modifier.size(12.dp),
                            )
                        } else if (isCurrent) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (index == stages.lastIndex) Color.Transparent
                                else if (index < activeIdx) stageColor.copy(alpha = 0.65f)
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.studyStatus(stage),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    ),
                    color = if (isCurrent) stageColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun phaseColor(status: StudyStatus): Color = when (status) {
    StudyStatus.PROTOCOL -> LabSemanticColors.WarningAmber
    StudyStatus.IN_LIFE -> LabSemanticColors.InLifeCyan
    StudyStatus.REPORTING -> LabSemanticColors.VerifiedGreen
    StudyStatus.LOCKED -> LabSemanticColors.LockedSlate
}
