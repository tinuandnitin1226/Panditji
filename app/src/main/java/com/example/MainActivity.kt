package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.JyotishDatabase
import com.example.data.local.ThemePreferenceStore
import com.example.data.model.ThemeMode
import com.example.data.repository.JyotishRepository
import com.example.ui.CareerJyotishApp
import com.example.ui.theme.CareerJyotishTheme
import com.example.ui.viewmodel.CareerJyotishViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = JyotishDatabase.getInstance(applicationContext)
        val themePrefs = ThemePreferenceStore(applicationContext)
        val repository = JyotishRepository(
            birthProfileDao = database.birthProfileDao(),
            savedTimingDao = database.savedTimingDao(),
            themePrefs = themePrefs
        )
        val viewModel = ViewModelProvider(
            this,
            CareerJyotishViewModel.Factory(repository)
        )[CareerJyotishViewModel::class.java]

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (state.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            CareerJyotishTheme(darkTheme = darkTheme) {
                CareerJyotishApp(viewModel = viewModel)
            }
        }
    }
}
