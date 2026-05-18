package com.example.educagamermultiplatform

import androidx.compose.runtime.Composable
import com.example.educagamermultiplatform.navigation.AppNavigation
import com.example.educagamermultiplatform.ui.theme.EducaGamerTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    EducaGamerTheme {
        AppNavigation()
    }
}
