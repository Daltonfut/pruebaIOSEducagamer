package com.example.educagamermultiplatform.components.AlertDialog

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ConfirmDialog(
    dialog: AppDialog,
    onDismiss: () -> Unit
) {
    when (dialog) {
        is AppDialog.Confirm -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = {
                    Text(
                        dialog.title,
                        color = Color(0xFF1E1E1E),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                },
                text = {
                    Text(
                        dialog.message,
                        color = Color(0xFF444444),
                        fontSize = 16.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDismiss()
                            dialog.onConfirm()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            dialog.confirmText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                dismissButton = {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            dialog.dismissText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = Color.White
            )
        }
        AppDialog.None -> {}
    }
}
