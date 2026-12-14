package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.ProjectEntity
import com.example.ui.AppViewModel
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AiChatAndStudioScreen
import com.example.ui.screens.AppBuilderScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ContactFounderScreen
import com.example.ui.screens.FounderScreen
import com.example.ui.screens.GeneratedFilesScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SubscriptionsScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.theme.ShahBasitAiTheme

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = viewModel(factory = AppViewModel.Factory)
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ShahBasitAiTheme(darkTheme = isDarkTheme) {
                    ShahBasitAiAppRoot(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShahBasitAiAppRoot(viewModel: AppViewModel) {
    val activeUid by viewModel.activeUid.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val isOwnerVerified by viewModel.isOwnerVerified.collectAsStateWithLifecycle()
    val platformConfig by viewModel.platformConfig.collectAsStateWithLifecycle()
    val userProjects by viewModel.userProjects.collectAsStateWithLifecycle()
    val userFiles by viewModel.userFiles.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val userTickets by viewModel.userTickets.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allProjects by viewModel.allProjects.collectAsStateWithLifecycle()
    val allFiles by viewModel.allFiles.collectAsStateWithLifecycle()
    val allTickets by viewModel.allTickets.collectAsStateWithLifecycle()
    val selectedProjectId by viewModel.selectedProjectId.collectAsStateWithLifecycle()
    val selectedVersions by viewModel.selectedProjectVersions.collectAsStateWithLifecycle()
    val buildProgress by viewModel.buildProgress.collectAsStateWithLifecycle()
    val isBuilding by viewModel.isBuilding.collectAsStateWithLifecycle()
    val isChatSending by viewModel.isChatSending.collectAsStateWithLifecycle()
    val ttsStatus by viewModel.ttsStatus.collectAsStateWithLifecycle()
    val imageResult by viewModel.imageResult.collectAsStateWithLifecycle()
    val isGeneratingImage by viewModel.isGeneratingImage.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val authMessage by viewModel.authMessage.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    var showSplash by remember { mutableStateOf(true) }
    var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    if (showSplash) {
        SplashScreen(onContinue = { showSplash = false })
        return
    }

    if (activeUid.isNullOrBlank() || currentUser == null) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { padding ->
            AuthScreen(
                authError = authError,
                authMessage = authMessage,
                onLogin = viewModel::login,
                onRegister = viewModel::register,
                onRecover = viewModel::recoverPassword,
                onOwnerLogin = viewModel::loginAsOwner,
                onClearFeedback = viewModel::clearAuthFeedback,
                modifier = Modifier.padding(padding)
            )
        }
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "builder"

    val primaryTabs = listOf(
        NavTabItem("builder", stringResource(R.string.nav_builder), Icons.Filled.Build, Icons.Outlined.Build),
        NavTabItem("chat", stringResource(R.string.nav_chat), Icons.Filled.Chat, Icons.Outlined.Chat),
        NavTabItem("projects", stringResource(R.string.nav_projects), Icons.Filled.Apps, Icons.Outlined.Apps),
        NavTabItem("files", stringResource(R.string.nav_files), Icons.Filled.FolderOpen, Icons.Outlined.FolderOpen),
        NavTabItem("more", stringResource(R.string.nav_more), Icons.Filled.GridView, Icons.Outlined.GridView)
    )
    val isPrimaryTab = primaryTabs.any { it.route == currentRoute }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (currentRoute) {
                                "builder" -> "SHAH BASIT AI • اپ‌ساز"
                                "chat" -> "چت، صوت و استودیو تصویر"
                                "projects" -> "پروژه‌های من"
                                "files" -> "فایل‌های تولیدشده"
                                "more" -> "امکانات و پشتیبانی"
                                "account" -> "مدیریت حساب"
                                "subscriptions" -> "اشتراک‌ها"
                                "support" -> "پشتیبانی هوشمند"
                                "founder" -> "معرفی سازنده"
                                "contact_founder" -> "ارتباط با سازنده"
                                "admin_panel" -> "پنل مدیریت مالک"
                                else -> stringResource(R.string.app_name)
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        if (!isPrimaryTab) {
                            IconButton(
                                onClick = { navController.popBackStack() },
                                modifier = Modifier.testTag("top_bar_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(modifier = Modifier.navigationBarsPadding()) {
                        primaryTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo("builder") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        primaryTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo("builder") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "builder",
                    modifier = Modifier.weight(1f)
                ) {
                    composable("builder") {
                        AppBuilderScreen(
                            buildProgress = buildProgress,
                            isBuilding = isBuilding,
                            isPlaceholderAiMode = viewModel.isPlaceholderAiMode,
                            activeEditProject = editingProject,
                            onClearEditProject = { editingProject = null },
                            onStartBuild = { prompt, platform, format, tier, thinking ->
                                viewModel.startAppBuild(
                                    prompt = prompt,
                                    targetPlatform = platform,
                                    outputFormat = format,
                                    modelTier = tier,
                                    highThinking = thinking,
                                    existingProject = editingProject
                                )
                            },
                            onOpenGeneratedFiles = { navController.navigate("files") }
                        )
                    }
                    composable("chat") {
                        AiChatAndStudioScreen(
                            messages = chatMessages,
                            isChatSending = isChatSending,
                            isPlaceholderAiMode = viewModel.isPlaceholderAiMode,
                            ttsStatus = ttsStatus,
                            imageResult = imageResult,
                            isGeneratingImage = isGeneratingImage,
                            onSendChat = viewModel::sendChatMessage,
                            onSendVoiceTurn = viewModel::sendVoiceTurn,
                            onClearChat = viewModel::clearChatHistory,
                            onSpeakText = viewModel::speakTextPreview,
                            onGenerateImage = viewModel::generateImagePreview
                        )
                    }
                    composable("projects") {
                        ProjectsScreen(
                            projects = userProjects,
                            selectedProjectId = selectedProjectId,
                            versions = selectedVersions,
                            onSelectProject = viewModel::selectProject,
                            onContinueProject = { prj ->
                                editingProject = prj
                                navController.navigate("builder")
                            },
                            onRollbackVersion = viewModel::rollbackVersion,
                            onDeleteProject = viewModel::deleteProject,
                            onOpenBuilder = { navController.navigate("builder") },
                            onOpenFilesForProject = { prjId ->
                                viewModel.selectProject(prjId)
                                navController.navigate("files")
                            }
                        )
                    }
                    composable("files") {
                        GeneratedFilesScreen(
                            projects = userProjects,
                            files = userFiles,
                            selectedProjectId = selectedProjectId,
                            onSelectProjectFilter = viewModel::selectProject,
                            onExportProjectZip = viewModel::exportProjectZip
                        )
                    }
                    composable("more") {
                        MoreHubScreen(
                            currentUser = currentUser,
                            isOwnerVerified = isOwnerVerified,
                            isDarkTheme = isDarkTheme,
                            onToggleDarkTheme = viewModel::toggleDarkTheme,
                            onNavigate = { route -> navController.navigate(route) }
                        )
                    }
                    composable("account") {
                        AccountScreen(
                            user = currentUser,
                            projectCount = userProjects.size,
                            fileCount = userFiles.size,
                            isDarkTheme = isDarkTheme,
                            onToggleDarkTheme = viewModel::toggleDarkTheme,
                            onOpenSubscriptions = { navController.navigate("subscriptions") },
                            onLogout = viewModel::logout
                        )
                    }
                    composable("subscriptions") {
                        SubscriptionsScreen(
                            currentPlan = currentUser?.subscriptionPlan ?: "FREE",
                            onSelectPlan = viewModel::selectPlan
                        )
                    }
                    composable("support") {
                        SupportScreen(
                            tickets = userTickets,
                            config = platformConfig,
                            onSubmitTicket = viewModel::submitSupportTicket
                        )
                    }
                    composable("founder") {
                        FounderScreen(config = platformConfig)
                    }
                    composable("contact_founder") {
                        ContactFounderScreen(config = platformConfig)
                    }
                    composable("admin_panel") {
                        AdminPanelScreen(
                            isOwnerVerified = isOwnerVerified,
                            users = allUsers,
                            projects = allProjects,
                            files = allFiles,
                            tickets = allTickets,
                            config = platformConfig,
                            onToggleBlockUser = viewModel::adminSetUserBlocked,
                            onSetUserPlan = viewModel::adminSetUserPlan,
                            onReplyTicket = viewModel::adminReplyTicket,
                            onSaveConfig = viewModel::adminSaveConfig
                        )
                    }
                }
            }
        }
    }
}
