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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kumaran.nutrilens.data.NutritionResult
import com.kumaran.nutrilens.data.Targets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    history: List<NutritionResult>,
    activity: com.kumaran.nutrilens.data.DailyActivity?,
    apiKeyMissing: Boolean,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onDescribe: () -> Unit,
    onAnalytics: () -> Unit,
    onImportHealth: () -> Unit,
    onSearchFood: () -> Unit,
    onOpen: (NutritionResult) -> Unit
) {
    val topPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = topPad + 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Brand.accentGradient()),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Restaurant, null, tint = Color(0xFF04120C), modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("NutriLens", color = Brand.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Snap a meal, know your macros", color = Brand.TextMuted, fontSize = 13.sp)
                }
            }
        }

        if (apiKeyMissing) {
            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WarningAmber, null, tint = Brand.Amber, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Add your Anthropic API key to local.properties and rebuild to enable analysis.",
                            color = Brand.Text, fontSize = 13.sp
                        )
                    }
                }
            }
        }

        item {
            val todayItems = history.filter { isToday(it.timestamp) }
            val eaten = todayItems.sumOf { it.calories }
            val burned = activity?.activeCalories ?: 0.0
            TodayCard(
                kcal = eaten,
                protein = todayItems.sumOf { it.macros.proteinG },
                carbs = todayItems.sumOf { it.macros.carbsG },
                fat = todayItems.sumOf { it.macros.fatG },
                fibre = todayItems.sumOf { it.macros.fibreG },
                deficit = (Targets.calories + burned) - eaten,
                activity = activity,
                onAnalytics = onAnalytics
            )
        }

        // Daily micronutrient roll-up ("the others")
        item {
            val micros = history.filter { isToday(it.timestamp) }.flatMap { it.micros }
            if (micros.isNotEmpty()) {
                val totals = micros.groupBy { it.name }
                    .map { (name, list) -> name to list.sumOf { it.percentDv } }
                    .sortedByDescending { it.second }
                    .take(8)
                GlassCard {
                    Column(Modifier.fillMaxWidth()) {
                        SectionTitle("Today's micronutrients (% daily value)")
                        Spacer(Modifier.height(14.dp))
                        val palette = listOf(Brand.Emerald, Brand.Blue, Brand.Amber, Brand.Purple, Brand.Rose, Brand.Lime)
                        val bars = totals.mapIndexed { i, (name, dv) ->
                            BarItem(
                                label = name,
                                percent = (dv / 100.0).toFloat(),
                                valueLabel = "${dv.toInt()}%",
                                color = palette[i % palette.size]
                            )
                        }
                        MicroBars(bars)
                    }
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ActionTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.PhotoCamera,
                    title = "Take photo",
                    subtitle = "Use camera",
                    onClick = onCamera
                )
                ActionTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.PhotoLibrary,
                    title = "Upload",
                    subtitle = "From gallery",
                    onClick = onGallery
                )
            }
        }

        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brand.Surface.copy(alpha = 0.72f))
                    .border(1.dp, Brand.Emerald.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                    .clickable(onClick = onSearchFood)
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(46.dp).clip(CircleShape).background(Brand.SurfaceHi),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Search, null, tint = Brand.Emerald, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Search foods", color = Brand.Text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("USDA database — no internet, no cost", color = Brand.TextMuted, fontSize = 12.sp)
                    }
                    Box(
                        Modifier.clip(RoundedCornerShape(8.dp)).background(Brand.Emerald.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("FREE", color = Brand.Emerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brand.Surface.copy(alpha = 0.72f))
                    .clickable(onClick = onDescribe)
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(46.dp).clip(CircleShape).background(Brand.SurfaceHi),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Keyboard, null, tint = Brand.Lime, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Describe it", color = Brand.Text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("Type food instead of a photo — e.g. \"meiji + 2 buns\"", color = Brand.TextMuted, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brand.Surface.copy(alpha = 0.72f))
                    .clickable(onClick = onImportHealth)
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(46.dp).clip(CircleShape).background(Brand.SurfaceHi),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.MonitorHeart, null, tint = Brand.Rose, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Import health", color = Brand.Text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("Upload a Huawei Health screenshot — sleep & calories burned", color = Brand.TextMuted, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            SectionTitle("Recent scans")
        }

        if (history.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        "No scans yet. Take or upload a food photo to get a full macro + micronutrient breakdown, charts and a PDF report.",
                        color = Brand.TextMuted, fontSize = 14.sp
                    )
                }
            }
        } else {
            items(history) { result ->
                HistoryRow(result, onOpen)
            }
        }
    }
}

@Composable
private fun ActionTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Box(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Brand.Surface.copy(alpha = 0.72f))
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Column {
            Box(
                Modifier.size(46.dp).clip(CircleShape).background(Brand.SurfaceHi),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Brand.Emerald, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(title, color = Brand.Text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Brand.TextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun HistoryRow(result: NutritionResult, onOpen: (NutritionResult) -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brand.Surface.copy(alpha = 0.72f))
            .clickable { onOpen(result) }
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (result.imageUri != null) {
                AsyncImage(
                    model = result.imageUri,
                    contentDescription = null,
                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp))
                )
            } else {
                Box(Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)).background(Brand.SurfaceHi))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(result.dishName, color = Brand.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                val time = SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()).format(Date(result.timestamp))
                Text(time, color = Brand.TextFaint, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${result.calories.toInt()}", color = Brand.Emerald, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("kcal", color = Brand.TextMuted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun TodayCard(
    kcal: Double,
    protein: Double,
    carbs: Double,
    fat: Double,
    fibre: Double,
    deficit: Double,
    activity: com.kumaran.nutrilens.data.DailyActivity?,
    onAnalytics: () -> Unit
) {
    GlassCard {
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Today", modifier = Modifier.weight(1f))
                Box(
                    Modifier.clip(RoundedCornerShape(20.dp)).background(Brand.SurfaceHi)
                        .clickable(onClick = onAnalytics).padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.BarChart, null, tint = Brand.Lime, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Analytics", color = Brand.Text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("${kcal.toInt()}", color = Brand.Emerald, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                Text("/ ${Targets.calories.toInt()} kcal", color = Brand.TextMuted, fontSize = 14.sp, modifier = Modifier.padding(bottom = 6.dp))
            }

            // Deficit line (green = under maintenance+burned, i.e. in deficit)
            val inDeficit = deficit >= 0
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (inDeficit) "Deficit" else "Surplus",
                    color = if (inDeficit) Brand.Emerald else Brand.Rose,
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)
                )
                Text(
                    "${kotlin.math.abs(deficit).toInt()} kcal",
                    color = if (inDeficit) Brand.Emerald else Brand.Rose,
                    fontSize = 13.sp, fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))
            MacroProgress("Protein", protein, Targets.proteinG, Brand.Protein)
            MacroProgress("Carbs", carbs, Targets.carbsG, Brand.Carbs)
            MacroProgress("Fat", fat, Targets.fatG, Brand.Fat)
            MacroProgress("Fibre", fibre, 30.0, Brand.Fibre)

            if (activity != null && (activity.hasSleep || activity.hasActivity)) {
                Spacer(Modifier.height(14.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Brand.Stroke.copy(alpha = 0.5f)))
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth()) {
                    if (activity.hasSleep) {
                        MiniStat(
                            icon = Icons.Filled.Bedtime,
                            value = "${trimD(activity.sleepHours)}h" + if (activity.sleepScore > 0) "  ·  ${activity.sleepScore}" else "",
                            label = "Sleep",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (activity.activeCalories > 0) {
                        MiniStat(
                            icon = Icons.Filled.LocalFireDepartment,
                            value = "${activity.activeCalories.toInt()}",
                            label = "Burned kcal",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String, modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Brand.Lime, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(value, color = Brand.Text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Brand.TextMuted, fontSize = 11.sp)
        }
    }
}

private fun trimD(v: Double): String =
    if (v % 1.0 == 0.0) v.toInt().toString() else String.format(java.util.Locale.US, "%.1f", v)

@Composable
private fun MacroProgress(label: String, value: Double, target: Double, color: Color) {
    val frac = if (target > 0) (value / target).toFloat().coerceIn(0f, 1f) else 0f
    Column(Modifier.padding(vertical = 6.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Text(label, color = Brand.Text, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text("${value.toInt()} / ${target.toInt()} g", color = Brand.TextMuted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(6.dp)).background(Brand.SurfaceHi)
        ) {
            Box(
                Modifier.fillMaxWidth(frac).height(9.dp).clip(RoundedCornerShape(6.dp)).background(color)
            )
        }
    }
}

private fun isToday(ts: Long): Boolean {
    val now = java.util.Calendar.getInstance()
    val then = java.util.Calendar.getInstance().apply { timeInMillis = ts }
    return now.get(java.util.Calendar.YEAR) == then.get(java.util.Calendar.YEAR) &&
            now.get(java.util.Calendar.DAY_OF_YEAR) == then.get(java.util.Calendar.DAY_OF_YEAR)
}
