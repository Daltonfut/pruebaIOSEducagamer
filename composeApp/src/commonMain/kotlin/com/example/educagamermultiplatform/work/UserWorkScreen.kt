package com.example.educagamermultiplatform.work

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.widget.CalendarView
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.educagamer.components.AlertDialog.AppDialog
import com.example.educagamer.components.AlertDialog.ConfirmDialog
import com.example.educagamer.navigation.AppScreen
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale



@Composable
fun UserWorkScreen(navController: NavController) {
    val viewModel: WorkViewModel = viewModel()
    val workState by viewModel.workState.collectAsState()

    val calendarState = remember { mutableStateOf(Calendar.getInstance()) }
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var horaActual by remember { mutableStateOf(getHoraActual()) }
    var actionType by remember { mutableStateOf("") }

    var dialogState by remember { mutableStateOf<AppDialog>(AppDialog.None) }

    ConfirmDialog(dialog = dialogState) {
        dialogState = AppDialog.None
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(context, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        val handler = Handler(Looper.getMainLooper())
        handler.postDelayed(object : Runnable {
            override fun run() {
                horaActual = getHoraActual()
                handler.postDelayed(this, 1000)
            }
        }, 1000)
    }

    val confirmarFichaje: () -> Unit = {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            obtenerUbicacion(context, fusedLocationClient) { lat, lon ->
                viewModel.updatePauseState(actionType)
                viewModel.recordWork(actionType, lat, lon)
            }
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .padding(WindowInsets.safeDrawing.asPaddingValues()),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Bienvenido, \n ${workState.userName}",
            fontSize = 20.sp,
            color = Color(0xFF000000),
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        AndroidView(
            factory = { context ->
                CalendarView(context).apply {
                    setOnDateChangeListener { _, year, month, dayOfMonth ->
                        val selectedDate = "$year-${month + 1}-$dayOfMonth"
                        calendarState.value.time =
                            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate)!!
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
            Text(
                text = "Día Actual: ${
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendarState.value.time)
                }",
                color = Color(0xFF000505),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = "Hora Actual: $horaActual",
                color = Color(0xFF000505),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = "Horas Trabajadas: \n ${workState.totalFormattedTime}",
                color = Color(0xFF000505),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(30.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        actionType = "entry"
                        dialogState = AppDialog.Confirm(
                            title = "Confirmación",
                            message = "¿Está seguro que quiere Fichar Entrada?",
                            onConfirm = confirmarFichaje
                        )
                    },
                    enabled = !workState.hasCheckedIn,
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF000000),
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray,
                        disabledContentColor = Color.White
                    )
                ) {
                    Text("Fichar Entrada")
                }

                Button(
                    onClick = {
                        actionType = "exit"
                        dialogState = AppDialog.Confirm(
                            title = "Confirmación",
                            message = "¿Está seguro que quiere Fichar Salida?",
                            onConfirm = confirmarFichaje
                        )
                    },
                    enabled = workState.hasCheckedIn && !workState.hasCheckedOut,
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF000000),
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray,
                        disabledContentColor = Color.White
                    )
                ) {
                    Text("Fichar Salida")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    actionType = if (!workState.hasPaused) "pauseStart" else "pauseEnd"
                    dialogState = AppDialog.Confirm(
                        title = "Confirmación",
                        message = if (!workState.hasPaused) "¿Iniciar Pausa?" else "¿Finalizar Pausa?",
                        onConfirm = confirmarFichaje
                    )
                },
                enabled = workState.hasCheckedIn && !workState.hasCheckedOut,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF000000),
                    contentColor = Color.White,
                    disabledContainerColor = Color.Gray,
                    disabledContentColor = Color.White
                )
            ) {
                Text(if (!workState.hasPaused) "Iniciar Pausa" else "Finalizar Pausa")
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        Button(
            onClick = {
                dialogState = AppDialog.Confirm(
                    title = "Confirmación",
                    message = "¿Está seguro que quiere Salir?",
                    onConfirm = {
                        viewModel.logout()
                        navController.navigate(AppScreen.LoginScreen.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )

            },
            modifier = Modifier.align(Alignment.CenterHorizontally),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF000000),
                contentColor = Color.White
            )
        ) {
            Text("Cerrar Sesión")
        }
    }
}



fun obtenerUbicacion(
    context: Context,
    fusedLocationClient: FusedLocationProviderClient,
    onSuccess: (Double, Double) -> Unit
) {
    if (ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    ) {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                onSuccess(location.latitude, location.longitude)
            } else {
                Toast.makeText(context, "No se pudo obtener la ubicación", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }
}

fun getHoraActual(): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}

