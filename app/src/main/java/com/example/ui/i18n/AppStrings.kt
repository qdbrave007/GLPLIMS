package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AnimalHealthStatus
import com.example.data.model.AnimalSex
import com.example.data.model.AnimalStatus
import com.example.data.model.AuditAction
import com.example.data.model.AuditCategory
import com.example.data.model.ClinPathPanel
import com.example.data.model.ClinPathStatus
import com.example.data.model.CoaStatus
import com.example.data.model.GlpStatus
import com.example.data.model.InLifeRecordType
import com.example.data.model.ObsSeverity
import com.example.data.model.OrgMemberStatus
import com.example.data.model.OrgPermission
import com.example.data.model.OrgPlanTier
import com.example.data.model.OrgRole
import com.example.data.model.StudyStatus
import com.example.data.model.StudyType
import com.example.ui.adaptive.WindowWidthTier

interface AppStrings {
    val isEnglish: Boolean

    // Common
    val cancel: String
    val confirm: String
    val save: String
    val all: String
    val signedBadge: String
    val eSignAction: String
    val themeLabel: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val languageLabel: String
    val appearanceSettingsTitle: String

    // Auth
    val heroImageCd: String
    val appTagline: String
    val demoLoginTitle: String
    val demoDefaultBadge: String
    val demoLoginDesc: String
    val usernameLabel: String
    val passwordLabel: String
    val showPassword: String
    val hidePassword: String
    val demoSignInBtn: String
    val demoInvalidCreds: String
    val orCloudDivider: String
    val googleSignInBtn: String
    val checkingGoogleSession: String
    val openingGoogleAuth: String
    val authSecurityFooter: String

    // Nav Tabs
    val tabWorkbench: String
    val tabStudies: String
    val tabInLife: String
    val tabLabs: String
    val tabAudit: String

    // Demo Banner
    val demoBannerText: String
    val switchToGoogle: String

    // Workbench / Dashboard
    val workbenchBadge: String
    val defaultResearcher: String
    val defaultRole: String
    val defaultDept: String
    val demoSeedTitle: String
    val demoSeedDesc: String
    val loadDemoStudyBtn: String
    val createManuallyBtn: String
    val kpiActiveStudies: String
    val kpiTotalStudiesFmt: String
    val kpiActiveAnimals: String
    val kpiTotalAnimalsFmt: String
    val kpiPendingESign: String
    val kpiPendingESignSub: String
    val kpiAlerts: String
    val kpiAlertsSub: String
    val quickOpsTitle: String
    val quickWeightTitle: String
    val quickWeightSub: String
    val quickObsTitle: String
    val quickObsSub: String
    val quickClinPathTitle: String
    val quickClinPathSub: String
    val quickGroupingTitle: String
    val quickGroupingSub: String
    val recentStudiesTitle: String
    val studyCardMetaFmt: String
    val openStudyDetailCd: String
    val emptyStudiesTitle: String
    val emptyStudiesSub: String
    val newOrViewStudies: String
    val recentAuditTitle: String
    val auditCenterLink: String
    val weightChartTitle: String
    val weightChartSub: String
    val weightChartEmpty: String

    // Studies
    val studiesHeader: String
    val studiesSubheader: String
    val searchStudiesHint: String
    val createStudyFab: String
    val loadStudiesError: String
    val noMatchingStudies: String
    val noMatchingStudiesSub: String
    val daysUnit: String
    val studyChipsAnimalsCohortsFmt: String
    val studySdStartFmt: String
    val createStudyTitle: String
    val studyCodeLabel: String
    val studyTitleLabel: String
    val studyTitlePlaceholder: String
    val studyTypeAndGlp: String
    val speciesLabel: String
    val defaultSpecies: String
    val durationDaysLabel: String
    val strainLabel: String
    val startDateLabel: String
    val doseDesignLabel: String
    val g2LowLabel: String
    val g3MidLabel: String
    val g4HighLabel: String
    val createStudyBtn: String
    val backToStudiesCd: String
    val studyDetailMetaFmt: String
    val doseCohortsTitle: String
    val cohortCountFmt: String
    val animalRosterTitle: String
    val enrollAnimalBtn: String
    val emptyAnimalsTitle: String
    val emptyAnimalsSub: String
    val enrollNowBtn: String
    val animalRowMetaFmt: String
    val studyLockedBanner: String
    val advanceToFmt: String
    val eSignOrLockBtn: String
    val enterInLifeBtn: String
    val changeStatusTitleFmt: String
    val glpChangeReasonLabel: String
    val defaultStatusReason: String
    val confirmChangeBtn: String
    val updateAnimalTitleFmt: String
    val cageIdLabel: String
    val changeReasonLabel: String
    val defaultAnimalUpdateReason: String
    val saveUpdateBtn: String
    val enrollAnimalTitleFmt: String
    val animalCodeLabel: String
    val baselineWeightLabel: String
    val sexLabel: String
    val assignCohortLabel: String
    val doseLevelLabel: String
    val cageNumberLabel: String
    val rfidTagLabel: String
    val confirmEnrollBtn: String

    // Animal Information Entry Form
    val quickAnimalEntryTitle: String
    val quickAnimalEntrySub: String
    val animalEntryNavBtn: String
    val animalEntryScreenTitle: String
    val animalEntryScreenSubtitle: String
    val entryNoStudiesTitle: String
    val entryNoStudiesSub: String
    val entryLoadDemoBtn: String
    val entryTargetStudyLabel: String
    val entryIdentitySectionTitle: String
    val entrySuggestCodeBtn: String
    val entryDuplicateCodeHint: String
    val entrySpeciesLabel: String
    val entrySpeciesPresets: List<String>
    val entryStrainLabel: String
    val entryBirthDateLabel: String
    val entryPickDateCd: String
    val entryBirthDateInvalidHint: String
    val entryAgeWeeksFmt: String
    val entryAgePresetFmt: String
    val entryCohortHousingSectionTitle: String
    val entrySourceLabel: String
    val entrySourcePresets: List<String>
    val entrySourceRequiredHint: String
    val entryHealthStatusSectionTitle: String
    val entryHealthStatusLabel: String
    val entryIntakeStatusLabel: String
    val entrySelectedStudyBannerFmt: String
    val entryRealtimeSyncBadgeFmt: String
    val entrySyncingStatus: String
    val animalSourcePrefixFmt: String
    val animalHealthLabel: String
    val entrySaveDoneBtn: String
    val entrySaveContinueBtn: String
    val entryRecentAnimalsTitleFmt: String
    val entryEmptyAnimalsHint: String
    val entrySpeciesStrainDobFmt: String
    val entryDatePickerTitle: String

    // Animal List View (Firestore Registry)
    val quickAnimalListTitle: String
    val quickAnimalListSub: String
    val animalListNavBtn: String
    val animalListScreenTitle: String
    val animalListScreenSubtitle: String
    val animalListSearchHint: String
    val animalListLoadError: String
    val animalListEmptyTitle: String
    val animalListEmptySub: String
    val animalListNoMatchTitle: String
    val animalListNoMatchSub: String
    val animalListClearFilterBtn: String
    val animalListTotalCountLabel: String
    val animalListSpeciesCountLabel: String
    val animalListSexAll: String
    val animalListSpeciesAll: String
    val animalListStudyAll: String
    val animalListCardSpeciesFmt: String
    val animalListDetailTitleFmt: String
    val animalListOpenStudyBtn: String
    val animalListCloseBtn: String

    // 3D Vivarium & Cage Operations
    val quickVivariumTitle: String
    val quickVivariumSub: String
    val vivariumScreenTitle: String
    val vivariumEnvPill: String
    val vivariumRackAll: String
    val vivariumRackQuar: String
    val vivariumResetCameraCd: String
    val vivariumSummaryOccupiedFmt: String
    val vivariumSummaryQuarFmt: String
    val vivariumTapHint: String
    val vivariumEmptyCageBadge: String
    val vivariumOccupiedBadge: String
    val vivariumQuarantineBadge: String
    val vivariumActionIntake: String
    val vivariumActionQuarantine: String
    val vivariumActionFeed: String
    val vivariumActionDose: String
    val vivariumActionTemp: String
    val vivariumActionWeight: String
    val vivariumActionTransfer: String
    val vivariumIntakeNewMode: String
    val vivariumIntakeMoveMode: String
    val vivariumIntakeQuarantineToggle: String
    val vivariumNoExistingMoveHint: String
    val vivariumConfirmIntakeBtn: String
    val vivariumConfirmMoveBtn: String
    val vivariumQuarActionRelease: String
    val vivariumQuarActionHold: String
    val vivariumQuarFindingLabel: String
    val vivariumDefaultQuarFindingPass: String
    val vivariumDefaultQuarFindingHold: String
    val vivariumTargetCageLabel: String
    val vivariumFoodGivenLabel: String
    val vivariumWaterNotePreset: String
    val vivariumConfirmFeedBtn: String
    val vivariumTempInputLabel: String
    val vivariumTempNormalHint: String
    val vivariumTempAlertFmt: String
    val vivariumConfirmTempBtn: String
    val vivariumLatestTelemetryFmt: String
    val vivariumEmptyRackTitle: String

    // Animal Grouping Management
    val groupingEntryBtn: String
    val manageStudyGroupsBtn: String
    val groupingScreenTitle: String
    val groupingScreenSubtitle: String
    val backToPreviousCd: String
    val groupingNoStudiesTitle: String
    val groupingNoStudiesSub: String
    val groupingSummaryTitleFmt: String
    val groupingSexRatioFmt: String
    val groupingAllGroupsChip: String
    val groupingOtherBucket: String
    val cohortRoleControl: String
    val cohortRoleDosing: String
    val cohortSexBreakdownFmt: String
    val cohortMeanWeightFmt: String
    val cohortSharePctFmt: String
    val cohortNoAnimalsYet: String
    val addDoseGroupBtn: String
    val maxGroupsReachedHint: String
    val autoBalanceBtn: String
    val selectAllLabel: String
    val clearSelectionLabel: String
    val selectedCountFmt: String
    val batchAssignBtn: String
    val assignGroupBtn: String
    val currentGroupLabelFmt: String
    val groupingAnimalMetaFmt: String
    val addGroupDialogTitleFmt: String
    val groupTypeLabel: String
    val groupNameLabel: String
    val groupNameControlPlaceholder: String
    val groupNameDosingPlaceholder: String
    val groupDoseLabel: String
    val addGroupReasonLabel: String
    val defaultAddGroupReason: String
    val addGroupConfirmBtn: String
    val assignSingleDialogTitleFmt: String
    val assignBatchDialogTitleFmt: String
    val selectTargetGroupLabel: String
    val liveCountPreviewFmt: String
    val noCountChangeFmt: String
    val assignReasonLabel: String
    val defaultAssignReason: String
    val confirmAssignBtn: String
    val autoBalanceDialogTitle: String
    val autoBalanceDialogDescFmt: String
    val autoBalanceReasonLabel: String
    val defaultAutoBalanceReason: String
    val confirmAutoBalanceBtn: String
    val editGroupBtnCd: String
    val editGroupDialogTitleFmt: String
    val editGroupSyncNoticeFmt: String
    val editGroupReasonLabel: String
    val defaultEditGroupReason: String
    val saveGroupConfirmBtn: String
    val removeGroupBtnCd: String
    val removeGroupDialogTitleFmt: String
    val removeEmptyGroupDescFmt: String
    val removeNonEmptyGroupDescFmt: String
    val reassignTargetLabel: String
    val removeGroupReasonLabel: String
    val defaultRemoveGroupReason: String
    val removeGroupConfirmBtn: String
    val groupingSearchHint: String
    val groupingFilterAllSex: String
    val groupingFilterQuarantine: String
    val groupingNoMatchTitle: String
    val groupingNoMatchSub: String
    val groupingClearFilterBtn: String
    val eSignCohortPlanBtn: String
    val eSignCohortSummaryFmt: String

    // In-Life
    val inLifeHeader: String
    val inLifeSubheader: String
    val noStudyForInLife: String
    val noStudyForInLifeSub: String
    val goToStudiesBtn: String
    val noAnimalsInStudyFmt: String
    val noAnimalsInStudySub: String
    val goToStudyBtn: String
    val selectAnimalTitle: String
    val cageAndDoseFmt: String
    val animalWeightSummaryFmt: String
    val modeBodyWeight: String
    val modeClinicalObs: String
    val modeDosing: String
    val studyDayLabel: String
    val cageSideNotesLabel: String
    val measuredWeightLabel: String
    val foodRemainingLabel: String
    val weightDropAlertFmt: String
    val submitWeightBtn: String
    val studyLockedBtn: String
    val obsCategoryLabel: String
    val obsLexiconLabel: String
    val obsSeverityLabel: String
    val obsCategories: List<String>
    val obsLexicon: List<String>
    val normalLexiconItem: String
    val submitObsBtn: String
    val doseConcLabel: String
    val doseRouteLabel: String
    val defaultDoseRoute: String
    val testArticleLotLabel: String
    val targetDoseWeightFmt: String
    val calcDoseVolFmt: String
    val submitDosingBtn: String
    val recentInLifeTitle: String
    val emptyInLifeTitle: String
    val emptyInLifeSub: String
    val weightDetailFmt: String
    val dosingDetailFmt: String
    val notesPrefixFmt: String
    val signedLockedBadge: String

    // Labs & Pharmacy
    val labsHeader: String
    val labsSubheader: String
    val tabClinPath: String
    val tabPharmacy: String
    val clinPathBoardTitle: String
    val addSampleBtn: String
    val emptySamplesTitle: String
    val emptySamplesSubNoAnimals: String
    val emptySamplesSub: String
    val abnormalFlagPrefix: String
    val verifyAndSignBtn: String
    val registerSampleTitle: String
    val selectStudyAnimalLabel: String
    val sampleCodeLabel: String
    val labNotesLabel: String
    val submitSampleBtn: String
    val pharmacyBoardTitle: String
    val addArticleBtn: String
    val emptyArticlesTitle: String
    val emptyArticlesSub: String
    val addArticleNowBtn: String
    val purityFmt: String
    val expiryFmt: String
    val dispenseBtn: String
    val balanceLabel: String
    val registerArticleTitle: String
    val compoundCodeLabel: String
    val lotNumberLabel: String
    val articleNameLabel: String
    val initialQtyLabel: String
    val unitLabel: String
    val purityLabel: String
    val storageCondLabel: String
    val expiryDateLabel: String
    val notesLabel: String
    val saveArticleBtn: String
    val dispenseTitleFmt: String
    val dispenseStockFmt: String
    val dispenseQtyFmt: String
    val dispenseReasonLabel: String
    val defaultDispenseReason: String
    val confirmDispenseBtn: String

    // Audit & Settings
    val auditHeader: String
    val auditSubheader: String
    val editRoleCd: String
    val signOutBtn: String
    val pendingESignQueue: String
    val signShortBtn: String
    val fullAuditTrail: String
    val emptyAuditTitle: String
    val emptyAuditSub: String
    val auditReasonPrefix: String
    val auditMeaningPrefix: String
    val auditOperatorPrefix: String
    val editProfileTitle: String
    val displayNameLabel: String
    val roleTitleLabel: String
    val departmentLabel: String

    // E-Sign Dialog (21 CFR Part 11 Enhanced)
    val eSignDialogTitle: String
    val eSignTargetPrefix: String
    val eSignOperatorLabelFmt: String
    val eSignSummaryLabel: String
    val eSignMeaningPrompt: String
    val eSignMeanings: List<String>
    val eSignDefaultReason: String
    val eSignLockOn: String
    val eSignLockOff: String
    val eSignReasonLabel: String
    val eSignPinLabel: String
    val eSignPinHint: String
    val eSignPinError: String
    val eSignAttestLabel: String
    val eSignConfirmBtn: String
    val eSignUsernameLabel: String
    val eSignUsernameHintFmt: String
    val eSignPasswordLabel: String
    val eSignPasswordHint: String
    val eSignConfirmPasswordLabel: String
    val eSignSetupBannerTitle: String
    val eSignSetupBannerDesc: String
    val eSignErrEmptyUsername: String
    val eSignErrUsernameMismatch: String
    val eSignErrEmptyPassword: String
    val eSignErrPasswordTooShort: String
    val eSignErrConfirmMismatch: String
    val eSignErrWrongPassword: String
    val eSignErrEnrollFailed: String
    val eSignVerifyingBtn: String
    val eSignSignedAtLabel: String
    val eSignSignedByLabel: String
    val eSignPart11Badge: String
    val eSignTimestampPreviewFmt: String
    val eSignAttemptsWarningFmt: String
    val eSignAuthorStampFmt: String
    val eSignSubmitWeightSummaryFmt: String
    val eSignSubmitObsSummaryFmt: String
    val eSignSubmitDosingSummaryFmt: String
    val eSignSubmitClinPathSummaryFmt: String
    val eSignSubmitTempSummaryFmt: String
    val eSignSubmitQuarantineSummaryFmt: String
    val eSignSubmitDispenseSummaryFmt: String

    // ClinPath Entry/Edit & Export Report
    val editSampleBtn: String
    val editSampleTitleFmt: String
    val editSampleReasonLabel: String
    val defaultEditSampleReason: String
    val saveSampleChangesBtn: String
    val sampleAnimalSummaryFmt: String
    val refRangeHintFmt: String
    val liveFlagsPreviewFmt: String
    val liveFlagsNormalHint: String
    val enterBothPanelsToggle: String
    val exportReportBtn: String
    val exportDialogTitle: String
    val exportFormatLabel: String
    val exportAnimalFilterLabel: String
    val exportAllAnimals: String
    val exportDateRangeLabel: String
    val exportDateAll: String
    val exportDateToday: String
    val exportDate7d: String
    val exportDate30d: String
    val exportCustomRangeLabel: String
    val exportStartDateBtn: String
    val exportEndDateBtn: String
    val exportMatchedCountFmt: String
    val exportShareBtn: String
    val exportSaveLocalBtn: String
    val exportNoMatchesWarning: String
    val exportSuccessMsgFmt: String

    // Audit Diffs & Search
    val auditSearchHint: String
    val auditOperatorIdPrefix: String
    val auditBeforeLabel: String
    val auditAfterLabel: String

    // Summary Analytics View & Charts
    val quickSummaryAnalyticsTitle: String
    val quickSummaryAnalyticsSub: String
    val openSummaryAnalyticsBtn: String
    val summaryScreenTitle: String
    val summaryScreenSubtitle: String
    val summarySelectStudyLabel: String
    val summaryNoStudiesTitle: String
    val summaryNoStudiesSub: String
    val summaryKpiAnimalsFmt: String
    val summaryKpiGroupsFmt: String
    val summaryKpiSamplesFmt: String
    val summaryKpiAbnormalFmt: String
    val summaryCohortChartTitle: String
    val summaryCohortChartSub: String
    val summaryBiomarkerChartTitle: String
    val summaryBiomarkerChartSub: String
    val summaryNormalRangeFmt: String
    val summaryNoBiomarkerData: String
    val summaryGroupStatsTitle: String
    val summaryGroupRowFmt: String

    // Clinical Pathology Data Entry Screen
    val clinPathEntryScreenTitle: String
    val clinPathEntryScreenSubtitle: String
    val clinPathAnimalLinkSectionTitle: String
    val clinPathAnimalSearchHint: String
    val clinPathNoStudiesTitle: String
    val clinPathNoStudiesSub: String
    val clinPathNoAnimalsInStudyTitleFmt: String
    val clinPathNoAnimalsInStudySub: String
    val clinPathLinkedBannerFmt: String
    val clinPathLinkedFirestoreFmt: String
    val clinPathSampleMetaSectionTitle: String
    val clinPathMatrixLabel: String
    val clinPathMatrixPresets: List<String>
    val clinPathPanelLabel: String
    val clinPathSampleStatusLabel: String
    val clinPathDuplicateCodeHint: String
    val clinPathFillNormalBtn: String
    val clinPathClearValuesBtn: String
    val clinPathHemSectionTitle: String
    val clinPathChemSectionTitle: String
    val clinPathStatusNormal: String
    val clinPathStatusHigh: String
    val clinPathStatusLow: String
    val clinPathStatusOutOfBounds: String
    val clinPathStatusBlank: String
    val clinPathValidBoundsFmt: String
    val clinPathNeedAtLeastOneMetric: String
    val clinPathAnimalHistoryTitleFmt: String
    val clinPathAnimalHistoryEmpty: String
    val animalListLogClinPathBtn: String
    val quickClinPathEntryTitle: String
    val quickClinPathEntrySub: String
    val clinPathTrendCardTitle: String
    val clinPathTrendCardSub: String
    val clinPathTrendSelectAnimalLabel: String
    val clinPathTrendSelectMetricLabel: String
    val clinPathTrendEmpty: String
    val clinPathTrendSinglePointHint: String
    val clinPathTrendLatestFmt: String
    val clinPathTrendDeltaFmt: String
    val clinPathTrendPointsCountFmt: String
    val userManualTitle: String
    val userManualSub: String
    val openUserManualBtn: String
    val quickUserManualTitle: String
    val quickUserManualSub: String
    val manualSearchHint: String
    val manualExportHtmlBtn: String
    val manualExportSuccessFmt: String
    val manualNoMatchTitle: String
    val manualNoMatchSub: String
    val manualClearFilterBtn: String
    val manualModulesCountFmt: String
    val manualTipPrefix: String
    val studyOverviewTitle: String
    val studyOverviewLiveBadge: String
    val studyOverviewActiveSummaryFmt: String
    val studyOverviewCurrentPhaseLabel: String
    val studyOverviewAnimalCountLabel: String
    val studyOverviewAnimalSplitFmt: String
    val studyOverviewDayProgressLabel: String
    val studyOverviewDayRatioFmt: String
    val studyOverviewRecordsLabel: String
    val studyOverviewRecordsValueFmt: String
    val studyOverviewAlertsFmt: String
    val studyOverviewNoAlerts: String
    val studyOverviewCohortsFmt: String
    val studyOverviewOpenDetailBtn: String
    val studyOverviewManageGroupsBtn: String
    val studyOverviewLoading: String
    val studyOverviewErrorFmt: String
    val studyOverviewEmptyTitle: String
    val studyOverviewEmptySub: String
    val studyOverviewPhaseDistLabel: String
    // Cohort Clinical Pathology Trends (Weight & Food Consumption)
    val cohortTrendsTitle: String
    val cohortTrendsSub: String
    val cohortTrendsSelectCohortLabel: String
    val cohortTrendsViewMeanBtn: String
    val cohortTrendsViewIndividualBtn: String
    val cohortTrendsSubjectsLabel: String
    val cohortTrendsMeanWeightLabel: String
    val cohortTrendsMeanFoodLabel: String
    val cohortTrendsWeightChartTitle: String
    val cohortTrendsWeightChartSub: String
    val cohortTrendsFoodChartTitle: String
    val cohortTrendsFoodChartSub: String
    val cohortTrendsEmptyWeight: String
    val cohortTrendsEmptyFood: String
    val cohortTrendsTooltipWeightFmt: String
    val cohortTrendsTooltipFoodFmt: String
    val cohortTrendsInspectDayLabel: String
    val labsTabTrends: String
    // Feeding Capture & Clinical Record Editing (GLP Audit Trail)
    val modeFeeding: String
    val foodGivenLabel: String
    val foodConsumedPreviewFmt: String
    val submitFeedingBtn: String
    val eSignSubmitFeedingSummaryFmt: String
    val editClinicalRecordBtn: String
    val editClinicalRecordTitleFmt: String
    val editClinicalReasonLabel: String
    val defaultEditClinicalReason: String
    val saveClinicalChangesBtn: String
    val feedingDetailFmt: String
    // GLP Audit Trail Filters
    val auditClinicalFilterChip: String
    val auditAllActionsChip: String
    val auditTimestampPrefix: String
    // QR Code Scanner & Animal Record History
    val quickQrScannerTitle: String
    val quickQrScannerSub: String
    val qrScannerScreenTitle: String
    val qrScannerScreenSubtitle: String
    val qrScannerTorchOnCd: String
    val qrScannerTorchOffCd: String
    val qrScannerPickPhotoCd: String
    val qrScannerCameraPrompt: String
    val qrScannerCameraActiveHint: String
    val qrScannerPermTitle: String
    val qrScannerPermDesc: String
    val qrScannerGrantCameraBtn: String
    val qrScannerPickPhotoBtn: String
    val qrScannerManualTitle: String
    val qrScannerManualHint: String
    val qrScannerLookupBtn: String
    val qrScannerQuickPickLabel: String
    val qrScannerNoAnimalsHint: String
    val qrScannerPhotoNoQrMsg: String
    val qrScannerNotFoundTitle: String
    val qrScannerNotFoundFmt: String
    val qrScannerAmbiguousCageFmt: String
    val qrScannerScanAgainBtn: String
    val qrScannerMatchedByFmt: String
    val qrHistoryOverviewTitle: String
    val qrHistoryWeightDeltaFmt: String
    val qrHistoryTabAll: String
    val qrHistoryTabInLife: String
    val qrHistoryTabClinPath: String
    val qrHistoryTabAudit: String
    val qrHistoryEmptyInLife: String
    val qrHistoryEmptyClinPath: String
    val qrHistoryEmptyAudit: String
    val qrHistoryGoInLifeBtn: String
    val qrHistoryGoClinPathBtn: String
    val qrHistoryGoStudyBtn: String
    val qrCageTagLabel: String
    val animalDetailViewHistoryBtn: String
    // Daily Animal Vitals Entry Form
    val dailyVitalsFormTitle: String
    val dailyVitalsFormSub: String
    val dailyVitalsTempOptionalLabel: String
    val dailyVitalsTempNormalHint: String
    val dailyVitalsTempAlertFmt: String
    val dailyVitalsFoodOverflowErr: String
    val dailyVitalsInvalidTempErr: String
    val dailyVitalsWeightDeltaPillFmt: String
    val submitVitalsBtn: String
    val weightAndFoodDetailFmt: String
    val eSignSubmitVitalsSummaryFmt: String
    val dailyVitalsLinkedAnimalFmt: String
    val dailyVitalsObsCategoryLabel: String
    val dailyVitalsObsSymptomLabel: String
    val dailyVitalsObsSymptomHint: String
    val dailyVitalsObsPresetCd: String
    val dailyVitalsSymptomDetailFmt: String
    val dailyVitalsSummarySymptomFmt: String
    fun severityShort(s: ObsSeverity): String = if (isEnglish) when (s) {
        ObsSeverity.NONE -> "None"
        ObsSeverity.MILD -> "Mild"
        ObsSeverity.MODERATE -> "Mod"
        ObsSeverity.SEVERE -> "Sev"
    } else when (s) {
        ObsSeverity.NONE -> "无异常"
        ObsSeverity.MILD -> "轻度"
        ObsSeverity.MODERATE -> "中度"
        ObsSeverity.SEVERE -> "重度"
    }
    // Inline ML Kit QR / Barcode Data Entry Auto-Fill
    val scanSubjectBtn: String
    val scanSubjectDialogTitle: String
    val scanSubjectDialogSub: String
    val scanAutoFilledBannerFmt: String
    val scanAutoFillClearCd: String
    val subjectIdAutoFillLabel: String
    val subjectIdAutoFillHint: String
    val scanDialogCameraHint: String
    val scanDialogManualHint: String
    val scanDialogQuickTagLabel: String
    val scanDialogNoBarcodeInPhoto: String
    val scanDialogCloseBtn: String

    // Adaptive Display Spec & UI Scaling
    val displaySpecTitle: String
    val uiScaleLabel: String
    val displayResetBtn: String
    val displaySpecOpenBtn: String
    val orientationLabel: String
    val orientationAuto: String
    val orientationPortrait: String
    val orientationLandscape: String

    // Commercial Self-Service Registration & Multi-Tenant Account Auth
    val authTabSignIn: String
    val authTabRegister: String
    val authQuickAccessSubtitle: String
    val authDemoOrLocalHint: String
    val authSavedAccountsLabel: String
    val authRegisterTitle: String
    val authRegisterSubtitle: String
    val authEmailLabel: String
    val authJobTitleLabel: String
    val authDeptLabel: String
    val authOrgSetupTitle: String
    val authOrgCreateOption: String
    val authOrgJoinOption: String
    val authOrgNameLabel: String
    val authOrgCodeLabel: String
    val authOrgPlanLabel: String
    val authInviteCodeLabel: String
    val authRegisterSubmitBtn: String
    val authRegisterErrFields: String
    val authRegisterErrPasswordShort: String
    val authRegisterErrInviteBlank: String
    val authRegisterErrDuplicateUser: String
    val authLocalAccountBannerFmt: String

    // Commercial Organization & Built-In Role Console
    val orgConsoleTitle: String
    val orgConsoleSub: String
    val navOrgShort: String
    val quickOrgTitle: String
    val quickOrgSub: String
    val orgNoOrgTitle: String
    val orgNoOrgSub: String
    val orgCreateNewBtn: String
    val orgJoinByInviteBtn: String
    val orgSwitchLabel: String
    val orgActiveBadge: String
    val orgInviteCodePrefix: String
    val orgCopyInviteCd: String
    val orgInviteCopiedMsgFmt: String
    val orgRotateInviteBtn: String
    val orgRotateInviteDialogTitle: String
    val orgRotateDefaultRoleLabel: String
    val orgSeatsCountFmt: String
    val orgMembersTitle: String
    val orgAddMemberBtn: String
    val orgAddMemberTitle: String
    val orgMemberEmailOrUidLabel: String
    val orgMemberNameLabel: String
    val orgMemberRoleLabel: String
    val orgEditMemberTitleFmt: String
    val orgMemberStatusLabelText: String
    val orgRemoveMemberBtn: String
    val orgRemoveMemberConfirmFmt: String
    val orgOwnerReadOnlyNotice: String
    val orgBuiltinRolesTitle: String
    val orgBuiltinRolesSub: String
    val orgCurrentRoleBadgeFmt: String
    val orgNoOrgPromptTitle: String
    val orgNoOrgPromptSub: String
    val orgOpenConsoleBtn: String

    fun viewportPresetLabel(preset: ViewportPreset): String = if (isEnglish) when (preset) {
        ViewportPreset.AUTO -> "Auto Fit"
        ViewportPreset.PHONE_COMPACT -> "Phone (360dp)"
        ViewportPreset.PHONE_LARGE -> "Phone Pro (430dp)"
        ViewportPreset.IPAD_PORTRAIT -> "iPad Portrait (768dp)"
        ViewportPreset.IPAD_PRO_LANDSCAPE -> "iPad Pro (1194dp)"
        ViewportPreset.DESKTOP_WIDE -> "Widescreen (1366dp)"
    } else when (preset) {
        ViewportPreset.AUTO -> "自适应全屏"
        ViewportPreset.PHONE_COMPACT -> "手机标准 (360dp)"
        ViewportPreset.PHONE_LARGE -> "大屏手机 (430dp)"
        ViewportPreset.IPAD_PORTRAIT -> "iPad 竖屏 (768dp)"
        ViewportPreset.IPAD_PRO_LANDSCAPE -> "iPad 横屏 (1194dp)"
        ViewportPreset.DESKTOP_WIDE -> "宽屏桌面 (1366dp)"
    }

    fun layoutTierLabel(tier: WindowWidthTier): String = if (isEnglish) when (tier) {
        WindowWidthTier.COMPACT -> "Compact Mobile"
        WindowWidthTier.MEDIUM -> "Large / Small Tablet"
        WindowWidthTier.EXPANDED -> "iPad Split-View"
        WindowWidthTier.WIDE_TABLET -> "iPad Pro / Desktop"
    } else when (tier) {
        WindowWidthTier.COMPACT -> "紧凑手机视图"
        WindowWidthTier.MEDIUM -> "折叠屏 / 小平板"
        WindowWidthTier.EXPANDED -> "iPad 双栏分屏"
        WindowWidthTier.WIDE_TABLET -> "iPad Pro / 桌面宽屏"
    }

    fun orgRoleLabel(role: OrgRole): String = if (isEnglish) role.labelEn else role.labelZh

    fun orgPlanLabel(tier: OrgPlanTier): String = if (isEnglish) tier.labelEn else tier.labelZh

    fun orgMemberStatusLabel(status: OrgMemberStatus): String = if (isEnglish) status.labelEn else status.labelZh

    fun orgPermissionLabel(perm: OrgPermission): String = if (isEnglish) when (perm) {
        OrgPermission.MANAGE_ORG -> "Manage Organization"
        OrgPermission.MANAGE_MEMBERS -> "Manage Members & Roles"
        OrgPermission.MANAGE_STUDIES -> "Create / Lock Studies"
        OrgPermission.WRITE_CLINICAL_DATA -> "Write Clinical Data"
        OrgPermission.ESIGN_APPROVE -> "21 CFR Part 11 E-Sign"
        OrgPermission.VIEW_AUDIT -> "View GLP Audit Trail"
        OrgPermission.EXPORT_REPORTS -> "Export Reports"
    } else when (perm) {
        OrgPermission.MANAGE_ORG -> "组织设置与套餐管理"
        OrgPermission.MANAGE_MEMBERS -> "成员与角色权限分配"
        OrgPermission.MANAGE_STUDIES -> "实验专题建库与锁库"
        OrgPermission.WRITE_CLINICAL_DATA -> "在体/临检数据采集录入"
        OrgPermission.ESIGN_APPROVE -> "21 CFR Part 11 电子签核"
        OrgPermission.VIEW_AUDIT -> "查看不可篡改审计追踪"
        OrgPermission.EXPORT_REPORTS -> "导出 GLP 合规报表"
    }

    fun studyType(t: StudyType): String = if (isEnglish) when (t) {
        StudyType.TOX -> "Toxicology (TOX)"
        StudyType.PK -> "Pharmacokinetics (PK)"
        StudyType.SAFETY_PHARM -> "Safety Pharm"
        StudyType.REPRO -> "Reproductive Tox"
    } else t.labelZh

    fun glpStatus(g: GlpStatus): String = if (isEnglish) when (g) {
        GlpStatus.GLP -> "GLP Compliant"
        GlpStatus.NON_GLP -> "Non-GLP"
    } else g.labelZh

    fun studyStatus(s: StudyStatus): String = if (isEnglish) when (s) {
        StudyStatus.PROTOCOL -> "Protocol"
        StudyStatus.IN_LIFE -> "In-Life"
        StudyStatus.REPORTING -> "Reporting"
        StudyStatus.LOCKED -> "Locked"
    } else s.labelZh

    fun animalSex(s: AnimalSex): String = if (isEnglish) when (s) {
        AnimalSex.M -> "Male (♂)"
        AnimalSex.F -> "Female (♀)"
    } else s.labelZh

    fun animalStatus(s: AnimalStatus): String = if (isEnglish) when (s) {
        AnimalStatus.QUARANTINE -> "Quarantine"
        AnimalStatus.ACTIVE -> "Active"
        AnimalStatus.RECOVERY -> "Recovery"
        AnimalStatus.MORIBUND -> "Moribund"
        AnimalStatus.SACRIFICED -> "Terminal Sac"
        AnimalStatus.FOUND_DEAD -> "Found Dead"
    } else s.labelZh

    fun animalHealthStatus(h: AnimalHealthStatus): String = if (isEnglish) when (h) {
        AnimalHealthStatus.HEALTHY -> "Healthy"
        AnimalHealthStatus.OBSERVATION -> "Quarantine Obs"
        AnimalHealthStatus.MILD_SYMPTOM -> "Mild Signs"
        AnimalHealthStatus.RECOVERING -> "Recovering"
        AnimalHealthStatus.CRITICAL -> "Critical Alert"
    } else h.labelZh

    fun inLifeType(t: InLifeRecordType): String = if (isEnglish) when (t) {
        InLifeRecordType.BODY_WEIGHT -> "Body Weight & Food"
        InLifeRecordType.CLINICAL_OBS -> "Clinical Obs"
        InLifeRecordType.DOSING -> "Dosing Check"
        InLifeRecordType.FEEDING -> "Feeding & Water"
        InLifeRecordType.TEMPERATURE -> "Body Temp"
        InLifeRecordType.QUARANTINE -> "Quarantine Check"
    } else t.labelZh

    fun severity(s: ObsSeverity): String = if (isEnglish) when (s) {
        ObsSeverity.NONE -> "Normal"
        ObsSeverity.MILD -> "Mild (G1)"
        ObsSeverity.MODERATE -> "Moderate (G2)"
        ObsSeverity.SEVERE -> "Severe (G3)"
    } else s.labelZh

    fun clinPathPanel(p: ClinPathPanel): String = if (isEnglish) when (p) {
        ClinPathPanel.HEMATOLOGY -> "Hematology (HEM)"
        ClinPathPanel.BIOCHEMISTRY -> "Biochemistry (CHEM)"
        ClinPathPanel.COAGULATION -> "Coagulation"
        ClinPathPanel.URINALYSIS -> "Urinalysis"
    } else p.labelZh

    fun clinPathStatus(s: ClinPathStatus): String = if (isEnglish) when (s) {
        ClinPathStatus.COLLECTED -> "Collected"
        ClinPathStatus.IN_ANALYSIS -> "In Analysis"
        ClinPathStatus.VERIFIED -> "Verified"
    } else s.labelZh

    fun coaStatus(s: CoaStatus): String = if (isEnglish) when (s) {
        CoaStatus.APPROVED -> "COA Approved"
        CoaStatus.QUARANTINE -> "Quarantine"
        CoaStatus.EXPIRED -> "Expired"
    } else s.labelZh

    fun auditCategory(c: AuditCategory): String = if (isEnglish) when (c) {
        AuditCategory.STUDY -> "Study"
        AuditCategory.ANIMAL -> "Animal"
        AuditCategory.IN_LIFE -> "In-Life"
        AuditCategory.CLINPATH -> "ClinPath"
        AuditCategory.TEST_ARTICLE -> "Test Article"
        AuditCategory.E_SIGN -> "E-Sign"
        AuditCategory.ORGANIZATION -> "Organization"
    } else c.labelZh

    fun auditAction(a: AuditAction): String = if (isEnglish) when (a) {
        AuditAction.CREATE -> "Create"
        AuditAction.UPDATE -> "Update"
        AuditAction.STATUS_CHANGE -> "Status"
        AuditAction.DISPENSE -> "Dispense"
        AuditAction.E_SIGN -> "E-Sign"
        AuditAction.DELETE -> "Delete"
    } else a.labelZh
}

object ZhStrings : AppStrings {
    override val isEnglish = false
    override val cancel = "取消"
    override val confirm = "确认"
    override val save = "保存"
    override val all = "全部"
    override val signedBadge = "已签核"
    override val eSignAction = "电子签名"
    override val themeLabel = "界面主题"
    override val themeSystem = "跟随系统"
    override val themeLight = "浅色"
    override val themeDark = "深色"
    override val languageLabel = "界面语言"
    override val appearanceSettingsTitle = "外观主题与语言设置"
    override val heroImageCd = "非临床 GLP 实验室主视觉图"
    override val appTagline = "药物非临床安全性评价与在体实验移动工作站"
    override val demoLoginTitle = "Demo 快速体验登录"
    override val demoDefaultBadge = "默认 demo / demo"
    override val demoLoginDesc = "已预置标准 28 天大鼠毒理示范专题，无需联网授权即可体验完整实验工作流。"
    override val usernameLabel = "体验账号"
    override val passwordLabel = "体验密码"
    override val showPassword = "显示密码"
    override val hidePassword = "隐藏密码"
    override val demoSignInBtn = "Demo 登录进入工作台"
    override val demoInvalidCreds = "Demo 账号或密码不正确（默认账号：demo，密码：demo）"
    override val orCloudDivider = "  或使用正式云端账号  "
    override val googleSignInBtn = "使用 Google 账号安全登录（云端同步）"
    override val checkingGoogleSession = "正在检查 Google 会话..."
    override val openingGoogleAuth = "正在打开 Google 授权..."
    override val authSecurityFooter = "云端模式数据按登录账户隔离保存；Demo 模式仅在本机沙盒运行。"
    override val tabWorkbench = "总览"
    override val tabStudies = "专题"
    override val tabInLife = "采集"
    override val tabLabs = "临检药房"
    override val tabAudit = "合规审计"
    override val demoBannerText = "Demo 本地体验模式（账号 demo · 仅本机暂存）"
    override val switchToGoogle = "切换 Google 登录"
    override val workbenchBadge = "GLP WORKBENCH · PRECLINICAL LIMS"
    override val defaultResearcher = "GLP 研究员"
    override val defaultRole = "专题负责人"
    override val defaultDept = "非临床安全评价中心"
    override val demoSeedTitle = "快速体验标准 GLP 毒理示范专题"
    override val demoSeedDesc = "一键生成 28 天 SD 大鼠重复给药毒性专题 (GLP-TOX-2026-001)、4 剂量组 8 只动物、多日体重曲线、临床观察、血常规/生化样本及供试品批号。"
    override val loadDemoStudyBtn = "导入示范 GLP 专题"
    override val createManuallyBtn = "手动新建"
    override val kpiActiveStudies = "在研专题"
    override val kpiTotalStudiesFmt = "共 %d 个专题项目"
    override val kpiActiveAnimals = "受试动物在组"
    override val kpiTotalAnimalsFmt = "共 %d 只入组动物"
    override val kpiPendingESign = "待电子签名"
    override val kpiPendingESignSub = "待 QA / SD 复核锁库"
    override val kpiAlerts = "毒理异常告警"
    override val kpiAlertsSub = "体重骤降 / 症状 / 临检异常"
    override val quickOpsTitle = "笼旁与实验室快捷作业"
    override val quickWeightTitle = "体重称量"
    override val quickWeightSub = "笼旁采集"
    override val quickObsTitle = "临床观察"
    override val quickObsSub = "标准词库"
    override val quickClinPathTitle = "临检样本"
    override val quickClinPathSub = "血常规/生化"
    override val quickGroupingTitle = "动物分组"
    override val quickGroupingSub = "对照组/给药组"
    override val recentStudiesTitle = "近期活跃专题"
    override val studyCardMetaFmt = "%s · %s · %d 只动物"
    override val openStudyDetailCd = "打开专题详情"
    override val emptyStudiesTitle = "尚无进行中的非临床专题"
    override val emptyStudiesSub = "点击上方「导入示范 GLP 专题」或前往专题页面新建 TOX / PK 实验。"
    override val newOrViewStudies = "新建或查看专题"
    override val recentAuditTitle = "最新 GLP 审计留痕"
    override val auditCenterLink = "审计中心"
    override val weightChartTitle = "各剂量组平均体重增长趋势 (g)"
    override val weightChartSub = "组间均值纵向对比曲线"
    override val weightChartEmpty = "暂无体重采集数据，前往「采集」录入后自动绘制"
    override val studiesHeader = "非临床专题管理 (Studies)"
    override val studiesSubheader = "管理 TOX / PK / 安全药理方案设计、剂量分组及动物入组"
    override val searchStudiesHint = "搜索专题编号、试验名称或动物种属..."
    override val createStudyFab = "新建专题"
    override val loadStudiesError = "无法加载专题列表"
    override val noMatchingStudies = "未找到匹配的实验专题"
    override val noMatchingStudiesSub = "点击右下角「新建专题」创建毒理、药代或安全药理研究项目。"
    override val daysUnit = "天"
    override val studyChipsAnimalsCohortsFmt = "%d 只动物 · %d 组"
    override val studySdStartFmt = "SD: %s  ·  开始日期: %s"
    override val createStudyTitle = "新建非临床实验专题"
    override val studyCodeLabel = "专题编号 (Study Code) *"
    override val studyTitleLabel = "专题名称 *"
    override val studyTitlePlaceholder = "如：某单抗食蟹猴4周重复给药毒理试验"
    override val studyTypeAndGlp = "专题类型与合规等级："
    override val speciesLabel = "实验动物种属"
    override val defaultSpecies = "SD大鼠"
    override val durationDaysLabel = "给药天数"
    override val strainLabel = "品系 / 等级"
    override val startDateLabel = "计划起始日期"
    override val doseDesignLabel = "剂量组设计 (mg/kg，G1默认溶媒对照 0)："
    override val g2LowLabel = "G2 低"
    override val g3MidLabel = "G3 中"
    override val g4HighLabel = "G4 高"
    override val createStudyBtn = "创建专题"
    override val backToStudiesCd = "返回专题列表"
    override val studyDetailMetaFmt = "专题负责人 (SD): %s  |  周期: %d 天  |  起始: %s"
    override val doseCohortsTitle = "试验分组设计 (Dose Cohorts)"
    override val cohortCountFmt = "%d 只"
    override val animalRosterTitle = "受试动物名录"
    override val enrollAnimalBtn = "动物入组"
    override val emptyAnimalsTitle = "该专题暂无入组动物"
    override val emptyAnimalsSub = "点击右上角「动物入组」添加动物编号、耳标/RFID 与基线体重。"
    override val enrollNowBtn = "立即入组动物"
    override val animalRowMetaFmt = "笼位: %s | RFID: %s | 剂量: %s mg/kg"
    override val studyLockedBanner = "该专题已通过 21 CFR Part 11 电子签名锁定归档，主数据不可变更。"
    override val advanceToFmt = "推进至「%s」"
    override val eSignOrLockBtn = "电子签名 / 锁定归档"
    override val enterInLifeBtn = "进入在体采集"
    override val changeStatusTitleFmt = "变更专题状态至「%s」"
    override val glpChangeReasonLabel = "GLP 变更原因 *"
    override val defaultStatusReason = "阶段实验任务已完成，符合转阶段条件"
    override val confirmChangeBtn = "确认变更"
    override val updateAnimalTitleFmt = "更新动物 %s 状态与笼位"
    override val cageIdLabel = "笼位编号"
    override val changeReasonLabel = "变更原因 *"
    override val defaultAnimalUpdateReason = "常规动物转组/笼位调整"
    override val saveUpdateBtn = "保存更新"
    override val enrollAnimalTitleFmt = "受试动物随机入组 (%s)"
    override val animalCodeLabel = "动物编号 *"
    override val baselineWeightLabel = "基线体重(g) *"
    override val sexLabel = "性别："
    override val assignCohortLabel = "分配剂量组："
    override val doseLevelLabel = "剂量 (mg/kg)"
    override val cageNumberLabel = "笼位号 *"
    override val rfidTagLabel = "RFID 电子芯片 / 耳标号"
    override val confirmEnrollBtn = "确认入组"
    override val groupingEntryBtn = "动物分组管理"
    override val manageStudyGroupsBtn = "分组与调组"
    override val groupingScreenTitle = "实验动物分组管理"
    override val groupingScreenSubtitle = "分配对照组/给药组 · 实时统计各组动物数量与体重分布"
    override val backToPreviousCd = "返回上一页"
    override val groupingNoStudiesTitle = "暂无可供分组的实验专题"
    override val groupingNoStudiesSub = "请先前往专题管理新建非临床专题，或导入示范 GLP 专题。"
    override val groupingSummaryTitleFmt = "在组动物 %d 只 · 共 %d 个实验组"
    override val groupingSexRatioFmt = "♂ %d 只 / ♀ %d 只"
    override val groupingAllGroupsChip = "全部组别"
    override val groupingOtherBucket = "未归类组别"
    override val cohortRoleControl = "对照组"
    override val cohortRoleDosing = "给药组"
    override val cohortSexBreakdownFmt = "♂%d / ♀%d"
    override val cohortMeanWeightFmt = "均重 %.1fg"
    override val cohortSharePctFmt = "占比 %d%%"
    override val cohortNoAnimalsYet = "暂无动物"
    override val addDoseGroupBtn = "新增实验组"
    override val maxGroupsReachedHint = "已达 8 组上限"
    override val autoBalanceBtn = "一键均衡分组"
    override val selectAllLabel = "全选当前"
    override val clearSelectionLabel = "取消选择"
    override val selectedCountFmt = "已选 %d 只动物"
    override val batchAssignBtn = "批量分配分组"
    override val assignGroupBtn = "分配分组"
    override val currentGroupLabelFmt = "当前：%s"
    override val groupingAnimalMetaFmt = "笼位 %s · %.1fg · %s mg/kg"
    override val addGroupDialogTitleFmt = "新增实验组 (%s)"
    override val groupTypeLabel = "实验组类型："
    override val groupNameLabel = "组别名称 *"
    override val groupNameControlPlaceholder = "如：阳性对照组 / 空白对照组"
    override val groupNameDosingPlaceholder = "如：极高剂量组 / 卫星恢复组"
    override val groupDoseLabel = "给药剂量 (mg/kg)"
    override val addGroupReasonLabel = "新增依据 (GLP Reason) *"
    override val defaultAddGroupReason = "根据试验方案新增实验分组"
    override val addGroupConfirmBtn = "确认新增"
    override val assignSingleDialogTitleFmt = "分配动物 %s 实验组"
    override val assignBatchDialogTitleFmt = "批量分配 %d 只动物至实验组"
    override val selectTargetGroupLabel = "选择目标实验组（实时数量预览）："
    override val liveCountPreviewFmt = "当前 %d 只 → 分配后 %d 只"
    override val noCountChangeFmt = "当前 %d 只 (无人数变化)"
    override val assignReasonLabel = "分组/调组原因 (GLP Audit) *"
    override val defaultAssignReason = "实验动物分组 / 组别调整"
    override val confirmAssignBtn = "确认分配"
    override val autoBalanceDialogTitle = "按性别与体重分层均衡分组"
    override val autoBalanceDialogDescFmt = "系统将把专题 %s 中的 %d 只动物按性别和体重蛇形分层分配至 %d 个实验组，实时平衡各组数量与体重均值。"
    override val autoBalanceReasonLabel = "均衡分组依据 (GLP Reason) *"
    override val defaultAutoBalanceReason = "入组前按体重与性别分层随机均衡分组"
    override val confirmAutoBalanceBtn = "确认均衡分组"
    override val editGroupBtnCd = "编辑实验组"
    override val editGroupDialogTitleFmt = "编辑实验组 %s (%s)"
    override val editGroupSyncNoticeFmt = "保存后将自动同步该组 %d 只已入组动物的组别标签与目标剂量。"
    override val editGroupReasonLabel = "修改依据 (GLP Reason) *"
    override val defaultEditGroupReason = "根据试验方案修订实验组名称或目标剂量"
    override val saveGroupConfirmBtn = "保存分组修改"
    override val removeGroupBtnCd = "移除实验组"
    override val removeGroupDialogTitleFmt = "移除实验组 %s"
    override val removeEmptyGroupDescFmt = "实验组「%s」当前无动物，确认从专题 %s 的分组方案中移除？"
    override val removeNonEmptyGroupDescFmt = "实验组「%s」当前包含 %d 只受试动物。移除前请选择接收这些动物的新组别，系统将在 Firestore 中原子同步调组："
    override val reassignTargetLabel = "选择接收动物的目标组别："
    override val removeGroupReasonLabel = "移除依据 (GLP Reason) *"
    override val defaultRemoveGroupReason = "方案优化调整：合并或取消多余实验分组"
    override val removeGroupConfirmBtn = "确认移除"
    override val groupingSearchHint = "搜索动物编号、笼号、RFID、物种或组别..."
    override val groupingFilterAllSex = "全部性别"
    override val groupingFilterQuarantine = "仅检疫期"
    override val groupingNoMatchTitle = "当前筛选条件下无受试动物"
    override val groupingNoMatchSub = "请尝试切换组别、性别或清除搜索关键词。"
    override val groupingClearFilterBtn = "重置筛选"
    override val eSignCohortPlanBtn = "签核分组方案"
    override val eSignCohortSummaryFmt = "%s · %d 个实验组 · %d 只动物已归类"
    override val inLifeHeader = "笼旁在体数据采集 (In-Life Capture)"
    override val inLifeSubheader = "支持笼旁移动端实时称重、临床症状观察与给药体积核对"
    override val noStudyForInLife = "尚无可供采集的专题"
    override val noStudyForInLifeSub = "请先创建专题并入组受试动物，即可在此进行体重、观察及给药采集。"
    override val goToStudiesBtn = "前往专题列表"
    override val noAnimalsInStudyFmt = "专题 %s 暂无入组动物"
    override val noAnimalsInStudySub = "请进入专题详情页面入组实验动物后再进行在体数据采集。"
    override val goToStudyBtn = "前往专题"
    override val selectAnimalTitle = "选择受试动物 (Cage-Side Selection)"
    override val cageAndDoseFmt = "笼号 %s · %s mg/kg"
    override val animalWeightSummaryFmt = "基线 %.1fg -> 当前 %.1fg (%+.1f%%)"
    override val modeBodyWeight = "体重摄食"
    override val modeClinicalObs = "临床观察"
    override val modeDosing = "给药核对"
    override val studyDayLabel = "实验天数 (Study Day)"
    override val cageSideNotesLabel = "笼旁备注 (Notes)"
    override val measuredWeightLabel = "实测体重 (g) *"
    override val foodRemainingLabel = "剩余饲料 (g)"
    override val weightDropAlertFmt = "⚠ 体重警戒：较基线下降 %.1f%%（超出 10%% GLP 复称警戒阈值）"
    override val submitWeightBtn = "提交体重并同步审计日志"
    override val studyLockedBtn = "专题已锁定"
    override val obsCategoryLabel = "解剖/系统分类："
    override val obsLexiconLabel = "标准症状词库 (Lexicon)："
    override val obsSeverityLabel = "严重程度分级："
    override val obsCategories = listOf("一般状态", "皮肤被毛", "呼吸系统", "神经行为", "眼/分泌物", "排泄物")
    override val obsLexicon = listOf("未见明显异常", "竖毛 (Piloerection)", "活动减少", "呼吸急促", "被毛粗乱", "稀便", "流涎")
    override val normalLexiconItem = "未见明显异常"
    override val submitObsBtn = "保存临床症状观察记录"
    override val doseConcLabel = "配制浓度 (mg/mL)"
    override val doseRouteLabel = "给药途径"
    override val defaultDoseRoute = "PO 经口灌胃"
    override val testArticleLotLabel = "供试品/溶媒批号"
    override val targetDoseWeightFmt = "目标剂量 %s mg/kg · 动物体重 %.1f g"
    override val calcDoseVolFmt = "应给药体积: %s mL"
    override val submitDosingBtn = "确认给药完成并留痕"
    override val recentInLifeTitle = "本专题近期在体采集流水"
    override val emptyInLifeTitle = "暂无在体采集记录"
    override val emptyInLifeSub = "上方选择动物与采集类型并提交后，数据将实时同步至此列表。"
    override val weightDetailFmt = "体重: %s g   |   剩余饲料: %s g"
    override val dosingDetailFmt = "%s mg/kg · 体积 %s mL · %s (%s)"
    override val notesPrefixFmt = "备注：%s"
    override val signedLockedBadge = "已签名锁定"
    override val labsHeader = "临床病理与供试品中心"
    override val labsSubheader = "临床病理检验复核 & 供试品批号库房台账追踪"
    override val tabClinPath = "临床病理"
    override val tabPharmacy = "供试品药房"
    override val clinPathBoardTitle = "临检样本与指标看板"
    override val addSampleBtn = "录入样本"
    override val emptySamplesTitle = "暂无临床病理样本记录"
    override val emptySamplesSubNoAnimals = "请先在专题中入组动物后，再登记血液学或血生化样本。"
    override val emptySamplesSub = "点击右上角「录入样本」记录血常规或血生化指标。"
    override val abnormalFlagPrefix = "异常偏离标识："
    override val verifyAndSignBtn = "复核并电子签名"
    override val registerSampleTitle = "登记临床病理检验样本"
    override val selectStudyAnimalLabel = "选择专题与动物："
    override val sampleCodeLabel = "样本号 *"
    override val labNotesLabel = "检测备注"
    override val submitSampleBtn = "提交入库"
    override val pharmacyBoardTitle = "供试品与对照品库存台账"
    override val addArticleBtn = "入库登记"
    override val emptyArticlesTitle = "供试品库房暂无台账"
    override val emptyArticlesSub = "点击右上角「入库登记」维护化合物编号、批号、纯度、储存条件及余量。"
    override val addArticleNowBtn = "立即入库"
    override val purityFmt = "纯度 %s%%"
    override val expiryFmt = "有效期 %s"
    override val dispenseBtn = "领用称量"
    override val balanceLabel = "当前账面余量："
    override val registerArticleTitle = "供试品 / 对照品入库登记"
    override val compoundCodeLabel = "化合物编号 *"
    override val lotNumberLabel = "批号 *"
    override val articleNameLabel = "供试品名称 *"
    override val initialQtyLabel = "入库量"
    override val unitLabel = "单位"
    override val purityLabel = "纯度%"
    override val storageCondLabel = "储存条件"
    override val expiryDateLabel = "有效期"
    override val notesLabel = "备注"
    override val saveArticleBtn = "入库保存"
    override val dispenseTitleFmt = "领用供试品 %s"
    override val dispenseStockFmt = "当前批号 %s 余量：%s %s"
    override val dispenseQtyFmt = "领用量 (%s) *"
    override val dispenseReasonLabel = "关联专题与用途 *"
    override val defaultDispenseReason = "供试品制剂配制领用"
    override val confirmDispenseBtn = "确认扣减台账"
    override val auditHeader = "GLP 合规审计与电子签名"
    override val auditSubheader = "21 CFR Part 11 不可篡改审计追踪 (Append-Only Audit Trail)"
    override val editRoleCd = "编辑角色信息"
    override val signOutBtn = "退出当前实验员会话"
    override val pendingESignQueue = "待签核专题队列"
    override val signShortBtn = "签核"
    override val fullAuditTrail = "完整审计追踪记录"
    override val emptyAuditTitle = "暂无审计追踪记录"
    override val emptyAuditSub = "所有新建专题、动物入组、体重采集、供试品领用及电子签名均会自动不可篡改地记录于此。"
    override val auditReasonPrefix = "原因："
    override val auditMeaningPrefix = "电子签名含义："
    override val auditOperatorPrefix = "操作人："
    override val editProfileTitle = "编辑 GLP 实验员角色档案"
    override val displayNameLabel = "姓名"
    override val roleTitleLabel = "GLP 职责角色"
    override val departmentLabel = "所属实验室/部门"
    override val eSignDialogTitle = "21 CFR Part 11 电子签名"
    override val eSignTargetPrefix = "签核对象："
    override val eSignMeaningPrompt = "签名含义 (Signature Meaning)："
    override val eSignMeanings = listOf("数据复核确认 (Data Review)", "专题批准签发 (Study Approval)", "QA 稽查核准 (QA Audit)")
    override val eSignDefaultReason = "经核对原始记录与仪器输出一致，符合 GLP 规范"
    override val eSignLockOn = "签核后立即锁定归档 (不可再改)"
    override val eSignLockOff = "仅签核复核 (暂不锁定归档)"
    override val eSignReasonLabel = "签名理由与合规声明 *"
    override val eSignConfirmBtn = "确认电子签名"
    override val quickAnimalEntryTitle = "动物录入"
    override val quickAnimalEntrySub = "档案建库"
    override val animalEntryNavBtn = "录入动物"
    override val animalEntryScreenTitle = "受试动物信息录入"
    override val animalEntryScreenSubtitle = "录入动物ID、物种、品系、性别与出生日期并同步至 Firestore"
    override val entryNoStudiesTitle = "尚无关联实验专题"
    override val entryNoStudiesSub = "根据 GLP 规范，受试动物需关联至具体专题。请先新建专题或一键导入示范 GLP 专题。"
    override val entryLoadDemoBtn = "导入示范 GLP 专题"
    override val entryTargetStudyLabel = "归属实验专题 *"
    override val entryIdentitySectionTitle = "受试动物基础档案"
    val _suggestCodeLabel = "自动编号"
    override val entrySuggestCodeBtn = _suggestCodeLabel
    override val entryDuplicateCodeHint = "当前专题中已存在相同动物编号，请更换编号"
    override val entrySpeciesLabel = "物种 (Species) *"
    override val entrySpeciesPresets = listOf("SD大鼠", "Wistar大鼠", "ICR小鼠", "C57BL/6小鼠", "比格犬", "食蟹猴", "新西兰兔")
    override val entryStrainLabel = "品系 (Strain) *"
    override val entryBirthDateLabel = "出生日期 (YYYY-MM-DD) *"
    override val entryPickDateCd = "选择出生日期"
    override val entryBirthDateInvalidHint = "请填写有效日期（格式 YYYY-MM-DD，且不晚于今天）"
    override val entryAgeWeeksFmt = "约 %d 周龄"
    override val entryAgePresetFmt = "%d周龄"
    override val entryCohortHousingSectionTitle = "研究项目分配、笼位与基线体重"
    override val entrySourceLabel = "动物来源 / 供应商 (Source) *"
    override val entrySourcePresets = listOf("维通利华 Charles River", "斯贝福 SPF Biotech", "集萃药康 GemPharmatech", "Jackson Lab", "本单位自繁")
    override val entrySourceRequiredHint = "请填写或选择实验动物来源供应商 (1-80字符)"
    override val entryHealthStatusSectionTitle = "入组健康评估与在组状态"
    override val entryHealthStatusLabel = "健康状态 (Health Status) *"
    override val entryIntakeStatusLabel = "入组初始状态 (Intake Status) *"
    override val entrySelectedStudyBannerFmt = "已分配研究项目：%s · %s（%s）"
    override val entryRealtimeSyncBadgeFmt = "Firestore 实时同步中 · 当前专题已同步 %d 只"
    override val entrySyncingStatus = "正在同步 Firestore..."
    override val animalSourcePrefixFmt = "来源：%s"
    override val animalHealthLabel = "健康状态"
    override val entrySaveDoneBtn = "保存并实时同步"
    override val entrySaveContinueBtn = "保存并登记下一只"
    override val entryRecentAnimalsTitleFmt = "实时同步动物档案列表 (%d 只)"
    override val entryEmptyAnimalsHint = "当前研究项目尚无已登记受试动物，完成上方登记表单即可实时同步至 Firestore。"
    override val entrySpeciesStrainDobFmt = "%s · %s · 出生 %s"
    override val entryDatePickerTitle = "选择动物出生日期"
    override val quickAnimalListTitle = "动物列表"
    override val quickAnimalListSub = "Firestore 档案库"
    override val animalListNavBtn = "动物列表"
    override val animalListScreenTitle = "受试动物列表"
    override val animalListScreenSubtitle = "实时同步 Firestore 全部已录入受试动物档案"
    override val animalListSearchHint = "搜索动物ID、物种、品系、专题或笼号..."
    override val animalListLoadError = "无法从 Firestore 加载受试动物"
    override val animalListEmptyTitle = "暂无已录入的受试动物"
    override val animalListEmptySub = "点击下方按钮录入动物ID、物种、品系、性别与出生日期并同步至 Firestore。"
    override val animalListNoMatchTitle = "未找到匹配的受试动物"
    override val animalListNoMatchSub = "请调整搜索关键词或清除性别、物种筛选条件。"
    override val animalListClearFilterBtn = "清除筛选"
    override val animalListTotalCountLabel = "动物总数"
    override val animalListSpeciesCountLabel = "涉及物种"
    override val animalListSexAll = "全部性别"
    override val animalListSpeciesAll = "全部物种"
    override val animalListStudyAll = "全部专题"
    override val animalListCardSpeciesFmt = "物种：%s · 品系：%s"
    override val animalListDetailTitleFmt = "受试动物档案 · %s"
    override val animalListOpenStudyBtn = "前往所属专题"
    override val animalListCloseBtn = "关闭"
    override val quickVivariumTitle = "3D 动物房"
    override val quickVivariumSub = "笼位可视化操作"
    override val vivariumScreenTitle = "SPF 3D 动物房"
    override val vivariumEnvPill = "22.4°C · 52%RH · +15Pa"
    override val vivariumRackAll = "全室全景"
    override val vivariumRackQuar = "检疫区"
    override val vivariumResetCameraCd = "重置 3D 视角"
    override val vivariumSummaryOccupiedFmt = "在养 %d/%d 笼"
    override val vivariumSummaryQuarFmt = "检疫 %d 只"
    override val vivariumTapHint = "点选任意 3D 笼位即可执行入库、检疫、喂食、给药、测温与称重"
    override val vivariumEmptyCageBadge = "空闲笼位"
    override val vivariumOccupiedBadge = "在养笼位"
    override val vivariumQuarantineBadge = "检疫隔离"
    override val vivariumActionIntake = "入库"
    override val vivariumActionQuarantine = "检疫"
    override val vivariumActionFeed = "喂食"
    override val vivariumActionDose = "给药"
    override val vivariumActionTemp = "体温"
    override val vivariumActionWeight = "重量"
    override val vivariumActionTransfer = "调笼"
    override val vivariumIntakeNewMode = "新动物入库"
    override val vivariumIntakeMoveMode = "调入已有动物"
    override val vivariumIntakeQuarantineToggle = "入库进入检疫隔离期 (QUARANTINE)"
    override val vivariumNoExistingMoveHint = "暂无可调入该笼位的其他动物，可直接登记新动物入库。"
    override val vivariumConfirmIntakeBtn = "确认入库至此笼位"
    override val vivariumConfirmMoveBtn = "确认调入此笼位"
    override val vivariumQuarActionRelease = "检疫合格放行 (转入组)"
    override val vivariumQuarActionHold = "转入 / 维持检疫隔离"
    override val vivariumQuarFindingLabel = "检疫核查结论 *"
    override val vivariumDefaultQuarFindingPass = "检疫观察体征正常，准予转入正式实验架位"
    override val vivariumDefaultQuarFindingHold = "动物处于隔离检疫期，持续监测体征"
    override val vivariumTargetCageLabel = "目标笼位编号"
    override val vivariumFoodGivenLabel = "本次投喂量 (g) *"
    override val vivariumWaterNotePreset = "补充高压灭菌鼠粮与无菌酸化饮水"
    override val vivariumConfirmFeedBtn = "确认喂食并记录"
    override val vivariumTempInputLabel = "实测体温 (°C) *"
    override val vivariumTempNormalHint = "大鼠/小鼠参考正常体温: 36.5 - 38.5 °C"
    override val vivariumTempAlertFmt = "⚠ 体温异常偏离正常参考范围 (%.1f °C)"
    override val vivariumConfirmTempBtn = "确认记录体温"
    override val vivariumLatestTelemetryFmt = "体重 %.1fg · 体温 %s · 剩料 %s"
    override val eSignOperatorLabelFmt = "签署人：%s (ID: %s)"
    override val eSignSummaryLabel = "关键操作摘要"
    override val eSignPinLabel = "电子签名确认码 / 密码 (至少4位) *"
    override val eSignPinHint = "Demo 默认安全码：1234（或输入任意 ≥4 位签名密码）"
    override val eSignPinError = "请输入至少 4 位电子签名确认码"
    override val eSignAttestLabel = "本人声明：此电子签名依据 21 CFR Part 11 与 GLP 规范产生，与本人手写签名具有同等法律效力。"
    override val eSignUsernameLabel = "操作员用户名 / 邮箱 *"
    override val eSignUsernameHintFmt = "当前操作员账号提示：%s"
    override val eSignPasswordLabel = "GLP 电子签名密码 *"
    override val eSignPasswordHint = "Demo 模式默认签名密码：demo（云端账户使用您设置的签名密码）"
    override val eSignConfirmPasswordLabel = "再次确认电子签名密码 (至少4位) *"
    override val eSignSetupBannerTitle = "首次启用 GLP 云端电子签名密码"
    override val eSignSetupBannerDesc = "请设置 ≥4 位专用电子签名密码，后续提交实验数据与 QA 签核将强制验证此凭据，并以加盐哈希存证至您的云端档案。"
    override val eSignErrEmptyUsername = "请输入操作员用户名或邮箱"
    override val eSignErrUsernameMismatch = "输入的用户名与当前登录操作员身份不匹配"
    override val eSignErrEmptyPassword = "请输入电子签名密码"
    override val eSignErrPasswordTooShort = "电子签名密码长度至少为 4 位"
    override val eSignErrConfirmMismatch = "两次输入的电子签名密码不一致"
    override val eSignErrWrongPassword = "电子签名密码验证失败，请核对后重试"
    override val eSignErrEnrollFailed = "无法保存电子签名凭据至 Firestore，请检查网络后重试"
    override val eSignVerifyingBtn = "正在验证签名..."
    override val eSignSignedAtLabel = "签名时间戳："
    override val eSignSignedByLabel = "签名账号："
    override val eSignPart11Badge = "21 CFR Part 11 合规电子签名"
    override val eSignTimestampPreviewFmt = "签署时间戳预览：%s"
    override val eSignAttemptsWarningFmt = "⚠ 凭据连续验证失败 %d 次，所有未授权尝试均受 GLP 合规拦截。"
    override val eSignAuthorStampFmt = "签名人：%s · 含义：%s · 时间：%s"
    override val eSignSubmitWeightSummaryFmt = "体重/摄食采数：Day %d · 体重 %.1fg · 剩料 %.1fg"
    override val eSignSubmitObsSummaryFmt = "临床观察记录：Day %d · [%s] %s (%s)"
    override val eSignSubmitDosingSummaryFmt = "实验给药执行：Day %d · %.1f mg/kg · %.2f mL (%s)"
    override val eSignSubmitClinPathSummaryFmt = "临检样本录入：%s · 动物 %s · Day %d (%s)"
    override val eSignSubmitTempSummaryFmt = "体温采集：Day %d · %.1f °C"
    override val eSignSubmitQuarantineSummaryFmt = "检疫核查：Day %d · %s · 笼位 %s"
    override val eSignSubmitDispenseSummaryFmt = "供试品领用：%s (%s) · %.2f %s"
    override val editSampleBtn = "编辑指标"
    override val editSampleTitleFmt = "修改临检样本 %s (%s)"
    override val editSampleReasonLabel = "数据修改原因 (GLP Audit) *"
    override val defaultEditSampleReason = "复测校准原始检测仪读数"
    override val saveSampleChangesBtn = "保存修改 (需电子确认)"
    override val sampleAnimalSummaryFmt = "%s · %s · %s · 组别 %s"
    override val refRangeHintFmt = "参考范围：%s - %s %s"
    override val liveFlagsPreviewFmt = "自动判读异常：%s"
    override val liveFlagsNormalHint = "当前指标均在实验动物历史参考范围内"
    override val enterBothPanelsToggle = "同时录入血常规 + 血生化全套指标"
    override val exportReportBtn = "导出报告"
    override val exportDialogTitle = "导出临床病理实验报告"
    override val exportFormatLabel = "报告格式："
    override val exportAnimalFilterLabel = "按动物 ID 筛选："
    override val exportAllAnimals = "全部动物"
    override val exportDateRangeLabel = "按时间范围筛选："
    override val exportDateAll = "全部时间"
    override val exportDateToday = "今日"
    override val exportDate7d = "近7天"
    override val exportDate30d = "近30天"
    override val exportCustomRangeLabel = "自定义起止日期"
    override val exportStartDateBtn = "开始日期"
    override val exportEndDateBtn = "结束日期"
    override val exportMatchedCountFmt = "共匹配 %d 条临检记录（其中异常标识 %d 条）"
    override val exportShareBtn = "生成并分享/打开"
    override val exportSaveLocalBtn = "另存为文件"
    override val exportNoMatchesWarning = "当前筛选条件下无匹配样本，请放宽动物或时间范围。"
    override val exportSuccessMsgFmt = "报告已导出：%s"
    override val auditSearchHint = "搜索操作员ID、姓名、对象或变更前后数据..."
    override val auditOperatorIdPrefix = "操作员ID："
    override val auditBeforeLabel = "变更前 (Before)"
    override val auditAfterLabel = "变更后 (After)"
    override val quickSummaryAnalyticsTitle = "实验汇总与趋势图"
    override val quickSummaryAnalyticsSub = "分组分布 · 病理趋势"
    override val openSummaryAnalyticsBtn = "汇总图表"
    override val summaryScreenTitle = "专题汇总与病理趋势分析"
    override val summaryScreenSubtitle = "各实验组受试动物分布 & 临床病理关键指标纵向趋势"
    override val summarySelectStudyLabel = "选择分析专题："
    override val summaryNoStudiesTitle = "暂无可用于汇总分析的专题"
    override val summaryNoStudiesSub = "请先导入示范 GLP 专题或录入动物与临检数据。"
    override val summaryKpiAnimalsFmt = "入组动物 %d 只"
    override val summaryKpiGroupsFmt = "%d 个实验组"
    override val summaryKpiSamplesFmt = "临检样本 %d 例"
    override val summaryKpiAbnormalFmt = "异常指标 %d 例"
    override val summaryCohortChartTitle = "各实验组受试动物分布 (含性别构成)"
    override val summaryCohortChartSub = "柱状图展示 G1–G4 等实验组雄性(♂)/雌性(♀)分布人数"
    override val summaryBiomarkerChartTitle = "关键临床病理指标组间趋势 (Mean by Study Day)"
    override val summaryBiomarkerChartSub = "绿色半透明阴影为大鼠参考正常范围，折线对比各剂量组变化趋势"
    override val summaryNormalRangeFmt = "正常参考区间：%s - %s %s"
    override val summaryNoBiomarkerData = "该专题暂无选定指标的检测数据"
    override val summaryGroupStatsTitle = "各实验组指标均值与异常率汇总表"
    override val summaryGroupRowFmt = "均值 %s %s · 样本 %d 例 · 异常 %d 例"
    override val vivariumEmptyRackTitle = "点击 3D 笼位开始作业"
    override val clinPathEntryScreenTitle = "临床病理检验数据录入"
    override val clinPathEntryScreenSubtitle = "录入血液学 (WBC/RBC/HGB/PLT) 与血生化 (ALT/AST/BUN/CREA) 并关联动物ID存至 Firestore"
    override val clinPathAnimalLinkSectionTitle = "关联专题与受试动物 ID"
    override val clinPathAnimalSearchHint = "搜索动物编号 (Animal ID)、笼位、RFID 或组别..."
    override val clinPathNoStudiesTitle = "尚无关联实验专题"
    override val clinPathNoStudiesSub = "临床病理检验样本必须关联有效专题与动物 ID。请先新建专题或导入示范 GLP 专题。"
    override val clinPathNoAnimalsInStudyTitleFmt = "专题 %s 暂无已入组动物"
    override val clinPathNoAnimalsInStudySub = "Firestore 安全规则校验要求每份临检样本必须关联已建档的受试动物 ID，请先录入受试动物。"
    override val clinPathLinkedBannerFmt = "已绑定受试动物：%s · %s · %s · 组别 %s · 笼位 %s"
    override val clinPathLinkedFirestoreFmt = "Firestore 关联键：studyId=%s | animalId=%s"
    override val clinPathSampleMetaSectionTitle = "样本属性与检测项目 (Panel)"
    override val clinPathMatrixLabel = "样本基质 (Specimen Matrix) *"
    override val clinPathMatrixPresets = listOf("Whole Blood / Serum", "Whole Blood EDTA", "Serum")
    override val clinPathPanelLabel = "检测主类别："
    override val clinPathSampleStatusLabel = "样本流转状态："
    override val clinPathDuplicateCodeHint = "已存在相同样本编号，请使用唯一样本编号"
    override val clinPathFillNormalBtn = "填充正常参考值"
    override val clinPathClearValuesBtn = "清空"
    override val clinPathHemSectionTitle = "血液学指标 (Hematology)"
    override val clinPathChemSectionTitle = "血液生化指标 (Blood Biochemistry)"
    override val clinPathStatusNormal = "正常"
    override val clinPathStatusHigh = "偏高 ↑"
    override val clinPathStatusLow = "偏低 ↓"
    override val clinPathStatusOutOfBounds = "超出校验范围"
    override val clinPathStatusBlank = "未填写"
    override val clinPathValidBoundsFmt = "允许录入范围: %s ~ %s %s"
    override val clinPathNeedAtLeastOneMetric = "请至少填写一项血液学或血生化检验数值 (> 0)"
    override val clinPathAnimalHistoryTitleFmt = "该动物已关联 Firestore 临检记录 (%d 条)"
    override val clinPathAnimalHistoryEmpty = "该受试动物暂无历史临检记录，提交上方表单后将即时绑定至其动物 ID。"
    override val animalListLogClinPathBtn = "录入临检"
    override val quickClinPathEntryTitle = "临检数据录入"
    override val quickClinPathEntrySub = "血常规/生化表单"
    override val clinPathTrendCardTitle = "选定动物血液学动态趋势"
    override val clinPathTrendCardSub = "折线图追踪受试动物血液学指标随实验天数的动态变化（绿色区间为参考正常值）"
    override val clinPathTrendSelectAnimalLabel = "选定动物："
    override val clinPathTrendSelectMetricLabel = "血液学指标："
    override val clinPathTrendEmpty = "该受试动物暂无选定血液学指标的时间序列样本"
    override val clinPathTrendSinglePointHint = "当前仅有 1 个采样时间点，继续录入不同实验天数的样本后将自动连成动态折线"
    override val clinPathTrendLatestFmt = "最新 %s %s"
    override val clinPathTrendDeltaFmt = "较首日 %s %s"
    override val clinPathTrendPointsCountFmt = "%d 个时间点"
    override val userManualTitle = "PreClin LIMS 操作手册"
    override val userManualSub = "全模块标准化作业流程 (SOP) 与 HTML 离线手册"
    override val openUserManualBtn = "查看系统操作手册 (SOP)"
    override val quickUserManualTitle = "操作手册"
    override val quickUserManualSub = "全功能 SOP · HTML"
    override val manualSearchHint = "搜索操作手册关键词（例如：WBC、电子签名、3D、分组）..."
    override val manualExportHtmlBtn = "导出 HTML 手册"
    override val manualExportSuccessFmt = "HTML 操作手册已生成：%s"
    override val manualNoMatchTitle = "未找到匹配的操作章节"
    override val manualNoMatchSub = "请尝试更换关键词或清除分类筛选条件。"
    override val manualClearFilterBtn = "显示全部章节"
    override val manualModulesCountFmt = "共 %d 个核心功能章节"
    override val manualTipPrefix = "合规提示："
    override val studyOverviewTitle = "活跃专题总览 (Study Overview)"
    override val studyOverviewLiveBadge = "Firestore 实时同步"
    override val studyOverviewActiveSummaryFmt = "进行中 %d 项 · 共 %d 只受试动物"
    override val studyOverviewCurrentPhaseLabel = "当前专题阶段"
    override val studyOverviewAnimalCountLabel = "受试动物数"
    override val studyOverviewAnimalSplitFmt = "在组 %d · 检疫 %d · ♂%d/♀%d"
    override val studyOverviewDayProgressLabel = "实验周期进度"
    override val studyOverviewDayRatioFmt = "Day %d / %d 天"
    override val studyOverviewRecordsLabel = "采集数据与预警"
    override val studyOverviewRecordsValueFmt = "%d 在体 · %d 临检"
    override val studyOverviewAlertsFmt = "%d 项异常"
    override val studyOverviewNoAlerts = "无异常预警"
    override val studyOverviewCohortsFmt = "%d 个实验组"
    override val studyOverviewOpenDetailBtn = "进入专题详情"
    override val studyOverviewManageGroupsBtn = "实验分组"
    override val studyOverviewLoading = "正在从 Firestore 同步活跃专题统计..."
    override val studyOverviewErrorFmt = "无法读取 Firestore 专题概览：%s"
    override val studyOverviewEmptyTitle = "暂无进行中的活跃专题"
    override val studyOverviewEmptySub = "当前所有专题均已归档或尚未创建，可新建专题或导入示范 GLP 专题。"
    override val studyOverviewPhaseDistLabel = "阶段分布"
    override val cohortTrendsTitle = "临床病理趋势看板 (Clinical Pathology Trends)"
    override val cohortTrendsSub = "按选定实验组可视化受试动物体重与摄食量纵向变化趋势"
    override val cohortTrendsSelectCohortLabel = "选择实验组 (Cohort)："
    override val cohortTrendsViewMeanBtn = "组均值 + 区间"
    override val cohortTrendsViewIndividualBtn = "个体轨迹对比"
    override val cohortTrendsSubjectsLabel = "组内动物"
    override val cohortTrendsMeanWeightLabel = "最新均重"
    override val cohortTrendsMeanFoodLabel = "日均摄食"
    override val cohortTrendsWeightChartTitle = "纵向体重变化趋势 (Body Weight · g)"
    override val cohortTrendsWeightChartSub = "阴影带表示组内最小-最大体重范围，折线表示实验天数均值轨迹"
    override val cohortTrendsFoodChartTitle = "纵向摄食量变化趋势 (Food Consumption · g/day)"
    override val cohortTrendsFoodChartSub = "基于投喂量减去剩余饲料计算每日净摄食量变化轨迹"
    override val cohortTrendsEmptyWeight = "该实验组暂无多日体重采集记录"
    override val cohortTrendsEmptyFood = "该实验组暂无摄食量（投喂-剩料）记录"
    override val cohortTrendsTooltipWeightFmt = "Day %d · 均值 %.1fg (范围 %.1f–%.1fg · %d只)"
    override val cohortTrendsTooltipFoodFmt = "Day %d · 均摄食 %.1fg/d (范围 %.1f–%.1fg · %d只)"
    override val cohortTrendsInspectDayLabel = "点击天数点位查看详情："
    override val labsTabTrends = "趋势看板"
    override val modeFeeding = "摄食/喂料"
    override val foodGivenLabel = "投喂量 (g)"
    override val foodConsumedPreviewFmt = "预计净摄食量：%.1f g"
    override val submitFeedingBtn = "提交摄食记录 (需电子签名)"
    override val eSignSubmitFeedingSummaryFmt = "摄食量采集：Day %d · 投喂 %.1fg · 剩余 %.1fg · 净摄食 %.1fg"
    override val editClinicalRecordBtn = "修订数据"
    override val editClinicalRecordTitleFmt = "GLP 临床数据修订 (%s · Day %d)"
    override val editClinicalReasonLabel = "GLP 数据变更原因 (必填) *"
    override val defaultEditClinicalReason = "天平/笼旁复核校准数值"
    override val saveClinicalChangesBtn = "保存修订并写入审计追踪"
    override val feedingDetailFmt = "投喂 %sg · 剩余 %sg · 净摄食 %sg"
    override val auditClinicalFilterChip = "临床变更 (体重/摄食/给药)"
    override val auditAllActionsChip = "全部动作"
    override val auditTimestampPrefix = "记录时间："
    override val quickQrScannerTitle = "动物二维码扫描检索"
    override val quickQrScannerSub = "相机扫笼牌 QR 码，秒查受试动物全周期实验记录"
    override val qrScannerScreenTitle = "动物二维码扫描"
    override val qrScannerScreenSubtitle = "相机识别笼牌 QR 码或手动输入编号检索完整档案"
    override val qrScannerTorchOnCd = "关闭补光灯"
    override val qrScannerTorchOffCd = "开启补光灯"
    override val qrScannerPickPhotoCd = "从相册选择二维码图片"
    override val qrScannerCameraPrompt = "将笼牌或耳标二维码置于取景框内"
    override val qrScannerCameraActiveHint = "实时 ML Kit 二维码识别已就绪"
    override val qrScannerPermTitle = "需要相机权限以实时扫描动物二维码"
    override val qrScannerPermDesc = "授权相机后可直接扫描动物笼牌 QR 码；您也可从相册选图或直接输入动物编号/RFID 检索记录。"
    override val qrScannerGrantCameraBtn = "授权相机扫描"
    override val qrScannerPickPhotoBtn = "相册选图识别"
    override val qrScannerManualTitle = "手动检索 / 快速点选动物"
    override val qrScannerManualHint = "输入动物编号（如 1001M）、RFID、笼号或 QR 文本"
    override val qrScannerLookupBtn = "立即检索"
    override val qrScannerQuickPickLabel = "队列动物快捷直达："
    override val qrScannerNoAnimalsHint = "当前尚无在研动物，请先登记动物或导入示范 GLP 专题。"
    override val qrScannerPhotoNoQrMsg = "所选图片中未检测到有效二维码"
    override val qrScannerNotFoundTitle = "未匹配到对应受试动物"
    override val qrScannerNotFoundFmt = "识别内容「%s」在当前队列中无匹配记录，请核对编号或重新扫描。"
    override val qrScannerAmbiguousCageFmt = "笼位 %s 存在多只合笼动物，请选择目标动物："
    override val qrScannerScanAgainBtn = "继续扫描下一只"
    override val qrScannerMatchedByFmt = "匹配方式：%s"
    override val qrHistoryOverviewTitle = "受试动物完整历史档案"
    override val qrHistoryWeightDeltaFmt = "基线 %.1fg → 最新 %.1fg (%+.1f%%)"
    override val qrHistoryTabAll = "全部 (%d)"
    override val qrHistoryTabInLife = "在体采集 (%d)"
    override val qrHistoryTabClinPath = "临检检验 (%d)"
    override val qrHistoryTabAudit = "审计追踪 (%d)"
    override val qrHistoryEmptyInLife = "该动物暂无体重、摄食或给药等在体采集记录"
    override val qrHistoryEmptyClinPath = "该动物暂无血常规或血生化临检样本记录"
    override val qrHistoryEmptyAudit = "该动物暂无关联的 GLP 审计追踪记录"
    override val qrHistoryGoInLifeBtn = "录入在体数据"
    override val qrHistoryGoClinPathBtn = "录入临检"
    override val qrHistoryGoStudyBtn = "查看专题"
    override val qrCageTagLabel = "笼牌 QR 标签 (可用于相机扫码检索)"
    override val animalDetailViewHistoryBtn = "查看完整历史"
    override val dailyVitalsFormTitle = "每日动物体征采集表 (Daily Vitals)"
    override val dailyVitalsFormSub = "记录每日体重、投喂/剩料净摄食量及体温并实时存证至 Firestore"
    override val dailyVitalsTempOptionalLabel = "体温 (°C，选填)"
    override val dailyVitalsTempNormalHint = "大鼠/小鼠参考正常体温：36.5 - 38.5 °C"
    override val dailyVitalsTempAlertFmt = "⚠ 实测体温 %.1f °C 偏离正常参考范围 (36.5–38.5 °C)"
    override val dailyVitalsFoodOverflowErr = "剩余饲料量不可大于投喂量"
    override val dailyVitalsInvalidTempErr = "体温需在 30.0–43.0 °C 范围内（或留空）"
    override val dailyVitalsWeightDeltaPillFmt = "较基线 %+.1f%%"
    override val submitVitalsBtn = "保存每日体征至 Firestore (需电子签名)"
    override val weightAndFoodDetailFmt = "体重 %sg · 投喂 %sg / 剩料 %sg (净摄食 %sg)"
    override val eSignSubmitVitalsSummaryFmt = "每日体征采数：Day %d · 体重 %.1fg · 净摄食 %.1fg%s"
    override val dailyVitalsLinkedAnimalFmt = "ID: %s"
    override val dailyVitalsObsCategoryLabel = "系统"
    override val dailyVitalsObsSymptomLabel = "临床症状观察"
    override val dailyVitalsObsSymptomHint = "正常或输入症状"
    override val dailyVitalsObsPresetCd = "选择标准症状词库"
    override val dailyVitalsSymptomDetailFmt = "症状：[%s] %s (%s)"
    override val dailyVitalsSummarySymptomFmt = " · 症状：%s (%s)"
    override val scanSubjectBtn = "扫码填充ID"
    override val scanSubjectDialogTitle = "扫码识别受试动物"
    override val scanSubjectDialogSub = "使用 ML Kit 识别笼牌二维码或 1D/2D 条码，自动填充当前表单的动物编号与研究项目"
    override val scanAutoFilledBannerFmt = "已扫码自动填充：%s · %s（%s 匹配）"
    override val scanAutoFillClearCd = "清除扫码标识"
    override val subjectIdAutoFillLabel = "受试动物 ID (Subject ID · 支持扫码自动填充)"
    override val subjectIdAutoFillHint = "扫码自动填充，或输入动物编号/RFID/笼号"
    override val scanDialogCameraHint = "ML Kit 实时支持 QR 二维码与 Code128/EAN 条码识别"
    override val scanDialogManualHint = "输入条码、动物编号 (1001M)、RFID 或笼号"
    override val scanDialogQuickTagLabel = "快速点选队列标签验证："
    override val scanDialogNoBarcodeInPhoto = "所选图片中未检测到二维码或条形码"
    override val scanDialogCloseBtn = "关闭"
    override val displaySpecTitle = "屏幕规格与界面自由缩放"
    override val uiScaleLabel = "界面自由缩放比例"
    override val displayResetBtn = "重置默认"
    override val displaySpecOpenBtn = "分辨率 / iPad 适配"
    override val orientationLabel = "屏幕方向"
    override val orientationAuto = "自动"
    override val orientationPortrait = "竖屏"
    override val orientationLandscape = "横屏"
    override val authTabSignIn = "账号登录"
    override val authTabRegister = "注册商业账号"
    override val authQuickAccessSubtitle = "支持机构账号或 Demo 体验账号登录"
    override val authDemoOrLocalHint = "支持内置 Demo (demo / demo) 或您自注册的企业组织账号"
    override val authSavedAccountsLabel = "已注册商业账号快捷填充："
    override val authRegisterTitle = "注册商业组织与个人账号"
    override val authRegisterSubtitle = "创建您的独立实验室账号，同时初始化所属组织机构或通过邀请码加入团队"
    override val authEmailLabel = "工作邮箱 (Work Email) *"
    override val authJobTitleLabel = "岗位职称 (如 Study Director)"
    override val authDeptLabel = "所属部门 / 实验室"
    override val authOrgSetupTitle = "组织机构归属配置："
    override val authOrgCreateOption = "创建新组织机构"
    override val authOrgJoinOption = "通过邀请码加入"
    override val authOrgNameLabel = "组织机构名称 *"
    override val authOrgCodeLabel = "组织机构代码 (如 BIO-CRO-01) *"
    override val authOrgPlanLabel = "商业版本套餐："
    override val authInviteCodeLabel = "组织邀请码 (如 PRECLIN-2026) *"
    override val authRegisterSubmitBtn = "完成注册并进入工作台"
    override val authRegisterErrFields = "请完整填写姓名、邮箱、账号以及组织机构信息"
    override val authRegisterErrPasswordShort = "登录密码至少需要 4 位字符"
    override val authRegisterErrInviteBlank = "请输入有效的组织邀请码"
    override val authRegisterErrDuplicateUser = "该账号或邮箱已注册，请直接登录或更换用户名"
    override val authLocalAccountBannerFmt = "商业企业沙盒 (%s · %s · %s)"
    override val orgConsoleTitle = "组织架构与角色权限管理"
    override val orgConsoleSub = "多租户机构隔离 · 邀请码团队协作 · 内置角色与权限矩阵"
    override val navOrgShort = "组织角色"
    override val quickOrgTitle = "组织与角色"
    override val quickOrgSub = "机构/权限/邀请"
    override val orgNoOrgTitle = "尚未加入商业组织机构"
    override val orgNoOrgSub = "立即创建您的实验室组织（成为组织管理员），或输入团队邀请码加入现有机构。"
    override val orgCreateNewBtn = "创建新组织"
    override val orgJoinByInviteBtn = "邀请码加入"
    override val orgSwitchLabel = "切换当前所属组织："
    override val orgActiveBadge = "当前组织"
    override val orgInviteCodePrefix = "团队邀请码: "
    override val orgCopyInviteCd = "复制邀请码"
    override val orgInviteCopiedMsgFmt = "已复制邀请码：%s"
    override val orgRotateInviteBtn = "轮换邀请码"
    override val orgRotateInviteDialogTitle = "轮换组织邀请码与默认角色"
    override val orgRotateDefaultRoleLabel = "新成员通过邀请码加入时的默认角色："
    override val orgSeatsCountFmt = "%d / %d 席位"
    override val orgMembersTitle = "组织成员与角色管理"
    override val orgAddMemberBtn = "添加/邀请成员"
    override val orgAddMemberTitle = "添加组织成员与分配角色"
    override val orgMemberEmailOrUidLabel = "成员邮箱或用户 ID *"
    override val orgMemberNameLabel = "成员姓名 *"
    override val orgMemberRoleLabel = "分配内置角色："
    override val orgEditMemberTitleFmt = "管理成员角色与状态 (%s)"
    override val orgMemberStatusLabelText = "成员账号状态："
    override val orgRemoveMemberBtn = "移出该组织"
    override val orgRemoveMemberConfirmFmt = "确认将成员 %s 从当前组织中移出？"
    override val orgOwnerReadOnlyNotice = "仅「组织管理员 (Owner)」可修改成员角色、停用账号或轮换邀请码。"
    override val orgBuiltinRolesTitle = "内置商业角色与权限矩阵 (RBAC)"
    override val orgBuiltinRolesSub = "6 大预临床合规标准角色，精细控制数据采集、专题管理、电子签核与审计权限"
    override val orgCurrentRoleBadgeFmt = "我的当前角色：%s"
    override val orgNoOrgPromptTitle = "完善商业组织机构配置"
    override val orgNoOrgPromptSub = "您当前尚未绑定组织机构，点击进入组织中心创建新机构或加入团队。"
    override val orgOpenConsoleBtn = "前往组织管理"
}

object EnStrings : AppStrings {
    override val isEnglish = true
    override val cancel = "Cancel"
    override val confirm = "Confirm"
    override val save = "Save"
    override val all = "All"
    override val signedBadge = "Signed"
    override val eSignAction = "E-Sign"
    override val themeLabel = "Theme"
    override val themeSystem = "System"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val languageLabel = "Language"
    override val appearanceSettingsTitle = "Theme & Language"
    override val heroImageCd = "Preclinical GLP laboratory hero banner"
    override val appTagline = "Non-Clinical GLP Safety Evaluation & Mobile In-Life LIMS"
    override val demoLoginTitle = "Demo Quick Access"
    override val demoDefaultBadge = "Default demo / demo"
    override val demoLoginDesc = "Preloaded with a 28-day SD rat GLP toxicology study for instant offline sandbox walkthrough."
    override val usernameLabel = "Username"
    override val passwordLabel = "Password"
    override val showPassword = "Show password"
    override val hidePassword = "Hide password"
    override val demoSignInBtn = "Sign In with Demo"
    override val demoInvalidCreds = "Invalid Demo credentials (default: demo / demo)"
    override val orCloudDivider = "  or sign in with cloud account  "
    override val googleSignInBtn = "Sign in with Google (Cloud Sync)"
    override val checkingGoogleSession = "Checking Google session..."
    override val openingGoogleAuth = "Opening Google Sign-In..."
    override val authSecurityFooter = "Cloud mode isolates data per Google account; Demo mode runs in a local sandbox."
    override val tabWorkbench = "Workbench"
    override val tabStudies = "Studies"
    override val tabInLife = "In-Life"
    override val tabLabs = "Labs & Rx"
    override val tabAudit = "GLP Audit"
    override val demoBannerText = "Demo Sandbox Mode (demo · local session)"
    override val switchToGoogle = "Switch to Google"
    override val workbenchBadge = "GLP WORKBENCH · PRECLINICAL LIMS"
    override val defaultResearcher = "GLP Researcher"
    override val defaultRole = "Study Director"
    override val defaultDept = "Non-Clinical Safety Center"
    override val demoSeedTitle = "Load Standard GLP Toxicology Study"
    override val demoSeedDesc = "Populate a 28-day SD rat repeat-dose study (GLP-TOX-2026-001) with 4 dose groups, 8 animals, body weight curves, clin obs, clinpath & test articles."
    override val loadDemoStudyBtn = "Load Sample GLP Study"
    override val createManuallyBtn = "Create Study"
    override val kpiActiveStudies = "Active Studies"
    override val kpiTotalStudiesFmt = "%d total studies"
    override val kpiActiveAnimals = "Active Animals"
    override val kpiTotalAnimalsFmt = "%d total enrolled"
    override val kpiPendingESign = "Pending E-Sign"
    override val kpiPendingESignSub = "Awaiting QA / SD review"
    override val kpiAlerts = "Tox Alerts"
    override val kpiAlertsSub = "Weight loss / Obs / Lab flags"
    override val quickOpsTitle = "Cage-Side & Lab Quick Actions"
    override val quickWeightTitle = "Body Weight"
    override val quickWeightSub = "Cage-side"
    override val quickObsTitle = "Clinical Obs"
    override val quickObsSub = "Lexicon"
    override val quickClinPathTitle = "ClinPath"
    override val quickClinPathSub = "Hem / Chem"
    override val quickGroupingTitle = "Grouping"
    override val quickGroupingSub = "Cohorts & Stats"
    override val recentStudiesTitle = "Recent Active Studies"
    override val studyCardMetaFmt = "%s · %s · %d animals"
    override val openStudyDetailCd = "Open study detail"
    override val emptyStudiesTitle = "No Preclinical Studies Yet"
    override val emptyStudiesSub = "Load the sample GLP study above or create a new TOX / PK study."
    override val newOrViewStudies = "Open Studies"
    override val recentAuditTitle = "Latest GLP Audit Trail"
    override val auditCenterLink = "Audit Center"
    override val weightChartTitle = "Mean Body Weight Trend by Cohort (g)"
    override val weightChartSub = "Longitudinal group comparison curve"
    override val weightChartEmpty = "No weight measurements yet. Capture weights in In-Life tab."
    override val studiesHeader = "Preclinical Studies"
    override val studiesSubheader = "Manage TOX / PK / Safety Pharm protocols, cohorts & animals"
    override val searchStudiesHint = "Search study code, title or species..."
    override val createStudyFab = "New Study"
    override val loadStudiesError = "Unable to load studies"
    override val noMatchingStudies = "No Matching Studies Found"
    override val noMatchingStudiesSub = "Tap New Study to initialize a toxicology or PK protocol."
    override val daysUnit = "d"
    override val studyChipsAnimalsCohortsFmt = "%d animals · %d groups"
    override val studySdStartFmt = "SD: %s  ·  Start: %s"
    override val createStudyTitle = "Create Preclinical Study"
    override val studyCodeLabel = "Study Code *"
    override val studyTitleLabel = "Study Title *"
    override val studyTitlePlaceholder = "e.g. 4-Week Repeat-Dose Toxicity in Cynomolgus Monkey"
    override val studyTypeAndGlp = "Study Type & Compliance:"
    override val speciesLabel = "Species"
    override val defaultSpecies = "SD Rat"
    override val durationDaysLabel = "Duration (days)"
    override val strainLabel = "Strain / Grade"
    override val startDateLabel = "Start Date"
    override val doseDesignLabel = "Dose Cohorts (mg/kg, G1 vehicle = 0):"
    override val g2LowLabel = "G2 Low"
    override val g3MidLabel = "G3 Mid"
    override val g4HighLabel = "G4 High"
    override val createStudyBtn = "Create Study"
    override val backToStudiesCd = "Back to studies"
    override val studyDetailMetaFmt = "SD: %s  |  Duration: %d days  |  Start: %s"
    override val doseCohortsTitle = "Dose Cohorts Design"
    override val cohortCountFmt = "%d"
    override val animalRosterTitle = "Enrolled Animal Roster"
    override val enrollAnimalBtn = "Enroll Animal"
    override val emptyAnimalsTitle = "No Enrolled Animals"
    override val emptyAnimalsSub = "Tap Enroll Animal to assign animal IDs, RFID, cages & baseline weights."
    override val enrollNowBtn = "Enroll Now"
    override val animalRowMetaFmt = "Cage: %s | RFID: %s | Dose: %s mg/kg"
    override val studyLockedBanner = "Locked via 21 CFR Part 11 E-Signature. Master study records are immutable."
    override val advanceToFmt = "Move to %s"
    override val eSignOrLockBtn = "E-Sign / Lock Archive"
    override val enterInLifeBtn = "Open In-Life"
    override val changeStatusTitleFmt = "Transition Study Status to %s"
    override val glpChangeReasonLabel = "GLP Transition Reason *"
    override val defaultStatusReason = "Phase milestones verified and ready for transition"
    override val confirmChangeBtn = "Confirm"
    override val updateAnimalTitleFmt = "Update Animal %s Status & Cage"
    override val cageIdLabel = "Cage ID"
    override val changeReasonLabel = "Change Reason *"
    override val defaultAnimalUpdateReason = "Routine cage reassignment / status update"
    override val saveUpdateBtn = "Save Update"
    override val enrollAnimalTitleFmt = "Enroll Animal (%s)"
    override val animalCodeLabel = "Animal ID *"
    override val baselineWeightLabel = "Baseline Weight (g) *"
    override val sexLabel = "Sex:"
    override val assignCohortLabel = "Assign Cohort:"
    override val doseLevelLabel = "Dose (mg/kg)"
    override val cageNumberLabel = "Cage ID *"
    override val rfidTagLabel = "RFID / Ear Tag"
    override val confirmEnrollBtn = "Enroll Animal"
    override val groupingEntryBtn = "Group Manager"
    override val manageStudyGroupsBtn = "Manage Groups"
    override val groupingScreenTitle = "Animal Group Management"
    override val groupingScreenSubtitle = "Assign control & dosing cohorts with live group count analytics"
    override val backToPreviousCd = "Navigate back"
    override val groupingNoStudiesTitle = "No Studies Available for Grouping"
    override val groupingNoStudiesSub = "Create a study or load the sample GLP study first."
    override val groupingSummaryTitleFmt = "%d Animals · %d Cohorts"
    override val groupingSexRatioFmt = "♂ %d / ♀ %d"
    override val groupingAllGroupsChip = "All Cohorts"
    override val groupingOtherBucket = "Other / Unlisted"
    override val cohortRoleControl = "Control"
    override val cohortRoleDosing = "Dosing"
    override val cohortSexBreakdownFmt = "♂%d / ♀%d"
    override val cohortMeanWeightFmt = "Mean %.1fg"
    override val cohortSharePctFmt = "%d%% share"
    override val cohortNoAnimalsYet = "Empty"
    override val addDoseGroupBtn = "Add Group"
    override val maxGroupsReachedHint = "Max 8 groups"
    override val autoBalanceBtn = "Auto-Balance"
    override val selectAllLabel = "Select All"
    override val clearSelectionLabel = "Clear"
    override val selectedCountFmt = "%d selected"
    override val batchAssignBtn = "Batch Assign"
    override val assignGroupBtn = "Assign"
    override val currentGroupLabelFmt = "Current: %s"
    override val groupingAnimalMetaFmt = "Cage %s · %.1fg · %s mg/kg"
    override val addGroupDialogTitleFmt = "Add Cohort (%s)"
    override val groupTypeLabel = "Cohort Type:"
    override val groupNameLabel = "Group Name *"
    override val groupNameControlPlaceholder = "e.g. Positive Control / Untreated"
    override val groupNameDosingPlaceholder = "e.g. Ultra-High / Recovery"
    override val groupDoseLabel = "Dose Level (mg/kg)"
    override val addGroupReasonLabel = "GLP Reason *"
    override val defaultAddGroupReason = "Add experimental cohort per protocol"
    override val addGroupConfirmBtn = "Add Group"
    override val assignSingleDialogTitleFmt = "Assign %s to Cohort"
    override val assignBatchDialogTitleFmt = "Batch Assign %d Animals"
    override val selectTargetGroupLabel = "Select Target Cohort (Live Count Preview):"
    override val liveCountPreviewFmt = "%d now → %d after"
    override val noCountChangeFmt = "%d in cohort (unchanged)"
    override val assignReasonLabel = "Assignment Reason (GLP Audit) *"
    override val defaultAssignReason = "Cohort randomization / group reassignment"
    override val confirmAssignBtn = "Confirm Assign"
    override val autoBalanceDialogTitle = "Stratified Auto-Balance Allocation"
    override val autoBalanceDialogDescFmt = "Distributes %d animals in %s across %d cohorts via serpentine stratification by sex and body weight."
    override val autoBalanceReasonLabel = "Allocation Reason (GLP Audit) *"
    override val defaultAutoBalanceReason = "Pre-study stratified randomization by sex and body weight"
    override val confirmAutoBalanceBtn = "Auto-Balance Now"
    override val editGroupBtnCd = "Edit cohort"
    override val editGroupDialogTitleFmt = "Edit Cohort %s (%s)"
    override val editGroupSyncNoticeFmt = "Saving will automatically sync group label and dose for %d enrolled animal(s) in Firestore."
    override val editGroupReasonLabel = "Edit Reason (GLP Audit) *"
    override val defaultEditGroupReason = "Protocol amendment for cohort label or target dose"
    override val saveGroupConfirmBtn = "Save Cohort"
    override val removeGroupBtnCd = "Remove cohort"
    override val removeGroupDialogTitleFmt = "Remove Cohort %s"
    override val removeEmptyGroupDescFmt = "Cohort \"%s\" currently has no subjects. Remove it from %s?"
    override val removeNonEmptyGroupDescFmt = "Cohort \"%s\" has %d subject(s). Select a target cohort below to reassign them atomically in Firestore before removal:"
    override val reassignTargetLabel = "Reassign Subjects To:"
    override val removeGroupReasonLabel = "Removal Reason (GLP Audit) *"
    override val defaultRemoveGroupReason = "Protocol adjustment: consolidate or remove cohort"
    override val removeGroupConfirmBtn = "Remove Cohort"
    override val groupingSearchHint = "Search Animal ID, cage, RFID, species, or cohort..."
    override val groupingFilterAllSex = "All Sex"
    override val groupingFilterQuarantine = "Quarantine Only"
    override val groupingNoMatchTitle = "No Matching Subjects in Protocol"
    override val groupingNoMatchSub = "Try clearing the search query or switching cohort/sex filters."
    override val groupingClearFilterBtn = "Clear Filters"
    override val eSignCohortPlanBtn = "E-Sign Cohort Plan"
    override val eSignCohortSummaryFmt = "%s · %d cohorts · %d categorized subjects"
    override val inLifeHeader = "In-Life Data Capture"
    override val inLifeSubheader = "Real-time cage-side body weight, clinical observations & dosing verification"
    override val noStudyForInLife = "No Studies Available"
    override val noStudyForInLifeSub = "Create a study and enroll animals before capturing in-life measurements."
    override val goToStudiesBtn = "Go to Studies"
    override val noAnimalsInStudyFmt = "No Enrolled Animals in %s"
    override val noAnimalsInStudySub = "Enroll animals in the study detail screen before capturing in-life records."
    override val goToStudyBtn = "Go to Study"
    override val selectAnimalTitle = "Select Animal (Cage-Side)"
    override val cageAndDoseFmt = "Cage %s · %s mg/kg"
    override val animalWeightSummaryFmt = "Base %.1fg -> Now %.1fg (%+.1f%%)"
    override val modeBodyWeight = "Weight/Food"
    override val modeClinicalObs = "Clin Obs"
    override val modeDosing = "Dosing"
    override val studyDayLabel = "Study Day"
    override val cageSideNotesLabel = "Notes"
    override val measuredWeightLabel = "Body Weight (g) *"
    override val foodRemainingLabel = "Food Remaining (g)"
    override val weightDropAlertFmt = "⚠ Weight Alert: -%.1f%% vs baseline (exceeds 10%% GLP threshold)"
    override val submitWeightBtn = "Save Weight & Audit Log"
    override val studyLockedBtn = "Study Locked"
    override val obsCategoryLabel = "System / Category:"
    override val obsLexiconLabel = "Standard Lexicon:"
    override val obsSeverityLabel = "Severity Grade:"
    override val obsCategories = listOf("General", "Skin & Coat", "Respiratory", "Neurobehavioral", "Ocular", "Excretion")
    override val obsLexicon = listOf("No Abnormality", "Piloerection", "Decreased Activity", "Tachypnea", "Rough Coat", "Loose Stool", "Salivation")
    override val normalLexiconItem = "No Abnormality"
    override val submitObsBtn = "Save Clinical Observation"
    override val doseConcLabel = "Formulation Conc (mg/mL)"
    override val doseRouteLabel = "Route"
    override val defaultDoseRoute = "PO Oral Gavage"
    override val testArticleLotLabel = "Test Article / Vehicle Lot"
    override val targetDoseWeightFmt = "Target %s mg/kg · BW %.1f g"
    override val calcDoseVolFmt = "Volume: %s mL"
    override val submitDosingBtn = "Confirm Dosing & Log"
    override val recentInLifeTitle = "Recent In-Life Records"
    override val emptyInLifeTitle = "No In-Life Records Yet"
    override val emptyInLifeSub = "Submit weight, observation or dosing records above to sync here."
    override val weightDetailFmt = "BW: %s g   |   Food Remaining: %s g"
    override val dosingDetailFmt = "%s mg/kg · Vol %s mL · %s (%s)"
    override val notesPrefixFmt = "Notes: %s"
    override val signedLockedBadge = "Signed & Locked"
    override val labsHeader = "ClinPath & Test Article Pharmacy"
    override val labsSubheader = "Clinical pathology review & test article lot inventory tracking"
    override val tabClinPath = "ClinPath"
    override val tabPharmacy = "Test Articles"
    override val clinPathBoardTitle = "ClinPath Samples & Panels"
    override val addSampleBtn = "Log Sample"
    override val emptySamplesTitle = "No ClinPath Samples"
    override val emptySamplesSubNoAnimals = "Enroll animals in a study first, then log hematology or biochemistry panels."
    override val emptySamplesSub = "Tap Log Sample to record hematology or clinical chemistry results."
    override val abnormalFlagPrefix = "Abnormal Flags: "
    override val verifyAndSignBtn = "Verify & E-Sign"
    override val registerSampleTitle = "Log ClinPath Sample"
    override val selectStudyAnimalLabel = "Select Study & Animal:"
    override val sampleCodeLabel = "Sample Code *"
    override val labNotesLabel = "Lab Notes"
    override val submitSampleBtn = "Submit Sample"
    override val pharmacyBoardTitle = "Test & Control Article Inventory"
    override val addArticleBtn = "Receive Lot"
    override val emptyArticlesTitle = "No Test Article Lots"
    override val emptyArticlesSub = "Tap Receive Lot to register compound code, lot #, purity, storage & balance."
    override val addArticleNowBtn = "Receive Lot"
    override val purityFmt = "Purity %s%%"
    override val expiryFmt = "Exp %s"
    override val dispenseBtn = "Dispense"
    override val balanceLabel = "Balance: "
    override val registerArticleTitle = "Receive Test / Control Article"
    override val compoundCodeLabel = "Compound Code *"
    override val lotNumberLabel = "Lot Number *"
    override val articleNameLabel = "Article Name *"
    override val initialQtyLabel = "Received Qty"
    override val unitLabel = "Unit"
    override val purityLabel = "Purity %"
    override val storageCondLabel = "Storage"
    override val expiryDateLabel = "Expiry Date"
    override val notesLabel = "Notes"
    override val saveArticleBtn = "Save Inventory"
    override val dispenseTitleFmt = "Dispense %s"
    override val dispenseStockFmt = "Lot %s balance: %s %s"
    override val dispenseQtyFmt = "Dispense Qty (%s) *"
    override val dispenseReasonLabel = "Study & Purpose *"
    override val defaultDispenseReason = "Formulation preparation dispensing"
    override val confirmDispenseBtn = "Confirm Dispense"
    override val auditHeader = "GLP Compliance & E-Signatures"
    override val auditSubheader = "21 CFR Part 11 Append-Only Audit Trail"
    override val editRoleCd = "Edit operator role"
    override val signOutBtn = "Sign Out Session"
    override val pendingESignQueue = "Pending Study E-Sign Queue"
    override val signShortBtn = "Sign"
    override val fullAuditTrail = "Immutable Audit Trail"
    override val emptyAuditTitle = "No Audit Entries Yet"
    override val emptyAuditSub = "All study, animal, in-life, pharmacy and e-signature actions are recorded here."
    override val auditReasonPrefix = "Reason: "
    override val auditMeaningPrefix = "Signature Meaning: "
    override val auditOperatorPrefix = "Operator: "
    override val editProfileTitle = "Edit GLP Operator Profile"
    override val displayNameLabel = "Display Name"
    override val roleTitleLabel = "GLP Role Title"
    override val departmentLabel = "Department / Lab"
    override val eSignDialogTitle = "21 CFR Part 11 E-Signature"
    override val eSignTargetPrefix = "Target: "
    override val eSignMeaningPrompt = "Signature Meaning:"
    override val eSignMeanings = listOf("Data Review", "Study Approval", "QA Audit")
    override val eSignDefaultReason = "Verified against raw data and instrument output per GLP SOP"
    override val eSignLockOn = "Lock study archive immediately after signing"
    override val eSignLockOff = "Review sign-off only (keep editable)"
    override val eSignReasonLabel = "Signature Reason & Statement *"
    override val eSignConfirmBtn = "Sign Electronically"
    override val quickAnimalEntryTitle = "Animal Entry"
    override val quickAnimalEntrySub = "Register Subject"
    override val animalEntryNavBtn = "Add Animal"
    override val animalEntryScreenTitle = "Animal Subject Entry"
    override val animalEntryScreenSubtitle = "Record Animal ID, species, strain, sex & DOB to Firestore"
    override val entryNoStudiesTitle = "No Study Available"
    override val entryNoStudiesSub = "Each subject animal must be linked to a study per GLP rules. Create a study or load the sample GLP study first."
    override val entryLoadDemoBtn = "Load Sample GLP Study"
    override val entryTargetStudyLabel = "Target Study *"
    override val entryIdentitySectionTitle = "Subject Identity & Biology"
    override val entrySuggestCodeBtn = "Auto ID"
    override val entryDuplicateCodeHint = "This Animal ID already exists in the selected study"
    override val entrySpeciesLabel = "Species *"
    override val entrySpeciesPresets = listOf("SD Rat", "Wistar Rat", "ICR Mouse", "C57BL/6 Mouse", "Beagle Dog", "Cynomolgus Monkey", "NZW Rabbit")
    override val entryStrainLabel = "Strain *"
    override val entryBirthDateLabel = "Date of Birth (YYYY-MM-DD) *"
    override val entryPickDateCd = "Pick date of birth"
    override val entryBirthDateInvalidHint = "Enter a valid YYYY-MM-DD date not in the future"
    override val entryAgeWeeksFmt = "~%d wks old"
    override val entryAgePresetFmt = "%dw"
    override val entryCohortHousingSectionTitle = "Study Cohort Assignment, Housing & Weight"
    override val entrySourceLabel = "Animal Source / Vendor *"
    override val entrySourcePresets = listOf("Charles River", "Vital River (Beijing)", "GemPharmatech", "Jackson Lab", "In-House Colony")
    override val entrySourceRequiredHint = "Enter or select animal vendor / source (1-80 chars)"
    override val entryHealthStatusSectionTitle = "Intake Health Assessment & Study Status"
    override val entryHealthStatusLabel = "Health Status *"
    override val entryIntakeStatusLabel = "Intake Study Status *"
    override val entrySelectedStudyBannerFmt = "Assigned Study: %s · %s (%s)"
    override val entryRealtimeSyncBadgeFmt = "Firestore Live Sync Active · %d synced in study"
    override val entrySyncingStatus = "Syncing to Firestore..."
    override val animalSourcePrefixFmt = "Source: %s"
    override val animalHealthLabel = "Health Status"
    override val entrySaveDoneBtn = "Save & Sync"
    override val entrySaveContinueBtn = "Save & Register Next"
    override val entryRecentAnimalsTitleFmt = "Live Synced Animals in Study (%d)"
    override val entryEmptyAnimalsHint = "No animals in this study yet. Submit the registration form above to sync in real time via Firestore."
    override val entrySpeciesStrainDobFmt = "%s · %s · DOB %s"
    override val entryDatePickerTitle = "Select Date of Birth"
    override val quickAnimalListTitle = "Animal List"
    override val quickAnimalListSub = "Firestore Registry"
    override val animalListNavBtn = "Animal List"
    override val animalListScreenTitle = "Animal Subjects"
    override val animalListScreenSubtitle = "Live Firestore registry of all enrolled animal subjects"
    override val animalListSearchHint = "Search Animal ID, species, strain, study, or cage..."
    override val animalListLoadError = "Unable to load animals from Firestore"
    override val animalListEmptyTitle = "No Animal Subjects Recorded"
    override val animalListEmptySub = "Tap below to register Animal ID, species, strain, sex & DOB to Firestore."
    override val animalListNoMatchTitle = "No Matching Animal Subjects"
    override val animalListNoMatchSub = "Try adjusting your search query or clearing active filters."
    override val animalListClearFilterBtn = "Clear Filters"
    override val animalListTotalCountLabel = "Total Subjects"
    override val animalListSpeciesCountLabel = "Species"
    override val animalListSexAll = "All Sexes"
    override val animalListSpeciesAll = "All Species"
    override val animalListStudyAll = "All Studies"
    override val animalListCardSpeciesFmt = "Species: %s · Strain: %s"
    override val animalListDetailTitleFmt = "Subject Profile · %s"
    override val animalListOpenStudyBtn = "Open Study"
    override val animalListCloseBtn = "Close"
    override val quickVivariumTitle = "3D Vivarium"
    override val quickVivariumSub = "Interactive Cages"
    override val vivariumScreenTitle = "3D SPF Vivarium"
    override val vivariumEnvPill = "22.4°C · 52%RH · +15Pa"
    override val vivariumRackAll = "All Racks"
    override val vivariumRackQuar = "Quarantine"
    override val vivariumResetCameraCd = "Reset 3D view"
    override val vivariumSummaryOccupiedFmt = "%d/%d Cages"
    override val vivariumSummaryQuarFmt = "%d Quarantine"
    override val vivariumTapHint = "Tap any 3D cage for intake, quarantine, feeding, dosing, temp & weight"
    override val vivariumEmptyCageBadge = "Empty Cage"
    override val vivariumOccupiedBadge = "Occupied"
    override val vivariumQuarantineBadge = "Quarantine"
    override val vivariumActionIntake = "Intake"
    override val vivariumActionQuarantine = "Quarantine"
    override val vivariumActionFeed = "Feed"
    override val vivariumActionDose = "Dose"
    override val vivariumActionTemp = "Temp"
    override val vivariumActionWeight = "Weight"
    override val vivariumActionTransfer = "Move"
    override val vivariumIntakeNewMode = "New Intake"
    override val vivariumIntakeMoveMode = "Move Existing"
    override val vivariumIntakeQuarantineToggle = "Place into Quarantine (QUARANTINE)"
    override val vivariumNoExistingMoveHint = "No other animals available to relocate. Register a new animal below."
    override val vivariumConfirmIntakeBtn = "Confirm Cage Intake"
    override val vivariumConfirmMoveBtn = "Move to This Cage"
    override val vivariumQuarActionRelease = "Release to Active"
    override val vivariumQuarActionHold = "Hold in Quarantine"
    override val vivariumQuarFindingLabel = "Quarantine Finding *"
    override val vivariumDefaultQuarFindingPass = "Quarantine cleared; vitals normal for study housing"
    override val vivariumDefaultQuarFindingHold = "Subject held in quarantine isolation for observation"
    override val vivariumTargetCageLabel = "Target Cage ID"
    override val vivariumFoodGivenLabel = "Feed Given (g) *"
    override val vivariumWaterNotePreset = "Refilled autoclaved chow & acidified water"
    override val vivariumConfirmFeedBtn = "Log Feeding"
    override val vivariumTempInputLabel = "Measured Temp (°C) *"
    override val vivariumTempNormalHint = "Normal Rodent Range: 36.5 - 38.5 °C"
    override val vivariumTempAlertFmt = "⚠ Temperature outside normal range (%.1f °C)"
    override val vivariumConfirmTempBtn = "Save Temperature"
    override val vivariumLatestTelemetryFmt = "Wt %.1fg · Temp %s · Feed %s"
    override val eSignOperatorLabelFmt = "Operator: %s (ID: %s)"
    override val eSignSummaryLabel = "Critical Change Summary"
    override val eSignPinLabel = "Signature PIN / Password (min 4 chars) *"
    override val eSignPinHint = "Demo default PIN: 1234 (or enter any >= 4 char credential)"
    override val eSignPinError = "Enter at least 4 characters to verify signature credential"
    override val eSignAttestLabel = "I certify that this electronic signature is the legally binding equivalent of my handwritten signature per 21 CFR Part 11."
    override val eSignUsernameLabel = "Operator Username / Email *"
    override val eSignUsernameHintFmt = "Signed-in operator hint: %s"
    override val eSignPasswordLabel = "GLP E-Signature Password *"
    override val eSignPasswordHint = "Demo default password: demo (Cloud users enter their enrolled E-Sign password)"
    override val eSignConfirmPasswordLabel = "Confirm E-Signature Password (min 4 chars) *"
    override val eSignSetupBannerTitle = "Initialize GLP Cloud E-Signature Password"
    override val eSignSetupBannerDesc = "Set a >=4 character E-Signature password once. All experimental submissions and sign-offs will authenticate against its salted hash."
    override val eSignErrEmptyUsername = "Please enter your operator username or email."
    override val eSignErrUsernameMismatch = "Username does not match the active signed-in operator."
    override val eSignErrEmptyPassword = "Please enter your E-Signature password."
    override val eSignErrPasswordTooShort = "E-Signature password must be at least 4 characters."
    override val eSignErrConfirmMismatch = "E-Signature password confirmation does not match."
    override val eSignErrWrongPassword = "Invalid E-Signature password. Authentication rejected."
    override val eSignErrEnrollFailed = "Failed to enroll E-Signature credential to Firestore. Please retry."
    override val eSignVerifyingBtn = "Verifying..."
    override val eSignSignedAtLabel = "Signed At: "
    override val eSignSignedByLabel = "Signed By: "
    override val eSignPart11Badge = "21 CFR Part 11 Compliant E-Sign"
    override val eSignTimestampPreviewFmt = "Timestamp Manifestation: %s"
    override val eSignAttemptsWarningFmt = "⚠ %d consecutive credential verification failures. Unauthorized submissions are blocked."
    override val eSignAuthorStampFmt = "Signed: %s · %s · %s"
    override val eSignSubmitWeightSummaryFmt = "Body Weight Entry: Day %d · Wt %.1fg · Food Rem %.1fg"
    override val eSignSubmitObsSummaryFmt = "Clinical Observation: Day %d · [%s] %s (%s)"
    override val eSignSubmitDosingSummaryFmt = "Dosing Execution: Day %d · %.1f mg/kg · %.2f mL (%s)"
    override val eSignSubmitClinPathSummaryFmt = "ClinPath Entry: %s · Animal %s · Day %d (%s)"
    override val eSignSubmitTempSummaryFmt = "Body Temperature: Day %d · %.1f °C"
    override val eSignSubmitQuarantineSummaryFmt = "Quarantine Check: Day %d · %s · Cage %s"
    override val eSignSubmitDispenseSummaryFmt = "Test Article Dispense: %s (%s) · %.2f %s"
    override val editSampleBtn = "Edit Values"
    override val editSampleTitleFmt = "Edit ClinPath Sample %s (%s)"
    override val editSampleReasonLabel = "Reason for Change (GLP Audit) *"
    override val defaultEditSampleReason = "Verified instrument readout re-calibration"
    override val saveSampleChangesBtn = "Save Changes (Requires E-Sign)"
    override val sampleAnimalSummaryFmt = "%s · %s · %s · Group %s"
    override val refRangeHintFmt = "Ref: %s - %s %s"
    override val liveFlagsPreviewFmt = "Auto Flags: %s"
    override val liveFlagsNormalHint = "All entered biomarkers are within reference ranges"
    override val enterBothPanelsToggle = "Enter full Hematology + Biochemistry panels"
    override val exportReportBtn = "Export Report"
    override val exportDialogTitle = "Export ClinPath Analytical Report"
    override val exportFormatLabel = "Report Format:"
    override val exportAnimalFilterLabel = "Filter by Animal ID:"
    override val exportAllAnimals = "All Animals"
    override val exportDateRangeLabel = "Filter by Time Range:"
    override val exportDateAll = "All Time"
    override val exportDateToday = "Today"
    override val exportDate7d = "Last 7 Days"
    override val exportDate30d = "Last 30 Days"
    override val exportCustomRangeLabel = "Custom Date Range"
    override val exportStartDateBtn = "Start Date"
    override val exportEndDateBtn = "End Date"
    override val exportMatchedCountFmt = "%d matching samples (%d with abnormal flags)"
    override val exportShareBtn = "Generate & Share"
    override val exportSaveLocalBtn = "Save As..."
    override val exportNoMatchesWarning = "No ClinPath samples match the current animal/date filters."
    override val exportSuccessMsgFmt = "Report exported: %s"
    override val auditSearchHint = "Search operator ID, name, entity, or before/after values..."
    override val auditOperatorIdPrefix = "Operator ID: "
    override val auditBeforeLabel = "Before"
    override val auditAfterLabel = "After"
    override val quickSummaryAnalyticsTitle = "Summary Charts"
    override val quickSummaryAnalyticsSub = "Cohorts & ClinPath"
    override val openSummaryAnalyticsBtn = "Summary Charts"
    override val summaryScreenTitle = "Study Summary & Pathology Trends"
    override val summaryScreenSubtitle = "Experimental group distribution & longitudinal ClinPath biomarker analytics"
    override val summarySelectStudyLabel = "Select Study:"
    override val summaryNoStudiesTitle = "No Studies Available for Summary"
    override val summaryNoStudiesSub = "Load the sample GLP study or enroll animals and ClinPath samples first."
    override val summaryKpiAnimalsFmt = "%d Animals"
    override val summaryKpiGroupsFmt = "%d Dose Groups"
    override val summaryKpiSamplesFmt = "%d ClinPath Samples"
    override val summaryKpiAbnormalFmt = "%d Flagged"
    override val summaryCohortChartTitle = "Animal Distribution by Experimental Group (M / F)"
    override val summaryCohortChartSub = "Grouped column chart of Male (♂) and Female (♀) counts across dose groups"
    override val summaryBiomarkerChartTitle = "Key ClinPath Biomarker Trends by Study Day"
    override val summaryBiomarkerChartSub = "Shaded band marks reference range; lines track group mean trajectories"
    override val summaryNormalRangeFmt = "Reference Range: %s - %s %s"
    override val summaryNoBiomarkerData = "No measurements recorded for this biomarker in the selected study"
    override val summaryGroupStatsTitle = "Group Mean & Abnormal Rate Breakdown"
    override val summaryGroupRowFmt = "Mean %s %s · %d samples · %d flagged"
    override val vivariumEmptyRackTitle = "Tap a 3D Cage"
    override val clinPathEntryScreenTitle = "ClinPath Lab Data Entry"
    override val clinPathEntryScreenSubtitle = "Record Hematology (WBC/RBC/HGB/PLT) & Biochemistry linked to Animal ID in Firestore"
    override val clinPathAnimalLinkSectionTitle = "Link Study & Specific Animal ID"
    override val clinPathAnimalSearchHint = "Search Animal ID, cage, RFID, or cohort..."
    override val clinPathNoStudiesTitle = "No Study Available"
    override val clinPathNoStudiesSub = "ClinPath samples must be linked to an active study and Animal ID. Create or load the sample GLP study first."
    override val clinPathNoAnimalsInStudyTitleFmt = "No Enrolled Animals in %s"
    override val clinPathNoAnimalsInStudySub = "Firestore rules require each ClinPath sample to link to an existing Animal ID. Enroll an animal subject first."
    override val clinPathLinkedBannerFmt = "Linked Subject: %s · %s · %s · Cohort %s · Cage %s"
    override val clinPathLinkedFirestoreFmt = "Firestore Foreign Keys: studyId=%s | animalId=%s"
    override val clinPathSampleMetaSectionTitle = "Sample Metadata & Analytical Panels"
    override val clinPathMatrixLabel = "Specimen Matrix *"
    override val clinPathMatrixPresets = listOf("Whole Blood / Serum", "Whole Blood EDTA", "Serum")
    override val clinPathPanelLabel = "Primary Panel:"
    override val clinPathSampleStatusLabel = "Sample Workflow Status:"
    override val clinPathDuplicateCodeHint = "Sample code already exists; choose a unique sample ID"
    override val clinPathFillNormalBtn = "Fill Normal Baseline"
    override val clinPathClearValuesBtn = "Clear"
    override val clinPathHemSectionTitle = "Hematology Indicators"
    override val clinPathChemSectionTitle = "Blood Biochemistry Indicators"
    override val clinPathStatusNormal = "Normal"
    override val clinPathStatusHigh = "High ↑"
    override val clinPathStatusLow = "Low ↓"
    override val clinPathStatusOutOfBounds = "Out of Bounds"
    override val clinPathStatusBlank = "Blank"
    override val clinPathValidBoundsFmt = "Valid Range: %s – %s %s"
    override val clinPathNeedAtLeastOneMetric = "Enter at least one hematology or biochemistry value (> 0)"
    override val clinPathAnimalHistoryTitleFmt = "Firestore ClinPath History for Animal (%d)"
    override val clinPathAnimalHistoryEmpty = "No ClinPath samples recorded for this Animal ID yet. Submit above to store in Firestore."
    override val animalListLogClinPathBtn = "Log ClinPath"
    override val quickClinPathEntryTitle = "ClinPath Entry"
    override val quickClinPathEntrySub = "Hem / Biochem Form"
    override val clinPathTrendCardTitle = "Animal Hematology Trend"
    override val clinPathTrendCardSub = "Longitudinal hematology line chart across study days (shaded band = normal range)"
    override val clinPathTrendSelectAnimalLabel = "Subject Animal:"
    override val clinPathTrendSelectMetricLabel = "Hematology Metric:"
    override val clinPathTrendEmpty = "No hematology time-series points recorded for this animal yet"
    override val clinPathTrendSinglePointHint = "Only 1 timepoint recorded so far; log samples on additional study days to plot a trend curve"
    override val clinPathTrendLatestFmt = "Latest %s %s"
    override val clinPathTrendDeltaFmt = "%s %s vs D1"
    override val clinPathTrendPointsCountFmt = "%d pts"
    override val userManualTitle = "PreClin LIMS Operations Manual"
    override val userManualSub = "Step-by-step SOP Guide & Exportable HTML Manual"
    override val openUserManualBtn = "Open Operations Manual (SOP)"
    override val quickUserManualTitle = "User Manual"
    override val quickUserManualSub = "Full SOP · HTML"
    override val manualSearchHint = "Search manual keywords (e.g. WBC, E-Sign, 3D, Grouping)..."
    override val manualExportHtmlBtn = "Export HTML"
    override val manualExportSuccessFmt = "HTML manual exported: %s"
    override val manualNoMatchTitle = "No Matching Manual Sections"
    override val manualNoMatchSub = "Try a different keyword or reset the category filter."
    override val manualClearFilterBtn = "Show All Sections"
    override val manualModulesCountFmt = "%d Operational Modules"
    override val manualTipPrefix = "GLP Tip: "
    override val studyOverviewTitle = "Study Overview"
    override val studyOverviewLiveBadge = "Firestore Live"
    override val studyOverviewActiveSummaryFmt = "%d Active · %d Subjects"
    override val studyOverviewCurrentPhaseLabel = "Current Study Phase"
    override val studyOverviewAnimalCountLabel = "Animal Count"
    override val studyOverviewAnimalSplitFmt = "Active %d · Quar %d · ♂%d/♀%d"
    override val studyOverviewDayProgressLabel = "Study Timeline"
    override val studyOverviewDayRatioFmt = "Day %d / %d"
    override val studyOverviewRecordsLabel = "Records & Alerts"
    override val studyOverviewRecordsValueFmt = "%d In-Life · %d ClinPath"
    override val studyOverviewAlertsFmt = "%d Alerts"
    override val studyOverviewNoAlerts = "All Normal"
    override val studyOverviewCohortsFmt = "%d Cohorts"
    override val studyOverviewOpenDetailBtn = "Study Detail"
    override val studyOverviewManageGroupsBtn = "Cohorts"
    override val studyOverviewLoading = "Syncing active study statistics from Firestore..."
    override val studyOverviewErrorFmt = "Failed to load study overview: %s"
    override val studyOverviewEmptyTitle = "No Active Studies Found"
    override val studyOverviewEmptySub = "Create a new preclinical study or load the sample GLP toxicology study to monitor active metrics."
    override val studyOverviewPhaseDistLabel = "Phases"
    override val cohortTrendsTitle = "Clinical Pathology Trends"
    override val cohortTrendsSub = "Longitudinal body weight & food consumption trajectories for selected cohort"
    override val cohortTrendsSelectCohortLabel = "Select Animal Cohort:"
    override val cohortTrendsViewMeanBtn = "Cohort Mean + Range"
    override val cohortTrendsViewIndividualBtn = "Individual Animals"
    override val cohortTrendsSubjectsLabel = "Subjects"
    override val cohortTrendsMeanWeightLabel = "Mean Weight"
    override val cohortTrendsMeanFoodLabel = "Mean Food"
    override val cohortTrendsWeightChartTitle = "Longitudinal Body Weight (g)"
    override val cohortTrendsWeightChartSub = "Shaded band shows min–max cohort spread; line tracks cohort mean over study days"
    override val cohortTrendsFoodChartTitle = "Longitudinal Food Consumption (g/day)"
    override val cohortTrendsFoodChartSub = "Net daily food intake calculated from food given minus remaining ration"
    override val cohortTrendsEmptyWeight = "No longitudinal body weight records found for this cohort"
    override val cohortTrendsEmptyFood = "No longitudinal food consumption records found for this cohort"
    override val cohortTrendsTooltipWeightFmt = "Day %d · Mean %.1fg (Range %.1f–%.1fg · n=%d)"
    override val cohortTrendsTooltipFoodFmt = "Day %d · Mean %.1fg/d (Range %.1f–%.1fg · n=%d)"
    override val cohortTrendsInspectDayLabel = "Tap study day point to inspect:"
    override val labsTabTrends = "Trends"
    override val modeFeeding = "Feeding"
    override val foodGivenLabel = "Food Given (g)"
    override val foodConsumedPreviewFmt = "Net Food Consumed: %.1f g"
    override val submitFeedingBtn = "Submit Feeding (Requires E-Sign)"
    override val eSignSubmitFeedingSummaryFmt = "Food Consumption: Day %d · Given %.1fg · Rem %.1fg · Consumed %.1fg"
    override val editClinicalRecordBtn = "Amend Data"
    override val editClinicalRecordTitleFmt = "Amend Clinical Data (%s · Day %d)"
    override val editClinicalReasonLabel = "GLP Reason for Change (Required) *"
    override val defaultEditClinicalReason = "Verified cage-side scale re-measurement"
    override val saveClinicalChangesBtn = "Save & Log Audit Trail"
    override val feedingDetailFmt = "Given %sg · Rem %sg · Consumed %sg"
    override val auditClinicalFilterChip = "Clinical (Wt/Food/Dose)"
    override val auditAllActionsChip = "All Actions"
    override val auditTimestampPrefix = "Recorded: "
    override val quickQrScannerTitle = "QR Cage Scanner"
    override val quickQrScannerSub = "Scan animal cage QR code via camera to retrieve full history"
    override val qrScannerScreenTitle = "QR Animal Scanner"
    override val qrScannerScreenSubtitle = "Scan cage QR tag via camera or look up by ID / RFID"
    override val qrScannerTorchOnCd = "Turn off flashlight"
    override val qrScannerTorchOffCd = "Turn on flashlight"
    override val qrScannerPickPhotoCd = "Scan QR from Photo"
    override val qrScannerCameraPrompt = "Align animal cage QR code inside the frame"
    override val qrScannerCameraActiveHint = "Live ML Kit QR detection active"
    override val qrScannerPermTitle = "Camera permission needed for live QR scanning"
    override val qrScannerPermDesc = "Grant camera access to scan cage QR labels live, or pick a QR photo / enter an Animal ID or RFID below."
    override val qrScannerGrantCameraBtn = "Enable Camera"
    override val qrScannerPickPhotoBtn = "Scan QR Photo"
    override val qrScannerManualTitle = "Manual Lookup / Cohort Quick-Pick"
    override val qrScannerManualHint = "Animal ID (e.g. 1001M), RFID, Cage ID, or QR payload"
    override val qrScannerLookupBtn = "Lookup"
    override val qrScannerQuickPickLabel = "Quick-select cohort subject:"
    override val qrScannerNoAnimalsHint = "No cohort animals found yet. Enroll animals or load the demo GLP study first."
    override val qrScannerPhotoNoQrMsg = "No QR code detected in the selected image"
    override val qrScannerNotFoundTitle = "No Matching Animal Found"
    override val qrScannerNotFoundFmt = "Scanned token \"%s\" did not match any animal in the active cohort."
    override val qrScannerAmbiguousCageFmt = "Multiple animals co-housed in cage %s — select subject:"
    override val qrScannerScanAgainBtn = "Scan Next Animal"
    override val qrScannerMatchedByFmt = "Matched via %s"
    override val qrHistoryOverviewTitle = "Subject Record History"
    override val qrHistoryWeightDeltaFmt = "Baseline %.1fg → Latest %.1fg (%+.1f%%)"
    override val qrHistoryTabAll = "All (%d)"
    override val qrHistoryTabInLife = "In-Life (%d)"
    override val qrHistoryTabClinPath = "ClinPath (%d)"
    override val qrHistoryTabAudit = "Audit (%d)"
    override val qrHistoryEmptyInLife = "No in-life weight, feeding, dosing, or observation records yet"
    override val qrHistoryEmptyClinPath = "No hematology or biochemistry samples logged yet"
    override val qrHistoryEmptyAudit = "No GLP audit trail entries linked to this animal yet"
    override val qrHistoryGoInLifeBtn = "Log In-Life"
    override val qrHistoryGoClinPathBtn = "Log ClinPath"
    override val qrHistoryGoStudyBtn = "Open Study"
    override val qrCageTagLabel = "Cage QR Label (Scannable)"
    override val animalDetailViewHistoryBtn = "Record History"
    override val dailyVitalsFormTitle = "Daily Animal Vitals Entry"
    override val dailyVitalsFormSub = "Record daily body weight, food consumption & temperature to Firestore"
    override val dailyVitalsTempOptionalLabel = "Body Temp (°C, optional)"
    override val dailyVitalsTempNormalHint = "Normal Rodent Temp: 36.5 - 38.5 °C"
    override val dailyVitalsTempAlertFmt = "⚠ Measured Temp %.1f °C outside normal range (36.5–38.5 °C)"
    override val dailyVitalsFoodOverflowErr = "Food remaining cannot exceed food given"
    override val dailyVitalsInvalidTempErr = "Body temp must be 30.0–43.0 °C (or leave blank)"
    override val dailyVitalsWeightDeltaPillFmt = "%+.1f%% vs Base"
    override val submitVitalsBtn = "Save Daily Vitals to Firestore (E-Sign)"
    override val weightAndFoodDetailFmt = "Wt %sg · Given %sg / Rem %sg (Consumed %sg)"
    override val eSignSubmitVitalsSummaryFmt = "Daily Vitals: Day %d · Wt %.1fg · Food %.1fg%s"
    override val dailyVitalsLinkedAnimalFmt = "ID: %s"
    override val dailyVitalsObsCategoryLabel = "System"
    override val dailyVitalsObsSymptomLabel = "Clinical Symptom"
    override val dailyVitalsObsSymptomHint = "Normal or enter finding"
    override val dailyVitalsObsPresetCd = "Pick standard symptom"
    override val dailyVitalsSymptomDetailFmt = "Symptom: [%s] %s (%s)"
    override val dailyVitalsSummarySymptomFmt = " · Symptom: %s (%s)"
    override val scanSubjectBtn = "Scan QR / Barcode"
    override val scanSubjectDialogTitle = "Scan Animal QR / Barcode"
    override val scanSubjectDialogSub = "Use ML Kit to read cage QR codes or 1D/2D barcodes and auto-fill the active form's Subject ID"
    override val scanAutoFilledBannerFmt = "Auto-filled via scan: %s · %s (%s match)"
    override val scanAutoFillClearCd = "Clear scan badge"
    override val subjectIdAutoFillLabel = "Subject ID (Auto-filled via Scan or Type)"
    override val subjectIdAutoFillHint = "Scan QR/barcode to auto-fill, or type ID / RFID"
    override val scanDialogCameraHint = "Live ML Kit QR & 1D/2D barcode detection active"
    override val scanDialogManualHint = "Enter Barcode, Subject ID (1001M), RFID, or Cage"
    override val scanDialogQuickTagLabel = "Quick-scan cohort tag:"
    override val scanDialogNoBarcodeInPhoto = "No QR code or barcode detected in selected image"
    override val scanDialogCloseBtn = "Close"
    override val displaySpecTitle = "Display Resolution & UI Scale"
    override val uiScaleLabel = "Free UI Zoom Scale"
    override val displayResetBtn = "Reset"
    override val displaySpecOpenBtn = "Screen Spec / iPad"
    override val orientationLabel = "Orientation"
    override val orientationAuto = "Auto"
    override val orientationPortrait = "Portrait"
    override val orientationLandscape = "Landscape"
    override val authTabSignIn = "Sign In"
    override val authTabRegister = "Register Account"
    override val authQuickAccessSubtitle = "Sign in with Demo or self-registered commercial account"
    override val authDemoOrLocalHint = "Supports Demo (demo / demo) or your self-registered organization account"
    override val authSavedAccountsLabel = "Saved Commercial Accounts:"
    override val authRegisterTitle = "Commercial Account Registration"
    override val authRegisterSubtitle = "Create your operator account and provision an organization or join via invite code"
    override val authEmailLabel = "Work Email *"
    override val authJobTitleLabel = "Job Title (e.g. Study Director)"
    override val authDeptLabel = "Department / Lab"
    override val authOrgSetupTitle = "Organization Provisioning:"
    override val authOrgCreateOption = "Create Organization"
    override val authOrgJoinOption = "Join via Invite Code"
    override val authOrgNameLabel = "Organization Name *"
    override val authOrgCodeLabel = "Org Code (e.g. BIO-CRO-01) *"
    override val authOrgPlanLabel = "Commercial Plan Tier:"
    override val authInviteCodeLabel = "Organization Invite Code (e.g. PRECLIN-2026) *"
    override val authRegisterSubmitBtn = "Create Account & Enter Workspace"
    override val authRegisterErrFields = "Please complete name, email, username, and organization details"
    override val authRegisterErrPasswordShort = "Password must be at least 4 characters"
    override val authRegisterErrInviteBlank = "Please enter a valid organization invite code"
    override val authRegisterErrDuplicateUser = "Username or email is already registered"
    override val authLocalAccountBannerFmt = "Commercial Sandbox (%s · %s · %s)"
    override val orgConsoleTitle = "Organizations & Built-In Roles"
    override val orgConsoleSub = "Multi-tenant isolation · Invite onboarding · Built-in RBAC matrix"
    override val navOrgShort = "Org & Roles"
    override val quickOrgTitle = "Org & Roles"
    override val quickOrgSub = "Team / RBAC / Invite"
    override val orgNoOrgTitle = "No Organization Linked Yet"
    override val orgNoOrgSub = "Create your lab organization (as Owner) or enter an invite code to join an existing team."
    override val orgCreateNewBtn = "Create Organization"
    override val orgJoinByInviteBtn = "Join via Invite"
    override val orgSwitchLabel = "Switch Active Organization:"
    override val orgActiveBadge = "Active Org"
    override val orgInviteCodePrefix = "Invite Code: "
    override val orgCopyInviteCd = "Copy invite code"
    override val orgInviteCopiedMsgFmt = "Copied invite code: %s"
    override val orgRotateInviteBtn = "Rotate Code"
    override val orgRotateInviteDialogTitle = "Rotate Invite Code & Default Role"
    override val orgRotateDefaultRoleLabel = "Default role assigned to invitees upon join:"
    override val orgSeatsCountFmt = "%d / %d seats"
    override val orgMembersTitle = "Members & Role Management"
    override val orgAddMemberBtn = "Add / Invite Member"
    override val orgAddMemberTitle = "Add Member & Assign Role"
    override val orgMemberEmailOrUidLabel = "Member Email or User ID *"
    override val orgMemberNameLabel = "Member Name *"
    override val orgMemberRoleLabel = "Built-In Role:"
    override val orgEditMemberTitleFmt = "Manage Member Role & Status (%s)"
    override val orgMemberStatusLabelText = "Member Status:"
    override val orgRemoveMemberBtn = "Remove from Org"
    override val orgRemoveMemberConfirmFmt = "Remove member %s from the active organization?"
    override val orgOwnerReadOnlyNotice = "Only Organization Owners can reassign member roles, suspend seats, or rotate invite codes."
    override val orgBuiltinRolesTitle = "Built-In Role & Permission Matrix (RBAC)"
    override val orgBuiltinRolesSub = "6 commercial preclinical roles governing studies, clinical capture, e-signatures, and GLP audit access"
    override val orgCurrentRoleBadgeFmt = "Your Active Role: %s"
    override val orgNoOrgPromptTitle = "Set Up Your Commercial Organization"
    override val orgNoOrgPromptSub = "Your account is not linked to an organization yet. Open the Organization Console to create or join one."
    override val orgOpenConsoleBtn = "Open Org Console"
}

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ZH -> ZhStrings
    AppLanguage.EN -> EnStrings
}

val LocalStrings = staticCompositionLocalOf<AppStrings> { ZhStrings }
