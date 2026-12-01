package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AnimalSubject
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
    onSubmitVitals: (
        studyDay: Long,
        bodyWeightG: Double,
        foodGivenG: Double,
        foodRemainingG: Double,
        bodyTempC: Double?,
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
    var notesInput by remember(animal.id) { mutableStateOf("") }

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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            // Compact Header + Inline Subject & Weight Delta Pill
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
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonitorWeight,
                            contentDescription = strings.dailyVitalsFormTitle,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.dailyVitalsFormTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${study.studyCode} · ${animal.groupCode} · ${animal.animalCode} · ${animal.cageId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = groupColorFor(animal.groupCode),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (weightDeltaPct != null) {
                    Spacer(Modifier.width(6.dp))
                    val isDropAlert = weightDeltaPct <= -10.0
                    StatusPill(
                        label = String.format(Locale.US, strings.dailyVitalsWeightDeltaPillFmt, weightDeltaPct),
                        containerColor = if (isDropAlert) LabSemanticColors.AlertRedBg else LabSemanticColors.VerifiedGreenBg,
                        contentColor = if (isDropAlert) LabSemanticColors.AlertRed else LabSemanticColors.VerifiedGreen,
                    )
                }
            }

            // Study Day + Measured Body Weight
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = studyDayStr,
                    onValueChange = { studyDayStr = it },
                    label = { Text(strings.studyDayLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    isError = !isDayValid,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("input_vitals_study_day"),
                )
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text(strings.measuredWeightLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    isError = weightInput.isNotBlank() && !isWeightValid,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = {
                        Icon(Icons.Filled.MonitorWeight, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("input_body_weight"),
                )
            }

            if (weightDeltaPct != null && weightDeltaPct <= -10.0) {
                Surface(
                    color = LabSemanticColors.AlertRedBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vitals_weight_drop_alert"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = LabSemanticColors.AlertRed,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = String.format(Locale.US, strings.weightDropAlertFmt, -weightDeltaPct),
                            style = MaterialTheme.typography.bodySmall,
                            color = LabSemanticColors.AlertRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Food Consumption Row (Given & Remaining -> Live Net Consumed)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = foodGivenInput,
                    onValueChange = { foodGivenInput = it },
                    label = { Text(strings.foodGivenLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    isError = !isFoodGivenValid,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = {
                        Icon(Icons.Filled.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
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
                shape = RoundedCornerShape(10.dp),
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
                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = if (isFoodOverflow) LabSemanticColors.AlertRed else LabSemanticColors.VerifiedGreen,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Optional Body Temperature + Notes
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = tempInput,
                    onValueChange = { tempInput = it },
                    label = { Text(strings.dailyVitalsTempOptionalLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text(strings.dailyVitalsTempNormalHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingText = if (!isTempValid) {
                        { Text(strings.dailyVitalsInvalidTempErr, maxLines = 1) }
                    } else null,
                    isError = !isTempValid,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = {
                        Icon(Icons.Filled.DeviceThermostat, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_vitals_body_temp"),
                )
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text(strings.cageSideNotesLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("input_vitals_notes"),
                )
            }

            if (parsedTempC != null && isTempValid && (parsedTempC < 36.5 || parsedTempC > 38.5)) {
                Surface(
                    color = LabSemanticColors.WarningAmberBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vitals_temp_alert"),
                ) {
                    Text(
                        text = String.format(Locale.US, strings.dailyVitalsTempAlertFmt, parsedTempC),
                        style = MaterialTheme.typography.bodySmall,
                        color = LabSemanticColors.WarningAmber,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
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
                        notesInput.trim(),
                    )
                },
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_weight_button"),
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isStudyLocked) strings.studyLockedBtn else strings.submitVitalsBtn)
            }
        }
    }
}
