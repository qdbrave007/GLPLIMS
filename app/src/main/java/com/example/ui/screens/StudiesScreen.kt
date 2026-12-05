package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AnimalSex
import com.example.data.model.AnimalStatus
import com.example.data.model.AnimalSubject
import com.example.data.model.CohortGroupHelper
import com.example.data.model.ESignVerifyResult
import com.example.data.model.GlpStatus
import com.example.data.model.InLifeRecord
import com.example.data.model.Study
import com.example.data.model.StudyStatus
import com.example.data.model.StudyType
import com.example.ui.adaptive.LocalAdaptiveSpec
import com.example.ui.components.BodyWeightTrendChart
import com.example.ui.components.ESignDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import com.example.ui.components.StudyStatusBadge
import com.example.ui.components.formatExactTimestamp
import com.example.ui.components.groupColorFor
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import com.example.ui.viewmodel.UiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudiesScreen(
    studiesState: UiState<List<Study>>,
    animalsState: UiState<List<AnimalSubject>>,
    isMutating: Boolean,
    onCreateStudy: (String, String, StudyType, String, String, GlpStatus, Long, String, List<String>) -> Unit,
    onOpenStudyDetail: (String) -> Unit,
    onOpenGrouping: (String?) -> Unit,
    onOpenAnimalEntry: (String?) -> Unit,
) {
    val strings = LocalStrings.current
    val spec = LocalAdaptiveSpec.current
    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf<StudyType?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val studies = (studiesState as? UiState.Success)?.data.orEmpty()
    val animals = (animalsState as? UiState.Success)?.data.orEmpty()

    val filtered = remember(studies, searchQuery, filterType) {
        studies.filter { study ->
            val matchesQuery = searchQuery.isBlank() ||
                study.studyCode.contains(searchQuery, ignoreCase = true) ||
                study.title.contains(searchQuery, ignoreCase = true) ||
                study.species.contains(searchQuery, ignoreCase = true)
            val matchesType = filterType == null || study.parsedType == filterType
            matchesQuery && matchesType
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = spec.horizontalPadding, end = spec.horizontalPadding, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.studiesHeader,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = strings.studiesSubheader,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onOpenAnimalEntry(studies.firstOrNull()?.id) },
                            enabled = studies.isNotEmpty(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_animal_entry_from_studies"),
                        ) {
                            Icon(Icons.Filled.Pets, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.animalEntryNavBtn, style = MaterialTheme.typography.labelMedium)
                        }
                        FilledTonalButton(
                            onClick = { onOpenGrouping(studies.firstOrNull()?.id) },
                            enabled = studies.isNotEmpty(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_grouping_from_studies"),
                        ) {
                            Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.groupingEntryBtn, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = { Text(strings.searchStudiesHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = filterType == null,
                        onClick = { filterType = null },
                        label = { Text("${strings.all} (${studies.size})") },
                    )
                    StudyType.entries.forEach { type ->
                        FilterChip(
                            selected = filterType == type,
                            onClick = { filterType = if (filterType == type) null else type },
                            label = { Text(strings.studyType(type)) },
                        )
                    }
                }
            }

            when (studiesState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        EmptyStateView(
                            title = strings.loadStudiesError,
                            subtitle = studiesState.message,
                        )
                    }
                }
                is UiState.Success -> {
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = strings.noMatchingStudies,
                                subtitle = strings.noMatchingStudiesSub,
                                actionLabel = strings.createStudyFab,
                                onAction = { showCreateDialog = true },
                            )
                        }
                    } else {
                        val gridCols = spec.studyGridColumns
                        if (gridCols <= 1) {
                            items(filtered, key = { it.id }) { study ->
                                val enrolled = animals.count { it.studyId == study.id }
                                StudySummaryCard(
                                    study = study,
                                    enrolled = enrolled,
                                    onClick = { onOpenStudyDetail(study.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("study_card_${study.studyCode}"),
                                )
                            }
                        } else {
                            val chunked = filtered.chunked(gridCols)
                            items(chunked, key = { row -> row.joinToString("_") { it.id } }) { rowStudies ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    rowStudies.forEach { study ->
                                        val enrolled = animals.count { it.studyId == study.id }
                                        StudySummaryCard(
                                            study = study,
                                            enrolled = enrolled,
                                            onClick = { onOpenStudyDetail(study.id) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("study_card_${study.studyCode}"),
                                        )
                                    }
                                    repeat(gridCols - rowStudies.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("create_study_fab"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = strings.createStudyFab)
        }
    }

    if (showCreateDialog) {
        CreateStudyDialog(
            isMutating = isMutating,
            onDismiss = { showCreateDialog = false },
            onConfirm = { code, title, type, species, strain, glp, days, startDate, groups ->
                onCreateStudy(code, title, type, species, strain, glp, days, startDate, groups)
                showCreateDialog = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudySummaryCard(
    study: Study,
    enrolled: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    Card(
        shape = RoundedCornerShape(18.dp),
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
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StatusPill(
                    label = strings.glpStatus(study.parsedGlp),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                StatusPill(
                    label = "${study.species} · ${study.durationDays}${strings.daysUnit}",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatusPill(
                    label = String.format(Locale.US, strings.studyChipsAnimalsCohortsFmt, enrolled, study.doseGroupLabels.size),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = String.format(Locale.US, strings.studySdStartFmt, study.studyDirector, study.startDate),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudyDetailScreen(
    study: Study,
    animals: List<AnimalSubject>,
    inLifeRecords: List<InLifeRecord>,
    operatorName: String = "",
    operatorId: String = "",
    expectedUsernameHint: String = "",
    needsPasswordSetup: Boolean = false,
    onAuthenticateESign: (suspend (String, String, String) -> ESignVerifyResult)? = null,
    onBack: () -> Unit,
    onOpenAnimalEntry: () -> Unit,
    onUpdateAnimalStatus: (AnimalSubject, AnimalStatus, String, String) -> Unit,
    onTransitionStudyStatus: (Study, StudyStatus, String) -> Unit,
    onSignOffStudy: (Study, Boolean, String, String, String) -> Unit,
    onJumpToInLife: (String) -> Unit,
    onManageGroups: () -> Unit,
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    val spec = LocalAdaptiveSpec.current

    val studyAnimals = remember(animals, study.id) { animals.filter { it.studyId == study.id } }
    val studyInLife = remember(inLifeRecords, study.id) { inLifeRecords.filter { it.studyId == study.id } }

    var showESignDialog by remember { mutableStateOf(false) }
    var pendingStatusChange by remember { mutableStateOf<StudyStatus?>(null) }
    var editingAnimal by remember { mutableStateOf<AnimalSubject?>(null) }

    val isLocked = study.parsedStatus == StudyStatus.LOCKED

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = study.studyCode,
                            style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = study.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("study_detail_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backToStudiesCd)
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(spec.horizontalPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Study Metadata & Lifecycle Control Card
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StudyStatusBadge(status = study.parsedStatus, qaSigned = study.qaSigned)
                            StatusPill(
                                label = strings.glpStatus(study.parsedGlp),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        Text(
                            text = "${strings.studyType(study.parsedType)} · ${study.species} (${study.strain})",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = String.format(Locale.US, strings.studyDetailMetaFmt, study.studyDirector, study.durationDays, study.startDate),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (study.signedAt != null || study.signedByUsername.isNotBlank()) {
                            val signedTime = formatExactTimestamp(study.signedAt ?: study.updatedAt ?: study.createdAt)
                            Text(
                                text = "${strings.eSignSignedByLabel}${study.signedByUsername.ifBlank { study.studyDirector }} · ${strings.eSignSignedAtLabel}$signedTime",
                                style = LabMonoTextStyle,
                                color = LabSemanticColors.VerifiedGreen,
                                modifier = Modifier.testTag("study_signed_at_banner"),
                            )
                        }

                        if (!isLocked) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                val nextStatus = when (study.parsedStatus) {
                                    StudyStatus.PROTOCOL -> StudyStatus.IN_LIFE
                                    StudyStatus.IN_LIFE -> StudyStatus.REPORTING
                                    StudyStatus.REPORTING -> null
                                    StudyStatus.LOCKED -> null
                                }
                                if (nextStatus != null) {
                                    FilledTonalButton(
                                        onClick = { pendingStatusChange = nextStatus },
                                    ) {
                                        Text(String.format(Locale.US, strings.advanceToFmt, strings.studyStatus(nextStatus)))
                                    }
                                }
                                Button(
                                    onClick = { showESignDialog = true },
                                    modifier = Modifier.testTag("study_esign_button"),
                                ) {
                                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.eSignOrLockBtn)
                                }
                                OutlinedButton(onClick = { onJumpToInLife(study.id) }) {
                                    Text(strings.enterInLifeBtn)
                                }
                            }
                        } else {
                            Surface(
                                color = LabSemanticColors.LockedSlateBg,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = LabSemanticColors.LockedSlate, modifier = Modifier.size(16.dp))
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

            // Dose Group Design Card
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
                                text = strings.doseCohortsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            FilledTonalButton(
                                onClick = onManageGroups,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("manage_study_groups_button"),
                            ) {
                                Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.manageStudyGroupsBtn, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        if (study.doseGroupLabels.isEmpty()) {
                            Text(
                                text = strings.cohortNoAnimalsYet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            study.doseGroupLabels.forEachIndexed { idx, label ->
                                val gPrefix = CohortGroupHelper.extractGroupCode(label, idx)
                                val count = studyAnimals.count { it.groupCode.equals(gPrefix, ignoreCase = true) }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .clickable(onClick = onManageGroups)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(groupColorFor(gPrefix)),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = String.format(Locale.US, strings.cohortCountFmt, count),
                                        style = LabMonoTextStyle,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Body Weight Trend Chart
            item {
                BodyWeightTrendChart(records = studyInLife)
            }

            // Animal Roster Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${strings.animalRosterTitle} (${studyAnimals.size})",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (!isLocked) {
                        FilledTonalButton(
                            onClick = onOpenAnimalEntry,
                            modifier = Modifier.testTag("enroll_animal_button"),
                        ) {
                            Icon(Icons.Filled.Pets, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.enrollAnimalBtn)
                        }
                    }
                }
            }

            if (studyAnimals.isEmpty()) {
                item {
                    EmptyStateView(
                        title = strings.emptyAnimalsTitle,
                        subtitle = strings.emptyAnimalsSub,
                        actionLabel = if (!isLocked) strings.enrollNowBtn else null,
                        onAction = if (!isLocked) onOpenAnimalEntry else null,
                    )
                }
            } else {
                items(studyAnimals, key = { it.id }) { animal ->
                    val pct = animal.weightChangePct
                    val pctText = String.format(Locale.US, "%+.1f%%", pct)
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (!isLocked) editingAnimal = animal },
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(groupColorFor(animal.groupCode).copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = animal.groupCode,
                                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                    color = groupColorFor(animal.groupCode),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${animal.animalCode} · ${strings.animalSex(animal.parsedSex)}",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    StatusPill(
                                        label = strings.animalStatus(animal.parsedStatus),
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        strings.entrySpeciesStrainDobFmt,
                                        animal.species.ifBlank { study.species },
                                        animal.strain.ifBlank { study.strain },
                                        animal.birthDate.ifBlank { "-" },
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        strings.animalRowMetaFmt,
                                        animal.cageId,
                                        animal.rfidTag.ifBlank { "-" },
                                        animal.doseLevelMgKg.toString(),
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", animal.latestWeightG)}g",
                                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = pctText,
                                    style = LabMonoTextStyle,
                                    color = if (pct <= -8.0) LabSemanticColors.AlertRed else LabSemanticColors.VerifiedGreen,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showESignDialog) {
        ESignDialog(
            targetTitle = "${study.studyCode} (${study.title})",
            allowLockOption = true,
            signerName = operatorName.ifBlank { study.studyDirector },
            signerId = operatorId,
            expectedUsernameHint = expectedUsernameHint,
            needsPasswordSetup = needsPasswordSetup,
            onAuthenticate = onAuthenticateESign,
            onDismiss = { showESignDialog = false },
            onConfirm = { verifiedUsername, meaning, reason, lock ->
                onSignOffStudy(study, lock, meaning, reason, verifiedUsername)
                showESignDialog = false
            },
        )
    }

    pendingStatusChange?.let { targetStatus ->
        var reason by remember(strings.isEnglish) { mutableStateOf(strings.defaultStatusReason) }
        AlertDialog(
            onDismissRequest = { pendingStatusChange = null },
            title = { Text(String.format(Locale.US, strings.changeStatusTitleFmt, strings.studyStatus(targetStatus))) },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(strings.glpChangeReasonLabel) },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onTransitionStudyStatus(study, targetStatus, reason)
                        pendingStatusChange = null
                    },
                    enabled = reason.isNotBlank(),
                ) { Text(strings.confirmChangeBtn) }
            },
            dismissButton = {
                TextButton(onClick = { pendingStatusChange = null }) { Text(strings.cancel) }
            },
        )
    }

    editingAnimal?.let { animal ->
        var selectedStatus by remember { mutableStateOf(animal.parsedStatus) }
        var cageId by remember { mutableStateOf(animal.cageId) }
        var reason by remember(strings.isEnglish) { mutableStateOf(strings.defaultAnimalUpdateReason) }
        AlertDialog(
            onDismissRequest = { editingAnimal = null },
            title = { Text(String.format(Locale.US, strings.updateAnimalTitleFmt, animal.animalCode)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        AnimalStatus.entries.forEach { st ->
                            FilterChip(
                                selected = selectedStatus == st,
                                onClick = { selectedStatus = st },
                                label = { Text(strings.animalStatus(st), style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = cageId,
                        onValueChange = { cageId = it },
                        label = { Text(strings.cageIdLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text(strings.changeReasonLabel) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateAnimalStatus(animal, selectedStatus, cageId, reason)
                        editingAnimal = null
                    },
                    enabled = cageId.isNotBlank() && reason.isNotBlank(),
                ) { Text(strings.saveUpdateBtn) }
            },
            dismissButton = {
                TextButton(onClick = { editingAnimal = null }) { Text(strings.cancel) }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateStudyDialog(
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String, StudyType, String, String, GlpStatus, Long, String, List<String>) -> Unit,
) {
    val strings = LocalStrings.current
    var studyCode by remember { mutableStateOf("GLP-TOX-2026-015") }
    var title by remember { mutableStateOf("") }
    var studyType by remember { mutableStateOf(StudyType.TOX) }
    var species by remember(strings.isEnglish) { mutableStateOf(strings.defaultSpecies) }
    var strain by remember { mutableStateOf("SPF Sprague-Dawley") }
    var glpStatus by remember { mutableStateOf(GlpStatus.GLP) }
    var durationStr by remember { mutableStateOf("28") }
    var startDate by remember { mutableStateOf("2026-11-17") }
    var lowDose by remember { mutableStateOf("10") }
    var midDose by remember { mutableStateOf("30") }
    var highDose by remember { mutableStateOf("100") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.createStudyTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = studyCode,
                    onValueChange = { studyCode = it },
                    label = { Text(strings.studyCodeLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.studyTitleLabel) },
                    placeholder = { Text(strings.studyTitlePlaceholder) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(strings.studyTypeAndGlp, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StudyType.entries.forEach { t ->
                        FilterChip(
                            selected = studyType == t,
                            onClick = { studyType = t },
                            label = { Text(strings.studyType(t), style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                    GlpStatus.entries.forEach { g ->
                        FilterChip(
                            selected = glpStatus == g,
                            onClick = { glpStatus = g },
                            label = { Text(strings.glpStatus(g), style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = species,
                        onValueChange = { species = it },
                        label = { Text(strings.speciesLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = durationStr,
                        onValueChange = { durationStr = it.filter { c -> c.isDigit() } },
                        label = { Text(strings.durationDaysLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.7f),
                    )
                }
                OutlinedTextField(
                    value = strain,
                    onValueChange = { strain = it },
                    label = { Text(strings.strainLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text(strings.startDateLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(strings.doseDesignLabel, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = lowDose,
                        onValueChange = { lowDose = it },
                        label = { Text(strings.g2LowLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = midDose,
                        onValueChange = { midDose = it },
                        label = { Text(strings.g3MidLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = highDose,
                        onValueChange = { highDose = it },
                        label = { Text(strings.g4HighLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val groups = if (strings.isEnglish) {
                        listOf(
                            "G1: Vehicle Control (0 mg/kg)",
                            "G2: Low Dose (${lowDose.ifBlank { "10" }} mg/kg)",
                            "G3: Mid Dose (${midDose.ifBlank { "30" }} mg/kg)",
                            "G4: High Dose (${highDose.ifBlank { "100" }} mg/kg)",
                        )
                    } else {
                        listOf(
                            "G1: 溶媒对照组 (0 mg/kg)",
                            "G2: 低剂量组 (${lowDose.ifBlank { "10" }} mg/kg)",
                            "G3: 中剂量组 (${midDose.ifBlank { "30" }} mg/kg)",
                            "G4: 高剂量组 (${highDose.ifBlank { "100" }} mg/kg)",
                        )
                    }
                    onConfirm(
                        studyCode,
                        title,
                        studyType,
                        species.ifBlank { strings.defaultSpecies },
                        strain.ifBlank { "SPF" },
                        glpStatus,
                        (durationStr.toLongOrNull() ?: 28L).coerceIn(1L, 1095L),
                        startDate.ifBlank { "2026-11-17" },
                        groups,
                    )
                },
                enabled = !isMutating && studyCode.trim().length >= 2 && title.trim().length >= 2,
            ) {
                Text(strings.createStudyBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}
