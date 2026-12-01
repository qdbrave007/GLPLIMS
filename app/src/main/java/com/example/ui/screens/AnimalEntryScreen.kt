package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AnimalDobHelper
import com.example.data.model.AnimalHealthStatus
import com.example.data.model.AnimalSex
import com.example.data.model.AnimalStatus
import com.example.data.model.AnimalSubject
import com.example.data.model.CohortGroupHelper
import com.example.data.model.Study
import com.example.data.model.StudyStatus
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import com.example.ui.components.groupColorFor
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import java.util.Locale

private fun strainSuggestionsFor(species: String): List<String> {
    val lower = species.lowercase()
    return when {
        lower.contains("sd") || lower.contains("sprague") -> listOf("SPF级 Sprague-Dawley", "CD (SD) IGS")
        lower.contains("wistar") -> listOf("SPF级 Wistar", "Han Wistar")
        lower.contains("c57") -> listOf("SPF级 C57BL/6J", "SPF级 C57BL/6N")
        lower.contains("icr") -> listOf("SPF级 ICR (CD-1)", "SPF级 KM")
        lower.contains("比格") || lower.contains("beagle") -> listOf("常规级 Beagle", "SPF级 Marshall Beagle")
        lower.contains("猴") || lower.contains("cynomolgus") -> listOf("常规级 Macaca fascicularis", "SPF级 食蟹猴")
        lower.contains("兔") || lower.contains("rabbit") -> listOf("常规级 New Zealand White", "日本大耳白兔")
        else -> listOf("SPF级", "常规级")
    }
}

private fun suggestNextAnimalCode(
    existingAnimals: List<AnimalSubject>,
    groupIndex: Int,
    sex: AnimalSex,
): String {
    val basePrefix = (groupIndex + 1) * 1000 + if (sex == AnimalSex.M) 1 else 501
    val usedCodes = existingAnimals.map { it.animalCode.trim().uppercase() }.toSet()
    var offset = 0
    while (offset < 99) {
        val candidate = "${basePrefix + offset}${sex.code}"
        if (candidate !in usedCodes) return candidate
        offset++
    }
    return "${basePrefix + existingAnimals.size}${sex.code}"
}

@Composable
private fun healthColorsFor(healthStatus: AnimalHealthStatus): Pair<Color, Color> = when (healthStatus) {
    AnimalHealthStatus.HEALTHY -> LabSemanticColors.VerifiedGreenBg to LabSemanticColors.VerifiedGreen
    AnimalHealthStatus.OBSERVATION,
    AnimalHealthStatus.MILD_SYMPTOM,
    AnimalHealthStatus.RECOVERING -> LabSemanticColors.WarningAmberBg to LabSemanticColors.WarningAmber
    AnimalHealthStatus.CRITICAL -> LabSemanticColors.AlertRedBg to LabSemanticColors.AlertRed
}

private fun suggestedIntakeStatusFor(healthStatus: AnimalHealthStatus): AnimalStatus = when (healthStatus) {
    AnimalHealthStatus.HEALTHY, AnimalHealthStatus.MILD_SYMPTOM -> AnimalStatus.ACTIVE
    AnimalHealthStatus.OBSERVATION, AnimalHealthStatus.CRITICAL -> AnimalStatus.QUARANTINE
    AnimalHealthStatus.RECOVERING -> AnimalStatus.RECOVERY
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnimalEntryScreen(
    studies: List<Study>,
    animals: List<AnimalSubject>,
    initialStudyId: String?,
    isMutating: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onSaveAnimal: (
        study: Study,
        animalCode: String,
        species: String,
        strain: String,
        sex: AnimalSex,
        birthDate: String,
        groupCode: String,
        groupLabel: String,
        doseLevelMgKg: Double,
        cageId: String,
        rfidTag: String,
        baselineWeightG: Double,
        initialStatus: AnimalStatus,
        source: String,
        healthStatus: AnimalHealthStatus,
    ) -> Unit,
    onLoadDemoStudy: () -> Unit,
    onOpenAnimalList: () -> Unit,
    onGoToStudies: () -> Unit,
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

    val studyAnimals = remember(animals, selectedStudy?.id) {
        if (selectedStudy == null) emptyList() else animals.filter { it.studyId == selectedStudy.id }
    }

    val groups = remember(selectedStudy?.id, selectedStudy?.doseGroupLabels, strings.isEnglish) {
        selectedStudy?.doseGroupLabels.orEmpty().ifEmpty {
            listOf(if (strings.isEnglish) "G1: Vehicle Control (0 mg/kg)" else "G1: 溶媒对照组 (0 mg/kg)")
        }
    }

    var selectedGroupIndex by remember(selectedStudy?.id) { mutableStateOf(0) }
    var sex by remember { mutableStateOf(AnimalSex.M) }
    var animalCode by remember { mutableStateOf("") }
    var isAutoGeneratedCode by remember { mutableStateOf(true) }
    var source by remember { mutableStateOf(strings.entrySourcePresets.first()) }
    var healthStatus by remember { mutableStateOf(AnimalHealthStatus.HEALTHY) }
    var intakeStatus by remember { mutableStateOf(AnimalStatus.ACTIVE) }
    var species by remember(selectedStudy?.id) {
        mutableStateOf(selectedStudy?.species?.takeIf { it.isNotBlank() } ?: strings.defaultSpecies)
    }
    var strain by remember(selectedStudy?.id) {
        mutableStateOf(selectedStudy?.strain?.takeIf { it.isNotBlank() } ?: "SPF级 Sprague-Dawley")
    }
    var birthDate by remember { mutableStateOf(AnimalDobHelper.dateWeeksAgo(8)) }
    var doseLevelStr by remember(selectedStudy?.id) {
        mutableStateOf(CohortGroupHelper.extractDoseMgKg(groups.first()).let {
            if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
        })
    }
    var cageId by remember { mutableStateOf("RACK-A-03") }
    var rfidTag by remember { mutableStateOf("RFID-2026-109") }
    var baselineWeightStr by remember { mutableStateOf("215.0") }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(selectedStudy?.id, studyAnimals.size) {
        if (selectedStudy != null && animalCode.isBlank()) {
            animalCode = suggestNextAnimalCode(studyAnimals, selectedGroupIndex, sex)
        }
    }

    val isLocked = selectedStudy?.parsedStatus == StudyStatus.LOCKED
    val parsedWeight = baselineWeightStr.toDoubleOrNull() ?: 0.0
    val ageWeeks = remember(birthDate) { AnimalDobHelper.ageWeeksOrNull(birthDate) }
    val isBirthDateValid = ageWeeks != null
    val isSourceValid = source.trim().length in 1..80
    val isDuplicateCode = remember(animalCode, studyAnimals) {
        val clean = animalCode.trim()
        clean.isNotEmpty() && studyAnimals.any { it.animalCode.equals(clean, ignoreCase = true) }
    }
    val canSubmit = selectedStudy != null &&
        !isLocked &&
        !isMutating &&
        animalCode.trim().length in 1..30 &&
        !isDuplicateCode &&
        isSourceValid &&
        species.trim().length in 1..50 &&
        strain.trim().length in 1..50 &&
        isBirthDateValid &&
        cageId.trim().isNotEmpty() &&
        parsedWeight > 0.0 &&
        parsedWeight <= 100000.0

    val submitCurrentForm: (continueAdding: Boolean) -> Unit = { continueAdding ->
        val study = selectedStudy
        if (study != null && canSubmit) {
            val safeIdx = selectedGroupIndex.coerceIn(0, groups.lastIndex)
            val gLabel = groups[safeIdx]
            val gCode = CohortGroupHelper.extractGroupCode(gLabel, safeIdx)
            val dose = doseLevelStr.toDoubleOrNull() ?: CohortGroupHelper.extractDoseMgKg(gLabel)
            onSaveAnimal(
                study,
                animalCode.trim(),
                species.trim(),
                strain.trim(),
                sex,
                birthDate.trim(),
                gCode,
                gLabel,
                dose,
                cageId.trim(),
                rfidTag.trim(),
                parsedWeight,
                intakeStatus,
                source.trim(),
                healthStatus,
            )
            if (continueAdding) {
                val nextIndexNum = studyAnimals.size + 2
                isAutoGeneratedCode = true
                animalCode = suggestNextAnimalCode(
                    studyAnimals + AnimalSubject(animalCode = animalCode.trim()),
                    safeIdx,
                    sex,
                )
                rfidTag = "RFID-2026-${101 + nextIndexNum}"
                cageId = "RACK-${'A' + (safeIdx % 4)}-${String.format(Locale.US, "%02d", nextIndexNum)}"
            } else {
                onBack()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.animalEntryScreenTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.animalEntryScreenSubtitle,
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
                        modifier = Modifier.testTag("animal_entry_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backToPreviousCd,
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onOpenAnimalList,
                        modifier = Modifier.testTag("entry_open_animal_list_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(strings.animalListNavBtn, style = MaterialTheme.typography.labelMedium)
                    }
                },
            )
        },
    ) { innerPadding ->
        if (studies.isEmpty() || selectedStudy == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                EmptyStateView(
                    title = strings.entryNoStudiesTitle,
                    subtitle = strings.entryNoStudiesSub,
                    actionLabel = strings.goToStudiesBtn,
                    onAction = onGoToStudies,
                )
                Button(
                    onClick = onLoadDemoStudy,
                    enabled = !isMutating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("entry_load_demo_study_button"),
                ) {
                    if (isMutating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.entryLoadDemoBtn)
                }
            }
            return@Scaffold
        }

        val strainChips = remember(species) { strainSuggestionsFor(species) }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("animal_entry_lazy_column"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Firestore Real-Time Sync Status Pill
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LabSemanticColors.VerifiedGreenBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("entry_realtime_sync_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isMutating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = LabSemanticColors.VerifiedGreen,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = null,
                                tint = LabSemanticColors.VerifiedGreen,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isMutating) {
                                strings.entrySyncingStatus
                            } else {
                                String.format(Locale.US, strings.entryRealtimeSyncBadgeFmt, studyAnimals.size)
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = LabSemanticColors.VerifiedGreen,
                        )
                    }
                }
            }

            // Target Research Study Assignment Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.entryTargetStudyLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        studies.forEach { study ->
                            FilterChip(
                                selected = study.id == selectedStudy.id,
                                onClick = {
                                    selectedStudyId = study.id
                                    selectedGroupIndex = 0
                                    val firstLabel = study.doseGroupLabels.firstOrNull().orEmpty()
                                    val d = CohortGroupHelper.extractDoseMgKg(firstLabel)
                                    doseLevelStr = if (d % 1.0 == 0.0) d.toInt().toString() else d.toString()
                                    val targetAnimals = animals.filter { it.studyId == study.id }
                                    if (isAutoGeneratedCode || animalCode.isBlank()) {
                                        isAutoGeneratedCode = true
                                        animalCode = suggestNextAnimalCode(targetAnimals, 0, sex)
                                    }
                                },
                                label = { Text(study.studyCode, style = LabMonoTextStyle) },
                                modifier = Modifier.testTag("entry_study_chip_${study.studyCode}"),
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("entry_selected_study_banner"),
                    ) {
                        Text(
                            text = String.format(
                                Locale.US,
                                strings.entrySelectedStudyBannerFmt,
                                selectedStudy.studyCode,
                                selectedStudy.title,
                                strings.studyStatus(selectedStudy.parsedStatus),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            if (isLocked) {
                item {
                    Surface(
                        color = LabSemanticColors.LockedSlateBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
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

            // Section 1A: Subject Identity, Source & Sex (ID, Source, Sex)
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Pets, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.entryIdentitySectionTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        // Animal ID
                        OutlinedTextField(
                            value = animalCode,
                            onValueChange = {
                                animalCode = it.take(30)
                                isAutoGeneratedCode = false
                            },
                            label = { Text(strings.animalCodeLabel) },
                            singleLine = true,
                            isError = isDuplicateCode,
                            supportingText = if (isDuplicateCode) {
                                { Text(strings.entryDuplicateCodeHint) }
                            } else null,
                            trailingIcon = {
                                TextButton(
                                    onClick = {
                                        isAutoGeneratedCode = true
                                        animalCode = suggestNextAnimalCode(studyAnimals, selectedGroupIndex, sex)
                                    },
                                    modifier = Modifier.testTag("entry_suggest_code_button"),
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.entrySuggestCodeBtn, style = MaterialTheme.typography.labelSmall)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("entry_animal_code_input"),
                        )

                        // Animal Source / Vendor
                        OutlinedTextField(
                            value = source,
                            onValueChange = { source = it.take(80) },
                            label = { Text(strings.entrySourceLabel) },
                            singleLine = true,
                            isError = !isSourceValid,
                            supportingText = if (!isSourceValid) {
                                { Text(strings.entrySourceRequiredHint) }
                            } else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("entry_source_input"),
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            strings.entrySourcePresets.forEachIndexed { idx, preset ->
                                FilterChip(
                                    selected = source.equals(preset, ignoreCase = true),
                                    onClick = { source = preset },
                                    label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("entry_source_preset_$idx"),
                                )
                            }
                        }

                        // Sex
                        Text(
                            text = strings.sexLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AnimalSex.entries.forEach { s ->
                                FilterChip(
                                    selected = sex == s,
                                    onClick = {
                                        sex = s
                                        if (isAutoGeneratedCode || animalCode.isBlank()) {
                                            isAutoGeneratedCode = true
                                            animalCode = suggestNextAnimalCode(studyAnimals, selectedGroupIndex, s)
                                        }
                                    },
                                    leadingIcon = if (sex == s) {
                                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                    label = { Text(strings.animalSex(s)) },
                                    modifier = Modifier.testTag("entry_sex_${s.code}"),
                                )
                            }
                        }
                    }
                }
            }

            // Section 1B: Species, Strain & Date of Birth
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
                        // Species
                        OutlinedTextField(
                            value = species,
                            onValueChange = { species = it.take(50) },
                            label = { Text(strings.entrySpeciesLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("entry_species_input"),
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            strings.entrySpeciesPresets.forEach { preset ->
                                FilterChip(
                                    selected = species.equals(preset, ignoreCase = true),
                                    onClick = {
                                        species = preset
                                        strain = strainSuggestionsFor(preset).first()
                                    },
                                    label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                                )
                            }
                        }

                        // Strain
                        OutlinedTextField(
                            value = strain,
                            onValueChange = { strain = it.take(50) },
                            label = { Text(strings.entryStrainLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("entry_strain_input"),
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            strainChips.forEach { suggestion ->
                                FilterChip(
                                    selected = strain.equals(suggestion, ignoreCase = true),
                                    onClick = { strain = suggestion },
                                    label = { Text(suggestion, style = MaterialTheme.typography.labelSmall) },
                                )
                            }
                        }

                        // Date of Birth
                        OutlinedTextField(
                            value = birthDate,
                            onValueChange = { birthDate = it.take(20) },
                            label = { Text(strings.entryBirthDateLabel) },
                            singleLine = true,
                            isError = birthDate.isNotBlank() && !isBirthDateValid,
                            supportingText = {
                                when {
                                    ageWeeks != null -> Text(
                                        text = String.format(Locale.US, strings.entryAgeWeeksFmt, ageWeeks),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    birthDate.isNotBlank() -> Text(strings.entryBirthDateInvalidHint)
                                    else -> Unit
                                }
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showDatePicker = true },
                                    modifier = Modifier.testTag("entry_open_date_picker"),
                                ) {
                                    Icon(Icons.Filled.CalendarMonth, contentDescription = strings.entryPickDateCd)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("entry_birth_date_input"),
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            listOf(6, 8, 10, 12).forEach { weeks ->
                                val presetDob = AnimalDobHelper.dateWeeksAgo(weeks)
                                FilterChip(
                                    selected = birthDate == presetDob,
                                    onClick = { birthDate = presetDob },
                                    label = {
                                        Text(
                                            text = String.format(Locale.US, strings.entryAgePresetFmt, weeks),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    modifier = Modifier.testTag("entry_age_preset_${weeks}w"),
                                )
                            }
                        }
                    }
                }
            }

            // Section 2: Health Status & Intake Study Status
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.HealthAndSafety,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.entryHealthStatusSectionTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Text(
                            text = strings.entryHealthStatusLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            AnimalHealthStatus.entries.forEach { hs ->
                                FilterChip(
                                    selected = healthStatus == hs,
                                    onClick = {
                                        healthStatus = hs
                                        intakeStatus = suggestedIntakeStatusFor(hs)
                                    },
                                    leadingIcon = if (healthStatus == hs) {
                                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                    label = { Text(strings.animalHealthStatus(hs), style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("entry_health_status_${hs.code}"),
                                )
                            }
                        }

                        Text(
                            text = strings.entryIntakeStatusLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(AnimalStatus.ACTIVE, AnimalStatus.QUARANTINE, AnimalStatus.RECOVERY).forEach { st ->
                                FilterChip(
                                    selected = intakeStatus == st,
                                    onClick = { intakeStatus = st },
                                    label = { Text(strings.animalStatus(st), style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("entry_intake_status_${st.code}"),
                                )
                            }
                        }
                    }
                }
            }

            // Section 3: Research Study Cohort, Housing & Baseline Weight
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
                            text = strings.entryCohortHousingSectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = strings.assignCohortLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            groups.forEachIndexed { idx, label ->
                                val gCode = CohortGroupHelper.extractGroupCode(label, idx)
                                val count = studyAnimals.count { it.groupCode.equals(gCode, ignoreCase = true) }
                                FilterChip(
                                    selected = selectedGroupIndex == idx,
                                    onClick = {
                                        selectedGroupIndex = idx
                                        val d = CohortGroupHelper.extractDoseMgKg(label)
                                        doseLevelStr = if (d % 1.0 == 0.0) d.toInt().toString() else d.toString()
                                        if (isAutoGeneratedCode || animalCode.isBlank()) {
                                            isAutoGeneratedCode = true
                                            animalCode = suggestNextAnimalCode(studyAnimals, idx, sex)
                                        }
                                    },
                                    label = { Text("$label ($count)", style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("entry_group_chip_$gCode"),
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = baselineWeightStr,
                                onValueChange = { baselineWeightStr = it },
                                label = { Text(strings.baselineWeightLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("entry_weight_input"),
                            )
                            OutlinedTextField(
                                value = doseLevelStr,
                                onValueChange = { doseLevelStr = it },
                                label = { Text(strings.doseLevelLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = cageId,
                                onValueChange = { cageId = it.take(30) },
                                label = { Text(strings.cageNumberLabel) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("entry_cage_input"),
                            )
                            OutlinedTextField(
                                value = rfidTag,
                                onValueChange = { rfidTag = it.take(40) },
                                label = { Text(strings.rfidTagLabel) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("entry_rfid_input"),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { submitCurrentForm(true) },
                                enabled = canSubmit,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("entry_save_continue_button"),
                            ) {
                                Text(
                                    text = strings.entrySaveContinueBtn,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Button(
                                onClick = { submitCurrentForm(false) },
                                enabled = canSubmit,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("entry_save_done_button"),
                            ) {
                                if (isMutating) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                } else {
                                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(
                                    text = strings.entrySaveDoneBtn,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Section 4: Real-Time Synced Enrolled Animals List in Selected Study
            item {
                Text(
                    text = String.format(Locale.US, strings.entryRecentAnimalsTitleFmt, studyAnimals.size),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (studyAnimals.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.entryEmptyAnimalsHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(studyAnimals, key = { it.id }) { animal ->
                    val groupColor = groupColorFor(animal.groupCode)
                    val (healthBg, healthFg) = healthColorsFor(animal.parsedHealthStatus)
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("entry_saved_animal_${animal.animalCode}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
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
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "${animal.animalCode} · ${strings.animalSex(animal.parsedSex)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.align(Alignment.CenterVertically),
                                    )
                                    StatusPill(
                                        label = strings.animalHealthStatus(animal.parsedHealthStatus),
                                        containerColor = healthBg,
                                        contentColor = healthFg,
                                    )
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
                                        animal.species.ifBlank { selectedStudy.species },
                                        animal.strain.ifBlank { selectedStudy.strain },
                                        animal.birthDate.ifBlank { "-" },
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${String.format(Locale.US, strings.animalSourcePrefixFmt, animal.source.ifBlank { "-" })} · ${String.format(Locale.US, strings.animalRowMetaFmt, animal.cageId, animal.rfidTag.ifBlank { "-" }, animal.doseLevelMgKg.toString())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${String.format(Locale.US, "%.1f", animal.latestWeightG)}g",
                                style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(birthDate) {
            AnimalDobHelper.parseToUtcMillis(birthDate) ?: System.currentTimeMillis()
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= System.currentTimeMillis()
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            birthDate = AnimalDobHelper.formatUtcMillis(millis)
                        }
                        showDatePicker = false
                    },
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
            },
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = strings.entryDatePickerTitle,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp),
                    )
                },
            )
        }
    }
}
