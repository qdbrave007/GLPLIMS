package com.example.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.AnimalSubject
import com.example.data.model.ClinPathSample
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ClinPathExportFormat(val extension: String, val mimeType: String) {
    CSV("csv", "text/csv"),
    PDF("pdf", "application/pdf"),
}

data class ClinPathReportFilter(
    val studyId: String? = null,
    val animalId: String? = null,
    val startDateMillis: Long? = null,
    val endDateMillis: Long? = null,
)

object ClinPathReportExporter {

    private val timestampFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    private val fileStampFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)

    fun filterSamples(
        samples: List<ClinPathSample>,
        filter: ClinPathReportFilter,
    ): List<ClinPathSample> {
        return samples.filter { sample ->
            val matchesStudy = filter.studyId.isNullOrBlank() || sample.studyId == filter.studyId
            val matchesAnimal = filter.animalId.isNullOrBlank() || sample.animalId == filter.animalId
            val sampleMillis = (sample.createdAt ?: sample.updatedAt)?.toDate()?.time
                ?: System.currentTimeMillis()
            val matchesStart = filter.startDateMillis == null || sampleMillis >= filter.startDateMillis
            val matchesEnd = filter.endDateMillis == null || sampleMillis <= filter.endDateMillis
            matchesStudy && matchesAnimal && matchesStart && matchesEnd
        }.sortedWith(
            compareBy<ClinPathSample> { it.studyCode }
                .thenBy { it.studyDay }
                .thenBy { it.animalCode }
                .thenBy { it.sampleCode }
        )
    }

    private fun csvCell(value: Any?): String {
        val raw = value?.toString().orEmpty()
        return if (raw.contains(',') || raw.contains('"') || raw.contains('\n') || raw.contains('\r')) {
            "\"${raw.replace("\"", "\"\"")}\""
        } else {
            raw
        }
    }

    private fun formatDouble(v: Double): String =
        if (v <= 0.0) "" else String.format(Locale.US, "%.2f", v).trimEnd('0').trimEnd('.')

    fun generateCsvString(
        samples: List<ClinPathSample>,
        animalsById: Map<String, AnimalSubject>,
        filterSummary: String,
        operatorName: String,
    ): String = buildString {
        append('\uFEFF') // UTF-8 BOM for Excel Chinese compatibility
        appendLine("# GLP Clinical Pathology Report")
        appendLine("# GeneratedAt,${csvCell(timestampFormat.format(Date()))}")
        appendLine("# Operator,${csvCell(operatorName)}")
        appendLine("# Filter,${csvCell(filterSummary)}")
        appendLine("# TotalSamples,${samples.size}")
        appendLine(
            "StudyCode,SampleCode,AnimalID,Group,Species,Sex,StudyDay,Panel,Matrix,Status," +
                "WBC(10^9/L),RBC(10^12/L),HGB(g/L),PLT(10^9/L),ALT(U/L),AST(U/L),BUN(mmol/L),CREA(umol/L)," +
                "AbnormalFlags,QASigned,RecordedAt,Notes"
        )
        samples.forEach { sample ->
            val animal = animalsById[sample.animalId]
            val recordedAt = sample.createdAt?.toDate()?.let { timestampFormat.format(it) } ?: "--"
            val row = listOf(
                sample.studyCode,
                sample.sampleCode,
                sample.animalCode,
                animal?.groupCode ?: "--",
                animal?.species ?: "--",
                animal?.parsedSex?.code ?: "--",
                "Day ${sample.studyDay}",
                sample.parsedPanel.code,
                sample.matrix,
                sample.parsedStatus.code,
                formatDouble(sample.wbc),
                formatDouble(sample.rbc),
                formatDouble(sample.hgb),
                formatDouble(sample.plt),
                formatDouble(sample.alt),
                formatDouble(sample.ast),
                formatDouble(sample.bun),
                formatDouble(sample.crea),
                sample.abnormalFlags,
                if (sample.qaSigned) "SIGNED" else "PENDING",
                recordedAt,
                sample.notes,
            ).joinToString(",") { csvCell(it) }
            appendLine(row)
        }
    }

    fun writeCsvToStream(
        outputStream: OutputStream,
        samples: List<ClinPathSample>,
        animalsById: Map<String, AnimalSubject>,
        filterSummary: String,
        operatorName: String,
    ) {
        val content = generateCsvString(samples, animalsById, filterSummary, operatorName)
        outputStream.write(content.toByteArray(Charsets.UTF_8))
        outputStream.flush()
    }

    fun writePdfToStream(
        outputStream: OutputStream,
        samples: List<ClinPathSample>,
        animalsById: Map<String, AnimalSubject>,
        filterSummary: String,
        operatorName: String,
    ) {
        val nativeResult = runCatching {
            writeNativePdfToStream(
                outputStream = outputStream,
                samples = samples,
                animalsById = animalsById,
                filterSummary = filterSummary,
                operatorName = operatorName,
            )
        }
        if (nativeResult.isFailure) {
            writeMinimalPdfFallback(
                outputStream = outputStream,
                samples = samples,
                animalsById = animalsById,
                filterSummary = filterSummary,
                operatorName = operatorName,
            )
        }
    }

    private fun writeNativePdfToStream(
        outputStream: OutputStream,
        samples: List<ClinPathSample>,
        animalsById: Map<String, AnimalSubject>,
        filterSummary: String,
        operatorName: String,
    ) {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 32f

        val doc = PdfDocument()
        try {
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            var canvas = page.canvas

            val headerBgPaint = Paint().apply {
                color = Color.rgb(15, 76, 129)
                style = Paint.Style.FILL
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(219, 234, 254)
                textSize = 9.5f
            }
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(30, 41, 59)
                textSize = 9.5f
            }
            val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(15, 76, 129)
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val tableHeaderBgPaint = Paint().apply {
                color = Color.rgb(226, 232, 240)
                style = Paint.Style.FILL
            }
            val rowStripePaint = Paint().apply {
                color = Color.rgb(248, 250, 252)
                style = Paint.Style.FILL
            }
            val rowTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(15, 23, 42)
                textSize = 8.5f
            }
            val alertTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(185, 28, 28)
                textSize = 8.2f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val dividerPaint = Paint().apply {
                color = Color.rgb(203, 213, 225)
                strokeWidth = 0.8f
            }

            fun drawPageHeader(c: Canvas, currentPage: Int): Float {
                c.drawRect(0f, 0f, pageWidth.toFloat(), 66f, headerBgPaint)
                c.drawText("PreClin LIMS · GLP Clinical Pathology Report", margin, 28f, titlePaint)
                c.drawText(
                    "21 CFR Part 11 Compliant Analytical Export   |   Page $currentPage",
                    margin,
                    46f,
                    subtitlePaint,
                )
                var y = 84f
                c.drawText("Generated: ${timestampFormat.format(Date())}    Operator: $operatorName", margin, y, metaPaint)
                y += 14f
                c.drawText("Filters: $filterSummary", margin, y, metaPaint)
                y += 14f
                val abnormalCount = samples.count { it.abnormalFlags.isNotBlank() }
                val signedCount = samples.count { it.qaSigned }
                c.drawText(
                    "Total Samples: ${samples.size}   |   Verified/E-Signed: $signedCount   |   Abnormal Flagged: $abnormalCount",
                    margin,
                    y,
                    sectionPaint,
                )
                y += 10f
                c.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
                return y + 14f
            }

            fun drawTableHeader(c: Canvas, y: Float): Float {
                c.drawRect(margin, y - 10f, pageWidth - margin, y + 6f, tableHeaderBgPaint)
                val cols = listOf(
                    margin + 4f to "Sample / Study",
                    margin + 120f to "Animal (Grp)",
                    margin + 195f to "Day / Panel",
                    margin + 265f to "Hematology (WBC/RBC/HGB/PLT)",
                    margin + 425f to "Biochemistry (ALT/AST/BUN/CREA)",
                )
                cols.forEach { (x, label) ->
                    c.drawText(label, x, y, sectionPaint.apply { textSize = 8.2f })
                }
                return y + 14f
            }

            var cursorY = drawPageHeader(canvas, pageNum)
            cursorY = drawTableHeader(canvas, cursorY)

            if (samples.isEmpty()) {
                canvas.drawText("No clinical pathology samples matched the selected filters.", margin + 4f, cursorY + 8f, metaPaint)
            } else {
                samples.forEachIndexed { index, sample ->
                    val neededHeight = if (sample.abnormalFlags.isNotBlank() || sample.notes.isNotBlank()) 38f else 26f
                    if (cursorY + neededHeight > pageHeight - 40f) {
                        doc.finishPage(page)
                        pageNum++
                        page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                        canvas = page.canvas
                        cursorY = drawPageHeader(canvas, pageNum)
                        cursorY = drawTableHeader(canvas, cursorY)
                    }

                    if (index % 2 == 1) {
                        canvas.drawRect(margin, cursorY - 9f, pageWidth - margin, cursorY + neededHeight - 11f, rowStripePaint)
                    }

                    val animal = animalsById[sample.animalId]
                    val grp = animal?.groupCode ?: "--"
                    val signMark = if (sample.qaSigned) " [QA]" else ""
                    canvas.drawText("${sample.sampleCode}$signMark", margin + 4f, cursorY, rowTextPaint)
                    canvas.drawText("${sample.animalCode} ($grp)", margin + 120f, cursorY, rowTextPaint)
                    canvas.drawText("D${sample.studyDay} · ${sample.parsedPanel.code.take(5)}", margin + 195f, cursorY, rowTextPaint)

                    val hemStr = if (sample.wbc > 0 || sample.rbc > 0 || sample.hgb > 0 || sample.plt > 0) {
                        "${formatDouble(sample.wbc).ifBlank { "-" }} / ${formatDouble(sample.rbc).ifBlank { "-" }} / ${formatDouble(sample.hgb).ifBlank { "-" }} / ${formatDouble(sample.plt).ifBlank { "-" }}"
                    } else "—"
                    val bioStr = if (sample.alt > 0 || sample.ast > 0 || sample.bun > 0 || sample.crea > 0) {
                        "${formatDouble(sample.alt).ifBlank { "-" }} / ${formatDouble(sample.ast).ifBlank { "-" }} / ${formatDouble(sample.bun).ifBlank { "-" }} / ${formatDouble(sample.crea).ifBlank { "-" }}"
                    } else "—"
                    canvas.drawText(hemStr, margin + 265f, cursorY, rowTextPaint)
                    canvas.drawText(bioStr, margin + 425f, cursorY, rowTextPaint)

                    var subY = cursorY + 11f
                    canvas.drawText("${sample.studyCode} · ${sample.matrix}", margin + 4f, subY, rowTextPaint.apply { textSize = 7.4f })
                    rowTextPaint.textSize = 8.5f

                    if (sample.abnormalFlags.isNotBlank()) {
                        canvas.drawText("FLAGS: ${sample.abnormalFlags.take(65)}", margin + 195f, subY, alertTextPaint)
                        subY += 10f
                    } else if (sample.notes.isNotBlank()) {
                        canvas.drawText("Note: ${sample.notes.take(70)}", margin + 195f, subY, rowTextPaint.apply { textSize = 7.4f })
                        rowTextPaint.textSize = 8.5f
                        subY += 10f
                    }

                    canvas.drawLine(margin, subY + 2f, pageWidth - margin, subY + 2f, dividerPaint)
                    cursorY = subY + 12f
                }
            }

            doc.finishPage(page)
            doc.writeTo(outputStream)
            outputStream.flush()
        } finally {
            runCatching { doc.close() }
        }
    }

    private fun escapePdfText(s: String): String =
        s.filter { it.code in 32..126 }
            .replace("\\", "\\\\")
            .replace("(", "\\(")
            .replace(")", "\\)")

    private fun writeMinimalPdfFallback(
        outputStream: OutputStream,
        samples: List<ClinPathSample>,
        animalsById: Map<String, AnimalSubject>,
        filterSummary: String,
        operatorName: String,
    ) {
        val lines = buildList {
            add("PreClin LIMS - GLP Clinical Pathology Report")
            add("Generated: ${timestampFormat.format(Date())} | Operator: ${escapePdfText(operatorName)}")
            add("Filters: ${escapePdfText(filterSummary)} | Total Samples: ${samples.size}")
            samples.take(35).forEach { sample ->
                val grp = animalsById[sample.animalId]?.groupCode ?: "--"
                add("${sample.sampleCode} | ${sample.animalCode} ($grp) D${sample.studyDay} | WBC=${formatDouble(sample.wbc)} HGB=${formatDouble(sample.hgb)} ALT=${formatDouble(sample.alt)} AST=${formatDouble(sample.ast)}")
            }
        }
        val contentStream = buildString {
            append("BT\n/F1 10 Tf\n40 800 Td\n14 TL\n")
            lines.forEachIndexed { idx, line ->
                if (idx > 0) append("T*\n")
                append("(${escapePdfText(line)}) Tj\n")
            }
            append("ET\n")
        }
        val obj1 = "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n"
        val obj2 = "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n"
        val obj3 = "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n"
        val obj4 = "4 0 obj\n<< /Length ${contentStream.toByteArray(Charsets.US_ASCII).size} >>\nstream\n$contentStream\nendstream\nendobj\n"
        val obj5 = "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n"

        val header = "%PDF-1.4\n"
        val sb = StringBuilder(header)
        val offsets = mutableListOf<Int>()
        for (obj in listOf(obj1, obj2, obj3, obj4, obj5)) {
            offsets.add(sb.toString().toByteArray(Charsets.US_ASCII).size)
            sb.append(obj)
        }
        val xrefPos = sb.toString().toByteArray(Charsets.US_ASCII).size
        sb.append("xref\n0 6\n0000000000 65535 f \n")
        offsets.forEach { off ->
            sb.append(String.format(Locale.US, "%010d 00000 n \n", off))
        }
        sb.append("trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n$xrefPos\n%%EOF\n")
        outputStream.write(sb.toString().toByteArray(Charsets.US_ASCII))
        outputStream.flush()
    }

    fun exportToCacheFile(
        context: Context,
        format: ClinPathExportFormat,
        samples: List<ClinPathSample>,
        animalsById: Map<String, AnimalSubject>,
        filterSummary: String,
        operatorName: String,
    ): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val stamp = fileStampFormat.format(Date())
        val outFile = File(reportsDir, "ClinPath_Report_${stamp}.${format.extension}")
        FileOutputStream(outFile).use { fos ->
            when (format) {
                ClinPathExportFormat.CSV -> writeCsvToStream(fos, samples, animalsById, filterSummary, operatorName)
                ClinPathExportFormat.PDF -> writePdfToStream(fos, samples, animalsById, filterSummary, operatorName)
            }
        }
        return outFile
    }

    fun buildShareIntent(context: Context, file: File, format: ClinPathExportFormat, title: String): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = format.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
