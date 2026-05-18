package com.example.educagamermultiplatform.components

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import com.example.educagamer.work.WorkEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.xssf.usermodel.XSSFWorkbook


fun exportWorkToExcelForDay(
    context: Context,
    year: Int,
    month: Int,
    day: Int,
    workEntries: List<WorkEntry>
) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val workbook = XSSFWorkbook()
            val sheet = workbook.createSheet("Reporte Trabajo")

            // Encabezados
            val headers = listOf("Nombre", "Hora entrada", "Hora salida", "Pausas", "Total")
            val columnWidths = MutableList(headers.size) { headers[it].length }

            val headerRow = sheet.createRow(0)
            headers.forEachIndexed { index, text ->
                val cell = headerRow.createCell(index)
                cell.setCellValue(text)
            }

            // Filtrar las entradas
            val filteredEntries = workEntries.filter {
                it.date == "%04d-%02d-%02d".format(year, month, day)
            }

            filteredEntries.forEachIndexed { index, entry ->
                val row = sheet.createRow(index + 1)

                val entryTime = entry.entryTime
                val exitTime = entry.exitTime
                val pauses = entry.pauseHistory.joinToString(", ") {
                    "${it.first ?: "No registrado"} - ${it.second ?: "No registrado"}"
                }
                val totalHours = calculateTotalHoursWithPauses(
                    entry.entryTime,
                    entry.exitTime,
                    entry.pauseHistory
                )

                val rowData = listOf(entry.name, entryTime, exitTime, pauses, totalHours)

                rowData.forEachIndexed { cellIndex, text ->
                    row.createCell(cellIndex).setCellValue(text)
                    // Actualizar longitud máxima
                    if (text.length > columnWidths[cellIndex]) {
                        columnWidths[cellIndex] = text.length
                    }
                }
            }

            // Ajustar ancho de columnas basado en longitud de texto (aproximado)
            columnWidths.forEachIndexed { index, maxLength ->
                val width = (maxLength + 2) * 256
                sheet.setColumnWidth(index, width)
            }

            // Guardar archivo
            val fileName = "reporte_diario_%04d-%02d-%02d.xlsx".format(year, month, day)
            val contentResolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(
                    MediaStore.MediaColumns.MIME_TYPE,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                )
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri =
                contentResolver.insert(MediaStore.Files.getContentUri("external"), contentValues)

            uri?.let {
                contentResolver.openOutputStream(it)?.use { stream ->
                    workbook.write(stream)
                    workbook.close()
                }
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Excel guardado en: ${it.path}", Toast.LENGTH_LONG)
                        .show()
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Error al exportar Excel: ${e.message}", Toast.LENGTH_LONG)
                    .show()
            }
        }
    }
}