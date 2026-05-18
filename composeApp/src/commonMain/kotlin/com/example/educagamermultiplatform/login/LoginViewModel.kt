package com.example.educagamermultiplatform.login

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val _loginState = mutableStateOf(LoginState())
    val loginState: State<LoginState> = _loginState

    private val auth = Firebase.auth
    private val db = Firebase.firestore

    private val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[a-z]+$".toRegex()

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        auth.currentUser?.let { user ->
            _loginState.value = _loginState.value.copy(
                isLoggedIn = true,
                email = user.email ?: ""
            )
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = _loginState.value.copy(errorMessage = "Todos los campos son obligatorios")
            return
        }

        if (!emailRegex.matches(email)) {
            _loginState.value = _loginState.value.copy(errorMessage = "Correo electrónico no válido")
            return
        }

        _loginState.value = _loginState.value.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email, password)
                val user = result.user
                
                if (user != null) {

                    _loginState.value = _loginState.value.copy(
                        isLoggedIn = true,
                        email = user.email ?: "",
                        isLoading = false
                    )

                }
            } catch (e: Exception) {
                _loginState.value = _loginState.value.copy(
                    errorMessage = e.message ?: "Error al iniciar sesión",
                    isLoading = false
                )
            }
        }
    }
}
