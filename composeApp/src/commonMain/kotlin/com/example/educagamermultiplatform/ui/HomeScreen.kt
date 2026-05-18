package com.example.educagamermultiplatform.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.educagamermultiplatform.navigation.AppScreen
import educagamermultiplatform.composeapp.generated.resources.Res
import educagamermultiplatform.composeapp.generated.resources.educagamer
import educagamermultiplatform.composeapp.generated.resources.etech1
import educagamermultiplatform.composeapp.generated.resources.educagameronline
import educagamermultiplatform.composeapp.generated.resources.logoetechonline
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(top = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Button(
            onClick = {
                navController.navigate(AppScreen.LoginScreen.route) {
                    popUpTo(0) { inclusive = true }
                }
            },
            modifier = Modifier
                .align(Alignment.End)
                .padding(end = 16.dp)
                .width(180.dp)
                .height(45.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF000000),
                contentColor = Color.White
            )
        ) {
            Text(text = "Iniciar Sesión",
                fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ImageCard(Res.drawable.educagamer, "https://educagamer.com/")
                ImageCard(Res.drawable.etech1, "http://etechformacion.com")
                ImageCard(Res.drawable.educagameronline, "https://aulavirtual.educagamer.com")
                ImageCard(Res.drawable.logoetechonline, "https://campusvirtual.etechformacion.com")
            }
        }


        Button(
            onClick = {
                // En KMP no hay exitProcess multiplataforma directo fácil sin expect/actual
            },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(180.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF000000),
                contentColor = Color.White
            )
        ) {
            Text(text = "Salir",
                fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(7.dp))
    }
}

@Composable
fun ImageCard(imageRes: DrawableResource, url: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable {
                // Implementar apertura de URL si es necesario
            },
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = "Logo",
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 140.dp, max = 140.dp),
            contentScale = ContentScale.Fit
        )
    }
}
