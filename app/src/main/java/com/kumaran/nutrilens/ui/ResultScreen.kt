package com.kumaran.nutrilens.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kumaran.nutrilens.data.NutritionResult
import com.kumaran.nutrilens.data.NutrientColumns

@Composable
fun ResultScreen(
    result: NutritionResult,
    onBack: () -> Unit,
    onExportPdf: () -> Unit
) {
    val topPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    // null = still asking, true = user chose yes, false = user declined
    var pdfChoice by remember(result) { mutableStateOf<Boolean?>(null) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = topPad + 12.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top bar
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Brand.Surface).clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Brand.Text, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text("Analysis", color = Brand.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Hero image + dish name
        item {
            Box(Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(24.dp)).background(Brand.SurfaceHi)) {
                if (result.imageUri != null) {
                    AsyncImage(model = result.imageUri, contentDescription = null, modifier = Modifier.fillMaxSize())
                }
                Box(
                    Modifier.align(Alignment.BottomStart).padding(14.dp)
                        .clip(RoundedCornerShape(12.dp)).background(Color(0xCC0B0F14)).padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Column {
                        Text(result.dishName, color = Brand.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("${result.servingEstimate} · ${result.confidence} confidence", color = Brand.TextMuted, fontSize = 12.sp)
                    }
                }
            }
        }

        // Calories + macro donut
        item {
            GlassCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    val slices = listOf(
                        DonutSlice("Protein", result.macros.proteinKcal.toFloat(), Brand.Protein),
                        DonutSlice("Carbs", result.macros.carbsKcal.toFloat(), Brand.Carbs),
                        DonutSlice("Fat", result.macros.fatKcal.toFloat(), Brand.Fat)
                    )
                    MacroDonut(
                        slices = slices,
                        centerTop = "${result.calories.toInt()}",
                        centerBottom = "kcal"
                    )
                    Spacer(Modifier.height(14.dp))
                    LegendRow(Brand.Protein, "Protein", "${trim(result.macros.proteinG)} g")
                    LegendRow(Brand.Carbs, "Carbs", "${trim(result.macros.carbsG)} g")
                    LegendRow(Brand.Fat, "Fat", "${trim(result.macros.fatG)} g")
                }
            }
        }

        // Full macro table
        item {
            GlassCard {
                Column(Modifier.fillMaxWidth()) {
                    SectionTitle("Nutrition table")
                    Spacer(Modifier.height(12.dp))
                    TableRow("Calories", "${result.calories.toInt()} kcal", header = true)
                    TableRow("Protein", "${trim(result.macros.proteinG)} g")
                    TableRow("Carbohydrates", "${trim(result.macros.carbsG)} g")
                    TableRow("  of which sugars", "${trim(result.macros.sugarG)} g", muted = true)
                    TableRow("Fat", "${trim(result.macros.fatG)} g")
                    TableRow("Fibre", "${trim(result.macros.fibreG)} g")
                    // Extra configurable columns (from NutrientColumns), pulled from micros
                    NutrientColumns.extraNutrients.forEach { name ->
                        val value = microValueLabel(result, name)
                        if (value != null) TableRow(name, value)
                    }
                }
            }
        }

        // Micronutrient bars
        if (result.micros.isNotEmpty()) {
            item {
                GlassCard {
                    Column(Modifier.fillMaxWidth()) {
                        SectionTitle("Micronutrients (% daily value)")
                        Spacer(Modifier.height(14.dp))
                        val palette = listOf(Brand.Emerald, Brand.Blue, Brand.Amber, Brand.Purple, Brand.Rose, Brand.Lime)
                        val bars = result.micros.mapIndexed { i, m ->
                            BarItem(
                                label = m.name,
                                percent = (m.percentDv / 100f).toFloat(),
                                valueLabel = "${trim(m.amount)} ${m.unit} · ${m.percentDv.toInt()}%",
                                color = palette[i % palette.size]
                            )
                        }
                        MicroBars(bars)
                    }
                }
            }
        }

        // Ingredients
        if (result.ingredients.isNotEmpty()) {
            item {
                GlassCard {
                    Column(Modifier.fillMaxWidth()) {
                        SectionTitle("Likely ingredients")
                        Spacer(Modifier.height(12.dp))
                        Text(result.ingredients.joinToString("  ·  "), color = Brand.Text, fontSize = 14.sp)
                    }
                }
            }
        }

        // Flags
        if (result.flags.isNotEmpty()) {
            item {
                Row(Modifier.fillMaxWidth().wrapContentWidth(Alignment.Start), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    result.flags.take(4).forEach { flag ->
                        Box(
                            Modifier.clip(RoundedCornerShape(20.dp))
                                .background(Brand.Amber.copy(alpha = 0.15f))
                                .border(1.dp, Brand.Amber.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(flag, color = Brand.Amber, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // Advice
        if (result.advice.isNotBlank()) {
            item {
                GlassCard {
                    Column(Modifier.fillMaxWidth()) {
                        SectionTitle("Advice")
                        Spacer(Modifier.height(10.dp))
                        Text(result.advice, color = Brand.Text, fontSize = 14.sp, lineHeight = 20.sp)
                    }
                }
            }
        }

        // PDF: ask first, build only on "Yes" (like the chat)
        item {
            when (pdfChoice) {
                null -> PdfAskCard(
                    onYes = { pdfChoice = true; onExportPdf() },
                    onNo = { pdfChoice = false }
                )
                true -> PdfNote(
                    text = "Report ready — choose where to save or share it in the sheet that opened.",
                    color = Brand.Emerald
                )
                false -> PdfNote(
                    text = "No report generated. You can still create one anytime.",
                    color = Brand.TextMuted,
                    showRetry = true,
                    onRetry = { pdfChoice = null }
                )
            }
        }

        item {
            Text(
                "Estimates from a single photo — not a substitute for lab analysis or medical advice.",
                color = Brand.TextFaint, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun PdfAskCard(onYes: () -> Unit, onNo: () -> Unit) {
    GlassCard {
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.PictureAsPdf, null, tint = Brand.Lime, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text("Want a PDF report of this?", color = Brand.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brand.accentGradient())
                        .clickable(onClick = onYes)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Yes, create PDF", color = Color(0xFF04120C), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brand.SurfaceHi)
                        .clickable(onClick = onNo)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No thanks", color = Brand.TextMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun PdfNote(
    text: String,
    color: Color,
    showRetry: Boolean = false,
    onRetry: () -> Unit = {}
) {
    GlassCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.PictureAsPdf, null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(text, color = Brand.Text, fontSize = 13.sp, modifier = Modifier.weight(1f))
            if (showRetry) {
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(12.dp)).background(Brand.SurfaceHi)
                        .clickable(onClick = onRetry).padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("Create", color = Brand.Lime, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun TableRow(label: String, value: String, header: Boolean = false, muted: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = if (muted) Brand.TextMuted else Brand.Text,
            fontSize = if (header) 15.sp else 14.sp,
            fontWeight = if (header) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            color = if (header) Brand.Emerald else Brand.Text,
            fontSize = if (header) 16.sp else 14.sp,
            fontWeight = if (header) FontWeight.Bold else FontWeight.SemiBold
        )
    }
    if (!header) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Brand.Stroke.copy(alpha = 0.4f)))
    }
}

private fun trim(v: Double): String =
    if (v % 1.0 == 0.0) v.toInt().toString() else String.format(java.util.Locale.US, "%.1f", v)

/** Finds a micronutrient by (loose) name match and formats "amount unit". */
private fun microValueLabel(result: NutritionResult, name: String): String? {
    val m = result.micros.firstOrNull {
        it.name.equals(name, ignoreCase = true) || it.name.contains(name, ignoreCase = true)
    } ?: return null
    return "${trim(m.amount)} ${m.unit}".trim()
}
