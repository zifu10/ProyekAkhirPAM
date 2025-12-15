package com.example.pariwisataproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.pariwisataproject.core.navigation.AppNavigation
import com.example.pariwisataproject.ui.theme.PariwisataprojectTheme
import com.example.pariwisataproject.viewmodel.AuthViewModel
import com.example.pariwisataproject.viewmodel.SettingViewModel

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val settingViewModel: SettingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        settingViewModel.init(applicationContext)

        setContent {

            val isDark by settingViewModel.isDarkMode.collectAsState()

            val isLoading by authViewModel.isLoading.collectAsState()

            PariwisataprojectTheme(darkTheme = isDark) {

                Surface(color = MaterialTheme.colorScheme.background) {

                    if (isLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        AppNavigation(authViewModel = authViewModel)
                    }
                }
            }
        }
    }
}
