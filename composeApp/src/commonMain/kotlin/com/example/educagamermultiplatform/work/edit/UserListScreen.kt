package com.example.educagamermultiplatform.work.edit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.educagamer.navigation.AppScreen


@Composable
fun UserListScreen(navController: NavController) {
    val userViewModel: UserViewModel = viewModel()
    val userList by userViewModel.userList.collectAsState()

    LaunchedEffect(Unit) {
        userViewModel.loadUsers()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .padding(WindowInsets.safeDrawing.asPaddingValues()),
    ) {
        items(userList) { user ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        navController.navigate("${AppScreen.EditUserScreen.route}/${user.id}")
                    }
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Email: ${user.email}")
                    Text(text = "Usuario: ${user.username}")
                    Text(text = "Rol: ${user.role}")
                    Text(text = "DNI: ${user.dni}")
                }
            }
            Divider()
        }
    }
}
