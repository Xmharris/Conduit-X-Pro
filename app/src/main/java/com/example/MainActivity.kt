package com.example

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDatabase
import com.example.ui.screens.*
import com.example.ui.theme.*

enum class AppTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    BENDING("Bending", Icons.Filled.Straighten, Icons.Outlined.Straighten, "tab_bending"),
    PANEL_COLORS("Panels", Icons.Filled.Palette, Icons.Outlined.Palette, "tab_panel_colors"),
    PULLING("Pulling", Icons.Filled.LinearScale, Icons.Outlined.LinearScale, "tab_pulling"),
    PROJECTS("Projects", Icons.Filled.ContentPaste, Icons.Outlined.ContentPaste, "tab_projects")
}

private const val PREFS_NAME = "youconduit_prefs"
private const val KEY_THEME_OVERRIDE = "theme_override" // "light", "dark", or null

class MainActivity : ComponentActivity() {

    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        database = AppDatabase.getInstance(this)
        enableEdgeToEdge()

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val initialOverride: Boolean? = when (prefs.getString(KEY_THEME_OVERRIDE, null)) {
            "dark" -> true
            "light" -> false
            else -> null
        }

        setContent {
            var userDarkThemeOverride by remember { mutableStateOf(initialOverride) }
            val systemDark = isSystemInDarkTheme()
            val isDark = userDarkThemeOverride ?: systemDark

            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            YouConduitTheme(darkTheme = isDark) {
                MainAppScreen(
                    database = database,
                    isDarkTheme = isDark,
                    onToggleTheme = {
                        val nextDark = !isDark
                        userDarkThemeOverride = nextDark
                        prefs.edit()
                            .putString(KEY_THEME_OVERRIDE, if (nextDark) "dark" else "light")
                            .apply()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    database: AppDatabase,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    var currentTab by remember { mutableStateOf(AppTab.BENDING) }
    var showQuickRefSheet by remember { mutableStateOf(false) }
    var showBugPortal by remember { mutableStateOf(false) }

    if (showBugPortal) {
        BugReportPortalScreen(
            activeTabName = currentTab.title,
            isDarkTheme = isDarkTheme,
            onBack = { showBugPortal = false }
        )
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(4.dp)
                                    .size(16.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "YOUCONDUIT",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "BEND • PANELS • PULLING",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 8.sp,
                                    letterSpacing = 0.5.sp
                                )
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    LightDarkToggle(
                        isDarkTheme = isDarkTheme,
                        onToggle = onToggleTheme,
                        modifier = Modifier.padding(end = 2.dp)
                    )

                    IconButton(
                        onClick = { showBugPortal = true },
                        modifier = Modifier.testTag("action_bug_portal")
                    ) {
                        Icon(
                            Icons.Outlined.BugReport,
                            contentDescription = stringResource(R.string.bug_portal_action),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { showQuickRefSheet = true },
                        modifier = Modifier.testTag("action_quick_ref")
                    ) {
                        Icon(
                            Icons.Outlined.MenuBook,
                            contentDescription = stringResource(R.string.quick_reference),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                windowInsets = WindowInsets.navigationBars,
                tonalElevation = 0.dp
            ) {
                AppTab.values().forEach { tab ->
                    val isSelected = currentTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.title
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag(tab.tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentTab) {
                AppTab.BENDING -> BendingScreen(
                    database = database,
                    onNavigateToProjects = { currentTab = AppTab.PROJECTS }
                )
                AppTab.PANEL_COLORS -> PanelColorsScreen()
                AppTab.PULLING -> PullingNotesScreen()
                AppTab.PROJECTS -> ProjectsScreen(
                    database = database,
                    onNavigateToCalculator = { currentTab = AppTab.BENDING }
                )
            }
        }
    }

    // Modal Bottom Sheet for Contractor Quick Field Reference
    if (showQuickRefSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuickRefSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.outline) }
        ) {
            QuickRefScreen(modifier = Modifier.padding(bottom = 16.dp))
        }
    }
}

@Composable
fun LightDarkToggle(
    isDarkTheme: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val toggleDescription = if (isDarkTheme) {
        stringResource(R.string.theme_toggle_light)
    } else {
        stringResource(R.string.theme_toggle_dark)
    }

    val trackWidth = 62.dp
    val trackHeight = 32.dp
    val thumbSize = 26.dp
    val trackPadding = 3.dp

    val thumbOffset by animateDpAsState(
        targetValue = if (isDarkTheme) trackWidth - thumbSize - trackPadding else trackPadding,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "theme_thumb_offset"
    )

    val lightIconTint by animateColorAsState(
        targetValue = if (!isDarkTheme) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "light_icon_tint"
    )
    val darkIconTint by animateColorAsState(
        targetValue = if (isDarkTheme) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "dark_icon_tint"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = toggleDescription }
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                role = Role.Switch,
                onClick = onToggle
            )
            .testTag("action_toggle_theme"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(trackWidth)
                .height(trackHeight)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
        ) {
            // Sliding active pill indicator
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = thumbOffset)
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )

            // Dual Sun / Moon icons
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = trackPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier.size(thumbSize),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LightMode,
                        contentDescription = null,
                        tint = lightIconTint,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Box(
                    modifier = Modifier.size(thumbSize),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.DarkMode,
                        contentDescription = null,
                        tint = darkIconTint,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
