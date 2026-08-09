package com.kumaran.nutrilens.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.kumaran.nutrilens.data.Analytics
import com.kumaran.nutrilens.data.NutritionResult
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    private const val PAGE_W = 595 // A4 @ 72dpi
    private const val PAGE_H = 842
    private const val MARGIN = 40f

    /** Builds a PDF report and returns a shareable content Uri. */
    fun export(context: Context, r: NutritionResult): android.net.Uri {
        val doc = PdfDocument()
        var pageNumber = 1
        var page = newPage(doc, pageNumber)
        var canvas = page.canvas
        var y = MARGIN

        val title = Paint().apply { color = Color.parseColor("#0B0F14"); textSize = 24f; isFakeBoldText = true; isAntiAlias = true }
        val accent = Paint().apply { color = Color.parseColor("#0E9F6E"); textSize = 13f; isFakeBoldText = true; isAntiAlias = true }
        val h = Paint().apply { color = Color.parseColor("#111827"); textSize = 14f; isFakeBoldText = true; isAntiAlias = true }
        val body = Paint().apply { color = Color.parseColor("#374151"); textSize = 12f; isAntiAlias = true }
        val muted = Paint().apply { color = Color.parseColor("#6B7280"); textSize = 11f; isAntiAlias = true }
        val line = Paint().apply { color = Color.parseColor("#E5E7EB"); strokeWidth = 1f }

        // Header
        canvas.drawText("NutriLens", MARGIN, y + 8, title)
        canvas.drawText("Nutrition Report", MARGIN, y + 26, accent)
        val date = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(r.timestamp))
        canvas.drawText(date, PAGE_W - MARGIN - body.measureText(date), y + 8, muted)
        y += 44
        canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, line)
        y += 24

        // Dish summary
        canvas.drawText(r.dishName, MARGIN, y, h)
        y += 18
        canvas.drawText("Serving: ${r.servingEstimate}   ·   Confidence: ${r.confidence}", MARGIN, y, muted)
        y += 26

        // Calories + macros table
        canvas.drawText("ENERGY & MACRONUTRIENTS", MARGIN, y, accent)
        y += 6
        canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, line)
        y += 18

        val macroRows = listOf(
            "Calories" to "${r.calories.toInt()} kcal",
            "Protein" to fmt(r.macros.proteinG, "g"),
            "Carbohydrates" to fmt(r.macros.carbsG, "g"),
            "  of which sugars" to fmt(r.macros.sugarG, "g"),
            "Fat" to fmt(r.macros.fatG, "g"),
            "Fibre" to fmt(r.macros.fibreG, "g")
        )
        macroRows.forEach { (k, v) ->
            canvas.drawText(k, MARGIN, y, body)
            canvas.drawText(v, PAGE_W - MARGIN - body.measureText(v), y, h)
            y += 18
        }
        y += 14

        // Micronutrients
        canvas.drawText("MICRONUTRIENTS", MARGIN, y, accent)
        y += 6
        canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, line)
        y += 18
        r.micros.forEach { m ->
            if (y > PAGE_H - MARGIN - 40) {
                doc.finishPage(page)
                pageNumber++
                page = newPage(doc, pageNumber)
                canvas = page.canvas
                y = MARGIN
            }
            val left = m.name
            val right = "${fmt(m.amount, m.unit)}   (${m.percentDv.toInt()}% DV)"
            canvas.drawText(left, MARGIN, y, body)
            canvas.drawText(right, PAGE_W - MARGIN - body.measureText(right), y, body)
            y += 17
        }
        y += 16

        // Advice (wrapped)
        if (r.advice.isNotBlank()) {
            if (y > PAGE_H - MARGIN - 80) {
                doc.finishPage(page); pageNumber++; page = newPage(doc, pageNumber); canvas = page.canvas; y = MARGIN
            }
            canvas.drawText("ADVICE", MARGIN, y, accent)
            y += 6
            canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, line)
            y += 18
            wrap(r.advice, body, PAGE_W - 2 * MARGIN).forEach { ln ->
                if (y > PAGE_H - MARGIN) { doc.finishPage(page); pageNumber++; page = newPage(doc, pageNumber); canvas = page.canvas; y = MARGIN }
                canvas.drawText(ln, MARGIN, y, body)
                y += 16
            }
        }

        // Footer disclaimer
        val disclaimer = "Estimates from a single photo — not a substitute for lab analysis or medical advice."
        canvas.drawText(disclaimer, MARGIN, PAGE_H - 24f, muted)

        doc.finishPage(page)

        val dir = File(context.getExternalFilesDir(null), "reports").apply { mkdirs() }
        val file = File(dir, "NutriLens_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    private fun newPage(doc: PdfDocument, number: Int): PdfDocument.Page {
        val info = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, number).create()
        val page = doc.startPage(info)
        page.canvas.drawColor(Color.WHITE)
        return page
    }

    private fun fmt(v: Double, unit: String): String {
        val n = if (v % 1.0 == 0.0) v.toInt().toString() else String.format(Locale.US, "%.1f", v)
        return if (unit.isBlank()) n else "$n $unit"
    }

    private fun wrap(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (w in words) {
            val candidate = if (current.isEmpty()) w else "$current $w"
            if (paint.measureText(candidate) > maxWidth && current.isNotEmpty()) {
                lines.add(current.toString())
                current = StringBuilder(w)
            } else {
                current = StringBuilder(candidate)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    /** Builds an analytics report over a set of daily totals and returns a shareable Uri. */
    fun exportAnalytics(
        context: Context,
        periodLabel: String,
        days: List<Analytics.DayTotal>
    ): android.net.Uri {
        val logged = days.filter { it.hasData }
        val avgKcal = if (logged.isEmpty()) 0.0 else logged.sumOf { it.kcal } / logged.size
        val avgProtein = if (logged.isEmpty()) 0.0 else logged.sumOf { it.protein } / logged.size
        val avgCarbs = if (logged.isEmpty()) 0.0 else logged.sumOf { it.carbs } / logged.size
        val avgFat = if (logged.isEmpty()) 0.0 else logged.sumOf { it.fat } / logged.size

        val doc = PdfDocument()
        var pageNumber = 1
        var page = newPage(doc, pageNumber)
        var canvas = page.canvas
        var y = MARGIN

        val title = Paint().apply { color = Color.parseColor("#0B0F14"); textSize = 24f; isFakeBoldText = true; isAntiAlias = true }
        val accent = Paint().apply { color = Color.parseColor("#0E9F6E"); textSize = 13f; isFakeBoldText = true; isAntiAlias = true }
        val h = Paint().apply { color = Color.parseColor("#111827"); textSize = 13f; isFakeBoldText = true; isAntiAlias = true }
        val body = Paint().apply { color = Color.parseColor("#374151"); textSize = 11f; isAntiAlias = true }
        val muted = Paint().apply { color = Color.parseColor("#6B7280"); textSize = 11f; isAntiAlias = true }
        val line = Paint().apply { color = Color.parseColor("#E5E7EB"); strokeWidth = 1f }

        canvas.drawText("NutriLens", MARGIN, y + 8, title)
        canvas.drawText("Analytics — $periodLabel", MARGIN, y + 26, accent)
        val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        canvas.drawText(date, PAGE_W - MARGIN - body.measureText(date), y + 8, muted)
        y += 44
        canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, line)
        y += 22

        canvas.drawText("SUMMARY", MARGIN, y, accent); y += 18
        val summary = listOf(
            "Days logged" to "${logged.size} of ${days.size}",
            "Avg calories" to "${avgKcal.toInt()} kcal",
            "Avg protein" to "${avgProtein.toInt()} g",
            "Avg carbs" to "${avgCarbs.toInt()} g",
            "Avg fat" to "${avgFat.toInt()} g"
        )
        summary.forEach { (k, v) ->
            canvas.drawText(k, MARGIN, y, body)
            canvas.drawText(v, PAGE_W - MARGIN - h.measureText(v), y, h)
            y += 17
        }
        y += 16

        canvas.drawText("DAILY BREAKDOWN", MARGIN, y, accent); y += 6
        canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, line); y += 16
        // column headers
        val cols = floatArrayOf(MARGIN, 150f, 240f, 330f, 420f, 500f)
        canvas.drawText("Date", cols[0], y, h)
        canvas.drawText("kcal", cols[1], y, h)
        canvas.drawText("P", cols[2], y, h)
        canvas.drawText("C", cols[3], y, h)
        canvas.drawText("F", cols[4], y, h)
        canvas.drawText("Fibre", cols[5], y, h)
        y += 16

        val df = SimpleDateFormat("EEE dd MMM", Locale.getDefault())
        for (d in days) {
            if (y > PAGE_H - MARGIN - 30) {
                doc.finishPage(page); pageNumber++; page = newPage(doc, pageNumber); canvas = page.canvas; y = MARGIN
            }
            val p = if (d.hasData) body else muted
            canvas.drawText(df.format(Date(d.startMillis)), cols[0], y, p)
            canvas.drawText("${d.kcal.toInt()}", cols[1], y, p)
            canvas.drawText("${d.protein.toInt()}", cols[2], y, p)
            canvas.drawText("${d.carbs.toInt()}", cols[3], y, p)
            canvas.drawText("${d.fat.toInt()}", cols[4], y, p)
            canvas.drawText("${d.fibre.toInt()}", cols[5], y, p)
            y += 15
        }

        val disclaimer = "Estimates aggregated from logged entries — not medical advice."
        canvas.drawText(disclaimer, MARGIN, PAGE_H - 24f, muted)

        doc.finishPage(page)

        val dir = File(context.getExternalFilesDir(null), "reports").apply { mkdirs() }
        val file = File(dir, "NutriLens_Analytics_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
