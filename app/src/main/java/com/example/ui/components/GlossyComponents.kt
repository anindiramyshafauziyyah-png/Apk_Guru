package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.AmberSick
import com.example.ui.theme.AzurePermit
import com.example.ui.theme.CrimsonAlfa
import com.example.ui.theme.EmeraldPresent
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalNavy

private val GlossyCardShape = RoundedCornerShape(22.dp)
private val GlossyPillShape = RoundedCornerShape(50)
private val GlossyBadgeIconShape = RoundedCornerShape(12.dp)
private val BarCornerShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)

private val GlossySheenBrush = Brush.verticalGradient(
    listOf(
        Color.White.copy(alpha = 0.22f),
        Color.Transparent
    )
)

private val GlossyHeroBrush = Brush.linearGradient(
    colors = listOf(RoyalNavy, RoyalBlue, Color(0xFF1E3A8A)),
    start = Offset.Zero,
    end = Offset(900f, 700f)
)

private val GlossyHeroBorderBrush = Brush.linearGradient(
    listOf(
        Color.White.copy(alpha = 0.45f),
        LuminousGold.copy(alpha = 0.55f),
        Color.White.copy(alpha = 0.15f)
    )
)

private val BlueBarBrush = Brush.verticalGradient(listOf(Color(0xFF3B82F6), RoyalNavy))
private val GoldBarBrush = Brush.verticalGradient(listOf(LuminousGold, AcademicGold))

@Composable
fun GlossyCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .clip(GlossyCardShape)
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    // Use 0.dp shadowElevation with a crisp border + glossy sheen to eliminate
    // per-card HWUI offscreen shadow-layer allocations during Android 8.0 scrolling.
    Card(
        modifier = cardModifier,
        shape = GlossyCardShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(GlossySheenBrush)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                content = content
            )
        }
    }
}

@Composable
fun GlossyHeroGradientBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    Box(
        modifier = modifier
            .clip(shape)
            .background(GlossyHeroBrush)
            .border(
                width = 1.2.dp,
                brush = GlossyHeroBorderBrush,
                shape = shape
            )
    ) {
        content()
    }
}

@Composable
fun StatusBadge(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = GlossyPillShape,
        color = backgroundColor
    ) {
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun GlossyStatTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    GlossyCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(GlossyBadgeIconShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AttendanceDonutChart(
    hadir: Int,
    izin: Int,
    sakit: Int,
    alfa: Int,
    modifier: Modifier = Modifier
) {
    val sum = hadir + izin + sakit + alfa
    val total = sum.coerceAtLeast(1)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(hadir, izin, sakit, alfa) {
        progress.snapTo(0.25f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing))
    }

    val pct = if (sum == 0) 0 else ((hadir * 100f) / total).toInt()
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val density = LocalDensity.current
    val strokePx = remember(density) { with(density) { 14.dp.toPx() } }
    val trackStroke = remember(strokePx) { Stroke(width = strokePx, cap = StrokeCap.Round) }
    val sliceStroke = remember(strokePx) { Stroke(width = strokePx, cap = StrokeCap.Butt) }

    val hadirBase = (hadir.toFloat() / total) * 360f
    val izinBase = (izin.toFloat() / total) * 360f
    val sakitBase = (sakit.toFloat() / total) * 360f
    val alfaBase = (alfa.toFloat() / total) * 360f

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier.size(116.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    size = size,
                    style = trackStroke
                )
                val p = progress.value
                var startAngle = -90f
                val hSweep = hadirBase * p
                if (hSweep > 0.5f) {
                    drawArc(EmeraldPresent, startAngle, hSweep, false, size = size, style = sliceStroke)
                    startAngle += hSweep
                }
                val iSweep = izinBase * p
                if (iSweep > 0.5f) {
                    drawArc(AzurePermit, startAngle, iSweep, false, size = size, style = sliceStroke)
                    startAngle += iSweep
                }
                val sSweep = sakitBase * p
                if (sSweep > 0.5f) {
                    drawArc(AmberSick, startAngle, sSweep, false, size = size, style = sliceStroke)
                    startAngle += sSweep
                }
                val aSweep = alfaBase * p
                if (aSweep > 0.5f) {
                    drawArc(CrimsonAlfa, startAngle, aSweep, false, size = size, style = sliceStroke)
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Hadir",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LegendRow("Hadir (H)", hadir, EmeraldPresent)
            LegendRow("Izin (I)", izin, AzurePermit)
            LegendRow("Sakit (S)", sakit, AmberSick)
            LegendRow("Alfa (A)", alfa, CrimsonAlfa)
        }
    }
}

@Composable
private fun LegendRow(label: String, count: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "$count siswa",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun GradeDistributionBarChart(
    avgH1: Double,
    avgH2: Double,
    avgH3: Double,
    avgPts: Double,
    avgPas: Double,
    modifier: Modifier = Modifier
) {
    val entries = remember(avgH1, avgH2, avgH3, avgPts, avgPas) {
        listOf(
            "H1" to avgH1,
            "H2" to avgH2,
            "H3" to avgH3,
            "PTS" to avgPts,
            "PAS" to avgPas
        )
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(avgH1, avgH2, avgH3, avgPts, avgPas) {
        progress.snapTo(0.25f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        val p = progress.value
        entries.forEach { (label, value) ->
            val ratio = (value / 100.0).toFloat().coerceIn(0.05f, 1f) * p
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = String.format(java.util.Locale.US, "%.0f", value),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .height((78f * ratio).dp)
                        .clip(BarCornerShape)
                        .background(if (label == "PAS") GoldBarBrush else BlueBarBrush)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
