package com.example.educagamermultiplatform.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {

    private val _registerState = MutableStateFlow(RegisterState())
    val registerState: StateFlow<RegisterState> = _registerState

    private val auth = Firebase.auth
    private val db = Firebase.firestore

    private val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[a-z]+$".toRegex()

    fun onRegisterEmailChange(newEmail: String) {
        _registerState.value = _registerState.value.copy(email = newEmail)
    }

    fun onRegisterPasswordChange(newPassword: String) {
        _registerState.value = _registerState.value.copy(password = newPassword)
    }

    fun onRegisterUsernameChange(newUsername: String) {
        _registerState.value = _registerState.value.copy(username = newUsername)
    }

    fun onRegisterPhoneChange(newPhone: String) {
        _registerState.value = _registerState.value.copy(phone = newPhone)
    }

    fun onRegisterDniChange(newDni: String) {
        _registerState.value = _registerState.value.copy(dni = newDni)
    }

    fun onRegisterRoleChange(newRole: String) {
        _registerState.value = _registerState.value.copy(role = newRole.trim())
    }

    fun registerUser(confirmPassword: String) {
        val state = _registerState.value

        val errorMessage = when {
            state.email.isBlank() || state.password.isBlank() || state.username.isBlank() || state.phone.isBlank() -> "Todos los campos son obligatorios"
            !emailRegex.matches(state.email) -> "Correo electrónico no válido"
            state.password != confirmPassword -> "Las contraseñas no coinciden"
            state.role != "Administrador" && state.role != "Trabajador" -> "Rol no válido"
            else -> null
        }

        errorMessage?.let {
            _registerState.value = _registerState.value.copy(errorMessage = it)
            return
        }

        viewModelScope.launch {
            _registerState.value = _registerState.value.copy(isLoading = true)
            try {
                val result = auth.createUserWithEmailAndPassword(state.email, state.password)
                val user = result.user
                if (user != null) {
                    val userData = hashMapOf(
                        "username" to state.username,
                        "email" to state.email,
                        "phone" to state.phone,
                        "dni" to state.dni,
                        "role" to state.role
                    )
                    db.collection("users").document(user.uid).set(userData)
                    _registerState.value = RegisterState(isRegistered = true)
                }
            } catch (e: Exception) {
                _registerState.value = _registerState.value.copy(
                    errorMessage = e.message ?: "Error en el registro",
                    isLoading = false
                )
            }
        }
    }
}
