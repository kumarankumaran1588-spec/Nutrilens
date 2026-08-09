package com.kumaran.nutrilens.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect

@Composable
fun AnalyzingScreen(imageUri: android.net.Uri?, label: String? = null) {
    val phases = listOf(
        "Reading your entry…",
        "Matching known foods…",
        "Calculating macros…",
        "Mapping micronutrients…",
        "Writing your advice…"
    )
    var phase by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1300)
            phase = (phase + 1) % phases.size
        }
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (imageUri != null) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = null,
                    modifier = Modifier.size(200.dp).clip(RoundedCornerShape(28.dp))
                )
            } else {
                Box(
                    Modifier.size(200.dp).clip(RoundedCornerShape(28.dp)).background(Brand.SurfaceHi),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Restaurant, null,
                        tint = Brand.Emerald, modifier = Modifier.size(72.dp)
                    )
                }
            }
            SpinningRing(Modifier.size(232.dp))
        }

        Spacer(Modifier.height(36.dp))
        Text(
            if (imageUri != null) "Analysing your plate" else "Calculating your entry",
            color = Brand.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        if (label != null) {
            Text(
                "\u201C$label\u201D",
                color = Brand.TextMuted, fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(Modifier.height(4.dp))
        }
        Text(phases[phase], color = Brand.Emerald, fontSize = 14.sp)

        Spacer(Modifier.height(32.dp))
        // Animated placeholder bars mimicking a chart building up.
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PulseBar(0.85f)
            PulseBar(0.6f)
            PulseBar(0.45f)
            PulseBar(0.7f)
        }
    }
}

@Composable
private fun SpinningRing(modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "ring")
    val angle by t.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "angle"
    )
    Canvas(modifier) {
        val stroke = 6.dp.toPx()
        val inset = stroke / 2
        drawArc(
            color = Brand.Stroke,
            startAngle = 0f, sweepAngle = 360f, useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(width = stroke)
        )
        drawArc(
            color = Brand.Emerald,
            startAngle = angle, sweepAngle = 90f, useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun PulseBar(maxFraction: Float) {
    val t = rememberInfiniteTransition(label = "pulse")
    val f by t.animateFloat(
        initialValue = 0.15f, targetValue = maxFraction,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "f"
    )
    Box(Modifier.fillMaxWidth().height(12.dp)) {
        ShimmerBox(
            Modifier
                .fillMaxWidth(f)
                .height(12.dp),
            corner = 8.dp
        )
    }
}
