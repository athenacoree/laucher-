package com.cuban.sirilauncher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MapWidget(modifier: Modifier = Modifier) {
    var zoomLevel by remember { mutableStateOf(14) }
    var centerLat by remember { mutableStateOf(23.1136) }
    var centerLon by remember { mutableStateOf(-82.3666) }

    GlassBox(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Stylized vector background representing map grids (lines/coasts of La Habana)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFE0F2FE)) // nice light blue sea
            ) {
                // Draw land coast
                drawCircle(
                    color = Color(0xFFFEF08A), // sandy yellow
                    radius = 350f * (zoomLevel / 14f),
                    center = Offset(size.width * 0.4f, size.height * 0.6f)
                )

                // Draw map grid lines
                val step = 40 * (zoomLevel / 14f)
                var x = 0f
                while (x < size.width) {
                    drawLine(Color.White.copy(alpha = 0.5f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 2f)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(Color.White.copy(alpha = 0.5f), Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
                    y += step
                }

                // Draw Malecón/highway line
                drawLine(
                    color = Color(0xFFF87171),
                    start = Offset(0f, size.height * 0.5f),
                    end = Offset(size.width, size.height * 0.3f),
                    strokeWidth = 6f
                )
            }

            // Current coordinates overlay
            Column(
                modifier = Modifier
                    .padding(8.dp)
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.8f))
                    .padding(6.dp)
            ) {
                Text("Habana, Cuba", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                Text(
                    String.format("%.4f° N, %.4f° W", centerLat, centerLon),
                    fontSize = 9.sp,
                    color = Color.Gray
                )
            }

            // Interactive Zoom Buttons (+ / -)
            Column(
                modifier = Modifier
                    .padding(8.dp)
                    .align(Alignment.BottomEnd),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable {
                            zoomLevel = (zoomLevel + 1).coerceAtMost(20)
                            centerLat += 0.0012
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, "Zoom In", tint = Color.DarkGray, modifier = Modifier.size(16.dp))
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable {
                            zoomLevel = (zoomLevel - 1).coerceAtLeast(1)
                            centerLat -= 0.0012
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Remove, "Zoom Out", tint = Color.DarkGray, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
