package com.example

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.audit.AuditLogManager
import com.example.data.audit.AuditModificationEntry
import com.example.data.export.ClinPathExportFormat
import com.example.data.export.ClinPathReportExporter
import com.example.data.export.ClinPathReportFilter
import com.example.data.model.AnimalDobHelper
import com.example.data.model.AnimalGroupAssignment
import com.example.data.model.AnimalHealthStatus
import com.example.data.model.AnimalQrHelper
import com.example.data.model.AnimalQrMatchResult
import com.example.data.model.AnimalScanMatchResult
import com.example.data.model.AnimalSex
import com.example.data.model.AnimalStatus
import com.example.data.model.AnimalSubject
import com.example.data.model.AuditAction
import com.example.data.model.AuditCategory
import com.example.data.model.AuditLog
import com.example.data.model.BiomarkerRangeStatus
import com.example.data.model.ClinPathBiomarker
import com.example.data.model.ClinPathPanel
import com.example.data.model.ClinPathRefRanges
import com.example.data.model.ClinPathSample
import com.example.data.model.ClinPathStatus
import com.example.data.model.CohortGroupHelper
import com.example.data.model.CohortTrendsHelper
import com.example.data.model.ESignErrorCode
import com.example.data.model.ESignSubmissionMetadata
import com.example.data.model.ESignVerifyResult
import com.example.data.model.GlpESignCredentialHelper
import com.example.data.model.InLifeRecord
import com.example.data.model.InLifeRecordType
import com.example.data.model.LabProfile
import com.example.data.model.ObsSeverity
import com.example.data.model.OrgMember
import com.example.data.model.OrgMemberStatus
import com.example.data.model.OrgMembershipSummary
import com.example.data.model.OrgPermission
import com.example.data.model.OrgPlanTier
import com.example.data.model.OrgRole
import com.example.data.model.Organization
import androidx.compose.runtime.mutableStateOf
import com.example.data.model.Study
import com.example.data.model.StudyOverviewHelper
import com.example.data.model.StudyOverviewSummary
import com.example.data.model.StudyStatus
import com.example.data.repository.DemoLimsRepository
import com.example.data.repository.OperationType
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.example.ui.components.AnimalHematologyTrendHelper
import com.example.ui.components.CohortTrendsDashboardCard
import com.example.ui.components.ESignDialog
import com.example.ui.components.StudyOverviewCard
import com.example.ui.adaptive.DisplayScaleDialog
import com.example.ui.adaptive.LocalAdaptiveSpec
import com.example.ui.adaptive.NavChromeType
import com.example.ui.adaptive.WindowWidthTier
import com.example.ui.adaptive.computeAdaptiveLayoutSpec
import com.example.ui.auth.AuthScreen
import com.example.ui.components.generateQrImageBitmap
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppPreferences
import com.example.ui.i18n.AppThemeMode
import com.example.ui.i18n.EnStrings
import com.example.ui.i18n.LocalRegisteredAccount
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.ScreenOrientationMode
import com.example.ui.i18n.ViewportPreset
import com.example.ui.i18n.ZhStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.OrgManagementScreen
import com.example.ui.screens.AnimalEntryScreen
import com.example.ui.screens.AnimalGroupingScreen
import com.example.ui.screens.AnimalListScreen
import com.example.ui.screens.AnimalQrScannerScreen
import com.example.ui.screens.AuditScreen
import com.example.ui.screens.ClinPathEntryScreen
import com.example.ui.screens.InLifeScreen
import com.example.ui.screens.LabsAndPharmacyScreen
import com.example.ui.screens.ManualCategory
import com.example.ui.screens.ManualTargetFeature
import com.example.ui.screens.SummaryAnalyticsHelper
import com.example.ui.screens.SummaryAnalyticsScreen
import com.example.ui.screens.UserManualCatalog
import com.example.ui.screens.UserManualScreen
import com.example.ui.screens.VivariumCageDockCard
import com.example.ui.screens.VivariumRackDirectory
import com.example.ui.theme.PreClinLimsTheme
import com.example.ui.viewmodel.LimsViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Timestamp
import java.io.ByteArrayOutputStream
import java.util.Date
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("PreClin LIMS", appName)
    }

    @Test
    fun `animal weight change pct and safe enum fallback`() {
        val animal = AnimalSubject(
            animalCode = "4001M",
            baselineWeightG = 200.0,
            latestWeightG = 180.0,
        )
        assertEquals(-10.0, animal.weightChangePct, 0.01)
        assertEquals(StudyStatus.PROTOCOL, StudyStatus.fromRaw("UNKNOWN_LEGACY"))
    }

    @Test
    fun `theme and language preferences persist and switch localized strings cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = AppPreferences(context)
        assertEquals(AppThemeMode.SYSTEM, prefs.loadThemeMode())
        assertEquals(AppLanguage.ZH, prefs.loadLanguage())

        prefs.saveThemeMode(AppThemeMode.DARK)
        prefs.saveLanguage(AppLanguage.EN)
        assertEquals(AppThemeMode.DARK, prefs.loadThemeMode())
        assertEquals(AppLanguage.EN, prefs.loadLanguage())

        val zh = stringsFor(AppLanguage.ZH)
        val en = stringsFor(AppLanguage.EN)
        assertEquals("总览", zh.tabWorkbench)
        assertEquals("Workbench", en.tabWorkbench)
        assertFalse(zh.workbenchBadge.contains("provantis", ignoreCase = true))
        assertFalse(en.workbenchBadge.contains("pristima", ignoreCase = true))
    }

    @Test
    fun `demo repository preloads studies and records weight with audit log`() = runTest {
        val demoRepo = DemoLimsRepository()
        val studies = demoRepo.observeStudies("demo_local_user").first()
        val animals = demoRepo.observeAnimals("demo_local_user").first()
        assertTrue(studies.isNotEmpty())
        assertTrue(animals.isNotEmpty())

        val firstStudy = studies.first()
        val firstAnimal = animals.first()
        val initialLogs = demoRepo.observeAuditLogs("demo_local_user").first().size

        val res = demoRepo.recordInLifeData(
            userId = "demo_local_user",
            record = InLifeRecord(
                studyId = firstStudy.id,
                studyCode = firstStudy.studyCode,
                animalId = firstAnimal.id,
                animalCode = firstAnimal.animalCode,
                groupCode = firstAnimal.groupCode,
                recordType = InLifeRecordType.BODY_WEIGHT.code,
                studyDay = 22L,
                bodyWeightG = 275.0,
                foodRemainingG = 18.0,
                operatorName = "Demo 研究员",
            ),
            operatorName = "Demo 研究员",
        )
        assertTrue(res.isSuccess)
        val updatedAnimal = demoRepo.observeAnimals("demo_local_user").first().first { it.id == firstAnimal.id }
        assertEquals(275.0, updatedAnimal.latestWeightG, 0.01)
        val updatedLogs = demoRepo.observeAuditLogs("demo_local_user").first().size
        assertEquals(initialLogs + 1, updatedLogs)
    }

    @Test
    fun `single and batch group assignments plus adding group update live counts and audit log`() = runTest {
        val demoRepo = DemoLimsRepository()
        val study = demoRepo.observeStudies("demo_local_user").first().first()
        val initialAnimals = demoRepo.observeAnimals("demo_local_user").first().filter { it.studyId == study.id }
        val initialLogs = demoRepo.observeAuditLogs("demo_local_user").first().size

        val g1Before = initialAnimals.count { it.groupCode == "G1" }
        val g4Animal = initialAnimals.first { it.groupCode == "G4" }
        val g4Before = initialAnimals.count { it.groupCode == "G4" }

        // Move one G4 dosing animal to G1 vehicle control
        val moveRes = demoRepo.assignAnimalGroup(
            userId = "demo_local_user",
            animal = g4Animal,
            targetGroupCode = "G1",
            targetGroupLabel = "G1: 溶媒对照组 (0 mg/kg)",
            targetDoseMgKg = 0.0,
            newCageId = "RACK-A-99",
            reason = "重新随机入组对照组",
            operatorName = "Demo 研究员",
        )
        assertTrue(moveRes.isSuccess)

        val afterSingle = demoRepo.observeAnimals("demo_local_user").first().filter { it.studyId == study.id }
        assertEquals(g1Before + 1, afterSingle.count { it.groupCode == "G1" })
        assertEquals(g4Before - 1, afterSingle.count { it.groupCode == "G4" })
        val movedAnimal = afterSingle.first { it.id == g4Animal.id }
        assertEquals("G1", movedAnimal.groupCode)
        assertEquals(0.0, movedAnimal.doseLevelMgKg, 0.01)
        assertEquals("RACK-A-99", movedAnimal.cageId)

        // Add a new G5 experimental group and batch assign 2 animals to G5
        val addRes = demoRepo.addStudyDoseGroup(
            userId = "demo_local_user",
            study = study,
            newGroupLabel = "G5: 阳性对照组 (0 mg/kg)",
            reason = "补充阳性对照组",
            operatorName = "Demo 研究员",
        )
        assertTrue(addRes.isSuccess)
        val updatedStudy = demoRepo.observeStudies("demo_local_user").first().first { it.id == study.id }
        assertEquals(study.doseGroupLabels.size + 1, updatedStudy.doseGroupLabels.size)
        assertTrue(updatedStudy.doseGroupLabels.contains("G5: 阳性对照组 (0 mg/kg)"))

        val batchTargets = afterSingle.take(2)
        val batchRes = demoRepo.batchAssignAnimalGroups(
            userId = "demo_local_user",
            assignments = batchTargets.map { animal ->
                AnimalGroupAssignment(
                    animal = animal,
                    targetGroupCode = "G5",
                    targetGroupLabel = "G5: 阳性对照组 (0 mg/kg)",
                    targetDoseMgKg = 0.0,
                )
            },
            reason = "批量转入阳性对照组",
            operatorName = "Demo 研究员",
        )
        assertTrue(batchRes.isSuccess)

        val afterBatch = demoRepo.observeAnimals("demo_local_user").first().filter { it.studyId == study.id }
        assertEquals(2, afterBatch.count { it.groupCode == "G5" })
        val finalLogs = demoRepo.observeAuditLogs("demo_local_user").first().size
        assertEquals(initialLogs + 3, finalLogs)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `cohort helper classification and viewmodel stratified auto-balance allocation`() = runTest {
        assertTrue(CohortGroupHelper.isControlGroup("G1: 溶媒对照组 (0 mg/kg)", 0.0))
        assertTrue(CohortGroupHelper.isControlGroup("G5: Positive Control (0 mg/kg)", 0.0))
        assertFalse(CohortGroupHelper.isControlGroup("G2: 低剂量组 (15 mg/kg)", 15.0))
        assertEquals(45.0, CohortGroupHelper.extractDoseMgKg("G3: 中剂量组 (45 mg/kg)"), 0.01)

        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Demo 研究员",
                authEmail = "demo@preclin-lims.local",
            )
            advanceUntilIdle()

            val study = demoRepo.observeStudies("demo_local_user").first().first()
            val allAnimals = demoRepo.observeAnimals("demo_local_user").first().filter { it.studyId == study.id }
            // Put everyone into G1 first to make allocation unbalanced
            demoRepo.batchAssignAnimalGroups(
                userId = "demo_local_user",
                assignments = allAnimals.map {
                    AnimalGroupAssignment(it, "G1", study.doseGroupLabels.first(), 0.0)
                },
                reason = "测试前归零分组",
                operatorName = "Demo 研究员",
            )
            assertEquals(allAnimals.size, demoRepo.observeAnimals("demo_local_user").first().count { it.studyId == study.id && it.groupCode == "G1" })

            vm.autoBalanceStudyGroups(study, demoRepo.observeAnimals("demo_local_user").first().filter { it.studyId == study.id }, "分层均衡分组测试")
            advanceUntilIdle()

            val rebalanced = demoRepo.observeAnimals("demo_local_user").first().filter { it.studyId == study.id }
            val countsByGroup = listOf("G1", "G2", "G3", "G4").map { code -> rebalanced.count { it.groupCode == code } }
            // 8 animals distributed evenly across 4 cohorts -> 2 per group
            assertEquals(listOf(2, 2, 2, 2), countsByGroup)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `animal entry persists animalCode, species, strain, sex, birthDate and rejects invalid fields`() = runTest {
        val now = 1794960000000L // fixed UTC reference timestamp
        val dob8w = AnimalDobHelper.dateWeeksAgo(8, now)
        assertEquals(8, AnimalDobHelper.ageWeeksOrNull(dob8w, now))
        assertEquals(null, AnimalDobHelper.ageWeeksOrNull("not-a-date", now))
        assertEquals(null, AnimalDobHelper.ageWeeksOrNull("2099-01-01", now))

        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Demo 研究员",
                authEmail = "demo@preclin-lims.local",
            )
            advanceUntilIdle()

            val study = demoRepo.observeStudies("demo_local_user").first().first()
            val logsBefore = demoRepo.observeAuditLogs("demo_local_user").first().size

            vm.enrollAnimal(
                study = study,
                animalCode = "9001F",
                species = "C57BL/6小鼠",
                strain = "SPF级 C57BL/6J",
                sex = AnimalSex.F,
                birthDate = "2026-09-01",
                groupCode = "G2",
                groupLabel = "G2: 低剂量组 (15 mg/kg)",
                doseLevelMgKg = 15.0,
                cageId = "RACK-B-09",
                rfidTag = "RFID-9001",
                baselineWeightG = 22.4,
                source = "集萃药康 GemPharmatech",
                healthStatus = AnimalHealthStatus.OBSERVATION,
            )
            advanceUntilIdle()

            val animals = demoRepo.observeAnimals("demo_local_user").first()
            val saved = animals.first { it.animalCode == "9001F" }
            assertEquals("C57BL/6小鼠", saved.species)
            assertEquals("SPF级 C57BL/6J", saved.strain)
            assertEquals(AnimalSex.F.code, saved.sex)
            assertEquals("2026-09-01", saved.birthDate)
            assertEquals("G2", saved.groupCode)
            assertEquals(22.4, saved.baselineWeightG, 0.01)
            assertEquals("集萃药康 GemPharmatech", saved.source)
            assertEquals(AnimalHealthStatus.OBSERVATION, saved.parsedHealthStatus)

            // Verify Firestore create payload includes all 19 required fields
            val createMap = saved.toCreateMap()
            assertEquals(19, createMap.size)
            assertEquals("C57BL/6小鼠", createMap["species"])
            assertEquals("SPF级 C57BL/6J", createMap["strain"])
            assertEquals("F", createMap["sex"])
            assertEquals("2026-09-01", createMap["birthDate"])
            assertEquals("集萃药康 GemPharmatech", createMap["source"])
            assertEquals("OBSERVATION", createMap["healthStatus"])

            val logsAfter = demoRepo.observeAuditLogs("demo_local_user").first().size
            assertEquals(logsBefore + 1, logsAfter)

            // Invalid empty species or birthDate must fail cleanly
            val invalidRes = demoRepo.enrollAnimal(
                userId = "demo_local_user",
                animal = saved.copy(id = "", animalCode = "9002M", species = " "),
                operatorName = "Demo 研究员",
            )
            assertTrue(invalidRes.isFailure)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `animal list screen renders animal cards with id species sex and supports sex and search filters`() {
        val demoRepo = DemoLimsRepository()
        val studies = runBlocking { demoRepo.observeStudies("demo_local_user").first() }
        val animals = runBlocking { demoRepo.observeAnimals("demo_local_user").first() }
        val targetMale = animals.first { it.parsedSex == AnimalSex.M }
        val targetFemale = animals.first { it.parsedSex == AnimalSex.F }

        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(LocalStrings provides ZhStrings) {
                    val snackbarHostState = remember { SnackbarHostState() }
                    AnimalListScreen(
                        animalsState = UiState.Success(animals),
                        studies = studies,
                        snackbarHostState = snackbarHostState,
                        onBack = {},
                        onOpenAnimalEntry = {},
                        onOpenStudyDetail = {},
                        onOpenGrouping = {},
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("animal_list_total_count").assertIsDisplayed()
        composeTestRule.onNodeWithTag("animal_list_lazy_column")
            .performScrollToNode(hasTestTag("animal_list_card_${targetMale.animalCode}"))
        composeTestRule.onNodeWithTag("animal_list_card_${targetMale.animalCode}").assertIsDisplayed()
        composeTestRule.onNodeWithText(targetMale.animalCode).assertIsDisplayed()

        composeTestRule.onNodeWithTag("animal_list_lazy_column")
            .performScrollToNode(hasTestTag("animal_list_card_${targetFemale.animalCode}"))
        composeTestRule.onNodeWithTag("animal_list_card_${targetFemale.animalCode}").assertIsDisplayed()

        // Scroll back up to filter chips and filter by Female sex
        composeTestRule.onNodeWithTag("animal_list_lazy_column")
            .performScrollToNode(hasTestTag("animal_list_sex_F"))
        composeTestRule.onNodeWithTag("animal_list_sex_F").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("animal_list_card_${targetMale.animalCode}").assertDoesNotExist()
        composeTestRule.onNodeWithTag("animal_list_lazy_column")
            .performScrollToNode(hasTestTag("animal_list_card_${targetFemale.animalCode}"))
        composeTestRule.onNodeWithTag("animal_list_card_${targetFemale.animalCode}").assertIsDisplayed()

        // Reset to All and search by male animalCode
        composeTestRule.onNodeWithTag("animal_list_lazy_column")
            .performScrollToNode(hasTestTag("animal_list_sex_ALL"))
        composeTestRule.onNodeWithTag("animal_list_sex_ALL").performClick()
        composeTestRule.onNodeWithTag("animal_list_lazy_column")
            .performScrollToNode(hasTestTag("animal_list_search_input"))
        composeTestRule.onNodeWithTag("animal_list_search_input").performTextInput(targetMale.animalCode)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("animal_list_lazy_column")
            .performScrollToNode(hasTestTag("animal_list_card_${targetMale.animalCode}"))
        composeTestRule.onNodeWithTag("animal_list_card_${targetMale.animalCode}").assertIsDisplayed()
        composeTestRule.onNodeWithTag("animal_list_card_${targetFemale.animalCode}").assertDoesNotExist()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `vivarium cage intake quarantine feeding temperature and release update animal state and records`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Demo 研究员",
                authEmail = "demo@preclin-lims.local",
            )
            advanceUntilIdle()

            assertEquals(30, VivariumRackDirectory.allCageIds.size)
            val study = demoRepo.observeStudies("demo_local_user").first().first()

            // 1. Cage intake directly into QUAR-02 as QUARANTINE
            vm.enrollAnimal(
                study = study,
                animalCode = "Q901M",
                species = "SD大鼠",
                strain = "SPF级 SD",
                sex = AnimalSex.M,
                birthDate = "2026-09-01",
                groupCode = "G1",
                groupLabel = "G1: 溶媒对照组 (0 mg/kg)",
                doseLevelMgKg = 0.0,
                cageId = "QUAR-02",
                rfidTag = "RFID-Q901",
                baselineWeightG = 230.0,
                initialStatus = AnimalStatus.QUARANTINE,
            )
            advanceUntilIdle()

            val enrolled = demoRepo.observeAnimals("demo_local_user").first().first { it.animalCode == "Q901M" }
            assertEquals(AnimalStatus.QUARANTINE, enrolled.parsedStatus)
            assertEquals("QUAR-02", enrolled.cageId)

            // 2. Record feeding and body temperature from cage-side
            vm.captureFeeding(study, enrolled, 1L, foodGivenG = 28.5, foodRemainingG = 3.0, notes = "采食正常")
            vm.captureTemperature(study, enrolled, 1L, bodyTempC = 37.6, notes = "肛温正常")
            advanceUntilIdle()

            val inLife = demoRepo.observeInLifeRecords("demo_local_user").first().filter { it.animalId == enrolled.id }
            assertEquals(28.5, inLife.first { it.parsedType == InLifeRecordType.FEEDING }.foodGivenG, 0.01)
            assertEquals(37.6, inLife.first { it.parsedType == InLifeRecordType.TEMPERATURE }.bodyTempC, 0.01)

            // 3. Release from quarantine to RACK-A-04
            vm.captureQuarantineOperation(
                study = study,
                animal = enrolled,
                studyDay = 2L,
                targetStatus = AnimalStatus.ACTIVE,
                targetCageId = "RACK-A-04",
                finding = "检疫期健康无异常，准予放行",
                notes = "转入常规饲养架",
            )
            advanceUntilIdle()

            val released = demoRepo.observeAnimals("demo_local_user").first().first { it.id == enrolled.id }
            assertEquals(AnimalStatus.ACTIVE, released.parsedStatus)
            assertEquals("RACK-A-04", released.cageId)

            // 4. Verify Three.js payload JSON reflects updated cage, temp, and feed telemetry
            val payloadJson = VivariumRackDirectory.buildStatePayloadJson(
                animals = demoRepo.observeAnimals("demo_local_user").first(),
                inLifeRecords = demoRepo.observeInLifeRecords("demo_local_user").first(),
                selectedCageId = "RACK-A-04",
                darkTheme = true,
                isEnglish = false,
            )
            val root = JSONObject(payloadJson)
            assertEquals("RACK-A-04", root.getString("selectedCageId"))
            val arr = root.getJSONArray("animals")
            val q901Json = (0 until arr.length()).map { arr.getJSONObject(it) }
                .first { it.getString("animalCode") == "Q901M" }
            assertEquals("RACK-A-04", q901Json.getString("cageId"))
            assertEquals(37.6, q901Json.getDouble("latestTempC"), 0.01)
            assertTrue(q901Json.getBoolean("recentlyFed"))
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `vivarium cage dock displays intake for empty cage and 6 cage ops for occupied cage`() {
        val sampleAnimal = AnimalSubject(
            id = "a1",
            animalCode = "1001M",
            species = "SD大鼠",
            sex = "M",
            groupCode = "G1",
            cageId = "RACK-A-01",
            latestWeightG = 248.5,
            status = "ACTIVE",
        )

        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(LocalStrings provides ZhStrings) {
                    androidx.compose.foundation.layout.Column {
                        VivariumCageDockCard(
                            cageId = "RACK-D-06",
                            animal = null,
                            latestTempC = null,
                            latestFoodRemainingG = null,
                            latestFoodGivenG = null,
                            collapsed = false,
                            isMutating = false,
                            onToggleCollapse = {},
                            onDismiss = {},
                            onOpenDialog = {},
                        )
                        VivariumCageDockCard(
                            cageId = "RACK-A-01",
                            animal = sampleAnimal,
                            latestTempC = 37.3,
                            latestFoodRemainingG = 6.0,
                            latestFoodGivenG = 25.0,
                            collapsed = false,
                            isMutating = false,
                            onToggleCollapse = {},
                            onDismiss = {},
                            onOpenDialog = {},
                        )
                    }
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("vivarium_op_intake").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vivarium_op_quarantine").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vivarium_op_feed").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vivarium_op_dose").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vivarium_op_temp").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vivarium_op_weight").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vivarium_op_transfer").assertIsDisplayed()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `clinpath sample create and pre-esign edit store animal link, beforeAfter diffs, and block signed edits`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "op_glp_007",
                authDisplayName = "Dr. Lin",
                authEmail = "lin@preclin-lims.local",
            )
            advanceUntilIdle()

            val study = demoRepo.observeStudies("op_glp_007").first().first()
            val animal = demoRepo.observeAnimals("op_glp_007").first().first { it.studyId == study.id }
            val logsBefore = demoRepo.observeAuditLogs("op_glp_007").first().size

            vm.createClinPathSample(
                study = study,
                animal = animal,
                sampleCode = "CP-TEST-881",
                matrix = "Whole Blood / Serum",
                panel = ClinPathPanel.HEMATOLOGY,
                studyDay = 28L,
                wbc = 16.8,
                rbc = 7.4,
                hgb = 142.0,
                plt = 820.0,
                alt = 112.0,
                ast = 175.0,
                bun = 7.2,
                crea = 52.0,
                notes = "复测指标",
            )
            advanceUntilIdle()

            val created = demoRepo.observeClinPathSamples("op_glp_007").first().first { it.sampleCode == "CP-TEST-881" }
            assertEquals(animal.id, created.animalId)
            assertEquals(animal.animalCode, created.animalCode)
            assertTrue(created.abnormalFlags.contains("WBC"))
            assertTrue(created.abnormalFlags.contains("ALT"))

            // Edit un-signed sample -> should succeed and create AuditLog with beforeData, afterData, operatorId
            vm.updateClinPathSample(
                existingSample = created,
                matrix = "Serum",
                panel = ClinPathPanel.BIOCHEMISTRY,
                studyDay = 28L,
                wbc = 9.2,
                rbc = 7.5,
                hgb = 145.0,
                plt = 830.0,
                alt = 54.0,
                ast = 110.0,
                bun = 6.8,
                crea = 48.0,
                notes = "仪器复核后更正",
                reason = "质控复核校正",
            )
            advanceUntilIdle()

            val updated = demoRepo.observeClinPathSamples("op_glp_007").first().first { it.id == created.id }
            assertEquals(54.0, updated.alt, 0.01)
            assertEquals("", updated.abnormalFlags)

            val logs = demoRepo.observeAuditLogs("op_glp_007").first()
            assertEquals(logsBefore + 2, logs.size)
            val editLog = logs.first { it.entityId == created.id && it.parsedAction == AuditAction.UPDATE }
            assertEquals("op_glp_007", editLog.resolvedOperatorId)
            assertTrue(editLog.beforeData.contains("ALT=112.0"))
            assertTrue(editLog.afterData.contains("ALT=54.0"))

            // QA sign sample -> subsequent edit must fail cleanly
            vm.signOffClinPathSample(updated, "本人复核并批准该数据", "QA 审核通过")
            advanceUntilIdle()
            val signed = demoRepo.observeClinPathSamples("op_glp_007").first().first { it.id == created.id }
            assertTrue(signed.qaSigned)

            val lockedEditRes = demoRepo.updateClinPathSample(
                userId = "op_glp_007",
                existingSample = signed,
                updatedSample = signed.copy(alt = 999.0),
                reason = "尝试篡改已锁定样本",
                operatorName = "Dr. Lin",
            )
            assertTrue(lockedEditRes.isFailure)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `clinpath report exporter filters by animal and date range and exports valid csv and pdf`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val day1Millis = 1770000000000L
        val day14Millis = day1Millis + 13L * 24L * 60L * 60L * 1000L

        val animal1 = AnimalSubject(id = "a1", animalCode = "1001M", species = "SD大鼠", sex = "M", groupCode = "G1")
        val animal2 = AnimalSubject(id = "a2", animalCode = "4001M", species = "SD大鼠", sex = "M", groupCode = "G4")
        val sample1 = ClinPathSample(
            id = "s1",
            studyId = "st1",
            studyCode = "GLP-TOX-001",
            animalId = "a1",
            animalCode = "1001M",
            sampleCode = "CP-001",
            studyDay = 1L,
            wbc = 8.4,
            rbc = 7.6,
            hgb = 148.0,
            plt = 900.0,
            alt = 36.0,
            ast = 90.0,
            bun = 5.5,
            crea = 42.0,
            createdAt = Timestamp(Date(day1Millis)),
        )
        val sample2 = ClinPathSample(
            id = "s2",
            studyId = "st1",
            studyCode = "GLP-TOX-001",
            animalId = "a2",
            animalCode = "4001M",
            sampleCode = "CP-002",
            studyDay = 14L,
            wbc = 16.2,
            rbc = 7.1,
            hgb = 135.0,
            plt = 780.0,
            alt = 128.0,
            ast = 210.0,
            bun = 9.1,
            crea = 72.0,
            abnormalFlags = "ALT ↑ (H)",
            qaSigned = true,
            createdAt = Timestamp(Date(day14Millis)),
        )

        val animalsById = mapOf(animal1.id to animal1, animal2.id to animal2)
        val allSamples = listOf(sample1, sample2)

        // Filter by animalId
        val byAnimal = ClinPathReportExporter.filterSamples(
            allSamples,
            ClinPathReportFilter(animalId = "a2"),
        )
        assertEquals(listOf(sample2), byAnimal)

        // Filter by date window covering only sample1
        val byDate = ClinPathReportExporter.filterSamples(
            allSamples,
            ClinPathReportFilter(startDateMillis = day1Millis - 1000L, endDateMillis = day1Millis + 1000L),
        )
        assertEquals(listOf(sample1), byDate)

        // Verify CSV output includes UTF-8 BOM, headers, and matching values
        val csv = ClinPathReportExporter.generateCsvString(
            samples = byAnimal,
            animalsById = animalsById,
            filterSummary = "Animal=4001M",
            operatorName = "QA Reviewer",
        )
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("WBC(10^9/L)"))
        assertTrue(csv.contains("CP-002"))
        assertTrue(csv.contains("128"))
        assertFalse(csv.contains("CP-001"))

        // Verify PDF output produces valid %PDF binary bytes and cache file works
        val pdfOut = ByteArrayOutputStream()
        ClinPathReportExporter.writePdfToStream(
            outputStream = pdfOut,
            samples = allSamples,
            animalsById = animalsById,
            filterSummary = "All",
            operatorName = "QA Reviewer",
        )
        val pdfBytes = pdfOut.toByteArray()
        assertTrue(pdfBytes.size > 100)
        assertEquals("%PDF-", String(pdfBytes, 0, 5, Charsets.US_ASCII))

        val cachedCsv = ClinPathReportExporter.exportToCacheFile(
            context = context,
            format = ClinPathExportFormat.CSV,
            samples = allSamples,
            animalsById = animalsById,
            filterSummary = "All",
            operatorName = "QA Reviewer",
        )
        assertTrue(cachedCsv.exists() && cachedCsv.length() > 20L)
    }

    @Test
    fun `summary analytics computes cohort distribution and biomarker trends and switches metrics in ui`() {
        val demoRepo = DemoLimsRepository()
        val studies = runBlocking { demoRepo.observeStudies("demo_local_user").first() }
        val animals = runBlocking { demoRepo.observeAnimals("demo_local_user").first() }
        val samples = runBlocking { demoRepo.observeClinPathSamples("demo_local_user").first() }
        val study = studies.first()

        val dist = SummaryAnalyticsHelper.computeCohortDistribution(study, animals)
        assertEquals(4, dist.size)
        assertEquals(8, dist.sumOf { it.totalCount })

        val altTrends = SummaryAnalyticsHelper.computeBiomarkerTrends(
            study = study,
            animals = animals,
            samples = samples,
            biomarker = ClinPathBiomarker.ALT,
        )
        assertTrue(altTrends.any { it.groupCode == "G4" && it.meanValue > 100.0 && it.abnormalCount > 0 })

        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(LocalStrings provides ZhStrings) {
                    val snackbarHostState = remember { SnackbarHostState() }
                    SummaryAnalyticsScreen(
                        studies = studies,
                        animals = animals,
                        clinPathSamples = samples,
                        initialStudyId = study.id,
                        snackbarHostState = snackbarHostState,
                        onBack = {},
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("summary_cohort_chart_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("summary_analytics_list")
            .performScrollToNode(hasTestTag("summary_biomarker_chart_card"))
        composeTestRule.onNodeWithTag("summary_biomarker_chart_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("summary_metric_chip_WBC").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("正常参考区间：2.5 - 15.0 10⁹/L").assertIsDisplayed()
    }

    @Test
    fun `esign dialog requires username password authentication and legal attestation before confirming`() {
        var confirmedUsername = ""
        var confirmedMeaning = ""
        var confirmedReason = ""
        var confirmedCalled = false

        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(LocalStrings provides ZhStrings) {
                    ESignDialog(
                        targetTitle = "CP-2026-001",
                        signerName = "Dr. Chen",
                        signerId = "uid_chen_01",
                        expectedUsernameHint = "chen@glp-lab.org",
                        operationSummary = "ALT=120 U/L",
                        onAuthenticate = { user, pass, _ ->
                            when {
                                !user.equals("Dr. Chen", ignoreCase = true) && !user.equals("chen@glp-lab.org", ignoreCase = true) ->
                                    ESignVerifyResult.Failed(ESignErrorCode.USERNAME_MISMATCH)
                                pass != "GlpSecret#99" ->
                                    ESignVerifyResult.Failed(ESignErrorCode.WRONG_PASSWORD)
                                else -> ESignVerifyResult.Verified(user.trim())
                            }
                        },
                        onDismiss = {},
                        onConfirm = { verifiedUsername, meaning, reason, _ ->
                            confirmedUsername = verifiedUsername
                            confirmedMeaning = meaning
                            confirmedReason = reason
                            confirmedCalled = true
                        },
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        // Initially disabled because username, password & attestation checkbox are empty
        composeTestRule.onNodeWithTag("confirm_esign_button").assertIsNotEnabled()

        // Enter username only -> still disabled until password & attestation
        composeTestRule.onNodeWithTag("esign_username_input").performScrollTo().performTextInput("wrong_user")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_esign_button").assertIsNotEnabled()

        // Enter password & check attestation -> mismatched username shows inline error & blocks callback
        composeTestRule.onNodeWithTag("esign_password_input").performScrollTo().performTextInput("wrongpass")
        composeTestRule.onNodeWithTag("esign_attest_checkbox").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_esign_button").assertIsEnabled()
        composeTestRule.onNodeWithTag("confirm_esign_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("esign_auth_error").performScrollTo().assertIsDisplayed()
        assertFalse(confirmedCalled)

        // Fix username, keep wrong password -> still shows auth error
        composeTestRule.onNodeWithTag("esign_username_input").performScrollTo().performTextReplacement("chen@glp-lab.org")
        composeTestRule.onNodeWithTag("confirm_esign_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("esign_auth_error").performScrollTo().assertIsDisplayed()
        assertFalse(confirmedCalled)

        // Enter valid password -> succeeds cleanly and emits verifiedUsername
        composeTestRule.onNodeWithTag("esign_password_input").performScrollTo().performTextReplacement("GlpSecret#99")
        composeTestRule.onNodeWithTag("confirm_esign_button").performClick()
        composeTestRule.waitForIdle()

        assertTrue(confirmedCalled)
        assertEquals("chen@glp-lab.org", confirmedUsername)
        assertTrue(confirmedMeaning.isNotBlank())
        assertTrue(confirmedReason.isNotBlank())
    }

    @Test
    fun `audit screen displays operatorId signedAt timestamp and before after diff blocks and filters by search`() {
        val nowTs = Timestamp.now()
        val log1 = AuditLog(
            id = "log_a1",
            category = AuditCategory.CLINPATH.code,
            action = AuditAction.UPDATE.code,
            entityType = "ClinPathSample",
            entityId = "s1",
            entityLabel = "CP-001 · 1001M",
            summary = "更新临检数值",
            reason = "质控校正",
            operatorName = "Dr. Lin",
            operatorId = "uid_lin_88",
            signedByUsername = "lin@preclin-lims.local",
            signatureMeaning = "数据复核确认 (Data Review)",
            beforeData = "ALT=110.0, AST=150.0",
            afterData = "ALT=42.0, AST=98.0",
            createdAt = nowTs,
            signedAt = nowTs,
        )
        val log2 = AuditLog(
            id = "log_a2",
            category = AuditCategory.ANIMAL.code,
            action = AuditAction.CREATE.code,
            entityType = "AnimalSubject",
            entityId = "a2",
            entityLabel = "4001M (G4)",
            summary = "动物入组",
            reason = "新入组受试动物",
            operatorName = "Tech Wang",
            operatorId = "uid_wang_02",
            beforeData = "",
            afterData = "Cage=RACK-D-01, Group=G4",
            createdAt = nowTs,
        )

        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(LocalStrings provides ZhStrings) {
                    AuditScreen(
                        profileState = UiState.Success(LabProfile(userId = "uid_lin_88", displayName = "Dr. Lin")),
                        studiesState = UiState.Success(emptyList()),
                        auditLogsState = UiState.Success(listOf(log1, log2)),
                        themeMode = AppThemeMode.LIGHT,
                        onThemeModeChange = {},
                        language = AppLanguage.ZH,
                        onLanguageChange = {},
                        onUpdateProfileRole = { _, _, _ -> },
                        onSignOffStudy = { _, _, _, _, _ -> },
                        onSignOut = {},
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("audit_lazy_column")
            .performScrollToNode(hasTestTag("audit_diff_block_log_a1"))
        composeTestRule.onNodeWithTag("audit_diff_block_log_a1").assertIsDisplayed()
        composeTestRule.onNodeWithText("变更前 (Before): ALT=110.0, AST=150.0").assertIsDisplayed()
        composeTestRule.onNodeWithText("变更后 (After): ALT=42.0, AST=98.0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("audit_esign_timestamp_log_a1").assertIsDisplayed()

        // Search by operatorId filters to log_a2 only
        composeTestRule.onNodeWithTag("audit_lazy_column")
            .performScrollToNode(hasTestTag("audit_search_input"))
        composeTestRule.onNodeWithTag("audit_search_input").performTextInput("uid_wang_02")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("audit_diff_block_log_a1").assertDoesNotExist()
        composeTestRule.onNodeWithTag("audit_lazy_column")
            .performScrollToNode(hasTestTag("audit_diff_block_log_a2"))
        composeTestRule.onNodeWithTag("audit_diff_block_log_a2").assertIsDisplayed()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `editing and removing study cohorts syncs enrolled animals, prevents code collision, and logs audit`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "cohort_op_01",
                authDisplayName = "Dr. Zhao",
                authEmail = "zhao@preclin-lims.local",
            )
            advanceUntilIdle()

            val study = demoRepo.observeStudies("cohort_op_01").first().first()
            val studyAnimals = demoRepo.observeAnimals("cohort_op_01").first().filter { it.studyId == study.id }
            val logsBefore = demoRepo.observeAuditLogs("cohort_op_01").first().size

            // 1. Edit G2 cohort name & dose -> enrolled G2 animals should automatically sync
            vm.updateStudyDoseGroup(
                study = study,
                groupCode = "G2",
                newGroupLabel = "G2: 调整低剂量组 (25 mg/kg)",
                newDoseMgKg = 25.0,
                studyAnimals = studyAnimals,
                reason = "方案修订提高低剂量",
            )
            advanceUntilIdle()

            val afterEditStudy = demoRepo.observeStudies("cohort_op_01").first().first { it.id == study.id }
            assertTrue(afterEditStudy.doseGroupLabels.contains("G2: 调整低剂量组 (25 mg/kg)"))
            val afterEditAnimals = demoRepo.observeAnimals("cohort_op_01").first().filter { it.studyId == study.id }
            val g2Animals = afterEditAnimals.filter { it.groupCode == "G2" }
            assertTrue(g2Animals.isNotEmpty())
            assertTrue(g2Animals.all { it.groupLabel == "G2: 调整低剂量组 (25 mg/kg)" && it.doseLevelMgKg == 25.0 })

            // 2. Remove G3 and reassign its animals to G2
            val g3Animals = afterEditAnimals.filter { it.groupCode == "G3" }
            assertTrue(g3Animals.isNotEmpty())
            val g2CountBeforeRemove = g2Animals.size

            vm.removeStudyDoseGroup(
                study = afterEditStudy,
                groupCodeToRemove = "G3",
                reassignTargetCode = "G2",
                reassignTargetLabel = "G2: 调整低剂量组 (25 mg/kg)",
                reassignTargetDoseMgKg = 25.0,
                affectedAnimals = g3Animals,
                reason = "合并中剂量至低剂量组",
            )
            advanceUntilIdle()

            val afterRemoveStudy = demoRepo.observeStudies("cohort_op_01").first().first { it.id == study.id }
            assertEquals(3, afterRemoveStudy.doseGroupLabels.size)
            assertFalse(afterRemoveStudy.doseGroupLabels.any { it.startsWith("G3:") })

            // Removing G3 leaves G1, G2, G4 -> nextGroupCode must be G5 (no collision with G4!)
            assertEquals("G5", CohortGroupHelper.nextGroupCode(afterRemoveStudy.doseGroupLabels))
            assertEquals("调整低剂量组", CohortGroupHelper.extractGroupName("G2: 调整低剂量组 (25 mg/kg)"))

            val afterRemoveAnimals = demoRepo.observeAnimals("cohort_op_01").first().filter { it.studyId == study.id }
            assertEquals(0, afterRemoveAnimals.count { it.groupCode == "G3" })
            assertEquals(g2CountBeforeRemove + g3Animals.size, afterRemoveAnimals.count { it.groupCode == "G2" })

            val logs = demoRepo.observeAuditLogs("cohort_op_01").first()
            assertEquals(logsBefore + 2, logs.size)
            assertTrue(logs.any { it.parsedAction == AuditAction.DELETE && it.entityType == "StudyCohort" && it.afterData.contains("reassigned=") })
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `animal grouping screen filters subjects and triggers edit and remove cohort dialogs`() {
        val demoRepo = DemoLimsRepository()
        val studies = runBlocking { demoRepo.observeStudies("demo_local_user").first() }
        val animals = runBlocking { demoRepo.observeAnimals("demo_local_user").first() }
        var editedCode = ""
        var editedLabel = ""
        var removedCode = ""
        var reassignTarget = ""

        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(LocalStrings provides ZhStrings) {
                    val snackbarHostState = remember { SnackbarHostState() }
                    AnimalGroupingScreen(
                        studies = studies,
                        animals = animals,
                        initialStudyId = studies.first().id,
                        isMutating = false,
                        snackbarHostState = snackbarHostState,
                        onBack = {},
                        onAssignAnimalGroup = { _, _, _, _, _, _ -> },
                        onBatchAssignGroups = { _, _ -> },
                        onAutoBalanceGroups = { _, _, _ -> },
                        onAddStudyDoseGroup = { _, _, _ -> },
                        onOpenAnimalEntry = {},
                        onGoToStudies = {},
                        operatorName = "Demo 研究员",
                        operatorId = "demo_local_user",
                        onUpdateStudyDoseGroup = { _, code, label, _, _, _ ->
                            editedCode = code
                            editedLabel = label
                        },
                        onRemoveStudyDoseGroup = { _, code, targetCode, _, _, _, _ ->
                            removedCode = code
                            reassignTarget = targetCode.orEmpty()
                        },
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        // Filter by female sex via roster filter chips
        composeTestRule.onNodeWithTag("grouping_lazy_column")
            .performScrollToNode(hasTestTag("grouping_filter_sex_F"))
        composeTestRule.onNodeWithTag("grouping_filter_sex_F").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("grouping_animal_card_1001M").assertDoesNotExist()

        composeTestRule.onNodeWithTag("grouping_lazy_column")
            .performScrollToNode(hasTestTag("grouping_animal_card_1501F"))
        composeTestRule.onNodeWithTag("grouping_animal_card_1501F").assertIsDisplayed()

        // Search narrows to a single female animal
        composeTestRule.onNodeWithTag("grouping_lazy_column")
            .performScrollToNode(hasTestTag("grouping_search_input"))
        composeTestRule.onNodeWithTag("grouping_search_input").performTextInput("4501F")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("grouping_animal_card_1501F").assertDoesNotExist()

        // Scroll up and edit G2 cohort
        composeTestRule.onNodeWithTag("grouping_lazy_column")
            .performScrollToNode(hasTestTag("edit_cohort_G2"))
        composeTestRule.onNodeWithTag("edit_cohort_G2").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_edit_group_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("G2", editedCode)
        assertTrue(editedLabel.startsWith("G2:"))

        // Remove G4 cohort and verify reassignment target defaults cleanly and invokes callback
        composeTestRule.onNodeWithTag("grouping_lazy_column")
            .performScrollToNode(hasTestTag("remove_cohort_G4"))
        composeTestRule.onNodeWithTag("remove_cohort_G4").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("remove_reassign_option_G1").performClick()
        composeTestRule.onNodeWithTag("confirm_remove_group_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("G4", removedCode)
        assertEquals("G1", reassignTarget)
    }

    @Test
    fun `clinpath entry form filters animal id, records hematology and biochemistry, blocks out-of-bounds, and links sample to animalId`() {
        val demoRepo = DemoLimsRepository()
        val studies = runBlocking { demoRepo.observeStudies("demo_local_user").first() }
        val animals = runBlocking { demoRepo.observeAnimals("demo_local_user").first() }
        val samples = runBlocking { demoRepo.observeClinPathSamples("demo_local_user").first() }
        val targetAnimal = animals.first { it.animalCode == "4001M" }

        var submittedStudyId = ""
        var submittedAnimalId = ""
        var submittedAnimalCode = ""
        var submittedSampleCode = ""
        var submittedWbc = 0.0
        var submittedRbc = 0.0
        var submittedHgb = 0.0
        var submittedPlt = 0.0
        var submittedAlt = 0.0
        var submittedAst = 0.0
        var submittedBun = 0.0
        var submittedCrea = 0.0
        var submittedESign: ESignSubmissionMetadata? = null

        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(LocalStrings provides ZhStrings) {
                    val snackbarHostState = remember { SnackbarHostState() }
                    ClinPathEntryScreen(
                        studies = studies,
                        animals = animals,
                        existingSamples = samples,
                        initialStudyId = studies.first().id,
                        isMutating = false,
                        snackbarHostState = snackbarHostState,
                        operatorName = "Demo 研究员",
                        operatorId = "demo_local_user",
                        expectedUsernameHint = "demo",
                        needsPasswordSetup = false,
                        onAuthenticateESign = { user, pass, _ ->
                            if (user.trim() == "demo" && pass == "demo") {
                                ESignVerifyResult.Verified("demo")
                            } else {
                                ESignVerifyResult.Failed(ESignErrorCode.WRONG_PASSWORD)
                            }
                        },
                        onBack = {},
                        onSubmitSample = { st, an, code, _, _, _, wbc, rbc, hgb, plt, alt, ast, bun, crea, _, _, eSign ->
                            submittedStudyId = st.id
                            submittedAnimalId = an.id
                            submittedAnimalCode = an.animalCode
                            submittedSampleCode = code
                            submittedWbc = wbc
                            submittedRbc = rbc
                            submittedHgb = hgb
                            submittedPlt = plt
                            submittedAlt = alt
                            submittedAst = ast
                            submittedBun = bun
                            submittedCrea = crea
                            submittedESign = eSign
                        },
                        onLoadDemoStudy = {},
                        onOpenAnimalEntry = {},
                        onGoToStudies = {},
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        // 1. Search and select specific Animal ID 4001M
        composeTestRule.onNodeWithTag("clinpath_animal_search_input").performTextInput("4001M")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("clinpath_animal_chip_4001M").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("clinpath_linked_animal_banner").assertIsDisplayed()

        // 2. Enter unique sample code
        composeTestRule.onNodeWithTag("clinpath_entry_lazy_column")
            .performScrollToNode(hasTestTag("clinpath_form_sample_code_input"))
        composeTestRule.onNodeWithTag("clinpath_form_sample_code_input").performTextReplacement("CP-FORM-4001M")

        // 3. Verify out-of-bounds WBC > 500 disables save
        composeTestRule.onNodeWithTag("clinpath_entry_lazy_column")
            .performScrollToNode(hasTestTag("clinpath_form_wbc_input"))
        composeTestRule.onNodeWithTag("clinpath_form_wbc_input").performTextReplacement("999.0")
        composeTestRule.onNodeWithTag("clinpath_entry_lazy_column")
            .performScrollToNode(hasTestTag("clinpath_save_done_button"))
        composeTestRule.onNodeWithTag("clinpath_save_done_button").assertIsNotEnabled()

        // 4. Enter valid Hematology (WBC, RBC, HGB, PLT) & Biochemistry (ALT, AST, BUN, CREA) values
        composeTestRule.onNodeWithTag("clinpath_entry_lazy_column")
            .performScrollToNode(hasTestTag("clinpath_form_wbc_input"))
        composeTestRule.onNodeWithTag("clinpath_form_wbc_input").performTextReplacement("18.4")
        composeTestRule.onNodeWithTag("clinpath_form_rbc_input").performTextReplacement("7.2")
        composeTestRule.onNodeWithTag("clinpath_form_hgb_input").performTextReplacement("138.0")
        composeTestRule.onNodeWithTag("clinpath_form_plt_input").performTextReplacement("810.0")

        composeTestRule.onNodeWithTag("clinpath_entry_lazy_column")
            .performScrollToNode(hasTestTag("clinpath_form_alt_input"))
        composeTestRule.onNodeWithTag("clinpath_form_alt_input").performTextReplacement("142.0")
        composeTestRule.onNodeWithTag("clinpath_form_ast_input").performTextReplacement("195.0")
        composeTestRule.onNodeWithTag("clinpath_form_bun_input").performTextReplacement("8.1")
        composeTestRule.onNodeWithTag("clinpath_form_crea_input").performTextReplacement("64.0")

        // 5. Trigger save -> opens mandatory GLP E-Signature confirmation dialog before submission
        composeTestRule.onNodeWithTag("clinpath_entry_lazy_column")
            .performScrollToNode(hasTestTag("clinpath_save_done_button"))
        composeTestRule.onNodeWithTag("clinpath_save_done_button").assertIsEnabled()
        composeTestRule.onNodeWithTag("clinpath_save_done_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("glp_esign_dialog").assertIsDisplayed()
        assertEquals("", submittedSampleCode)

        composeTestRule.onNodeWithTag("esign_username_input").performScrollTo().performTextInput("demo")
        composeTestRule.onNodeWithTag("esign_password_input").performScrollTo().performTextInput("demo")
        composeTestRule.onNodeWithTag("esign_attest_checkbox").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("confirm_esign_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(studies.first().id, submittedStudyId)
        assertEquals(targetAnimal.id, submittedAnimalId)
        assertEquals("4001M", submittedAnimalCode)
        assertEquals("CP-FORM-4001M", submittedSampleCode)
        assertEquals(18.4, submittedWbc, 0.01)
        assertEquals(7.2, submittedRbc, 0.01)
        assertEquals(138.0, submittedHgb, 0.01)
        assertEquals(810.0, submittedPlt, 0.01)
        assertEquals(142.0, submittedAlt, 0.01)
        assertEquals(195.0, submittedAst, 0.01)
        assertEquals(8.1, submittedBun, 0.01)
        assertEquals(64.0, submittedCrea, 0.01)
        assertEquals("demo", submittedESign?.signedByUsername)
        assertTrue(submittedESign?.isSigned == true)
    }

    @Test
    fun `clinpath biomarker evaluation and repository enforce animalId linkage and bounds`() = runTest {
        assertEquals(BiomarkerRangeStatus.NORMAL, ClinPathBiomarker.WBC.evaluate(8.5))
        assertEquals(BiomarkerRangeStatus.HIGH, ClinPathBiomarker.WBC.evaluate(22.0))
        assertEquals(BiomarkerRangeStatus.LOW, ClinPathBiomarker.HGB.evaluate(95.0))
        assertEquals(BiomarkerRangeStatus.OUT_OF_BOUNDS, ClinPathBiomarker.WBC.evaluate(600.0))

        val demoRepo = DemoLimsRepository()
        val study = demoRepo.observeStudies("op_01").first().first()
        val animal = demoRepo.observeAnimals("op_01").first().first()

        // Missing animalId must fail cleanly
        val orphanResult = demoRepo.createClinPathSample(
            userId = "op_01",
            sample = ClinPathSample(
                studyId = study.id,
                studyCode = study.studyCode,
                animalId = "",
                animalCode = "",
                sampleCode = "CP-ORPHAN-01",
                wbc = 8.0,
            ),
            operatorName = "Dr. Lin",
        )
        assertTrue(orphanResult.isFailure)

        // Valid animal-linked sample succeeds and generates unique suggested next code
        val validResult = demoRepo.createClinPathSample(
            userId = "op_01",
            sample = ClinPathSample(
                studyId = study.id,
                studyCode = study.studyCode,
                animalId = animal.id,
                animalCode = animal.animalCode,
                sampleCode = "CP-D28-${animal.animalCode}-01",
                panel = ClinPathPanel.HEMATOLOGY.code,
                studyDay = 28L,
                status = ClinPathStatus.COLLECTED.code,
                wbc = 9.1,
                rbc = 7.7,
                hgb = 150.0,
                plt = 910.0,
                alt = 44.0,
                ast = 96.0,
                bun = 6.1,
                crea = 46.0,
            ),
            operatorName = "Dr. Lin",
        )
        assertTrue(validResult.isSuccess)
        val allSamples = demoRepo.observeClinPathSamples("op_01").first()
        val nextCode = ClinPathRefRanges.suggestNextSampleCode(allSamples, animal.animalCode, 28L)
        assertTrue(nextCode.contains(animal.animalCode) && nextCode != "CP-D28-${animal.animalCode}-01")
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `animal entry screen registers code source sex weight health status study assignment and syncs live`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Dr. Lin",
                authEmail = "lin@preclin-lims.local",
            )
            advanceUntilIdle()

            val studies = demoRepo.observeStudies("demo_local_user").first()
            val pkStudy = studies.first { it.studyCode == "PK-DOG-2026-008" }

            composeTestRule.setContent {
                val liveStudiesState = vm.studiesState.collectAsState()
                val liveAnimalsState = vm.animalsState.collectAsState()
                val isMutating = vm.isMutating.collectAsState()
                val studiesList = (liveStudiesState.value as? UiState.Success)?.data.orEmpty()
                val animalsList = (liveAnimalsState.value as? UiState.Success)?.data.orEmpty()
                PreClinLimsTheme(darkTheme = false) {
                    CompositionLocalProvider(LocalStrings provides ZhStrings) {
                        val snackbarHostState = remember { SnackbarHostState() }
                        AnimalEntryScreen(
                            studies = studiesList,
                            animals = animalsList,
                            initialStudyId = studiesList.firstOrNull()?.id,
                            isMutating = isMutating.value,
                            snackbarHostState = snackbarHostState,
                            onBack = {},
                            onSaveAnimal = vm::enrollAnimal,
                            onLoadDemoStudy = {},
                            onOpenAnimalList = {},
                            onGoToStudies = {},
                        )
                    }
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("entry_realtime_sync_badge").assertIsDisplayed()

            // 1. Assign to target research study PK-DOG-2026-008
            composeTestRule.onNodeWithTag("entry_study_chip_PK-DOG-2026-008").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("entry_selected_study_banner").assertIsDisplayed()

            // 2. Enter Animal Code & Vendor Source & Sex
            composeTestRule.onNodeWithTag("animal_entry_lazy_column")
                .performScrollToNode(hasTestTag("entry_animal_code_input"))
            composeTestRule.onNodeWithTag("entry_animal_code_input").performTextReplacement("PK-7701F")

            composeTestRule.onNodeWithTag("animal_entry_lazy_column")
                .performScrollToNode(hasTestTag("entry_source_preset_2"))
            composeTestRule.onNodeWithTag("entry_source_preset_2").performClick()

            composeTestRule.onNodeWithTag("animal_entry_lazy_column")
                .performScrollToNode(hasTestTag("entry_sex_F"))
            composeTestRule.onNodeWithTag("entry_sex_F").performClick()

            // 3. Select Health Status -> OBSERVATION automatically suggests QUARANTINE intake status
            composeTestRule.onNodeWithTag("animal_entry_lazy_column")
                .performScrollToNode(hasTestTag("entry_health_status_OBSERVATION"))
            composeTestRule.onNodeWithTag("entry_health_status_OBSERVATION").performClick()

            // 4. Select cohort & enter baseline weight
            composeTestRule.onNodeWithTag("animal_entry_lazy_column")
                .performScrollToNode(hasTestTag("entry_group_chip_G2"))
            composeTestRule.onNodeWithTag("entry_group_chip_G2").performClick()

            composeTestRule.onNodeWithTag("animal_entry_lazy_column")
                .performScrollToNode(hasTestTag("entry_weight_input"))
            composeTestRule.onNodeWithTag("entry_weight_input").performTextReplacement("196.5")

            // 5. Save & Register Next -> commits to repository and updates synced list immediately
            composeTestRule.onNodeWithTag("animal_entry_lazy_column")
                .performScrollToNode(hasTestTag("entry_save_continue_button"))
            composeTestRule.onNodeWithTag("entry_save_continue_button").assertIsEnabled()
            composeTestRule.onNodeWithTag("entry_save_continue_button").performClick()
            advanceUntilIdle()
            composeTestRule.waitForIdle()

            // 6. Verify real-time reactive roster card & persisted entity fields
            composeTestRule.onNodeWithTag("animal_entry_lazy_column")
                .performScrollToNode(hasTestTag("entry_saved_animal_PK-7701F"))
            composeTestRule.onNodeWithTag("entry_saved_animal_PK-7701F").assertIsDisplayed()

            val synced = demoRepo.observeAnimals("demo_local_user").first().first { it.animalCode == "PK-7701F" }
            assertEquals(pkStudy.id, synced.studyId)
            assertEquals("PK-DOG-2026-008", synced.studyCode)
            assertEquals("集萃药康 GemPharmatech", synced.source)
            assertEquals(AnimalSex.F, synced.parsedSex)
            assertEquals(196.5, synced.baselineWeightG, 0.01)
            assertEquals(AnimalHealthStatus.OBSERVATION, synced.parsedHealthStatus)
            assertEquals(AnimalStatus.QUARANTINE, synced.parsedStatus)
            assertEquals("G2", synced.groupCode)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `clinpath screen displays selected animal hematology trend line chart and switches metrics and animals`() {
        val demoRepo = DemoLimsRepository()
        val studies = runBlocking { demoRepo.observeStudies("demo_local_user").first() }
        val animals = runBlocking { demoRepo.observeAnimals("demo_local_user").first() }
        val samples = runBlocking { demoRepo.observeClinPathSamples("demo_local_user").first() }
        val articles = runBlocking { demoRepo.observeTestArticles("demo_local_user").first() }
        val highDoseAnimal = animals.first { it.animalCode == "4001M" }

        // 1. Unit verify chronological trend helper & delta/abnormal counts for 4001M WBC
        val wbcTrend = AnimalHematologyTrendHelper.extractAnimalTrend(
            animal = highDoseAnimal,
            samples = samples,
            biomarker = ClinPathBiomarker.WBC,
        )
        assertEquals(listOf(1L, 7L, 14L, 28L), wbcTrend.points.map { it.studyDay })
        assertEquals(18.6, wbcTrend.latestValue!!, 0.01)
        assertEquals(10.4, wbcTrend.deltaFromBaseline!!, 0.01)
        assertEquals(2, wbcTrend.abnormalCount)

        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(LocalStrings provides ZhStrings) {
                    LabsAndPharmacyScreen(
                        studiesState = UiState.Success(studies),
                        animalsState = UiState.Success(animals),
                        clinPathState = UiState.Success(samples),
                        testArticlesState = UiState.Success(articles),
                        isMutating = false,
                        operatorName = "Dr. Chen",
                        operatorId = "op_chen",
                        onCreateSample = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
                        onSignOffSample = { _, _, _, _ -> },
                        onCreateTestArticle = { _, _, _, _, _, _, _, _, _, _ -> },
                        onDispenseTestArticle = { _, _, _ -> },
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        // 2. Scroll to and verify trend card & canvas are displayed
        composeTestRule.onNodeWithTag("labs_lazy_column")
            .performScrollToNode(hasTestTag("clinpath_hematology_trend_card"))
        composeTestRule.onNodeWithTag("clinpath_hematology_trend_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("clinpath_trend_line_canvas").assertIsDisplayed()

        // 3. Switch selected animal to 4001M and inspect Day 14 point
        composeTestRule.onNodeWithTag("clinpath_trend_animal_chip_4001M").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("clinpath_trend_point_day_14").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("clinpath_trend_tooltip").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("WBC: 16.8 10⁹/L").performScrollTo().assertIsDisplayed()

        // 4. Switch hematology metric to HGB and verify tooltip updates to HGB values
        composeTestRule.onNodeWithTag("clinpath_trend_metric_HGB").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("clinpath_trend_point_day_28").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("HGB: 116 g/L").performScrollTo().assertIsDisplayed()

        // 5. Select animal Q001M with no ClinPath data -> clean empty state shown
        composeTestRule.onNodeWithTag("clinpath_trend_animal_chip_Q001M").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("clinpath_trend_empty_state").assertIsDisplayed()
    }

    @Test
    fun `user manual screen filters sections, triggers feature deep links, and exports html manual`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // 1. Verify HTML manual asset exports cleanly to cache and contains expected SOP sections
        val exportedResult = UserManualCatalog.exportHtmlManualToCache(context)
        assertTrue(exportedResult.isSuccess)
        val htmlFile = exportedResult.getOrThrow()
        assertTrue(htmlFile.exists() && htmlFile.length() > 4000L)
        val htmlText = htmlFile.readText(Charsets.UTF_8)
        assertTrue(htmlText.contains("PreClin LIMS"))
        assertTrue(htmlText.contains("21 CFR Part 11"))
        assertTrue(htmlText.contains("WBC"))

        // 2. Verify catalog filter helper
        val wbcMatches = UserManualCatalog.filterSections(ManualCategory.ALL, "WBC", isEnglish = false)
        assertTrue(wbcMatches.any { it.id == "clinpath_trends_export" })

        var jumpedFeature: ManualTargetFeature? = null

        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(LocalStrings provides ZhStrings) {
                    val snackbarHostState = remember { SnackbarHostState() }
                    UserManualScreen(
                        snackbarHostState = snackbarHostState,
                        onBack = {},
                        onOpenFeature = { jumpedFeature = it },
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("manual_hero_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("manual_export_html_button").assertIsDisplayed()

        // 3. Filter by GLP Compliance category and jump to Audit Trail
        composeTestRule.onNodeWithTag("manual_category_GLP_COMPLIANCE").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("manual_lazy_column")
            .performScrollToNode(hasTestTag("manual_section_glp_esign_audit"))
        composeTestRule.onNodeWithTag("manual_section_glp_esign_audit").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("manual_lazy_column")
            .performScrollToNode(hasTestTag("manual_jump_glp_esign_audit"))
        composeTestRule.onNodeWithTag("manual_jump_glp_esign_audit").performClick()

        assertEquals(ManualTargetFeature.AUDIT, jumpedFeature)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `glp esign credential helper hashes verify passwords and enforces cloud enrollment and demo defaults`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            // 1. Salted PBKDF2 hashing & verification checks
            val salt = GlpESignCredentialHelper.generateSaltHex()
            val hash = GlpESignCredentialHelper.hashPassword("GlpPass!2026", salt)
            assertTrue(GlpESignCredentialHelper.verifyPassword("GlpPass!2026", salt, hash))
            assertFalse(GlpESignCredentialHelper.verifyPassword("WrongPass!", salt, hash))
            assertFalse(GlpESignCredentialHelper.verifyPassword("GlpPass!2026", "", hash))

            // 2. Demo mode verification with default demo credentials
            val demoRepo = DemoLimsRepository()
            val demoVm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Demo 研究员",
                authEmail = "demo@preclin-lims.local",
                isDemoMode = true,
            )
            advanceUntilIdle()
            assertEquals("demo", demoVm.expectedESignUsernameHint())
            assertEquals(
                ESignVerifyResult.Failed(ESignErrorCode.USERNAME_MISMATCH),
                demoVm.authenticateESignCredential("intruder", "demo", ""),
            )
            assertEquals(
                ESignVerifyResult.Failed(ESignErrorCode.WRONG_PASSWORD),
                demoVm.authenticateESignCredential("demo", "wrong", ""),
            )
            assertEquals(
                ESignVerifyResult.Verified("demo"),
                demoVm.authenticateESignCredential("demo", "demo", ""),
            )

            // 3. Cloud user first-time password enrollment & persistent verification
            val cloudVm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "cloud_user_001",
                authDisplayName = "Dr. Lin",
                authEmail = "qd18561803610@gmail.com",
                isDemoMode = false,
            )
            backgroundScope.launch(testDispatcher) { cloudVm.hasConfiguredESignPassword.collect() }
            advanceUntilIdle()
            assertFalse(cloudVm.hasConfiguredESignPassword.value)
            assertEquals(
                ESignVerifyResult.Failed(ESignErrorCode.CONFIRM_PASSWORD_MISMATCH),
                cloudVm.authenticateESignCredential("qd18561803610@gmail.com", "Lab@2026", "Mismatch"),
            )
            val enrollRes = cloudVm.authenticateESignCredential("qd18561803610@gmail.com", "Lab@2026", "Lab@2026")
            advanceUntilIdle()
            assertEquals(ESignVerifyResult.Verified("qd18561803610@gmail.com"), enrollRes)
            assertTrue(cloudVm.hasConfiguredESignPassword.value)

            val savedProfile = demoRepo.observeProfile("cloud_user_001").first()!!
            assertTrue(savedProfile.hasESignCredential)
            assertFalse(savedProfile.eSignPasswordHash.contains("Lab@2026"))

            // Subsequent verifications reject wrong password and accept enrolled password
            assertEquals(
                ESignVerifyResult.Failed(ESignErrorCode.WRONG_PASSWORD),
                cloudVm.authenticateESignCredential("Dr. Lin", "WrongPass", ""),
            )
            assertEquals(
                ESignVerifyResult.Verified("Dr. Lin"),
                cloudVm.authenticateESignCredential("Dr. Lin", "Lab@2026", ""),
            )
        } finally {
            Dispatchers.resetMain()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `inlife experimental data submission enforces esign username password and records signedAt timestamp`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Demo 研究员",
                authEmail = "demo@preclin-lims.local",
                isDemoMode = true,
            )
            advanceUntilIdle()

            val initialRecordsCount = demoRepo.observeInLifeRecords("demo_local_user").first().size
            val initialLogsCount = demoRepo.observeAuditLogs("demo_local_user").first().size

            composeTestRule.setContent {
                val studiesState = vm.studiesState.collectAsState()
                val animalsState = vm.animalsState.collectAsState()
                val inLifeState = vm.inLifeState.collectAsState()
                val isMutating = vm.isMutating.collectAsState()
                val hasConfigured = vm.hasConfiguredESignPassword.collectAsState()
                PreClinLimsTheme(darkTheme = false) {
                    CompositionLocalProvider(LocalStrings provides ZhStrings) {
                        InLifeScreen(
                            studiesState = studiesState.value,
                            animalsState = animalsState.value,
                            inLifeState = inLifeState.value,
                            preselectedStudyId = null,
                            isMutating = isMutating.value,
                            operatorName = "Demo 研究员",
                            operatorId = "demo_local_user",
                            expectedUsernameHint = vm.expectedESignUsernameHint(),
                            needsPasswordSetup = !hasConfigured.value,
                            onAuthenticateESign = vm::authenticateESignCredential,
                            onCaptureWeight = vm::captureBodyWeight,
                            onCaptureObservation = vm::captureClinicalObservation,
                            onCaptureDosing = vm::captureDosingExecution,
                            onSignOffRecord = vm::signOffInLifeRecord,
                            onGoToStudies = {},
                        )
                    }
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("input_body_weight"))
            composeTestRule.onNodeWithTag("input_body_weight").performTextReplacement("275.4")
            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("submit_weight_button"))
            composeTestRule.onNodeWithTag("submit_weight_button").performClick()
            composeTestRule.waitForIdle()

            // E-Signature dialog opens; wrong password blocks persistence
            composeTestRule.onNodeWithTag("glp_esign_dialog").assertIsDisplayed()
            composeTestRule.onNodeWithTag("esign_username_input").performScrollTo().performTextInput("demo")
            composeTestRule.onNodeWithTag("esign_password_input").performScrollTo().performTextInput("badpass")
            composeTestRule.onNodeWithTag("esign_attest_checkbox").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("confirm_esign_button").performClick()
            advanceUntilIdle()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("esign_auth_error").performScrollTo().assertIsDisplayed()
            assertEquals(initialRecordsCount, demoRepo.observeInLifeRecords("demo_local_user").first().size)

            // Valid demo credentials finalize submission and persist signedAt timestamp
            composeTestRule.onNodeWithTag("esign_password_input").performScrollTo().performTextReplacement("demo")
            composeTestRule.onNodeWithTag("confirm_esign_button").performClick()
            advanceUntilIdle()
            composeTestRule.waitForIdle()

            val records = demoRepo.observeInLifeRecords("demo_local_user").first()
            assertEquals(initialRecordsCount + 1, records.size)
            val savedRec = records.first { kotlin.math.abs(it.bodyWeightG - 275.4) < 0.01 }
            assertEquals("demo", savedRec.signedByUsername)
            assertTrue(savedRec.signedAt != null)

            val logs = demoRepo.observeAuditLogs("demo_local_user").first()
            assertEquals(initialLogsCount + 1, logs.size)
            val savedLog = logs.first()
            assertEquals("demo", savedLog.signedByUsername)
            assertTrue(savedLog.signedAt != null)
            assertTrue(savedLog.signatureMeaning.isNotBlank())

            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("inlife_signed_at_${savedRec.id}"))
            composeTestRule.onNodeWithTag("inlife_signed_at_${savedRec.id}").assertIsDisplayed()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `study overview helper and card display active study statistics, animal count, and current phase`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Demo 研究员",
                authEmail = "demo@preclin-lims.local",
                isDemoMode = true,
            )
            backgroundScope.launch(testDispatcher) { vm.studyOverviewState.collect() }
            advanceUntilIdle()

            // 1. Add a locked archived study to ensure activeStudies excludes LOCKED while counting phaseCounts.lockedCount
            val rawStudies = demoRepo.observeStudies("demo_local_user").first()
            val rawAnimals = demoRepo.observeAnimals("demo_local_user").first()
            val rawInLife = demoRepo.observeInLifeRecords("demo_local_user").first()
            val rawClinPath = demoRepo.observeClinPathSamples("demo_local_user").first()
            val lockedStudy = Study(
                id = "archived_study_999",
                studyCode = "ARC-2025-999",
                title = "Archived Safety Pharm Study",
                status = StudyStatus.LOCKED.code,
                qaSigned = true,
            )

            val computed = StudyOverviewHelper.compute(
                studies = rawStudies + lockedStudy,
                animals = rawAnimals,
                inLifeRecords = rawInLife,
                clinPathSamples = rawClinPath,
            )

            assertEquals(2, computed.phaseCounts.activeCount)
            assertEquals(1, computed.phaseCounts.inLifeCount)
            assertEquals(1, computed.phaseCounts.protocolCount)
            assertEquals(1, computed.phaseCounts.lockedCount)
            assertEquals(3, computed.phaseCounts.totalCount)
            assertTrue(computed.activeStudies.none { it.study.studyCode == "ARC-2025-999" })
            // IN_LIFE study is prioritized first
            val primaryItem = computed.activeStudies.first()
            assertEquals("GLP-TOX-2026-001", primaryItem.study.studyCode)
            assertEquals(StudyStatus.IN_LIFE, primaryItem.currentPhase)
            assertEquals(
                rawAnimals.count { it.studyId == primaryItem.study.id },
                primaryItem.animalCount,
            )

            // 2. Verify LimsViewModel exposes synced UiState.Success<StudyOverviewSummary>
            val vmState = vm.studyOverviewState.value
            assertTrue(vmState is UiState.Success)
            val vmSummary = (vmState as UiState.Success).data
            assertEquals(2, vmSummary.activeStudies.size)

            // 3. Verify StudyOverviewCard UI renders active study count, current phase, animal count & switches studies
            var openedStudyId: String? = null
            val uiOverviewState = mutableStateOf<UiState<StudyOverviewSummary>>(vmState)

            composeTestRule.setContent {
                PreClinLimsTheme(darkTheme = false) {
                    CompositionLocalProvider(LocalStrings provides EnStrings) {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            StudyOverviewCard(
                                overviewState = uiOverviewState.value,
                                onOpenStudyDetail = { openedStudyId = it },
                                onNavigateToStudies = {},
                                onNavigateToGrouping = {},
                                onLoadDemoStudy = {},
                            )
                        }
                    }
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("study_overview_card").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("study_overview_phase_strip").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("study_overview_focus_card").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("study_overview_current_phase").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("study_overview_phase_stepper").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("study_overview_animal_count").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithText("GLP-TOX-2026-001").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithText("${primaryItem.animalCount}").performScrollTo().assertIsDisplayed()

            // Switch to second active study (PK-DOG-2026-008, PROTOCOL phase)
            val pkItem = computed.activeStudies.first { it.study.studyCode == "PK-DOG-2026-008" }
            composeTestRule.onNodeWithTag("study_overview_chip_PK-DOG-2026-008").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("PK-DOG-2026-008").performScrollTo().assertIsDisplayed()
            assertEquals(StudyStatus.PROTOCOL, pkItem.currentPhase)

            // Open detail action passes currently focused study ID
            composeTestRule.onNodeWithTag("study_overview_open_detail_button").performScrollTo().performClick()
            assertEquals(pkItem.study.id, openedStudyId)

            // Verify Loading and Empty states render cleanly
            uiOverviewState.value = UiState.Loading
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("study_overview_loading").performScrollTo().assertIsDisplayed()

            uiOverviewState.value = UiState.Success(StudyOverviewSummary())
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("study_overview_empty").performScrollTo().assertIsDisplayed()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `clinical pathology trends dashboard computes cohort longitudinal body weight and food consumption and switches cohorts`() {
        val demoRepo = DemoLimsRepository()
        val studies = runBlocking { demoRepo.observeStudies("demo_local_user").first() }
        val animals = runBlocking { demoRepo.observeAnimals("demo_local_user").first() }
        val inLife = runBlocking { demoRepo.observeInLifeRecords("demo_local_user").first() }
        val study = studies.first()

        // 1. Unit verify cohort options and G1 vs G4 longitudinal weight & food calculations
        val cohorts = CohortTrendsHelper.availableCohorts(study, animals)
        assertEquals(4, cohorts.size)
        val g1Trends = CohortTrendsHelper.computeCohortTrends(study, "G1", animals, inLife)
        val g4Trends = CohortTrendsHelper.computeCohortTrends(study, "G4", animals, inLife)

        assertEquals(2, g1Trends.animalCount)
        assertEquals(listOf(1L, 7L, 14L, 21L), g1Trends.dayPoints.map { it.studyDay })
        assertTrue(g1Trends.meanWeightChangePct!! > 15.0)
        assertTrue(g1Trends.meanDailyFoodG!! > 20.0)

        assertEquals(2, g4Trends.animalCount)
        assertEquals(listOf(1L, 7L, 14L, 21L), g4Trends.dayPoints.map { it.studyDay })
        assertTrue(g4Trends.meanWeightChangePct!! < 0.0)
        assertTrue(g4Trends.meanDailyFoodG!! < g1Trends.meanDailyFoodG!!)

        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(LocalStrings provides EnStrings) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        CohortTrendsDashboardCard(
                            study = study,
                            animals = animals,
                            inLifeRecords = inLife,
                        )
                    }
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cohort_trends_dashboard_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("cohort_weight_chart_canvas").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("cohort_food_chart_canvas").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("cohort_weight_tooltip").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("cohort_food_tooltip").performScrollTo().assertIsDisplayed()

        // Switch cohort to G4 and toggle Individual Animals view + inspect Day 14
        composeTestRule.onNodeWithTag("cohort_chip_G4").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cohort_view_individual").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cohort_day_chip_14").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("4001M (M)").performScrollTo().assertIsDisplayed()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `glp audit trail logs changes to weight, food consumption, and dosage with timestamp and userId and filters clinical changes`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "glp_user_409",
                authDisplayName = "Dr. Zhao",
                authEmail = "zhao@preclin-lims.local",
                isDemoMode = true,
            )
            advanceUntilIdle()

            val study = demoRepo.observeStudies("glp_user_409").first().first()
            val animal = demoRepo.observeAnimals("glp_user_409").first().first { it.studyId == study.id }
            val initialLogs = demoRepo.observeAuditLogs("glp_user_409").first().size

            // 1. Create and then update Body Weight, Food Consumption (FEEDING), and Dosage (DOSING)
            val signMeta = ESignSubmissionMetadata(
                signedByUsername = "zhao@preclin-lims.local",
                signatureMeaning = "Author / Lab Record Verification",
                reason = "Initial cage-side recording",
            )
            vm.captureBodyWeight(study, animal, 23L, 271.0, 17.5, "Baseline day 23", signMeta)
            vm.captureFeeding(study, animal, 23L, 45.0, 19.0, "Standard diet", signMeta)
            vm.captureDosingExecution(study, animal, 23L, 15.0, 2.71, "PO", "LOT-20261015", "Dose check", signMeta)
            advanceUntilIdle()

            val allInLife = demoRepo.observeInLifeRecords("glp_user_409").first()
            val bwRec = allInLife.first { it.parsedType == InLifeRecordType.BODY_WEIGHT && it.studyDay == 23L && it.animalId == animal.id }
            val feedRec = allInLife.first { it.parsedType == InLifeRecordType.FEEDING && it.studyDay == 23L && it.animalId == animal.id }
            val doseRec = allInLife.first { it.parsedType == InLifeRecordType.DOSING && it.studyDay == 23L && it.animalId == animal.id }

            // Amend each clinical record with GLP change reason
            vm.updateInLifeRecord(
                existingRecord = bwRec,
                updatedRecord = bwRec.copy(bodyWeightG = 274.2, foodRemainingG = 16.0),
                reason = "Scale re-zero calibration",
                eSign = signMeta.copy(reason = "Scale re-zero calibration"),
            )
            vm.updateInLifeRecord(
                existingRecord = feedRec,
                updatedRecord = feedRec.copy(foodGivenG = 48.0, foodRemainingG = 18.0),
                reason = "Corrected hopper ration weight",
                eSign = signMeta.copy(reason = "Corrected hopper ration weight"),
            )
            vm.updateInLifeRecord(
                existingRecord = doseRec,
                updatedRecord = doseRec.copy(doseTargetMgKg = 20.0, doseVolumeMl = 3.2),
                reason = "Corrected dosing syringe volume readout",
                eSign = signMeta.copy(reason = "Corrected dosing syringe volume readout"),
            )
            advanceUntilIdle()

            // Animal latestWeightG synced to amended weight
            val updatedAnimal = demoRepo.observeAnimals("glp_user_409").first().first { it.id == animal.id }
            assertEquals(274.2, updatedAnimal.latestWeightG, 0.01)

            // 3 creates + 3 updates = 6 immutable audit log entries with userId & timestamps
            val logs = demoRepo.observeAuditLogs("glp_user_409").first()
            assertEquals(initialLogs + 6, logs.size)

            val bwEditLog = logs.first { it.entityId == bwRec.id && it.parsedAction == AuditAction.UPDATE }
            assertEquals("glp_user_409", bwEditLog.resolvedOperatorId)
            assertTrue(bwEditLog.createdAt != null)
            assertTrue(bwEditLog.beforeData.contains("BodyWeight=271.0g"))
            assertTrue(bwEditLog.afterData.contains("BodyWeight=274.2g"))

            val feedEditLog = logs.first { it.entityId == feedRec.id && it.parsedAction == AuditAction.UPDATE }
            assertEquals("glp_user_409", feedEditLog.resolvedOperatorId)
            assertTrue(feedEditLog.beforeData.contains("FoodConsumed=26.0g"))
            assertTrue(feedEditLog.afterData.contains("FoodConsumed=30.0g"))

            val doseEditLog = logs.first { it.entityId == doseRec.id && it.parsedAction == AuditAction.UPDATE }
            assertEquals("glp_user_409", doseEditLog.resolvedOperatorId)
            assertTrue(doseEditLog.beforeData.contains("TargetDose=15.0mg/kg"))
            assertTrue(doseEditLog.afterData.contains("TargetDose=20.0mg/kg"))
            assertTrue(doseEditLog.afterData.contains("Volume=3.2mL"))

            // Locked record cannot be amended
            vm.signOffInLifeRecord(bwRec, "QA Lock", "Final review", "zhao@preclin-lims.local")
            advanceUntilIdle()
            val signedBw = demoRepo.observeInLifeRecords("glp_user_409").first().first { it.id == bwRec.id }
            assertTrue(signedBw.qaSigned)
            val blockedEdit = demoRepo.updateInLifeRecord("glp_user_409", signedBw, signedBw.copy(bodyWeightG = 999.0), "Tamper", "Dr. Zhao")
            assertTrue(blockedEdit.isFailure)

            // Verify AuditScreen displays clinical filter chip, operatorId, timestamp, and before/after diffs
            composeTestRule.setContent {
                PreClinLimsTheme(darkTheme = false) {
                    CompositionLocalProvider(LocalStrings provides EnStrings) {
                        AuditScreen(
                            profileState = UiState.Success(LabProfile(userId = "glp_user_409", displayName = "Dr. Zhao")),
                            studiesState = UiState.Success(listOf(study)),
                            auditLogsState = UiState.Success(logs),
                            themeMode = AppThemeMode.LIGHT,
                            onThemeModeChange = {},
                            language = AppLanguage.EN,
                            onLanguageChange = {},
                            onUpdateProfileRole = { _, _, _ -> },
                            onSignOffStudy = { _, _, _, _, _ -> },
                            onSignOut = {},
                        )
                    }
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("audit_lazy_column")
                .performScrollToNode(hasTestTag("audit_filter_clinical_data"))
            composeTestRule.onNodeWithTag("audit_filter_clinical_data").performClick()
            composeTestRule.onNodeWithTag("audit_action_chip_UPDATE").performScrollTo().performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("audit_lazy_column")
                .performScrollToNode(hasTestTag("audit_operator_id_${bwEditLog.id}"))
            composeTestRule.onNodeWithTag("audit_operator_id_${bwEditLog.id}").assertIsDisplayed()
            composeTestRule.onNodeWithTag("audit_timestamp_${bwEditLog.id}").assertIsDisplayed()
            composeTestRule.onNodeWithTag("audit_lazy_column")
                .performScrollToNode(hasTestTag("audit_diff_block_${doseEditLog.id}"))
            composeTestRule.onNodeWithTag("audit_diff_block_${doseEditLog.id}").assertIsDisplayed()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `qr animal scanner parses cage payloads, generates QR bitmap, and retrieves longitudinal animal record history`() {
        val demoRepo = DemoLimsRepository()
        val studies = runBlocking { demoRepo.observeStudies("demo_local_user").first() }
        val animals = runBlocking { demoRepo.observeAnimals("demo_local_user").first() }
        val inLife = runBlocking { demoRepo.observeInLifeRecords("demo_local_user").first() }
        val clinPath = runBlocking { demoRepo.observeClinPathSamples("demo_local_user").first() }
        val auditLogs = runBlocking { demoRepo.observeAuditLogs("demo_local_user").first() }
        val targetAnimal = animals.first { it.animalCode == "1001M" }

        // 1. Unit verify QR payload encoding + ZXing QR generation
        val encodedPayload = AnimalQrHelper.encodeCageQrPayload(targetAnimal)
        assertTrue(encodedPayload.contains("1001M"))
        val qrBitmap = generateQrImageBitmap(encodedPayload, 160)
        assertTrue(qrBitmap != null && qrBitmap.width == 160 && qrBitmap.height == 160)

        // 2. Verify pipe, JSON, URI, RFID, and untyped payload resolution
        val payloads = listOf(
            encodedPayload,
            """{"animalCode":"1001M","studyCode":"${targetAnimal.studyCode}"}""",
            "preclin://animal/1001M?study=${targetAnimal.studyCode}",
            "RFID:${targetAnimal.rfidTag}",
            "1001M",
        )
        payloads.forEach { raw ->
            val match = AnimalQrHelper.resolveAnimalHistory(
                rawPayload = raw,
                animals = animals,
                studies = studies,
                inLifeRecords = inLife,
                clinPathSamples = clinPath,
                auditLogs = auditLogs,
            )
            assertTrue("Expected Found for payload $raw", match is AnimalQrMatchResult.Found)
            val found = match as AnimalQrMatchResult.Found
            assertEquals("1001M", found.history.animal.animalCode)
            assertTrue(found.history.inLifeRecords.isNotEmpty())
        }

        // Unknown QR returns NotFound cleanly
        val notFound = AnimalQrHelper.resolveAnimalHistory(
            rawPayload = "PRECLIN-LIMS:ANIMAL:UNKNOWN-999",
            animals = animals,
            studies = studies,
            inLifeRecords = inLife,
            clinPathSamples = clinPath,
            auditLogs = auditLogs,
        )
        assertTrue(notFound is AnimalQrMatchResult.NotFound)

        var openedStudyId: String? = null
        var openedInLifeStudyId: String? = null
        var openedClinPathAnimalId: String? = null

        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(LocalStrings provides EnStrings) {
                    val snackbarHostState = remember { SnackbarHostState() }
                    AnimalQrScannerScreen(
                        studies = studies,
                        animals = animals,
                        inLifeRecords = inLife,
                        clinPathSamples = clinPath,
                        auditLogs = auditLogs,
                        snackbarHostState = snackbarHostState,
                        onBack = {},
                        onOpenStudyDetail = { openedStudyId = it },
                        onOpenInLifeForStudy = { openedInLifeStudyId = it },
                        onOpenClinPathEntry = { _, animalId -> openedClinPathAnimalId = animalId },
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("qr_permission_rationale_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("qr_request_camera_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("qr_manual_input").performScrollTo().performTextInput("UNKNOWN-999")
        composeTestRule.onNodeWithTag("qr_manual_lookup_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("qr_match_warning_card").assertIsDisplayed()

        // Lookup valid animal via quick-pick chip
        composeTestRule.onNodeWithTag("qr_scanner_lazy_column")
            .performScrollToNode(hasTestTag("qr_quick_animal_1001M"))
        composeTestRule.onNodeWithTag("qr_quick_animal_1001M").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("qr_history_header_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("qr_history_animal_code").assertIsDisplayed()
        composeTestRule.onNodeWithTag("qr_scanner_lazy_column")
            .performScrollToNode(hasTestTag("qr_history_tab_inlife"))
        composeTestRule.onNodeWithTag("qr_history_tab_inlife").performClick()
        composeTestRule.waitForIdle()

        val firstInLife = inLife.first { it.animalCode == "1001M" }
        composeTestRule.onNodeWithTag("qr_scanner_lazy_column")
            .performScrollToNode(hasTestTag("qr_history_inlife_${firstInLife.id}"))
        composeTestRule.onNodeWithTag("qr_history_inlife_${firstInLife.id}").assertIsDisplayed()

        // Verify quick navigation actions from retrieved history
        composeTestRule.onNodeWithTag("qr_scanner_lazy_column")
            .performScrollToNode(hasTestTag("qr_history_go_inlife_btn"))
        composeTestRule.onNodeWithTag("qr_history_go_inlife_btn").performClick()
        composeTestRule.onNodeWithTag("qr_scanner_lazy_column")
            .performScrollToNode(hasTestTag("qr_history_go_clinpath_btn"))
        composeTestRule.onNodeWithTag("qr_history_go_clinpath_btn").performClick()
        composeTestRule.onNodeWithTag("qr_scanner_lazy_column")
            .performScrollToNode(hasTestTag("qr_history_go_study_btn"))
        composeTestRule.onNodeWithTag("qr_history_go_study_btn").performClick()
        assertEquals(targetAnimal.studyId, openedInLifeStudyId)
        assertEquals(targetAnimal.id, openedClinPathAnimalId)
        assertEquals(targetAnimal.studyId, openedStudyId)

        // Verify Scan Next returns to scanner lookup mode
        composeTestRule.onNodeWithTag("qr_scanner_lazy_column")
            .performScrollToNode(hasTestTag("qr_scan_next_button"))
        composeTestRule.onNodeWithTag("qr_scan_next_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("qr_manual_input").assertIsDisplayed()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `21 CFR Part 11 digital signing enforces credentials, timestamp preview, attempt guard, and signs dosing records`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Dr. Lin",
                authEmail = "demo@preclin-lims.local",
            )
            val collectJob = launch {
                launch { vm.profileState.collect() }
                launch { vm.studiesState.collect() }
                launch { vm.animalsState.collect() }
                launch { vm.inLifeState.collect() }
                launch { vm.auditLogsState.collect() }
            }
            advanceUntilIdle()

            val studies = (vm.studiesState.value as UiState.Success).data
            val animals = (vm.animalsState.value as UiState.Success).data

            var signedCalls = 0
            var lastSignedUser = ""
            var lastMeaning = ""
            val showStandaloneESign = mutableStateOf(true)

            composeTestRule.setContent {
                PreClinLimsTheme(darkTheme = false) {
                    CompositionLocalProvider(LocalStrings provides EnStrings) {
                        if (showStandaloneESign.value) {
                            ESignDialog(
                                targetTitle = "TX-2026-001 / 1001M · Body Weight",
                                signerName = "Dr. Lin",
                                signerId = "demo_local_user",
                                operationSummary = "Day 29 · Wt 285.0g",
                                expectedUsernameHint = "demo",
                                needsPasswordSetup = false,
                                onAuthenticate = vm::authenticateESignCredential,
                                onDismiss = { showStandaloneESign.value = false },
                                onConfirm = { verifiedUsername, meaning, _, _ ->
                                    signedCalls += 1
                                    lastSignedUser = verifiedUsername
                                    lastMeaning = meaning
                                    showStandaloneESign.value = false
                                },
                            )
                        }
                    }
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("glp_esign_dialog").assertIsDisplayed()
            composeTestRule.onNodeWithTag("esign_part11_badge").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("esign_timestamp_preview").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("confirm_esign_button").assertIsNotEnabled()

            // Wrong password 3 times -> triggers lockout warning & blocks save
            composeTestRule.onNodeWithTag("esign_username_input").performScrollTo().performTextInput("demo")
            composeTestRule.onNodeWithTag("esign_attest_checkbox").performScrollTo().performClick()
            repeat(3) {
                composeTestRule.onNodeWithTag("esign_password_input").performScrollTo().performTextInput("badpw")
                composeTestRule.onNodeWithTag("confirm_esign_button").performClick()
                advanceUntilIdle()
                composeTestRule.waitForIdle()
            }
            composeTestRule.onNodeWithTag("esign_auth_error").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("esign_lockout_warning").performScrollTo().assertIsDisplayed()
            assertEquals(0, signedCalls)

            // Valid credentials -> clears error, invokes onConfirm
            composeTestRule.onNodeWithTag("esign_password_input").performScrollTo().performTextInput("demo")
            composeTestRule.onNodeWithTag("confirm_esign_button").performClick()
            advanceUntilIdle()
            composeTestRule.waitForIdle()
            assertEquals(1, signedCalls)
            assertEquals("demo", lastSignedUser)
            assertTrue(lastMeaning.isNotBlank())

            // Verify dosing execution persists signedByUsername, signatureMeaning, signedAt & AuditLog
            val targetStudy = studies.first()
            val targetAnimal = animals.first { it.studyId == targetStudy.id }
            val preCount = demoRepo.observeInLifeRecords("demo_local_user").first().size
            vm.captureDosingExecution(
                study = targetStudy,
                animal = targetAnimal,
                studyDay = 29L,
                doseTargetMgKg = 30.0,
                doseVolumeMl = 1.42,
                doseRoute = "PO",
                testArticleLot = "LOT-2026-01",
                notes = "Part 11 signed dosing check",
                eSign = ESignSubmissionMetadata(
                    signedByUsername = lastSignedUser,
                    signatureMeaning = lastMeaning,
                    reason = "Verified dosing syringe volume & subject ID",
                ),
            )
            advanceUntilIdle()
            val updatedInLife = demoRepo.observeInLifeRecords("demo_local_user").first()
            assertEquals(preCount + 1, updatedInLife.size)
            val savedDose = updatedInLife.first { it.studyDay == 29L && it.parsedType == InLifeRecordType.DOSING }
            assertEquals("demo", savedDose.signedByUsername)
            assertEquals(lastMeaning, savedDose.signatureMeaning)
            assertTrue(savedDose.signedAt != null)

            val doseAudit = demoRepo.observeAuditLogs("demo_local_user").first()
                .first { it.entityId == savedDose.id }
            assertEquals("demo", doseAudit.signedByUsername)
            assertEquals(lastMeaning, doseAudit.signatureMeaning)

            collectJob.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `pharmacy test article dispense gates behind 21 CFR Part 11 ESignDialog and writes signed audit trail`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Dr. Lin",
                authEmail = "demo@preclin-lims.local",
            )
            val collectJob = launch {
                launch { vm.profileState.collect() }
                launch { vm.studiesState.collect() }
                launch { vm.animalsState.collect() }
                launch { vm.inLifeState.collect() }
                launch { vm.testArticlesState.collect() }
                launch { vm.auditLogsState.collect() }
            }
            advanceUntilIdle()

            val studies = (vm.studiesState.value as UiState.Success).data
            val animals = (vm.animalsState.value as UiState.Success).data
            val inLife = (vm.inLifeState.value as UiState.Success).data
            val articles = (vm.testArticlesState.value as UiState.Success).data

            var dispensedSignedCount = 0
            composeTestRule.setContent {
                PreClinLimsTheme(darkTheme = false) {
                    CompositionLocalProvider(LocalStrings provides EnStrings) {
                        LabsAndPharmacyScreen(
                            studiesState = UiState.Success(studies),
                            animalsState = UiState.Success(animals),
                            clinPathState = UiState.Success(emptyList()),
                            testArticlesState = UiState.Success(articles),
                            inLifeRecords = inLife,
                            isMutating = false,
                            operatorName = "Dr. Lin",
                            operatorId = "demo_local_user",
                            expectedUsernameHint = "demo",
                            needsPasswordSetup = false,
                            onAuthenticateESign = vm::authenticateESignCredential,
                            onCreateSample = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
                            onSignOffSample = { _, _, _, _ -> },
                            onCreateTestArticle = { _, _, _, _, _, _, _, _, _, _ -> },
                            onDispenseTestArticle = { _, _, _ -> },
                            onDispenseTestArticleSigned = { art, qty, rsn, meta ->
                                dispensedSignedCount += 1
                                vm.dispenseTestArticle(art, qty, rsn, meta)
                            },
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("labs_tab_pharmacy").performClick()
            composeTestRule.waitForIdle()
            val approvedArticle = articles.first { it.balanceQty > 10.0 }
            composeTestRule.onNodeWithTag("labs_lazy_column")
                .performScrollToNode(hasTestTag("dispense_article_btn_${approvedArticle.id}"))
            composeTestRule.onNodeWithTag("dispense_article_btn_${approvedArticle.id}").performClick()
            composeTestRule.waitForIdle()

            // Confirm dispense modal -> must open ESignDialog instead of immediately dispensing
            composeTestRule.onNodeWithTag("confirm_dispense_button").performClick()
            composeTestRule.waitForIdle()
            assertEquals(0, dispensedSignedCount)
            composeTestRule.onNodeWithTag("glp_esign_dialog").assertIsDisplayed()

            composeTestRule.onNodeWithTag("esign_username_input").performScrollTo().performTextInput("demo")
            composeTestRule.onNodeWithTag("esign_password_input").performScrollTo().performTextInput("demo")
            composeTestRule.onNodeWithTag("esign_attest_checkbox").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("confirm_esign_button").performClick()
            advanceUntilIdle()
            composeTestRule.waitForIdle()

            assertEquals(1, dispensedSignedCount)
            val dispenseAudit = demoRepo.observeAuditLogs("demo_local_user").first()
                .first { it.action == AuditAction.DISPENSE.code && it.entityId == approvedArticle.id }
            assertEquals("demo", dispenseAudit.signedByUsername)
            assertTrue(dispenseAudit.signatureMeaning.isNotBlank())

            collectJob.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `daily vitals entry form validates food overflow, displays weight drop alert, and saves vitals with esign`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Demo 研究员",
                authEmail = "demo@preclin-lims.local",
                isDemoMode = true,
            )
            val collectJob = launch {
                launch { vm.studiesState.collect() }
                launch { vm.animalsState.collect() }
                launch { vm.inLifeState.collect() }
                launch { vm.auditLogsState.collect() }
            }
            advanceUntilIdle()

            val initialRecordsCount = demoRepo.observeInLifeRecords("demo_local_user").first().size
            val initialLogsCount = demoRepo.observeAuditLogs("demo_local_user").first().size

            composeTestRule.setContent {
                val studiesState = vm.studiesState.collectAsState()
                val animalsState = vm.animalsState.collectAsState()
                val inLifeState = vm.inLifeState.collectAsState()
                val isMutating = vm.isMutating.collectAsState()
                val hasConfigured = vm.hasConfiguredESignPassword.collectAsState()
                PreClinLimsTheme(darkTheme = false) {
                    CompositionLocalProvider(LocalStrings provides EnStrings) {
                        InLifeScreen(
                            studiesState = studiesState.value,
                            animalsState = animalsState.value,
                            inLifeState = inLifeState.value,
                            preselectedStudyId = null,
                            isMutating = isMutating.value,
                            operatorName = "Demo 研究员",
                            operatorId = "demo_local_user",
                            expectedUsernameHint = vm.expectedESignUsernameHint(),
                            needsPasswordSetup = !hasConfigured.value,
                            onAuthenticateESign = vm::authenticateESignCredential,
                            onCaptureWeight = vm::captureBodyWeight,
                            onCaptureDailyVitals = vm::captureDailyVitals,
                            onCaptureObservation = vm::captureClinicalObservation,
                            onCaptureDosing = vm::captureDosingExecution,
                            onSignOffRecord = vm::signOffInLifeRecord,
                            onGoToStudies = {},
                        )
                    }
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("daily_vitals_entry_form"))

            // 1. Food remaining exceeding food given disables submit button
            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("input_vitals_food_given"))
            composeTestRule.onNodeWithTag("input_vitals_food_given").performTextReplacement("30.0")
            composeTestRule.onNodeWithTag("input_vitals_food_remaining").performTextReplacement("35.0")
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("submit_weight_button"))
            composeTestRule.onNodeWithTag("submit_weight_button").assertIsNotEnabled()

            // 2. Enter valid food consumption + weight drop >= 10% + body temperature
            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("input_vitals_study_day"))
            composeTestRule.onNodeWithTag("input_vitals_study_day").performTextReplacement("24")
            composeTestRule.onNodeWithTag("input_body_weight").performTextReplacement("180.0")
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("vitals_weight_drop_alert"))
            composeTestRule.onNodeWithTag("vitals_weight_drop_alert").assertIsDisplayed()

            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("input_vitals_food_given"))
            composeTestRule.onNodeWithTag("input_vitals_food_given").performTextReplacement("50.0")
            composeTestRule.onNodeWithTag("input_vitals_food_remaining").performTextReplacement("14.5")
            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("input_vitals_body_temp"))
            composeTestRule.onNodeWithTag("input_vitals_body_temp").performTextReplacement("37.2")
            composeTestRule.onNodeWithTag("input_vitals_notes").performTextReplacement("Morning vitals check")

            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("submit_weight_button"))
            composeTestRule.onNodeWithTag("submit_weight_button").assertIsEnabled().performClick()
            composeTestRule.waitForIdle()

            // 3. Complete 21 CFR Part 11 E-Sign
            composeTestRule.onNodeWithTag("glp_esign_dialog").assertIsDisplayed()
            composeTestRule.onNodeWithTag("esign_username_input").performScrollTo().performTextInput("demo")
            composeTestRule.onNodeWithTag("esign_password_input").performScrollTo().performTextInput("demo")
            composeTestRule.onNodeWithTag("esign_attest_checkbox").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("confirm_esign_button").performClick()
            advanceUntilIdle()
            composeTestRule.waitForIdle()

            val records = demoRepo.observeInLifeRecords("demo_local_user").first()
            assertEquals(initialRecordsCount + 1, records.size)
            val savedVitals = records.first { it.studyDay == 24L && kotlin.math.abs(it.bodyWeightG - 180.0) < 0.01 }
            assertEquals(50.0, savedVitals.foodGivenG, 0.01)
            assertEquals(14.5, savedVitals.foodRemainingG, 0.01)
            assertEquals(35.5, savedVitals.computedFoodConsumedG, 0.01)
            assertEquals(37.2, savedVitals.bodyTempC, 0.01)
            assertEquals("Morning vitals check", savedVitals.notes)
            assertEquals("demo", savedVitals.signedByUsername)
            assertTrue(savedVitals.signedAt != null)

            val logs = demoRepo.observeAuditLogs("demo_local_user").first()
            assertEquals(initialLogsCount + 1, logs.size)
            val vitalsAudit = logs.first()
            assertTrue(vitalsAudit.summary.contains("50.0g"))
            assertTrue(vitalsAudit.summary.contains("35.5g"))
            assertTrue(vitalsAudit.summary.contains("37.2°C"))
            assertEquals("demo", vitalsAudit.signedByUsername)
            assertTrue(vitalsAudit.signedAt != null)

            collectJob.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `audit log manager enforces userId, server timestamps, rules bounds, field diffs, and rejects unauthenticated writes`() = runTest {
        // 1. Validate buildAuditPayload for plain mutation vs signed E-Sign mutation
        val uid = "glp_researcher_001"
        val unsignedEntry = AuditModificationEntry.forMutation(
            category = AuditCategory.IN_LIFE,
            action = AuditAction.UPDATE,
            entityType = "InLifeRecord".repeat(6), // > 40 chars -> must clamp
            entityId = "rec_12345",
            entityLabel = "GLP-TOX-001 / 1001M",
            summary = "Updated body weight measurement",
            reason = "Scale re-verification",
            operatorName = "Dr. Chen",
            beforeData = "bodyWeightG=220.0",
            afterData = "bodyWeightG=224.5",
        )
        val unsignedPayload = AuditLogManager.buildAuditPayload(uid, unsignedEntry)
        assertEquals(AuditCategory.IN_LIFE.code, unsignedPayload["category"])
        assertEquals(AuditAction.UPDATE.code, unsignedPayload["action"])
        assertEquals(uid, unsignedPayload["operatorUid"])
        assertEquals(uid, unsignedPayload["operatorId"])
        assertEquals(FieldValue.serverTimestamp(), unsignedPayload["createdAt"])
        assertFalse(unsignedPayload.containsKey("signedAt"))
        assertFalse(unsignedPayload.containsKey("signedByUsername"))
        assertTrue((unsignedPayload["entityType"] as String).length <= 40)

        val eSignEntry = AuditModificationEntry.forMutation(
            category = AuditCategory.TEST_ARTICLE,
            action = AuditAction.DISPENSE,
            entityType = "TestArticle",
            entityId = "art_900",
            entityLabel = "PC-2026-A / LOT-01",
            summary = "Dispensed 12.5g for Day 24 dosing",
            reason = "Protocol scheduled dosing",
            operatorName = "Dr. Chen",
            beforeData = "balance=412.5g",
            afterData = "balance=400.0g",
            eSign = ESignSubmissionMetadata(
                signedByUsername = "chen.sd",
                signatureMeaning = "Review & Approval",
                reason = "Verified formulation prep",
            ),
        )
        val signedPayload = AuditLogManager.buildAuditPayload(uid, eSignEntry)
        assertEquals(uid, signedPayload["operatorUid"])
        assertEquals(uid, signedPayload["operatorId"])
        assertEquals("chen.sd", signedPayload["signedByUsername"])
        assertEquals("Review & Approval", signedPayload["signatureMeaning"])
        assertEquals("Verified formulation prep", signedPayload["reason"])
        assertEquals(FieldValue.serverTimestamp(), signedPayload["createdAt"])
        assertEquals(FieldValue.serverTimestamp(), signedPayload["signedAt"])

        // 2. Reject blank uid
        var rejectedBlankUid = false
        try {
            AuditLogManager.buildAuditPayload("   ", unsignedEntry)
        } catch (_: IllegalArgumentException) {
            rejectedBlankUid = true
        }
        assertTrue(rejectedBlankUid)

        // 3. computeFieldDiff extracts only modified fields deterministically
        val (beforeDiff, afterDiff) = AuditLogManager.computeFieldDiff(
            before = mapOf("weight" to 210.0, "cage" to "RACK-A-01", "unchanged" to "same"),
            after = mapOf("weight" to 215.5, "cage" to "RACK-B-02", "unchanged" to "same"),
        )
        assertEquals("cage=RACK-A-01, weight=210.0", beforeDiff)
        assertEquals("cage=RACK-B-02, weight=215.5", afterDiff)

        // 4. Reject unauthenticated Firestore audit execution
        val context = ApplicationProvider.getApplicationContext<Context>()
        val testAppName = "audit_manager_unit_test_app"
        val app = FirebaseApp.getApps(context).firstOrNull { it.name == testAppName }
            ?: FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setProjectId("test-glp-project")
                    .setApplicationId("1:1234567890:android:abcdef123456")
                    .setApiKey("test-api-key")
                    .build(),
                testAppName,
            )
        val auth = FirebaseAuth.getInstance(app)
        auth.signOut()
        val db = FirebaseFirestore.getInstance(app, "(default)")
        val manager = AuditLogManager(db, auth)

        val unauthResult = manager.recordModification(uid, unsignedEntry)
        assertTrue(unauthResult.isFailure)

        val unauthBatchResult = manager.commitAuditedBatch(
            expectedUserId = uid,
            operationType = OperationType.UPDATE,
            resourcePath = "users/$uid/studies/st_1",
            entryBuilder = { unsignedEntry },
            writeBuilder = { _, _ -> Unit },
        )
        assertTrue(unauthBatchResult.isFailure)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `barcode and qr scan during inlife data entry identifies animal and auto-fills subject id`() = runTest {
        val mainDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(mainDispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val studies = demoRepo.observeStudies("demo_local_user").first()
            val animals = demoRepo.observeAnimals("demo_local_user").first()
            val targetAnimal = animals.last { it.animalCode != animals.first().animalCode }

            // 1. Unit verify resolveAnimalForDataEntry for QR, 1D barcode, STUDY/ANIMAL, RFID, and NotFound
            val barcodeMatch = AnimalQrHelper.resolveAnimalForDataEntry(
                rawPayload = "BARCODE:${targetAnimal.animalCode}",
                animals = animals,
                studies = studies,
            )
            assertTrue(barcodeMatch is AnimalScanMatchResult.Matched)
            assertEquals(targetAnimal.id, (barcodeMatch as AnimalScanMatchResult.Matched).animal.id)

            val slashBarcodeMatch = AnimalQrHelper.resolveAnimalForDataEntry(
                rawPayload = "${targetAnimal.studyCode}/${targetAnimal.animalCode}",
                animals = animals,
                studies = studies,
            )
            assertTrue(slashBarcodeMatch is AnimalScanMatchResult.Matched)
            assertEquals(targetAnimal.id, (slashBarcodeMatch as AnimalScanMatchResult.Matched).animal.id)

            if (targetAnimal.rfidTag.isNotBlank()) {
                val rfidMatch = AnimalQrHelper.resolveAnimalForDataEntry(
                    rawPayload = targetAnimal.rfidTag,
                    animals = animals,
                    studies = studies,
                )
                assertTrue(rfidMatch is AnimalScanMatchResult.Matched)
                assertEquals(targetAnimal.id, (rfidMatch as AnimalScanMatchResult.Matched).animal.id)
            }

            val notFoundMatch = AnimalQrHelper.resolveAnimalForDataEntry(
                rawPayload = "BARCODE:NONEXISTENT-999",
                animals = animals,
                studies = studies,
            )
            assertTrue(notFoundMatch is AnimalScanMatchResult.NotFound)

            // 2. Compose UI verify InLifeScreen scan dialog auto-fills subject ID & vitals form
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Demo 研究员",
                authEmail = "demo@preclin-lims.local",
                isDemoMode = true,
            )
            val collectJob = launch {
                launch { vm.studiesState.collect() }
                launch { vm.animalsState.collect() }
                launch { vm.inLifeState.collect() }
            }
            advanceUntilIdle()

            composeTestRule.setContent {
                val studiesState = vm.studiesState.collectAsState()
                val animalsState = vm.animalsState.collectAsState()
                val inLifeState = vm.inLifeState.collectAsState()
                val isMutating = vm.isMutating.collectAsState()
                PreClinLimsTheme(darkTheme = false) {
                    CompositionLocalProvider(LocalStrings provides EnStrings) {
                        InLifeScreen(
                            studiesState = studiesState.value,
                            animalsState = animalsState.value,
                            inLifeState = inLifeState.value,
                            preselectedStudyId = studies.first().id,
                            isMutating = isMutating.value,
                            operatorName = "Demo 研究员",
                            operatorId = "demo_local_user",
                            onCaptureWeight = vm::captureBodyWeight,
                            onCaptureDailyVitals = vm::captureDailyVitals,
                            onCaptureObservation = vm::captureClinicalObservation,
                            onCaptureDosing = vm::captureDosingExecution,
                            onSignOffRecord = vm::signOffInLifeRecord,
                            onGoToStudies = {},
                        )
                    }
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("inlife_scan_qr_button"))
            composeTestRule.onNodeWithTag("inlife_scan_qr_button").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("animal_barcode_scanner_dialog").assertIsDisplayed()
            composeTestRule.onNodeWithTag("scan_dialog_manual_input")
                .performScrollTo()
                .performTextReplacement("BARCODE:${targetAnimal.animalCode}")
            composeTestRule.onNodeWithTag("scan_dialog_lookup_button").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("inlife_scan_autofill_banner").assertIsDisplayed()
            composeTestRule.onNodeWithTag("inlife_subject_id_input")
                .assertTextContains(targetAnimal.animalCode)
            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("daily_vitals_entry_form"))
            composeTestRule.onNodeWithTag("daily_vitals_entry_form").assertIsDisplayed()
            composeTestRule.onNode(
                hasText(targetAnimal.animalCode, substring = true) and hasAnyAncestor(hasTestTag("daily_vitals_entry_form")),
            ).assertIsDisplayed()

            collectJob.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `barcode and qr scan during clinpath data entry identifies animal and auto-fills subject id`() = runTest {
        val demoRepo = DemoLimsRepository()
        val studies = demoRepo.observeStudies("demo_local_user").first()
        val animals = demoRepo.observeAnimals("demo_local_user").first()
        val clinPathSamples = demoRepo.observeClinPathSamples("demo_local_user").first()
        val targetAnimal = animals.last { it.animalCode != animals.first().animalCode }

        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(LocalStrings provides EnStrings) {
                    val snackbarHostState = remember { SnackbarHostState() }
                    ClinPathEntryScreen(
                        studies = studies,
                        animals = animals,
                        existingSamples = clinPathSamples,
                        initialStudyId = studies.first().id,
                        isMutating = false,
                        snackbarHostState = snackbarHostState,
                        onBack = {},
                        onSubmitSample = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
                        onLoadDemoStudy = {},
                        onOpenAnimalEntry = {},
                        onGoToStudies = {},
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("clinpath_entry_lazy_column")
            .performScrollToNode(hasTestTag("clinpath_scan_qr_button"))
        composeTestRule.onNodeWithTag("clinpath_scan_qr_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("animal_barcode_scanner_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("scan_dialog_manual_input")
            .performScrollTo()
            .performTextReplacement("${targetAnimal.studyCode}/${targetAnimal.animalCode}")
        composeTestRule.onNodeWithTag("scan_dialog_lookup_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("clinpath_scan_autofill_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("clinpath_animal_search_input")
            .assertTextContains(targetAnimal.animalCode)
        composeTestRule.onNodeWithTag("clinpath_entry_lazy_column")
            .performScrollToNode(hasTestTag("clinpath_linked_animal_banner"))
        composeTestRule.onNode(
            hasText(targetAnimal.id, substring = true) and hasAnyAncestor(hasTestTag("clinpath_linked_animal_banner")),
        ).assertIsDisplayed()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `daily vitals entry form links specific animal id and saves weight, food intake, and clinical symptoms`() = runTest {
        val mainDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(mainDispatcher)
        try {
            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Demo 研究员",
                authEmail = "demo@preclin-lims.local",
                isDemoMode = true,
            )
            val collectJob = launch {
                launch { vm.studiesState.collect() }
                launch { vm.animalsState.collect() }
                launch { vm.inLifeState.collect() }
                launch { vm.auditLogsState.collect() }
            }
            advanceUntilIdle()

            val studies = demoRepo.observeStudies("demo_local_user").first()
            val animals = demoRepo.observeAnimals("demo_local_user").first()
            val targetAnimal = animals.last { it.studyId == studies.first().id }
            val initialRecordsCount = demoRepo.observeInLifeRecords("demo_local_user").first().size
            val initialLogsCount = demoRepo.observeAuditLogs("demo_local_user").first().size

            composeTestRule.setContent {
                val studiesState = vm.studiesState.collectAsState()
                val animalsState = vm.animalsState.collectAsState()
                val inLifeState = vm.inLifeState.collectAsState()
                val isMutating = vm.isMutating.collectAsState()
                val hasConfigured = vm.hasConfiguredESignPassword.collectAsState()
                PreClinLimsTheme(darkTheme = false) {
                    CompositionLocalProvider(LocalStrings provides EnStrings) {
                        InLifeScreen(
                            studiesState = studiesState.value,
                            animalsState = animalsState.value,
                            inLifeState = inLifeState.value,
                            preselectedStudyId = studies.first().id,
                            preselectedAnimalId = targetAnimal.id,
                            isMutating = isMutating.value,
                            operatorName = "Demo 研究员",
                            operatorId = "demo_local_user",
                            expectedUsernameHint = vm.expectedESignUsernameHint(),
                            needsPasswordSetup = !hasConfigured.value,
                            onAuthenticateESign = vm::authenticateESignCredential,
                            onCaptureWeight = vm::captureBodyWeight,
                            onCaptureDailyVitals = vm::captureDailyVitals,
                            onCaptureObservation = vm::captureClinicalObservation,
                            onCaptureDosing = vm::captureDosingExecution,
                            onSignOffRecord = vm::signOffInLifeRecord,
                            onGoToStudies = {},
                        )
                    }
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("daily_vitals_entry_form"))

            // 1. Verify linked Firestore Animal ID is displayed on the form
            composeTestRule.onNodeWithTag("vitals_animal_id_link").assertIsDisplayed()
            composeTestRule.onNode(
                hasText(targetAnimal.id, substring = true) and hasAnyAncestor(hasTestTag("vitals_animal_id_link")),
            ).assertIsDisplayed()

            // 2. Enter body weight, food intake, and observed clinical symptoms + severity
            composeTestRule.onNodeWithTag("input_vitals_study_day").performTextReplacement("26")
            composeTestRule.onNodeWithTag("input_body_weight").performTextReplacement("212.5")
            composeTestRule.onNodeWithTag("input_vitals_food_given").performTextReplacement("48.0")
            composeTestRule.onNodeWithTag("input_vitals_food_remaining").performTextReplacement("19.5")

            composeTestRule.onNodeWithTag("vitals_obs_category_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("vitals_obs_category_option_2").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("input_vitals_obs_finding").performTextReplacement("Mild Piloerection")
            composeTestRule.onNodeWithTag("vitals_severity_MODERATE").performClick()
            composeTestRule.onNodeWithTag("input_vitals_notes").performTextReplacement("Cage-side symptom check")

            composeTestRule.onNodeWithTag("inlife_lazy_column")
                .performScrollToNode(hasTestTag("submit_weight_button"))
            composeTestRule.onNodeWithTag("submit_weight_button").assertIsEnabled().performClick()
            composeTestRule.waitForIdle()

            // 3. Complete 21 CFR Part 11 E-Sign
            composeTestRule.onNodeWithTag("glp_esign_dialog").assertIsDisplayed()
            composeTestRule.onNodeWithTag("esign_username_input").performScrollTo().performTextInput("demo")
            composeTestRule.onNodeWithTag("esign_password_input").performScrollTo().performTextInput("demo")
            composeTestRule.onNodeWithTag("esign_attest_checkbox").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("confirm_esign_button").performClick()
            advanceUntilIdle()
            composeTestRule.waitForIdle()

            // 4. Verify saved record linked to targetAnimal.id contains weight, food intake, and clinical symptoms
            val records = demoRepo.observeInLifeRecords("demo_local_user").first()
            assertEquals(initialRecordsCount + 1, records.size)
            val saved = records.first { it.animalId == targetAnimal.id && it.studyDay == 26L }
            assertEquals(targetAnimal.id, saved.animalId)
            assertEquals(targetAnimal.animalCode, saved.animalCode)
            assertEquals(212.5, saved.bodyWeightG, 0.01)
            assertEquals(48.0, saved.foodGivenG, 0.01)
            assertEquals(19.5, saved.foodRemainingG, 0.01)
            assertEquals(28.5, saved.computedFoodConsumedG, 0.01)
            assertEquals(EnStrings.obsCategories[2], saved.obsCategory)
            assertEquals("Mild Piloerection", saved.obsFinding)
            assertEquals(ObsSeverity.MODERATE.code, saved.obsSeverity)
            assertEquals("Cage-side symptom check", saved.notes)
            assertEquals("demo", saved.signedByUsername)
            assertTrue(saved.signedAt != null)

            // 5. Verify GLP Audit Log captures the combined clinical snapshot & symptom summary
            val logs = demoRepo.observeAuditLogs("demo_local_user").first()
            assertEquals(initialLogsCount + 1, logs.size)
            val audit = logs.first()
            assertTrue(audit.summary.contains("Mild Piloerection"))
            assertTrue(audit.afterData.contains("Symptom=Mild Piloerection"))
            assertTrue(audit.afterData.contains("Severity=MODERATE"))

            collectJob.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `adaptive layout breakpoints, viewport presets, and free ui scaling dialog work across form factors`() {
        val compact = computeAdaptiveLayoutSpec(360.dp, 780.dp, ViewportPreset.PHONE_COMPACT, 1.0f)
        assertEquals(WindowWidthTier.COMPACT, compact.widthTier)
        assertEquals(NavChromeType.BOTTOM_BAR, compact.navChrome)
        assertEquals(2, compact.kpiColumns)
        assertEquals(2, compact.quickActionColumns)
        assertEquals(1, compact.studyGridColumns)
        assertFalse(compact.isTwoPane)

        val ipadPortrait = computeAdaptiveLayoutSpec(768.dp, 1024.dp, ViewportPreset.IPAD_PORTRAIT, 1.0f)
        assertEquals(WindowWidthTier.MEDIUM, ipadPortrait.widthTier)
        assertEquals(NavChromeType.NAV_RAIL, ipadPortrait.navChrome)
        assertEquals(2, ipadPortrait.kpiColumns)
        assertEquals(3, ipadPortrait.quickActionColumns)
        assertEquals(2, ipadPortrait.studyGridColumns)
        assertFalse(ipadPortrait.isTwoPane)

        val expanded = computeAdaptiveLayoutSpec(900.dp, 700.dp, ViewportPreset.AUTO, 0.9f)
        assertEquals(WindowWidthTier.EXPANDED, expanded.widthTier)
        assertEquals(NavChromeType.NAV_RAIL, expanded.navChrome)
        assertEquals(4, expanded.kpiColumns)
        assertEquals(4, expanded.quickActionColumns)
        assertEquals(2, expanded.studyGridColumns)
        assertTrue(expanded.isTwoPane)

        val ipadPro = computeAdaptiveLayoutSpec(1194.dp, 834.dp, ViewportPreset.IPAD_PRO_LANDSCAPE, 1.15f)
        assertEquals(WindowWidthTier.WIDE_TABLET, ipadPro.widthTier)
        assertEquals(NavChromeType.IPAD_SIDEBAR, ipadPro.navChrome)
        assertEquals(4, ipadPro.kpiColumns)
        assertEquals(4, ipadPro.quickActionColumns)
        assertEquals(3, ipadPro.studyGridColumns)
        assertTrue(ipadPro.isTwoPane)
        assertTrue(ipadPro.isWideTablet)
        assertTrue(ipadPro.canShowSideBySideAuth)

        // Narrow tall portrait (e.g. 598x1495dp) must not squish into cramped two-pane even with wide preset
        val narrowTall = computeAdaptiveLayoutSpec(598.dp, 1495.dp, ViewportPreset.DESKTOP_WIDE, 1.15f)
        assertFalse(narrowTall.isTwoPane)
        assertFalse(narrowTall.canShowSideBySideAuth)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = AppPreferences(context)
        prefs.saveViewportPreset(ViewportPreset.IPAD_PRO_LANDSCAPE)
        prefs.saveUiScale(1.15f)
        prefs.saveOrientationMode(ScreenOrientationMode.LANDSCAPE)
        assertEquals(ViewportPreset.IPAD_PRO_LANDSCAPE, prefs.loadViewportPreset())
        assertEquals(1.15f, prefs.loadUiScale(), 0.01f)
        assertEquals(ScreenOrientationMode.LANDSCAPE, prefs.loadOrientationMode())

        // Clamp bounds check
        prefs.saveUiScale(2.5f)
        assertEquals(AppPreferences.MAX_UI_SCALE, prefs.loadUiScale(), 0.01f)
        prefs.saveUiScale(0.2f)
        assertEquals(AppPreferences.MIN_UI_SCALE, prefs.loadUiScale(), 0.01f)

        val presetState = mutableStateOf(ViewportPreset.AUTO)
        val scaleState = mutableStateOf(1.0f)
        composeTestRule.setContent {
            PreClinLimsTheme(darkTheme = false) {
                CompositionLocalProvider(
                    LocalStrings provides EnStrings,
                    LocalAdaptiveSpec provides ipadPro,
                ) {
                    DisplayScaleDialog(
                        viewportPreset = presetState.value,
                        onViewportPresetChange = { presetState.value = it },
                        uiScale = scaleState.value,
                        onUiScaleChange = { scaleState.value = it },
                        onDismiss = {},
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("display_scale_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("viewport_preset_IPAD_PRO_LANDSCAPE").performScrollTo().performClick()
        assertEquals(ViewportPreset.IPAD_PRO_LANDSCAPE, presetState.value)

        composeTestRule.onNodeWithTag("ui_scale_step_115").performScrollTo().performClick()
        assertEquals(1.15f, scaleState.value, 0.01f)

        composeTestRule.onNodeWithTag("ui_scale_reset_button").performScrollTo().performClick()
        assertEquals(ViewportPreset.AUTO, presetState.value)
        assertEquals(1.0f, scaleState.value, 0.01f)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `commercial self registration persists local account, provisions organization, and authenticates esign`() = runTest {
        val mainDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(mainDispatcher)
        try {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val prefs = AppPreferences(context)
            var signedInAccount: LocalRegisteredAccount? = null

            composeTestRule.setContent {
                PreClinLimsTheme(darkTheme = false) {
                    CompositionLocalProvider(LocalStrings provides EnStrings) {
                        AuthScreen(
                            themeMode = AppThemeMode.LIGHT,
                            onThemeModeChange = {},
                            language = AppLanguage.EN,
                            onLanguageChange = {},
                            onDemoSignIn = {},
                            onAuthSuccess = {},
                            onLocalAccountSignIn = { signedInAccount = it },
                        )
                    }
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("auth_tab_register").performScrollTo().performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("register_display_name_input").performScrollTo().performTextInput("Dr. Alice Chen")
            composeTestRule.onNodeWithTag("register_email_input").performScrollTo().performTextInput("alice@novapharm.io")
            composeTestRule.onNodeWithTag("register_username_input").performScrollTo().performTextInput("alicechen")
            composeTestRule.onNodeWithTag("register_password_input").performScrollTo().performTextInput("glp2026")
            composeTestRule.onNodeWithTag("register_job_title_input").performScrollTo().performTextInput("Principal Investigator")
            composeTestRule.onNodeWithTag("register_dept_input").performScrollTo().performTextInput("DMPK & Toxicology")
            composeTestRule.onNodeWithTag("auth_org_name_input").performScrollTo().performTextInput("NovaPharm BioLabs")
            composeTestRule.onNodeWithTag("auth_org_code_input").performScrollTo().performTextInput("NOVA-GLP")
            composeTestRule.onNodeWithTag("auth_plan_ENTERPRISE").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("auth_register_submit_button").performScrollTo().performClick()
            composeTestRule.waitForIdle()

            val created = requireNotNull(signedInAccount)
            assertEquals("alicechen", created.username)
            assertEquals("NovaPharm BioLabs", created.defaultOrgName)
            assertEquals("NOVA-GLP", created.defaultOrgCode)
            assertEquals(OrgPlanTier.ENTERPRISE.code, created.defaultPlanTier)
            assertTrue(prefs.loadLocalAccounts().any { it.username == "alicechen" })

            // Boot workspace with the newly registered commercial account
            val repo = DemoLimsRepository(initialAccount = created)
            val vm = LimsViewModel(
                repository = repo,
                currentUserId = created.userId,
                authDisplayName = created.displayName,
                authEmail = created.email,
                isDemoMode = true,
            )
            val collectJob = launch {
                launch { vm.profileState.collect() }
                launch { vm.activeOrganizationState.collect() }
                launch { vm.orgMembershipsState.collect() }
                launch { vm.orgMembersState.collect() }
            }
            advanceUntilIdle()

            val profile = (vm.profileState.value as UiState.Success).data
            assertEquals("NovaPharm BioLabs", profile?.activeOrgName)
            assertEquals(OrgRole.ORG_OWNER.code, profile?.activeOrgRole)

            val activeOrg = (vm.activeOrganizationState.value as UiState.Success).data
            assertEquals("NovaPharm BioLabs", activeOrg?.name)
            assertEquals(OrgPlanTier.ENTERPRISE, activeOrg?.parsedPlanTier)

            val verifyOk = vm.authenticateESignCredential("alicechen", "glp2026", "Approve Protocol")
            assertTrue(verifyOk is ESignVerifyResult.Verified)
            val verifyBad = vm.authenticateESignCredential("alicechen", "wrongpass", "Approve Protocol")
            assertTrue(verifyBad is ESignVerifyResult.Failed)

            collectJob.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `multi tenant organization rbac roles and org management console manage members and workspaces`() = runTest {
        val mainDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(mainDispatcher)
        try {
            // Verify built-in RBAC matrix across all 6 commercial roles
            assertTrue(OrgRole.ORG_OWNER.hasPermission(OrgPermission.MANAGE_ORG))
            assertTrue(OrgRole.ORG_OWNER.hasPermission(OrgPermission.MANAGE_MEMBERS))
            assertTrue(OrgRole.STUDY_DIRECTOR.hasPermission(OrgPermission.MANAGE_STUDIES))
            assertFalse(OrgRole.STUDY_DIRECTOR.hasPermission(OrgPermission.MANAGE_MEMBERS))
            assertTrue(OrgRole.QA_AUDITOR.hasPermission(OrgPermission.ESIGN_APPROVE))
            assertFalse(OrgRole.QA_AUDITOR.hasPermission(OrgPermission.WRITE_CLINICAL_DATA))
            assertTrue(OrgRole.RESEARCHER.hasPermission(OrgPermission.WRITE_CLINICAL_DATA))
            assertFalse(OrgRole.RESEARCHER.hasPermission(OrgPermission.ESIGN_APPROVE))
            assertTrue(OrgRole.VIVARIUM_TECH.hasPermission(OrgPermission.WRITE_CLINICAL_DATA))
            assertFalse(OrgRole.VIVARIUM_TECH.hasPermission(OrgPermission.VIEW_AUDIT))
            assertTrue(OrgRole.VIEWER.hasPermission(OrgPermission.VIEW_AUDIT))
            assertFalse(OrgRole.VIEWER.hasPermission(OrgPermission.WRITE_CLINICAL_DATA))

            val demoRepo = DemoLimsRepository()
            val vm = LimsViewModel(
                repository = demoRepo,
                currentUserId = "demo_local_user",
                authDisplayName = "Demo 研究员",
                authEmail = "demo@preclin-lims.local",
                isDemoMode = true,
            )
            val collectJob = launch {
                launch { vm.profileState.collect() }
                launch { vm.activeOrganizationState.collect() }
                launch { vm.orgMembershipsState.collect() }
                launch { vm.orgMembersState.collect() }
                launch { vm.activeOrgRole.collect() }
                launch { vm.auditLogsState.collect() }
            }
            advanceUntilIdle()

            val ipadSpec = computeAdaptiveLayoutSpec(1194.dp, 834.dp, ViewportPreset.IPAD_PRO_LANDSCAPE, 1.0f)

            composeTestRule.setContent {
                val role = vm.activeOrgRole.collectAsState()
                val memberships = vm.orgMembershipsState.collectAsState()
                val activeOrg = vm.activeOrganizationState.collectAsState()
                val members = vm.orgMembersState.collectAsState()
                val isMutating = vm.isMutating.collectAsState()
                val snackbarHostState = remember { SnackbarHostState() }

                PreClinLimsTheme(darkTheme = false) {
                    CompositionLocalProvider(
                        LocalStrings provides EnStrings,
                        LocalAdaptiveSpec provides ipadSpec,
                    ) {
                        OrgManagementScreen(
                            currentUserId = vm.currentUserId,
                            activeOrgRole = role.value,
                            orgMembershipsState = memberships.value,
                            activeOrganizationState = activeOrg.value,
                            orgMembersState = members.value,
                            isMutating = isMutating.value,
                            snackbarHostState = snackbarHostState,
                            onBack = {},
                            onCreateOrganization = vm::createOrganization,
                            onJoinOrganizationByInvite = vm::joinOrganizationByInvite,
                            onSwitchOrganization = vm::switchActiveOrganization,
                            onAddMember = vm::addOrInviteOrgMember,
                            onUpdateMemberRoleAndStatus = vm::updateOrgMemberRoleAndStatus,
                            onRemoveMember = vm::removeOrgMember,
                            onRotateInviteCode = vm::rotateOrgInviteCode,
                        )
                    }
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("active_org_hero_card").assertIsDisplayed()
            composeTestRule.onNodeWithTag("org_builtin_roles_card").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("org_lazy_column").assertIsDisplayed()

            // 1. Add a new organization member with STUDY_DIRECTOR role
            composeTestRule.onNodeWithTag("add_org_member_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("add_member_uid_input").performTextInput("bob@preclin-glp.org")
            composeTestRule.onNodeWithTag("add_member_name_input").performTextInput("Dr. Bob Wu")
            composeTestRule.onNodeWithTag("add_member_role_STUDY_DIRECTOR").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("confirm_add_member_button").performClick()
            advanceUntilIdle()
            composeTestRule.waitForIdle()

            val membersAfterAdd = demoRepo.observeOrgMembers("org_demo_glp").first()
            val addedBob = membersAfterAdd.firstOrNull { it.displayName == "Dr. Bob Wu" }
            assertTrue(addedBob != null)
            assertEquals(OrgRole.STUDY_DIRECTOR, addedBob!!.parsedRole)

            // 2. Edit member role to QA_AUDITOR and status to SUSPENDED
            composeTestRule.onNodeWithTag("org_lazy_column")
                .performScrollToNode(hasTestTag("edit_member_${addedBob.id}"))
            composeTestRule.onNodeWithTag("edit_member_${addedBob.id}").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("edit_member_role_QA_AUDITOR").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("edit_member_status_SUSPENDED").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("confirm_edit_member_button").performClick()
            advanceUntilIdle()
            composeTestRule.waitForIdle()

            val updatedBob = demoRepo.observeOrgMembers("org_demo_glp").first().first { it.id == addedBob.id }
            assertEquals(OrgRole.QA_AUDITOR, updatedBob.parsedRole)
            assertEquals(OrgMemberStatus.SUSPENDED, updatedBob.parsedStatus)

            // 3. Create a second organization and verify workspace switch + audit logs
            composeTestRule.onNodeWithTag("open_create_org_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("create_org_name_input").performTextInput("Apex BioResearch")
            composeTestRule.onNodeWithTag("create_org_code_input").performTextInput("APEX-02")
            composeTestRule.onNodeWithTag("plan_tier_ENTERPRISE").performClick()
            composeTestRule.onNodeWithTag("confirm_create_org_button").performClick()
            advanceUntilIdle()
            composeTestRule.waitForIdle()

            val membershipsAfterCreate = demoRepo.observeUserOrgMemberships("demo_local_user").first()
            assertEquals(2, membershipsAfterCreate.size)
            assertTrue(membershipsAfterCreate.any { it.orgName == "Apex BioResearch" })

            val activeOrgAfterCreate = (vm.activeOrganizationState.value as UiState.Success).data
            assertEquals("Apex BioResearch", activeOrgAfterCreate?.name)

            val orgAuditLogs = demoRepo.observeAuditLogs("demo_local_user").first()
                .filter { it.category == AuditCategory.ORGANIZATION.code }
            assertTrue(orgAuditLogs.size >= 3)

            // 4. Switch back to demo org via chip
            composeTestRule.onNodeWithTag("switch_org_org_demo_glp").performScrollTo().performClick()
            advanceUntilIdle()
            composeTestRule.waitForIdle()
            assertEquals("PreClin GLP Labs", (vm.activeOrganizationState.value as UiState.Success).data?.name)

            collectJob.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }
}

