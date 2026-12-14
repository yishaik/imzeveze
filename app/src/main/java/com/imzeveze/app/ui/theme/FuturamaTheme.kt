package com.imzeveze.app.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object PlanetExpressColors {
    // New New York retro-sci-fi 3000s palette
    val SpaceNavy = Color(0xFF0D1B2A)          // Deep Teal-Space top
    val SpacePurple = Color(0xFF1B1438)        // Retro Space Purple bottom
    val CrtDark = Color(0xFF14263B)            // Panel surface
    val CrtCardAlt = Color(0xFF1C334E)         // Header / alt panel
    val CrtScreen = Color(0xFF071B15)          // Phosphor CRT screen
    val ShipMint = Color(0xFF5CE1C6)           // Planet Express Ship Mint
    val ShipMintLight = Color(0xFF9DF5E3)
    val ShipMintDark = Color(0xFF34A892)
    val TubeGreen = Color(0xFF2EC4B6)          // Delivery Tube Glass Green
    val FryRed = Color(0xFFE63946)             // Fry Red
    val FryRedDark = Color(0xFFB0222E)
    val SlurmGreen = Color(0xFFB8F227)         // Slurm Neon Lime
    val LeelaPurple = Color(0xFF8B5CF6)
    val BenderMetal = Color(0xFFA8B8C8)        // Bender Steel
    val BenderMetalLight = Color(0xFFD5E2EE)
    val WarningYellow = Color(0xFFFFD147)
    val ComicBlack = Color(0xFF000000)         // Pure comic ink black
    val SpeechCream = Color(0xFFFFFBEA)        // Comic speech bubble paper
    val TextLight = Color(0xFFF6FAFD)
}

private val FuturamaColorScheme = darkColorScheme(
    primary = PlanetExpressColors.ShipMint,
    onPrimary = PlanetExpressColors.ComicBlack,
    secondary = PlanetExpressColors.FryRed,
    onSecondary = Color.White,
    tertiary = PlanetExpressColors.SlurmGreen,
    onTertiary = PlanetExpressColors.ComicBlack,
    background = PlanetExpressColors.SpaceNavy,
    onBackground = PlanetExpressColors.TextLight,
    surface = PlanetExpressColors.CrtDark,
    onSurface = PlanetExpressColors.TextLight,
    surfaceVariant = PlanetExpressColors.CrtCardAlt,
    onSurfaceVariant = PlanetExpressColors.BenderMetal,
    outline = PlanetExpressColors.ShipMint
)

@Composable
fun FuturamaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FuturamaColorScheme,
        content = content
    )
}

/**
 * Hard solid #000000 offset comic shadow (4dp X, 4dp Y by default) — zero soft blur.
 */
fun Modifier.comicShadow(
    cornerRadius: Dp = 14.dp,
    offsetX: Dp = 4.dp,
    offsetY: Dp = 4.dp,
    color: Color = PlanetExpressColors.ComicBlack
): Modifier = this.drawBehind {
    drawRoundRect(
        color = color,
        topLeft = Offset(offsetX.toPx(), offsetY.toPx()),
        size = size,
        cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
    )
}

/**
 * Vibrant New New York Year-3000 Deep Teal -> Retro Purple space backdrop
 * with subtle starfield, orbital rings, and faint CRT scanlines.
 */
@Composable
fun FuturamaBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PlanetExpressColors.SpaceNavy,
                        Color(0xFF141B35),
                        PlanetExpressColors.SpacePurple
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Retro-sci-fi orbital arcs
            drawCircle(
                color = PlanetExpressColors.TubeGreen.copy(alpha = 0.08f),
                radius = w * 0.62f,
                center = Offset(w * 0.88f, h * 0.14f),
                style = Stroke(width = 2.5.dp.toPx())
            )
            drawCircle(
                color = PlanetExpressColors.ShipMint.copy(alpha = 0.05f),
                radius = w * 0.45f,
                center = Offset(w * 0.10f, h * 0.80f),
                style = Stroke(width = 2.5.dp.toPx())
            )

            // Crisp retro 3000s stars
            val stars = listOf(
                Triple(0.09f, 0.09f, PlanetExpressColors.WarningYellow),
                Triple(0.26f, 0.17f, PlanetExpressColors.TextLight),
                Triple(0.80f, 0.12f, PlanetExpressColors.ShipMint),
                Triple(0.92f, 0.25f, PlanetExpressColors.SlurmGreen),
                Triple(0.14f, 0.37f, PlanetExpressColors.TubeGreen),
                Triple(0.87f, 0.47f, PlanetExpressColors.TextLight),
                Triple(0.08f, 0.62f, PlanetExpressColors.WarningYellow),
                Triple(0.91f, 0.72f, PlanetExpressColors.ShipMint),
                Triple(0.22f, 0.84f, PlanetExpressColors.SlurmGreen),
                Triple(0.75f, 0.90f, PlanetExpressColors.WarningYellow)
            )
            stars.forEachIndexed { idx, (fx, fy, c) ->
                val r = if (idx % 3 == 0) 2.4.dp.toPx() else 1.5.dp.toPx()
                drawCircle(
                    color = c.copy(alpha = 0.50f),
                    radius = r,
                    center = Offset(w * fx, h * fy)
                )
            }

            // Faint CRT scanlines
            val step = 6.dp.toPx()
            var y = 0f
            while (y < h) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.09f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
                y += step
            }
        }
        content()
    }
}

/**
 * Diagonal Planet Express caution tape header for Classified / Locked Deliveries.
 */
@Composable
fun HazardStripeBar(
    modifier: Modifier = Modifier,
    height: Dp = 11.dp
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(PlanetExpressColors.WarningYellow)
    ) {
        val stripeW = 14.dp.toPx()
        var x = -size.height
        while (x < size.width + size.height) {
            val path = Path().apply {
                moveTo(x, size.height)
                lineTo(x + stripeW * 0.55f, size.height)
                lineTo(x + stripeW * 0.55f + size.height, 0f)
                lineTo(x + size.height, 0f)
                close()
            }
            drawPath(path, color = PlanetExpressColors.FryRed)
            x += stripeW * 1.15f
        }
        drawLine(
            color = PlanetExpressColors.ComicBlack,
            start = Offset(0f, size.height),
            end = Offset(size.width, size.height),
            strokeWidth = 3.dp.toPx()
        )
    }
}

/**
 * True cel-shaded Futurama comic card:
 * - Solid #000000 hard shadow offset by (4dp, 4dp)
 * - Thick 3dp #000000 comic ink border
 * - Optional accent header bar or diagonal classified hazard stripes
 */
@Composable
fun ComicCard(
    modifier: Modifier = Modifier,
    containerColor: Color = PlanetExpressColors.CrtDark,
    borderColor: Color = PlanetExpressColors.ComicBlack,
    accentBarColor: Color? = null,
    cornerRadius: Dp = 14.dp,
    hazardStripes: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .padding(end = 4.dp, bottom = 4.dp)
            .comicShadow(cornerRadius = cornerRadius, offsetX = 4.dp, offsetY = 4.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            border = BorderStroke(3.dp, borderColor)
        ) {
            Column {
                if (hazardStripes) {
                    HazardStripeBar(height = 11.dp)
                } else if (accentBarColor != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(accentBarColor)
                    )
                    HorizontalDivider(thickness = 2.5.dp, color = PlanetExpressColors.ComicBlack)
                }
                Column(
                    modifier = Modifier.padding(14.dp),
                    content = content
                )
            }
        }
    }
}

/**
 * Chunky comic badge with thick ink outline and crisp hard black shadow.
 */
@Composable
fun PlanetExpressBadge(
    text: String,
    bgColor: Color = PlanetExpressColors.ShipMint,
    textColor: Color = PlanetExpressColors.ComicBlack
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .padding(end = 2.dp, bottom = 2.dp)
            .comicShadow(cornerRadius = 8.dp, offsetX = 2.dp, offsetY = 2.dp)
    ) {
        Surface(
            shape = shape,
            color = bgColor,
            border = BorderStroke(2.dp, PlanetExpressColors.ComicBlack)
        ) {
            Text(
                text = text,
                color = textColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

/**
 * Chunky, tactile 3D cel-shaded comic button that visibly presses INTO its #000000 shadow!
 */
@Composable
fun FuturamaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bgColor: Color = PlanetExpressColors.SlurmGreen,
    contentColor: Color = PlanetExpressColors.ComicBlack,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shift by animateDpAsState(
        targetValue = if (pressed) 3.dp else 0.dp,
        animationSpec = tween(durationMillis = 65),
        label = "comicBtnPress"
    )
    val shape = RoundedCornerShape(12.dp)

    Box(modifier = modifier.padding(end = 4.dp, bottom = 4.dp)) {
        // Stationary solid #000000 comic shadow underneath
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .clip(shape)
                .background(PlanetExpressColors.ComicBlack)
        )
        // Pressable button face translating directly into the black shadow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(shift.roundToPx(), shift.roundToPx()) }
                .clip(shape)
                .background(bgColor)
                .border(3.dp, PlanetExpressColors.ComicBlack, shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
        ) {
            // Cel-shaded glossy highlight bar along top edge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Color.White.copy(alpha = 0.28f))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    color = contentColor,
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Tactile 3D comic square icon button that presses visibly into its hard black shadow.
 */
@Composable
fun FuturamaIconButton(
    onClick: () -> Unit,
    bgColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shift by animateDpAsState(
        targetValue = if (pressed) 2.5.dp else 0.dp,
        animationSpec = tween(durationMillis = 65),
        label = "comicIconPress"
    )
    val shape = RoundedCornerShape(10.dp)

    Box(modifier = modifier.padding(end = 3.dp, bottom = 3.dp).size(40.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .clip(shape)
                .background(PlanetExpressColors.ComicBlack)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset { IntOffset(shift.roundToPx(), shift.roundToPx()) }
                .clip(shape)
                .background(bgColor)
                .border(2.5.dp, PlanetExpressColors.ComicBlack, shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

/**
 * Retro CRT phosphor terminal box for trigger conditions and ship logs.
 */
@Composable
fun CrtReadoutBox(
    modifier: Modifier = Modifier,
    borderColor: Color = PlanetExpressColors.TubeGreen,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PlanetExpressColors.CrtScreen)
            .border(2.5.dp, borderColor, shape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        content = content
    )
}

/**
 * Planet Express Ship Bridge header with dual mint + Fry-red livery stripe & thick black ink trim.
 */
@Composable
fun FuturamaTopBar(
    title: String,
    subtitle: String? = null,
    titleColor: Color = PlanetExpressColors.WarningYellow,
    leading: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        PlanetExpressColors.CrtCardAlt,
                        PlanetExpressColors.CrtDark
                    )
                )
            )
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = titleColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    maxLines = 1
                )
                if (!subtitle.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(PlanetExpressColors.SlurmGreen)
                                .border(1.5.dp, PlanetExpressColors.ComicBlack, CircleShape)
                        )
                        Text(
                            text = subtitle,
                            color = PlanetExpressColors.ShipMint,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
            if (actions != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions
                )
            }
        }
        // Signature Planet Express hull livery stripes + 3dp black ink border
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(PlanetExpressColors.ShipMint)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(PlanetExpressColors.FryRed)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(PlanetExpressColors.ComicBlack)
        )
    }
}

@Composable
fun futuramaTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = PlanetExpressColors.SpaceNavy,
    unfocusedContainerColor = PlanetExpressColors.SpaceNavy,
    focusedBorderColor = PlanetExpressColors.ShipMint,
    unfocusedBorderColor = PlanetExpressColors.BenderMetal.copy(alpha = 0.65f),
    focusedLabelColor = PlanetExpressColors.ShipMint,
    unfocusedLabelColor = PlanetExpressColors.BenderMetal,
    cursorColor = PlanetExpressColors.SlurmGreen,
    focusedTextColor = PlanetExpressColors.TextLight,
    unfocusedTextColor = PlanetExpressColors.TextLight
)
