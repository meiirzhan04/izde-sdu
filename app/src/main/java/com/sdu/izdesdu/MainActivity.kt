package com.sdu.izdesdu

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sdu.izdesdu.presentation.main.MainViewModel
import org.koin.compose.viewmodel.koinViewModel
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.sdu.izdesdu.presentation.navigation.IzdeNavHost
import com.sdu.izdesdu.presentation.theme.IzdesduTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel = koinViewModel<MainViewModel>()
            val storedSettings by viewModel.settings.collectAsStateWithLifecycle()
            val settings = storedSettings ?: return@setContent
            LaunchedEffect(settings.isDarkTheme) {
                val bars = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { settings.isDarkTheme }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }
            IzdesduTheme(darkTheme = settings.isDarkTheme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    IzdeNavHost(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}