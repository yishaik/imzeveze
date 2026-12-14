package com.imzeveze.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object PlanetExpressColors {
    val SpaceNavy = Color(0xFF0A1124)
    val SpaceTeal = Color(0xFF0E233A)
    val CrtDark = Color(0xFF142842)
    val CrtCardAlt = Color(0xFF1A3352)
    val CrtScreen = Color(0xFF071A13)
    val ShipMint = Color(0xFF66D1B8)
    val ShipMintLight = Color(0xFF9AF0DB)
    val ShipMintDark = Color(0xFF3E9C86)
    val FryRed = Color(0xFFE84A36)
    val FryRedDark = Color(0xFFB33222)
    val SlurmGreen = Color(0xFFA8E61D)
    val LeelaPurple = Color(0xFF9B6BFF)
    val BenderMetal = Color(0xFFA8BACD)
    val BenderMetalLight = Color(0xFFD2E2F2)
    val WarningYellow = Color(0xFFFFD147)
    val ComicBlack = Color(0xFF050810)
    val TextLight = Color(0xFFF4F8FC)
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
 * Draws a crisp Matt Groening / cartoon hard offset comic shadow behind any rounded container.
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
 * Year-3000 New New York / Space CRT backdrop with starry sky, subtle radar arcs, and faint scanlines.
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
                        PlanetExpressColors.SpaceTeal,
                        PlanetExpressColors.SpaceNavy
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle retro-futuristic orbital rings
            drawCircle(
                color = PlanetExpressColors.ShipMint.copy(alpha = 0.06f),
                radius = w * 0.65f,
                center = Offset(w * 0.88f, h * 0.14f),
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = PlanetExpressColors.FryRed.copy(alpha = 0.05f),
                radius = w * 0.42f,
                center = Offset(w * 0.12f, h * 0.82f),
                style = Stroke(width = 2.dp.toPx())
            )

            // Crisp retro starfield dots
            val stars = listOf(
                Triple(0.10f, 0.08f, PlanetExpressColors.WarningYellow),
                Triple(0.24f, 0.16f, PlanetExpressColors.TextLight),
                Triple(0.78f, 0.11f, PlanetExpressColors.ShipMint),
                Triple(0.91f, 0.22f, PlanetExpressColors.WarningYellow),
                Triple(0.15f, 0.35f, PlanetExpressColors.ShipMint),
                Triple(0.86f, 0.44f, PlanetExpressColors.TextLight),
                Triple(0.08f, 0.58f, PlanetExpressColors.SlurmGreen),
                Triple(0.92f, 0.68f, PlanetExpressColors.WarningYellow),
                Triple(0.22f, 0.79f, PlanetExpressColors.TextLight),
                Triple(0.76f, 0.87f, PlanetExpressColors.ShipMint),
                Triple(0.48f, 0.93f, PlanetExpressColors.WarningYellow)
            )
            stars.forEachIndexed { idx, (fx, fy, c) ->
                val r = if (idx % 3 == 0) 2.2.dp.toPx() else 1.4.dp.toPx()
                drawCircle(
                    color = c.copy(alpha = 0.45f),
                    radius = r,
                    center = Offset(w * fx, h * fy)
                )
            }

            // Very subtle retro CRT horizontal scanlines
            val step = 6.dp.toPx()
            var y = 0f
            while (y < h) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.10f),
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
 * Diagonal Planet Express caution tape bar for classified / locked deliveries.
 */
@Composable
fun HazardStripeBar(
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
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
        // Bottom ink divider
        drawLine(
            color = PlanetExpressColors.ComicBlack,
            start = Offset(0f, size.height),
            end = Offset(size.width, size.height),
            strokeWidth = 2.dp.toPx()
        )
    }
}

/**
 * Signature Futurama cel-shaded cartoon panel with bold ink outline and hard comic offset shadow.
 */
@Composable
fun ComicCard(
    modifier: Modifier = Modifier,
    containerColor: Color = PlanetExpressColors.CrtDark,
    borderColor: Color = PlanetExpressColors.ComicBlack,
    accentBarColor: Color? = null,
    cornerRadius: Dp = 16.dp,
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
            border = BorderStroke(2.5.dp, borderColor)
        ) {
            Column {
                if (hazardStripes) {
                    HazardStripeBar(height = 10.dp)
                } else if (accentBarColor != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(accentBarColor)
                    )
                    HorizontalDivider(thickness = 2.dp, color = PlanetExpressColors.ComicBlack)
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
 * Chunky cartoon pill badge with ink outline and crisp hard shadow.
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
            border = BorderStroke(1.8.dp, PlanetExpressColors.ComicBlack)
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
 * Cel-shaded Futurama cartoon button with thick ink border, top gloss bar, and hard comic shadow.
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
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .padding(end = 3.dp, bottom = 3.dp)
            .comicShadow(cornerRadius = 12.dp, offsetX = 3.dp, offsetY = 3.dp)
            .clip(shape)
            .background(bgColor)
            .border(2.5.dp, PlanetExpressColors.ComicBlack, shape)
            .clickable(onClick = onClick)
    ) {
        // Classic cartoon cel-shaded top gloss highlight
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(Color.White.copy(alpha = 0.25f))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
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
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/**
 * Chunky cartoon icon button for the Planet Express console header.
 */
@Composable
fun FuturamaIconButton(
    onClick: () -> Unit,
    bgColor: Color,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .padding(end = 2.dp, bottom = 2.dp)
            .comicShadow(cornerRadius = 10.dp, offsetX = 2.dp, offsetY = 2.dp)
            .size(40.dp)
            .clip(shape)
            .background(bgColor)
            .border(2.dp, PlanetExpressColors.ComicBlack, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * Retro CRT green-on-black terminal readout box for IF-conditions and logs.
 */
@Composable
fun CrtReadoutBox(
    modifier: Modifier = Modifier,
    borderColor: Color = PlanetExpressColors.ShipMintDark,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PlanetExpressColors.CrtScreen)
            .border(2.dp, borderColor, shape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        content = content
    )
}

/**
 * Planet Express ship-bridge top console header with iconic mint+red ship racing stripe trim.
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
                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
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
                                .border(1.dp, PlanetExpressColors.ComicBlack, CircleShape)
                        )
                        Text(
                            text = subtitle,
                            color = PlanetExpressColors.ShipMint,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (actions != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions
                )
            }
        }
        // Iconic Planet Express dual livery stripe (ShipMint + FryRed + ComicBlack)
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
                .height(2.5.dp)
                .background(PlanetExpressColors.ComicBlack)
        )
    }
}

@Composable
fun futuramaTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = PlanetExpressColors.SpaceNavy,
    unfocusedContainerColor = PlanetExpressColors.SpaceNavy,
    focusedBorderColor = PlanetExpressColors.ShipMint,
    unfocusedBorderColor = PlanetExpressColors.BenderMetal.copy(alpha = 0.55f),
    focusedLabelColor = PlanetExpressColors.ShipMint,
    unfocusedLabelColor = PlanetExpressColors.BenderMetal,
    cursorColor = PlanetExpressColors.SlurmGreen,
    focusedTextColor = PlanetExpressColors.TextLight,
    unfocusedTextColor = PlanetExpressColors.TextLight
)
