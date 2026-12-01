package com.example.ui.screens

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.AnimalDobHelper
import com.example.data.model.AnimalSex
import com.example.data.model.AnimalStatus
import com.example.data.model.AnimalSubject
import com.example.data.model.CohortGroupHelper
import com.example.data.model.ESignSubmissionMetadata
import com.example.data.model.ESignVerifyResult
import com.example.data.model.InLifeRecord
import com.example.data.model.InLifeRecordType
import com.example.data.model.Study
import com.example.data.model.TestArticle
import com.example.ui.components.ESignDialog
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.LabSemanticColors
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

internal object VivariumRackDirectory {
    val rackKeys = listOf("ALL", "RACK-A", "RACK-B", "RACK-C", "RACK-D", "QUAR")
    val physicalRacks = listOf("RACK-A", "RACK-B", "RACK-C", "RACK-D", "QUAR")
    val allCageIds: List<String> = physicalRacks.flatMap { rack ->
        (1..6).map { slot -> "$rack-%02d".format(Locale.US, slot) }
    }

    fun cagesForRack(rackKey: String): List<String> =
        if (rackKey == "ALL") allCageIds else (1..6).map { slot -> "$rackKey-%02d".format(Locale.US, slot) }

    fun firstEmptyCage(animals: List<AnimalSubject>, preferQuarantine: Boolean): String {
        val occupied = animals.map { it.cageId.trim() }.toSet()
        val ordered = if (preferQuarantine) {
            cagesForRack("QUAR") + allCageIds
        } else {
            listOf("RACK-A", "RACK-B", "RACK-C", "RACK-D").flatMap { cagesForRack(it) } + cagesForRack("QUAR")
        }
        return ordered.firstOrNull { it !in occupied } ?: "RACK-A-01"
    }

    fun buildStatePayloadJson(
        animals: List<AnimalSubject>,
        inLifeRecords: List<InLifeRecord>,
        selectedCageId: String?,
        darkTheme: Boolean,
        isEnglish: Boolean,
    ): String {
        val recordsByAnimal = inLifeRecords.groupBy { it.animalId }
        val animalArr = JSONArray()
        animals.forEach { animal ->
            if (animal.cageId.isNotBlank()) {
                val recs = recordsByAnimal[animal.id].orEmpty()
                val latestTemp = recs.firstOrNull {
                    it.parsedType == InLifeRecordType.TEMPERATURE && it.bodyTempC > 0.0
                }?.bodyTempC ?: 0.0
                val hasRecentFeed = recs.any { it.parsedType == InLifeRecordType.FEEDING }
                animalArr.put(
                    JSONObject().apply {
                        put("cageId", animal.cageId.trim())
                        put("animalCode", animal.animalCode)
                        put("sex", animal.sex)
                        put("groupCode", animal.groupCode)
                        put("status", animal.status)
                        put("species", animal.species)
                        put("latestWeightG", animal.latestWeightG)
                        put("latestTempC", latestTemp)
                        put("recentlyFed", hasRecentFeed)
                    }
                )
            }
        }
        return JSONObject().apply {
            put("darkTheme", darkTheme)
            put("isEnglish", isEnglish)
            put("selectedCageId", selectedCageId ?: "")
            put("animals", animalArr)
        }.toString()
    }
}

internal enum class VivariumOpDialog {
    NONE,
    INTAKE,
    QUARANTINE,
    FEEDING,
    DOSING,
    TEMPERATURE,
    WEIGHT,
    TRANSFER,
}

private class VivariumJsBridge(
    private val mainHandler: Handler,
    private val onReady: () -> Unit,
    private val onSelectCage: (String) -> Unit,
    private val onFallback: () -> Unit,
) {
    @JavascriptInterface
    fun onSceneReady() {
        mainHandler.post { onReady() }
    }

    @JavascriptInterface
    fun onCageSelected(cageId: String) {
        mainHandler.post { onSelectCage(cageId) }
    }

    @JavascriptInterface
    fun onRendererFallback() {
        mainHandler.post { onFallback() }
    }
}

private sealed interface PendingVivariumESign {
    val study: Study
    val animal: AnimalSubject
    val studyDay: Long

    data class Quarantine(
        override val study: Study,
        override val animal: AnimalSubject,
        override val studyDay: Long,
        val targetStatus: AnimalStatus,
        val targetCageId: String,
        val finding: String,
        val notes: String,
    ) : PendingVivariumESign

    data class Feeding(
        override val study: Study,
        override val animal: AnimalSubject,
        override val studyDay: Long,
        val foodGivenG: Double,
        val foodRemainingG: Double,
        val notes: String,
    ) : PendingVivariumESign

    data class Dosing(
        override val study: Study,
        override val animal: AnimalSubject,
        override val studyDay: Long,
        val doseTargetMgKg: Double,
        val doseVolumeMl: Double,
        val doseRoute: String,
        val testArticleLot: String,
        val notes: String,
    ) : PendingVivariumESign

    data class Temperature(
        override val study: Study,
        override val animal: AnimalSubject,
        override val studyDay: Long,
        val bodyTempC: Double,
        val notes: String,
    ) : PendingVivariumESign

    data class Weight(
        override val study: Study,
        override val animal: AnimalSubject,
        override val studyDay: Long,
        val weightG: Double,
        val foodRemainingG: Double,
        val notes: String,
    ) : PendingVivariumESign
}

@Composable
fun Vivarium3DScreen(
    studies: List<Study>,
    animals: List<AnimalSubject>,
    inLifeRecords: List<InLifeRecord>,
    testArticles: List<TestArticle>,
    isMutating: Boolean,
    snackbarHostState: SnackbarHostState,
    operatorName: String = "",
    operatorId: String = "",
    expectedUsernameHint: String = "",
    needsPasswordSetup: Boolean = false,
    onAuthenticateESign: (suspend (String, String, String) -> ESignVerifyResult)? = null,
    onBack: () -> Unit,
    onEnrollAnimal: (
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
    ) -> Unit,
    onUpdateAnimalStatus: (animal: AnimalSubject, newStatus: AnimalStatus, newCageId: String, reason: String) -> Unit,
    onCaptureQuarantine: (
        study: Study,
        animal: AnimalSubject,
        studyDay: Long,
        targetStatus: AnimalStatus,
        targetCageId: String,
        finding: String,
        notes: String,
        eSign: ESignSubmissionMetadata?,
    ) -> Unit,
    onCaptureFeeding: (
        study: Study,
        animal: AnimalSubject,
        studyDay: Long,
        foodGivenG: Double,
        foodRemainingG: Double,
        notes: String,
        eSign: ESignSubmissionMetadata?,
    ) -> Unit,
    onCaptureDosing: (
        study: Study,
        animal: AnimalSubject,
        studyDay: Long,
        doseTargetMgKg: Double,
        doseVolumeMl: Double,
        doseRoute: String,
        testArticleLot: String,
        notes: String,
        eSign: ESignSubmissionMetadata?,
    ) -> Unit,
    onCaptureTemperature: (
        study: Study,
        animal: AnimalSubject,
        studyDay: Long,
        bodyTempC: Double,
        notes: String,
        eSign: ESignSubmissionMetadata?,
    ) -> Unit,
    onCaptureWeight: (
        study: Study,
        animal: AnimalSubject,
        studyDay: Long,
        weightG: Double,
        foodRemainingG: Double,
        notes: String,
        eSign: ESignSubmissionMetadata?,
    ) -> Unit,
) {
    val strings = LocalStrings.current
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    var selectedRack by remember { mutableStateOf("ALL") }
    var selectedCageId by remember { mutableStateOf<String?>(null) }
    var showSlotStrip by remember { mutableStateOf(false) }
    var dockCollapsed by remember { mutableStateOf(false) }
    var activeDialog by remember { mutableStateOf(VivariumOpDialog.NONE) }
    var pendingESign by remember { mutableStateOf<PendingVivariumESign?>(null) }
    var sceneReady by remember { mutableStateOf(false) }
    var rendererUnavailable by remember { mutableStateOf(false) }
    var webViewGeneration by remember { mutableStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler {
        if (pendingESign != null) {
            pendingESign = null
        } else if (activeDialog != VivariumOpDialog.NONE) {
            activeDialog = VivariumOpDialog.NONE
        } else if (selectedCageId != null) {
            selectedCageId = null
        } else {
            onBack()
        }
    }

    val animalsByCage = remember(animals) {
        animals.filter { it.cageId.isNotBlank() }.associateBy { it.cageId.trim() }
    }
    val selectedAnimal = selectedCageId?.let { animalsByCage[it] }
    val selectedAnimalStudy = selectedAnimal?.let { an ->
        studies.firstOrNull { it.id == an.studyId }
    } ?: studies.firstOrNull()

    val selectedTelemetry = remember(selectedAnimal, inLifeRecords) {
        if (selectedAnimal == null) null
        else {
            val recs = inLifeRecords.filter { it.animalId == selectedAnimal.id }
            val latestTemp = recs.firstOrNull { it.parsedType == InLifeRecordType.TEMPERATURE }?.bodyTempC
            val latestFeed = recs.firstOrNull {
                it.parsedType == InLifeRecordType.FEEDING || it.parsedType == InLifeRecordType.BODY_WEIGHT
            }
            Triple(latestTemp, latestFeed?.foodRemainingG, latestFeed?.foodGivenG)
        }
    }

    val stateJson = remember(animals, inLifeRecords, selectedCageId, isDarkTheme, strings.isEnglish) {
        VivariumRackDirectory.buildStatePayloadJson(
            animals = animals,
            inLifeRecords = inLifeRecords,
            selectedCageId = selectedCageId,
            darkTheme = isDarkTheme,
            isEnglish = strings.isEnglish,
        )
    }

    LaunchedEffect(sceneReady, rendererUnavailable, stateJson) {
        if (sceneReady && !rendererUnavailable) {
            runCatching {
                webViewRef?.evaluateJavascript(
                    "window.VivariumBridge && window.VivariumBridge.updateState($stateJson);",
                    null,
                )
            }
        }
    }

    fun focusRackIn3D(rackKey: String) {
        selectedRack = rackKey
        if (rackKey != "ALL") showSlotStrip = true
        if (sceneReady && !rendererUnavailable) {
            runCatching {
                webViewRef?.evaluateJavascript(
                    "window.VivariumBridge && window.VivariumBridge.focusRack(${JSONObject.quote(rackKey)});",
                    null,
                )
            }
        }
    }

    fun selectCageIn3D(cageId: String) {
        selectedCageId = cageId
        dockCollapsed = false
        if (sceneReady && !rendererUnavailable) {
            runCatching {
                webViewRef?.evaluateJavascript(
                    "window.VivariumBridge && window.VivariumBridge.focusCage(${JSONObject.quote(cageId)});",
                    null,
                )
            }
        }
    }

    fun triggerPulseIn3D(cageId: String, opType: String) {
        if (sceneReady && !rendererUnavailable) {
            runCatching {
                webViewRef?.evaluateJavascript(
                    "window.VivariumBridge && window.VivariumBridge.triggerCageEffect(${JSONObject.quote(cageId)}, ${JSONObject.quote(opType)});",
                    null,
                )
            }
        }
    }

    val occupiedCount = remember(animalsByCage) {
        VivariumRackDirectory.allCageIds.count { animalsByCage.containsKey(it) }
    }
    val quarantineCount = remember(animals) {
        animals.count { it.parsedStatus == AnimalStatus.QUARANTINE }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-bleed local Three.js 3D WebView viewport with crash-safe interactive rack map fallback
            if (!rendererUnavailable) {
                androidx.compose.runtime.key(webViewGeneration) {
                    VivariumWebViewport(
                        onWebViewCreated = { webViewRef = it },
                        onSceneReady = { sceneReady = true },
                        onCageSelectedFrom3D = { cageId ->
                            selectedCageId = cageId
                            dockCollapsed = false
                        },
                        onRendererUnavailable = {
                            sceneReady = false
                            webViewRef = null
                            rendererUnavailable = true
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            } else {
                VivariumInteractiveFallbackMap(
                    selectedRack = selectedRack,
                    selectedCageId = selectedCageId,
                    animalsByCage = animalsByCage,
                    isEnglish = strings.isEnglish,
                    onSelectCage = { cageId -> selectCageIn3D(cageId) },
                    onRetry3D = {
                        rendererUnavailable = false
                        sceneReady = false
                        webViewGeneration++
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Top Floating Compact HUD Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    tonalElevation = 4.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("vivarium_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.backToPreviousCd,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = strings.vivariumScreenTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = LabSemanticColors.InLifeCyan.copy(alpha = 0.16f),
                                ) {
                                    Text(
                                        text = strings.vivariumEnvPill,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LabSemanticColors.InLifeCyan,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = "${
                                    String.format(
                                        Locale.US,
                                        strings.vivariumSummaryOccupiedFmt,
                                        occupiedCount,
                                        VivariumRackDirectory.allCageIds.size,
                                    )
                                } · ${String.format(Locale.US, strings.vivariumSummaryQuarFmt, quarantineCount)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("vivarium_summary_counts"),
                            )
                        }
                        IconButton(
                            onClick = { showSlotStrip = !showSlotStrip },
                            modifier = Modifier.testTag("vivarium_toggle_grid_picker"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GridView,
                                contentDescription = strings.vivariumScreenTitle,
                                tint = if (showSlotStrip) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        IconButton(
                            onClick = {
                                selectedCageId = null
                                focusRackIn3D("ALL")
                            },
                            modifier = Modifier.testTag("vivarium_reset_camera"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = strings.vivariumResetCameraCd,
                            )
                        }
                    }
                }

                // Rack Camera Quick-Focus Strip
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                ) {
                    items(VivariumRackDirectory.rackKeys) { rackKey ->
                        val isSelected = selectedRack == rackKey
                        val label = when (rackKey) {
                            "ALL" -> strings.vivariumRackAll
                            "QUAR" -> strings.vivariumRackQuar
                            else -> rackKey
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = { focusRackIn3D(rackKey) },
                            label = {
                                Text(
                                    text = label,
                                    style = LabMonoTextStyle,
                                    maxLines = 1,
                                )
                            },
                            modifier = Modifier.testTag("vivarium_rack_$rackKey"),
                        )
                    }
                }

                // Optional Quick Cage-Slot Selector (syncs 2D strip <-> 3D raycast)
                AnimatedVisibility(visible = showSlotStrip) {
                    val slotCages = remember(selectedRack) { VivariumRackDirectory.cagesForRack(selectedRack) }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        tonalElevation = 2.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    ) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(slotCages) { cageId ->
                                val occAnimal = animalsByCage[cageId]
                                val dotColor = when {
                                    occAnimal == null -> MaterialTheme.colorScheme.outline
                                    occAnimal.parsedStatus == AnimalStatus.QUARANTINE -> LabSemanticColors.WarningAmber
                                    occAnimal.parsedStatus == AnimalStatus.MORIBUND || occAnimal.parsedStatus == AnimalStatus.FOUND_DEAD -> LabSemanticColors.AlertRed
                                    else -> LabSemanticColors.VerifiedGreen
                                }
                                val isSel = selectedCageId == cageId
                                Surface(
                                    onClick = { selectCageIn3D(cageId) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                    border = if (isSel) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("vivarium_slot_$cageId"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(dotColor),
                                        )
                                        Column {
                                            Text(
                                                text = cageId,
                                                style = LabMonoTextStyle,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(
                                                text = occAnimal?.animalCode ?: strings.vivariumEmptyCageBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Compact Collapsible Cage Inspector & Operations Dock
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                AnimatedVisibility(
                    visible = selectedCageId == null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Surface(
                        onClick = {
                            val firstOccupied = VivariumRackDirectory.allCageIds.firstOrNull { animalsByCage.containsKey(it) }
                                ?: "RACK-A-01"
                            selectCageIn3D(firstOccupied)
                        },
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                        tonalElevation = 4.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .heightIn(min = 48.dp)
                            .testTag("vivarium_tap_hint_pill"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = strings.vivariumTapHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = selectedCageId != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    val cageId = selectedCageId ?: return@AnimatedVisibility
                    VivariumCageDockCard(
                        cageId = cageId,
                        animal = selectedAnimal,
                        latestTempC = selectedTelemetry?.first,
                        latestFoodRemainingG = selectedTelemetry?.second,
                        latestFoodGivenG = selectedTelemetry?.third,
                        collapsed = dockCollapsed,
                        isMutating = isMutating,
                        onToggleCollapse = { dockCollapsed = !dockCollapsed },
                        onDismiss = { selectedCageId = null },
                        onOpenDialog = { dialog -> activeDialog = dialog },
                        modifier = Modifier
                            .widthIn(max = 620.dp)
                            .fillMaxWidth()
                            .testTag("vivarium_cage_dock"),
                    )
                }
            }
        }
    }

    // Operation Modals
    val activeCageId = selectedCageId
    if (activeCageId != null) {
        when (activeDialog) {
            VivariumOpDialog.INTAKE -> {
                VivariumIntakeDialog(
                    targetCageId = activeCageId,
                    studies = studies,
                    allAnimals = animals,
                    isMutating = isMutating,
                    onDismiss = { activeDialog = VivariumOpDialog.NONE },
                    onEnrollNew = { study, animalCode, species, strain, sex, dob, groupCode, groupLabel, dose, rfid, weight, isQuar ->
                        val initStatus = if (isQuar) AnimalStatus.QUARANTINE else AnimalStatus.ACTIVE
                        onEnrollAnimal(
                            study, animalCode, species, strain, sex, dob,
                            groupCode, groupLabel, dose, activeCageId, rfid, weight, initStatus,
                        )
                        triggerPulseIn3D(activeCageId, if (isQuar) "QUARANTINE" else "INTAKE")
                        activeDialog = VivariumOpDialog.NONE
                    },
                    onMoveExisting = { animal, reason ->
                        onUpdateAnimalStatus(animal, animal.parsedStatus, activeCageId, reason)
                        triggerPulseIn3D(activeCageId, "INTAKE")
                        activeDialog = VivariumOpDialog.NONE
                    },
                )
            }

            VivariumOpDialog.QUARANTINE -> if (selectedAnimal != null && selectedAnimalStudy != null) {
                val suggestedReleaseCage = remember(animals) {
                    VivariumRackDirectory.firstEmptyCage(animals, preferQuarantine = false)
                }
                val suggestedQuarCage = remember(animals) {
                    VivariumRackDirectory.firstEmptyCage(animals, preferQuarantine = true)
                }
                VivariumQuarantineDialog(
                    animal = selectedAnimal,
                    suggestedReleaseCage = suggestedReleaseCage,
                    suggestedQuarCage = suggestedQuarCage,
                    isMutating = isMutating,
                    onDismiss = { activeDialog = VivariumOpDialog.NONE },
                    onConfirm = { targetStatus, newCageId, finding, notes ->
                        val cleanCage = newCageId.trim().ifBlank { selectedAnimal.cageId }
                        pendingESign = PendingVivariumESign.Quarantine(
                            study = selectedAnimalStudy,
                            animal = selectedAnimal,
                            studyDay = 1L,
                            targetStatus = targetStatus,
                            targetCageId = cleanCage,
                            finding = finding,
                            notes = notes,
                        )
                        activeDialog = VivariumOpDialog.NONE
                    },
                )
            }

            VivariumOpDialog.FEEDING -> if (selectedAnimal != null && selectedAnimalStudy != null) {
                VivariumFeedingDialog(
                    animal = selectedAnimal,
                    isMutating = isMutating,
                    onDismiss = { activeDialog = VivariumOpDialog.NONE },
                    onConfirm = { studyDay, givenG, remG, notes ->
                        pendingESign = PendingVivariumESign.Feeding(
                            study = selectedAnimalStudy,
                            animal = selectedAnimal,
                            studyDay = studyDay,
                            foodGivenG = givenG,
                            foodRemainingG = remG,
                            notes = notes,
                        )
                        activeDialog = VivariumOpDialog.NONE
                    },
                )
            }

            VivariumOpDialog.DOSING -> if (selectedAnimal != null && selectedAnimalStudy != null) {
                VivariumDosingDialog(
                    animal = selectedAnimal,
                    testArticles = testArticles,
                    isMutating = isMutating,
                    onDismiss = { activeDialog = VivariumOpDialog.NONE },
                    onConfirm = { studyDay, targetDose, volumeMl, route, lot, notes ->
                        pendingESign = PendingVivariumESign.Dosing(
                            study = selectedAnimalStudy,
                            animal = selectedAnimal,
                            studyDay = studyDay,
                            doseTargetMgKg = targetDose,
                            doseVolumeMl = volumeMl,
                            doseRoute = route,
                            testArticleLot = lot,
                            notes = notes,
                        )
                        activeDialog = VivariumOpDialog.NONE
                    },
                )
            }

            VivariumOpDialog.TEMPERATURE -> if (selectedAnimal != null && selectedAnimalStudy != null) {
                VivariumTemperatureDialog(
                    animal = selectedAnimal,
                    initialTempC = selectedTelemetry?.first ?: 37.3,
                    isMutating = isMutating,
                    onDismiss = { activeDialog = VivariumOpDialog.NONE },
                    onConfirm = { studyDay, tempC, notes ->
                        pendingESign = PendingVivariumESign.Temperature(
                            study = selectedAnimalStudy,
                            animal = selectedAnimal,
                            studyDay = studyDay,
                            bodyTempC = tempC,
                            notes = notes,
                        )
                        activeDialog = VivariumOpDialog.NONE
                    },
                )
            }

            VivariumOpDialog.WEIGHT -> if (selectedAnimal != null && selectedAnimalStudy != null) {
                VivariumWeightDialog(
                    animal = selectedAnimal,
                    isMutating = isMutating,
                    onDismiss = { activeDialog = VivariumOpDialog.NONE },
                    onConfirm = { studyDay, weightG, foodRemG, notes ->
                        pendingESign = PendingVivariumESign.Weight(
                            study = selectedAnimalStudy,
                            animal = selectedAnimal,
                            studyDay = studyDay,
                            weightG = weightG,
                            foodRemainingG = foodRemG,
                            notes = notes,
                        )
                        activeDialog = VivariumOpDialog.NONE
                    },
                )
            }

            VivariumOpDialog.TRANSFER -> if (selectedAnimal != null) {
                VivariumTransferDialog(
                    animal = selectedAnimal,
                    animals = animals,
                    isMutating = isMutating,
                    onDismiss = { activeDialog = VivariumOpDialog.NONE },
                    onConfirm = { destCage, reason ->
                        val clean = destCage.trim().ifBlank { selectedAnimal.cageId }
                        onUpdateAnimalStatus(selectedAnimal, selectedAnimal.parsedStatus, clean, reason)
                        selectedCageId = clean
                        triggerPulseIn3D(clean, "INTAKE")
                        activeDialog = VivariumOpDialog.NONE
                    },
                )
            }

            VivariumOpDialog.NONE -> Unit
        }

        pendingESign?.let { pending ->
            val summary = when (pending) {
                is PendingVivariumESign.Quarantine -> String.format(
                    Locale.US,
                    strings.eSignSubmitQuarantineSummaryFmt,
                    pending.studyDay,
                    strings.animalStatus(pending.targetStatus),
                    pending.targetCageId,
                )
                is PendingVivariumESign.Feeding -> String.format(
                    Locale.US,
                    strings.eSignSubmitFeedingSummaryFmt,
                    pending.studyDay,
                    pending.foodGivenG,
                    pending.foodRemainingG,
                    (pending.foodGivenG - pending.foodRemainingG).coerceAtLeast(0.0),
                )
                is PendingVivariumESign.Dosing -> String.format(
                    Locale.US,
                    strings.eSignSubmitDosingSummaryFmt,
                    pending.studyDay,
                    pending.doseTargetMgKg,
                    pending.doseVolumeMl,
                    pending.doseRoute,
                )
                is PendingVivariumESign.Temperature -> String.format(
                    Locale.US,
                    strings.eSignSubmitTempSummaryFmt,
                    pending.studyDay,
                    pending.bodyTempC,
                )
                is PendingVivariumESign.Weight -> String.format(
                    Locale.US,
                    strings.eSignSubmitWeightSummaryFmt,
                    pending.studyDay,
                    pending.weightG,
                    pending.foodRemainingG,
                )
            }
            ESignDialog(
                targetTitle = "${pending.study.studyCode} / ${pending.animal.animalCode} · Day ${pending.studyDay}",
                allowLockOption = false,
                signerName = operatorName,
                signerId = operatorId,
                operationSummary = summary,
                expectedUsernameHint = expectedUsernameHint,
                needsPasswordSetup = needsPasswordSetup,
                onAuthenticate = onAuthenticateESign,
                onDismiss = { pendingESign = null },
                onConfirm = { verifiedUsername, meaning, reason, _ ->
                    val eSign = ESignSubmissionMetadata(
                        signedByUsername = verifiedUsername,
                        signatureMeaning = meaning,
                        reason = reason,
                    )
                    when (pending) {
                        is PendingVivariumESign.Quarantine -> {
                            onCaptureQuarantine(
                                pending.study,
                                pending.animal,
                                pending.studyDay,
                                pending.targetStatus,
                                pending.targetCageId,
                                pending.finding,
                                pending.notes,
                                eSign,
                            )
                            selectedCageId = pending.targetCageId
                            triggerPulseIn3D(pending.targetCageId, "QUARANTINE")
                        }
                        is PendingVivariumESign.Feeding -> {
                            onCaptureFeeding(
                                pending.study,
                                pending.animal,
                                pending.studyDay,
                                pending.foodGivenG,
                                pending.foodRemainingG,
                                pending.notes,
                                eSign,
                            )
                            triggerPulseIn3D(activeCageId, "FEEDING")
                        }
                        is PendingVivariumESign.Dosing -> {
                            onCaptureDosing(
                                pending.study,
                                pending.animal,
                                pending.studyDay,
                                pending.doseTargetMgKg,
                                pending.doseVolumeMl,
                                pending.doseRoute,
                                pending.testArticleLot,
                                pending.notes,
                                eSign,
                            )
                            triggerPulseIn3D(activeCageId, "DOSING")
                        }
                        is PendingVivariumESign.Temperature -> {
                            onCaptureTemperature(
                                pending.study,
                                pending.animal,
                                pending.studyDay,
                                pending.bodyTempC,
                                pending.notes,
                                eSign,
                            )
                            triggerPulseIn3D(activeCageId, "TEMPERATURE")
                        }
                        is PendingVivariumESign.Weight -> {
                            onCaptureWeight(
                                pending.study,
                                pending.animal,
                                pending.studyDay,
                                pending.weightG,
                                pending.foodRemainingG,
                                pending.notes,
                                eSign,
                            )
                            triggerPulseIn3D(activeCageId, "BODY_WEIGHT")
                        }
                    }
                    pendingESign = null
                },
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun VivariumWebViewport(
    onWebViewCreated: (WebView) -> Unit,
    onSceneReady: () -> Unit,
    onCageSelectedFrom3D: (String) -> Unit,
    onRendererUnavailable: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                webViewInstance?.apply {
                    stopLoading()
                    (parent as? ViewGroup)?.removeView(this)
                    removeAllViews()
                    destroy()
                }
            }
            webViewInstance = null
        }
    }

    AndroidView(
        modifier = modifier.testTag("vivarium_webgl_view"),
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                }
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    allowFileAccess = false
                    allowContentAccess = false
                    cacheMode = WebSettings.LOAD_DEFAULT
                    useWideViewPort = true
                    loadWithOverviewMode = true
                }
                addJavascriptInterface(
                    VivariumJsBridge(
                        mainHandler = mainHandler,
                        onReady = onSceneReady,
                        onSelectCage = onCageSelectedFrom3D,
                        onFallback = onRendererUnavailable,
                    ),
                    "AndroidBridge",
                )
                webViewClient = object : WebViewClient() {
                    override fun onRenderProcessGone(
                        view: WebView?,
                        detail: RenderProcessGoneDetail?,
                    ): Boolean {
                        runCatching {
                            (view?.parent as? ViewGroup)?.removeView(view)
                            view?.destroy()
                        }
                        webViewInstance = null
                        mainHandler.post { onRendererUnavailable() }
                        return true
                    }

                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?,
                    ): WebResourceResponse? {
                        val url = request?.url ?: return super.shouldInterceptRequest(view, request)
                        if (url.host != "vivarium.local") {
                            return super.shouldInterceptRequest(view, request)
                        }
                        val rawPath = url.path?.trimStart('/') ?: return null
                        val assetPath = if (rawPath.startsWith("assets/")) {
                            rawPath.removePrefix("assets/")
                        } else {
                            "vivarium/$rawPath"
                        }
                        return try {
                            val stream = context.assets.open(assetPath)
                            val mime = when {
                                assetPath.endsWith(".html") -> "text/html"
                                assetPath.endsWith(".js") || assetPath.endsWith(".mjs") -> "application/javascript"
                                assetPath.endsWith(".css") -> "text/css"
                                assetPath.endsWith(".json") -> "application/json"
                                else -> "application/octet-stream"
                            }
                            WebResourceResponse(mime, "UTF-8", stream).apply {
                                responseHeaders = mapOf("Access-Control-Allow-Origin" to "*")
                            }
                        } catch (_: Exception) {
                            null
                        }
                    }
                }
                loadUrl(Uri.parse("https://vivarium.local/assets/vivarium/index.html").toString())
                webViewInstance = this
                onWebViewCreated(this)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VivariumInteractiveFallbackMap(
    selectedRack: String,
    selectedCageId: String?,
    animalsByCage: Map<String, AnimalSubject>,
    isEnglish: Boolean,
    onSelectCage: (String) -> Unit,
    onRetry3D: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val racksToShow = remember(selectedRack) {
        if (selectedRack == "ALL") VivariumRackDirectory.physicalRacks else listOf(selectedRack)
    }

    LazyColumn(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .testTag("vivarium_fallback_rack_map"),
        contentPadding = PaddingValues(top = 148.dp, start = 14.dp, end = 14.dp, bottom = 190.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (isEnglish) "Interactive Cleanroom Cage Matrix (Safe Mode)" else "安全屏障笼架交互矩阵（渲染保护模式）",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    FilledTonalButton(onClick = onRetry3D) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEnglish) "Retry 3D" else "重载 3D")
                    }
                }
            }
        }

        items(racksToShow) { rackKey ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = rackKey,
                        style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = if (rackKey == "QUAR") LabSemanticColors.WarningAmber else MaterialTheme.colorScheme.primary,
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        maxItemsInEachRow = 3,
                    ) {
                        VivariumRackDirectory.cagesForRack(rackKey).forEach { cageId ->
                            val occ = animalsByCage[cageId]
                            val isSel = selectedCageId == cageId
                            val accent = when {
                                occ == null -> MaterialTheme.colorScheme.outline
                                occ.parsedStatus == AnimalStatus.QUARANTINE -> LabSemanticColors.WarningAmber
                                occ.parsedStatus == AnimalStatus.MORIBUND || occ.parsedStatus == AnimalStatus.FOUND_DEAD -> LabSemanticColors.AlertRed
                                else -> LabSemanticColors.VerifiedGreen
                            }
                            Surface(
                                onClick = { onSelectCage(cageId) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) MaterialTheme.colorScheme.primaryContainer else accent.copy(alpha = 0.12f),
                                border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) MaterialTheme.colorScheme.primary else accent.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp),
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(cageId, style = LabMonoTextStyle, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = occ?.let { "${it.animalCode} · ${it.groupCode}" } ?: if (isEnglish) "Empty" else "空闲",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun VivariumCageDockCard(
    cageId: String,
    animal: AnimalSubject?,
    latestTempC: Double?,
    latestFoodRemainingG: Double?,
    latestFoodGivenG: Double?,
    collapsed: Boolean,
    isMutating: Boolean,
    onToggleCollapse: () -> Unit,
    onDismiss: () -> Unit,
    onOpenDialog: (VivariumOpDialog) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ViewInAr,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = cageId,
                        style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    when {
                        animal == null -> StatusPill(
                            label = strings.vivariumEmptyCageBadge,
                            containerColor = LabSemanticColors.LockedSlate.copy(alpha = 0.14f),
                            contentColor = LabSemanticColors.LockedSlate,
                        )
                        animal.parsedStatus == AnimalStatus.QUARANTINE -> StatusPill(
                            label = strings.vivariumQuarantineBadge,
                            containerColor = LabSemanticColors.WarningAmber.copy(alpha = 0.14f),
                            contentColor = LabSemanticColors.WarningAmber,
                        )
                        else -> StatusPill(
                            label = "${strings.vivariumOccupiedBadge} · ${animal.groupCode}",
                            containerColor = LabSemanticColors.VerifiedGreen.copy(alpha = 0.14f),
                            contentColor = LabSemanticColors.VerifiedGreen,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleCollapse) {
                        Icon(
                            imageVector = if (collapsed) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.animalListCloseBtn,
                        )
                    }
                }
            }

            if (!collapsed) {
                Spacer(Modifier.height(6.dp))
                if (animal == null) {
                    Text(
                        text = strings.vivariumEmptyRackTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onOpenDialog(VivariumOpDialog.INTAKE) },
                        enabled = !isMutating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("vivarium_op_intake"),
                    ) {
                        Icon(Icons.Filled.AddBox, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.vivariumActionIntake)
                    }
                } else {
                    val tempStr = if (latestTempC != null && latestTempC > 0.0) {
                        String.format(Locale.US, "%.1f°C", latestTempC)
                    } else "--"
                    val feedStr = when {
                        latestFoodGivenG != null && latestFoodGivenG > 0.0 -> String.format(Locale.US, "%.0fg", latestFoodGivenG)
                        latestFoodRemainingG != null && latestFoodRemainingG > 0.0 -> String.format(Locale.US, "余 %.0fg", latestFoodRemainingG)
                        else -> "--"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${animal.animalCode} ${if (animal.parsedSex == AnimalSex.F) "♀" else "♂"} · ${animal.species}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    strings.vivariumLatestTelemetryFmt,
                                    animal.latestWeightG,
                                    tempStr,
                                    feedStr,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        maxItemsInEachRow = 3,
                    ) {
                        CageOpActionButton(
                            label = strings.vivariumActionQuarantine,
                            icon = Icons.Filled.HealthAndSafety,
                            accent = LabSemanticColors.WarningAmber,
                            enabled = !isMutating,
                            onClick = { onOpenDialog(VivariumOpDialog.QUARANTINE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("vivarium_op_quarantine"),
                        )
                        CageOpActionButton(
                            label = strings.vivariumActionFeed,
                            icon = Icons.Filled.Restaurant,
                            accent = LabSemanticColors.VerifiedGreen,
                            enabled = !isMutating,
                            onClick = { onOpenDialog(VivariumOpDialog.FEEDING) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("vivarium_op_feed"),
                        )
                        CageOpActionButton(
                            label = strings.vivariumActionDose,
                            icon = Icons.Filled.Medication,
                            accent = MaterialTheme.colorScheme.primary,
                            enabled = !isMutating,
                            onClick = { onOpenDialog(VivariumOpDialog.DOSING) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("vivarium_op_dose"),
                        )
                        CageOpActionButton(
                            label = strings.vivariumActionTemp,
                            icon = Icons.Filled.DeviceThermostat,
                            accent = LabSemanticColors.AlertRed,
                            enabled = !isMutating,
                            onClick = { onOpenDialog(VivariumOpDialog.TEMPERATURE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("vivarium_op_temp"),
                        )
                        CageOpActionButton(
                            label = strings.vivariumActionWeight,
                            icon = Icons.Filled.MonitorWeight,
                            accent = MaterialTheme.colorScheme.secondary,
                            enabled = !isMutating,
                            onClick = { onOpenDialog(VivariumOpDialog.WEIGHT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("vivarium_op_weight"),
                        )
                        CageOpActionButton(
                            label = strings.vivariumActionTransfer,
                            icon = Icons.Filled.SwapHoriz,
                            accent = LabSemanticColors.InLifeCyan,
                            enabled = !isMutating,
                            onClick = { onOpenDialog(VivariumOpDialog.TRANSFER) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("vivarium_op_transfer"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CageOpActionButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VivariumIntakeDialog(
    targetCageId: String,
    studies: List<Study>,
    allAnimals: List<AnimalSubject>,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onEnrollNew: (
        study: Study,
        animalCode: String,
        species: String,
        strain: String,
        sex: AnimalSex,
        birthDate: String,
        groupCode: String,
        groupLabel: String,
        doseLevelMgKg: Double,
        rfidTag: String,
        baselineWeightG: Double,
        isQuarantine: Boolean,
    ) -> Unit,
    onMoveExisting: (animal: AnimalSubject, reason: String) -> Unit,
) {
    val strings = LocalStrings.current
    var isNewMode by remember { mutableStateOf(true) }
    var selectedStudy by remember(studies) { mutableStateOf(studies.firstOrNull()) }
    val nextNum = remember(allAnimals) { 1001 + allAnimals.size }
    var animalCode by remember { mutableStateOf("${nextNum}M") }
    var species by remember(selectedStudy) {
        mutableStateOf(selectedStudy?.species?.ifBlank { strings.defaultSpecies } ?: strings.defaultSpecies)
    }
    var strain by remember(selectedStudy) {
        mutableStateOf(selectedStudy?.strain?.ifBlank { "SPF级 Sprague-Dawley" } ?: "SPF级 Sprague-Dawley")
    }
    var sex by remember { mutableStateOf(AnimalSex.M) }
    var birthDate by remember { mutableStateOf(AnimalDobHelper.dateWeeksAgo(8)) }
    var showDobPicker by remember { mutableStateOf(false) }
    var groupIndex by remember { mutableStateOf(0) }
    var weightText by remember { mutableStateOf("235.0") }
    var rfidTag by remember { mutableStateOf("RFID-$nextNum") }
    var placeInQuarantine by remember(targetCageId) { mutableStateOf(targetCageId.startsWith("QUAR")) }

    val movableAnimals = remember(allAnimals, targetCageId) {
        allAnimals.filter { it.cageId != targetCageId }
    }
    var selectedExisting by remember(movableAnimals) { mutableStateOf(movableAnimals.firstOrNull()) }
    var moveReason by remember { mutableStateOf(strings.defaultAnimalUpdateReason) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${strings.vivariumActionIntake} · $targetCageId",
                style = MaterialTheme.typography.titleMedium,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isNewMode,
                        onClick = { isNewMode = true },
                        label = { Text(strings.vivariumIntakeNewMode) },
                        modifier = Modifier.testTag("vivarium_intake_mode_new"),
                    )
                    FilterChip(
                        selected = !isNewMode,
                        onClick = { isNewMode = false },
                        label = { Text(strings.vivariumIntakeMoveMode) },
                        modifier = Modifier.testTag("vivarium_intake_mode_move"),
                    )
                }

                if (isNewMode) {
                    if (studies.isEmpty()) {
                        Text(
                            text = strings.groupingNoStudiesSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    } else {
                        Text(strings.entryTargetStudyLabel, style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            studies.forEach { st ->
                                FilterChip(
                                    selected = selectedStudy?.id == st.id,
                                    onClick = { selectedStudy = st },
                                    label = { Text(st.studyCode, style = LabMonoTextStyle) },
                                )
                            }
                        }

                        OutlinedTextField(
                            value = animalCode,
                            onValueChange = { animalCode = it },
                            label = { Text(strings.animalCodeLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("vivarium_intake_animal_code"),
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = species,
                                onValueChange = { species = it },
                                label = { Text(strings.entrySpeciesLabel) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = strain,
                                onValueChange = { strain = it },
                                label = { Text(strings.entryStrainLabel) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AnimalSex.entries.forEach { option ->
                                FilterChip(
                                    selected = sex == option,
                                    onClick = { sex = option },
                                    label = { Text(strings.animalSex(option)) },
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = birthDate,
                                onValueChange = { birthDate = it },
                                label = { Text(strings.entryBirthDateLabel) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            FilledTonalButton(onClick = { showDobPicker = true }) {
                                Text(strings.entryPickDateCd)
                            }
                        }

                        val activeStudy = selectedStudy
                        if (activeStudy != null && activeStudy.doseGroupLabels.isNotEmpty()) {
                            Text(strings.assignCohortLabel, style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                activeStudy.doseGroupLabels.forEachIndexed { idx, label ->
                                    FilterChip(
                                        selected = groupIndex == idx,
                                        onClick = { groupIndex = idx },
                                        label = { Text(CohortGroupHelper.extractGroupCode(label, idx)) },
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { weightText = it },
                                label = { Text(strings.baselineWeightLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = rfidTag,
                                onValueChange = { rfidTag = it },
                                label = { Text("RFID") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = strings.vivariumIntakeQuarantineToggle,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(
                                checked = placeInQuarantine,
                                onCheckedChange = { placeInQuarantine = it },
                                modifier = Modifier.testTag("vivarium_intake_quarantine_switch"),
                            )
                        }
                    }
                } else {
                    if (movableAnimals.isEmpty()) {
                        Text(
                            text = strings.vivariumNoExistingMoveHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(movableAnimals, key = { it.id }) { an ->
                                val isSel = selectedExisting?.id == an.id
                                Surface(
                                    onClick = { selectedExisting = an },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${an.animalCode} (${an.species})",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = an.cageId.ifBlank { "--" },
                                            style = LabMonoTextStyle,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = moveReason,
                            onValueChange = { moveReason = it },
                            label = { Text(strings.changeReasonLabel) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (isNewMode) {
                val st = selectedStudy
                val wt = weightText.toDoubleOrNull() ?: 0.0
                val dobValid = AnimalDobHelper.ageWeeksOrNull(birthDate) != null
                Button(
                    enabled = !isMutating && st != null && animalCode.isNotBlank() && species.isNotBlank() && strain.isNotBlank() && wt > 0 && dobValid,
                    onClick = {
                        if (st != null) {
                            val labels = st.doseGroupLabels
                            val safeIdx = groupIndex.coerceIn(0, (labels.size - 1).coerceAtLeast(0))
                            val gLabel = labels.getOrElse(safeIdx) { "G1: 溶媒对照组 (0 mg/kg)" }
                            val gCode = CohortGroupHelper.extractGroupCode(gLabel, safeIdx)
                            val gDose = CohortGroupHelper.extractDoseMgKg(gLabel)
                            onEnrollNew(
                                st, animalCode, species, strain, sex, birthDate,
                                gCode, gLabel, gDose, rfidTag, wt, placeInQuarantine,
                            )
                        }
                    },
                    modifier = Modifier.testTag("vivarium_confirm_intake"),
                ) {
                    Text(strings.vivariumConfirmIntakeBtn)
                }
            } else {
                val an = selectedExisting
                Button(
                    enabled = !isMutating && an != null && moveReason.isNotBlank(),
                    onClick = {
                        if (an != null) onMoveExisting(an, moveReason)
                    },
                    modifier = Modifier.testTag("vivarium_confirm_move"),
                ) {
                    Text(strings.vivariumConfirmMoveBtn)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )

    if (showDobPicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDobPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            birthDate = fmt.format(Date(millis))
                        }
                        showDobPicker = false
                    },
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showDobPicker = false }) { Text(strings.cancel) }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun VivariumQuarantineDialog(
    animal: AnimalSubject,
    suggestedReleaseCage: String,
    suggestedQuarCage: String,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (targetStatus: AnimalStatus, targetCageId: String, finding: String, notes: String) -> Unit,
) {
    val strings = LocalStrings.current
    val currentlyQuar = animal.parsedStatus == AnimalStatus.QUARANTINE
    var targetStatus by remember {
        mutableStateOf(if (currentlyQuar) AnimalStatus.ACTIVE else AnimalStatus.QUARANTINE)
    }
    var targetCageId by remember(targetStatus) {
        mutableStateOf(if (targetStatus == AnimalStatus.QUARANTINE) suggestedQuarCage else suggestedReleaseCage)
    }
    var finding by remember(targetStatus) {
        mutableStateOf(
            if (targetStatus == AnimalStatus.QUARANTINE) strings.vivariumDefaultQuarFindingHold
            else strings.vivariumDefaultQuarFindingPass
        )
    }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.vivariumActionQuarantine} · ${animal.animalCode}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = targetStatus == AnimalStatus.ACTIVE,
                        onClick = { targetStatus = AnimalStatus.ACTIVE },
                        label = { Text(strings.vivariumQuarActionRelease) },
                        modifier = Modifier.testTag("vivarium_quar_release"),
                    )
                    FilterChip(
                        selected = targetStatus == AnimalStatus.QUARANTINE,
                        onClick = { targetStatus = AnimalStatus.QUARANTINE },
                        label = { Text(strings.vivariumQuarActionHold) },
                        modifier = Modifier.testTag("vivarium_quar_hold"),
                    )
                }
                OutlinedTextField(
                    value = targetCageId,
                    onValueChange = { targetCageId = it },
                    label = { Text(strings.vivariumTargetCageLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("vivarium_quar_target_cage"),
                )
                OutlinedTextField(
                    value = finding,
                    onValueChange = { finding = it },
                    label = { Text(strings.vivariumQuarFindingLabel) },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.cageSideNotesLabel) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isMutating && targetCageId.isNotBlank() && finding.isNotBlank(),
                onClick = { onConfirm(targetStatus, targetCageId, finding, notes) },
                modifier = Modifier.testTag("vivarium_confirm_quarantine"),
            ) {
                Text(strings.confirm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
private fun VivariumFeedingDialog(
    animal: AnimalSubject,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (studyDay: Long, foodGivenG: Double, foodRemainingG: Double, notes: String) -> Unit,
) {
    val strings = LocalStrings.current
    var studyDayText by remember { mutableStateOf("22") }
    var givenText by remember { mutableStateOf("25.0") }
    var remainingText by remember { mutableStateOf("4.5") }
    var notes by remember { mutableStateOf(strings.vivariumWaterNotePreset) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.vivariumActionFeed} · ${animal.animalCode}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = studyDayText,
                        onValueChange = { studyDayText = it },
                        label = { Text(strings.studyDayLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.4f),
                    )
                    OutlinedTextField(
                        value = givenText,
                        onValueChange = { givenText = it },
                        label = { Text(strings.vivariumFoodGivenLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.6f).testTag("vivarium_feed_given_input"),
                    )
                }
                OutlinedTextField(
                    value = remainingText,
                    onValueChange = { remainingText = it },
                    label = { Text(strings.foodRemainingLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.cageSideNotesLabel) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            val day = studyDayText.toLongOrNull() ?: 0L
            val given = givenText.toDoubleOrNull() ?: 0.0
            val rem = remainingText.toDoubleOrNull() ?: 0.0
            Button(
                enabled = !isMutating && day > 0 && given > 0,
                onClick = { onConfirm(day, given, rem, notes) },
                modifier = Modifier.testTag("vivarium_confirm_feed"),
            ) {
                Text(strings.vivariumConfirmFeedBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
private fun VivariumDosingDialog(
    animal: AnimalSubject,
    testArticles: List<TestArticle>,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (studyDay: Long, doseTargetMgKg: Double, volumeMl: Double, route: String, lot: String, notes: String) -> Unit,
) {
    val strings = LocalStrings.current
    var studyDayText by remember { mutableStateOf("22") }
    var concText by remember { mutableStateOf("10.0") }
    var route by remember { mutableStateOf(strings.defaultDoseRoute) }
    var lot by remember(testArticles) {
        mutableStateOf(testArticles.firstOrNull()?.lotNumber ?: "LOT-2026-01")
    }
    var notes by remember { mutableStateOf("") }

    val concVal = concText.toDoubleOrNull() ?: 0.0
    val calculatedVolMl = if (concVal > 0.0 && animal.latestWeightG > 0.0) {
        (animal.latestWeightG / 1000.0) * animal.doseLevelMgKg / concVal
    } else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.vivariumActionDose} · ${animal.animalCode}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = String.format(
                        Locale.US,
                        strings.targetDoseWeightFmt,
                        animal.doseLevelMgKg.toString(),
                        animal.latestWeightG.toString(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = String.format(Locale.US, strings.calcDoseVolFmt, calculatedVolMl),
                    style = LabMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = LabSemanticColors.InLifeCyan,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = studyDayText,
                        onValueChange = { studyDayText = it },
                        label = { Text(strings.studyDayLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.4f),
                    )
                    OutlinedTextField(
                        value = concText,
                        onValueChange = { concText = it },
                        label = { Text(strings.doseConcLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.6f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PO (灌胃)", "IV (静脉)", "SC (皮下)", "IP (腹腔)").forEach { r ->
                        FilterChip(
                            selected = route == r,
                            onClick = { route = r },
                            label = { Text(r, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
                OutlinedTextField(
                    value = lot,
                    onValueChange = { lot = it },
                    label = { Text(strings.testArticleLotLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.cageSideNotesLabel) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            val day = studyDayText.toLongOrNull() ?: 0L
            Button(
                enabled = !isMutating && day > 0 && concVal > 0,
                onClick = { onConfirm(day, animal.doseLevelMgKg, calculatedVolMl, route, lot, notes) },
                modifier = Modifier.testTag("vivarium_confirm_dose"),
            ) {
                Text(strings.submitDosingBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
private fun VivariumTemperatureDialog(
    animal: AnimalSubject,
    initialTempC: Double,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (studyDay: Long, bodyTempC: Double, notes: String) -> Unit,
) {
    val strings = LocalStrings.current
    var studyDayText by remember { mutableStateOf("22") }
    var tempText by remember { mutableStateOf(String.format(Locale.US, "%.1f", initialTempC)) }
    var notes by remember { mutableStateOf("") }

    val parsedTemp = tempText.toDoubleOrNull()
    val isOutOfRange = parsedTemp != null && (parsedTemp < 36.0 || parsedTemp > 39.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.vivariumActionTemp} · ${animal.animalCode}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.vivariumTempNormalHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = studyDayText,
                        onValueChange = { studyDayText = it },
                        label = { Text(strings.studyDayLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.4f),
                    )
                    OutlinedTextField(
                        value = tempText,
                        onValueChange = { tempText = it },
                        label = { Text(strings.vivariumTempInputLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.6f).testTag("vivarium_temp_input"),
                    )
                }
                if (isOutOfRange && parsedTemp != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = LabSemanticColors.AlertRed.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = String.format(Locale.US, strings.vivariumTempAlertFmt, parsedTemp),
                            style = MaterialTheme.typography.bodySmall,
                            color = LabSemanticColors.AlertRed,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.cageSideNotesLabel) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            val day = studyDayText.toLongOrNull() ?: 0L
            Button(
                enabled = !isMutating && day > 0 && parsedTemp != null && parsedTemp in 25.0..45.0,
                onClick = { if (parsedTemp != null) onConfirm(day, parsedTemp, notes) },
                modifier = Modifier.testTag("vivarium_confirm_temp"),
            ) {
                Text(strings.vivariumConfirmTempBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
private fun VivariumWeightDialog(
    animal: AnimalSubject,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (studyDay: Long, weightG: Double, foodRemainingG: Double, notes: String) -> Unit,
) {
    val strings = LocalStrings.current
    var studyDayText by remember { mutableStateOf("22") }
    var weightText by remember { mutableStateOf(String.format(Locale.US, "%.1f", animal.latestWeightG)) }
    var foodRemText by remember { mutableStateOf("6.0") }
    var notes by remember { mutableStateOf("") }

    val parsedWt = weightText.toDoubleOrNull()
    val pctVsBaseline = if (parsedWt != null && animal.baselineWeightG > 0.0) {
        ((parsedWt - animal.baselineWeightG) / animal.baselineWeightG) * 100.0
    } else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.vivariumActionWeight} · ${animal.animalCode}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = studyDayText,
                        onValueChange = { studyDayText = it },
                        label = { Text(strings.studyDayLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.4f),
                    )
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text(strings.measuredWeightLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.6f).testTag("vivarium_weight_input"),
                    )
                }
                if (pctVsBaseline <= -10.0) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = LabSemanticColors.AlertRed.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = String.format(Locale.US, strings.weightDropAlertFmt, pctVsBaseline),
                            style = MaterialTheme.typography.bodySmall,
                            color = LabSemanticColors.AlertRed,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = foodRemText,
                    onValueChange = { foodRemText = it },
                    label = { Text(strings.foodRemainingLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.cageSideNotesLabel) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            val day = studyDayText.toLongOrNull() ?: 0L
            Button(
                enabled = !isMutating && day > 0 && parsedWt != null && parsedWt > 0,
                onClick = { if (parsedWt != null) onConfirm(day, parsedWt, foodRemText.toDoubleOrNull() ?: 0.0, notes) },
                modifier = Modifier.testTag("vivarium_confirm_weight"),
            ) {
                Text(strings.submitWeightBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
private fun VivariumTransferDialog(
    animal: AnimalSubject,
    animals: List<AnimalSubject>,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (targetCageId: String, reason: String) -> Unit,
) {
    val strings = LocalStrings.current
    val occupied = remember(animals) { animals.map { it.cageId.trim() }.toSet() }
    val emptyCages = remember(occupied) {
        VivariumRackDirectory.allCageIds.filter { it !in occupied }
    }
    var destCage by remember(emptyCages) { mutableStateOf(emptyCages.firstOrNull() ?: animal.cageId) }
    var reason by remember { mutableStateOf(strings.defaultAnimalUpdateReason) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.vivariumActionTransfer} · ${animal.animalCode}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (emptyCages.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(emptyCages.take(12)) { cId ->
                            FilterChip(
                                selected = destCage == cId,
                                onClick = { destCage = cId },
                                label = { Text(cId, style = LabMonoTextStyle) },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = destCage,
                    onValueChange = { destCage = it },
                    label = { Text(strings.vivariumTargetCageLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("vivarium_transfer_target_cage"),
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
                enabled = !isMutating && destCage.isNotBlank() && reason.isNotBlank(),
                onClick = { onConfirm(destCage, reason) },
                modifier = Modifier.testTag("vivarium_confirm_transfer"),
            ) {
                Text(strings.saveUpdateBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}
