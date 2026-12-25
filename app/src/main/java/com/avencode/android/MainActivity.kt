package com.avencode.android

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.avencode.android.cloud.CloudServerConfig
import com.avencode.android.taskagent.AgyColorScheme
import com.avencode.android.taskagent.AgyPermissionStore
import com.avencode.android.taskagent.AgyReferencePreferences
import com.avencode.android.taskagent.TaskAgentOrchestrator
import com.avencode.android.taskagent.TaskAgentRuntimeBridge
import com.avencode.android.taskagent.liveactivity.AgyLiveActivityRuntime
import com.avencode.android.terminal.VenomBridgeService
import com.avencode.android.ui.screens.AvencodeSetupScreen
import com.avencode.android.ui.screens.TaskAgentSettingsScreen
import com.avencode.android.ui.screens.TasksTabBody
import com.avencode.android.ui.theme.AvencodeTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var orchestrator: TaskAgentOrchestrator
    private var pendingSessionId by mutableStateOf<String?>(null)

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        CloudServerConfig.init(applicationContext)

        orchestrator = TaskAgentRuntimeBridge.orchestrator ?: TaskAgentOrchestrator(
            context = applicationContext,
            fallbackGeminiKeyProvider = { "" },
            isPaidPlanProvider = { true },
            onLiveInspectorMessage = { },
            isByokVerifiedProvider = { false },
            onVerificationChanged = { }
        ).also {
            TaskAgentRuntimeBridge.orchestrator = it
        }

        handleDeepLinkIntent(intent)
        requestNotificationPermissionIfNeeded()

        setContent {
            LaunchedEffect(Unit) {
                AgyReferencePreferences.ensureLoaded(applicationContext)
                if (CloudServerConfig.isConfigured()) {
                    VenomBridgeService.start(applicationContext, keepAlive24x7 = true)
                }
            }
            val colorSchemePref by AgyReferencePreferences.colorSchemeFlow.collectAsStateWithLifecycle()
            val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()
            val darkMode = when (colorSchemePref) {
                AgyColorScheme.LIGHT -> false
                AgyColorScheme.SYSTEM -> isSystemDark
                AgyColorScheme.DARK -> true
            }
            val view = LocalView.current
            SideEffect {
                val window = this@MainActivity.window
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkMode
                controller.isAppearanceLightNavigationBars = !darkMode
            }

            AvencodeTheme(darkMode = darkMode) {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
                    AvencodeRoot(
                        context = applicationContext,
                        orchestrator = orchestrator,
                        pendingSessionId = pendingSessionId,
                        onSessionDeepLinkConsumed = { pendingSessionId = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        val sid = intent?.getStringExtra("com.avencode.android.extra.OPEN_TASK_SESSION_ID")
        if (!sid.isNullOrBlank()) {
            pendingSessionId = sid
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

private enum class AvencodeScreen {
    SETUP,
    STUDIO,
    SETTINGS
}

@Composable
private fun AvencodeRoot(
    context: Context,
    orchestrator: TaskAgentOrchestrator,
    pendingSessionId: String?,
    onSessionDeepLinkConsumed: () -> Unit
) {
    val taskState by orchestrator.uiState.collectAsStateWithLifecycle()
    val cloudState by CloudServerConfig.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var hasEnteredStudio by remember { mutableStateOf(false) }
    var activeScreen by remember {
        mutableStateOf(
            if (cloudState.online) AvencodeScreen.STUDIO else AvencodeScreen.SETUP
        )
    }

    // Automatically enter Studio (Google Sign-In / Chat) once /v1/health returns 200 OK
    LaunchedEffect(cloudState.online) {
        if (cloudState.online && activeScreen == AvencodeScreen.SETUP) {
            val url = CloudServerConfig.getBaseUrl()
            orchestrator.updateConfig { it.copy(agyBridgeUrl = url) }
            AgyLiveActivityRuntime.setBridgeUrl(url)
            AgyPermissionStore.setBridgeUrl(url)
            orchestrator.refreshAgyBridgeStatus()
            hasEnteredStudio = true
            activeScreen = AvencodeScreen.STUDIO
        }
    }

    LaunchedEffect(pendingSessionId) {
        if (!pendingSessionId.isNullOrBlank()) {
            orchestrator.switchSession(pendingSessionId)
            hasEnteredStudio = true
            activeScreen = AvencodeScreen.STUDIO
            onSessionDeepLinkConsumed()
        }
    }

    val showToast: (String) -> Unit = remember(context) {
        { msg ->
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (activeScreen) {
            AvencodeScreen.SETUP -> {
                AvencodeSetupScreen(
                    cloudState = cloudState,
                    initialToken = CloudServerConfig.getToken(),
                    onTestAndSave = { rawUrl, rawToken ->
                        CloudServerConfig.saveConfig(context, rawUrl, rawToken)
                        val url = CloudServerConfig.getBaseUrl()
                        orchestrator.updateConfig { it.copy(agyBridgeUrl = url) }
                        AgyLiveActivityRuntime.setBridgeUrl(url)
                        AgyPermissionStore.setBridgeUrl(url)
                        scope.launch {
                            val res = CloudServerConfig.checkHealth(url)
                            if (res.ok) {
                                VenomBridgeService.start(context, keepAlive24x7 = true)
                                orchestrator.refreshAgyBridgeStatus()
                                showToast("Connected to AVENCODE Cloud Server!")
                                hasEnteredStudio = true
                                activeScreen = AvencodeScreen.STUDIO
                            } else {
                                showToast(res.errorMessage.ifBlank { "Cloud Server unreachable." })
                            }
                        }
                    },
                    onOpenSettings = {
                        activeScreen = AvencodeScreen.SETTINGS
                    },
                    onContinueToStudio = {
                        hasEnteredStudio = true
                        activeScreen = AvencodeScreen.STUDIO
                    }
                )
            }

            AvencodeScreen.STUDIO -> {
                TasksTabBody(
                    taskState = taskState,
                    onSubmitTask = { prompt, atts ->
                        orchestrator.submitUserPrompt(prompt, atts)
                    },
                    onSelectInputMode = { mode ->
                        orchestrator.setInputMode(mode)
                    },
                    onConfirmPending = {
                        orchestrator.confirmPendingAction { msg -> showToast(msg) }
                    },
                    onCancelPending = {
                        val msg = orchestrator.cancelPendingAction()
                        if (msg.isNotBlank()) showToast(msg)
                    },
                    onRunMacro = { macro ->
                        orchestrator.submitUserPrompt(macro.prompt)
                    },
                    onModifyFileWithAi = { artifact, instruction ->
                        orchestrator.modifyFileWithAi(artifact, instruction)
                    },
                    onRegenerateMedia = { _, prompt ->
                        orchestrator.submitUserPrompt(prompt)
                    },
                    onOpenTaskSettings = {
                        activeScreen = AvencodeScreen.SETTINGS
                    },
                    onFeedback = showToast,
                    onNavigateBackToTranscript = { },
                    isVerifiedMasterAdmin = false,
                    onOpenAdminCenter = { },
                    onClearTaskChat = {
                        orchestrator.clearHistory()
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                )
            }

            AvencodeScreen.SETTINGS -> {
                TaskAgentSettingsScreen(
                    taskState = taskState,
                    onBack = {
                        activeScreen = if (hasEnteredStudio) AvencodeScreen.STUDIO else AvencodeScreen.SETUP
                    },
                    onUpdateConfig = { transform -> orchestrator.updateConfig(transform) },
                    onSaveApiKey = { slot, key -> orchestrator.saveApiKey(slot, key) },
                    onFetchModels = { orchestrator.fetchModelsForPrimary() },
                    onFetchImageModels = { orchestrator.fetchImageModels() },
                    onFetchVideoModels = { orchestrator.fetchVideoModels() },
                    onTestConnection = { orchestrator.testPrimaryConnection() },
                    onClearHistory = { orchestrator.clearHistory() },
                    onRefreshTrash = { orchestrator.refreshTrash() },
                    onRestoreTrash = { id -> orchestrator.restoreTrash(id) { showToast(it) } },
                    onEmptyTrash = { orchestrator.emptyTrash { showToast(it) } },
                    onRunMacro = { macro ->
                        orchestrator.submitUserPrompt(macro.prompt)
                        hasEnteredStudio = true
                        activeScreen = AvencodeScreen.STUDIO
                    },
                    onFeedback = showToast
                )
            }
        }
    }
}
