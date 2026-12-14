package com.imzeveze.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.imzeveze.app.data.*
import com.imzeveze.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TriggerFiredScreen(
    rule: ImzevezeRule,
    onBack: () -> Unit,
    onDone: () -> Unit,
    onReactivate: () -> Unit
) {
    val context = LocalContext.current
    FuturamaBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                FuturamaTopBar(
                    title = "חדשות טובות, כולם! 🚀",
                    subtitle = "GOOD NEWS TRANSMISSION • UNLOCKED",
                    titleColor = PlanetExpressColors.SlurmGreen,
                    leading = {
                        FuturamaIconButton(
                            onClick = onBack,
                            bgColor = PlanetExpressColors.BenderMetal
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "חזרה",
                                tint = PlanetExpressColors.ComicBlack
                            )
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ComicCard(
                    accentBarColor = PlanetExpressColors.SlurmGreen,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PlanetExpressShipEmblem(modifier = Modifier.size(44.dp))
                        Column {
                            PlanetExpressBadge(text = rule.tag, bgColor = PlanetExpressColors.WarningYellow)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                rule.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                color = PlanetExpressColors.TextLight
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    CrtReadoutBox(borderColor = PlanetExpressColors.SlurmGreen) {
                        Text(
                            rule.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = PlanetExpressColors.TextLight
                        )
                    }

                    if (rule.linkUrl.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        FuturamaButton(
                            text = "פתח קישור מצורף 🔗",
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rule.linkUrl)))
                                }
                            },
                            bgColor = PlanetExpressColors.ShipMint,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (rule.lastTriggerSummary.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "⚡ נפתח כי: ${rule.lastTriggerSummary}",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = FontFamily.Monospace,
                            color = PlanetExpressColors.SlurmGreen
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FuturamaButton(
                        text = "סיימתי ✓",
                        onClick = onDone,
                        bgColor = PlanetExpressColors.ShipMint,
                        modifier = Modifier.weight(1f)
                    )
                    FuturamaButton(
                        text = "הפעל שוב 🔁",
                        onClick = onReactivate,
                        bgColor = PlanetExpressColors.WarningYellow,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun DeepLinkImportScreen(
    payload: DeepLinkPayload,
    onAccept: () -> Unit,
    onCancel: () -> Unit
) {
    FuturamaBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                FuturamaTopBar(
                    title = "📦 משלוח מסווג הגיע!",
                    subtitle = "PLANET EXPRESS CARGO INBOUND",
                    titleColor = PlanetExpressColors.WarningYellow,
                    leading = { PlanetExpressShipEmblem(modifier = Modifier.size(44.dp)) }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ComicCard(hazardStripes = true, modifier = Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PlanetExpressBadge(
                            text = "CLASSIFIED 📦",
                            bgColor = PlanetExpressColors.FryRed,
                            textColor = PlanetExpressColors.TextLight
                        )
                        PlanetExpressBadge(
                            text = "מאת: ${payload.senderName}",
                            bgColor = PlanetExpressColors.WarningYellow
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        payload.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = PlanetExpressColors.TextLight
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "🔒 התוכן נעול בכספת וייחשף רק כשהתנאים הבאים יתקיימו:",
                        color = PlanetExpressColors.BenderMetal
                    )
                    Spacer(Modifier.height(10.dp))
                    CrtReadoutBox(borderColor = PlanetExpressColors.FryRed) {
                        payload.conditions.forEach {
                            Text(
                                "▶ ${it.type.emoji} ${it.describeHe()}",
                                fontFamily = FontFamily.Monospace,
                                color = PlanetExpressColors.SlurmGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FuturamaButton(
                        text = "שמור והפעל מעקב 🚀",
                        onClick = onAccept,
                        bgColor = PlanetExpressColors.SlurmGreen,
                        modifier = Modifier.weight(1.2f)
                    )
                    FuturamaButton(
                        text = "ביטול",
                        onClick = onCancel,
                        bgColor = PlanetExpressColors.BenderMetal,
                        modifier = Modifier.weight(0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun TemplatesScreen(
    onBack: () -> Unit,
    onUseTemplate: (ImzevezeRule) -> Unit
) {
    FuturamaBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                FuturamaTopBar(
                    title = "תבניות מוכנות ⚡",
                    subtitle = "PLANET EXPRESS BLUEPRINTS",
                    titleColor = PlanetExpressColors.WarningYellow,
                    leading = {
                        FuturamaIconButton(
                            onClick = onBack,
                            bgColor = PlanetExpressColors.BenderMetal
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "חזרה",
                                tint = PlanetExpressColors.ComicBlack
                            )
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(RuleTemplates.all) { tpl ->
                    ComicCard(accentBarColor = PlanetExpressColors.WarningYellow, modifier = Modifier.fillMaxWidth()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PlanetExpressBadge(text = tpl.tag, bgColor = PlanetExpressColors.ShipMint)
                            if (tpl.speakAloudTts) {
                                PlanetExpressBadge(
                                    text = "🔊 TTS",
                                    bgColor = PlanetExpressColors.LeelaPurple,
                                    textColor = PlanetExpressColors.TextLight
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tpl.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = PlanetExpressColors.TextLight
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(tpl.message, style = MaterialTheme.typography.bodyMedium, color = PlanetExpressColors.BenderMetal)
                        Spacer(Modifier.height(8.dp))
                        CrtReadoutBox {
                            Text(
                                "IF ▶ ${tpl.conditions.joinToString(" ${tpl.logicOperator.labelHe} ") { it.describeHe() }}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = PlanetExpressColors.SlurmGreen
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        FuturamaButton(
                            text = "הוסף לחוקים שלי 🚀",
                            onClick = { onUseTemplate(tpl.copy(id = UUID.randomUUID().toString())) },
                            bgColor = PlanetExpressColors.SlurmGreen,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityLogScreen(
    logs: List<ActivityLogEntry>,
    onBack: () -> Unit,
    onClear: () -> Unit
) {
    val fmt = remember { SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()) }
    FuturamaBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                FuturamaTopBar(
                    title = "מחשב הספינה 🖥️",
                    subtitle = "PLANET_EXPRESS_OS v3000.1",
                    titleColor = PlanetExpressColors.SlurmGreen,
                    leading = {
                        FuturamaIconButton(
                            onClick = onBack,
                            bgColor = PlanetExpressColors.BenderMetal
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "חזרה",
                                tint = PlanetExpressColors.ComicBlack
                            )
                        }
                    },
                    actions = {
                        FuturamaIconButton(
                            onClick = onClear,
                            bgColor = PlanetExpressColors.FryRed
                        ) {
                            Icon(
                                Icons.Default.DeleteSweep,
                                contentDescription = "נקה",
                                tint = PlanetExpressColors.TextLight
                            )
                        }
                    }
                )
            }
        ) { padding ->
            if (logs.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                ) {
                    ComicCard(
                        containerColor = PlanetExpressColors.CrtScreen,
                        accentBarColor = PlanetExpressColors.SlurmGreen
                    ) {
                        Text(
                            "> NO TELEMETRY EVENTS YET_",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            color = PlanetExpressColors.SlurmGreen
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "אירועי בלוטות', מיקום, נהיגה והפעלות חוקים יופיעו כאן בזמן אמת.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PlanetExpressColors.ShipMint
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(logs) { log ->
                        ComicCard(
                            containerColor = PlanetExpressColors.CrtScreen,
                            accentBarColor = if (!log.triggeredRuleTitle.isNullOrBlank()) {
                                PlanetExpressColors.SlurmGreen
                            } else {
                                PlanetExpressColors.ShipMintDark
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "[${fmt.format(Date(log.timestamp))}] ${log.eventType}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = PlanetExpressColors.ShipMint
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                log.details,
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = FontFamily.Monospace,
                                color = PlanetExpressColors.TextLight
                            )
                            if (!log.triggeredRuleTitle.isNullOrBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "🚀 FIRED ▶ ${log.triggeredRuleTitle}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    color = PlanetExpressColors.SlurmGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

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

    val grantedCount = remember(perms, refreshTick) {
        perms.count { (_, perm) ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    FuturamaBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                FuturamaTopBar(
                    title = "מנועי חומר אפל ⚙️",
                    subtitle = "DARK MATTER ENGINE DIAGNOSTICS",
                    titleColor = PlanetExpressColors.ShipMint,
                    leading = {
                        FuturamaIconButton(
                            onClick = onBack,
                            bgColor = PlanetExpressColors.BenderMetal
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "חזרה",
                                tint = PlanetExpressColors.ComicBlack
                            )
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ComicCard(accentBarColor = PlanetExpressColors.ShipMint, modifier = Modifier.fillMaxWidth()) {
                    DarkMatterReactorGauge(
                        activeCount = grantedCount,
                        totalCount = perms.size
                    )
                    Spacer(Modifier.height(12.dp))

                    perms.forEach { (label, perm) ->
                        val granted = ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (granted) PlanetExpressColors.SlurmGreen else PlanetExpressColors.FryRed)
                                        .border(1.5.dp, PlanetExpressColors.ComicBlack, CircleShape)
                                )
                                Text(label, fontWeight = FontWeight.Bold)
                            }
                            Icon(
                                imageVector = if (granted) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (granted) PlanetExpressColors.SlurmGreen else PlanetExpressColors.WarningYellow
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    FuturamaButton(
                        text = "אשר את כל ההרשאות ⚡",
                        onClick = { launcher.launch(perms.map { it.second }.toTypedArray()) },
                        bgColor = PlanetExpressColors.SlurmGreen,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    FuturamaButton(
                        text = "החרגה מחיסכון בסוללה 🔋",
                        onClick = {
                            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                            runCatching { context.startActivity(intent) }
                        },
                        bgColor = PlanetExpressColors.WarningYellow,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ComicCard(accentBarColor = PlanetExpressColors.BenderMetal, modifier = Modifier.fillMaxWidth()) {
                    Text("גיבוי מקומי (JSON):", fontWeight = FontWeight.Black, color = PlanetExpressColors.BenderMetalLight)
                    Spacer(Modifier.height(8.dp))
                    FuturamaButton(
                        text = "ייצא את כל החוקים לקובץ/טקסט 💾",
                        onClick = {
                            val json = onExportJson()
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "ייצוא גיבוי imzeveze"))
                        },
                        bgColor = PlanetExpressColors.ShipMint,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
