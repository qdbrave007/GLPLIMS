package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.repository.DemoLimsRepository
import com.example.data.repository.LimsRepository
import com.example.ui.adaptive.DisplayScaleDialog
import com.example.ui.adaptive.LocalAdaptiveSpec
import com.example.ui.adaptive.NavChromeType
import com.example.ui.adaptive.ProvideAdaptiveViewport
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppPreferences
import com.example.ui.i18n.AppThemeMode
import com.example.ui.i18n.LocalRegisteredAccount
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.ScreenOrientationMode
import com.example.ui.i18n.ViewportPreset
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AnimalEntryScreen
import com.example.ui.screens.AnimalGroupingScreen
import com.example.ui.screens.AnimalListScreen
import com.example.ui.screens.AnimalQrScannerScreen
import com.example.ui.screens.AuditScreen
import com.example.ui.screens.ClinPathEntryScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InLifeScreen
import com.example.ui.screens.LabsAndPharmacyScreen
import com.example.ui.screens.ManualTargetFeature
import com.example.ui.screens.OrgManagementScreen
import com.example.ui.screens.StudiesScreen
import com.example.ui.screens.StudyDetailScreen
import com.example.ui.screens.SummaryAnalyticsScreen
import com.example.ui.screens.UserManualScreen
import com.example.ui.screens.Vivarium3DScreen
import com.example.ui.theme.LabMonoTextStyle
import com.example.ui.theme.PreClinLimsTheme
import com.example.ui.viewmodel.LimsViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val appPrefs = remember(context) { AppPreferences(context) }
            var themeMode by remember { mutableStateOf(appPrefs.loadThemeMode()) }
            var language by remember { mutableStateOf(appPrefs.loadLanguage()) }
            var viewportPreset by remember { mutableStateOf(appPrefs.loadViewportPreset()) }
            var uiScale by remember { mutableFloatStateOf(appPrefs.loadUiScale()) }
            var orientationMode by remember { mutableStateOf(appPrefs.loadOrientationMode()) }

            LaunchedEffect(orientationMode) {
                requestedOrientation = when (orientationMode) {
                    ScreenOrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    ScreenOrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    ScreenOrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                }
            }

            val darkTheme = when (themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            PreClinLimsTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalStrings provides stringsFor(language)) {
                    ProvideAdaptiveViewport(
                        viewportPreset = viewportPreset,
                        uiScale = uiScale,
                    ) {
                        AppNavigation(
                            themeMode = themeMode,
                            onThemeModeChange = { mode ->
                                themeMode = mode
                                appPrefs.saveThemeMode(mode)
                            },
                            language = language,
                            onLanguageChange = { lang ->
                                language = lang
                                appPrefs.saveLanguage(lang)
                            },
                            viewportPreset = viewportPreset,
                            onViewportPresetChange = { preset ->
                                viewportPreset = preset
                                appPrefs.saveViewportPreset(preset)
                                val suggestedOrientation = when (preset) {
                                    ViewportPreset.IPAD_PRO_LANDSCAPE,
                                    ViewportPreset.DESKTOP_WIDE -> ScreenOrientationMode.LANDSCAPE
                                    ViewportPreset.PHONE_COMPACT,
                                    ViewportPreset.PHONE_LARGE,
                                    ViewportPreset.IPAD_PORTRAIT -> ScreenOrientationMode.PORTRAIT
                                    ViewportPreset.AUTO -> ScreenOrientationMode.AUTO
                                }
                                orientationMode = suggestedOrientation
                                appPrefs.saveOrientationMode(suggestedOrientation)
                            },
                            uiScale = uiScale,
                            onUiScaleChange = { scale ->
                                uiScale = scale
                                appPrefs.saveUiScale(scale)
                            },
                            orientationMode = orientationMode,
                            onOrientationModeChange = { mode ->
                                orientationMode = mode
                                appPrefs.saveOrientationMode(mode)
                            },
                        )
                    }
                }
            }
        }
    }
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private enum class LimsTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    WORKBENCH(Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_workbench"),
    STUDIES(Icons.Filled.Biotech, Icons.Outlined.Biotech, "nav_studies"),
    IN_LIFE(Icons.Filled.Pets, Icons.Outlined.Pets, "nav_in_life"),
    LABS(Icons.Filled.Science, Icons.Outlined.Science, "nav_labs"),
    AUDIT(Icons.Filled.VerifiedUser, Icons.Outlined.VerifiedUser, "nav_audit"),
}

@Composable
fun AppNavigation(
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    auth: FirebaseAuth = Firebase.auth,
    viewportPreset: ViewportPreset = ViewportPreset.AUTO,
    onViewportPresetChange: (ViewportPreset) -> Unit = {},
    uiScale: Float = 1.0f,
    onUiScaleChange: (Float) -> Unit = {},
    orientationMode: ScreenOrientationMode = ScreenOrientationMode.AUTO,
    onOrientationModeChange: (ScreenOrientationMode) -> Unit = {},
) {
    val strings = LocalStrings.current
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var isDemoSession by remember { mutableStateOf(false) }
    var activeLocalAccount by remember { mutableStateOf<LocalRegisteredAccount?>(null) }

    val user = currentUser
    when {
        user != null -> {
            LaunchedEffect(user.uid) {
                isDemoSession = false
                activeLocalAccount = null
            }
            key(user.uid) {
                PreClinLimsMainShell(
                    currentUserId = user.uid,
                    userDisplayName = user.displayName ?: strings.defaultResearcher,
                    userEmail = user.email ?: "",
                    isDemoMode = false,
                    onExitDemo = {},
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    language = language,
                    onLanguageChange = onLanguageChange,
                    viewportPreset = viewportPreset,
                    onViewportPresetChange = onViewportPresetChange,
                    uiScale = uiScale,
                    onUiScaleChange = onUiScaleChange,
                    orientationMode = orientationMode,
                    onOrientationModeChange = onOrientationModeChange,
                )
            }
        }
        activeLocalAccount != null -> {
            val acct = activeLocalAccount!!
            key(acct.userId) {
                PreClinLimsMainShell(
                    currentUserId = acct.userId,
                    userDisplayName = acct.displayName,
                    userEmail = acct.email,
                    isDemoMode = true,
                    onExitDemo = {
                        activeLocalAccount = null
                        isDemoSession = false
                    },
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    language = language,
                    onLanguageChange = onLanguageChange,
                    registeredAccount = acct,
                    viewportPreset = viewportPreset,
                    onViewportPresetChange = onViewportPresetChange,
                    uiScale = uiScale,
                    onUiScaleChange = onUiScaleChange,
                    orientationMode = orientationMode,
                    onOrientationModeChange = onOrientationModeChange,
                )
            }
        }
        isDemoSession -> {
            key("demo_local_user") {
                PreClinLimsMainShell(
                    currentUserId = "demo_local_user",
                    userDisplayName = if (strings.isEnglish) "Demo Researcher (demo)" else "Demo 研究员 (demo)",
                    userEmail = "demo@preclin-lims.local",
                    isDemoMode = true,
                    onExitDemo = { isDemoSession = false },
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    language = language,
                    onLanguageChange = onLanguageChange,
                    viewportPreset = viewportPreset,
                    onViewportPresetChange = onViewportPresetChange,
                    uiScale = uiScale,
                    onUiScaleChange = onUiScaleChange,
                    orientationMode = orientationMode,
                    onOrientationModeChange = onOrientationModeChange,
                )
            }
        }
        else -> {
            AuthScreen(
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
                language = language,
                onLanguageChange = onLanguageChange,
                onDemoSignIn = {
                    activeLocalAccount = null
                    isDemoSession = true
                },
                onAuthSuccess = {
                    activeLocalAccount = null
                    isDemoSession = false
                },
                viewportPreset = viewportPreset,
                onViewportPresetChange = onViewportPresetChange,
                uiScale = uiScale,
                onUiScaleChange = onUiScaleChange,
                orientationMode = orientationMode,
                onOrientationModeChange = onOrientationModeChange,
                onLocalAccountSignIn = { acct ->
                    isDemoSession = false
                    activeLocalAccount = acct
                },
            )
        }
    }
}

@Composable
fun PreClinLimsMainShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    isDemoMode: Boolean,
    onExitDemo: () -> Unit,
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    registeredAccount: LocalRegisteredAccount? = null,
    viewportPreset: ViewportPreset = ViewportPreset.AUTO,
    onViewportPresetChange: (ViewportPreset) -> Unit = {},
    uiScale: Float = 1.0f,
    onUiScaleChange: (Float) -> Unit = {},
    orientationMode: ScreenOrientationMode = ScreenOrientationMode.AUTO,
    onOrientationModeChange: (ScreenOrientationMode) -> Unit = {},
) {
    val strings = LocalStrings.current
    val spec = LocalAdaptiveSpec.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: LimsViewModel = viewModel(
        key = "${currentUserId}_${isDemoMode}_${registeredAccount?.userId.orEmpty()}",
        factory = viewModelFactory {
            initializer {
                val dataSource = if (isDemoMode) {
                    DemoLimsRepository(initialAccount = registeredAccount)
                } else {
                    val app = checkNotNull(this[APPLICATION_KEY]) {
                        "APPLICATION_KEY missing from CreationExtras"
                    }
                    LimsRepository(app)
                }
                LimsViewModel(
                    repository = dataSource,
                    currentUserId = currentUserId,
                    authDisplayName = userDisplayName,
                    authEmail = userEmail,
                    isDemoMode = isDemoMode,
                )
            }
        },
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val studiesState by viewModel.studiesState.collectAsStateWithLifecycle()
    val animalsState by viewModel.animalsState.collectAsStateWithLifecycle()
    val inLifeState by viewModel.inLifeState.collectAsStateWithLifecycle()
    val clinPathState by viewModel.clinPathState.collectAsStateWithLifecycle()
    val testArticlesState by viewModel.testArticlesState.collectAsStateWithLifecycle()
    val auditLogsState by viewModel.auditLogsState.collectAsStateWithLifecycle()
    val orgMembershipsState by viewModel.orgMembershipsState.collectAsStateWithLifecycle()
    val activeOrganizationState by viewModel.activeOrganizationState.collectAsStateWithLifecycle()
    val orgMembersState by viewModel.orgMembersState.collectAsStateWithLifecycle()
    val activeOrgRole by viewModel.activeOrgRole.collectAsStateWithLifecycle()
    val metrics by viewModel.metrics.collectAsStateWithLifecycle()
    val studyOverviewState by viewModel.studyOverviewState.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val hasConfiguredESignPassword by viewModel.hasConfiguredESignPassword.collectAsStateWithLifecycle()

    val activeProfile = (profileState as? UiState.Success)?.data
    val activeOrg = (activeOrganizationState as? UiState.Success)?.data
    val activeOperatorName = activeProfile?.displayName?.takeIf { it.isNotBlank() } ?: userDisplayName
    val expectedESignUsername = remember(profileState, isDemoMode, userDisplayName, userEmail, currentUserId) {
        viewModel.expectedESignUsernameHint()
    }
    val needsESignPasswordSetup = !hasConfiguredESignPassword

    var currentTab by remember { mutableStateOf(LimsTab.WORKBENCH) }
    var activeStudyDetailId by remember { mutableStateOf<String?>(null) }
    var inLifePreselectedStudyId by remember { mutableStateOf<String?>(null) }
    var showAnimalGrouping by remember { mutableStateOf(false) }
    var groupingPreselectedStudyId by remember { mutableStateOf<String?>(null) }
    var showAnimalEntry by remember { mutableStateOf(false) }
    var animalEntryPreselectedStudyId by remember { mutableStateOf<String?>(null) }
    var showAnimalList by remember { mutableStateOf(false) }
    var showVivarium3D by remember { mutableStateOf(false) }
    var showSummaryAnalytics by remember { mutableStateOf(false) }
    var showClinPathEntry by remember { mutableStateOf(false) }
    var clinPathPreselectedStudyId by remember { mutableStateOf<String?>(null) }
    var clinPathPreselectedAnimalId by remember { mutableStateOf<String?>(null) }
    var showUserManual by remember { mutableStateOf(false) }
    var showQrScanner by remember { mutableStateOf(false) }
    var qrInitialAnimalCode by remember { mutableStateOf<String?>(null) }
    var showOrgManagement by remember { mutableStateOf(false) }
    var showDisplayScaleDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    if (showDisplayScaleDialog) {
        DisplayScaleDialog(
            viewportPreset = viewportPreset,
            onViewportPresetChange = onViewportPresetChange,
            uiScale = uiScale,
            onUiScaleChange = onUiScaleChange,
            onDismiss = { showDisplayScaleDialog = false },
            orientationMode = orientationMode,
            onOrientationModeChange = onOrientationModeChange,
        )
    }

    if (showOrgManagement) {
        OrgManagementScreen(
            currentUserId = currentUserId,
            activeOrgRole = activeOrgRole,
            orgMembershipsState = orgMembershipsState,
            activeOrganizationState = activeOrganizationState,
            orgMembersState = orgMembersState,
            isMutating = isMutating,
            snackbarHostState = snackbarHostState,
            onBack = { showOrgManagement = false },
            onCreateOrganization = viewModel::createOrganization,
            onJoinOrganizationByInvite = viewModel::joinOrganizationByInvite,
            onSwitchOrganization = viewModel::switchActiveOrganization,
            onAddMember = viewModel::addOrInviteOrgMember,
            onUpdateMemberRoleAndStatus = viewModel::updateOrgMemberRoleAndStatus,
            onRemoveMember = viewModel::removeOrgMember,
            onRotateInviteCode = viewModel::rotateOrgInviteCode,
            onOpenDisplaySpec = { showDisplayScaleDialog = true },
        )
        return
    }

    if (showUserManual) {
        val defaultStudyId = (studiesState as? UiState.Success)?.data?.firstOrNull()?.id
        UserManualScreen(
            snackbarHostState = snackbarHostState,
            onBack = { showUserManual = false },
            onOpenFeature = { target ->
                showUserManual = false
                when (target) {
                    ManualTargetFeature.WORKBENCH -> currentTab = LimsTab.WORKBENCH
                    ManualTargetFeature.STUDIES -> currentTab = LimsTab.STUDIES
                    ManualTargetFeature.VIVARIUM_3D -> showVivarium3D = true
                    ManualTargetFeature.ANIMAL_ENTRY -> {
                        animalEntryPreselectedStudyId = defaultStudyId
                        showAnimalEntry = true
                    }
                    ManualTargetFeature.ANIMAL_LIST -> showAnimalList = true
                    ManualTargetFeature.ANIMAL_GROUPING -> {
                        groupingPreselectedStudyId = defaultStudyId
                        showAnimalGrouping = true
                    }
                    ManualTargetFeature.IN_LIFE -> currentTab = LimsTab.IN_LIFE
                    ManualTargetFeature.CLINPATH_BOARD -> currentTab = LimsTab.LABS
                    ManualTargetFeature.CLINPATH_ENTRY -> {
                        clinPathPreselectedStudyId = defaultStudyId
                        clinPathPreselectedAnimalId = null
                        showClinPathEntry = true
                    }
                    ManualTargetFeature.SUMMARY_ANALYTICS -> showSummaryAnalytics = true
                    ManualTargetFeature.AUDIT -> currentTab = LimsTab.AUDIT
                    ManualTargetFeature.QR_SCANNER -> {
                        qrInitialAnimalCode = null
                        showQrScanner = true
                    }
                }
            },
        )
        return
    }

    if (showQrScanner) {
        val studies = (studiesState as? UiState.Success)?.data.orEmpty()
        val animals = (animalsState as? UiState.Success)?.data.orEmpty()
        val inLife = (inLifeState as? UiState.Success)?.data.orEmpty()
        val clinPath = (clinPathState as? UiState.Success)?.data.orEmpty()
        val logs = (auditLogsState as? UiState.Success)?.data.orEmpty()
        AnimalQrScannerScreen(
            studies = studies,
            animals = animals,
            inLifeRecords = inLife,
            clinPathSamples = clinPath,
            auditLogs = logs,
            initialAnimalCode = qrInitialAnimalCode,
            snackbarHostState = snackbarHostState,
            onBack = {
                showQrScanner = false
                qrInitialAnimalCode = null
            },
            onOpenStudyDetail = { studyId ->
                showQrScanner = false
                qrInitialAnimalCode = null
                activeStudyDetailId = studyId
            },
            onOpenInLifeForStudy = { studyId ->
                showQrScanner = false
                qrInitialAnimalCode = null
                inLifePreselectedStudyId = studyId
                currentTab = LimsTab.IN_LIFE
            },
            onOpenClinPathEntry = { studyId, animalId ->
                showQrScanner = false
                qrInitialAnimalCode = null
                clinPathPreselectedStudyId = studyId
                clinPathPreselectedAnimalId = animalId
                showClinPathEntry = true
            },
        )
        return
    }

    if (showClinPathEntry) {
        val studies = (studiesState as? UiState.Success)?.data.orEmpty()
        val animals = (animalsState as? UiState.Success)?.data.orEmpty()
        val samples = (clinPathState as? UiState.Success)?.data.orEmpty()
        ClinPathEntryScreen(
            studies = studies,
            animals = animals,
            existingSamples = samples,
            initialStudyId = clinPathPreselectedStudyId,
            initialAnimalId = clinPathPreselectedAnimalId,
            isMutating = isMutating,
            snackbarHostState = snackbarHostState,
            operatorName = activeOperatorName,
            operatorId = currentUserId,
            expectedUsernameHint = expectedESignUsername,
            needsPasswordSetup = needsESignPasswordSetup,
            onAuthenticateESign = viewModel::authenticateESignCredential,
            onBack = { showClinPathEntry = false },
            onSubmitSample = { st, an, code, matrix, panel, day, wbc, rbc, hgb, plt, alt, ast, bun, crea, notes, status, eSign ->
                viewModel.createClinPathSample(
                    study = st,
                    animal = an,
                    sampleCode = code,
                    matrix = matrix,
                    panel = panel,
                    studyDay = day,
                    wbc = wbc,
                    rbc = rbc,
                    hgb = hgb,
                    plt = plt,
                    alt = alt,
                    ast = ast,
                    bun = bun,
                    crea = crea,
                    notes = notes,
                    status = status,
                    eSign = eSign,
                )
            },
            onLoadDemoStudy = viewModel::loadStandardGlpDemoStudy,
            onOpenAnimalEntry = { studyId ->
                showClinPathEntry = false
                animalEntryPreselectedStudyId = studyId
                showAnimalEntry = true
            },
            onGoToStudies = {
                showClinPathEntry = false
                activeStudyDetailId = null
                currentTab = LimsTab.STUDIES
            },
        )
        return
    }

    if (showAnimalEntry) {
        val studies = (studiesState as? UiState.Success)?.data.orEmpty()
        val animals = (animalsState as? UiState.Success)?.data.orEmpty()
        AnimalEntryScreen(
            studies = studies,
            animals = animals,
            initialStudyId = animalEntryPreselectedStudyId,
            isMutating = isMutating,
            snackbarHostState = snackbarHostState,
            onBack = { showAnimalEntry = false },
            onSaveAnimal = viewModel::enrollAnimal,
            onLoadDemoStudy = viewModel::loadStandardGlpDemoStudy,
            onOpenAnimalList = {
                showAnimalEntry = false
                showAnimalList = true
            },
            onGoToStudies = {
                showAnimalEntry = false
                activeStudyDetailId = null
                currentTab = LimsTab.STUDIES
            },
        )
        return
    }

    if (showAnimalGrouping) {
        val studies = (studiesState as? UiState.Success)?.data.orEmpty()
        val animals = (animalsState as? UiState.Success)?.data.orEmpty()
        AnimalGroupingScreen(
            studies = studies,
            animals = animals,
            initialStudyId = groupingPreselectedStudyId,
            isMutating = isMutating,
            snackbarHostState = snackbarHostState,
            onBack = { showAnimalGrouping = false },
            onAssignAnimalGroup = viewModel::assignAnimalGroup,
            onBatchAssignGroups = viewModel::batchAssignAnimalGroups,
            onAutoBalanceGroups = viewModel::autoBalanceStudyGroups,
            onAddStudyDoseGroup = viewModel::addStudyDoseGroup,
            onOpenAnimalEntry = { studyId ->
                animalEntryPreselectedStudyId = studyId
                showAnimalEntry = true
            },
            onGoToStudies = {
                showAnimalGrouping = false
                activeStudyDetailId = null
                currentTab = LimsTab.STUDIES
            },
            operatorName = activeOperatorName,
            operatorId = currentUserId,
            expectedUsernameHint = expectedESignUsername,
            needsPasswordSetup = needsESignPasswordSetup,
            onAuthenticateESign = viewModel::authenticateESignCredential,
            onUpdateStudyDoseGroup = viewModel::updateStudyDoseGroup,
            onRemoveStudyDoseGroup = viewModel::removeStudyDoseGroup,
            onSignOffCohortPlan = viewModel::signOffStudy,
        )
        return
    }

    if (showVivarium3D) {
        val studies = (studiesState as? UiState.Success)?.data.orEmpty()
        val animals = (animalsState as? UiState.Success)?.data.orEmpty()
        val inLife = (inLifeState as? UiState.Success)?.data.orEmpty()
        val testArticles = (testArticlesState as? UiState.Success)?.data.orEmpty()
        Vivarium3DScreen(
            studies = studies,
            animals = animals,
            inLifeRecords = inLife,
            testArticles = testArticles,
            isMutating = isMutating,
            snackbarHostState = snackbarHostState,
            operatorName = activeOperatorName,
            operatorId = currentUserId,
            expectedUsernameHint = expectedESignUsername,
            needsPasswordSetup = needsESignPasswordSetup,
            onAuthenticateESign = viewModel::authenticateESignCredential,
            onBack = { showVivarium3D = false },
            onEnrollAnimal = { st, code, sp, strain, sex, dob, gCode, gLabel, dose, cage, rfid, wt, initStatus ->
                viewModel.enrollAnimal(st, code, sp, strain, sex, dob, gCode, gLabel, dose, cage, rfid, wt, initStatus)
            },
            onUpdateAnimalStatus = viewModel::updateAnimalStatus,
            onCaptureQuarantine = viewModel::captureQuarantineOperation,
            onCaptureFeeding = viewModel::captureFeeding,
            onCaptureDosing = viewModel::captureDosingExecution,
            onCaptureTemperature = viewModel::captureTemperature,
            onCaptureWeight = viewModel::captureBodyWeight,
        )
        return
    }

    if (showSummaryAnalytics) {
        val studies = (studiesState as? UiState.Success)?.data.orEmpty()
        val animals = (animalsState as? UiState.Success)?.data.orEmpty()
        val samples = (clinPathState as? UiState.Success)?.data.orEmpty()
        val inLife = (inLifeState as? UiState.Success)?.data.orEmpty()
        SummaryAnalyticsScreen(
            studies = studies,
            animals = animals,
            clinPathSamples = samples,
            inLifeRecords = inLife,
            initialStudyId = studies.firstOrNull()?.id,
            snackbarHostState = snackbarHostState,
            onBack = { showSummaryAnalytics = false },
        )
        return
    }

    if (showAnimalList) {
        val studies = (studiesState as? UiState.Success)?.data.orEmpty()
        AnimalListScreen(
            animalsState = animalsState,
            studies = studies,
            snackbarHostState = snackbarHostState,
            onBack = { showAnimalList = false },
            onOpenAnimalEntry = { studyId ->
                animalEntryPreselectedStudyId = studyId
                showAnimalEntry = true
            },
            onOpenStudyDetail = { studyId ->
                showAnimalList = false
                activeStudyDetailId = studyId
            },
            onOpenGrouping = { studyId ->
                groupingPreselectedStudyId = studyId
                showAnimalGrouping = true
            },
            onOpenClinPathEntry = { studyId, animalId ->
                clinPathPreselectedStudyId = studyId
                clinPathPreselectedAnimalId = animalId
                showClinPathEntry = true
            },
            onOpenQrScanner = { animalCode ->
                showAnimalList = false
                qrInitialAnimalCode = animalCode
                showQrScanner = true
            },
        )
        return
    }

    val detailStudy = remember(studiesState, activeStudyDetailId) {
        val list = (studiesState as? UiState.Success)?.data.orEmpty()
        list.firstOrNull { it.id == activeStudyDetailId }
    }

    if (detailStudy != null) {
        val animals = (animalsState as? UiState.Success)?.data.orEmpty()
        val inLife = (inLifeState as? UiState.Success)?.data.orEmpty()
        StudyDetailScreen(
            study = detailStudy,
            animals = animals,
            inLifeRecords = inLife,
            operatorName = activeOperatorName,
            operatorId = currentUserId,
            expectedUsernameHint = expectedESignUsername,
            needsPasswordSetup = needsESignPasswordSetup,
            onAuthenticateESign = viewModel::authenticateESignCredential,
            onBack = { activeStudyDetailId = null },
            onOpenAnimalEntry = {
                animalEntryPreselectedStudyId = detailStudy.id
                showAnimalEntry = true
            },
            onUpdateAnimalStatus = viewModel::updateAnimalStatus,
            onTransitionStudyStatus = viewModel::transitionStudyStatus,
            onSignOffStudy = viewModel::signOffStudy,
            onJumpToInLife = { studyId ->
                inLifePreselectedStudyId = studyId
                activeStudyDetailId = null
                currentTab = LimsTab.IN_LIFE
            },
            onManageGroups = {
                groupingPreselectedStudyId = detailStudy.id
                showAnimalGrouping = true
            },
        )
        return
    }

    val tabLabel: (LimsTab) -> String = { tab ->
        when (tab) {
            LimsTab.WORKBENCH -> strings.tabWorkbench
            LimsTab.STUDIES -> strings.tabStudies
            LimsTab.IN_LIFE -> strings.tabInLife
            LimsTab.LABS -> strings.tabLabs
            LimsTab.AUDIT -> strings.tabAudit
        }
    }

    val orgTitleDisplay = activeOrg?.name?.takeIf { it.isNotBlank() }
        ?: activeProfile?.activeOrgName?.takeIf { it.isNotBlank() }
        ?: strings.orgNoOrgTitle
    val scalePct = (uiScale * 100f).roundToInt()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (spec.navChrome == NavChromeType.BOTTOM_BAR) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    LimsTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        val label = tabLabel(tab)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = label,
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier.testTag(tab.testTag),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
        ) {
            when (spec.navChrome) {
                NavChromeType.BOTTOM_BAR -> Unit
                NavChromeType.NAV_RAIL -> {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.navigationBarsPadding(),
                    ) {
                        Spacer(Modifier.height(6.dp))
                        LimsTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val label = tabLabel(tab)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        NavigationRailItem(
                            selected = false,
                            onClick = { showOrgManagement = true },
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Business,
                                    contentDescription = strings.navOrgShort,
                                )
                            },
                            label = { Text(strings.navOrgShort, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("nav_org"),
                        )
                        IconButton(
                            onClick = { showDisplayScaleDialog = true },
                            modifier = Modifier
                                .padding(bottom = 8.dp)
                                .testTag("open_display_spec_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AspectRatio,
                                contentDescription = strings.displaySpecOpenBtn,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                NavChromeType.IPAD_SIDEBAR -> {
                    val sidebarWidth = if (spec.screenWidthDp >= 1050.dp) 232.dp else 188.dp
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .width(sidebarWidth)
                            .fillMaxHeight()
                            .navigationBarsPadding()
                            .testTag("ipad_sidebar_drawer"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Text(
                                    text = "PreClin LIMS",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = strings.layoutTierLabel(spec.widthTier),
                                    style = LabMonoTextStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Surface(
                                onClick = { showOrgManagement = true },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_org_console_button"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Business,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = orgTitleDisplay,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.AdminPanelSettings,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = strings.orgRoleLabel(activeOrgRole),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }

                            HorizontalDivider()

                            LimsTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                val label = tabLabel(tab)
                                NavigationDrawerItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }

                            NavigationDrawerItem(
                                selected = false,
                                onClick = { showOrgManagement = true },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Filled.Business,
                                        contentDescription = strings.navOrgShort,
                                    )
                                },
                                label = { Text(strings.navOrgShort, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("nav_org"),
                            )

                            Spacer(Modifier.weight(1f))
                            HorizontalDivider()

                            Surface(
                                onClick = { showDisplayScaleDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_display_spec_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.AspectRatio,
                                            contentDescription = strings.displaySpecOpenBtn,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = strings.displaySpecOpenBtn,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                        )
                                    }
                                    Text(
                                        text = "$scalePct%",
                                        style = LabMonoTextStyle,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
            ) {
                if (spec.navChrome == NavChromeType.BOTTOM_BAR) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .clickable { showOrgManagement = true }
                                    .testTag("open_org_console_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Business,
                                        contentDescription = strings.orgConsoleTitle,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "$orgTitleDisplay · ${strings.orgRoleLabel(activeOrgRole)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                onClick = { showDisplayScaleDialog = true },
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.testTag("open_display_spec_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AspectRatio,
                                        contentDescription = strings.displaySpecOpenBtn,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "$scalePct%",
                                        style = LabMonoTextStyle,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }

                if (isDemoMode) {
                    val bannerText = if (registeredAccount != null) {
                        String.format(
                            java.util.Locale.US,
                            strings.authLocalAccountBannerFmt,
                            registeredAccount.displayName,
                            orgTitleDisplay,
                            strings.orgRoleLabel(activeOrgRole),
                        )
                    } else {
                        strings.demoBannerText
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = bannerText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = onExitDemo,
                                modifier = Modifier.testTag("switch_google_login_button"),
                            ) {
                                Text(strings.switchToGoogle)
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    when (currentTab) {
                        LimsTab.WORKBENCH -> DashboardScreen(
                            profileState = profileState,
                            studiesState = studiesState,
                            animalsState = animalsState,
                            inLifeState = inLifeState,
                            auditLogsState = auditLogsState,
                            metrics = metrics,
                            isMutating = isMutating,
                            onLoadDemoStudy = viewModel::loadStandardGlpDemoStudy,
                            onNavigateToStudies = { currentTab = LimsTab.STUDIES },
                            onOpenStudyDetail = { studyId -> activeStudyDetailId = studyId },
                            onNavigateToInLife = { currentTab = LimsTab.IN_LIFE },
                            onNavigateToClinPath = { currentTab = LimsTab.LABS },
                            onNavigateToAudit = { currentTab = LimsTab.AUDIT },
                            onNavigateToGrouping = {
                                groupingPreselectedStudyId = (studiesState as? UiState.Success)?.data?.firstOrNull()?.id
                                showAnimalGrouping = true
                            },
                            onNavigateToAnimalEntry = {
                                animalEntryPreselectedStudyId = (studiesState as? UiState.Success)?.data?.firstOrNull()?.id
                                showAnimalEntry = true
                            },
                            onNavigateToAnimalList = {
                                showAnimalList = true
                            },
                            onNavigateToVivarium3D = {
                                showVivarium3D = true
                            },
                            onNavigateToSummaryAnalytics = {
                                showSummaryAnalytics = true
                            },
                            onNavigateToClinPathEntry = {
                                clinPathPreselectedStudyId = (studiesState as? UiState.Success)?.data?.firstOrNull()?.id
                                clinPathPreselectedAnimalId = null
                                showClinPathEntry = true
                            },
                            onNavigateToUserManual = {
                                showUserManual = true
                            },
                            studyOverviewState = studyOverviewState,
                            onNavigateToGroupingForStudy = { studyId ->
                                groupingPreselectedStudyId = studyId
                                showAnimalGrouping = true
                            },
                            onNavigateToQrScanner = {
                                qrInitialAnimalCode = null
                                showQrScanner = true
                            },
                            activeOrganization = activeOrg,
                            activeOrgRole = activeOrgRole,
                            onNavigateToOrgManagement = { showOrgManagement = true },
                        )

                        LimsTab.STUDIES -> StudiesScreen(
                            studiesState = studiesState,
                            animalsState = animalsState,
                            isMutating = isMutating,
                            onCreateStudy = viewModel::createStudy,
                            onOpenStudyDetail = { studyId -> activeStudyDetailId = studyId },
                            onOpenGrouping = { studyId ->
                                groupingPreselectedStudyId = studyId
                                showAnimalGrouping = true
                            },
                            onOpenAnimalEntry = { studyId ->
                                animalEntryPreselectedStudyId = studyId
                                showAnimalEntry = true
                            },
                        )

                        LimsTab.IN_LIFE -> InLifeScreen(
                            studiesState = studiesState,
                            animalsState = animalsState,
                            inLifeState = inLifeState,
                            preselectedStudyId = inLifePreselectedStudyId,
                            isMutating = isMutating,
                            operatorName = activeOperatorName,
                            operatorId = currentUserId,
                            expectedUsernameHint = expectedESignUsername,
                            needsPasswordSetup = needsESignPasswordSetup,
                            onAuthenticateESign = viewModel::authenticateESignCredential,
                            onCaptureWeight = viewModel::captureBodyWeight,
                            onCaptureDailyVitals = viewModel::captureDailyVitals,
                            onCaptureObservation = viewModel::captureClinicalObservation,
                            onCaptureDosing = viewModel::captureDosingExecution,
                            onCaptureFeeding = viewModel::captureFeeding,
                            onUpdateRecord = viewModel::updateInLifeRecord,
                            onSignOffRecord = viewModel::signOffInLifeRecord,
                            onGoToStudies = { currentTab = LimsTab.STUDIES },
                        )

                        LimsTab.LABS -> {
                            LabsAndPharmacyScreen(
                                studiesState = studiesState,
                                animalsState = animalsState,
                                clinPathState = clinPathState,
                                testArticlesState = testArticlesState,
                                inLifeRecords = (inLifeState as? UiState.Success)?.data.orEmpty(),
                                isMutating = isMutating,
                                operatorName = activeOperatorName,
                                operatorId = currentUserId,
                                expectedUsernameHint = expectedESignUsername,
                                needsPasswordSetup = needsESignPasswordSetup,
                                onAuthenticateESign = viewModel::authenticateESignCredential,
                                onCreateSample = { st, an, code, matrix, panel, day, wbc, rbc, hgb, plt, alt, ast, bun, crea, notes, eSign ->
                                    viewModel.createClinPathSample(
                                        study = st,
                                        animal = an,
                                        sampleCode = code,
                                        matrix = matrix,
                                        panel = panel,
                                        studyDay = day,
                                        wbc = wbc,
                                        rbc = rbc,
                                        hgb = hgb,
                                        plt = plt,
                                        alt = alt,
                                        ast = ast,
                                        bun = bun,
                                        crea = crea,
                                        notes = notes,
                                        eSign = eSign,
                                    )
                                },
                                onUpdateSample = viewModel::updateClinPathSample,
                                onSignOffSample = viewModel::signOffClinPathSample,
                                onCreateTestArticle = viewModel::createTestArticle,
                                onDispenseTestArticle = viewModel::dispenseTestArticle,
                                onDispenseTestArticleSigned = viewModel::dispenseTestArticle,
                                onOpenSummaryAnalytics = { showSummaryAnalytics = true },
                                onOpenClinPathEntry = {
                                    clinPathPreselectedStudyId = (studiesState as? UiState.Success)?.data?.firstOrNull()?.id
                                    clinPathPreselectedAnimalId = null
                                    showClinPathEntry = true
                                },
                                onReportExportFeedback = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                            )
                        }

                        LimsTab.AUDIT -> AuditScreen(
                            profileState = profileState,
                            studiesState = studiesState,
                            auditLogsState = auditLogsState,
                            themeMode = themeMode,
                            onThemeModeChange = onThemeModeChange,
                            language = language,
                            onLanguageChange = onLanguageChange,
                            expectedUsernameHint = expectedESignUsername,
                            needsPasswordSetup = needsESignPasswordSetup,
                            onAuthenticateESign = viewModel::authenticateESignCredential,
                            onUpdateProfileRole = viewModel::updateProfileRole,
                            onSignOffStudy = viewModel::signOffStudy,
                            onSignOut = {
                                if (isDemoMode) {
                                    onExitDemo()
                                } else {
                                    signOutUser(credentialManager, scope)
                                }
                            },
                            onOpenManual = { showUserManual = true },
                            activeOrganization = activeOrg,
                            activeOrgRole = activeOrgRole,
                            onNavigateToOrgManagement = { showOrgManagement = true },
                            viewportPreset = viewportPreset,
                            onViewportPresetChange = onViewportPresetChange,
                            uiScale = uiScale,
                            onUiScaleChange = onUiScaleChange,
                            orientationMode = orientationMode,
                            onOrientationModeChange = onOrientationModeChange,
                        )
                    }
                }
            }
        }
    }
}

