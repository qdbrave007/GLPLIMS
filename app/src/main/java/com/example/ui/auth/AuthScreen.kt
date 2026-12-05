package com.example.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.model.GlpESignCredentialHelper
import com.example.data.model.OrgCodeHelper
import com.example.data.model.OrgPlanTier
import com.example.ui.adaptive.LocalAdaptiveSpec
import com.example.ui.components.AppearanceSettingsCard
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppPreferences
import com.example.ui.i18n.AppThemeMode
import com.example.ui.i18n.LocalRegisteredAccount
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.ScreenOrientationMode
import com.example.ui.i18n.ViewportPreset
import com.example.ui.theme.LabSemanticColors

private enum class AuthPortalTab { SIGN_IN, REGISTER }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onDemoSignIn: () -> Unit,
    onAuthSuccess: () -> Unit,
    viewportPreset: ViewportPreset = ViewportPreset.AUTO,
    onViewportPresetChange: (ViewportPreset) -> Unit = {},
    uiScale: Float = 1.0f,
    onUiScaleChange: (Float) -> Unit = {},
    orientationMode: ScreenOrientationMode = ScreenOrientationMode.AUTO,
    onOrientationModeChange: ((ScreenOrientationMode) -> Unit)? = null,
    onLocalAccountSignIn: (LocalRegisteredAccount) -> Unit = {},
) {
    val strings = LocalStrings.current
    val spec = LocalAdaptiveSpec.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appPrefs = remember(context) { AppPreferences(context) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var activeTab by remember { mutableStateOf(AuthPortalTab.SIGN_IN) }
    var savedAccounts by remember { mutableStateOf(appPrefs.loadLocalAccounts()) }

    var demoUsername by remember { mutableStateOf("demo") }
    var demoPassword by remember { mutableStateOf("demo") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Self-service Commercial Registration fields
    var regDisplayName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regUsername by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regPasswordVisible by remember { mutableStateOf(false) }
    var regJobTitle by remember { mutableStateOf("") }
    var regDepartment by remember { mutableStateOf("") }
    var orgProvisionCreate by remember { mutableStateOf(true) }
    var regOrgName by remember { mutableStateOf("") }
    var regOrgCode by remember { mutableStateOf("") }
    var regPlanTier by remember { mutableStateOf(OrgPlanTier.PRO_GLP) }
    var regInviteCode by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var isCheckingAutoSignIn by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingAutoSignIn = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingAutoSignIn = false
            },
            scope = scope,
        )
    }

    val heroHeaderBlock: @Composable (Modifier) -> Unit = { mod ->
        Box(modifier = mod) {
            Image(
                painter = painterResource(id = R.drawable.img_lab_hero_1794927632975),
                contentDescription = strings.heroImageCd,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                LabSemanticColors.HeroDeepBg.copy(alpha = 0.42f),
                                LabSemanticColors.HeroDeepBg.copy(alpha = 0.94f),
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.Bottom,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = Color(0xFF22D3EE),
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "GLP · 21 CFR PART 11 · MULTI-TENANT",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFCCFBF1),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "PreClin LIMS",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = strings.appTagline,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFCBD5E1),
                )
            }
        }
    }

    val appearanceCardBlock: @Composable () -> Unit = {
        AppearanceSettingsCard(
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

    val authWorkflowBlock: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }

            // Tab Switcher: Sign In vs Self-Service Commercial Account Registration
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = activeTab == AuthPortalTab.SIGN_IN,
                    onClick = {
                        activeTab = AuthPortalTab.SIGN_IN
                        errorMessage = null
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    label = {
                        Text(
                            text = strings.authTabSignIn,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier.testTag("auth_tab_signin"),
                )
                SegmentedButton(
                    selected = activeTab == AuthPortalTab.REGISTER,
                    onClick = {
                        activeTab = AuthPortalTab.REGISTER
                        errorMessage = null
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    label = {
                        Text(
                            text = strings.authTabRegister,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier.testTag("auth_tab_register"),
                )
            }

            if (activeTab == AuthPortalTab.SIGN_IN) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
                            Text(
                                text = strings.demoLoginTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = strings.demoDefaultBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Text(
                            text = strings.authDemoOrLocalHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        if (savedAccounts.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = strings.authSavedAccountsLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    savedAccounts.forEach { acc ->
                                        FilterChip(
                                            selected = demoUsername.equals(acc.username, ignoreCase = true) ||
                                                demoUsername.equals(acc.email, ignoreCase = true),
                                            onClick = {
                                                demoUsername = acc.username
                                                demoPassword = ""
                                                errorMessage = null
                                            },
                                            label = {
                                                Text(
                                                    text = "${acc.displayName} (${acc.username})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                )
                                            },
                                            modifier = Modifier.testTag("saved_acct_chip_${acc.username}"),
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = demoUsername,
                                onValueChange = {
                                    demoUsername = it
                                    errorMessage = null
                                },
                                label = { Text(strings.usernameLabel) },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("demo_username_input"),
                            )
                            OutlinedTextField(
                                value = demoPassword,
                                onValueChange = {
                                    demoPassword = it
                                    errorMessage = null
                                },
                                label = { Text(strings.passwordLabel) },
                                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = if (passwordVisible) strings.hidePassword else strings.showPassword,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("demo_password_input"),
                            )
                        }

                        Button(
                            onClick = {
                                val cleanInput = demoUsername.trim()
                                if (cleanInput == "demo" && demoPassword == "demo") {
                                    errorMessage = null
                                    onDemoSignIn()
                                } else {
                                    val matchedAcct = savedAccounts.firstOrNull {
                                        it.username.equals(cleanInput, ignoreCase = true) ||
                                            (it.email.isNotBlank() && it.email.equals(cleanInput, ignoreCase = true))
                                    }
                                    if (matchedAcct != null && GlpESignCredentialHelper.verifyPassword(
                                            password = demoPassword,
                                            saltHex = matchedAcct.passwordSalt,
                                            expectedHashHex = matchedAcct.passwordHash,
                                        )
                                    ) {
                                        errorMessage = null
                                        onLocalAccountSignIn(matchedAcct)
                                    } else {
                                        errorMessage = strings.demoInvalidCreds
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("demo_sign_in_button"),
                        ) {
                            Text(
                                text = strings.demoSignInBtn,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            } else {
                // Self-Service Commercial Account & Organization Registration Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = strings.authRegisterTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = strings.authRegisterSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = regDisplayName,
                                onValueChange = {
                                    regDisplayName = it
                                    errorMessage = null
                                },
                                label = { Text(strings.displayNameLabel) },
                                leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("register_display_name_input"),
                            )
                            OutlinedTextField(
                                value = regEmail,
                                onValueChange = {
                                    regEmail = it
                                    errorMessage = null
                                },
                                label = { Text(strings.authEmailLabel) },
                                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("register_email_input"),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = regUsername,
                                onValueChange = {
                                    regUsername = it
                                    errorMessage = null
                                },
                                label = { Text(strings.usernameLabel) },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("register_username_input"),
                            )
                            OutlinedTextField(
                                value = regPassword,
                                onValueChange = {
                                    regPassword = it
                                    errorMessage = null
                                },
                                label = { Text(strings.passwordLabel) },
                                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                trailingIcon = {
                                    IconButton(onClick = { regPasswordVisible = !regPasswordVisible }) {
                                        Icon(
                                            imageVector = if (regPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = if (regPasswordVisible) strings.hidePassword else strings.showPassword,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                },
                                visualTransformation = if (regPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("register_password_input"),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = regJobTitle,
                                onValueChange = { regJobTitle = it },
                                label = { Text(strings.authJobTitleLabel) },
                                leadingIcon = { Icon(Icons.Filled.Work, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("register_job_title_input"),
                            )
                            OutlinedTextField(
                                value = regDepartment,
                                onValueChange = { regDepartment = it },
                                label = { Text(strings.authDeptLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("register_dept_input"),
                            )
                        }

                        HorizontalDivider()

                        Text(
                            text = strings.authOrgSetupTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = orgProvisionCreate,
                                onClick = { orgProvisionCreate = true },
                                leadingIcon = { Icon(Icons.Filled.AddBusiness, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(strings.authOrgCreateOption) },
                                modifier = Modifier.testTag("auth_org_create_chip"),
                            )
                            FilterChip(
                                selected = !orgProvisionCreate,
                                onClick = { orgProvisionCreate = false },
                                leadingIcon = { Icon(Icons.Filled.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(strings.authOrgJoinOption) },
                                modifier = Modifier.testTag("auth_org_join_chip"),
                            )
                        }

                        if (orgProvisionCreate) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = regOrgName,
                                    onValueChange = {
                                        regOrgName = it
                                        errorMessage = null
                                    },
                                    label = { Text(strings.authOrgNameLabel) },
                                    leadingIcon = { Icon(Icons.Filled.Business, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .testTag("auth_org_name_input"),
                                )
                                OutlinedTextField(
                                    value = regOrgCode,
                                    onValueChange = { regOrgCode = it.uppercase() },
                                    label = { Text(strings.authOrgCodeLabel) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("auth_org_code_input"),
                                )
                            }
                            Text(
                                text = strings.authOrgPlanLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                OrgPlanTier.entries.forEach { tier ->
                                    FilterChip(
                                        selected = regPlanTier == tier,
                                        onClick = { regPlanTier = tier },
                                        label = { Text(strings.orgPlanLabel(tier), style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("auth_plan_${tier.code}"),
                                    )
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = regInviteCode,
                                onValueChange = {
                                    regInviteCode = it.uppercase()
                                    errorMessage = null
                                },
                                label = { Text(strings.authInviteCodeLabel) },
                                placeholder = { Text("PRECLIN-2026") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_invite_code_input"),
                            )
                        }

                        Button(
                            onClick = {
                                val cleanName = regDisplayName.trim()
                                val cleanEmail = regEmail.trim()
                                val cleanUser = regUsername.trim()
                                if (cleanName.isBlank() || cleanEmail.isBlank() || cleanUser.isBlank()) {
                                    errorMessage = strings.authRegisterErrFields
                                    return@Button
                                }
                                if (regPassword.length < 4) {
                                    errorMessage = strings.authRegisterErrPasswordShort
                                    return@Button
                                }
                                if (orgProvisionCreate && regOrgName.trim().isBlank()) {
                                    errorMessage = strings.authRegisterErrFields
                                    return@Button
                                }
                                if (!orgProvisionCreate && regInviteCode.trim().isBlank()) {
                                    errorMessage = strings.authRegisterErrInviteBlank
                                    return@Button
                                }
                                val duplicate = savedAccounts.any {
                                    it.username.equals(cleanUser, ignoreCase = true) ||
                                        it.email.equals(cleanEmail, ignoreCase = true)
                                } || cleanUser.equals("demo", ignoreCase = true)
                                if (duplicate) {
                                    errorMessage = strings.authRegisterErrDuplicateUser
                                    return@Button
                                }

                                val salt = GlpESignCredentialHelper.generateSaltHex()
                                val hash = GlpESignCredentialHelper.hashPassword(regPassword, salt)
                                val newAccount = LocalRegisteredAccount(
                                    userId = appPrefs.nextLocalUserId(),
                                    username = cleanUser,
                                    email = cleanEmail,
                                    displayName = cleanName,
                                    jobTitle = regJobTitle.trim().ifBlank { strings.defaultRole },
                                    department = regDepartment.trim().ifBlank { strings.defaultDept },
                                    passwordSalt = salt,
                                    passwordHash = hash,
                                    defaultOrgName = if (orgProvisionCreate) regOrgName.trim() else "",
                                    defaultOrgCode = if (orgProvisionCreate) {
                                        OrgCodeHelper.normalizeOrgCode(regOrgCode.ifBlank { regOrgName.trim().take(8) })
                                    } else "",
                                    defaultPlanTier = regPlanTier.code,
                                    joinInviteCode = if (!orgProvisionCreate) regInviteCode.trim().uppercase() else "",
                                    createdAtEpochMs = System.currentTimeMillis(),
                                )
                                appPrefs.saveLocalAccount(newAccount)
                                savedAccounts = appPrefs.loadLocalAccounts()
                                errorMessage = null
                                onLocalAccountSignIn(newAccount)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("auth_register_submit_button"),
                        ) {
                            Text(
                                text = strings.authRegisterSubmitBtn,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }

            // Divider
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text(
                    text = strings.orCloudDivider,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            // Google Sign-In Button (Cloud Firestore Persistence)
            OutlinedButton(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        },
                    )
                },
                enabled = !isLoading && !isCheckingAutoSignIn,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("google_sign_in_button"),
            ) {
                if (isLoading || isCheckingAutoSignIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isCheckingAutoSignIn) strings.checkingGoogleSession else strings.openingGoogleAuth,
                        style = MaterialTheme.typography.labelLarge,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.googleSignInBtn,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }

            Text(
                text = strings.authSecurityFooter,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        if (spec.canShowSideBySideAuth) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    heroHeaderBlock(
                        Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                    )
                    Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                        appearanceCardBlock()
                    }
                    Spacer(Modifier.height(12.dp))
                }
                Column(
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                ) {
                    authWorkflowBlock()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding(),
            ) {
                heroHeaderBlock(
                    Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    appearanceCardBlock()
                    authWorkflowBlock()
                }
            }
        }
    }
}

