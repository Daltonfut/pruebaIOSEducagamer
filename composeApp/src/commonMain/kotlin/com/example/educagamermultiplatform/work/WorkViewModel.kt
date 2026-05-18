package com.example.educagamermultiplatform.work

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.firestore
import dev.gitlive.firebase.firestore.FieldValue
import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import kotlin.time.Clock

class WorkViewModel : ViewModel() {
    private val auth = Firebase.auth
    private val firestore = Firebase.firestore

    private val _workState = MutableStateFlow(WorkState())
    val workState: StateFlow<WorkState> = _workState

    private val _selectedDayWork = MutableStateFlow<List<WorkEntry>>(emptyList())
    val selectedDayWork: StateFlow<List<WorkEntry>> = _selectedDayWork

    private val _monthlyWorkEntries = MutableStateFlow<List<WorkEntry>>(emptyList())
    val monthlyWorkEntries: StateFlow<List<WorkEntry>> = _monthlyWorkEntries

    private val _selectedMonth = MutableStateFlow(getCurrentYearMonth())
    val selectedMonth: StateFlow<Pair<Int, Int>> = _selectedMonth

    init {
        loadUserData()
        checkWorkStatus()
    }

    private fun loadUserData() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val document = firestore.collection("users").document(uid).get()
                val username = document.get<String>("username") ?: "Usuario"
                val role = document.get<String>("role") ?: "user"
                _workState.value = _workState.value.copy(userName = username, role = role)
            } catch (e: Exception) {
                _workState.value = _workState.value.copy(userName = "Usuario", role = "user")
            }
        }
    }

    private fun checkWorkStatus() {
        val uid = auth.currentUser?.uid ?: return
        val today = Clock.System.now().toLocalDateTime(com.google.type.TimeZone.currentSystemDefault()).date.toString()

        viewModelScope.launch {
            try {
                val doc = firestore.collection("users").document(uid)
                    .collection("work").document(today).get()

                val hasCheckedIn = doc.get<Timestamp?>("entryTime") != null
                val hasCheckedOut = doc.get<Timestamp?>("exitTime") != null

                _workState.value = _workState.value.copy(
                    hasCheckedIn = hasCheckedIn,
                    hasCheckedOut = hasCheckedOut
                )
            } catch (e: Exception) { }
        }
    }

    fun getCurrentYearMonth(): Pair<Int, Int> {
        val now = Clock.System.now().toLocalDateTime(com.google.type.TimeZone.currentSystemDefault())
        return Pair(now.year, now.monthNumber)
    }

    fun logout() {
        viewModelScope.launch {
            auth.signOut()
        }
    }
}