package com.example.educagamermultiplatform.components

import android.content.Context
import android.widget.Toast
import com.example.educagamer.work.WorkEntry
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.text.SimpleDateFormat
import java.util.Locale
import android.content.ContentValues
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.ParseException


fun exportWorkToExcel(
    context: Context,
    year: Int,
    month: Int,
    workEntries: List<WorkEntry>
) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val workbook = XSSFWorkbook()
            val sheet = workbook.createSheet("Reporte Trabajo")

            val headers = listOf("DIA", "Nombre", "Hora entrada", "Hora salida", "Pausas", "Total")
            val columnWidths = MutableList(headers.size) { headers[it].length }

            // Escribir encabezados
            val headerRow = sheet.createRow(0)
            headers.forEachIndexed { index, text ->
                val cell = headerRow.createCell(index)
                cell.setCellValue(text)
            }

            // Filtrar entradas por mes y año
            val filteredEntries = workEntries.filter {
                val parts = it.date.split("-")
                val entryYear = parts.getOrNull(0)?.toIntOrNull()
                val entryMonth = parts.getOrNull(1)?.toIntOrNull()
                entryYear == year && entryMonth == month
            }

            filteredEntries.forEachIndexed { index, entry ->
                val row = sheet.createRow(index + 1)

                val entryTime = entry.entryTime.substringAfter(" ")
                val exitTime = entry.exitTime.substringAfter(" ")
                val pauses = entry.pauseHistory.joinToString(", ") {
                    "${it.first ?: "No registrado"} - ${it.second ?: "No registrado"}"
                }

                val totalHours = calculateTotalHoursWithPauses(
                    entry.entryTime,
                    entry.exitTime,
                    entry.pauseHistory
                )

                val rowData = listOf(entry.date, entry.name, entryTime, exitTime, pauses, totalHours)

                rowData.forEachIndexed { cellIndex, text ->
                    row.createCell(cellIndex).setCellValue(text)
                    if (text.length > columnWidths[cellIndex]) {
                        columnWidths[cellIndex] = text.length
                    }
                }
            }

            // Ajustar ancho de columnas basado en contenido
            columnWidths.forEachIndexed { index, maxLength ->
                val width = (maxLength + 2) * 256
                sheet.setColumnWidth(index, width)
            }

            // Nombre del archivo
            val fileName = "reporte_mensual_%04d-%02d.xlsx".format(year, month)

            val contentResolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(
                    MediaStore.MediaColumns.MIME_TYPE,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                )
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri = contentResolver.insert(MediaStore.Files.getContentUri("external"), contentValues)

            uri?.let {
                contentResolver.openOutputStream(it)?.use { stream ->
                    workbook.write(stream)
                    workbook.close()
                }
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Excel guardado en: ${it.path}", Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Error al exportar: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}


fun calculateTotalHoursWithPauses(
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

            // Convertimos el tiempo final a horas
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
