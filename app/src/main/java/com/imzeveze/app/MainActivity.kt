package com.imzeveze.app

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.imzeveze.app.data.DeepLinkCodec
import com.imzeveze.app.data.DeepLinkPayload
import com.imzeveze.app.data.ImzevezeRule
import com.imzeveze.app.engine.NotificationHelper
import com.imzeveze.app.engine.PlanetExpressEngineService
import com.imzeveze.app.ui.ImzevezeViewModel
import com.imzeveze.app.ui.screens.*
import com.imzeveze.app.ui.theme.FuturamaTheme

private sealed class Screen {
    data object Dashboard : Screen()
    data object Builder : Screen()
    data object Templates : Screen()
    data object Logs : Screen()
    data object Settings : Screen()
    data class Fired(val rule: ImzevezeRule) : Screen()
    data class ImportDelivery(val payload: DeepLinkPayload) : Screen()
}

class MainActivity : ComponentActivity() {
    private val incomingPayload = mutableStateOf<DeepLinkPayload?>(null)
    private val firedRuleId = mutableStateOf<String?>(null)
    private val notificationPermissionGranted = mutableStateOf(true)

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationPermissionGranted.value = granted && NotificationHelper.hasNotificationPermission(this)
        // Start / refresh the foreground engine service once user responds
        PlanetExpressEngineService.start(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#1B1438"))
        )
        NotificationHelper.createChannel(this)
        handleIntent(intent)

        // Immediately request POST_NOTIFICATIONS on Android 13+ if not granted
        notificationPermissionGranted.value = NotificationHelper.hasNotificationPermission(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationPermissionGranted.value) {
            requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        // Start persistent lightweight foreground engine service for reliable background triggers
        PlanetExpressEngineService.start(this)

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                FuturamaTheme {
                    val vm: ImzevezeViewModel = viewModel()
                    val rules by vm.rules.collectAsState()
                    val logs by vm.logs.collectAsState()
                    val engineRunning by PlanetExpressEngineService.isRunning.collectAsState()
                    var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }

                    LaunchedEffect(incomingPayload.value) {
                        incomingPayload.value?.let {
                            currentScreen = Screen.ImportDelivery(it)
                            incomingPayload.value = null
                        }
                    }

                    LaunchedEffect(firedRuleId.value, rules) {
                        val id = firedRuleId.value ?: return@LaunchedEffect
                        val found = rules.firstOrNull { it.id == id }
                        if (found != null) {
                            currentScreen = Screen.Fired(found)
                            firedRuleId.value = null
                        }
                    }

                    when (val screen = currentScreen) {
                        is Screen.Dashboard -> DashboardScreen(
                            rules = rules,
                            engineRunning = engineRunning,
                            notificationsGranted = notificationPermissionGranted.value,
                            onCreateRule = { currentScreen = Screen.Builder },
                            onOpenTemplates = { currentScreen = Screen.Templates },
                            onOpenLogs = { currentScreen = Screen.Logs },
                            onOpenSettings = { currentScreen = Screen.Settings },
                            onTestNotification = {
                                NotificationHelper.showTestNotification(this@MainActivity)
                                notificationPermissionGranted.value =
                                    NotificationHelper.hasNotificationPermission(this@MainActivity)
                            },
                            onOpenRuleDetail = { currentScreen = Screen.Fired(it) },
                            onToggleRule = { vm.toggleRule(it) },
                            onDeleteRule = { vm.deleteRule(it) },
                            onTestFire = { vm.testFire(it) }
                        )
                        is Screen.Builder -> RuleBuilderScreen(
                            onBack = { currentScreen = Screen.Dashboard },
                            onSave = {
                                vm.saveRule(it)
                                currentScreen = Screen.Dashboard
                            }
                        )
                        is Screen.Templates -> TemplatesScreen(
                            onBack = { currentScreen = Screen.Dashboard },
                            onUseTemplate = {
                                vm.saveRule(it)
                                currentScreen = Screen.Dashboard
                            }
                        )
                        is Screen.Logs -> ActivityLogScreen(
                            logs = logs,
                            onBack = { currentScreen = Screen.Dashboard },
                            onClear = { vm.clearLogs() }
                        )
                        is Screen.Settings -> SettingsPermissionsScreen(
                            engineRunning = engineRunning,
                            onBack = {
                                notificationPermissionGranted.value =
                                    NotificationHelper.hasNotificationPermission(this@MainActivity)
                                currentScreen = Screen.Dashboard
                            },
                            onTestNotification = {
                                NotificationHelper.showTestNotification(this@MainActivity)
                                notificationPermissionGranted.value =
                                    NotificationHelper.hasNotificationPermission(this@MainActivity)
                            },
                            onRestartEngine = {
                                PlanetExpressEngineService.start(this@MainActivity)
                            },
                            onExportJson = { vm.exportRulesJson() }
                        )
                        is Screen.Fired -> TriggerFiredScreen(
                            rule = screen.rule,
                            onBack = { currentScreen = Screen.Dashboard },
                            onDone = {
                                vm.markRuleDone(screen.rule)
                                currentScreen = Screen.Dashboard
                            },
                            onReactivate = {
                                vm.reactivateRule(screen.rule)
                                currentScreen = Screen.Dashboard
                            }
                        )
                        is Screen.ImportDelivery -> DeepLinkImportScreen(
                            payload = screen.payload,
                            onAccept = {
                                vm.importLockedDelivery(screen.payload)
                                currentScreen = Screen.Dashboard
                            },
                            onCancel = { currentScreen = Screen.Dashboard }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        notificationPermissionGranted.value = NotificationHelper.hasNotificationPermission(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        intent?.data?.let { uri ->
            DeepLinkCodec.decode(uri)?.let { incomingPayload.value = it }
        }
        intent?.getStringExtra("fired_rule_id")?.let {
            firedRuleId.value = it
        }
    }
}
