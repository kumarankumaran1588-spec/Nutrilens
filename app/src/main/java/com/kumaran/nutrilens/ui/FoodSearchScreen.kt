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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.kumaran.nutrilens.data.FoodEntry
import com.kumaran.nutrilens.data.NutritionResult
import com.kumaran.nutrilens.util.FoodDb

@Composable
fun FoodSearchScreen(
    foods: List<FoodEntry>,
    onBack: () -> Unit,
    onLog: (NutritionResult) -> Unit
) {
    val topPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<FoodEntry?>(null) }

    val results = remember(query, foods) { FoodDb.search(foods, query) }

    Column(
        Modifier.fillMaxSize().padding(top = topPad + 12.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Brand.Surface).clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Brand.Text, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Food database", color = Brand.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("USDA · offline · free", color = Brand.Lime, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            placeholder = { Text("Search foods — e.g. rice, banana, milk", color = Brand.TextFaint, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, null, tint = Brand.TextMuted) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Brand.Text),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Brand.Emerald,
                unfocusedBorderColor = Brand.Stroke,
                cursorColor = Brand.Emerald,
                focusedContainerColor = Brand.Surface.copy(alpha = 0.6f),
                unfocusedContainerColor = Brand.Surface.copy(alpha = 0.6f)
            )
        )

        Spacer(Modifier.height(12.dp))

        when {
            foods.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Brand.Emerald)
                        Spacer(Modifier.height(12.dp))
                        Text("Loading USDA database…", color = Brand.TextMuted, fontSize = 13.sp)
                    }
                }
            }
            query.isBlank() -> {
                Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.TopCenter) {
                    Text(
                        "Type to search ${foods.size} USDA foods. Tap a result, set the grams, and it's logged — no internet, no cost.",
                        color = Brand.TextMuted, fontSize = 14.sp
                    )
                }
            }
            results.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.TopCenter) {
                    Text("No match. Try a simpler word, or use a photo/Describe for cooked dishes.", color = Brand.TextMuted, fontSize = 14.sp)
                }
            }
            else -> {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(results) { food ->
                        FoodRow(food) { selected = food }
                    }
                }
            }
        }
    }

    if (selected != null) {
        PortionDialog(
            food = selected!!,
            onDismiss = { selected = null },
            onConfirm = { grams ->
                val f = selected!!
                selected = null
                onLog(f.toResult(grams))
            }
        )
    }
}

@Composable
private fun FoodRow(food: FoodEntry, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brand.Surface.copy(alpha = 0.72f))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(food.name, color = Brand.Text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(
                    "per 100 g · ${food.kcal.toInt()} kcal · P ${food.protein.toInt()} · C ${food.carbs.toInt()} · F ${food.fat.toInt()}",
                    color = Brand.TextMuted, fontSize = 11.sp
                )
            }
            Text("+", color = Brand.Emerald, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PortionDialog(food: FoodEntry, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var grams by remember { mutableStateOf("100") }
    Dialog(onDismissRequest = onDismiss) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brand.Surface)
                .border(1.dp, Brand.Stroke, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column {
                Text(food.name, color = Brand.Text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("${food.kcal.toInt()} kcal per 100 g", color = Brand.TextMuted, fontSize = 12.sp)
                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = grams,
                    onValueChange = { s -> grams = s.filter { it.isDigit() }.take(4) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Grams", color = Brand.TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Brand.Text),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Brand.Emerald,
                        unfocusedBorderColor = Brand.Stroke,
                        cursorColor = Brand.Emerald
                    )
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(50, 100, 150, 200).forEach { g ->
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Brand.SurfaceHi)
                                .clickable { grams = g.toString() }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("${g}g", color = Brand.Text, fontSize = 13.sp)
                        }
                    }
                }

                // live preview
                val g = grams.toDoubleOrNull() ?: 0.0
                val s = g / 100.0
                Spacer(Modifier.height(16.dp))
                Text(
                    "${(food.kcal * s).toInt()} kcal · ${(food.protein * s).toInt()}g protein",
                    color = Brand.Emerald, fontSize = 15.sp, fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Brand.SurfaceHi)
                            .clickable(onClick = onDismiss).padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) { Text("Cancel", color = Brand.TextMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Brand.accentGradient())
                            .clickable { if (g > 0) onConfirm(g) }.padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) { Text("Add to log", color = Color(0xFF04120C), fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
