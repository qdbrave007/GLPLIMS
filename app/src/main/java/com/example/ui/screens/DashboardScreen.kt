package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AnimalSubject
import com.example.data.model.AuditLog
import com.example.data.model.InLifeRecord
import com.example.data.model.LabProfile
import com.example.data.model.OrgRole
import com.example.data.model.Organization
import com.example.data.model.Study
import com.example.data.model.StudyOverviewHelper
import com.example.data.model.StudyOverviewSummary
import com.example.ui.adaptive.LocalAdaptiveSpec
import com.example.ui.components.BodyWeightTrendChart
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MetricKpiCard
import com.example.ui.components.StudyOverviewCard
import com.example.ui.components.StudyStatusBadge
import com.example.ui.components.formatTimestamp
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import com.example.ui.viewmodel.LimsDashboardMetrics
import com.example.ui.viewmodel.UiState
import java.util.Locale

@Composable
fun DashboardScreen(
    profileState: UiState<LabProfile?>,
    studiesState: UiState<List<Study>>,
    animalsState: UiState<List<AnimalSubject>>,
    inLifeState: UiState<List<InLifeRecord>>,
    auditLogsState: UiState<List<AuditLog>>,
    metrics: LimsDashboardMetrics,
    isMutating: Boolean,
    onLoadDemoStudy: () -> Unit,
    onNavigateToStudies: () -> Unit,
    onOpenStudyDetail: (String) -> Unit,
    onNavigateToInLife: () -> Unit,
    onNavigateToClinPath: () -> Unit,
    onNavigateToAudit: () -> Unit,
    onNavigateToGrouping: () -> Unit,
    onNavigateToAnimalEntry: () -> Unit,
    onNavigateToAnimalList: () -> Unit,
    onNavigateToVivarium3D: () -> Unit,
    onNavigateToSummaryAnalytics: () -> Unit = {},
    onNavigateToClinPathEntry: () -> Unit = onNavigateToClinPath,
    onNavigateToUserManual: () -> Unit = {},
    studyOverviewState: UiState<StudyOverviewSummary>? = null,
    onNavigateToGroupingForStudy: ((String) -> Unit)? = null,
    onNavigateToQrScanner: () -> Unit = {},
    activeOrganization: Organization? = null,
    activeOrgRole: OrgRole = OrgRole.ORG_OWNER,
    onNavigateToOrgManagement: () -> Unit = {},
) {
    val strings = LocalStrings.current
    val spec = LocalAdaptiveSpec.current
    val profile = (profileState as? UiState.Success)?.data
    val studies = (studiesState as? UiState.Success)?.data.orEmpty()
    val animals = (animalsState as? UiState.Success)?.data.orEmpty()
    val inLife = (inLifeState as? UiState.Success)?.data.orEmpty()
    val auditLogs = (auditLogsState as? UiState.Success)?.data.orEmpty()
    val resolvedOverviewState = remember(studyOverviewState, studiesState, animalsState, inLifeState) {
        studyOverviewState ?: when {
            studiesState is UiState.Error -> UiState.Error(studiesState.message)
            studiesState is UiState.Loading -> UiState.Loading
            else -> UiState.Success(
                StudyOverviewHelper.compute(
                    studies = studies,
                    animals = animals,
                    inLifeRecords = inLife,
                    clinPathSamples = emptyList(),
                )
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(spec.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hero Banner Workbench Header
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_lab_hero_1794927632975),
                        contentDescription = strings.workbenchBadge,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        LabSemanticColors.HeroDeepBg.copy(alpha = 0.94f),
                                        LabSemanticColors.HeroDeepBg.copy(alpha = 0.65f),
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = Color(0xFF22D3EE).copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = strings.workbenchBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA5F3FC),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            Surface(
                                onClick = onNavigateToUserManual,
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.testTag("hero_user_manual_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = strings.quickUserManualTitle,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = strings.quickUserManualTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                        Column {
                            Text(
                                text = profile?.displayName ?: strings.defaultResearcher,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                            Text(
                                text = "${profile?.roleTitle ?: strings.defaultRole} · ${profile?.department ?: strings.defaultDept}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFCBD5E1),
                            )
                            if (activeOrganization != null) {
                                Spacer(Modifier.height(6.dp))
                                Surface(
                                    onClick = onNavigateToOrgManagement,
                                    color = Color(0xFF0EA5E9).copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier.testTag("dashboard_org_badge"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Business,
                                            contentDescription = strings.orgConsoleTitle,
                                            tint = Color(0xFFE0F2FE),
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "${activeOrganization.name} · ${strings.orgRoleLabel(activeOrgRole)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (activeOrganization == null) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_setup_org_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.orgNoOrgPromptTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = strings.orgNoOrgPromptSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        FilledTonalButton(
                            onClick = onNavigateToOrgManagement,
                            modifier = Modifier.testTag("dashboard_open_org_btn"),
                        ) {
                            Icon(Icons.Filled.Business, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(strings.orgOpenConsoleBtn, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Demo Data Quick-Init Banner when workspace is empty
        if (studiesState is UiState.Success && studies.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = strings.demoSeedTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = strings.demoSeedDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f),
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onLoadDemoStudy,
                                enabled = !isMutating,
                                modifier = Modifier.testTag("load_demo_study_button"),
                            ) {
                                if (isMutating) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(strings.loadDemoStudyBtn)
                            }
                            FilledTonalButton(onClick = onNavigateToStudies) {
                                Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.createManuallyBtn)
                            }
                        }
                    }
                }
            }
        }

        // Active Study Overview Card (Live Firestore Stats: Active Studies, Current Phase, Animal Count)
        item {
            StudyOverviewCard(
                overviewState = resolvedOverviewState,
                isMutating = isMutating,
                onOpenStudyDetail = onOpenStudyDetail,
                onNavigateToStudies = onNavigateToStudies,
                onNavigateToGrouping = onNavigateToGroupingForStudy ?: { _ -> onNavigateToGrouping() },
                onLoadDemoStudy = onLoadDemoStudy,
            )
        }

        // Responsive KPI Strip (2x2 on mobile/medium, 4x1 on Expanded/iPad Pro)
        item {
            if (spec.kpiColumns >= 4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricKpiCard(
                        title = strings.kpiActiveStudies,
                        value = "${metrics.activeStudies}",
                        subtitle = String.format(Locale.US, strings.kpiTotalStudiesFmt, metrics.totalStudies),
                        accentColor = LabSemanticColors.InLifeCyan,
                        icon = Icons.Filled.Biotech,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToStudies() },
                    )
                    MetricKpiCard(
                        title = strings.kpiActiveAnimals,
                        value = "${metrics.activeAnimals}",
                        subtitle = String.format(Locale.US, strings.kpiTotalAnimalsFmt, metrics.totalAnimals),
                        accentColor = LabSemanticColors.VerifiedGreen,
                        icon = Icons.Filled.Pets,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToAnimalList() }
                            .testTag("kpi_active_animals"),
                    )
                    MetricKpiCard(
                        title = strings.kpiPendingESign,
                        value = "${metrics.pendingSignOffs}",
                        subtitle = strings.kpiPendingESignSub,
                        accentColor = LabSemanticColors.WarningAmber,
                        icon = Icons.Filled.VerifiedUser,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToAudit() },
                    )
                    MetricKpiCard(
                        title = strings.kpiAlerts,
                        value = "${metrics.alertCount}",
                        subtitle = strings.kpiAlertsSub,
                        accentColor = if (metrics.alertCount > 0) LabSemanticColors.AlertRed else LabSemanticColors.LockedSlate,
                        icon = Icons.Filled.WarningAmber,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToInLife() },
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MetricKpiCard(
                            title = strings.kpiActiveStudies,
                            value = "${metrics.activeStudies}",
                            subtitle = String.format(Locale.US, strings.kpiTotalStudiesFmt, metrics.totalStudies),
                            accentColor = LabSemanticColors.InLifeCyan,
                            icon = Icons.Filled.Biotech,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigateToStudies() },
                        )
                        MetricKpiCard(
                            title = strings.kpiActiveAnimals,
                            value = "${metrics.activeAnimals}",
                            subtitle = String.format(Locale.US, strings.kpiTotalAnimalsFmt, metrics.totalAnimals),
                            accentColor = LabSemanticColors.VerifiedGreen,
                            icon = Icons.Filled.Pets,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigateToAnimalList() }
                                .testTag("kpi_active_animals"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MetricKpiCard(
                            title = strings.kpiPendingESign,
                            value = "${metrics.pendingSignOffs}",
                            subtitle = strings.kpiPendingESignSub,
                            accentColor = LabSemanticColors.WarningAmber,
                            icon = Icons.Filled.VerifiedUser,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigateToAudit() },
                        )
                        MetricKpiCard(
                            title = strings.kpiAlerts,
                            value = "${metrics.alertCount}",
                            subtitle = strings.kpiAlertsSub,
                            accentColor = if (metrics.alertCount > 0) LabSemanticColors.AlertRed else LabSemanticColors.LockedSlate,
                            icon = Icons.Filled.WarningAmber,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigateToInLife() },
                        )
                    }
                }
            }
        }

        // Cage-Side Quick Operations + Featured 3D Vivarium Entry
        item {
            Text(
                text = strings.quickOpsTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (spec.isMediumOrWider) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FeaturedActionCard(
                            title = strings.quickVivariumTitle,
                            subtitle = strings.quickVivariumSub,
                            icon = Icons.Filled.ViewInAr,
                            iconBgColor = LabSemanticColors.InLifeCyan.copy(alpha = 0.18f),
                            iconTint = LabSemanticColors.InLifeCyan,
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                            onClick = onNavigateToVivarium3D,
                            modifier = Modifier.weight(1f).testTag("quick_vivarium_3d"),
                        )
                        FeaturedActionCard(
                            title = strings.quickSummaryAnalyticsTitle,
                            subtitle = strings.summaryScreenSubtitle,
                            icon = Icons.Filled.BarChart,
                            iconBgColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            iconTint = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            onClick = onNavigateToSummaryAnalytics,
                            modifier = Modifier.weight(1f).testTag("quick_summary_analytics"),
                        )
                        FeaturedActionCard(
                            title = strings.quickQrScannerTitle,
                            subtitle = strings.quickQrScannerSub,
                            icon = Icons.Filled.QrCodeScanner,
                            iconBgColor = LabSemanticColors.VerifiedGreen.copy(alpha = 0.16f),
                            iconTint = LabSemanticColors.VerifiedGreen,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                            onClick = onNavigateToQrScanner,
                            modifier = Modifier.weight(1f).testTag("quick_qr_scanner"),
                        )
                    }
                } else {
                    FeaturedActionCard(
                        title = strings.quickVivariumTitle,
                        subtitle = strings.quickVivariumSub,
                        icon = Icons.Filled.ViewInAr,
                        iconBgColor = LabSemanticColors.InLifeCyan.copy(alpha = 0.18f),
                        iconTint = LabSemanticColors.InLifeCyan,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        onClick = onNavigateToVivarium3D,
                        modifier = Modifier.fillMaxWidth().testTag("quick_vivarium_3d"),
                    )
                    FeaturedActionCard(
                        title = strings.quickSummaryAnalyticsTitle,
                        subtitle = strings.summaryScreenSubtitle,
                        icon = Icons.Filled.BarChart,
                        iconBgColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        iconTint = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        onClick = onNavigateToSummaryAnalytics,
                        modifier = Modifier.fillMaxWidth().testTag("quick_summary_analytics"),
                    )
                    FeaturedActionCard(
                        title = strings.quickQrScannerTitle,
                        subtitle = strings.quickQrScannerSub,
                        icon = Icons.Filled.QrCodeScanner,
                        iconBgColor = LabSemanticColors.VerifiedGreen.copy(alpha = 0.16f),
                        iconTint = LabSemanticColors.VerifiedGreen,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                        onClick = onNavigateToQrScanner,
                        modifier = Modifier.fillMaxWidth().testTag("quick_qr_scanner"),
                    )
                }

                val quickTiles = listOf(
                    DashboardQuickTileSpec(
                        title = strings.quickAnimalListTitle,
                        subtitle = strings.quickAnimalListSub,
                        icon = Icons.Filled.Pets,
                        color = LabSemanticColors.InLifeCyan,
                        tag = "quick_animal_list",
                        onClick = onNavigateToAnimalList,
                    ),
                    DashboardQuickTileSpec(
                        title = strings.quickAnimalEntryTitle,
                        subtitle = strings.quickAnimalEntrySub,
                        icon = Icons.Filled.AddCircleOutline,
                        color = MaterialTheme.colorScheme.primary,
                        tag = "quick_animal_entry",
                        onClick = onNavigateToAnimalEntry,
                    ),
                    DashboardQuickTileSpec(
                        title = strings.quickGroupingTitle,
                        subtitle = strings.quickGroupingSub,
                        icon = Icons.Filled.Groups,
                        color = LabSemanticColors.VerifiedGreen,
                        tag = "quick_animal_grouping",
                        onClick = onNavigateToGrouping,
                    ),
                    DashboardQuickTileSpec(
                        title = strings.quickWeightTitle,
                        subtitle = strings.quickWeightSub,
                        icon = Icons.Filled.MonitorWeight,
                        color = MaterialTheme.colorScheme.primary,
                        tag = "quick_body_weight",
                        onClick = onNavigateToInLife,
                    ),
                    DashboardQuickTileSpec(
                        title = strings.quickObsTitle,
                        subtitle = strings.quickObsSub,
                        icon = Icons.Filled.Visibility,
                        color = LabSemanticColors.WarningAmber,
                        tag = "quick_clin_obs",
                        onClick = onNavigateToInLife,
                    ),
                    DashboardQuickTileSpec(
                        title = strings.quickClinPathEntryTitle,
                        subtitle = strings.quickClinPathEntrySub,
                        icon = Icons.Filled.Science,
                        color = MaterialTheme.colorScheme.secondary,
                        tag = "quick_clin_path",
                        onClick = onNavigateToClinPathEntry,
                    ),
                    DashboardQuickTileSpec(
                        title = strings.quickOrgTitle,
                        subtitle = strings.quickOrgSub,
                        icon = Icons.Filled.Business,
                        color = MaterialTheme.colorScheme.tertiary,
                        tag = "quick_org_management",
                        onClick = onNavigateToOrgManagement,
                    ),
                )
                val cols = spec.quickActionColumns
                quickTiles.chunked(cols).forEach { rowTiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowTiles.forEach { item ->
                            QuickActionTile(
                                title = item.title,
                                subtitle = item.subtitle,
                                icon = item.icon,
                                color = item.color,
                                onClick = item.onClick,
                                modifier = Modifier.weight(1f).testTag(item.tag),
                            )
                        }
                        repeat(cols - rowTiles.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                Surface(
                    onClick = onNavigateToUserManual,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_user_manual"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = strings.openUserManualBtn,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.openUserManualBtn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = strings.userManualSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Mean Body Weight Chart across all active records
        if (inLife.isNotEmpty()) {
            item {
                BodyWeightTrendChart(records = inLife)
            }
        }

        // Active Studies Overview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.recentStudiesTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "${strings.all} (${studies.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onNavigateToStudies() },
                )
            }
        }

        if (studies.isEmpty() && studiesState is UiState.Success) {
            item {
                EmptyStateView(
                    title = strings.emptyStudiesTitle,
                    subtitle = strings.emptyStudiesSub,
                    actionLabel = strings.newOrViewStudies,
                    onAction = onNavigateToStudies,
                )
            }
        } else if (spec.isTwoPane) {
            val studyRows = studies.take(4).chunked(2)
            items(studyRows, key = { row -> "dash_study_row_" + row.joinToString("_") { it.id } }) { rowStudies ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowStudies.forEach { study ->
                        val studyAnimalCount = animals.count { it.studyId == study.id }
                        DashboardStudyCard(
                            study = study,
                            studyAnimalCount = studyAnimalCount,
                            onClick = { onOpenStudyDetail(study.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowStudies.size < 2) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(studies.take(3), key = { it.id }) { study ->
                val studyAnimalCount = animals.count { it.studyId == study.id }
                DashboardStudyCard(
                    study = study,
                    studyAnimalCount = studyAnimalCount,
                    onClick = { onOpenStudyDetail(study.id) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Recent Audit Trail Snapshot
        if (auditLogs.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.recentAuditTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = strings.auditCenterLink,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { onNavigateToAudit() },
                    )
                }
            }
            if (spec.isTwoPane) {
                val auditRows = auditLogs.take(4).chunked(2)
                items(auditRows, key = { row -> "dash_audit_row_" + row.joinToString("_") { it.id } }) { rowLogs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowLogs.forEach { log ->
                            DashboardAuditCard(
                                log = log,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowLogs.size < 2) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(auditLogs.take(3), key = { it.id }) { log ->
                    DashboardAuditCard(
                        log = log,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

private data class DashboardQuickTileSpec(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val tag: String,
    val onClick: () -> Unit,
)

@Composable
private fun FeaturedActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        tonalElevation = 1.dp,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun DashboardStudyCard(
    study: Study,
    studyAnimalCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = study.studyCode,
                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                StudyStatusBadge(status = study.parsedStatus, qaSigned = study.qaSigned)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = study.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = String.format(
                        Locale.US,
                        strings.studyCardMetaFmt,
                        study.species,
                        strings.studyType(study.parsedType),
                        studyAnimalCount,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = strings.openStudyDetailCd,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun DashboardAuditCard(
    log: AuditLog,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${strings.auditAction(log.parsedAction)} · ${log.entityLabel}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = log.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatTimestamp(log.createdAt),
                style = LabMonoTextStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
