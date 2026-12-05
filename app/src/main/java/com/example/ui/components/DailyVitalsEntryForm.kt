package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AnimalSubject
import com.example.data.model.ObsSeverity
import com.example.data.model.Study
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import java.util.Locale

@Composable
fun DailyVitalsEntryForm(
    study: Study,
    animal: AnimalSubject,
    isMutating: Boolean,
    isStudyLocked: Boolean = false,
    initialStudyDay: Long = 22L,
    initialFoodGivenG: Double = 45.0,
    initialFoodRemainingG: Double = 18.0,
    initialBodyTempC: Double? = null,
    initialObsCategory: String? = null,
    initialObsFinding: String? = null,
    initialObsSeverity: ObsSeverity = ObsSeverity.NONE,
    onSubmitVitals: (
        studyDay: Long,
        bodyWeightG: Double,
        foodGivenG: Double,
        foodRemainingG: Double,
        bodyTempC: Double?,
        obsCategory: String,
        obsFinding: String,
        obsSeverity: ObsSeverity,
        notes: String,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current

    var studyDayStr by remember(study.id) { mutableStateOf(initialStudyDay.toString()) }
    var weightInput by remember(animal.id) {
        mutableStateOf(
            if (animal.latestWeightG > 0.0) String.format(Locale.US, "%.1f", animal.latestWeightG) else ""
        )
    }
    var foodGivenInput by remember(animal.id) {
        mutableStateOf(String.format(Locale.US, "%.1f", initialFoodGivenG))
    }
    var foodRemainingInput by remember(animal.id) {
        mutableStateOf(String.format(Locale.US, "%.1f", initialFoodRemainingG))
    }
    var tempInput by remember(animal.id) {
        mutableStateOf(initialBodyTempC?.let { String.format(Locale.US, "%.1f", it) } ?: "")
    }
    var obsCategory by remember(animal.id, strings.isEnglish) {
        mutableStateOf(initialObsCategory?.takeIf { it.isNotBlank() } ?: strings.obsCategories.first())
    }
    var obsFindingInput by remember(animal.id, strings.isEnglish) {
        mutableStateOf(initialObsFinding ?: strings.normalLexiconItem)
    }
    var obsSeverity by remember(animal.id) {
        mutableStateOf(initialObsSeverity)
    }
    var notesInput by remember(animal.id) { mutableStateOf("") }

    var showSymptomMenu by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }

    LaunchedEffect(animal.id, animal.latestWeightG) {
        if (weightInput.isBlank() && animal.latestWeightG > 0.0) {
            weightInput = String.format(Locale.US, "%.1f", animal.latestWeightG)
        }
    }

    val studyDay = studyDayStr.toLongOrNull()
    val weightG = weightInput.toDoubleOrNull()
    val foodGivenG = foodGivenInput.toDoubleOrNull() ?: 0.0
    val foodRemainingG = foodRemainingInput.toDoubleOrNull() ?: 0.0
    val tempTrimmed = tempInput.trim()
    val parsedTempC = tempTrimmed.toDoubleOrNull()

    val isDayValid = studyDay != null && studyDay in -30L..1095L
    val isWeightValid = weightG != null && weightG > 0.0 && weightG <= 100000.0
    val isFoodGivenValid = (foodGivenInput.toDoubleOrNull() ?: -1.0) >= 0.0 && foodGivenG <= 50000.0
    val isFoodRemValid = (foodRemainingInput.toDoubleOrNull() ?: -1.0) >= 0.0 && foodRemainingG <= 50000.0
    val isFoodOverflow = foodGivenG > 0.0 && foodRemainingG > foodGivenG
    val isTempValid = tempTrimmed.isEmpty() || (parsedTempC != null && parsedTempC in 30.0..43.0)

    val netFoodConsumedG = (foodGivenG - foodRemainingG).coerceAtLeast(0.0)
    val weightDeltaPct = if (weightG != null && animal.baselineWeightG > 0.0) {
        ((weightG - animal.baselineWeightG) / animal.baselineWeightG) * 100.0
    } else null

    val canSubmit = !isMutating &&
        !isStudyLocked &&
        isDayValid &&
        isWeightValid &&
        isFoodGivenValid &&
        isFoodRemValid &&
        !isFoodOverflow &&
        isTempValid

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_vitals_entry_form"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            // Compact Header + Linked Firestore Animal ID Pill + Weight Delta Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonitorWeight,
                            contentDescription = strings.dailyVitalsFormTitle,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.dailyVitalsFormTitle,
                            style = MaterialTheme.typography.titleSmall.copy(lineHeight = 16.sp),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.testTag("vitals_animal_id_link"),
                            ) {
                                Text(
                                    text = String.format(Locale.US, strings.dailyVitalsLinkedAnimalFmt, animal.id),
                                    style = LabMonoTextStyle.copy(fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                )
                            }
                            Text(
                                text = "${study.studyCode} · ${animal.groupCode} · ${animal.animalCode}",
                                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 13.sp),
                                color = groupColorFor(animal.groupCode),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    }
                }
                if (weightDeltaPct != null) {
                    Spacer(Modifier.width(4.dp))
                    val isDropAlert = weightDeltaPct <= -10.0
                    StatusPill(
                        label = String.format(Locale.US, strings.dailyVitalsWeightDeltaPillFmt, weightDeltaPct),
                        containerColor = if (isDropAlert) LabSemanticColors.AlertRedBg else LabSemanticColors.VerifiedGreenBg,
                        contentColor = if (isDropAlert) LabSemanticColors.AlertRed else LabSemanticColors.VerifiedGreen,
                    )
                }
            }

            // Row 1: Study Day + Body Weight + Optional Body Temp
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = studyDayStr,
                    onValueChange = { studyDayStr = it },
                    label = { Text(strings.studyDayLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    isError = !isDayValid,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(0.62f)
                        .testTag("input_vitals_study_day"),
                )
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text(strings.measuredWeightLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    isError = weightInput.isNotBlank() && !isWeightValid,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1.03f)
                        .testTag("input_body_weight"),
                )
                OutlinedTextField(
                    value = tempInput,
                    onValueChange = { tempInput = it },
                    label = { Text(strings.dailyVitalsTempOptionalLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("36.5-38.5", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    isError = !isTempValid,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("input_vitals_body_temp"),
                )
            }

            if (weightDeltaPct != null && weightDeltaPct <= -10.0) {
                Surface(
                    color = LabSemanticColors.AlertRedBg,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vitals_weight_drop_alert"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = LabSemanticColors.AlertRed,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = String.format(Locale.US, strings.weightDropAlertFmt, -weightDeltaPct),
                            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 14.sp),
                            color = LabSemanticColors.AlertRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if ((parsedTempC != null && isTempValid && (parsedTempC < 36.5 || parsedTempC > 38.5)) || !isTempValid) {
                Surface(
                    color = if (!isTempValid) LabSemanticColors.AlertRedBg else LabSemanticColors.WarningAmberBg,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vitals_temp_alert"),
                ) {
                    Text(
                        text = if (!isTempValid) {
                            strings.dailyVitalsInvalidTempErr
                        } else {
                            String.format(Locale.US, strings.dailyVitalsTempAlertFmt, parsedTempC ?: 0.0)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(lineHeight = 14.sp),
                        color = if (!isTempValid) LabSemanticColors.AlertRed else LabSemanticColors.WarningAmber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }

            // Row 2: Food Intake (Given & Remaining -> Live Net Consumed)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = foodGivenInput,
                    onValueChange = { foodGivenInput = it },
                    label = { Text(strings.foodGivenLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    isError = !isFoodGivenValid,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_vitals_food_given"),
                )
                OutlinedTextField(
                    value = foodRemainingInput,
                    onValueChange = { foodRemainingInput = it },
                    label = { Text(strings.foodRemainingLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    isError = !isFoodRemValid || isFoodOverflow,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_vitals_food_remaining"),
                )
            }

            Surface(
                color = if (isFoodOverflow) LabSemanticColors.AlertRedBg else LabSemanticColors.VerifiedGreenBg,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vitals_food_consumed_preview"),
            ) {
                Text(
                    text = if (isFoodOverflow) {
                        strings.dailyVitalsFoodOverflowErr
                    } else {
                        String.format(Locale.US, strings.foodConsumedPreviewFmt, netFoodConsumedG)
                    },
                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 14.sp),
                    color = if (isFoodOverflow) LabSemanticColors.AlertRed else LabSemanticColors.VerifiedGreen,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Row 3: Observed Clinical Symptom (Text + Standard Lexicon Picker) + Notes
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.weight(1.25f)) {
                    OutlinedTextField(
                        value = obsFindingInput,
                        onValueChange = { updated ->
                            obsFindingInput = updated.take(120)
                            if (updated.isNotBlank() && updated != strings.normalLexiconItem && obsSeverity == ObsSeverity.NONE) {
                                obsSeverity = ObsSeverity.MILD
                            } else if (updated == strings.normalLexiconItem) {
                                obsSeverity = ObsSeverity.NONE
                            }
                        },
                        label = { Text(strings.dailyVitalsObsSymptomLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text(strings.dailyVitalsObsSymptomHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(
                                onClick = { showSymptomMenu = true },
                                modifier = Modifier.testTag("vitals_symptom_picker_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = strings.dailyVitalsObsPresetCd,
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_vitals_obs_finding"),
                    )
                    DropdownMenu(
                        expanded = showSymptomMenu,
                        onDismissRequest = { showSymptomMenu = false },
                    ) {
                        strings.obsLexicon.forEachIndexed { idx, lexiconItem ->
                            DropdownMenuItem(
                                text = { Text(lexiconItem, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                onClick = {
                                    obsFindingInput = lexiconItem
                                    obsSeverity = if (lexiconItem == strings.normalLexiconItem) {
                                        ObsSeverity.NONE
                                    } else if (obsSeverity == ObsSeverity.NONE) {
                                        ObsSeverity.MILD
                                    } else {
                                        obsSeverity
                                    }
                                    showSymptomMenu = false
                                },
                                modifier = Modifier.testTag("vitals_symptom_option_$idx"),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it.take(300) },
                    label = { Text(strings.cageSideNotesLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(0.85f)
                        .testTag("input_vitals_notes"),
                )
            }

            // Row 4: Clinical System Category Dropdown + Compact 4-Level Severity Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(0.36f)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button) { showCategoryMenu = true }
                            .testTag("vitals_obs_category_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = obsCategory,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = strings.dailyVitalsObsCategoryLabel,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showCategoryMenu,
                        onDismissRequest = { showCategoryMenu = false },
                    ) {
                        strings.obsCategories.forEachIndexed { idx, categoryItem ->
                            DropdownMenuItem(
                                text = { Text(categoryItem, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                onClick = {
                                    obsCategory = categoryItem
                                    showCategoryMenu = false
                                },
                                modifier = Modifier.testTag("vitals_obs_category_option_$idx"),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(0.64f)
                        .testTag("vitals_obs_severity_row"),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ObsSeverity.entries.forEach { sev ->
                        val selected = obsSeverity == sev
                        val (bg, fg) = when {
                            !selected -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f) to MaterialTheme.colorScheme.onSurfaceVariant
                            sev == ObsSeverity.NONE -> LabSemanticColors.VerifiedGreenBg to LabSemanticColors.VerifiedGreen
                            sev == ObsSeverity.SEVERE -> LabSemanticColors.AlertRedBg to LabSemanticColors.AlertRed
                            else -> LabSemanticColors.WarningAmberBg to LabSemanticColors.WarningAmber
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = bg,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) fg else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(role = Role.RadioButton) { obsSeverity = sev }
                                .testTag("vitals_severity_${sev.code}"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 2.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = strings.severityShort(sev),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = fg,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val safeDay = studyDay ?: return@Button
                    val safeWeight = weightG ?: return@Button
                    onSubmitVitals(
                        safeDay,
                        safeWeight,
                        foodGivenG,
                        foodRemainingG,
                        parsedTempC,
                        obsCategory.trim(),
                        obsFindingInput.trim(),
                        obsSeverity,
                        notesInput.trim(),
                    )
                },
                enabled = canSubmit,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_weight_button"),
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isStudyLocked) strings.studyLockedBtn else strings.submitVitalsBtn,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
