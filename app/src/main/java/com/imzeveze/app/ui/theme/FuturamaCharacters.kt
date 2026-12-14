package com.imzeveze.app.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imzeveze.app.R
import com.imzeveze.app.data.ImzevezeRule
import com.imzeveze.app.data.RuleStatus
import com.imzeveze.app.data.TriggerType

enum class PlanetExpressCrew(
    @DrawableRes val drawableRes: Int,
    val displayNameHe: String,
    val roleHe: String,
    val accentColor: Color,
    val quoteHeadline: String,
    val quoteBody: String
) {
    FRY(
        drawableRes = R.drawable.char_fry,
        displayNameHe = "פריי",
        roleHe = "שליח ראשי",
        accentColor = PlanetExpressColors.FryRed,
        quoteHeadline = "Shut up and take my trigger!",
        quoteBody = "תגדיר טריגר פעם אחת ואני כבר אזכור להקפיץ לך את הפתק בדיוק ברגע הנכון."
    ),
    LEELA(
        drawableRes = R.drawable.char_leela,
        displayNameHe = "לילה",
        roleHe = "קפטן הספינה",
        accentColor = PlanetExpressColors.LeelaPurple,
        quoteHeadline = "קפטן לילה על הגשר!",
        quoteBody = "כל חיישני הנהיגה, המיקום והטיסה של Planet Express נעולים על המטרה."
    ),
    BENDER(
        drawableRes = R.drawable.char_bender,
        displayNameHe = "בנדר",
        roleHe = "רובוט כיפוף",
        accentColor = PlanetExpressColors.SlurmGreen,
        quoteHeadline = "Bite my shiny metal trigger!",
        quoteBody = "בלוטות', טעינה וכספות סודיות? תשאיר את העבודה המלוכלכת לרובוט הכי טוב ביקום."
    ),
    PROFESSOR(
        drawableRes = R.drawable.char_professor,
        displayNameHe = "פרופסור",
        roleHe = "מדען ראשי",
        accentColor = PlanetExpressColors.ShipMint,
        quoteHeadline = "חדשות טובות, כולם!",
        quoteBody = "מנוע החומר האפל של imzeveze משלב תנאים חכמים בלי שרת ובלי ענן — 100% מדעי!"
    ),
    ZOIDBERG(
        drawableRes = R.drawable.char_zoidberg,
        displayNameHe = "זוידברג",
        roleHe = "רופא הספינה",
        accentColor = PlanetExpressColors.WarningYellow,
        quoteHeadline = "Why not Zoidberg?!",
        quoteBody = "לא בא לך לבנות חוק מאפס? תציץ בתבניות המוכנות — וופ וופ וופ וופ!"
    );

    companion object {
        fun fromNameOrNull(name: String): PlanetExpressCrew? =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) }

        fun forRule(rule: ImzevezeRule): PlanetExpressCrew {
            fromNameOrNull(rule.crewMember)?.let { return it }
            if (rule.status == RuleStatus.LOCKED_DELIVERY) return BENDER
            val firstType = rule.conditions.firstOrNull()?.type
            return when {
                rule.conditions.size > 1 && firstType == TriggerType.WEATHER_RAIN -> ZOIDBERG
                firstType == TriggerType.BLUETOOTH_CONNECT ||
                    firstType == TriggerType.BLUETOOTH_DISCONNECT ||
                    firstType == TriggerType.POWER_CONNECTED ||
                    firstType == TriggerType.POWER_DISCONNECTED -> BENDER
                firstType == TriggerType.DRIVING_ENTER ||
                    firstType == TriggerType.DRIVING_EXIT ||
                    firstType == TriggerType.LOCATION_ENTER ||
                    firstType == TriggerType.LOCATION_EXIT -> LEELA
                firstType == TriggerType.WEATHER_RAIN ||
                    firstType == TriggerType.WEATHER_TEMP_ABOVE ||
                    firstType == TriggerType.WEATHER_TEMP_BELOW -> ZOIDBERG
                rule.conditions.size > 1 -> PROFESSOR
                else -> FRY
            }
        }
    }
}

/**
 * Circular cel-shaded Futurama crew portrait with thick #000000 ink outline & hard offset comic shadow.
 */
@Composable
fun CrewAvatarBadge(
    crew: PlanetExpressCrew,
    size: Dp = 54.dp,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shift by animateDpAsState(
        targetValue = if (pressed && onClick != null) 2.5.dp else 0.dp,
        animationSpec = tween(durationMillis = 65),
        label = "crewAvatarPress"
    )
    val ringColor = if (selected) crew.accentColor else PlanetExpressColors.ComicBlack
    val ringWidth = if (selected) 3.5.dp else 2.5.dp

    Box(modifier = modifier.padding(end = 3.dp, bottom = 3.dp).size(size)) {
        // Hard solid #000000 circular shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .clip(CircleShape)
                .background(PlanetExpressColors.ComicBlack)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset { IntOffset(shift.roundToPx(), shift.roundToPx()) }
                .clip(CircleShape)
                .background(PlanetExpressColors.SpaceNavy)
                .border(ringWidth, ringColor, CircleShape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = crew.drawableRes),
                contentDescription = crew.displayNameHe,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (selected) 2.dp else 0.dp)
                    .clip(CircleShape)
            )
        }
    }
}

/**
 * Cel-shaded Futurama character comic speech bubble using any Planet Express Crew portrait!
 */
@Composable
fun CrewSpeechBubble(
    crew: PlanetExpressCrew,
    headline: String = crew.quoteHeadline,
    body: String = crew.quoteBody,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CrewAvatarBadge(crew = crew, size = 66.dp, selected = true)

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(end = 4.dp, bottom = 4.dp)
                .comicShadow(cornerRadius = 14.dp, offsetX = 4.dp, offsetY = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PlanetExpressColors.SpeechCream)
                    .border(3.dp, PlanetExpressColors.ComicBlack, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(crew.accentColor)
                            .border(1.5.dp, PlanetExpressColors.ComicBlack, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = crew.displayNameHe,
                            color = if (crew == PlanetExpressCrew.FRY || crew == PlanetExpressCrew.LEELA) {
                                PlanetExpressColors.TextLight
                            } else {
                                PlanetExpressColors.ComicBlack
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Text(
                        text = headline,
                        color = PlanetExpressColors.FryRed,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = body,
                    color = PlanetExpressColors.ComicBlack,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Interactive Planet Express Crew Roster Strip for the Dashboard:
 * Tap any character (Fry, Leela, Bender, Professor, Zoidberg) to pop up their comic quote bubble!
 */
@Composable
fun PlanetExpressCrewBar(
    selectedCrew: PlanetExpressCrew?,
    onToggleCrew: (PlanetExpressCrew) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlanetExpressCrew.entries.forEach { crew ->
                val isSelected = selectedCrew == crew
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    CrewAvatarBadge(
                        crew = crew,
                        size = 52.dp,
                        selected = isSelected,
                        onClick = { onToggleCrew(crew) }
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = crew.displayNameHe,
                        color = if (isSelected) crew.accentColor else PlanetExpressColors.BenderMetal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }

        AnimatedVisibility(visible = selectedCrew != null) {
            selectedCrew?.let { crew ->
                Column {
                    Spacer(Modifier.height(8.dp))
                    CrewSpeechBubble(crew = crew)
                }
            }
        }
    }
}

/**
 * Crew Member Selector for RuleBuilderScreen so users can pick which character leads their rule!
 */
@Composable
fun CrewPickerRow(
    selectedCrew: PlanetExpressCrew,
    onSelect: (PlanetExpressCrew) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlanetExpressCrew.entries.forEach { crew ->
            val isSelected = crew == selectedCrew
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                CrewAvatarBadge(
                    crew = crew,
                    size = 50.dp,
                    selected = isSelected,
                    onClick = { onSelect(crew) }
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = crew.displayNameHe,
                    color = if (isSelected) crew.accentColor else PlanetExpressColors.BenderMetal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }
    }
}
