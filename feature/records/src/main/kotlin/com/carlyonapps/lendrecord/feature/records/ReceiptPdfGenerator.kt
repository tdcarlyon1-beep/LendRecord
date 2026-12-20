package com.carlyonapps.lendrecord.feature.records

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.carlyonapps.lendrecord.domain.model.LoanDirection
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Part 13 — a plain, printable one-page handover receipt. Built with the
 * platform's own android.graphics.pdf.PdfDocument rather than a PDF library:
 * no new dependency to risk failing to resolve in a sandbox with no Android
 * SDK to actually compile against, and a one-page text receipt needs nothing
 * a library would add over that. Saved under the app's cache dir — the same
 * FileProvider path camera captures already use (file_paths.xml's single
 * `path="."` cache-path entry covers the whole cache root) — since a receipt
 * is a share-once artifact, not something the app needs to keep around.
 */
object ReceiptPdfGenerator {

    private const val PAGE_WIDTH = 595   // A4 at 72dpi
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 48f

    // Close approximations of the Deep Navy / Teal brand palette (core/designsystem's
    // actual Color.kt values aren't reachable here — this is plain android.graphics,
    // not Compose — so these are hand-picked to look consistent, not pixel-matched).
    private const val COLOR_NAVY = 0xFF14213D.toInt()
    private const val COLOR_BODY = 0xFF111827.toInt()
    private const val COLOR_LABEL = 0xFF6B7280.toInt()
    private const val COLOR_RULE = 0xFFE0E4EB.toInt()
    private const val COLOR_FOOTER = 0xFF9CA3AF.toInt()

    fun generate(context: Context, record: LoanRecord): File {
        val document = PdfDocument()
        val page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
        draw(page.canvas, record)
        document.finishPage(page)

        val dir = File(context.cacheDir, "receipts").apply { if (!exists()) mkdirs() }
        val safeName = record.item.name.ifBlank { "item" }.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_')
        val file = File(dir, "Receipt_${safeName}_${record.id.take(8)}.pdf")
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()
        return file
    }

    private fun draw(canvas: Canvas, record: LoanRecord) {
        val titlePaint = Paint().apply { color = COLOR_NAVY; textSize = 22f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true }
        val sectionPaint = Paint().apply { color = COLOR_NAVY; textSize = 13f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true }
        val labelPaint = Paint().apply { color = COLOR_LABEL; textSize = 10.5f; isAntiAlias = true }
        val valuePaint = Paint().apply { color = COLOR_BODY; textSize = 14f; isAntiAlias = true }
        val rulePaint = Paint().apply { color = COLOR_RULE; strokeWidth = 1f }
        val footerPaint = Paint().apply { color = COLOR_FOOTER; textSize = 9f; isAntiAlias = true }

        val left = MARGIN
        val right = PAGE_WIDTH - MARGIN
        val dateFormat = SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
        var y = MARGIN + 12f

        canvas.drawText("LendRecord", left, y, titlePaint)
        y += 20f
        canvas.drawText(if (record.direction == LoanDirection.LENT) "Lending Receipt" else "Borrowing Receipt", left, y, sectionPaint)
        y += 20f
        canvas.drawLine(left, y, right, y, rulePaint)
        y += 30f

        fun row(label: String, value: String) {
            canvas.drawText(label.uppercase(Locale.getDefault()), left, y, labelPaint)
            y += 16f
            canvas.drawText(value, left, y, valuePaint)
            y += 26f
        }

        row("Item", record.item.name)
        record.item.brand?.takeIf { it.isNotBlank() }?.let { row("Brand", it) }
        record.item.model?.takeIf { it.isNotBlank() }?.let { row("Model", it) }
        record.item.serialNumber?.takeIf { it.isNotBlank() }?.let { row("Serial number", it) }
        record.item.estimatedValue?.let { row("Estimated value", it.toString()) }

        row(if (record.direction == LoanDirection.LENT) "Lent to" else "Borrowed from", record.person.name)
        record.person.phone?.takeIf { it.isNotBlank() }?.let { row("Contact phone", it) }
        record.person.email?.takeIf { it.isNotBlank() }?.let { row("Contact email", it) }

        row("Date", dateFormat.format(Date(record.startDate)))
        record.expectedReturnDate?.let { row("Expected return", dateFormat.format(Date(it))) }
        record.returnedDate?.let { row("Returned", dateFormat.format(Date(it))) }
        row("Condition at handover", record.conditionAtHandover.name.lowercase(Locale.getDefault()).replaceFirstChar { it.uppercase() })

        if (record.accessories.isNotEmpty()) {
            canvas.drawText("ACCESSORIES INCLUDED", left, y, labelPaint)
            y += 18f
            record.accessories.forEach { accessory ->
                canvas.drawText("• ${accessory.name}" + if (accessory.isReturned) " (returned)" else "", left, y, valuePaint)
                y += 20f
            }
            y += 8f
        }

        record.handoverNotes?.takeIf { it.isNotBlank() }?.let { notes ->
            canvas.drawText("NOTES", left, y, labelPaint)
            y += 18f
            wrapText(notes, valuePaint, right - left).forEach { line ->
                canvas.drawText(line, left, y, valuePaint)
                y += 18f
            }
        }

        val footerY = PAGE_HEIGHT - MARGIN
        canvas.drawLine(left, footerY - 22f, right, footerY - 22f, rulePaint)
        canvas.drawText("Generated by LendRecord on ${dateFormat.format(Date())} · Not a legal document", left, footerY, footerPaint)
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in text.split(" ")) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) > maxWidth && current.isNotEmpty()) {
                lines.add(current.toString())
                current = StringBuilder(word)
            } else {
                current = StringBuilder(candidate)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }
}
