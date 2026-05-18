package com.example.educagamermultiplatform.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.educagamermultiplatform.ui.HomeScreen
import com.example.educagamermultiplatform.login.LoginScreen
import com.example.educagamermultiplatform.login.LoginViewModel
import com.example.educagamermultiplatform.registration.RegisterScreen
import com.example.educagamermultiplatform.registration.RegisterViewModel
import com.example.educagamermultiplatform.ui.ForgotPasswordScreen
import com.example.educagamermultiplatform.work.AdminWorkScreen
import com.example.educagamermultiplatform.work.WorkMonthScreen
import com.example.educagamermultiplatform.work.UserWorkScreen
import com.example.educagamermultiplatform.work.WorkDayScreen
import com.example.educagamermultiplatform.work.WorkScreen
import com.example.educagamermultiplatform.work.edit.DeleteUserScreen
import com.example.educagamermultiplatform.work.edit.EditUserScreen
import com.example.educagamermultiplatform.work.edit.UserListScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = AppScreen.LoginScreen.route) {

        composable(AppScreen.LoginScreen.route) {
            val loginViewModel: LoginViewModel = viewModel { LoginViewModel() }
            LoginScreen(
                viewModel = loginViewModel,
                loginState = loginViewModel.loginState.value,
                navController = navController
            )
        }

        composable(AppScreen.HomeScreen.route) {
            HomeScreen(navController)
        }
        
        composable(AppScreen.RegisterScreen.route) {
            val registerViewModel: RegisterViewModel = viewModel { RegisterViewModel() }
            RegisterScreen(
                navController = navController,
                viewModel = registerViewModel
            )
        }
        
        composable(AppScreen.ForgotPasswordScreen.route) {
            ForgotPasswordScreen(navController)
        }
        
        composable(AppScreen.AdminWorkScreen.route) {
            AdminWorkScreen(navController)
        }
        
        composable(AppScreen.UserWorkScreen.route) {
            UserWorkScreen(navController)
        }
        
        composable(AppScreen.WorkScreen.route) {
            WorkScreen(navController)
        }
        
        composable(
            route = "${AppScreen.WorkDayScreen.route}/{date}",
            arguments = listOf(navArgument("date") { type = NavType.StringType })
        ) { backStackEntry ->
            val date = backStackEntry.arguments?.getString("date") ?: ""
            WorkDayScreen(
                date = date,
                navController = navController
            )
        }
        
        composable(AppScreen.MonthViewScreen.route) {
            WorkMonthScreen(navController)
        }

        composable("${AppScreen.EditUserScreen.route}/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            EditUserScreen(navController, userId)
        }

        composable(AppScreen.UserListScreen.route) {
            UserListScreen(navController)
        }

        composable(AppScreen.DeleteUserScreen.route) {
            DeleteUserScreen(navController)
        }
    }
}
