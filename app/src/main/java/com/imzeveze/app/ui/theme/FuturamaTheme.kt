package com.imzeveze.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object PlanetExpressColors {
    val SpaceNavy = Color(0xFF0B1021)
    val CrtDark = Color(0xFF132238)
    val ShipMint = Color(0xFF66C7B4)
    val FryRed = Color(0xFFE84A36)
    val SlurmGreen = Color(0xFFA8E61D)
    val BenderMetal = Color(0xFF9EB0C2)
    val WarningYellow = Color(0xFFFFD166)
    val ComicBlack = Color(0xFF05070E)
    val TextLight = Color(0xFFF4F7FA)
}

private val FuturamaColorScheme = darkColorScheme(
    primary = PlanetExpressColors.ShipMint,
    onPrimary = PlanetExpressColors.ComicBlack,
    secondary = PlanetExpressColors.FryRed,
    onSecondary = Color.White,
    tertiary = PlanetExpressColors.SlurmGreen,
    background = PlanetExpressColors.SpaceNavy,
    onBackground = PlanetExpressColors.TextLight,
    surface = PlanetExpressColors.CrtDark,
    onSurface = PlanetExpressColors.TextLight,
    surfaceVariant = Color(0xFF1B2E4B),
    onSurfaceVariant = PlanetExpressColors.BenderMetal
)

@Composable
fun FuturamaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FuturamaColorScheme,
        content = content
    )
}

@Composable
fun ComicCard(
    modifier: Modifier = Modifier,
    containerColor: Color = PlanetExpressColors.CrtDark,
    borderColor: Color = PlanetExpressColors.ComicBlack,
    accentBarColor: Color? = null,
    cornerRadius: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = PlanetExpressColors.ComicBlack,
                spotColor = PlanetExpressColors.ComicBlack
            ),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(2.5.dp, borderColor)
    ) {
        Column {
            if (accentBarColor != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(accentBarColor)
                )
            }
            Column(
                modifier = Modifier.padding(14.dp),
                content = content
            )
        }
    }
}

@Composable
fun PlanetExpressBadge(
    text: String,
    bgColor: Color = PlanetExpressColors.ShipMint,
    textColor: Color = PlanetExpressColors.ComicBlack
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, PlanetExpressColors.ComicBlack)
    ) {
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
