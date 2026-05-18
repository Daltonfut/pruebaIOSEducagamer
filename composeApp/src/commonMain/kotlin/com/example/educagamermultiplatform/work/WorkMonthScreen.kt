package com.example.educagamermultiplatform.work

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@Composable
fun WorkMonthScreen(navController: NavController) {
    val viewModel: WorkViewModel = viewModel { WorkViewModel() }
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val workEntries by viewModel.monthlyWorkEntries.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Mes: ${selectedMonth.second} / ${selectedMonth.first}")

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(workEntries) { entry ->
                Text("Usuario: ${entry.name} - Fecha: ${entry.date}")
            }
        }

        Button(onClick = { navController.popBackStack() }) {
            Text("Volver")
        }
    }
}