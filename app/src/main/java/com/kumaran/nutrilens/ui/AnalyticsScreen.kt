package com.kumaran.nutrilens.ui

import androidx.compose.foundation.background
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
import com.kumaran.nutrilens.data.Analytics
import com.kumaran.nutrilens.data.NutritionResult
import com.kumaran.nutrilens.data.Targets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnalyticsScreen(
    history: List<NutritionResult>,
    onBack: () -> Unit,
    onExportPdf: (periodLabel: String, days: List<Analytics.DayTotal>) -> Unit
) {
    val topPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var isWeek by remember { mutableStateOf(true) }

    val days = remember(history, isWeek) {
        Analytics.lastNDays(history, if (isWeek) 7 else 30)
    }
    val logged = days.filter { it.hasData }
    val avgKcal = if (logged.isEmpty()) 0.0 else logged.sumOf { it.kcal } / logged.size
    val avgProtein = if (logged.isEmpty()) 0.0 else logged.sumOf { it.protein } / logged.size
    val periodLabel = if (isWeek) "Last 7 days" else "Last 30 days"

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = topPad + 12.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Brand.Surface).clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Brand.Text, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text("Analytics", color = Brand.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Week / Month toggle
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Brand.Surface.copy(alpha = 0.72f)).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TogglePill("Week", isWeek, Modifier.weight(1f)) { isWeek = true }
                TogglePill("Month", !isWeek, Modifier.weight(1f)) { isWeek = false }
            }
        }

        if (logged.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        "No entries in this period yet. Log some meals and your trends will appear here.",
                        color = Brand.TextMuted, fontSize = 14.sp
                    )
                }
            }
        } else {
            // Summary
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Days logged", "${logged.size}", Modifier.weight(1f))
                    StatCard("Avg kcal", "${avgKcal.toInt()}", Modifier.weight(1f))
                    StatCard("Avg protein", "${avgProtein.toInt()}g", Modifier.weight(1f))
                }
            }

            // Calories chart
            item {
                GlassCard {
                    Column(Modifier.fillMaxWidth()) {
                        SectionTitle("Calories per day")
                        Spacer(Modifier.height(14.dp))
                        TimeBars(
                            values = days.map { it.kcal.toFloat() },
                            labels = labelsFor(days, isWeek),
                            target = Targets.calories.toFloat(),
                            barColor = Brand.Emerald
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Dashed line = target ${Targets.calories.toInt()} kcal", color = Brand.TextFaint, fontSize = 11.sp)
                    }
                }
            }

            // Protein chart
            item {
                GlassCard {
                    Column(Modifier.fillMaxWidth()) {
                        SectionTitle("Protein per day")
                        Spacer(Modifier.height(14.dp))
                        TimeBars(
                            values = days.map { it.protein.toFloat() },
                            labels = labelsFor(days, isWeek),
                            target = Targets.proteinG.toFloat(),
                            barColor = Brand.Protein
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Dashed line = target ${Targets.proteinG.toInt()} g", color = Brand.TextFaint, fontSize = 11.sp)
                    }
                }
            }

            // Average macro split
            item {
                val pSum = logged.sumOf { it.protein }
                val cSum = logged.sumOf { it.carbs }
                val fSum = logged.sumOf { it.fat }
                GlassCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        SectionTitle("Average macro split", modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(14.dp))
                        MacroDonut(
                            slices = listOf(
                                DonutSlice("Protein", (pSum * 4).toFloat(), Brand.Protein),
                                DonutSlice("Carbs", (cSum * 4).toFloat(), Brand.Carbs),
                                DonutSlice("Fat", (fSum * 9).toFloat(), Brand.Fat)
                            ),
                            centerTop = "${logged.size}",
                            centerBottom = "days"
                        )
                        Spacer(Modifier.height(12.dp))
                        LegendRow(Brand.Protein, "Protein", "${pSum.toInt()} g")
                        LegendRow(Brand.Carbs, "Carbs", "${cSum.toInt()} g")
                        LegendRow(Brand.Fat, "Fat", "${fSum.toInt()} g")
                    }
                }
            }

            // Export analytics PDF
            item {
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Brand.accentGradient())
                        .clickable { onExportPdf(periodLabel, days) }.padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.PictureAsPdf, null, tint = Color(0xFF04120C), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Export analytics PDF", color = Color(0xFF04120C), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TogglePill(label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(11.dp))
            .background(if (active) Brand.Emerald else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (active) Color(0xFF04120C) else Brand.TextMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(18.dp)).background(Brand.Surface.copy(alpha = 0.72f)).padding(14.dp)
    ) {
        Column {
            Text(value, color = Brand.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Brand.TextMuted, fontSize = 11.sp)
        }
    }
}

private fun labelsFor(days: List<Analytics.DayTotal>, isWeek: Boolean): List<String> {
    val dow = SimpleDateFormat("EEE", Locale.getDefault())
    val dom = SimpleDateFormat("d", Locale.getDefault())
    return days.mapIndexed { i, d ->
        when {
            isWeek -> dow.format(Date(d.startMillis)).take(1)
            i % 5 == 0 -> dom.format(Date(d.startMillis))
            else -> ""
        }
    }
}
