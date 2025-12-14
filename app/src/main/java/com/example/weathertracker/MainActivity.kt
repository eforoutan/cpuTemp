package com.example.weathertracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weathertracker.ui.screens.CpuTemperatureScreen
import com.example.weathertracker.ui.theme.WeatherTrackerTheme
import com.example.weathertracker.ui.viewmodel.CpuTemperatureViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            WeatherTrackerTheme {
                CpuTemperatureApp()
            }
        }
    }
}

@Composable
fun CpuTemperatureApp() {
    val viewModel: CpuTemperatureViewModel = viewModel()
    
    CpuTemperatureScreen(
        viewModel = viewModel,
        modifier = Modifier.fillMaxSize()
    )
}