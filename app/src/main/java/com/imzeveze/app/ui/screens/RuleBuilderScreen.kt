package com.imzeveze.app.ui.screens

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.imzeveze.app.data.*
import com.imzeveze.app.ui.theme.ComicCard
import com.imzeveze.app.ui.theme.PlanetExpressColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleBuilderScreen(
    onBack: () -> Unit,
    onSave: (ImzevezeRule) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var linkUrl by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("רכב") }
    var logicOperator by remember { mutableStateOf(LogicOperator.AND) }
    var oneShot by remember { mutableStateOf(true) }
    var speakAloud by remember { mutableStateOf(false) }
    var cooldownMinutes by remember { mutableStateOf("30") }

    val conditions = remember {
        mutableStateListOf(TriggerCondition(type = TriggerType.BLUETOOTH_DISCONNECT, param1 = ""))
    }

    val pairedBtDevices = remember { getPairedBluetoothNames(context) }

    Scaffold(
        containerColor = PlanetExpressColors.SpaceNavy,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PlanetExpressColors.CrtDark,
                    titleContentColor = PlanetExpressColors.ShipMint
                ),
                title = { Text("בונה חוקים — Planet Express", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "חזרה")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // IF BLOCK
            ComicCard(accentBarColor = PlanetExpressColors.ShipMint) {
                Text("1. אם מתקיימים התנאים:", fontWeight = FontWeight.Black, color = PlanetExpressColors.ShipMint)
                Spacer(Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = logicOperator == LogicOperator.AND,
                        onClick = { logicOperator = LogicOperator.AND },
                        label = { Text("וגם (AND)") }
                    )
                    FilterChip(
                        selected = logicOperator == LogicOperator.OR,
                        onClick = { logicOperator = LogicOperator.OR },
                        label = { Text("או (OR)") }
                    )
                }

                Spacer(Modifier.height(8.dp))

                conditions.forEachIndexed { index, cond ->
                    ConditionEditorRow(
                        condition = cond,
                        pairedBtDevices = pairedBtDevices,
                        onUpdate = { updated -> conditions[index] = updated },
                        onRemove = if (conditions.size > 1) {
                            { conditions.removeAt(index) }
                        } else null
                    )
                    Spacer(Modifier.height(10.dp))
                }

                OutlinedButton(
                    onClick = { conditions.add(TriggerCondition(type = TriggerType.DRIVING_EXIT)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("הוסף תנאי נוסף")
                }
            }

            // THEN BLOCK
            ComicCard(accentBarColor = PlanetExpressColors.FryRed) {
                Text("2. אז הקפץ לי את הפתק:", fontWeight = FontWeight.Black, color = PlanetExpressColors.FryRed)
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("כותרת הפתק") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("תוכן ההודעה / תזכורת") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = linkUrl,
                    onValueChange = { linkUrl = it },
                    label = { Text("קישור מצורף (אופציונלי — פלייליסט, וייז וכו')") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tag,
                        onValueChange = { tag = it },
                        label = { Text("תגית") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cooldownMinutes,
                        onValueChange = { cooldownMinutes = it.filter { c -> c.isDigit() } },
                        label = { Text("צינון (דק')") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("חד-פעמי (עובר להיסטוריה אחרי שקפץ)")
                    Switch(checked = oneShot, onCheckedChange = { oneShot = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("🔊 הקראה קולית אוטומטית (TTS בנהיגה)")
                    Switch(checked = speakAloud, onCheckedChange = { speakAloud = it })
                }
            }

            // ACTIONS
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        val rule = ImzevezeRule(
                            title = title.ifBlank { "משלוח Planet Express" },
                            message = message.ifBlank { "הטריגר שלך התקיים!" },
                            linkUrl = linkUrl.trim(),
                            conditions = conditions.toList(),
                            logicOperator = logicOperator,
                            oneShot = oneShot,
                            cooldownMinutes = cooldownMinutes.toIntOrNull() ?: 30,
                            speakAloudTts = speakAloud,
                            tag = tag.ifBlank { "כללי" }
                        )
                        onSave(rule)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PlanetExpressColors.SlurmGreen, contentColor = PlanetExpressColors.ComicBlack),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("שמור אצלי 🚀", fontWeight = FontWeight.Black)
                }

                OutlinedButton(
                    onClick = {
                        val payload = DeepLinkPayload(
                            title = title.ifBlank { "משלוח מסווג!" },
                            message = message.ifBlank { "הפתעה שנפתחה בזמן הנכון!" },
                            linkUrl = linkUrl.trim(),
                            conditions = conditions.toList(),
                            logicOperator = logicOperator,
                            speakAloudTts = speakAloud
                        )
                        val link = DeepLinkCodec.encode(payload)
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "קיבלת משלוח נעול ב-imzeveze! 🚀\nלחץ כדי לשמור ולהפעיל מעקב:\n$link")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "שתף משלוח נעול"))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("שתף כנעול")
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ConditionEditorRow(
    condition: TriggerCondition,
    pairedBtDevices: List<String>,
    onUpdate: (TriggerCondition) -> Unit,
    onRemove: (() -> Unit)?
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = PlanetExpressColors.SpaceNavy,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Box {
                    OutlinedButton(onClick = { expanded = true }) {
                        Text("${condition.type.emoji} ${condition.type.labelHe}")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        TriggerType.entries.forEach { t ->
                            DropdownMenuItem(
                                text = { Text("${t.emoji} ${t.labelHe}") },
                                onClick = {
                                    expanded = false
                                    onUpdate(condition.copy(type = t, param1 = "", param2 = ""))
                                }
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = condition.negated,
                        onClick = { onUpdate(condition.copy(negated = !condition.negated)) },
                        label = { Text("לא (NOT)") }
                    )
                    if (onRemove != null) {
                        IconButton(onClick = onRemove) {
                            Icon(Icons.Default.Delete, contentDescription = "הסר", tint = PlanetExpressColors.FryRed)
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            when (condition.type) {
                TriggerType.BLUETOOTH_CONNECT, TriggerType.BLUETOOTH_DISCONNECT -> {
                    OutlinedTextField(
                        value = condition.param1,
                        onValueChange = { onUpdate(condition.copy(param1 = it)) },
                        label = { Text("שם מכשיר (ריק = כל מכשיר)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pairedBtDevices.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text("מכשירים מזווגים:", style = MaterialTheme.typography.labelSmall, color = PlanetExpressColors.BenderMetal)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pairedBtDevices.take(3).forEach { name ->
                                AssistChip(
                                    onClick = { onUpdate(condition.copy(param1 = name)) },
                                    label = { Text(name, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
                TriggerType.WEATHER_TEMP_ABOVE, TriggerType.WEATHER_TEMP_BELOW -> {
                    OutlinedTextField(
                        value = condition.param1,
                        onValueChange = { onUpdate(condition.copy(param1 = it)) },
                        label = { Text("טמפרטורה במעלות צלזיוס (למשל 28)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                TriggerType.TIME_WINDOW -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = condition.param1,
                            onValueChange = { onUpdate(condition.copy(param1 = it)) },
                            label = { Text("משעה (17:00)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = condition.param2,
                            onValueChange = { onUpdate(condition.copy(param2 = it)) },
                            label = { Text("עד שעה (22:00)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                TriggerType.WIFI_CONNECTED -> {
                    OutlinedTextField(
                        value = condition.param1,
                        onValueChange = { onUpdate(condition.copy(param1 = it)) },
                        label = { Text("שם רשת Wi-Fi (SSID)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                TriggerType.LOCATION_ENTER, TriggerType.LOCATION_EXIT -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = condition.param1,
                            onValueChange = { onUpdate(condition.copy(param1 = it)) },
                            label = { Text("קו רוחב (32.0853)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = condition.param2,
                            onValueChange = { onUpdate(condition.copy(param2 = it)) },
                            label = { Text("קו אורך (34.7818)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                else -> {}
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun getPairedBluetoothNames(context: Context): List<String> {
    return runCatching {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        manager?.adapter?.bondedDevices?.mapNotNull { it.name }?.distinct().orEmpty()
    }.getOrDefault(emptyList())
}
