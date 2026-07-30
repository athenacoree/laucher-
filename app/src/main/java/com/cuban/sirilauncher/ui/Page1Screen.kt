package com.cuban.sirilauncher.ui

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuban.sirilauncher.services.LauncherNotification
import com.cuban.sirilauncher.services.LauncherNotificationListener
import com.cuban.sirilauncher.ui.components.GlassBox
import kotlinx.coroutines.flow.MutableStateFlow
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun Page1Screen(
    modifier: Modifier = Modifier,
    onOpenDrawer: () -> Unit,
    onOpenLyricsPanel: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Favorites Box (~38% of screen height)
        Box(modifier = Modifier.weight(0.38f)) {
            FavoritesBox(onOpenDrawer = onOpenDrawer)
        }

        // 2. Lyric Notifications Box (~26% of screen height)
        Box(modifier = Modifier.weight(0.26f)) {
            LyricNotificationsBox(onOpenLyricsPanel = onOpenLyricsPanel)
        }

        // 3. Quick Access Box (~36% of screen height)
        Box(modifier = Modifier.weight(0.36f)) {
            QuickAccessBox()
        }
    }
}

@Composable
fun FavoritesBox(onOpenDrawer: () -> Unit) {
    // Default favorites (WhatsApp, YouTube, Camera, Chrome/Browser)
    val favorites = listOf(
        FavoriteApp("com.whatsapp", "WhatsApp", Icons.Default.Chat),
        FavoriteApp("com.google.android.youtube", "YouTube", Icons.Default.PlayArrow),
        FavoriteApp("com.android.camera", "Cámara", Icons.Default.CameraAlt),
        FavoriteApp("com.android.chrome", "Navegador", Icons.Default.Language)
    )

    GlassBox(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Grid 2x2 layout
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AppSquare(favorites[0])
                    AppSquare(favorites[1])
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AppSquare(favorites[2])
                    AppSquare(favorites[3])
                }
            }

            // Tapping central empty space opens App Drawer with expansion blur
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f))
                    .clickable { onOpenDrawer() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Apps,
                    contentDescription = "Abrir cajón",
                    tint = Color.DarkGray,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

data class FavoriteApp(val packageName: String, val name: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun AppSquare(app: FavoriteApp) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.35f))
            .clickable {
                try {
                    val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
                    if (launchIntent != null) {
                        context.startActivity(launchIntent)
                    } else {
                        // Fallback open app selection helper or web search
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, app.name)
                        }
                        context.startActivity(Intent.createChooser(intent, "Abrir con..."))
                    }
                } catch (e: Exception) {
                    // Handled
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = app.icon,
                contentDescription = app.name,
                tint = Color(0xFF1E3A8A), // elegant blue
                modifier = Modifier.size(52.dp) // occupies ~70-80% of card as requested
            )
        }
    }
}

@Composable
fun LyricNotificationsBox(onOpenLyricsPanel: () -> Unit) {
    val rawNotifications by LauncherNotificationListener.notifications.collectAsState(initial = emptyList())

    // Sample notifications for demonstration when no listener permission is active yet
    val sampleNotifications = listOf(
        LauncherNotification("1", "com.whatsapp", "Yusef (Cuba)", "Oye asere, nos vemos hoy en el malecón para hablar.", "WhatsApp", System.currentTimeMillis()),
        LauncherNotification("2", "com.whatsapp", "Mamá", "Mijo, ¿comiste ya? Avísame cuando llegues a la casa.", "WhatsApp", System.currentTimeMillis() - 60000),
        LauncherNotification("3", "com.facebook.orca", "Carlos (La Habana)", "¡Mira el nuevo modelo que tiene el centro de control!", "Messenger", System.currentTimeMillis() - 120000)
    )

    val notifications = if (rawNotifications.isEmpty()) sampleNotifications else rawNotifications

    GlassBox(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onOpenLyricsPanel() }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notificaciones reales",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = "Estilo canción",
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))

            if (notifications.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay notificaciones activas", color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifications, key = { it.key }) { notif ->
                        LyricNotificationItem(notif = notif)
                    }
                }
            }
        }
    }
}

@Composable
fun LyricNotificationItem(notif: LauncherNotification) {
    var offsetX by remember { mutableStateOf(0f) }
    val animatedOffsetX by animateFloatAsState(targetValue = offsetX)

    // Spotify-like Lyric dynamic fade calculation based on vertical or interactive position
    val alpha = (1f - (kotlin.math.abs(offsetX) / 400f)).coerceIn(0.1f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(x = animatedOffsetX.dp)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (kotlin.math.abs(offsetX) > 150f) {
                            // Cancel or dismiss notification
                            try {
                                // LauncherNotificationListener().dismissNotification(notif.key)
                            } catch (e: Exception) {}
                            offsetX = if (offsetX > 0) 500f else -500f
                        } else {
                            offsetX = 0f
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount
                    }
                )
            }
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.25f * alpha))
            .padding(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3D85C6)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = notif.appName.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notif.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF0F172A).copy(alpha = alpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = notif.text,
                    fontSize = 12.sp,
                    color = Color(0xFF334155).copy(alpha = alpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun QuickAccessBox() {
    GlassBox(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Accesos Rápidos",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Grid 2x2 of interactive widgets
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CircularBatteryWidget(modifier = Modifier.weight(1f))
                    ClockWidget(modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    GpsWidget(modifier = Modifier.weight(1f))
                    SystemSpecsWidget(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun CircularBatteryWidget(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(4.dp)
            .height(60.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.BatteryChargingFull,
                contentDescription = "Batería",
                tint = Color(0xFF10B981),
                modifier = Modifier.size(24.dp)
            )
            Text(text = "85% - Cargando", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }
    }
}

@Composable
fun ClockWidget(modifier: Modifier = Modifier) {
    var currentTime by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            kotlinx.coroutines.delay(1000)
        }
    }

    Box(
        modifier = modifier
            .padding(4.dp)
            .height(60.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = "Hora",
                tint = Color(0xFF3D85C6),
                modifier = Modifier.size(24.dp)
            )
            Text(text = currentTime, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }
    }
}

@Composable
fun GpsWidget(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(4.dp)
            .height(60.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "GPS",
                tint = Color(0xFFEF4444),
                modifier = Modifier.size(24.dp)
            )
            Text(text = "La Habana, CU", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }
    }
}

@Composable
fun SystemSpecsWidget(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(4.dp)
            .height(60.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Memory,
                contentDescription = "Specs",
                tint = Color(0xFF8B5CF6),
                modifier = Modifier.size(24.dp)
            )
            Text(text = "CPU: Octa-Core", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }
    }
}
