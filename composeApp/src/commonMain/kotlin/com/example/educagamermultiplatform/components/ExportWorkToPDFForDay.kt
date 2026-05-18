package com.example.educagamermultiplatform.components

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.example.educagamer.work.WorkEntry
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfWriter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import kotlinx.coroutines.withContext


fun exportWorkToPDFForDay(
    context: Context,
    year: Int,
    month: Int,
    day: Int,
    workEntries: List<WorkEntry>
) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val fileName =
                "reporte_diario_${year}-${"%02d".format(month)}-${"%02d".format(day)}.pdf"
            val contentResolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri =
                contentResolver.insert(MediaStore.Files.getContentUri("external"), contentValues)

            uri?.let {
                contentResolver.openOutputStream(it)?.use { stream ->
                    val pdfWriter = PdfWriter(stream)
                    val pdfDocument = PdfDocument(pdfWriter)
                    val document = Document(pdfDocument, PageSize.A4)
                    document.setMargins(20f, 20f, 20f, 20f)

                    // Título del reporte
                    document.add(
                        Paragraph("REPORTE DIARIO: ${"%02d".format(day)}/${"%02d".format(month)}/$year")
                            .setTextAlignment(TextAlignment.CENTER)
                            .setFontSize(16f)
                            .setBold()
                    )

                    // Tabla de trabajo
                    val table = Table(floatArrayOf(2f, 2f, 2f, 2f, 2f)).useAllAvailableWidth()
                    val headers = listOf("Nombre", "Hora entrada", "Hora salida", "Pausas", "Total")
                    headers.forEach { header ->
                        table.addHeaderCell(
                            Cell().add(Paragraph(header).setBold())
                                .setTextAlignment(TextAlignment.CENTER)
                        )
                    }

                    // Filtramos las entradas por la fecha exacta
                    val filteredEntries = workEntries.filter {
                        it.date == "$year-${"%02d".format(month)}-${
                            "%02d".format(day)
                        }"
                    }

                    filteredEntries.forEach { entry ->
                        val entryTime = entry.entryTime
                        val exitTime = entry.exitTime
                        val totalHours = calculateTotalHoursPDF(
                            entry.entryTime,
                            entry.exitTime,
                            entry.pauseHistory
                        )
                        val pauses =
                            entry.pauseHistory.joinToString(", ") { "${it.first ?: "No registrado"} - ${it.second ?: "No registrado"}" }

                        table.addCell(entry.name)
                        table.addCell(entryTime)
                        table.addCell(exitTime)
                        table.addCell(pauses)
                        table.addCell(totalHours)
                    }

                    // Añadir la tabla al documento
                    document.add(table)

                    // Cerrar el documento
                    document.close()

                    // Mostrar mensaje de éxito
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