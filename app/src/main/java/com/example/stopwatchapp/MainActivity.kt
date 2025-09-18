package com.example.stopwatchapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StopwatchApp()
                }
            }
        }
    }
}

@Composable
fun StopwatchApp() {
    var timeMillis by remember { mutableStateOf(0L) }
    var isRunning by remember { mutableStateOf(false) }
    var laps by remember { mutableStateOf(listOf<String>()) }

    // 🔹 Stopwatch updater
    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(10L) // update every 10 ms
            timeMillis += 10
        }
    }

    // Convert to MM:SS:MS
    val minutes = (timeMillis / 60000).toInt()
    val seconds = ((timeMillis / 1000) % 60).toInt()
    val millis = ((timeMillis % 1000) / 10).toInt()
    val formattedTime = String.format("%02d:%02d:%02d", minutes, seconds, millis)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101820))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Timer Display
        Text(
            text = formattedTime,
            fontSize = 60.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFE91E63),
            modifier = Modifier.padding(top = 40.dp)
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Buttons Row
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            StyledButton("Start", Color(0xFF4CAF50), !isRunning) { isRunning = true }
            StyledButton("Pause", Color(0xFFFF9800), isRunning) { isRunning = false }
            StyledButton("Reset", Color(0xFFF44336), true) {
                isRunning = false
                timeMillis = 0L
                laps = emptyList()
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Lap Button
        StyledButton("Lap", Color(0xFF2196F3), isRunning) {
            laps = listOf(formattedTime) + laps // latest lap on top
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Laps Section
        Text(
            text = "Lap Times",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsIndexed(laps) { index, lap ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2A38)),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Lap ${index + 1}", color = Color(0xFFBBDEFB), fontSize = 18.sp)
                        Text(lap, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun StyledButton(text: String, color: Color, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .height(50.dp)
            .width(100.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
    ) {
        Text(text, fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
    }
}
