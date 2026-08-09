package com.kumaran.nutrilens.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Full-screen brand gradient background. */
@Composable
fun ScreenBackground(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brand.screenGradient)
    ) { content() }
}

/** Frosted card surface used throughout. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    padding: Dp = 18.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Brand.Surface.copy(alpha = 0.72f))
            .border(1.dp, Brand.Stroke.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
            .padding(padding)
    ) { content() }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        color = Brand.TextMuted,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.5.sp,
        modifier = modifier
    )
}

/* ─────────────────────────────  DONUT CHART  ───────────────────────────── */

data class DonutSlice(val label: String, val value: Float, val color: Color)

@Composable
fun MacroDonut(
    slices: List<DonutSlice>,
    centerTop: String,
    centerBottom: String,
    modifier: Modifier = Modifier,
    diameter: Dp = 180.dp,
    animate: Boolean = true
) {
    val total = slices.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(0.0001f)

    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val sweepFactor by animateFloatAsState(
        targetValue = if (!animate || started) 1f else 0f,
        animationSpec = tween(700),
        label = "donutSweep"
    )

    Box(modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = size.minDimension * 0.16f
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            // Track
            drawArc(
                color = Brand.SurfaceHi,
                startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            var start = -90f
            slices.forEach { slice ->
                val sweep = (slice.value / total) * 360f * sweepFactor
                drawArc(
                    color = slice.color,
                    startAngle = start, sweepAngle = sweep, useCenter = false,
                    topLeft = Offset(inset, inset), size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                start += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(centerTop, color = Brand.Text, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(centerBottom, color = Brand.TextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
fun LegendRow(color: Color, label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(color))
        Spacer(Modifier.width(10.dp))
        Text(label, color = Brand.Text, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(value, color = Brand.TextMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

/* ─────────────────────────────  BAR CHART  ───────────────────────────── */

data class BarItem(val label: String, val percent: Float, val valueLabel: String, val color: Color)

@Composable
fun MicroBars(items: List<BarItem>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.forEach { item ->
            Column {
                Row(Modifier.fillMaxWidth()) {
                    Text(item.label, color = Brand.Text, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text(item.valueLabel, color = Brand.TextMuted, fontSize = 12.sp)
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Brand.SurfaceHi)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(item.percent.coerceIn(0f, 1f))
                            .height(9.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.horizontalGradient(listOf(item.color.copy(alpha = 0.8f), item.color)))
                    )
                }
            }
        }
    }
}

/* ─────────────────────────────  SHIMMER (loading)  ───────────────────────────── */

@Composable
fun ShimmerBox(modifier: Modifier = Modifier, corner: Dp = 12.dp) {
    val t = rememberInfiniteTransition(label = "shimmer")
    val x = t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "x"
    ).value
    val brush = Brush.horizontalGradient(
        colors = listOf(Brand.SurfaceHi, Brand.Stroke, Brand.SurfaceHi),
        startX = -300f + x * 900f,
        endX = 0f + x * 900f
    )
    Box(modifier.clip(RoundedCornerShape(corner)).background(brush))
}

/* ─────────────────────────────  TIME BARS (daily trend)  ───────────────────────────── */

@Composable
fun TimeBars(
    values: List<Float>,
    labels: List<String>,
    target: Float?,
    barColor: Color,
    modifier: Modifier = Modifier,
    barHeight: Dp = 150.dp
) {
    val maxV = (values.maxOrNull() ?: 0f)
        .coerceAtLeast(target ?: 0f)
        .coerceAtLeast(1f)
    Column(modifier.fillMaxWidth()) {
        Canvas(
            Modifier.fillMaxWidth().height(barHeight)
        ) {
            val n = values.size.coerceAtLeast(1)
            val slot = size.width / n
            val barW = (slot * 0.55f).coerceAtMost(28f)
            // target line (dashed)
            if (target != null && target > 0f) {
                val y = size.height * (1f - (target / maxV))
                drawLine(
                    color = Brand.TextFaint,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            }
            values.forEachIndexed { i, v ->
                val h = size.height * (v / maxV)
                val left = slot * i + (slot - barW) / 2f
                val top = size.height - h
                drawRoundRect(
                    color = if (v <= 0f) Brand.SurfaceHi else barColor,
                    topLeft = Offset(left, top),
                    size = Size(barW, h.coerceAtLeast(2f)),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            labels.forEach { lbl ->
                Text(
                    lbl,
                    color = Brand.TextFaint,
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
