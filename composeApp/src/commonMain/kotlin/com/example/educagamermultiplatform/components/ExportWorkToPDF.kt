package com.example.educagamermultiplatform.components

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.example.educagamer.work.WorkEntry
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.*
import com.itextpdf.layout.properties.AreaBreakType
import com.itextpdf.layout.properties.TextAlignment
import kotlinx.coroutines.*
import java.io.OutputStream
import java.text.ParseException
import java.text.SimpleDateFormat
import java.time.YearMonth
import java.util.Locale

fun exportWorkToPDF(context: Context, year: Int, month: Int, workEntries: List<WorkEntry>) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val timestamp = System.currentTimeMillis()
            val fileName = "reporte_mensual_$timestamp.pdf"
            val contentResolver: ContentResolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri =
                contentResolver.insert(MediaStore.Files.getContentUri("external"), contentValues)

            uri?.let {
                val outputStream: OutputStream? = contentResolver.openOutputStream(it)
                outputStream?.let { stream ->
                    val pdfWriter = PdfWriter(stream)
                    val pdfDocument = PdfDocument(pdfWriter)
                    val document = Document(pdfDocument)
                    document.setMargins(20f, 20f, 20f, 20f)

                    // Titulo del PDF
                    document.add(
                        Paragraph("VISTA MENSUAL")
                            .setTextAlignment(TextAlignment.CENTER)
                            .setFontSize(16f)
                            .setBold()
                    )

                    document.add(
                        Paragraph("Año: $year  Mes: $month")
                            .setFontSize(12f)
                            .setMarginBottom(7f)
                    )

                    val groupedEntries = workEntries.groupBy { it.name }

                    groupedEntries.forEach { (workerName, entries) ->
                        document.add(
                            Paragraph("\nNombre trabajador: $workerName").setBold().setFontSize(14f)
                        )

                        val table = Table(
                            floatArrayOf(
                                1f,
                                2f,
                                2f,
                                2f,
                                3f
                            )
                        ).useAllAvailableWidth()  // Aumentando la columna para las Pausas
                        val headers =
                            listOf("DIA", "Hora entrada", "Hora salida", "Pausas", "Total")
                        headers.forEach { header ->
                            table.addHeaderCell(
                                Cell().add(Paragraph(header).setBold())
                                    .setTextAlignment(TextAlignment.CENTER)
                            )
                        }

                        for (day in 1..daysInMonth(year, month)) {
                            val formattedDay = String.format("%02d", day)
                            val dayEntries = entries.filter { it.date.endsWith("-$formattedDay") }
                            val firstEntry = dayEntries.getOrNull(0)

                            val entryTime1 =
                                firstEntry?.entryTime?.substringAfter(", ")?.substringBefore(" UTC")
                                    ?: "-"
                            val exitTime1 =
                                firstEntry?.exitTime?.substringAfter(", ")?.substringBefore(" UTC")
                                    ?: "-"
                            val totalHours = if (entryTime1 != "-" && exitTime1 != "-") {
                                calculateTotalHoursPDF(
                                    entryTime1,
                                    exitTime1,
                                    firstEntry?.pauseHistory ?: emptyList()
                                )
                            } else "-"

                            // Mostrar las pausas (si existen)
                            val pauses = firstEntry?.pauseHistory?.joinToString(", ") {
                                "${it.first ?: "No registrado"} - ${it.second ?: "No registrado"}"
                            } ?: "No registrado"

                            table.addCell(day.toString())
                            table.addCell(entryTime1)
                            table.addCell(exitTime1)
                            table.addCell(pauses)
                            table.addCell(totalHours)
                        }

                        document.add(table)
                        document.add(Paragraph("\n"))
                        document.add(AreaBreak(AreaBreakType.NEXT_PAGE))
                    }

                    document.close()
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "PDF guardado en: ${it.path}", Toast.LENGTH_LONG)
                            .show()
                    }
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Error al exportar PDF: ${e.message}", Toast.LENGTH_LONG)
                    .show()
            }
        }
    }
}

fun daysInMonth(year: Int, month: Int): Int {
    return YearMonth.of(year, month).lengthOfMonth()
}

fun calculateTotalHoursPDF(
    entryTime: String,
    exitTime: String,
    pauseHistory: List<Pair<String?, String?>>
): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return try {
        val entryDate = formatter.parse(entryTime)
        val exitDate = formatter.parse(exitTime)

        if (entryDate != null && exitDate != null) {
            val totalTimeInMillis = exitDate.time - entryDate.time

            // Restar el tiempo de las pausas
            val totalPauseInMillis = pauseHistory.sumOf { pause ->
                val pauseStart = pause.first?.let { formatter.parse(it) }
                val pauseEnd = pause.second?.let { formatter.parse(it) }

                if (pauseStart != null && pauseEnd != null) {
                    return@sumOf pauseEnd.time - pauseStart.time
                }
                0L
            }

            val finalTimeInMillis = totalTimeInMillis - totalPauseInMillis

            // Convertir el tiempo final a horas
            val finalHours = finalTimeInMillis / (1000 * 60 * 60)
            val finalMinutes = (finalTimeInMillis % (1000 * 60 * 60)) / (1000 * 60)

            String.format("%02d:%02d", finalHours, finalMinutes)
        } else {
            "Error de fecha"
        }
    } catch (e: ParseException) {
        "Error de formato"
    }
}


