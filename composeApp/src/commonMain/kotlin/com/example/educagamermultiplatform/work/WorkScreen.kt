package com.example.educagamermultiplatform.work

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.educagamer.navigation.AppScreen
import kotlinx.coroutines.delay


@Composable
fun WorkScreen(navController: NavController) {
    val viewModel: WorkViewModel = viewModel()
    var showLoading by remember { mutableStateOf(true) }
    var isAdmin by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(1000)

        // Verifica si el usuario es administrador
        isAdmin = viewModel.isAdminUser()
        Log.d("WorkScreen", "isAdmin: $isAdmin")

        // Carga completada, actualizamos el estado de loading
        showLoading = false

        // Si el usuario es admin, navegamos a la pantalla de administrador directamente
        if (isAdmin) {
            Log.d("WorkScreen", "Usuario es admin. Navegando a AdminWorkScreen.")
            navController.navigate(AppScreen.AdminWorkScreen.route) {
                popUpTo(AppScreen.WorkScreen.route) { inclusive = true }
            }
        } else {
            // Si el usuario no es admin, verificamos si ha fichado la entrada

            Log.d("WorkScreen", "Usuario ya ha fichado entrada. Navegando a UserWorkScreen.")
            navController.navigate(AppScreen.UserWorkScreen.route) {
                popUpTo(AppScreen.WorkScreen.route) { inclusive = true }


            }
        }
    }


    if (showLoading) {
        LoadingScreen()
    } else {

    }
}


@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}