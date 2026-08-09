package com.kumaran.nutrilens.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumaran.nutrilens.data.Staples

@Composable
fun EntryScreen(
    onBack: () -> Unit,
    onAnalyze: (String) -> Unit
) {
    val topPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var text by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = topPad + 12.dp, bottom = 24.dp)
    ) {
        // Top bar
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Brand.Surface).clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Brand.Text, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text("Describe your food", color = Brand.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(20.dp))
        Text(
            "Type what you ate — like you'd tell me in chat. You can combine items and quantities.",
            color = Brand.TextMuted, fontSize = 14.sp
        )
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp),
            placeholder = {
                Text(
                    "e.g. 2 sunshine buns and 1 meiji\n     or  1 plate chicken rice",
                    color = Brand.TextFaint, fontSize = 14.sp
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Brand.Text),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Brand.Emerald,
                unfocusedBorderColor = Brand.Stroke,
                cursorColor = Brand.Emerald,
                focusedContainerColor = Brand.Surface.copy(alpha = 0.6f),
                unfocusedContainerColor = Brand.Surface.copy(alpha = 0.6f)
            )
        )

        if (Staples.quickChips.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            SectionTitle("Quick add")
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Staples.quickChips.forEach { chip ->
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brand.SurfaceHi)
                            .border(1.dp, Brand.Stroke, RoundedCornerShape(20.dp))
                            .clickable {
                                text = if (text.isBlank()) chip else "$text, $chip"
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Bolt, null, tint = Brand.Lime, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(chip, color = Brand.Text, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        val enabled = text.isNotBlank()
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(if (enabled) Brand.accentGradient() else androidx.compose.ui.graphics.SolidColor(Brand.SurfaceHi))
                .clickable(enabled = enabled) { onAnalyze(text) }
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Calculate nutrition",
                color = if (enabled) Color(0xFF04120C) else Brand.TextFaint,
                fontSize = 16.sp, fontWeight = FontWeight.Bold
            )
        }
    }
}
