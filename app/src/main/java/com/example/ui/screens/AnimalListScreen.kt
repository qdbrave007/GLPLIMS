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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AnimalDobHelper
import com.example.data.model.AnimalHealthStatus
import com.example.data.model.AnimalSex
import com.example.data.model.AnimalSubject
import com.example.data.model.Study
import com.example.ui.components.AnimalQrTagCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import com.example.ui.components.groupColorFor
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import com.example.ui.viewmodel.UiState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnimalListScreen(
    animalsState: UiState<List<AnimalSubject>>,
    studies: List<Study>,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onOpenAnimalEntry: (String?) -> Unit,
    onOpenStudyDetail: (String) -> Unit,
    onOpenGrouping: (String?) -> Unit,
    onOpenClinPathEntry: (studyId: String, animalId: String) -> Unit = { _, _ -> },
    onOpenQrScanner: (initialAnimalCode: String?) -> Unit = {},
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedSexFilter by remember { mutableStateOf<AnimalSex?>(null) }
    var selectedSpeciesFilter by remember { mutableStateOf<String?>(null) }
    var selectedStudyIdFilter by remember { mutableStateOf<String?>(null) }
    var inspectingAnimal by remember { mutableStateOf<AnimalSubject?>(null) }

    val studiesById = remember(studies) { studies.associateBy { it.id } }

    fun resolvedSpecies(animal: AnimalSubject): String =
        animal.species.ifBlank { studiesById[animal.studyId]?.species ?: "-" }

    fun resolvedStrain(animal: AnimalSubject): String =
        animal.strain.ifBlank { studiesById[animal.studyId]?.strain ?: "-" }

    val allAnimals = (animalsState as? UiState.Success)?.data.orEmpty()
    val sortedAnimals = remember(allAnimals) {
        allAnimals.sortedWith(
            compareBy<AnimalSubject> { it.studyCode }
                .thenBy { it.groupCode }
                .thenBy { it.animalCode }
        )
    }

    val distinctSpecies = remember(sortedAnimals, studiesById) {
        sortedAnimals
            .map { resolvedSpecies(it) }
            .filter { it.isNotBlank() && it != "-" }
            .distinct()
            .sorted()
    }

    val filteredAnimals = remember(
        sortedAnimals,
        searchQuery,
        selectedSexFilter,
        selectedSpeciesFilter,
        selectedStudyIdFilter,
        studiesById,
    ) {
        sortedAnimals.filter { animal ->
            val sp = resolvedSpecies(animal)
            val st = resolvedStrain(animal)
            val matchesQuery = searchQuery.isBlank() ||
                animal.animalCode.contains(searchQuery, ignoreCase = true) ||
                sp.contains(searchQuery, ignoreCase = true) ||
                st.contains(searchQuery, ignoreCase = true) ||
                animal.studyCode.contains(searchQuery, ignoreCase = true) ||
                animal.source.contains(searchQuery, ignoreCase = true) ||
                animal.cageId.contains(searchQuery, ignoreCase = true) ||
                animal.rfidTag.contains(searchQuery, ignoreCase = true)
            val matchesSex = selectedSexFilter == null || animal.parsedSex == selectedSexFilter
            val matchesSpecies = selectedSpeciesFilter == null || sp.equals(selectedSpeciesFilter, ignoreCase = true)
            val matchesStudy = selectedStudyIdFilter == null || animal.studyId == selectedStudyIdFilter
            matchesQuery && matchesSex && matchesSpecies && matchesStudy
        }
    }

    val hasActiveFilter = searchQuery.isNotBlank() ||
        selectedSexFilter != null ||
        selectedSpeciesFilter != null ||
        selectedStudyIdFilter != null

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (animalsState is UiState.Success) {
                                "${strings.animalListScreenTitle} (${allAnimals.size})"
                            } else {
                                strings.animalListScreenTitle
                            },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.animalListScreenSubtitle,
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
                        modifier = Modifier.testTag("animal_list_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backToPreviousCd,
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onOpenQrScanner(null) },
                        modifier = Modifier.testTag("animal_list_qr_scan_action"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = strings.quickQrScannerTitle,
                        )
                    }
                    if (studies.isNotEmpty()) {
                        IconButton(
                            onClick = { onOpenGrouping(selectedStudyIdFilter ?: studies.firstOrNull()?.id) },
                            modifier = Modifier.testTag("animal_list_grouping_action"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                contentDescription = strings.groupingEntryBtn,
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onOpenAnimalEntry(selectedStudyIdFilter ?: studies.firstOrNull()?.id) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("animal_list_add_fab"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = strings.animalEntryNavBtn)
            }
        },
    ) { innerPadding ->
        when (animalsState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.testTag("animal_list_loading"))
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                ) {
                    EmptyStateView(
                        title = strings.animalListLoadError,
                        subtitle = animalsState.message,
                    )
                }
            }

            is UiState.Success -> {
                if (sortedAnimals.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp),
                    ) {
                        EmptyStateView(
                            title = strings.animalListEmptyTitle,
                            subtitle = strings.animalListEmptySub,
                            actionLabel = strings.animalEntryNavBtn,
                            onAction = { onOpenAnimalEntry(studies.firstOrNull()?.id) },
                        )
                    }
                    return@Scaffold
                }

                val maleCount = sortedAnimals.count { it.parsedSex == AnimalSex.M }
                val femaleCount = sortedAnimals.count { it.parsedSex == AnimalSex.F }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .testTag("animal_list_lazy_column"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Summary Metrics Card
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = strings.animalListTotalCountLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${sortedAnimals.size}",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = LabMonoTextStyle.fontFamily,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.testTag("animal_list_total_count"),
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = strings.sexLabel.trimEnd(':', '：'),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = String.format(Locale.US, strings.groupingSexRatioFmt, maleCount, femaleCount),
                                        style = LabMonoTextStyle.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = strings.animalListSpeciesCountLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${distinctSpecies.size}",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = LabMonoTextStyle.fontFamily,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = LabSemanticColors.VerifiedGreen,
                                        modifier = Modifier.testTag("animal_list_species_count"),
                                    )
                                }
                            }
                        }
                    }

                    // Search Bar
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = if (searchQuery.isNotEmpty()) {
                                {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = strings.clearSelectionLabel)
                                    }
                                }
                            } else null,
                            placeholder = { Text(strings.animalListSearchHint) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("animal_list_search_input"),
                        )
                    }

                    // Sex & Species Filters
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                FilterChip(
                                    selected = selectedSexFilter == null,
                                    onClick = { selectedSexFilter = null },
                                    label = { Text(strings.animalListSexAll) },
                                    modifier = Modifier.testTag("animal_list_sex_ALL"),
                                )
                                AnimalSex.entries.forEach { sex ->
                                    FilterChip(
                                        selected = selectedSexFilter == sex,
                                        onClick = {
                                            selectedSexFilter = if (selectedSexFilter == sex) null else sex
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (sex == AnimalSex.M) Icons.Filled.Male else Icons.Filled.Female,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        },
                                        label = { Text(strings.animalSex(sex)) },
                                        modifier = Modifier.testTag("animal_list_sex_${sex.code}"),
                                    )
                                }
                            }

                            if (distinctSpecies.size > 1) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = selectedSpeciesFilter == null,
                                        onClick = { selectedSpeciesFilter = null },
                                        label = { Text(strings.animalListSpeciesAll) },
                                    )
                                    distinctSpecies.forEach { species ->
                                        FilterChip(
                                            selected = selectedSpeciesFilter.equals(species, ignoreCase = true),
                                            onClick = {
                                                selectedSpeciesFilter = if (selectedSpeciesFilter.equals(species, ignoreCase = true)) {
                                                    null
                                                } else {
                                                    species
                                                }
                                            },
                                            label = { Text(species) },
                                            modifier = Modifier.testTag("animal_list_species_$species"),
                                        )
                                    }
                                }
                            }

                            if (studies.size > 1) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = selectedStudyIdFilter == null,
                                        onClick = { selectedStudyIdFilter = null },
                                        label = { Text(strings.animalListStudyAll) },
                                    )
                                    studies.forEach { study ->
                                        FilterChip(
                                            selected = selectedStudyIdFilter == study.id,
                                            onClick = {
                                                selectedStudyIdFilter = if (selectedStudyIdFilter == study.id) null else study.id
                                            },
                                            label = { Text(study.studyCode, style = LabMonoTextStyle) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (filteredAnimals.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = strings.animalListNoMatchTitle,
                                subtitle = strings.animalListNoMatchSub,
                                actionLabel = if (hasActiveFilter) strings.animalListClearFilterBtn else null,
                                onAction = if (hasActiveFilter) {
                                    {
                                        searchQuery = ""
                                        selectedSexFilter = null
                                        selectedSpeciesFilter = null
                                        selectedStudyIdFilter = null
                                    }
                                } else null,
                            )
                        }
                    } else {
                        items(filteredAnimals, key = { it.id }) { animal ->
                            AnimalRegistryCard(
                                animal = animal,
                                species = resolvedSpecies(animal),
                                strain = resolvedStrain(animal),
                                onClick = { inspectingAnimal = animal },
                            )
                        }
                    }
                }
            }
        }
    }

    inspectingAnimal?.let { animal ->
        AnimalSubjectDetailDialog(
            animal = animal,
            species = resolvedSpecies(animal),
            strain = resolvedStrain(animal),
            onDismiss = { inspectingAnimal = null },
            onOpenStudy = {
                inspectingAnimal = null
                if (animal.studyId.isNotBlank()) {
                    onOpenStudyDetail(animal.studyId)
                }
            },
            onOpenGrouping = {
                inspectingAnimal = null
                onOpenGrouping(animal.studyId.ifBlank { null })
            },
            onOpenClinPath = {
                inspectingAnimal = null
                onOpenClinPathEntry(animal.studyId, animal.id)
            },
            onOpenHistory = {
                inspectingAnimal = null
                onOpenQrScanner(animal.animalCode)
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimalRegistryCard(
    animal: AnimalSubject,
    species: String,
    strain: String,
    onClick: () -> Unit,
) {
    val strings = LocalStrings.current
    val groupColor = groupColorFor(animal.groupCode)
    val isMale = animal.parsedSex == AnimalSex.M
    val sexBg = if (isMale) LabSemanticColors.InLifeCyanBg else MaterialTheme.colorScheme.tertiaryContainer
    val sexFg = if (isMale) LabSemanticColors.InLifeCyan else MaterialTheme.colorScheme.onTertiaryContainer
    val pct = animal.weightChangePct
    val pctText = String.format(Locale.US, "%+.1f%%", pct)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("animal_list_card_${animal.animalCode}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(groupColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = animal.groupCode,
                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = groupColor,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // Primary Identity Row: Animal ID + Sex Pill + Status Pill
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = animal.animalCode,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = LabMonoTextStyle.fontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                    StatusPill(
                        label = strings.animalSex(animal.parsedSex),
                        containerColor = sexBg,
                        contentColor = sexFg,
                        icon = if (isMale) Icons.Filled.Male else Icons.Filled.Female,
                    )
                    val (hsBg, hsFg) = when (animal.parsedHealthStatus) {
                        AnimalHealthStatus.HEALTHY -> LabSemanticColors.VerifiedGreenBg to LabSemanticColors.VerifiedGreen
                        AnimalHealthStatus.OBSERVATION,
                        AnimalHealthStatus.MILD_SYMPTOM,
                        AnimalHealthStatus.RECOVERING -> LabSemanticColors.WarningAmberBg to LabSemanticColors.WarningAmber
                        AnimalHealthStatus.CRITICAL -> LabSemanticColors.AlertRedBg to LabSemanticColors.AlertRed
                    }
                    StatusPill(
                        label = strings.animalHealthStatus(animal.parsedHealthStatus),
                        containerColor = hsBg,
                        contentColor = hsFg,
                    )
                    StatusPill(
                        label = strings.animalStatus(animal.parsedStatus),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Species & Strain
                Text(
                    text = String.format(Locale.US, strings.animalListCardSpeciesFmt, species, strain),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                // Study Code, Source, Birth Date & Cage
                Text(
                    text = "${animal.studyCode} · ${animal.source.ifBlank { "-" }} · ${animal.cageId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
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

@Composable
private fun AnimalSubjectDetailDialog(
    animal: AnimalSubject,
    species: String,
    strain: String,
    onDismiss: () -> Unit,
    onOpenStudy: () -> Unit,
    onOpenGrouping: () -> Unit,
    onOpenClinPath: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    val strings = LocalStrings.current
    val ageWeeks = remember(animal.birthDate) { AnimalDobHelper.ageWeeksOrNull(animal.birthDate) }
    val dobDisplay = if (ageWeeks != null) {
        "${animal.birthDate} (${String.format(Locale.US, strings.entryAgeWeeksFmt, ageWeeks)})"
    } else {
        animal.birthDate.ifBlank { "-" }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Pets,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = String.format(Locale.US, strings.animalListDetailTitleFmt, animal.animalCode),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .testTag("animal_detail_dialog"),
            ) {
                DetailKeyValueRow(label = strings.animalCodeLabel.trimEnd('*', ' '), value = animal.animalCode)
                DetailKeyValueRow(label = strings.entrySourceLabel.substringBefore(" (").trimEnd('*', ' '), value = animal.source.ifBlank { "-" })
                DetailKeyValueRow(label = strings.speciesLabel, value = species)
                DetailKeyValueRow(label = strings.strainLabel, value = strain)
                DetailKeyValueRow(label = strings.sexLabel.trimEnd(':', '：'), value = strings.animalSex(animal.parsedSex))
                DetailKeyValueRow(label = strings.animalHealthLabel, value = "${strings.animalHealthStatus(animal.parsedHealthStatus)} (${strings.animalStatus(animal.parsedStatus)})")
                DetailKeyValueRow(label = strings.entryBirthDateLabel.substringBefore(" ("), value = dobDisplay)
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                DetailKeyValueRow(label = strings.studyCodeLabel.trimEnd('*', ' '), value = animal.studyCode)
                DetailKeyValueRow(label = strings.assignCohortLabel.trimEnd(':', '：'), value = animal.groupLabel)
                DetailKeyValueRow(label = strings.cageIdLabel, value = "${animal.cageId} (${animal.rfidTag.ifBlank { "-" }})")
                DetailKeyValueRow(
                    label = strings.baselineWeightLabel.trimEnd('*', ' '),
                    value = "${String.format(Locale.US, "%.1f", animal.baselineWeightG)}g -> ${String.format(Locale.US, "%.1f", animal.latestWeightG)}g",
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                AnimalQrTagCard(
                    animal = animal,
                    qrSize = 76.dp,
                    tagLabel = strings.qrCageTagLabel,
                )
                OutlinedButton(
                    onClick = onOpenHistory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("animal_detail_view_history_button"),
                ) {
                    Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.animalDetailViewHistoryBtn)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onOpenClinPath,
                    modifier = Modifier.testTag("animal_detail_log_clinpath_button"),
                ) {
                    Text(strings.animalListLogClinPathBtn)
                }
                Button(onClick = onOpenStudy) {
                    Icon(Icons.Filled.Biotech, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.animalListOpenStudyBtn)
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onOpenGrouping) {
                    Text(strings.manageStudyGroupsBtn)
                }
                TextButton(onClick = onDismiss) {
                    Text(strings.animalListCloseBtn)
                }
            }
        },
    )
}

@Composable
private fun DetailKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
