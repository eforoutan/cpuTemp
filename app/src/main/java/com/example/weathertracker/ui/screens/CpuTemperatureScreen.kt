package com.example.weathertracker.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weathertracker.ui.viewmodel.CpuTemperatureViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CpuTemperatureScreen(
    viewModel: CpuTemperatureViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val temperature = state.temperature
    
    // Animated temperature value
    val animatedTemp by animateFloatAsState(
        targetValue = temperature ?: 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "temperature_animation"
    )
    
    // Color based on temperature
    val temperatureColor = remember(animatedTemp) {
        when {
            animatedTemp < 30f -> Color(0xFF4FC3F7) // Cool blue
            animatedTemp < 40f -> Color(0xFF66BB6A) // Green
            animatedTemp < 50f -> Color(0xFFFFEB3B) // Yellow
            animatedTemp < 60f -> Color(0xFFFF9800) // Orange
            animatedTemp < 70f -> Color(0xFFFF5722) // Deep orange
            else -> Color(0xFFE53935) // Red
        }
    }
    
    // Gradient colors
    val gradientColors = remember(animatedTemp) {
        when {
            animatedTemp < 30f -> listOf(
                Color(0xFF4FC3F7),
                Color(0xFF29B6F6),
                Color(0xFF03A9F4)
            )
            animatedTemp < 40f -> listOf(
                Color(0xFF66BB6A),
                Color(0xFF4CAF50),
                Color(0xFF43A047)
            )
            animatedTemp < 50f -> listOf(
                Color(0xFFFFEB3B),
                Color(0xFFFFD54F),
                Color(0xFFFFC107)
            )
            animatedTemp < 60f -> listOf(
                Color(0xFFFF9800),
                Color(0xFFFF8F00),
                Color(0xFFFF6F00)
            )
            animatedTemp < 70f -> listOf(
                Color(0xFFFF5722),
                Color(0xFFE64A19),
                Color(0xFFD84315)
            )
            else -> listOf(
                Color(0xFFE53935),
                Color(0xFFD32F2F),
                Color(0xFFC62828)
            )
        }
    }
    
    // Pulsing animation for high temperatures
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (animatedTemp > 60f) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1A2E),
                        Color(0xFF16213E),
                        Color(0xFF0F3460)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CPU Temperature",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { viewModel.refresh() },
                    modifier = Modifier.background(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = CircleShape
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Main temperature display
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .scale(pulseScale),
                contentAlignment = Alignment.Center
            ) {
                // Outer glow ring
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    temperatureColor.copy(alpha = 0.3f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )
                
                // Main circle with gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                colors = gradientColors
                            )
                        )
                        .padding(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFF1A1A2E))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(
                                    color = temperatureColor,
                                    modifier = Modifier.size(48.dp)
                                )
                            } else if (temperature != null) {
                                Text(
                                    text = "${animatedTemp.toInt()}",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 72.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = temperatureColor
                                )
                                Text(
                                    text = "°C",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            } else {
                                Text(
                                    text = "N/A",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Temperature status card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.1f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = getTemperatureStatus(animatedTemp),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = getTemperatureDescription(animatedTemp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Temperature range indicator
            if (temperature != null) {
                TemperatureRangeIndicator(
                    currentTemp = animatedTemp,
                    color = temperatureColor,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            // Error message
            state.error?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE53935).copy(alpha = 0.2f)
                    )
                ) {
                    Text(
                        text = error,
                        modifier = Modifier.padding(16.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun TemperatureRangeIndicator(
    currentTemp: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val minTemp = 0f
    val maxTemp = 100f
    val progress = ((currentTemp - minTemp) / (maxTemp - minTemp)).coerceIn(0f, 1f)
    
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "0°C",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f)
            )
            Text(
                text = "100°C",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF4FC3F7),
                                Color(0xFF66BB6A),
                                Color(0xFFFFEB3B),
                                Color(0xFFFF9800),
                                Color(0xFFFF5722),
                                Color(0xFFE53935)
                            )
                        )
                    )
            )
        }
    }
}

fun getTemperatureStatus(temp: Float): String {
    return when {
        temp < 30f -> "Cool"
        temp < 40f -> "Normal"
        temp < 50f -> "Warm"
        temp < 60f -> "Hot"
        temp < 70f -> "Very Hot"
        else -> "Critical"
    }
}

fun getTemperatureDescription(temp: Float): String {
    return when {
        temp < 30f -> "CPU is running cool"
        temp < 40f -> "CPU temperature is normal"
        temp < 50f -> "CPU is getting warm"
        temp < 60f -> "CPU is running hot"
        temp < 70f -> "CPU temperature is very high"
        else -> "Warning: CPU temperature is critical!"
    }
}
