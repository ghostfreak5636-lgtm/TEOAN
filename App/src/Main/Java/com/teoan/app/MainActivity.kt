package com.teoan.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.teoan.app.service.PossessionService
import com.teoan.app.ui.theme.TEOANTheme
import com.teoan.app.ui.EdgeViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Request overlay permission if not granted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }

        setContent {
            TEOANTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0A0A0A)
                ) {
                    TEOANScreen()
                }
            }
        }
    }
}

@Composable
fun TEOANScreen(viewModel: EdgeViewModel = viewModel()) {
    val edgeState by viewModel.edgeState.collectAsState()
    val intensity by viewModel.intensity.collectAsState()
    val feed by viewModel.feed.collectAsState()
    val isPossessing by viewModel.isPossessing.collectAsState()

    // Simple timer tick
    LaunchedEffect(edgeState.isEdging) {
        while (edgeState.isEdging) {
            delay(1000)
            viewModel.tick()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A))
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "TEOAN",
            color = Color(0xFFFF0066),
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 6.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Text(
            text = "The End Of All Nightmare",
            color = Color(0xFF666666),
            fontSize = 12.sp,
            letterSpacing = 2.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            textAlign = TextAlign.Center
        )

        // Edge Panel
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF141414)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (edgeState.isEdging) "CURRENTLY EDGING" else "EDGE TIMER",
                    color = Color(0xFF888888),
                    fontSize = 12.sp
                )
                Text(
                    text = formatTime(edgeState.totalSeconds),
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Light
                )
                Text(
                    text = "Longest: ${formatTime(edgeState.longestEdge)}  •  Ruins: ${edgeState.ruins}  •  Intensity: $intensity",
                    color = Color(0xFF555555),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (!edgeState.isEdging) {
                        Button(
                            onClick = { viewModel.startEdge() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF0066)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("START EDGE", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.stopEdge(ruin = false) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222222)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("HOLD / STOP")
                        }
                        Button(
                            onClick = { viewModel.stopEdge(ruin = true) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF440011)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("RUIN IT")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Make It Worse
        Button(
            onClick = { viewModel.makeItWorse() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A000A)),
            border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                "MAKE IT WORSE",
                color = Color(0xFFFF0066),
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Feed
        Text(
            text = "ADAPTIVE FEED  •  intensity $intensity",
            color = Color(0xFF444444),
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(feed) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111111)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = item,
                        color = Color(0xFFCCCCCC),
                        fontSize = 15.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        // Footer controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TextButton(
                onClick = { viewModel.togglePossession() },
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF666666))
            ) {
                Text(if (isPossessing) "POSSESSION: ON" else "POSSESSION: OFF")
            }
            TextButton(
                onClick = { viewModel.testFlash() },
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF666666))
            ) {
                Text("TEST FLASH")
            }
        }
    }
}

fun formatTime(secs: Int): String {
    val h = secs / 3600
    val m = (secs % 3600) / 60
    val s = secs % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s)
    else String.format("%02d:%02d", m, s)
}
