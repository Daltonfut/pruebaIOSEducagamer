package com.example.educagamermultiplatform.work.edit

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import com.google.firebase.functions.functions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL


class UserViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val usersCollection = firestore.collection("users")

    private val _userList = MutableStateFlow<List<User>>(emptyList())
    val userList: StateFlow<List<User>> = _userList

    private val _selectedUser = MutableStateFlow<User?>(null)
    val selectedUser: StateFlow<User?> = _selectedUser

    private val functions = FirebaseFunctions.getInstance()

    fun loadUsers() {
        usersCollection.get()
            .addOnSuccessListener { result ->
                val users = result.documents.mapNotNull { doc ->
                    val data = doc.toObject(User::class.java)
                    data?.copy(id = doc.id)
                }
                _userList.value = users
            }
    }

    fun loadUserById(userId: String) {
        usersCollection.document(userId)
            .get()
            .addOnSuccessListener { doc ->
                val user = doc.toObject(User::class.java)
                _selectedUser.value = user?.copy(id = doc.id)
            }
    }


    fun saveUser(updatedUser: User) {
        viewModelScope.launch {
            try {
                val userMap = mapOf(
                    "username" to updatedUser.username,
                    "dni" to updatedUser.dni,
                    "role" to updatedUser.role
                )
                firestore.collection("users")
                    .document(updatedUser.id)
                    .update(userMap)
                    .await()

                loadUsers()
            } catch (e: Exception) {
                Log.e("UserViewModel", "Error al actualizar usuario: ${e.message}")
            }
        }
    }

    fun deleteUser(userId: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    val url = URL("https://us-central1-educagamer-7625d.cloudfunctions.net/deleteUser?userId=$userId")
                    val connection = url.openConnection() as HttpURLConnection
                    connection.requestMethod = "GET"
                    connection.connectTimeout = 5000
                    connection.readTimeout = 5000

                    val responseCode = connection.responseCode
                    if (responseCode == 200) {
                        val responseText = connection.inputStream.bufferedReader().readText()
                        Pair(true, responseText)
                    } else {
                        val errorText = connection.errorStream?.bufferedReader()?.readText() ?: "Error desconocido"
                        Pair(false, errorText)
                    }
                } catch (e: Exception) {
                    Pair(false, e.message ?: "Excepción desconocida")
                }
            }

            onResult(result.first, result.second)
        }
    }
}