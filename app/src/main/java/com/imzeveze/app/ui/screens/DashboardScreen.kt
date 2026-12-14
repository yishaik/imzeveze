package com.imzeveze.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.imzeveze.app.data.ImzevezeRule
import com.imzeveze.app.data.RuleStatus
import com.imzeveze.app.ui.theme.ComicCard
import com.imzeveze.app.ui.theme.PlanetExpressBadge
import com.imzeveze.app.ui.theme.PlanetExpressColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    rules: List<ImzevezeRule>,
    onCreateRule: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenRuleDetail: (ImzevezeRule) -> Unit,
    onToggleRule: (ImzevezeRule) -> Unit,
    onDeleteRule: (ImzevezeRule) -> Unit,
    onTestFire: (ImzevezeRule) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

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

    Scaffold(
        containerColor = PlanetExpressColors.SpaceNavy,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PlanetExpressColors.CrtDark,
                    titleContentColor = PlanetExpressColors.ShipMint
                ),
                title = {
                    Column {
                        Text("IMZEVEZE 🚀", fontWeight = FontWeight.Black)
                        Text(
                            "Planet Express Trigger Engine",
                            style = MaterialTheme.typography.labelSmall,
                            color = PlanetExpressColors.SlurmGreen
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenTemplates) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "תבניות", tint = PlanetExpressColors.WarningYellow)
                    }
                    IconButton(onClick = onOpenLogs) {
                        Icon(Icons.Default.Terminal, contentDescription = "יומן אירועים", tint = PlanetExpressColors.SlurmGreen)
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Build, contentDescription = "מנועי חומר אפל", tint = PlanetExpressColors.ShipMint)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateRule,
                containerColor = PlanetExpressColors.FryRed,
                contentColor = PlanetExpressColors.TextLight,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("חוק חדש", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 14.dp)
        ) {
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("חיפוש חוק או תגית...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PlanetExpressColors.CrtDark,
                contentColor = PlanetExpressColors.ShipMint
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("פעילים") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("כספת 📦") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("היסטוריה") })
            }

            Spacer(Modifier.height(12.dp))

            if (filteredRules.isEmpty()) {
                ComicCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentBarColor = PlanetExpressColors.BenderMetal
                ) {
                    Text(
                        "🤖 Bite my shiny metal...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = PlanetExpressColors.ShipMint
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "אין עדיין חוקים בלשונית הזו. לחץ על 'חוק חדש' או בחר תבנית מוכנה למעלה.",
                        color = PlanetExpressColors.BenderMetal
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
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

@Composable
private fun RuleCardItem(
    rule: ImzevezeRule,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onTestFire: () -> Unit
) {
    val accent = when {
        rule.status == RuleStatus.LOCKED_DELIVERY -> PlanetExpressColors.FryRed
        rule.enabled -> PlanetExpressColors.SlurmGreen
        else -> PlanetExpressColors.BenderMetal
    }

    ComicCard(
        modifier = Modifier.fillMaxWidth(),
        accentBarColor = accent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    PlanetExpressBadge(text = rule.tag)
                    if (rule.speakAloudTts) {
                        PlanetExpressBadge(text = "🔊 TTS", bgColor = PlanetExpressColors.WarningYellow)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (rule.status == RuleStatus.LOCKED_DELIVERY) "📦 משלוח מסווג: ${rule.title}" else rule.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Switch(checked = rule.enabled, onCheckedChange = { onToggle() })
        }

        Spacer(Modifier.height(8.dp))

        val conditionSummary = rule.conditions.joinToString(" ${rule.logicOperator.labelHe} ") {
            "${it.type.emoji} ${it.describeHe()}"
        }
        Text(
            text = "אם: $conditionSummary",
            style = MaterialTheme.typography.bodySmall,
            color = PlanetExpressColors.ShipMint
        )

        if (rule.status != RuleStatus.LOCKED_DELIVERY) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = rule.message,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2
            )
        } else {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "🔒 התוכן נעול עד שהטריגרים יתקיימו.",
                style = MaterialTheme.typography.bodySmall,
                color = PlanetExpressColors.WarningYellow
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onClick) { Text("פתח") }
            OutlinedButton(onClick = onTestFire) { Text("🚀 שגר לבדיקה") }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "מחק", tint = PlanetExpressColors.FryRed)
            }
        }
    }
}
