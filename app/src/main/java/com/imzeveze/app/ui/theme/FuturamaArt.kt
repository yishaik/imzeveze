package com.imzeveze.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imzeveze.app.data.TriggerType

/**
 * Custom Compose Canvas Planet Express Ship illustration for the Dashboard header:
 * Mint fuselage (#5CE1C6), Fry Red racing stripe (#E63946), curved dorsal fin,
 * panoramic cockpit windshield, side delta wing, and glowing yellow thruster blast.
 */
@Composable
fun PlanetExpressShipEmblem(modifier: Modifier = Modifier.size(52.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val ink = Stroke(width = s * 0.048f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Hard offset comic shadow + FryRed/Yellow Planet Express badge ring
        drawCircle(
            color = PlanetExpressColors.ComicBlack,
            radius = s * 0.47f,
            center = Offset(cx + s * 0.045f, cy + s * 0.045f)
        )
        drawCircle(color = PlanetExpressColors.FryRed, radius = s * 0.47f, center = Offset(cx, cy))
        drawCircle(color = PlanetExpressColors.ComicBlack, radius = s * 0.47f, center = Offset(cx, cy), style = ink)
        drawCircle(color = PlanetExpressColors.WarningYellow, radius = s * 0.40f, center = Offset(cx, cy))
        drawCircle(color = PlanetExpressColors.SpaceNavy, radius = s * 0.35f, center = Offset(cx, cy))

        rotate(degrees = -22f, pivot = Offset(cx, cy)) {
            // Glowing yellow-orange thruster plume
            val flameOuter = Path().apply {
                moveTo(cx - s * 0.21f, cy - s * 0.055f)
                quadraticTo(cx - s * 0.36f, cy, cx - s * 0.42f, cy + s * 0.01f)
                quadraticTo(cx - s * 0.35f, cy + s * 0.09f, cx - s * 0.21f, cy + s * 0.075f)
                close()
            }
            drawPath(flameOuter, color = PlanetExpressColors.FryRed)
            drawPath(flameOuter, color = PlanetExpressColors.ComicBlack, style = ink)

            val flameInner = Path().apply {
                moveTo(cx - s * 0.21f, cy - s * 0.025f)
                quadraticTo(cx - s * 0.32f, cy + s * 0.01f, cx - s * 0.35f, cy + s * 0.01f)
                quadraticTo(cx - s * 0.30f, cy + s * 0.055f, cx - s * 0.21f, cy + s * 0.05f)
                close()
            }
            drawPath(flameInner, color = PlanetExpressColors.WarningYellow)

            // Curved dorsal tail fin with red top edge
            val dorsalFin = Path().apply {
                moveTo(cx - s * 0.03f, cy - s * 0.10f)
                cubicTo(cx - s * 0.12f, cy - s * 0.27f, cx - s * 0.24f, cy - s * 0.30f, cx - s * 0.28f, cy - s * 0.24f)
                cubicTo(cx - s * 0.23f, cy - s * 0.17f, cx - s * 0.21f, cy - s * 0.09f, cx - s * 0.18f, cy - s * 0.05f)
                close()
            }
            drawPath(dorsalFin, color = PlanetExpressColors.ShipMint)
            drawPath(dorsalFin, color = PlanetExpressColors.ComicBlack, style = ink)

            // Plump mint-green Planet Express fuselage
            val hull = Path().apply {
                moveTo(cx + s * 0.32f, cy + s * 0.02f)
                cubicTo(cx + s * 0.29f, cy - s * 0.14f, cx + s * 0.08f, cy - s * 0.18f, cx - s * 0.06f, cy - s * 0.12f)
                cubicTo(cx - s * 0.16f, cy - s * 0.08f, cx - s * 0.22f, cy - s * 0.06f, cx - s * 0.23f, cy - s * 0.05f)
                lineTo(cx - s * 0.23f, cy + s * 0.07f)
                cubicTo(cx - s * 0.15f, cy + s * 0.10f, cx + s * 0.05f, cy + s * 0.15f, cx + s * 0.19f, cy + s * 0.13f)
                cubicTo(cx + s * 0.28f, cy + s * 0.11f, cx + s * 0.33f, cy + s * 0.07f, cx + s * 0.32f, cy + s * 0.02f)
                close()
            }
            drawPath(hull, color = PlanetExpressColors.ShipMint)

            // Cel highlight
            val highlight = Path().apply {
                moveTo(cx + s * 0.23f, cy - s * 0.06f)
                quadraticTo(cx + s * 0.08f, cy - s * 0.14f, cx - s * 0.06f, cy - s * 0.09f)
                quadraticTo(cx + s * 0.08f, cy - s * 0.08f, cx + s * 0.23f, cy - s * 0.06f)
                close()
            }
            drawPath(highlight, color = PlanetExpressColors.ShipMintLight)

            // Fry Red horizontal racing stripe
            val stripe = Path().apply {
                moveTo(cx + s * 0.31f, cy + s * 0.03f)
                quadraticTo(cx + s * 0.05f, cy + s * 0.05f, cx - s * 0.23f, cy + s * 0.01f)
                lineTo(cx - s * 0.23f, cy + s * 0.055f)
                quadraticTo(cx + s * 0.05f, cy + s * 0.10f, cx + s * 0.29f, cy + s * 0.075f)
                close()
            }
            drawPath(stripe, color = PlanetExpressColors.FryRed)
            drawPath(hull, color = PlanetExpressColors.ComicBlack, style = ink)

            // Panoramic dark cockpit window
            val windshield = Path().apply {
                moveTo(cx + s * 0.22f, cy - s * 0.02f)
                cubicTo(cx + s * 0.20f, cy - s * 0.11f, cx + s * 0.08f, cy - s * 0.12f, cx + s * 0.04f, cy - s * 0.04f)
                quadraticTo(cx + s * 0.12f, cy - s * 0.01f, cx + s * 0.22f, cy - s * 0.02f)
                close()
            }
            drawPath(windshield, color = PlanetExpressColors.CrtDark)
            drawPath(windshield, color = PlanetExpressColors.ComicBlack, style = Stroke(width = s * 0.036f))
            drawLine(
                color = PlanetExpressColors.SlurmGreen,
                start = Offset(cx + s * 0.08f, cy - s * 0.065f),
                end = Offset(cx + s * 0.17f, cy - s * 0.055f),
                strokeWidth = s * 0.028f,
                cap = StrokeCap.Round
            )

            // Lower delta side wing
            val wing = Path().apply {
                moveTo(cx - s * 0.01f, cy + s * 0.05f)
                lineTo(cx - s * 0.19f, cy + s * 0.21f)
                lineTo(cx - s * 0.25f, cy + s * 0.18f)
                lineTo(cx - s * 0.14f, cy + s * 0.04f)
                close()
            }
            drawPath(wing, color = PlanetExpressColors.ShipMintDark)
            drawPath(wing, color = PlanetExpressColors.ComicBlack, style = ink)
        }
    }
}

/**
 * New New York Pneumatic Transport Tube engine status banner:
 * Translucent Delivery Tube Glass Green (#2EC4B6) cylinder with specular reflection,
 * brushed Bender Steel flanged end caps, hard #000000 comic shadow, and glowing live status capsule.
 */
@Composable
fun PneumaticTransportTubeBanner(
    engineRunning: Boolean,
    notificationsGranted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allGood = engineRunning && notificationsGranted
    val statusColor = if (allGood) PlanetExpressColors.SlurmGreen else PlanetExpressColors.WarningYellow
    val statusText = when {
        !notificationsGranted -> "התראות כבויות — הקש להפעלה מיידית"
        engineRunning -> "צינור המשלוחים פעיל • מנוע רקע מחובר"
        else -> "מנוע הרקע בהמתנה — הקש להפעלה"
    }
    val subLabel = if (allGood) "TUBE ONLINE" else "ACTION NEEDED"
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = 4.dp, bottom = 4.dp)
            .comicShadow(cornerRadius = 22.dp, offsetX = 4.dp, offsetY = 4.dp)
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        // Glass pneumatic tube canvas layer
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val capW = 14.dp.toPx()

            // Translucent Delivery Tube Glass Green vertical gradient
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PlanetExpressColors.TubeGreen.copy(alpha = 0.72f),
                        Color(0xFF145E5A).copy(alpha = 0.88f),
                        PlanetExpressColors.TubeGreen.copy(alpha = 0.55f)
                    )
                ),
                cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx())
            )

            // Crisp curved top glass specular reflection highlight
            drawRoundRect(
                color = Color.White.copy(alpha = 0.34f),
                topLeft = Offset(capW + 6.dp.toPx(), 4.dp.toPx()),
                size = Size((w - capW * 2 - 12.dp.toPx()).coerceAtLeast(0f), 6.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            // Subtle bottom glass bounce reflection
            drawRoundRect(
                color = PlanetExpressColors.ShipMintLight.copy(alpha = 0.20f),
                topLeft = Offset(capW + 14.dp.toPx(), h - 7.dp.toPx()),
                size = Size((w - capW * 2 - 28.dp.toPx()).coerceAtLeast(0f), 3.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )

            // Left & right brushed Bender Steel flanged tube caps
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(PlanetExpressColors.BenderMetalLight, PlanetExpressColors.BenderMetal, Color(0xFF6B7F93))
                ),
                topLeft = Offset(0f, 0f),
                size = Size(capW, h)
            )
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(PlanetExpressColors.BenderMetalLight, PlanetExpressColors.BenderMetal, Color(0xFF6B7F93))
                ),
                topLeft = Offset(w - capW, 0f),
                size = Size(capW, h)
            )
            // Vertical flange ink seams
            val seamStroke = 2.5.dp.toPx()
            drawLine(PlanetExpressColors.ComicBlack, Offset(capW, 0f), Offset(capW, h), seamStroke)
            drawLine(PlanetExpressColors.ComicBlack, Offset(w - capW, 0f), Offset(w - capW, h), seamStroke)
        }

        // Foreground capsule content inside the glass tube
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, PlanetExpressColors.ComicBlack, shape)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(statusColor)
                    .border(2.dp, PlanetExpressColors.ComicBlack, CircleShape)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = statusText,
                    color = PlanetExpressColors.TextLight,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(statusColor)
                    .border(2.dp, PlanetExpressColors.ComicBlack, RoundedCornerShape(8.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = subLabel,
                    color = PlanetExpressColors.ComicBlack,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

/**
 * Custom mini Canvas badge: Bender's antenna & visor for Bluetooth triggers.
 */
@Composable
fun BenderBluetoothBadge(modifier: Modifier = Modifier.size(36.dp)) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height)
        val cx = size.width / 2f
        val ink = Stroke(width = s * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Radio signal arcs around antenna
        drawArc(
            color = PlanetExpressColors.ShipMint,
            startAngle = -140f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = Offset(cx - s * 0.24f, s * 0.02f),
            size = Size(s * 0.48f, s * 0.24f),
            style = Stroke(width = s * 0.055f, cap = StrokeCap.Round)
        )

        // Antenna stalk & glowing ball
        drawLine(PlanetExpressColors.ComicBlack, Offset(cx, s * 0.32f), Offset(cx, s * 0.16f), s * 0.08f, StrokeCap.Round)
        drawCircle(PlanetExpressColors.SlurmGreen, radius = s * 0.075f, center = Offset(cx, s * 0.14f))
        drawCircle(PlanetExpressColors.ComicBlack, radius = s * 0.075f, center = Offset(cx, s * 0.14f), style = Stroke(s * 0.045f))

        // Bender steel head dome
        val headLeft = cx - s * 0.30f
        val headTop = s * 0.28f
        val headW = s * 0.60f
        val headH = s * 0.64f
        val dome = Path().apply {
            moveTo(headLeft, headTop + headH)
            lineTo(headLeft, headTop + s * 0.22f)
            cubicTo(headLeft, headTop - s * 0.02f, headLeft + headW, headTop - s * 0.02f, headLeft + headW, headTop + s * 0.22f)
            lineTo(headLeft + headW, headTop + headH)
            close()
        }
        drawPath(dome, PlanetExpressColors.BenderMetal)
        drawPath(dome, PlanetExpressColors.ComicBlack, style = ink)

        // Visor with two cartoon eyes + square pupils
        val vW = s * 0.72f
        val vH = s * 0.28f
        val vL = cx - vW / 2f
        val vT = s * 0.46f
        drawRoundRect(PlanetExpressColors.ComicBlack, Offset(vL, vT), Size(vW, vH), CornerRadius(vH / 2f, vH / 2f))
        val eyeY = vT + vH / 2f
        val eyeR = s * 0.105f
        listOf(cx - s * 0.125f, cx + s * 0.125f).forEach { ex ->
            drawCircle(Color(0xFFFFFCE6), eyeR, Offset(ex, eyeY))
            val ps = s * 0.06f
            drawRect(PlanetExpressColors.ComicBlack, Offset(ex - ps / 2f, eyeY - ps / 2f), Size(ps, ps))
        }
    }
}

/**
 * Custom mini Canvas badge: Hypnotoad concentric hypnotic rings for combined AND/OR logic.
 */
@Composable
fun HypnotoadLogicBadge(modifier: Modifier = Modifier.size(36.dp)) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height)
        val c = Offset(size.width / 2f, size.height / 2f)
        val rings = listOf(
            0.46f to PlanetExpressColors.ComicBlack,
            0.41f to PlanetExpressColors.SlurmGreen,
            0.33f to PlanetExpressColors.WarningYellow,
            0.25f to PlanetExpressColors.FryRed,
            0.17f to PlanetExpressColors.LeelaPurple,
            0.10f to PlanetExpressColors.SlurmGreen
        )
        rings.forEach { (ratio, col) ->
            drawCircle(color = col, radius = s * ratio, center = c)
        }
        // Horizontal toad pupil bar
        drawRoundRect(
            color = PlanetExpressColors.ComicBlack,
            topLeft = Offset(c.x - s * 0.15f, c.y - s * 0.045f),
            size = Size(s * 0.30f, s * 0.09f),
            cornerRadius = CornerRadius(s * 0.04f, s * 0.04f)
        )
        drawCircle(
            color = PlanetExpressColors.ComicBlack,
            radius = s * 0.46f,
            center = c,
            style = Stroke(width = s * 0.06f)
        )
    }
}

/**
 * Custom mini Canvas badge: Delivery Crate with red diagonal "CLASSIFIED" stamp for Locked Deliveries.
 */
@Composable
fun ClassifiedCrateBadge(modifier: Modifier = Modifier.size(40.dp)) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = minOf(size.width, size.height)
            val pad = s * 0.08f
            val boxSize = s - pad * 2f
            val ink = Stroke(width = s * 0.065f, join = StrokeJoin.Round)

            // Hard offset black shadow
            drawRoundRect(
                color = PlanetExpressColors.ComicBlack,
                topLeft = Offset(pad + s * 0.05f, pad + s * 0.05f),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(s * 0.10f, s * 0.10f)
            )
            // Crate wood/amber body
            drawRoundRect(
                color = Color(0xFFD99B43),
                topLeft = Offset(pad, pad),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(s * 0.10f, s * 0.10f)
            )
            // Cross slats
            drawLine(Color(0xFF9C661F), Offset(pad + s * 0.12f, pad + s * 0.12f), Offset(s - pad - s * 0.12f, s - pad - s * 0.12f), s * 0.08f)
            drawLine(Color(0xFF9C661F), Offset(s - pad - s * 0.12f, pad + s * 0.12f), Offset(pad + s * 0.12f, s - pad - s * 0.12f), s * 0.08f)
            drawRoundRect(
                color = PlanetExpressColors.ComicBlack,
                topLeft = Offset(pad, pad),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(s * 0.10f, s * 0.10f),
                style = ink
            )
            // Tilted bright red CLASSIFIED stamp bar
            rotate(degrees = -18f, pivot = Offset(size.width / 2f, size.height / 2f)) {
                drawRoundRect(
                    color = PlanetExpressColors.FryRed,
                    topLeft = Offset(s * 0.04f, s * 0.36f),
                    size = Size(s * 0.92f, s * 0.28f),
                    cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
                )
                drawRoundRect(
                    color = PlanetExpressColors.ComicBlack,
                    topLeft = Offset(s * 0.04f, s * 0.36f),
                    size = Size(s * 0.92f, s * 0.28f),
                    cornerRadius = CornerRadius(s * 0.05f, s * 0.05f),
                    style = Stroke(width = s * 0.045f)
                )
            }
        }
        Text(
            text = "TOP",
            color = PlanetExpressColors.WarningYellow,
            fontSize = 7.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace
        )
    }
}

/**
 * Custom Canvas badge automatically chosen for any TriggerType (no generic emojis).
 */
@Composable
fun TriggerTypeCanvasBadge(
    type: TriggerType,
    modifier: Modifier = Modifier.size(34.dp)
) {
    when (type) {
        TriggerType.BLUETOOTH_CONNECT, TriggerType.BLUETOOTH_DISCONNECT -> {
            BenderBluetoothBadge(modifier = modifier)
        }
        TriggerType.DRIVING_ENTER, TriggerType.DRIVING_EXIT -> {
            PlanetExpressShipEmblem(modifier = modifier)
        }
        else -> {
            // Crisp comic circle icon drawn on Canvas per trigger category
            Canvas(modifier = modifier) {
                val s = minOf(size.width, size.height)
                val c = Offset(size.width / 2f, size.height / 2f)
                val bg = when (type) {
                    TriggerType.POWER_CONNECTED, TriggerType.POWER_DISCONNECTED -> PlanetExpressColors.WarningYellow
                    TriggerType.WEATHER_RAIN, TriggerType.WEATHER_TEMP_ABOVE, TriggerType.WEATHER_TEMP_BELOW -> PlanetExpressColors.TubeGreen
                    TriggerType.LOCATION_ENTER, TriggerType.LOCATION_EXIT -> PlanetExpressColors.FryRed
                    TriggerType.TIME_WINDOW -> PlanetExpressColors.LeelaPurple
                    TriggerType.WIFI_CONNECTED -> PlanetExpressColors.ShipMint
                    else -> PlanetExpressColors.BenderMetal
                }
                drawCircle(PlanetExpressColors.ComicBlack, s * 0.45f, Offset(c.x + s * 0.04f, c.y + s * 0.04f))
                drawCircle(bg, s * 0.45f, c)
                drawCircle(PlanetExpressColors.ComicBlack, s * 0.45f, c, style = Stroke(s * 0.07f))

                when (type) {
                    TriggerType.POWER_CONNECTED, TriggerType.POWER_DISCONNECTED -> {
                        // Lightning bolt
                        val bolt = Path().apply {
                            moveTo(c.x + s * 0.05f, c.y - s * 0.25f)
                            lineTo(c.x - s * 0.14f, c.y + s * 0.03f)
                            lineTo(c.x + s * 0.01f, c.y + s * 0.03f)
                            lineTo(c.x - s * 0.06f, c.y + s * 0.26f)
                            lineTo(c.x + s * 0.15f, c.y - s * 0.03f)
                            lineTo(c.x, c.y - s * 0.03f)
                            close()
                        }
                        drawPath(bolt, PlanetExpressColors.ComicBlack)
                    }
                    TriggerType.TIME_WINDOW -> {
                        drawCircle(Color.White, s * 0.24f, c)
                        drawCircle(PlanetExpressColors.ComicBlack, s * 0.24f, c, style = Stroke(s * 0.055f))
                        drawLine(PlanetExpressColors.ComicBlack, c, Offset(c.x, c.y - s * 0.14f), s * 0.055f, StrokeCap.Round)
                        drawLine(PlanetExpressColors.ComicBlack, c, Offset(c.x + s * 0.11f, c.y + s * 0.04f), s * 0.055f, StrokeCap.Round)
                    }
                    TriggerType.LOCATION_ENTER, TriggerType.LOCATION_EXIT -> {
                        drawCircle(PlanetExpressColors.WarningYellow, s * 0.19f, Offset(c.x, c.y - s * 0.05f))
                        drawCircle(PlanetExpressColors.ComicBlack, s * 0.08f, Offset(c.x, c.y - s * 0.05f))
                    }
                    else -> {
                        // Retro radar / weather pulse rings
                        drawCircle(PlanetExpressColors.ComicBlack, s * 0.24f, c, style = Stroke(s * 0.055f))
                        drawCircle(PlanetExpressColors.SlurmGreen, s * 0.11f, c)
                        drawCircle(PlanetExpressColors.ComicBlack, s * 0.11f, c, style = Stroke(s * 0.045f))
                    }
                }
            }
        }
    }
}

/**
 * Professor Farnsworth cartoon portrait + cel-shaded comic speech bubble ("חדשות טובות, כולם!").
 */
@Composable
fun ProfessorSpeechBubble(
    headline: String = "חדשות טובות, כולם!",
    body: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Custom Canvas Professor Farnsworth portrait (bald dome, white hair tufts, thick round glasses)
        Canvas(modifier = Modifier.size(66.dp)) {
            val s = minOf(size.width, size.height)
            val cx = size.width / 2f
            val cy = size.height / 2f
            val ink = Stroke(width = s * 0.052f, cap = StrokeCap.Round, join = StrokeJoin.Round)

            // Badge circle backdrop
            drawCircle(PlanetExpressColors.ComicBlack, s * 0.47f, Offset(cx + s * 0.04f, cy + s * 0.04f))
            drawCircle(PlanetExpressColors.ShipMint, s * 0.47f, Offset(cx, cy))
            drawCircle(PlanetExpressColors.ComicBlack, s * 0.47f, Offset(cx, cy), style = ink)

            // Lab coat collar
            val coat = Path().apply {
                moveTo(cx - s * 0.30f, cy + s * 0.38f)
                quadraticTo(cx, cy + s * 0.20f, cx + s * 0.30f, cy + s * 0.38f)
                close()
            }
            drawPath(coat, Color.White)
            drawPath(coat, PlanetExpressColors.ComicBlack, style = ink)

            // White hair tufts on sides
            drawCircle(Color.White, s * 0.11f, Offset(cx - s * 0.25f, cy - s * 0.02f))
            drawCircle(PlanetExpressColors.ComicBlack, s * 0.11f, Offset(cx - s * 0.25f, cy - s * 0.02f), style = ink)
            drawCircle(Color.White, s * 0.11f, Offset(cx + s * 0.25f, cy - s * 0.02f))
            drawCircle(PlanetExpressColors.ComicBlack, s * 0.11f, Offset(cx + s * 0.25f, cy - s * 0.02f), style = ink)

            // Head oval
            drawOval(
                color = Color(0xFFFFD8A8),
                topLeft = Offset(cx - s * 0.22f, cy - s * 0.30f),
                size = Size(s * 0.44f, s * 0.56f)
            )
            drawOval(
                color = PlanetExpressColors.ComicBlack,
                topLeft = Offset(cx - s * 0.22f, cy - s * 0.30f),
                size = Size(s * 0.44f, s * 0.56f),
                style = ink
            )

            // Iconic thick round bottle-bottom glasses
            val lensR = s * 0.135f
            val lensY = cy - s * 0.03f
            listOf(cx - s * 0.11f, cx + s * 0.11f).forEach { lx ->
                drawCircle(Color(0xFFE8FAFF), lensR, Offset(lx, lensY))
                drawCircle(PlanetExpressColors.ComicBlack, lensR, Offset(lx, lensY), style = Stroke(s * 0.055f))
                // White lens spiral glint
                drawCircle(Color.White, s * 0.045f, Offset(lx - s * 0.03f, lensY - s * 0.03f))
            }

            // Cheerful open comic mouth
            drawArc(
                color = PlanetExpressColors.ComicBlack,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - s * 0.10f, cy + s * 0.10f),
                size = Size(s * 0.20f, s * 0.12f),
                style = ink
            )
        }

        // Bold Comic Speech Bubble with pointed tail + 3dp black outline + 4dp hard black shadow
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
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = headline,
                    color = PlanetExpressColors.FryRed,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black
                )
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
 * Retro segmented Dark Matter Engine power meter for the permissions dashboard.
 */
@Composable
fun DarkMatterReactorGauge(
    activeCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val safeTotal = totalCount.coerceAtLeast(1)
    val allReady = activeCount >= safeTotal

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DARK MATTER CORE",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = PlanetExpressColors.ShipMint
            )
            PlanetExpressBadge(
                text = if (allReady) "100% READY" else "$activeCount / $safeTotal ONLINE",
                bgColor = if (allReady) PlanetExpressColors.SlurmGreen else PlanetExpressColors.WarningYellow
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PlanetExpressColors.CrtScreen)
                .border(2.5.dp, PlanetExpressColors.ComicBlack, RoundedCornerShape(10.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (i in 0 until safeTotal) {
                val lit = i < activeCount
                val cellColor = when {
                    !lit -> PlanetExpressColors.CrtDark
                    allReady -> PlanetExpressColors.SlurmGreen
                    else -> PlanetExpressColors.WarningYellow
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(cellColor)
                        .border(2.dp, PlanetExpressColors.ComicBlack, RoundedCornerShape(5.dp))
                )
            }
        }
    }
}
