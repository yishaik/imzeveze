package com.imzeveze.app.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imzeveze.app.data.ImzevezeRule
import com.imzeveze.app.data.RuleStatus
import com.imzeveze.app.data.TriggerType
import com.imzeveze.app.ui.theme.*

@Composable
fun DashboardScreen(
    rules: List<ImzevezeRule>,
    engineRunning: Boolean,
    notificationsGranted: Boolean,
    onCreateRule: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenSettings: () -> Unit,
    onTestNotification: () -> Unit,
    onOpenRuleDetail: (ImzevezeRule) -> Unit,
    onToggleRule: (ImzevezeRule) -> Unit,
    onDeleteRule: (ImzevezeRule) -> Unit,
    onTestFire: (ImzevezeRule) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCrew by remember { mutableStateOf<PlanetExpressCrew?>(null) }

    val activeCount = remember(rules) { rules.count { it.status == RuleStatus.ACTIVE && it.enabled } }
    val vaultCount = remember(rules) { rules.count { it.status == RuleStatus.LOCKED_DELIVERY } }
    val historyCount = remember(rules) { rules.count { it.status == RuleStatus.HISTORY } }

    val filteredRules = remember(rules, selectedTab, searchQuery) {
        rules.filter { rule ->
            val tabMatch = when (selectedTab) {
                0 -> rule.status == RuleStatus.ACTIVE
                1 -> rule.status == RuleStatus.LOCKED_DELIVERY
                else -> rule.status == RuleStatus.HISTORY
            }
            val queryMatch = searchQuery.isBlank() ||
                rule.title.contains(searchQuery, ignoreCase = true) ||
                rule.tag.contains(searchQuery, ignoreCase = true)
            tabMatch && queryMatch
        }
    }

    FuturamaBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                FuturamaTopBar(
                    title = "IMZEVEZE",
                    subtitle = "PLANET EXPRESS • YEAR 3000",
                    titleColor = PlanetExpressColors.WarningYellow,
                    leading = {
                        PlanetExpressShipEmblem(modifier = Modifier.size(50.dp))
                    },
                    actions = {
                        // Dedicated "Test Notification Now" button in Top Bar
                        FuturamaIconButton(
                            onClick = onTestNotification,
                            bgColor = PlanetExpressColors.FryRed
                        ) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = "בדיקת התראה מיידית",
                                tint = PlanetExpressColors.WarningYellow
                            )
                        }
                        FuturamaIconButton(
                            onClick = onOpenTemplates,
                            bgColor = PlanetExpressColors.WarningYellow
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = "תבניות",
                                tint = PlanetExpressColors.ComicBlack
                            )
                        }
                        FuturamaIconButton(
                            onClick = onOpenLogs,
                            bgColor = PlanetExpressColors.SlurmGreen
                        ) {
                            Icon(
                                Icons.Default.Terminal,
                                contentDescription = "יומן אירועים",
                                tint = PlanetExpressColors.ComicBlack
                            )
                        }
                        FuturamaIconButton(
                            onClick = onOpenSettings,
                            bgColor = PlanetExpressColors.ShipMint
                        ) {
                            Icon(
                                Icons.Default.Build,
                                contentDescription = "מנועי חומר אפל",
                                tint = PlanetExpressColors.ComicBlack
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                TactileComicFab(onClick = onCreateRule)
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 14.dp)
            ) {
                Spacer(Modifier.height(10.dp))

                // Pneumatic Transport Tube live engine & notification status banner
                PneumaticTransportTubeBanner(
                    engineRunning = engineRunning,
                    notificationsGranted = notificationsGranted,
                    onClick = onOpenSettings
                )

                Spacer(Modifier.height(10.dp))

                // Interactive Planet Express Crew Strip (Fry, Leela, Bender, Professor, Zoidberg)
                PlanetExpressCrewBar(
                    selectedCrew = selectedCrew,
                    onToggleCrew = { crew ->
                        selectedCrew = if (selectedCrew == crew) null else crew
                    }
                )

                Spacer(Modifier.height(10.dp))

                // Compact Planet Express Ship Telemetry Readout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TelemetryMiniChip(
                        label = "פעילים",
                        count = activeCount,
                        accent = PlanetExpressColors.SlurmGreen,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryMiniChip(
                        label = "כספת",
                        count = vaultCount,
                        accent = PlanetExpressColors.FryRed,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryMiniChip(
                        label = "בוצעו",
                        count = historyCount,
                        accent = PlanetExpressColors.ShipMint,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Cel-shaded search input with hard #000000 comic shadow
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 4.dp, bottom = 4.dp)
                        .comicShadow(cornerRadius = 12.dp, offsetX = 4.dp, offsetY = 4.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "סרוק חוקים או תגיות...",
                                color = PlanetExpressColors.BenderMetal
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = PlanetExpressColors.ShipMint
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = futuramaTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(3.dp, PlanetExpressColors.ComicBlack, RoundedCornerShape(12.dp))
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Chunky Cartoon Segmented Tab Switcher (no emojis)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FuturamaTabPill(
                        label = "פעילים",
                        selected = selectedTab == 0,
                        activeColor = PlanetExpressColors.ShipMint,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    FuturamaTabPill(
                        label = "כספת",
                        selected = selectedTab == 1,
                        activeColor = PlanetExpressColors.FryRed,
                        activeTextColor = PlanetExpressColors.TextLight,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                    FuturamaTabPill(
                        label = "היסטוריה",
                        selected = selectedTab == 2,
                        activeColor = PlanetExpressColors.WarningYellow,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(12.dp))

                if (filteredRules.isEmpty()) {
                    val emptyCrew = when (selectedTab) {
                        0 -> PlanetExpressCrew.PROFESSOR
                        1 -> PlanetExpressCrew.BENDER
                        else -> PlanetExpressCrew.LEELA
                    }
                    val emptyHeadline = when (selectedTab) {
                        0 -> "חדשות טובות, כולם!"
                        1 -> "Bite my shiny metal vault!"
                        else -> "יומן קפטן לילה!"
                    }
                    val emptyBody = when (selectedTab) {
                        0 -> "אין עדיין חוקים פעילים. צור משלוח חדש או בחר תבנית Planet Express מוכנה!"
                        1 -> "הכספת ריקה ממשלוחים נעולים. אפשר לשתף משלוח נעול מחבר או ליצור חדש!"
                        else -> "עדיין לא הופעלו משלוחים בהיסטוריה. ברגע שטריגר יקפוץ הוא יירשם כאן!"
                    }
                    ComicCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentBarColor = emptyCrew.accentColor
                    ) {
                        CrewSpeechBubble(
                            crew = emptyCrew,
                            headline = emptyHeadline,
                            body = emptyBody
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FuturamaButton(
                                text = "חוק חדש",
                                onClick = onCreateRule,
                                bgColor = PlanetExpressColors.SlurmGreen,
                                leadingIcon = {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = PlanetExpressColors.ComicBlack)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            FuturamaButton(
                                text = "תבניות מוכנות",
                                onClick = onOpenTemplates,
                                bgColor = PlanetExpressColors.WarningYellow,
                                leadingIcon = {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PlanetExpressColors.ComicBlack)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        items(filteredRules, key = { it.id }) { rule ->
                            RuleCardItem(
                                rule = rule,
                                onClick = { onOpenRuleDetail(rule) },
                                onToggle = { onToggleRule(rule) },
                                onDelete = { onDeleteRule(rule) },
                                onTestFire = { onTestFire(rule) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TactileComicFab(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shift by animateDpAsState(
        targetValue = if (pressed) 3.dp else 0.dp,
        animationSpec = tween(durationMillis = 65),
        label = "fabPress"
    )
    val fabShape = RoundedCornerShape(16.dp)

    Box(modifier = Modifier.padding(end = 4.dp, bottom = 4.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .clip(fabShape)
                .background(PlanetExpressColors.ComicBlack)
        )
        Box(
            modifier = Modifier
                .offset { IntOffset(shift.roundToPx(), shift.roundToPx()) }
                .clip(fabShape)
                .background(PlanetExpressColors.FryRed)
                .drawWithContent {
                    drawContent()
                    drawRect(
                        color = Color.White.copy(alpha = 0.24f),
                        size = Size(size.width, 5.dp.toPx())
                    )
                }
                .border(3.dp, PlanetExpressColors.ComicBlack, fabShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.RocketLaunch,
                    contentDescription = null,
                    tint = PlanetExpressColors.WarningYellow
                )
                Text(
                    "חוק חדש",
                    color = PlanetExpressColors.TextLight,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun TelemetryMiniChip(
    label: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .padding(end = 3.dp, bottom = 3.dp)
            .comicShadow(cornerRadius = 10.dp, offsetX = 3.dp, offsetY = 3.dp)
            .clip(shape)
            .background(PlanetExpressColors.CrtScreen)
            .border(2.5.dp, PlanetExpressColors.ComicBlack, shape)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PlanetExpressColors.BenderMetal,
                fontWeight = FontWeight.Black
            )
            Text(
                text = count.toString().padStart(2, '0'),
                style = MaterialTheme.typography.labelLarge,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = accent
            )
        }
    }
}

@Composable
private fun FuturamaTabPill(
    label: String,
    selected: Boolean,
    activeColor: Color,
    activeTextColor: Color = PlanetExpressColors.ComicBlack,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shift by animateDpAsState(
        targetValue = if (pressed) 2.5.dp else 0.dp,
        animationSpec = tween(durationMillis = 65),
        label = "tabPress"
    )
    val shape = RoundedCornerShape(12.dp)
    val bg = if (selected) activeColor else PlanetExpressColors.CrtDark
    val fg = if (selected) activeTextColor else PlanetExpressColors.BenderMetal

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
                .background(bg)
                .border(2.5.dp, PlanetExpressColors.ComicBlack, shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(vertical = 10.dp, horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = fg,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RuleCardItem(
    rule: ImzevezeRule,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onTestFire: () -> Unit
) {
    val isLocked = rule.status == RuleStatus.LOCKED_DELIVERY
    val isCombinedLogic = rule.conditions.size > 1
    val hasBluetooth = rule.conditions.any {
        it.type == TriggerType.BLUETOOTH_CONNECT || it.type == TriggerType.BLUETOOTH_DISCONNECT
    }
    val crew = remember(rule.crewMember, rule.status, rule.conditions) {
        PlanetExpressCrew.forRule(rule)
    }
    val accent = when {
        isLocked -> PlanetExpressColors.FryRed
        rule.enabled -> crew.accentColor
        else -> PlanetExpressColors.BenderMetal
    }

    ComicCard(
        modifier = Modifier.fillMaxWidth(),
        accentBarColor = if (isLocked) null else accent,
        hazardStripes = isLocked
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Futurama Crew Member avatar + custom Canvas trigger badge
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    CrewAvatarBadge(crew = crew, size = 48.dp, selected = rule.enabled)
                    if (isLocked) {
                        ClassifiedCrateBadge(modifier = Modifier.size(22.dp))
                    } else if (isCombinedLogic) {
                        HypnotoadLogicBadge(modifier = Modifier.size(20.dp))
                    } else if (hasBluetooth) {
                        BenderBluetoothBadge(modifier = Modifier.size(20.dp))
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlanetExpressBadge(
                            text = rule.tag,
                            bgColor = if (isLocked) PlanetExpressColors.FryRed else PlanetExpressColors.ShipMint,
                            textColor = if (isLocked) PlanetExpressColors.TextLight else PlanetExpressColors.ComicBlack
                        )
                        if (isLocked) {
                            PlanetExpressBadge(
                                text = "CLASSIFIED",
                                bgColor = PlanetExpressColors.WarningYellow
                            )
                        } else if (isCombinedLogic) {
                            PlanetExpressBadge(
                                text = rule.logicOperator.name,
                                bgColor = PlanetExpressColors.SlurmGreen
                            )
                        }
                        if (rule.speakAloudTts) {
                            PlanetExpressBadge(
                                text = "TTS",
                                bgColor = PlanetExpressColors.LeelaPurple,
                                textColor = PlanetExpressColors.TextLight
                            )
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = if (isLocked) "משלוח מסווג: ${rule.title}" else rule.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = PlanetExpressColors.TextLight
                    )
                }
            }
            Switch(
                checked = rule.enabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PlanetExpressColors.ComicBlack,
                    checkedTrackColor = PlanetExpressColors.SlurmGreen,
                    uncheckedThumbColor = PlanetExpressColors.BenderMetal,
                    uncheckedTrackColor = PlanetExpressColors.SpaceNavy
                )
            )
        }

        Spacer(Modifier.height(10.dp))

        // Retro CRT IF-Condition readout box with mini Canvas badges
        val conditionSummary = rule.conditions.joinToString(" ${rule.logicOperator.labelHe} ") {
            it.describeHe()
        }
        CrtReadoutBox(
            borderColor = if (isLocked) PlanetExpressColors.FryRed else PlanetExpressColors.TubeGreen
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasBluetooth && isCombinedLogic) {
                    BenderBluetoothBadge(modifier = Modifier.size(24.dp))
                }
                Text(
                    text = "IF ▶ $conditionSummary",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = PlanetExpressColors.SlurmGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        if (!isLocked) {
            Text(
                text = rule.message,
                style = MaterialTheme.typography.bodyMedium,
                color = PlanetExpressColors.TextLight.copy(alpha = 0.92f),
                maxLines = 2
            )
        } else {
            Text(
                text = "התוכן נעול בכספת Planet Express עד שהטריגרים יתקיימו.",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = PlanetExpressColors.WarningYellow
            )
        }

        Spacer(Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FuturamaButton(
                text = "פתח",
                onClick = onClick,
                bgColor = PlanetExpressColors.ShipMint,
                modifier = Modifier.weight(0.85f)
            )
            FuturamaButton(
                text = "שגר לבדיקה",
                onClick = onTestFire,
                bgColor = PlanetExpressColors.WarningYellow,
                leadingIcon = {
                    Icon(
                        Icons.Default.RocketLaunch,
                        contentDescription = null,
                        tint = PlanetExpressColors.ComicBlack,
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.weight(1.25f)
            )
            FuturamaIconButton(
                onClick = onDelete,
                bgColor = PlanetExpressColors.FryRed
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "מחק",
                    tint = PlanetExpressColors.TextLight
                )
            }
        }
    }
}
