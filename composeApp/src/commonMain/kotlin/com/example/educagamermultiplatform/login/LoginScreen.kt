package com.example.educagamermultiplatform.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.educagamermultiplatform.components.TransparentTextField
import com.example.educagamermultiplatform.navigation.AppScreen
import educagamermultiplatform.composeapp.generated.resources.Res
import educagamermultiplatform.composeapp.generated.resources.framibase
import org.jetbrains.compose.resources.painterResource

@Composable
fun LoginScreen(viewModel: LoginViewModel, loginState: LoginState, navController: NavController) {
    val emailValue = rememberSaveable { mutableStateOf("") }
    val passwordValue = rememberSaveable { mutableStateOf("") }
    var passwordVisibility by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(loginState.isLoggedIn) {
        if (loginState.isLoggedIn) {
            navController.navigate(AppScreen.WorkScreen.route) {
                popUpTo(AppScreen.LoginScreen.route) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(WindowInsets.safeDrawing.asPaddingValues()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.framibase),
                contentDescription = "Login Image"
            )

            Spacer(modifier = Modifier.height(16.dp))

            TransparentTextField(
                textFieldValue = emailValue,
                textLabel = "Email",
                keyboardType = KeyboardType.Email,
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                imeAction = ImeAction.Next
            )

            TransparentTextField(
                textFieldValue = passwordValue,
                textLabel = "Password",
                keyboardType = KeyboardType.Password,
                keyboardActions = KeyboardActions(),
                imeAction = ImeAction.Done,
                trailingIcon = {
                    IconButton(onClick = { passwordVisibility = !passwordVisibility }) {
                        Icon(
                            imageVector = if (passwordVisibility) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle Password Icon"
                        )
                    }
                },
                visualTransformation = if (passwordVisibility) VisualTransformation.None else PasswordVisualTransformation()
            )

            Spacer(modifier = Modifier.height(20.dp))

            TextButton(onClick = { navController.navigate(AppScreen.ForgotPasswordScreen.route) }) {
                Text("¿Olvidaste tu contraseña?", color = Color.Black)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { viewModel.login(emailValue.value, passwordValue.value) },
                enabled = !loginState.isLoading,
                modifier = Modifier.width(180.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                if (loginState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                } else {
                    Text("Entrar")
                }
            }

            loginState.errorMessage?.let { error ->
                Snackbar(modifier = Modifier.padding(top = 16.dp)) {
                    Text(text = error, color = Color.White)
                }
            }
        }
    }
}