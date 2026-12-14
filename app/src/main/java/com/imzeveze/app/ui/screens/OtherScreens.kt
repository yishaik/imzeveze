package com.imzeveze.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.imzeveze.app.data.*
import com.imzeveze.app.ui.theme.ComicCard
import com.imzeveze.app.ui.theme.PlanetExpressBadge
import com.imzeveze.app.ui.theme.PlanetExpressColors
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TriggerFiredScreen(
    rule: ImzevezeRule,
    onBack: () -> Unit,
    onDone: () -> Unit,
    onReactivate: () -> Unit
) {
    val context = LocalContext.current
    Scaffold(
        containerColor = PlanetExpressColors.SpaceNavy,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PlanetExpressColors.CrtDark),
                title = { Text("חדשות טובות, כולם! 🚀", color = PlanetExpressColors.SlurmGreen, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "חזרה") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ComicCard(accentBarColor = PlanetExpressColors.SlurmGreen, modifier = Modifier.fillMaxWidth()) {
                PlanetExpressBadge(text = rule.tag)
                Spacer(Modifier.height(8.dp))
                Text(rule.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(10.dp))
                Text(rule.message, style = MaterialTheme.typography.bodyLarge)

                if (rule.linkUrl.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rule.linkUrl)))
                        }
                    }) {
                        Text("פתח קישור מצורף 🔗")
                    }
                }

                if (rule.lastTriggerSummary.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "נפתח כי: ${rule.lastTriggerSummary}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PlanetExpressColors.ShipMint
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onDone,
                    colors = ButtonDefaults.buttonColors(containerColor = PlanetExpressColors.ShipMint, contentColor = PlanetExpressColors.ComicBlack),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("סיימתי ✓", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onReactivate, modifier = Modifier.weight(1f)) {
                    Text("הפעל שוב לפעם הבאה")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepLinkImportScreen(
    payload: DeepLinkPayload,
    onAccept: () -> Unit,
    onCancel: () -> Unit
) {
    Scaffold(
        containerColor = PlanetExpressColors.SpaceNavy,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PlanetExpressColors.CrtDark),
                title = { Text("📦 משלוח מסווג הגיע!", color = PlanetExpressColors.FryRed, fontWeight = FontWeight.Black) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ComicCard(accentBarColor = PlanetExpressColors.FryRed, modifier = Modifier.fillMaxWidth()) {
                Text("מאת: ${payload.senderName}", color = PlanetExpressColors.WarningYellow, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(payload.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                Text("🔒 התוכן נעול וייחשף רק כשהתנאים הבאים יתקיימו:")
                Spacer(Modifier.height(8.dp))
                payload.conditions.forEach {
                    Text("• ${it.type.emoji} ${it.describeHe()}", color = PlanetExpressColors.ShipMint)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onAccept,
                    colors = ButtonDefaults.buttonColors(containerColor = PlanetExpressColors.SlurmGreen, contentColor = PlanetExpressColors.ComicBlack),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("שמור והפעל מעקב 🚀", fontWeight = FontWeight.Black)
                }
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                    Text("ביטול")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(
    onBack: () -> Unit,
    onUseTemplate: (ImzevezeRule) -> Unit
) {
    Scaffold(
        containerColor = PlanetExpressColors.SpaceNavy,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PlanetExpressColors.CrtDark),
                title = { Text("תבניות מוכנות ⚡", color = PlanetExpressColors.WarningYellow, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "חזרה") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(RuleTemplates.all) { tpl ->
                ComicCard(accentBarColor = PlanetExpressColors.WarningYellow, modifier = Modifier.fillMaxWidth()) {
                    Text(tpl.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(4.dp))
                    Text(tpl.message, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "תנאי: ${tpl.conditions.joinToString(" ${tpl.logicOperator.labelHe} ") { it.describeHe() }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlanetExpressColors.ShipMint
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { onUseTemplate(tpl.copy(id = UUID.randomUUID().toString())) }) {
                        Text("הוסף לחוקים שלי")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityLogScreen(
    logs: List<ActivityLogEntry>,
    onBack: () -> Unit,
    onClear: () -> Unit
) {
    val fmt = remember { SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()) }
    Scaffold(
        containerColor = PlanetExpressColors.SpaceNavy,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PlanetExpressColors.CrtDark),
                title = { Text("יומן אירועים (Debugger) 🖥️", color = PlanetExpressColors.SlurmGreen, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "חזרה") }
                },
                actions = {
                    TextButton(onClick = onClear) { Text("נקה", color = PlanetExpressColors.FryRed) }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(logs) { log ->
                ComicCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "${fmt.format(Date(log.timestamp))} • ${log.eventType}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PlanetExpressColors.ShipMint
                    )
                    Text(log.details, style = MaterialTheme.typography.bodyMedium)
                    if (!log.triggeredRuleTitle.isNullOrBlank()) {
                        Text(
                            "🚀 הופעל: ${log.triggeredRuleTitle}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PlanetExpressColors.SlurmGreen
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPermissionsScreen(
    onBack: () -> Unit,
    onExportJson: () -> String
) {
    val context = LocalContext.current
    var refreshTick by remember { mutableIntStateOf(0) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { refreshTick++ }

    val perms = remember(refreshTick) {
        buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add("התראות (Notifications)" to Manifest.permission.POST_NOTIFICATIONS)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add("מכשירים קרובים (Bluetooth)" to Manifest.permission.BLUETOOTH_CONNECT)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add("זיהוי נהיגה (Activity Recognition)" to Manifest.permission.ACTIVITY_RECOGNITION)
            }
            add("מיקום מדויק (Geofencing)" to Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Scaffold(
        containerColor = PlanetExpressColors.SpaceNavy,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PlanetExpressColors.CrtDark),
                title = { Text("בדיקת מנועי החומר האפל ⚙️", color = PlanetExpressColors.ShipMint, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "חזרה") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ComicCard(accentBarColor = PlanetExpressColors.ShipMint, modifier = Modifier.fillMaxWidth()) {
                Text("סטטוס הרשאות רקע:", fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))

                perms.forEach { (label, perm) ->
                    val granted = ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label)
                        Icon(
                            imageVector = if (granted) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (granted) PlanetExpressColors.SlurmGreen else PlanetExpressColors.WarningYellow
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { launcher.launch(perms.map { it.second }.toTypedArray()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("אשר את כל ההרשאות")
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("החרגה מחיסכון בסוללה (לעבודה רציפה ברקע)")
                }
            }

            ComicCard(accentBarColor = PlanetExpressColors.BenderMetal, modifier = Modifier.fillMaxWidth()) {
                Text("גיבוי מקומי (JSON):", fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        val json = onExportJson()
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, json)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "ייצוא גיבוי imzeveze"))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ייצא את כל החוקים לקובץ/טקסט")
                }
            }
        }
    }
}
