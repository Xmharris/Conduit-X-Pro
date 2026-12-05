package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.BuildConfig
import com.example.R
import com.example.data.BugReportRepository
import com.example.data.GoogleSignInOutcome
import com.example.data.attemptAutoSignIn
import com.example.data.authStateFlow
import com.example.data.findActivity
import com.example.data.isReleaseAdmin
import com.example.data.signInWithGoogleInteractive
import com.example.data.signOutTester
import com.example.model.BugCategory
import com.example.model.BugSeverity
import com.example.model.DeviceDiagnostics
import com.example.ui.theme.ConduitCyan
import com.example.ui.theme.ElectricAmber
import com.example.ui.theme.PrecisionEmerald
import com.example.ui.viewmodel.BugReportViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BugReportPortalScreen(
    activeTabName: String,
    isDarkTheme: Boolean,
    onBack: () -> Unit,
    auth: FirebaseAuth = Firebase.auth
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val diagnostics = remember(activeTabName, isDarkTheme) {
        DeviceDiagnostics.capture(activeTab = activeTabName, isDarkTheme = isDarkTheme)
    }

    LaunchedEffect(Unit) {
        val activity = context.findActivity()
        if (activity != null && auth.currentUser == null) {
            attemptAutoSignIn(activity = activity, auth = auth)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("bug_portal_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.bug_portal_back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                title = {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.bug_portal_title).uppercase(),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            )
                            PortalBadge(
                                text = "v${BuildConfig.VERSION_NAME}",
                                accent = ElectricAmber
                            )
                        }
                        Text(
                            text = "YOUCONDUIT • RELEASE QA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 9.sp,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }
                },
                actions = {
                    if (currentUser != null) {
                        IconButton(
                            onClick = {
                                scope.launch { signOutTester(context = context, auth = auth) }
                            },
                            modifier = Modifier.testTag("bug_portal_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = stringResource(R.string.bug_portal_sign_out),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val signedInUser = currentUser
            if (signedInUser == null) {
                TesterAuthGate(
                    auth = auth,
                    diagnostics = diagnostics
                )
            } else {
                key(signedInUser.uid) {
                    AuthenticatedPortalContent(
                        user = signedInUser,
                        diagnostics = diagnostics
                    )
                }
            }
        }
    }
}

@Composable
private fun TesterAuthGate(
    auth: FirebaseAuth,
    diagnostics: DeviceDiagnostics
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showAssetsPreview by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.youconduit_feature_graphic_1796453263930),
            contentDescription = "YouConduit release banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(8.dp))
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.BugReport,
                        contentDescription = null,
                        tint = ElectricAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.bug_portal_sign_in_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = stringResource(R.string.bug_portal_sign_in_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )

                DiagnosticsStrip(diagnostics = diagnostics)

                authError?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Button(
                    onClick = {
                        val activity = context.findActivity()
                        if (activity == null) {
                            authError = "Unable to resolve active screen for Google Sign-In."
                            return@Button
                        }
                        scope.launch {
                            isSigningIn = true
                            authError = null
                            when (val outcome = signInWithGoogleInteractive(activity, auth)) {
                                is GoogleSignInOutcome.Success -> Unit
                                is GoogleSignInOutcome.Cancelled -> Unit
                                is GoogleSignInOutcome.Error -> authError = outcome.message
                            }
                            isSigningIn = false
                        }
                    },
                    enabled = !isSigningIn,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = stringResource(R.string.bug_portal_sign_in_button),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        OutlinedButton(
            onClick = { showAssetsPreview = !showAssetsPreview },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("toggle_release_assets_preview")
        ) {
            Text(
                text = if (showAssetsPreview) "Hide Play Store Release Assets" else "Inspect Play Store Release Assets",
                fontWeight = FontWeight.Medium
            )
        }

        if (showAssetsPreview) {
            ReleaseAssetsGallery()
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun AuthenticatedPortalContent(
    user: FirebaseUser,
    diagnostics: DeviceDiagnostics
) {
    val isAdmin = remember(user.uid, user.email, user.isEmailVerified) { isReleaseAdmin(user) }
    val viewModel: BugReportViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                BugReportViewModel(
                    repository = BugReportRepository(db),
                    currentUserId = user.uid,
                    isAdmin = isAdmin
                )
            }
        }
    )

    val reportsState by viewModel.reportsState.collectAsStateWithLifecycle()
    val actionState by viewModel.actionState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabLabels = listOf(
        stringResource(R.string.bug_portal_tab_submit),
        stringResource(R.string.bug_portal_tab_reports),
        stringResource(R.string.bug_portal_tab_assets)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Tester Identity Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.displayName?.takeIf { it.isNotBlank() } ?: "Release Tester",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = user.email.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isAdmin) {
                    PortalBadge(
                        text = stringResource(R.string.bug_portal_admin_badge),
                        accent = PrecisionEmerald
                    )
                } else {
                    PortalBadge(text = "TESTER", accent = ConduitCyan)
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        ) {
            tabLabels.forEachIndexed { index, label ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    modifier = Modifier.testTag("bug_portal_tab_$index")
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            actionState.feedbackMessage?.let { msg ->
                val accent = if (actionState.isError) MaterialTheme.colorScheme.error else PrecisionEmerald
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { viewModel.clearFeedback() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Dismiss notification",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> SubmitBugForm(
                    diagnostics = diagnostics,
                    isSubmitting = actionState.isSubmitting,
                    onSubmit = { title, desc, steps, category, severity, hasAttachment, clearForm ->
                        viewModel.submitBugReport(
                            title = title,
                            description = desc,
                            stepsToReproduce = steps,
                            category = category,
                            severity = severity,
                            diagnostics = diagnostics,
                            attachmentAttached = hasAttachment,
                            onSuccess = {
                                clearForm()
                                selectedTab = 1
                            }
                        )
                    }
                )

                1 -> BugTicketsSection(
                    reportsState = reportsState,
                    isAdmin = isAdmin,
                    currentUserId = user.uid,
                    onShare = { report ->
                        shareBugReportPackage(
                            context = context,
                            subject = "YouConduit Bug [${report.severityEnum().label}]: ${report.title}",
                            body = report.toShareableSummary()
                        )
                    },
                    onDelete = { reportId -> viewModel.deleteBugReport(reportId) },
                    onTriage = { reportId, status, note ->
                        viewModel.triageBugReport(reportId, status, note)
                    }
                )

                else -> ReleaseAssetsGallery()
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubmitBugForm(
    diagnostics: DeviceDiagnostics,
    isSubmitting: Boolean,
    onSubmit: (
        title: String,
        description: String,
        steps: String,
        category: BugCategory,
        severity: BugSeverity,
        hasAttachment: Boolean,
        clearForm: () -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(BugCategory.BENDING_CALC) }
    var severity by remember { mutableStateOf(BugSeverity.MEDIUM) }
    var screenshotUri by remember { mutableStateOf<Uri?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            screenshotUri = uri
        }
    }

    DiagnosticsStrip(diagnostics = diagnostics)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "ISSUE CLASSIFICATION",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = ElectricAmber,
                    fontWeight = FontWeight.Bold
                )
            )

            Text(
                text = "Severity",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BugSeverity.entries.forEach { sev ->
                    FilterChip(
                        selected = severity == sev,
                        onClick = { severity = sev },
                        label = { Text(sev.label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("severity_chip_${sev.code}")
                    )
                }
            }

            Text(
                text = "Category",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BugCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ConduitCyan.copy(alpha = 0.16f),
                            selectedLabelColor = ConduitCyan
                        ),
                        modifier = Modifier.testTag("category_chip_${cat.code}")
                    )
                }
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "BUG DETAILS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = ConduitCyan,
                    fontWeight = FontWeight.Bold
                )
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    if (it.length <= 120) title = it
                    validationError = null
                },
                label = { Text("Summary (3–120 chars)") },
                placeholder = { Text("e.g., 4-point saddle mark rounds off on 1-1/4\" IMC") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bug_title_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = {
                    if (it.length <= 2000) description = it
                    validationError = null
                },
                label = { Text("Expected vs Observed Behavior") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bug_description_input")
            )

            OutlinedTextField(
                value = steps,
                onValueChange = { if (it.length <= 2000) steps = it },
                label = { Text("Steps to Reproduce (Optional)") },
                placeholder = { Text("1. Select EMT 3/4\"\n2. Open Offset tab\n3. Enter rise 4.5") },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bug_steps_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("bug_attach_screenshot_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (screenshotUri != null) "Screenshot Ready" else stringResource(R.string.bug_portal_attach_screenshot),
                        fontSize = 12.sp
                    )
                }

                if (screenshotUri != null) {
                    IconButton(
                        onClick = { screenshotUri = null },
                        modifier = Modifier.testTag("bug_remove_screenshot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.bug_portal_remove_screenshot),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            validationError?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanDesc = description.trim()
                    when {
                        cleanTitle.length < 3 -> validationError = "Enter a summary of at least 3 characters."
                        cleanDesc.length < 5 -> validationError = "Enter a description of at least 5 characters."
                        else -> {
                            validationError = null
                            onSubmit(
                                cleanTitle,
                                cleanDesc,
                                steps.trim(),
                                category,
                                severity,
                                screenshotUri != null
                            ) {
                                title = ""
                                description = ""
                                steps = ""
                                screenshotUri = null
                            }
                        }
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_bug_report_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = stringResource(R.string.bug_portal_submit_button),
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = {
                    val draftSummary = buildString {
                        appendLine("YOUCONDUIT — DIAGNOSTIC PACKAGE")
                        appendLine("Release: v${diagnostics.releaseVersion} (Build ${diagnostics.versionCode})")
                        appendLine("Device: ${diagnostics.deviceModel} • ${diagnostics.androidVersion}")
                        appendLine("Context: ${diagnostics.activeTab} • ${diagnostics.themeMode}")
                        appendLine("Category: ${category.label} | Severity: ${severity.label}")
                        if (title.isNotBlank()) appendLine("Summary: ${title.trim()}")
                        if (description.isNotBlank()) appendLine("\nDetails:\n${description.trim()}")
                        if (steps.isNotBlank()) appendLine("\nRepro Steps:\n${steps.trim()}")
                    }
                    shareBugReportPackage(
                        context = context,
                        subject = "YouConduit v${diagnostics.releaseVersion} Diagnostic Report",
                        body = draftSummary,
                        screenshotUri = screenshotUri
                    )
                },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_diagnostic_package_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.bug_portal_share_diag),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun DiagnosticsStrip(diagnostics: DeviceDiagnostics) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "AUTO-CAPTURED RELEASE DIAGNOSTICS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.6.sp
                )
            )
            Text(
                text = "YouConduit v${diagnostics.releaseVersion} (Build ${diagnostics.versionCode}) • ${diagnostics.deviceModel}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${diagnostics.androidVersion} • Tab: ${diagnostics.activeTab} • Theme: ${diagnostics.themeMode}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
