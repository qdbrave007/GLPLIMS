package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AnimalGroupAssignment
import com.example.data.model.AnimalSex
import com.example.data.model.AnimalStatus
import com.example.data.model.AnimalSubject
import com.example.data.model.CohortGroupHelper
import com.example.data.model.ESignVerifyResult
import com.example.data.model.Study
import com.example.data.model.StudyStatus
import com.example.ui.components.ESignDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import com.example.ui.components.StudyStatusBadge
import com.example.ui.components.groupColorFor
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import java.util.Locale
import kotlin.math.roundToInt

private data class CohortSpec(
    val groupCode: String,
    val label: String,
    val doseMgKg: Double,
    val isControl: Boolean,
)

private data class CohortLiveStats(
    val spec: CohortSpec,
    val animals: List<AnimalSubject>,
    val maleCount: Int,
    val femaleCount: Int,
    val meanWeightG: Double,
    val shareFraction: Float,
)

private sealed interface AssignmentTarget {
    data class Single(val animal: AnimalSubject) : AssignmentTarget
    data class Batch(val animals: List<AnimalSubject>) : AssignmentTarget
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnimalGroupingScreen(
    studies: List<Study>,
    animals: List<AnimalSubject>,
    initialStudyId: String?,
    isMutating: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onAssignAnimalGroup: (AnimalSubject, String, String, Double, String, String) -> Unit,
    onBatchAssignGroups: (List<AnimalGroupAssignment>, String) -> Unit,
    onAutoBalanceGroups: (Study, List<AnimalSubject>, String) -> Unit,
    onAddStudyDoseGroup: (Study, String, String) -> Unit,
    onOpenAnimalEntry: (String?) -> Unit,
    onGoToStudies: () -> Unit,
    operatorName: String = "",
    operatorId: String = "",
    expectedUsernameHint: String = "",
    needsPasswordSetup: Boolean = false,
    onAuthenticateESign: (suspend (String, String, String) -> ESignVerifyResult)? = null,
    onUpdateStudyDoseGroup: (Study, String, String, Double, List<AnimalSubject>, String) -> Unit = { _, _, _, _, _, _ -> },
    onRemoveStudyDoseGroup: (Study, String, String?, String?, Double?, List<AnimalSubject>, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onSignOffCohortPlan: (Study, Boolean, String, String, String) -> Unit = { _, _, _, _, _ -> },
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current

    var selectedStudyId by remember(studies, initialStudyId) {
        val validInitial = initialStudyId?.takeIf { id -> studies.any { it.id == id } }
        mutableStateOf(validInitial ?: studies.firstOrNull()?.id)
    }
    val selectedStudy = remember(studies, selectedStudyId) {
        studies.firstOrNull { it.id == selectedStudyId } ?: studies.firstOrNull()
    }

    var filterGroupCode by remember(selectedStudy?.id) { mutableStateOf<String?>(null) }
    var searchQuery by remember(selectedStudy?.id) { mutableStateOf("") }
    var filterSex by remember(selectedStudy?.id) { mutableStateOf<AnimalSex?>(null) }
    var filterQuarantineOnly by remember(selectedStudy?.id) { mutableStateOf(false) }
    var selectedAnimalIds by remember(selectedStudy?.id) { mutableStateOf(setOf<String>()) }
    var showAddGroupDialog by remember { mutableStateOf(false) }
    var editingCohort by remember { mutableStateOf<CohortLiveStats?>(null) }
    var removingCohort by remember { mutableStateOf<CohortLiveStats?>(null) }
    var showAutoBalanceDialog by remember { mutableStateOf(false) }
    var showESignCohortDialog by remember { mutableStateOf(false) }
    var assignmentTarget by remember { mutableStateOf<AssignmentTarget?>(null) }

    val studyAnimals = remember(animals, selectedStudy?.id) {
        if (selectedStudy == null) emptyList()
        else animals.filter { it.studyId == selectedStudy.id }
    }

    // Keep multi-selection synchronized with live animals in this study
    LaunchedEffect(studyAnimals) {
        val validIds = studyAnimals.map { it.id }.toSet()
        selectedAnimalIds = selectedAnimalIds.intersect(validIds)
    }

    val cohortSpecs = remember(selectedStudy?.id, selectedStudy?.doseGroupLabels, strings.isEnglish) {
        val labels = selectedStudy?.doseGroupLabels.orEmpty().ifEmpty {
            listOf(if (strings.isEnglish) "G1: Vehicle Control (0 mg/kg)" else "G1: 溶媒对照组 (0 mg/kg)")
        }
        labels.mapIndexed { idx, label ->
            val code = CohortGroupHelper.extractGroupCode(label, idx)
            val dose = CohortGroupHelper.extractDoseMgKg(label)
            CohortSpec(
                groupCode = code,
                label = label,
                doseMgKg = dose,
                isControl = CohortGroupHelper.isControlGroup(label, dose),
            )
        }
    }

    val cohortStats = remember(cohortSpecs, studyAnimals) {
        val total = studyAnimals.size.coerceAtLeast(1)
        cohortSpecs.map { spec ->
            val members = studyAnimals.filter { it.groupCode.equals(spec.groupCode, ignoreCase = true) }
            CohortLiveStats(
                spec = spec,
                animals = members,
                maleCount = members.count { it.parsedSex == AnimalSex.M },
                femaleCount = members.count { it.parsedSex == AnimalSex.F },
                meanWeightG = if (members.isNotEmpty()) members.map { it.latestWeightG }.average() else 0.0,
                shareFraction = members.size.toFloat() / total.toFloat(),
            )
        }
    }

    val unlistedAnimals = remember(cohortSpecs, studyAnimals) {
        val knownCodes = cohortSpecs.map { it.groupCode.uppercase() }.toSet()
        studyAnimals.filter { it.groupCode.uppercase() !in knownCodes }
    }

    val displayedAnimals = remember(
        studyAnimals,
        filterGroupCode,
        unlistedAnimals,
        searchQuery,
        filterSex,
        filterQuarantineOnly,
    ) {
        val byGroup = when (val filter = filterGroupCode) {
            null -> studyAnimals
            "__UNLISTED__" -> unlistedAnimals
            else -> studyAnimals.filter { it.groupCode.equals(filter, ignoreCase = true) }
        }
        val query = searchQuery.trim()
        byGroup.filter { animal ->
            val matchesQuery = query.isEmpty() ||
                animal.animalCode.contains(query, ignoreCase = true) ||
                animal.cageId.contains(query, ignoreCase = true) ||
                animal.rfidTag.contains(query, ignoreCase = true) ||
                animal.species.contains(query, ignoreCase = true) ||
                animal.strain.contains(query, ignoreCase = true) ||
                animal.groupLabel.contains(query, ignoreCase = true)
            val matchesSex = filterSex == null || animal.parsedSex == filterSex
            val matchesQuar = !filterQuarantineOnly || animal.parsedStatus == AnimalStatus.QUARANTINE
            matchesQuery && matchesSex && matchesQuar
        }
    }

    val isLocked = selectedStudy?.parsedStatus == StudyStatus.LOCKED

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.groupingScreenTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.groupingScreenSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("grouping_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backToPreviousCd,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (studies.isEmpty() || selectedStudy == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
            ) {
                EmptyStateView(
                    title = strings.groupingNoStudiesTitle,
                    subtitle = strings.groupingNoStudiesSub,
                    actionLabel = strings.goToStudiesBtn,
                    onAction = onGoToStudies,
                )
            }
            return@Scaffold
        }

        val totalMale = studyAnimals.count { it.parsedSex == AnimalSex.M }
        val totalFemale = studyAnimals.count { it.parsedSex == AnimalSex.F }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("grouping_lazy_column"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Study Selector Chips
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    studies.forEach { study ->
                        FilterChip(
                            selected = study.id == selectedStudy.id,
                            onClick = {
                                selectedStudyId = study.id
                                filterGroupCode = null
                                selectedAnimalIds = emptySet()
                            },
                            label = {
                                Text(
                                    text = study.studyCode,
                                    style = LabMonoTextStyle,
                                )
                            },
                            modifier = Modifier.testTag("grouping_study_chip_${study.studyCode}"),
                        )
                    }
                }
            }

            // Study Overview & Total Count Strip
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = selectedStudy.studyCode,
                                style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            StudyStatusBadge(status = selectedStudy.parsedStatus, qaSigned = selectedStudy.qaSigned)
                        }
                        Text(
                            text = selectedStudy.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPill(
                                label = String.format(
                                    Locale.US,
                                    strings.groupingSummaryTitleFmt,
                                    studyAnimals.size,
                                    cohortStats.size,
                                ),
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                icon = Icons.Filled.Groups,
                            )
                            Text(
                                text = String.format(Locale.US, strings.groupingSexRatioFmt, totalMale, totalFemale),
                                style = LabMonoTextStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (isLocked) {
                            Surface(
                                color = LabSemanticColors.LockedSlateBg,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = LabSemanticColors.LockedSlate,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = strings.studyLockedBanner,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LabSemanticColors.LockedSlate,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Real-Time Cohort Statistics Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.doseCohortsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        FilterChip(
                            selected = filterGroupCode == null,
                            onClick = { filterGroupCode = null },
                            label = {
                                Text("${strings.groupingAllGroupsChip} (${studyAnimals.size})")
                            },
                            modifier = Modifier.testTag("cohort_filter_ALL"),
                        )
                    }

                    cohortStats.forEach { stat ->
                        CohortStatCard(
                            stat = stat,
                            selected = filterGroupCode.equals(stat.spec.groupCode, ignoreCase = true),
                            canEdit = !isLocked,
                            canRemove = !isLocked && cohortStats.size > 1,
                            onEdit = { editingCohort = stat },
                            onRemove = { removingCohort = stat },
                            onClick = {
                                filterGroupCode = if (filterGroupCode.equals(stat.spec.groupCode, ignoreCase = true)) {
                                    null
                                } else {
                                    stat.spec.groupCode
                                }
                            },
                        )
                    }

                    if (unlistedAnimals.isNotEmpty()) {
                        val unlistedStat = CohortLiveStats(
                            spec = CohortSpec(
                                groupCode = "__UNLISTED__",
                                label = strings.groupingOtherBucket,
                                doseMgKg = 0.0,
                                isControl = false,
                            ),
                            animals = unlistedAnimals,
                            maleCount = unlistedAnimals.count { it.parsedSex == AnimalSex.M },
                            femaleCount = unlistedAnimals.count { it.parsedSex == AnimalSex.F },
                            meanWeightG = unlistedAnimals.map { it.latestWeightG }.average(),
                            shareFraction = unlistedAnimals.size.toFloat() / studyAnimals.size.coerceAtLeast(1).toFloat(),
                        )
                        CohortStatCard(
                            stat = unlistedStat,
                            selected = filterGroupCode == "__UNLISTED__",
                            canEdit = false,
                            canRemove = false,
                            onEdit = {},
                            onRemove = {},
                            onClick = {
                                filterGroupCode = if (filterGroupCode == "__UNLISTED__") null else "__UNLISTED__"
                            },
                        )
                    }
                }
            }

            // Action Toolbar: Add Group, Auto-Balance, Enroll & E-Sign Cohort Plan
            if (!isLocked) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FilledTonalButton(
                                onClick = { showAddGroupDialog = true },
                                enabled = !isMutating && selectedStudy.doseGroupLabels.size < 8,
                                modifier = Modifier.testTag("add_group_button"),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.addDoseGroupBtn)
                            }
                            OutlinedButton(
                                onClick = { showAutoBalanceDialog = true },
                                enabled = !isMutating && studyAnimals.isNotEmpty() && cohortSpecs.size >= 2,
                                modifier = Modifier.testTag("auto_balance_groups_button"),
                            ) {
                                Icon(Icons.Filled.Balance, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.autoBalanceBtn)
                            }
                            OutlinedButton(
                                onClick = { onOpenAnimalEntry(selectedStudy.id) },
                                enabled = !isMutating,
                                modifier = Modifier.testTag("open_animal_entry_from_grouping"),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.animalEntryNavBtn)
                            }
                            if (!selectedStudy.qaSigned && studyAnimals.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { showESignCohortDialog = true },
                                    enabled = !isMutating,
                                    modifier = Modifier.testTag("esign_cohort_plan_button"),
                                ) {
                                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.eSignCohortPlanBtn)
                                }
                            }
                        }
                        if (selectedStudy.doseGroupLabels.size >= 8) {
                            Text(
                                text = strings.maxGroupsReachedHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Roster Header + Search/Sex/Status Filters + Select All + Batch Action Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${strings.animalRosterTitle} (${displayedAnimals.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        if (!isLocked && displayedAnimals.isNotEmpty()) {
                            val allSelected = displayedAnimals.all { it.id in selectedAnimalIds }
                            TextButton(
                                onClick = {
                                    selectedAnimalIds = if (allSelected) {
                                        selectedAnimalIds - displayedAnimals.map { it.id }.toSet()
                                    } else {
                                        selectedAnimalIds + displayedAnimals.map { it.id }.toSet()
                                    }
                                },
                                modifier = Modifier.testTag("select_all_animals_button"),
                            ) {
                                Text(if (allSelected) strings.clearSelectionLabel else strings.selectAllLabel)
                            }
                        }
                    }

                    if (studyAnimals.isNotEmpty()) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Clear, contentDescription = strings.groupingClearFilterBtn)
                                    }
                                }
                            },
                            placeholder = { Text(strings.groupingSearchHint) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("grouping_search_input"),
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            FilterChip(
                                selected = filterSex == null && !filterQuarantineOnly,
                                onClick = {
                                    filterSex = null
                                    filterQuarantineOnly = false
                                },
                                label = { Text(strings.groupingFilterAllSex) },
                                modifier = Modifier.testTag("grouping_filter_all_sex"),
                            )
                            FilterChip(
                                selected = filterSex == AnimalSex.M,
                                onClick = {
                                    filterSex = if (filterSex == AnimalSex.M) null else AnimalSex.M
                                },
                                label = { Text(strings.animalSex(AnimalSex.M)) },
                                modifier = Modifier.testTag("grouping_filter_sex_M"),
                            )
                            FilterChip(
                                selected = filterSex == AnimalSex.F,
                                onClick = {
                                    filterSex = if (filterSex == AnimalSex.F) null else AnimalSex.F
                                },
                                label = { Text(strings.animalSex(AnimalSex.F)) },
                                modifier = Modifier.testTag("grouping_filter_sex_F"),
                            )
                            val hasQuarantine = studyAnimals.any { it.parsedStatus == AnimalStatus.QUARANTINE }
                            if (hasQuarantine) {
                                FilterChip(
                                    selected = filterQuarantineOnly,
                                    onClick = { filterQuarantineOnly = !filterQuarantineOnly },
                                    label = { Text(strings.groupingFilterQuarantine) },
                                    modifier = Modifier.testTag("grouping_filter_quarantine"),
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = !isLocked && selectedAnimalIds.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = String.format(Locale.US, strings.selectedCountFmt, selectedAnimalIds.size),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Button(
                                    onClick = {
                                        val chosen = studyAnimals.filter { it.id in selectedAnimalIds }
                                        if (chosen.isNotEmpty()) {
                                            assignmentTarget = AssignmentTarget.Batch(chosen)
                                        }
                                    },
                                    enabled = !isMutating,
                                    modifier = Modifier.testTag("batch_assign_button"),
                                ) {
                                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.batchAssignBtn)
                                }
                            }
                        }
                    }
                }
            }

            if (displayedAnimals.isEmpty()) {
                item {
                    val hasActiveFilters = filterGroupCode != null || searchQuery.isNotBlank() ||
                        filterSex != null || filterQuarantineOnly
                    if (studyAnimals.isNotEmpty() && hasActiveFilters) {
                        EmptyStateView(
                            title = strings.groupingNoMatchTitle,
                            subtitle = strings.groupingNoMatchSub,
                            actionLabel = strings.groupingClearFilterBtn,
                            onAction = {
                                filterGroupCode = null
                                searchQuery = ""
                                filterSex = null
                                filterQuarantineOnly = false
                            },
                        )
                    } else {
                        EmptyStateView(
                            title = strings.emptyAnimalsTitle,
                            subtitle = strings.emptyAnimalsSub,
                        )
                    }
                }
            } else {
                items(displayedAnimals, key = { it.id }) { animal ->
                    val isSelected = animal.id in selectedAnimalIds
                    val groupColor = groupColorFor(animal.groupCode)
                    val isControl = CohortGroupHelper.isControlGroup(animal.groupLabel, animal.doseLevelMgKg)

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                        ),
                        border = if (isSelected) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grouping_animal_card_${animal.animalCode}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!isLocked) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        selectedAnimalIds = if (checked) {
                                            selectedAnimalIds + animal.id
                                        } else {
                                            selectedAnimalIds - animal.id
                                        }
                                    },
                                    modifier = Modifier.testTag("select_animal_${animal.animalCode}"),
                                )
                            } else {
                                Spacer(Modifier.width(6.dp))
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(groupColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = animal.groupCode,
                                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                    color = groupColor,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "${animal.animalCode} · ${strings.animalSex(animal.parsedSex)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    StatusPill(
                                        label = if (isControl) strings.cohortRoleControl else strings.cohortRoleDosing,
                                        containerColor = if (isControl) {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        },
                                        contentColor = if (isControl) {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        },
                                    )
                                }
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        strings.entrySpeciesStrainDobFmt,
                                        animal.species.ifBlank { selectedStudy.species },
                                        animal.strain.ifBlank { selectedStudy.strain },
                                        animal.birthDate.ifBlank { "-" },
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = String.format(Locale.US, strings.currentGroupLabelFmt, animal.groupLabel),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        strings.groupingAnimalMetaFmt,
                                        animal.cageId,
                                        animal.latestWeightG,
                                        animal.doseLevelMgKg.toString(),
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            if (!isLocked) {
                                FilledTonalButton(
                                    onClick = { assignmentTarget = AssignmentTarget.Single(animal) },
                                    enabled = !isMutating,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("assign_animal_group_${animal.animalCode}"),
                                ) {
                                    Text(strings.assignGroupBtn, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddGroupDialog && selectedStudy != null) {
        AddCohortGroupDialog(
            study = selectedStudy,
            isMutating = isMutating,
            onDismiss = { showAddGroupDialog = false },
            onConfirm = { newLabel, reason ->
                onAddStudyDoseGroup(selectedStudy, newLabel, reason)
                showAddGroupDialog = false
            },
        )
    }

    editingCohort?.let { stat ->
        if (selectedStudy != null) {
            EditCohortGroupDialog(
                study = selectedStudy,
                stat = stat,
                isMutating = isMutating,
                onDismiss = { editingCohort = null },
                onConfirm = { newLabel, newDoseMgKg, reason ->
                    onUpdateStudyDoseGroup(
                        selectedStudy,
                        stat.spec.groupCode,
                        newLabel,
                        newDoseMgKg,
                        studyAnimals,
                        reason,
                    )
                    editingCohort = null
                },
            )
        }
    }

    removingCohort?.let { stat ->
        if (selectedStudy != null) {
            RemoveCohortGroupDialog(
                study = selectedStudy,
                stat = stat,
                remainingCohorts = cohortStats.filter {
                    !it.spec.groupCode.equals(stat.spec.groupCode, ignoreCase = true)
                },
                isMutating = isMutating,
                onDismiss = { removingCohort = null },
                onConfirm = { targetSpec, reason ->
                    onRemoveStudyDoseGroup(
                        selectedStudy,
                        stat.spec.groupCode,
                        targetSpec?.groupCode,
                        targetSpec?.label,
                        targetSpec?.doseMgKg,
                        stat.animals,
                        reason,
                    )
                    if (filterGroupCode.equals(stat.spec.groupCode, ignoreCase = true)) {
                        filterGroupCode = null
                    }
                    removingCohort = null
                },
            )
        }
    }

    if (showAutoBalanceDialog && selectedStudy != null) {
        AutoBalanceDialog(
            study = selectedStudy,
            animalCount = studyAnimals.size,
            groupCount = cohortSpecs.size,
            isMutating = isMutating,
            onDismiss = { showAutoBalanceDialog = false },
            onConfirm = { reason ->
                onAutoBalanceGroups(selectedStudy, studyAnimals, reason)
                selectedAnimalIds = emptySet()
                showAutoBalanceDialog = false
            },
        )
    }

    if (showESignCohortDialog && selectedStudy != null) {
        ESignDialog(
            targetTitle = "${selectedStudy.studyCode} · ${strings.doseCohortsTitle}",
            allowLockOption = true,
            signerName = operatorName,
            signerId = operatorId,
            operationSummary = String.format(
                Locale.US,
                strings.eSignCohortSummaryFmt,
                selectedStudy.studyCode,
                cohortStats.size,
                studyAnimals.size,
            ),
            expectedUsernameHint = expectedUsernameHint,
            needsPasswordSetup = needsPasswordSetup,
            onAuthenticate = onAuthenticateESign,
            onDismiss = { showESignCohortDialog = false },
            onConfirm = { verifiedUsername, meaning, reason, lockStudy ->
                onSignOffCohortPlan(selectedStudy, lockStudy, meaning, reason, verifiedUsername)
                showESignCohortDialog = false
            },
        )
    }

    assignmentTarget?.let { target ->
        AssignCohortDialog(
            target = target,
            cohortStats = cohortStats,
            isMutating = isMutating,
            onDismiss = { assignmentTarget = null },
            onConfirmSingle = { animal, spec, newCageId, reason ->
                onAssignAnimalGroup(
                    animal,
                    spec.groupCode,
                    spec.label,
                    spec.doseMgKg,
                    newCageId,
                    reason,
                )
                assignmentTarget = null
            },
            onConfirmBatch = { batchAnimals, spec, reason ->
                val assignments = batchAnimals.map { animal ->
                    AnimalGroupAssignment(
                        animal = animal,
                        targetGroupCode = spec.groupCode,
                        targetGroupLabel = spec.label,
                        targetDoseMgKg = spec.doseMgKg,
                        targetCageId = animal.cageId,
                    )
                }
                onBatchAssignGroups(assignments, reason)
                selectedAnimalIds = emptySet()
                assignmentTarget = null
            },
        )
    }
}

@Composable
private fun CohortStatCard(
    stat: CohortLiveStats,
    selected: Boolean,
    canEdit: Boolean,
    canRemove: Boolean,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
    onClick: () -> Unit,
) {
    val strings = LocalStrings.current
    val groupColor = groupColorFor(stat.spec.groupCode)
    val animatedProgress by animateFloatAsState(
        targetValue = stat.shareFraction.coerceIn(0f, 1f),
        label = "cohort_share_${stat.spec.groupCode}",
    )
    val pct = (stat.shareFraction * 100f).roundToInt()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                groupColor.copy(alpha = 0.12f)
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        border = if (selected) BorderStroke(1.5.dp, groupColor) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("cohort_stat_card_${stat.spec.groupCode}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(groupColor.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (stat.spec.groupCode == "__UNLISTED__") "—" else stat.spec.groupCode,
                            style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                            color = groupColor,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stat.spec.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    StatusPill(
                        label = if (stat.spec.isControl) strings.cohortRoleControl else strings.cohortRoleDosing,
                        containerColor = if (stat.spec.isControl) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        contentColor = if (stat.spec.isControl) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = String.format(Locale.US, strings.cohortCountFmt, stat.animals.size),
                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = groupColor,
                    modifier = Modifier.testTag("cohort_count_${stat.spec.groupCode}"),
                )
                if (canEdit) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_cohort_${stat.spec.groupCode}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = strings.editGroupBtnCd,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                if (canRemove) {
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("remove_cohort_${stat.spec.groupCode}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = strings.removeGroupBtnCd,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                color = groupColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (stat.animals.isEmpty()) {
                        strings.cohortNoAnimalsYet
                    } else {
                        val sexText = String.format(Locale.US, strings.cohortSexBreakdownFmt, stat.maleCount, stat.femaleCount)
                        val meanText = String.format(Locale.US, strings.cohortMeanWeightFmt, stat.meanWeightG)
                        "$sexText · $meanText"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = String.format(Locale.US, strings.cohortSharePctFmt, pct),
                    style = LabMonoTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCohortGroupDialog(
    study: Study,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (newGroupLabel: String, reason: String) -> Unit,
) {
    val strings = LocalStrings.current
    var isControl by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }
    var doseStr by remember { mutableStateOf("200") }
    var reason by remember(strings.isEnglish) { mutableStateOf(strings.defaultAddGroupReason) }

    val nextCode = remember(study.doseGroupLabels) {
        CohortGroupHelper.nextGroupCode(study.doseGroupLabels)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(String.format(Locale.US, strings.addGroupDialogTitleFmt, study.studyCode))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = strings.groupTypeLabel,
                    style = MaterialTheme.typography.labelMedium,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isControl,
                        onClick = {
                            isControl = true
                            doseStr = "0"
                        },
                        label = { Text(strings.cohortRoleControl) },
                        modifier = Modifier.testTag("add_group_type_control"),
                    )
                    FilterChip(
                        selected = !isControl,
                        onClick = {
                            isControl = false
                            if ((doseStr.toDoubleOrNull() ?: 0.0) <= 0.0) {
                                doseStr = "200"
                            }
                        },
                        label = { Text(strings.cohortRoleDosing) },
                        modifier = Modifier.testTag("add_group_type_dosing"),
                    )
                }
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it.take(32) },
                    label = { Text("$nextCode ${strings.groupNameLabel}") },
                    placeholder = {
                        Text(
                            if (isControl) strings.groupNameControlPlaceholder else strings.groupNameDosingPlaceholder
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_group_name_input"),
                )
                if (!isControl) {
                    OutlinedTextField(
                        value = doseStr,
                        onValueChange = { doseStr = it },
                        label = { Text(strings.groupDoseLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_group_dose_input"),
                    )
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(strings.addGroupReasonLabel) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            val parsedDose = if (isControl) 0.0 else (doseStr.toDoubleOrNull() ?: 0.0)
            Button(
                onClick = {
                    val label = CohortGroupHelper.formatGroupLabel(nextCode, groupName, parsedDose)
                    onConfirm(label, reason)
                },
                enabled = !isMutating && groupName.isNotBlank() && reason.isNotBlank() &&
                    (isControl || parsedDose > 0.0),
                modifier = Modifier.testTag("confirm_add_group_button"),
            ) {
                Text(strings.addGroupConfirmBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditCohortGroupDialog(
    study: Study,
    stat: CohortLiveStats,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (newGroupLabel: String, newDoseMgKg: Double, reason: String) -> Unit,
) {
    val strings = LocalStrings.current
    var isControl by remember(stat.spec.groupCode) { mutableStateOf(stat.spec.isControl) }
    var groupName by remember(stat.spec.groupCode) {
        mutableStateOf(CohortGroupHelper.extractGroupName(stat.spec.label))
    }
    var doseStr by remember(stat.spec.groupCode) {
        val d = stat.spec.doseMgKg
        mutableStateOf(if (d % 1.0 == 0.0) d.toInt().toString() else d.toString())
    }
    var reason by remember(strings.isEnglish) { mutableStateOf(strings.defaultEditGroupReason) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(String.format(Locale.US, strings.editGroupDialogTitleFmt, stat.spec.groupCode, study.studyCode))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (stat.animals.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = String.format(Locale.US, strings.editGroupSyncNoticeFmt, stat.animals.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
                Text(
                    text = strings.groupTypeLabel,
                    style = MaterialTheme.typography.labelMedium,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isControl,
                        onClick = {
                            isControl = true
                            doseStr = "0"
                        },
                        label = { Text(strings.cohortRoleControl) },
                        modifier = Modifier.testTag("edit_group_type_control"),
                    )
                    FilterChip(
                        selected = !isControl,
                        onClick = {
                            isControl = false
                            if ((doseStr.toDoubleOrNull() ?: 0.0) <= 0.0) {
                                doseStr = "10"
                            }
                        },
                        label = { Text(strings.cohortRoleDosing) },
                        modifier = Modifier.testTag("edit_group_type_dosing"),
                    )
                }
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it.take(32) },
                    label = { Text("${stat.spec.groupCode} ${strings.groupNameLabel}") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_group_name_input"),
                )
                if (!isControl) {
                    OutlinedTextField(
                        value = doseStr,
                        onValueChange = { doseStr = it },
                        label = { Text(strings.groupDoseLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_group_dose_input"),
                    )
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(strings.editGroupReasonLabel) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_group_reason_input"),
                )
            }
        },
        confirmButton = {
            val parsedDose = if (isControl) 0.0 else (doseStr.toDoubleOrNull() ?: 0.0)
            Button(
                onClick = {
                    val formatted = CohortGroupHelper.formatGroupLabel(stat.spec.groupCode, groupName, parsedDose)
                    onConfirm(formatted, parsedDose, reason)
                },
                enabled = !isMutating && groupName.isNotBlank() && reason.isNotBlank() &&
                    (isControl || parsedDose > 0.0),
                modifier = Modifier.testTag("confirm_edit_group_button"),
            ) {
                Text(strings.saveGroupConfirmBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
private fun RemoveCohortGroupDialog(
    study: Study,
    stat: CohortLiveStats,
    remainingCohorts: List<CohortLiveStats>,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (reassignTarget: CohortSpec?, reason: String) -> Unit,
) {
    val strings = LocalStrings.current
    var selectedTargetCode by remember(stat.spec.groupCode, remainingCohorts) {
        mutableStateOf(remainingCohorts.firstOrNull()?.spec?.groupCode)
    }
    var reason by remember(strings.isEnglish) { mutableStateOf(strings.defaultRemoveGroupReason) }
    val needsReassign = stat.animals.isNotEmpty()
    val targetSpec = remainingCohorts.firstOrNull {
        it.spec.groupCode.equals(selectedTargetCode, ignoreCase = true)
    }?.spec

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
        },
        title = {
            Text(String.format(Locale.US, strings.removeGroupDialogTitleFmt, stat.spec.groupCode))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = if (needsReassign) {
                        String.format(
                            Locale.US,
                            strings.removeNonEmptyGroupDescFmt,
                            stat.spec.label,
                            stat.animals.size,
                        )
                    } else {
                        String.format(
                            Locale.US,
                            strings.removeEmptyGroupDescFmt,
                            stat.spec.label,
                            study.studyCode,
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (needsReassign) {
                    Text(
                        text = strings.reassignTargetLabel,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    remainingCohorts.forEach { candidate ->
                        val isSelected = candidate.spec.groupCode.equals(selectedTargetCode, ignoreCase = true)
                        val groupColor = groupColorFor(candidate.spec.groupCode)
                        Surface(
                            onClick = { selectedTargetCode = candidate.spec.groupCode },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) {
                                groupColor.copy(alpha = 0.12f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            border = if (isSelected) BorderStroke(1.5.dp, groupColor) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("remove_reassign_option_${candidate.spec.groupCode}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedTargetCode = candidate.spec.groupCode },
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = candidate.spec.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            strings.liveCountPreviewFmt,
                                            candidate.animals.size,
                                            candidate.animals.size + stat.animals.size,
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = groupColor,
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(strings.removeGroupReasonLabel) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(if (needsReassign) targetSpec else null, reason)
                },
                enabled = !isMutating && reason.isNotBlank() && (!needsReassign || targetSpec != null),
                modifier = Modifier.testTag("confirm_remove_group_button"),
            ) {
                Text(strings.removeGroupConfirmBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
private fun AutoBalanceDialog(
    study: Study,
    animalCount: Int,
    groupCount: Int,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (reason: String) -> Unit,
) {
    val strings = LocalStrings.current
    var reason by remember(strings.isEnglish) { mutableStateOf(strings.defaultAutoBalanceReason) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = { Text(strings.autoBalanceDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = String.format(
                        Locale.US,
                        strings.autoBalanceDialogDescFmt,
                        study.studyCode,
                        animalCount,
                        groupCount,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(strings.autoBalanceReasonLabel) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason) },
                enabled = !isMutating && reason.isNotBlank(),
                modifier = Modifier.testTag("confirm_auto_balance_button"),
            ) {
                Text(strings.confirmAutoBalanceBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
private fun AssignCohortDialog(
    target: AssignmentTarget,
    cohortStats: List<CohortLiveStats>,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirmSingle: (AnimalSubject, CohortSpec, String, String) -> Unit,
    onConfirmBatch: (List<AnimalSubject>, CohortSpec, String) -> Unit,
) {
    val strings = LocalStrings.current
    val targetAnimals = when (target) {
        is AssignmentTarget.Single -> listOf(target.animal)
        is AssignmentTarget.Batch -> target.animals
    }

    val initialSelectedCode = when (target) {
        is AssignmentTarget.Single -> {
            // Preselect a different group when moving a single animal, or first if unlisted
            cohortStats.firstOrNull { !it.spec.groupCode.equals(target.animal.groupCode, ignoreCase = true) }?.spec?.groupCode
                ?: cohortStats.firstOrNull()?.spec?.groupCode
        }
        is AssignmentTarget.Batch -> cohortStats.firstOrNull()?.spec?.groupCode
    }
    var selectedGroupCode by remember { mutableStateOf(initialSelectedCode ?: "G1") }
    var cageId by remember {
        mutableStateOf(
            (target as? AssignmentTarget.Single)?.animal?.cageId ?: "",
        )
    }
    var reason by remember(strings.isEnglish) { mutableStateOf(strings.defaultAssignReason) }

    val selectedSpec = cohortStats.firstOrNull {
        it.spec.groupCode.equals(selectedGroupCode, ignoreCase = true)
    }?.spec ?: cohortStats.first().spec

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when (target) {
                    is AssignmentTarget.Single -> String.format(
                        Locale.US,
                        strings.assignSingleDialogTitleFmt,
                        target.animal.animalCode,
                    )
                    is AssignmentTarget.Batch -> String.format(
                        Locale.US,
                        strings.assignBatchDialogTitleFmt,
                        target.animals.size,
                    )
                },
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = strings.selectTargetGroupLabel,
                    style = MaterialTheme.typography.labelMedium,
                )

                cohortStats.forEach { stat ->
                    val isOptionSelected = stat.spec.groupCode.equals(selectedGroupCode, ignoreCase = true)
                    val currentCount = stat.animals.size
                    val movingIntoCount = targetAnimals.count {
                        !it.groupCode.equals(stat.spec.groupCode, ignoreCase = true)
                    }
                    val predictedCount = currentCount + movingIntoCount
                    val groupColor = groupColorFor(stat.spec.groupCode)

                    Surface(
                        onClick = { selectedGroupCode = stat.spec.groupCode },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isOptionSelected) {
                            groupColor.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        border = if (isOptionSelected) BorderStroke(1.5.dp, groupColor) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assign_target_option_${stat.spec.groupCode}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = isOptionSelected,
                                onClick = { selectedGroupCode = stat.spec.groupCode },
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = stat.spec.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    StatusPill(
                                        label = if (stat.spec.isControl) strings.cohortRoleControl else strings.cohortRoleDosing,
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = groupColor,
                                    )
                                }
                                Text(
                                    text = if (movingIntoCount > 0) {
                                        String.format(Locale.US, strings.liveCountPreviewFmt, currentCount, predictedCount)
                                    } else {
                                        String.format(Locale.US, strings.noCountChangeFmt, currentCount)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (movingIntoCount > 0) groupColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (isOptionSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = groupColor,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                if (target is AssignmentTarget.Single) {
                    OutlinedTextField(
                        value = cageId,
                        onValueChange = { cageId = it },
                        label = { Text(strings.cageIdLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(strings.assignReasonLabel) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (target) {
                        is AssignmentTarget.Single -> onConfirmSingle(
                            target.animal,
                            selectedSpec,
                            cageId.ifBlank { target.animal.cageId },
                            reason,
                        )
                        is AssignmentTarget.Batch -> onConfirmBatch(
                            target.animals,
                            selectedSpec,
                            reason,
                        )
                    }
                },
                enabled = !isMutating && reason.isNotBlank() &&
                    (target !is AssignmentTarget.Single || cageId.isNotBlank()),
                modifier = Modifier.testTag("confirm_assign_group_button"),
            ) {
                Text(strings.confirmAssignBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}
