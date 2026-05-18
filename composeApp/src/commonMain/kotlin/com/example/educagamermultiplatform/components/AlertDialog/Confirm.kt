package com.example.educagamermultiplatform.components.AlertDialog

sealed class AppDialog {
    data class Confirm(
        val title: String,
        val message: String,
        val confirmText: String = "Sí",
        val dismissText: String = "Cancelar",
        val onConfirm: () -> Unit
    ) : AppDialog()

    data object None : AppDialog()
}
