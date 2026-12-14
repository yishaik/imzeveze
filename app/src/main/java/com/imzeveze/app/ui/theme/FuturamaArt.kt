package com.imzeveze.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Unmistakable Futurama Planet Express Ship emblem drawn in bold Matt Groening cartoon style:
 * circular red-and-yellow retro ring badge framing the iconic plump mint-green delivery ship
 * with curved dorsal tail fin, red racing stripe, panoramic cockpit windshield, and flame blast.
 */
@Composable
fun PlanetExpressShipEmblem(modifier: Modifier = Modifier.size(48.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val ink = Stroke(width = s * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Outer cartoon badge circle (FryRed outer ring + WarningYellow trim + SpaceNavy sky)
        drawCircle(
            color = PlanetExpressColors.ComicBlack,
            radius = s * 0.49f,
            center = Offset(cx + s * 0.03f, cy + s * 0.03f)
        )
        drawCircle(
            color = PlanetExpressColors.FryRed,
            radius = s * 0.48f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = PlanetExpressColors.ComicBlack,
            radius = s * 0.48f,
            center = Offset(cx, cy),
            style = ink
        )
        drawCircle(
            color = PlanetExpressColors.WarningYellow,
            radius = s * 0.41f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = PlanetExpressColors.SpaceNavy,
            radius = s * 0.36f,
            center = Offset(cx, cy)
        )

        // Draw iconic Planet Express ship angled -24 deg flying upward-right
        rotate(degrees = -24f, pivot = Offset(cx, cy)) {
            // Exhaust flame (left/rear)
            val flameOuter = Path().apply {
                moveTo(cx - s * 0.22f, cy - s * 0.05f)
                quadraticTo(cx - s * 0.37f, cy, cx - s * 0.42f, cy + s * 0.01f)
                quadraticTo(cx - s * 0.35f, cy + s * 0.08f, cx - s * 0.22f, cy + s * 0.07f)
                close()
            }
            drawPath(flameOuter, color = PlanetExpressColors.FryRed)
            drawPath(flameOuter, color = PlanetExpressColors.ComicBlack, style = ink)

            val flameInner = Path().apply {
                moveTo(cx - s * 0.22f, cy - s * 0.025f)
                quadraticTo(cx - s * 0.32f, cy + s * 0.01f, cx - s * 0.34f, cy + s * 0.01f)
                quadraticTo(cx - s * 0.30f, cy + s * 0.05f, cx - s * 0.22f, cy + s * 0.045f)
                close()
            }
            drawPath(flameInner, color = PlanetExpressColors.WarningYellow)

            // Iconic tall curved shark-like dorsal tail fin (top-rear)
            val dorsalFin = Path().apply {
                moveTo(cx - s * 0.04f, cy - s * 0.11f)
                cubicTo(
                    cx - s * 0.12f, cy - s * 0.27f,
                    cx - s * 0.24f, cy - s * 0.29f,
                    cx - s * 0.27f, cy - s * 0.24f
                )
                cubicTo(
                    cx - s * 0.23f, cy - s * 0.17f,
                    cx - s * 0.21f, cy - s * 0.10f,
                    cx - s * 0.19f, cy - s * 0.06f
                )
                close()
            }
            drawPath(dorsalFin, color = PlanetExpressColors.ShipMint)
            drawPath(dorsalFin, color = PlanetExpressColors.ComicBlack, style = ink)

            // Iconic plump whale-like retro Planet Express hull (fat front, tapering back)
            val hull = Path().apply {
                moveTo(cx + s * 0.31f, cy + s * 0.02f) // rounded nose
                cubicTo(
                    cx + s * 0.29f, cy - s * 0.14f,
                    cx + s * 0.08f, cy - s * 0.18f,
                    cx - s * 0.06f, cy - s * 0.12f
                )
                cubicTo(
                    cx - s * 0.16f, cy - s * 0.08f,
                    cx - s * 0.22f, cy - s * 0.06f,
                    cx - s * 0.23f, cy - s * 0.05f
                )
                lineTo(cx - s * 0.23f, cy + s * 0.07f)
                cubicTo(
                    cx - s * 0.16f, cy + s * 0.10f,
                    cx + s * 0.04f, cy + s * 0.15f,
                    cx + s * 0.18f, cy + s * 0.13f
                )
                cubicTo(
                    cx + s * 0.28f, cy + s * 0.11f,
                    cx + s * 0.32f, cy + s * 0.07f,
                    cx + s * 0.31f, cy + s * 0.02f
                )
                close()
            }
            drawPath(hull, color = PlanetExpressColors.ShipMint)

            // Cel-shaded bright top highlight along fuselage
            val highlight = Path().apply {
                moveTo(cx + s * 0.23f, cy - s * 0.06f)
                quadraticTo(cx + s * 0.08f, cy - s * 0.14f, cx - s * 0.06f, cy - s * 0.09f)
                quadraticTo(cx + s * 0.08f, cy - s * 0.08f, cx + s * 0.23f, cy - s * 0.06f)
                close()
            }
            drawPath(highlight, color = PlanetExpressColors.ShipMintLight)

            // Iconic horizontal FryRed racing stripe along fuselage
            val stripe = Path().apply {
                moveTo(cx + s * 0.30f, cy + s * 0.03f)
                quadraticTo(cx + s * 0.05f, cy + s * 0.05f, cx - s * 0.23f, cy + s * 0.01f)
                lineTo(cx - s * 0.23f, cy + s * 0.055f)
                quadraticTo(cx + s * 0.05f, cy + s * 0.10f, cx + s * 0.28f, cy + s * 0.075f)
                close()
            }
            drawPath(stripe, color = PlanetExpressColors.FryRed)

            // Re-stroke main hull in bold comic ink
            drawPath(hull, color = PlanetExpressColors.ComicBlack, style = ink)

            // Iconic curved panoramic cockpit windshield
            val windshield = Path().apply {
                moveTo(cx + s * 0.21f, cy - s * 0.02f)
                cubicTo(
                    cx + s * 0.19f, cy - s * 0.11f,
                    cx + s * 0.08f, cy - s * 0.12f,
                    cx + s * 0.04f, cy - s * 0.04f
                )
                quadraticTo(cx + s * 0.12f, cy - s * 0.01f, cx + s * 0.21f, cy - s * 0.02f)
                close()
            }
            drawPath(windshield, color = PlanetExpressColors.CrtDark)
            drawPath(windshield, color = PlanetExpressColors.ComicBlack, style = Stroke(width = s * 0.035f))
            // Glass specular glint
            drawLine(
                color = PlanetExpressColors.SlurmGreen,
                start = Offset(cx + s * 0.08f, cy - s * 0.065f),
                end = Offset(cx + s * 0.16f, cy - s * 0.055f),
                strokeWidth = s * 0.028f,
                cap = StrokeCap.Round
            )

            // Swept lower delta side wing
            val wing = Path().apply {
                moveTo(cx - s * 0.01f, cy + s * 0.05f)
                lineTo(cx - s * 0.19f, cy + s * 0.20f)
                lineTo(cx - s * 0.25f, cy + s * 0.17f)
                lineTo(cx - s * 0.14f, cy + s * 0.04f)
                close()
            }
            drawPath(wing, color = PlanetExpressColors.ShipMintDark)
            drawPath(wing, color = PlanetExpressColors.ComicBlack, style = ink)
        }
    }
}

/**
 * Unmistakable Futurama cartoon Bender-inspired shiny metal robot mascot for empty states!
 */
@Composable
fun BenderMascotIllustration(modifier: Modifier = Modifier.size(92.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val ink = Stroke(width = s * 0.038f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Glowing aura behind head
        drawCircle(
            color = PlanetExpressColors.ShipMint.copy(alpha = 0.16f),
            radius = s * 0.44f,
            center = Offset(cx, h * 0.56f)
        )

        // Top antenna stalk + ball
        drawLine(
            color = PlanetExpressColors.ComicBlack,
            start = Offset(cx, h * 0.23f),
            end = Offset(cx, h * 0.10f),
            strokeWidth = s * 0.065f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = PlanetExpressColors.BenderMetal,
            start = Offset(cx, h * 0.23f),
            end = Offset(cx, h * 0.11f),
            strokeWidth = s * 0.028f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = PlanetExpressColors.WarningYellow,
            radius = s * 0.065f,
            center = Offset(cx, h * 0.085f)
        )
        drawCircle(
            color = PlanetExpressColors.ComicBlack,
            radius = s * 0.065f,
            center = Offset(cx, h * 0.085f),
            style = ink
        )

        // Domed shiny metal head
        val headLeft = cx - s * 0.27f
        val headTop = h * 0.21f
        val headW = s * 0.54f
        val headH = h * 0.67f
        val headPath = Path().apply {
            moveTo(headLeft, headTop + headH)
            lineTo(headLeft, headTop + s * 0.24f)
            cubicTo(
                headLeft, headTop - s * 0.02f,
                headLeft + headW, headTop - s * 0.02f,
                headLeft + headW, headTop + s * 0.24f
            )
            lineTo(headLeft + headW, headTop + headH)
            close()
        }
        drawPath(headPath, color = PlanetExpressColors.BenderMetal)

        // Shiny cartoon metal vertical highlight strip
        drawRoundRect(
            color = PlanetExpressColors.BenderMetalLight,
            topLeft = Offset(headLeft + headW * 0.14f, headTop + s * 0.12f),
            size = Size(headW * 0.16f, headH * 0.72f),
            cornerRadius = CornerRadius(s * 0.06f, s * 0.06f)
        )
        drawPath(headPath, color = PlanetExpressColors.ComicBlack, style = ink)

        // Recessed dark visor
        val visorW = s * 0.66f
        val visorH = s * 0.24f
        val visorLeft = cx - visorW / 2f
        val visorTop = h * 0.37f
        drawRoundRect(
            color = PlanetExpressColors.BenderMetalLight,
            topLeft = Offset(visorLeft, visorTop),
            size = Size(visorW, visorH),
            cornerRadius = CornerRadius(visorH / 2f, visorH / 2f)
        )
        drawRoundRect(
            color = PlanetExpressColors.ComicBlack,
            topLeft = Offset(visorLeft, visorTop),
            size = Size(visorW, visorH),
            cornerRadius = CornerRadius(visorH / 2f, visorH / 2f),
            style = ink
        )
        val innerPad = s * 0.032f
        drawRoundRect(
            color = PlanetExpressColors.ComicBlack,
            topLeft = Offset(visorLeft + innerPad, visorTop + innerPad),
            size = Size(visorW - innerPad * 2f, visorH - innerPad * 2f),
            cornerRadius = CornerRadius((visorH - innerPad * 2f) / 2f, (visorH - innerPad * 2f) / 2f)
        )

        // Two iconic cartoon eyes with Matt Groening SQUARE pupils!
        val eyeR = s * 0.095f
        val eyeY = visorTop + visorH / 2f
        val leftEyeX = cx - s * 0.115f
        val rightEyeX = cx + s * 0.115f
        listOf(leftEyeX, rightEyeX).forEach { ex ->
            drawCircle(color = Color(0xFFFFFCE6), radius = eyeR, center = Offset(ex, eyeY))
            drawCircle(
                color = PlanetExpressColors.ComicBlack,
                radius = eyeR,
                center = Offset(ex, eyeY),
                style = Stroke(width = s * 0.025f)
            )
            // Classic Futurama square pupil
            val pSize = s * 0.052f
            drawRect(
                color = PlanetExpressColors.ComicBlack,
                topLeft = Offset(ex - pSize / 2f, eyeY - pSize / 2f),
                size = Size(pSize, pSize)
            )
        }

        // Classic boxy robot teeth grille
        val mouthW = s * 0.38f
        val mouthH = s * 0.155f
        val mouthLeft = cx - mouthW / 2f
        val mouthTop = h * 0.67f
        drawRoundRect(
            color = Color(0xFFFFFCE6),
            topLeft = Offset(mouthLeft, mouthTop),
            size = Size(mouthW, mouthH),
            cornerRadius = CornerRadius(s * 0.04f, s * 0.04f)
        )
        // Teeth grid lines
        val gridStroke = s * 0.022f
        drawLine(
            color = PlanetExpressColors.ComicBlack,
            start = Offset(mouthLeft, mouthTop + mouthH / 2f),
            end = Offset(mouthLeft + mouthW, mouthTop + mouthH / 2f),
            strokeWidth = gridStroke
        )
        for (i in 1..4) {
            val gx = mouthLeft + (mouthW * i / 5f)
            drawLine(
                color = PlanetExpressColors.ComicBlack,
                start = Offset(gx, mouthTop),
                end = Offset(gx, mouthTop + mouthH),
                strokeWidth = gridStroke
            )
        }
        drawRoundRect(
            color = PlanetExpressColors.ComicBlack,
            topLeft = Offset(mouthLeft, mouthTop),
            size = Size(mouthW, mouthH),
            cornerRadius = CornerRadius(s * 0.04f, s * 0.04f),
            style = ink
        )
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
                text = if (allReady) "100% READY ⚡" else "$activeCount / $safeTotal ONLINE",
                bgColor = if (allReady) PlanetExpressColors.SlurmGreen else PlanetExpressColors.WarningYellow
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PlanetExpressColors.CrtScreen)
                .border(2.dp, PlanetExpressColors.ComicBlack, RoundedCornerShape(10.dp))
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
                        .border(1.5.dp, PlanetExpressColors.ComicBlack, RoundedCornerShape(5.dp))
                )
            }
        }
    }
}
