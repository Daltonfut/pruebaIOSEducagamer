package com.example.educagamermultiplatform.work

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.educagamer.components.exportWorkToExcelForDay
import com.example.educagamer.components.exportWorkToPDFForDay


@Composable
fun WorkDayScreen(navController: NavController, date: String, context: Context) {
    val viewModel: WorkViewModel = viewModel()
    val workEntries by viewModel.selectedDayWork.collectAsState()

    LaunchedEffect(date) {
        viewModel.loadWorkByDate(date)
    } 

    val year = date.substring(0, 4).toInt()
    val month = date.substring(5, 7).toInt()
    val day = date.substring(8, 10).toInt()

    var showExportDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(WindowInsets.safeDrawing.asPaddingValues())
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .align(alignment = Alignment.Center)
        ) {
            Text(
                text = "Fichajes del día: $date",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(workEntries) { entry ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Nombre: ${entry.name}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = "Entrada: ${entry.entryTime}", fontSize = 14.sp)
                            Text(text = "Salida: ${entry.exitTime}", fontSize = 14.sp)

                            // Mostrar todas las pausas si existen
                            if (entry.pauseHistory.isNotEmpty()) {
                                Text("Pausas:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                entry.pauseHistory.forEachIndexed { index, (start, end) ->
                                    val pauseText = if (start != null && end != null) {
                                        "Pausa ${index + 1}: $start - $end"
                                    } else {
                                        "Pausa ${index + 1}: Incompleta"
                                    }
                                    Text(text = pauseText, fontSize = 14.sp)
                                }
                            } else {
                                Text(text = "Pausas: No registradas", fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Botón Exportar
            Button(
                onClick = { showExportDialog = true },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(250.dp)
                    .height(45.dp)
                    .padding(vertical = 5.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                Text("Exportar")
            }

            // Botón Volver
            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(250.dp)
                    .height(45.dp)
                    .padding(vertical = 5.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                Text("Volver")
            }
        }
    }

    // Diálogo de exportación
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Exportar como") },
            text = { Text("Selecciona el formato de exportación") },
            confirmButton = {
                Column {
                    Button(
                        onClick = {
                            exportWorkToPDFForDay(context, year, month, day, workEntries)
                            showExportDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC3545),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Exportar como PDF")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            exportWorkToExcelForDay(context, year, month, day, workEntries)
                            showExportDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Exportar como Excel")
                    }
                }
            }
        )
    }
}