package com.example.educagamermultiplatform.navigation

sealed class AppScreen(val route: String) {
    data object LoginScreen : AppScreen("login_screen")
    data object HomeScreen : AppScreen("home_screen")
    data object RegisterScreen : AppScreen("register_screen")
    data object ForgotPasswordScreen : AppScreen("forgot_password_screen")
    data object AdminWorkScreen : AppScreen("admin_work_screen")
    data object UserWorkScreen : AppScreen("user_work_screen")
    data object WorkScreen : AppScreen("work_screen")
    data object WorkDayScreen : AppScreen("work_day_screen")
    data object MonthViewScreen : AppScreen("month_view_screen")
    data object UserListScreen : AppScreen("user_list")
    data object EditUserScreen : AppScreen("edit_user")
    data object DeleteUserScreen : AppScreen("delete_user")
}
