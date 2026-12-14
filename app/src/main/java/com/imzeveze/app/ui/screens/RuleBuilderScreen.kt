package com.imzeveze.app.ui.screens

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.imzeveze.app.data.*
import com.imzeveze.app.ui.theme.*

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
    var selectedCrew by remember { mutableStateOf(PlanetExpressCrew.FRY) }

    val conditions = remember {
        mutableStateListOf(TriggerCondition(type = TriggerType.BLUETOOTH_DISCONNECT, param1 = ""))
    }

    val pairedBtDevices = remember { getPairedBluetoothNames(context) }

    FuturamaBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                FuturamaTopBar(
                    title = "בונה משלוחים",
                    subtitle = "PLANET EXPRESS MISSION BUILDER",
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
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Fry Mission Builder welcome bubble
                CrewSpeechBubble(
                    crew = selectedCrew,
                    headline = selectedCrew.quoteHeadline,
                    body = "בחר תנאי הפעלה, כתוב את ההודעה ושייך איש צוות של Planet Express למשלוח!"
                )

                // CREW PICKER
                ComicCard(accentBarColor = selectedCrew.accentColor) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlanetExpressBadge(text = "CREW", bgColor = selectedCrew.accentColor)
                        Text(
                            "בחר דמות מובילה למשלוח:",
                            fontWeight = FontWeight.Black,
                            color = PlanetExpressColors.WarningYellow
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    CrewPickerRow(
                        selectedCrew = selectedCrew,
                        onSelect = { selectedCrew = it }
                    )
                }

                // IF BLOCK
                ComicCard(accentBarColor = PlanetExpressColors.ShipMint) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (conditions.size > 1) {
                            HypnotoadLogicBadge(modifier = Modifier.size(30.dp))
                        } else {
                            PlanetExpressBadge(text = "STEP 01", bgColor = PlanetExpressColors.ShipMint)
                        }
                        Text(
                            "אם מתקיימים התנאים:",
                            fontWeight = FontWeight.Black,
                            color = PlanetExpressColors.ShipMint
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LogicToggleButton(
                            text = "וגם (AND)",
                            selected = logicOperator == LogicOperator.AND,
                            onClick = { logicOperator = LogicOperator.AND },
                            modifier = Modifier.weight(1f)
                        )
                        LogicToggleButton(
                            text = "או (OR)",
                            selected = logicOperator == LogicOperator.OR,
                            onClick = { logicOperator = LogicOperator.OR },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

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

                    FuturamaButton(
                        text = "הוסף תנאי נוסף",
                        onClick = { conditions.add(TriggerCondition(type = TriggerType.DRIVING_EXIT)) },
                        bgColor = PlanetExpressColors.CrtCardAlt,
                        contentColor = PlanetExpressColors.ShipMint,
                        leadingIcon = {
                            Icon(Icons.Default.Add, contentDescription = null, tint = PlanetExpressColors.ShipMint)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // THEN BLOCK
                ComicCard(accentBarColor = PlanetExpressColors.FryRed) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlanetExpressBadge(
                            text = "STEP 02",
                            bgColor = PlanetExpressColors.FryRed,
                            textColor = PlanetExpressColors.TextLight
                        )
                        Text(
                            "אז הקפץ לי את המשלוח:",
                            fontWeight = FontWeight.Black,
                            color = PlanetExpressColors.WarningYellow
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("כותרת הפתק") },
                        singleLine = true,
                        colors = futuramaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("תוכן ההודעה / תזכורת") },
                        minLines = 3,
                        colors = futuramaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = linkUrl,
                        onValueChange = { linkUrl = it },
                        label = { Text("קישור מצורף (אופציונלי — פלייליסט, וייז וכו')") },
                        singleLine = true,
                        colors = futuramaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tag,
                            onValueChange = { tag = it },
                            label = { Text("תגית") },
                            singleLine = true,
                            colors = futuramaTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = cooldownMinutes,
                            onValueChange = { cooldownMinutes = it.filter { c -> c.isDigit() } },
                            label = { Text("צינון (דק')") },
                            singleLine = true,
                            colors = futuramaTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("חד-פעמי (עובר להיסטוריה אחרי שקפץ)", style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = oneShot,
                            onCheckedChange = { oneShot = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PlanetExpressColors.ComicBlack,
                                checkedTrackColor = PlanetExpressColors.SlurmGreen
                            )
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("הקראה קולית אוטומטית (TTS בנהיגה)", style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = speakAloud,
                            onCheckedChange = { speakAloud = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PlanetExpressColors.ComicBlack,
                                checkedTrackColor = PlanetExpressColors.WarningYellow
                            )
                        )
                    }
                }

                // ACTIONS
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FuturamaButton(
                        text = "שמור אצלי",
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
                                tag = tag.ifBlank { "כללי" },
                                crewMember = selectedCrew.name
                            )
                            onSave(rule)
                        },
                        bgColor = PlanetExpressColors.SlurmGreen,
                        leadingIcon = {
                            Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = PlanetExpressColors.ComicBlack)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    FuturamaButton(
                        text = "שתף כנעול",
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
                                putExtra(Intent.EXTRA_TEXT, "קיבלת משלוח נעול ב-imzeveze!\nלחץ כדי לשמור ולהפעיל מעקב:\n$link")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "שתף משלוח נעול"))
                        },
                        bgColor = PlanetExpressColors.WarningYellow,
                        leadingIcon = {
                            Icon(Icons.Default.Share, contentDescription = null, tint = PlanetExpressColors.ComicBlack)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun LogicToggleButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shift by animateDpAsState(
        targetValue = if (pressed) 2.5.dp else 0.dp,
        animationSpec = tween(durationMillis = 65),
        label = "logicBtn"
    )
    val shape = RoundedCornerShape(10.dp)

    Box(modifier = modifier.padding(end = 3.dp, bottom = 3.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .clip(shape)
                .background(PlanetExpressColors.ComicBlack)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(shift.roundToPx(), shift.roundToPx()) }
                .clip(shape)
                .background(if (selected) PlanetExpressColors.SlurmGreen else PlanetExpressColors.SpaceNavy)
                .border(2.5.dp, PlanetExpressColors.ComicBlack, shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (selected) PlanetExpressColors.ComicBlack else PlanetExpressColors.BenderMetal,
                fontWeight = FontWeight.Black,
                style = MaterialTheme.typography.labelLarge
            )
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
        color = PlanetExpressColors.CrtScreen,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.5.dp, PlanetExpressColors.ComicBlack),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TriggerTypeCanvasBadge(type = condition.type, modifier = Modifier.size(30.dp))
                    Box {
                        OutlinedButton(
                            onClick = { expanded = true },
                            border = BorderStroke(2.dp, PlanetExpressColors.ShipMint),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PlanetExpressColors.CrtDark,
                                contentColor = PlanetExpressColors.TextLight
                            )
                        ) {
                            Text(condition.type.labelHe, fontWeight = FontWeight.Bold)
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            containerColor = PlanetExpressColors.CrtDark
                        ) {
                            TriggerType.entries.forEach { t ->
                                DropdownMenuItem(
                                    text = { Text(t.labelHe, color = PlanetExpressColors.TextLight, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        expanded = false
                                        onUpdate(condition.copy(type = t, param1 = "", param2 = ""))
                                    }
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(
                        selected = condition.negated,
                        onClick = { onUpdate(condition.copy(negated = !condition.negated)) },
                        label = { Text("NOT", fontWeight = FontWeight.Black) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PlanetExpressColors.FryRed,
                            selectedLabelColor = PlanetExpressColors.TextLight
                        )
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
                        colors = futuramaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pairedBtDevices.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text("מכשירים מזווגים:", style = MaterialTheme.typography.labelSmall, color = PlanetExpressColors.ShipMint)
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
                        colors = futuramaTextFieldColors(),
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
                            colors = futuramaTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = condition.param2,
                            onValueChange = { onUpdate(condition.copy(param2 = it)) },
                            label = { Text("עד שעה (22:00)") },
                            singleLine = true,
                            colors = futuramaTextFieldColors(),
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
                        colors = futuramaTextFieldColors(),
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
                            colors = futuramaTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = condition.param2,
                            onValueChange = { onUpdate(condition.copy(param2 = it)) },
                            label = { Text("קו אורך (34.7818)") },
                            singleLine = true,
                            colors = futuramaTextFieldColors(),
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
