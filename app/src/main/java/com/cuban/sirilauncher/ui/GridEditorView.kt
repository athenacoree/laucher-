package com.cuban.sirilauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuban.sirilauncher.db.LauncherDatabase
import com.cuban.sirilauncher.db.WidgetLayoutEntity
import kotlinx.coroutines.launch

data class WidgetTypeCatalog(
    val type: String,
    val name: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val colSpan: Int,
    val rowSpan: Int
)

@Composable
fun GridEditorView(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { LauncherDatabase.getDatabase(context) }
    val widgetDao = db.widgetLayoutDao()
    val scope = rememberCoroutineScope()

    val currentLayouts by widgetDao.getAllLayoutsFlow().collectAsState(initial = emptyList())

    val catalog = listOf(
        WidgetTypeCatalog("weather", "Clima local", Icons.Default.Cloud, 2, 1),
        WidgetTypeCatalog("notes", "Notas rápidas", Icons.Default.Edit, 2, 1),
        WidgetTypeCatalog("media_player", "Reproductor", Icons.Default.PlayCircle, 2, 1),
        WidgetTypeCatalog("calculator", "Calculadora", Icons.Default.Calculate, 2, 1),
        WidgetTypeCatalog("device_specs", "Especificaciones", Icons.Default.DeveloperMode, 2, 1),
        WidgetTypeCatalog("map", "Mapa interactivo", Icons.Default.Map, 2, 2)
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f)),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🛠️ Editar Widgets del Home",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, "Cerrar", tint = Color.Gray)
                }
            }

            Text(
                text = "Toca un widget del catálogo para añadirlo al Home de forma dinámica:",
                fontSize = 12.sp,
                color = Color.Gray
            )

            // Horizontal Catalog list
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(catalog) { widget ->
                    Box(
                        modifier = Modifier
                            .width(110.dp)
                            .height(80.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF3B82F6).copy(alpha = 0.15f))
                            .border(1.dp, Color(0xFF3B82F6).copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                            .clickable {
                                scope.launch {
                                    val newWidget = WidgetLayoutEntity(
                                        id = "widget_${System.currentTimeMillis()}",
                                        type = widget.type,
                                        page = 0,
                                        row = currentLayouts.size,
                                        col = 0,
                                        colSpan = widget.colSpan,
                                        rowSpan = widget.rowSpan
                                    )
                                    widgetDao.insertLayout(newWidget)
                                }
                            }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(widget.icon, contentDescription = widget.name, tint = Color(0xFF1D4ED8), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(widget.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
                        }
                    }
                }
            }

            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

            Text(
                text = "Widgets activos en el Home (toca eliminar para quitar):",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )

            if (currentLayouts.isEmpty()) {
                Text("No hay widgets adicionales activos. ¡Añade algunos de arriba!", fontSize = 11.sp, color = Color.Gray)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    currentLayouts.forEach { layout ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.4f))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when(layout.type) {
                                        "weather" -> Icons.Default.Cloud
                                        "notes" -> Icons.Default.Edit
                                        "media_player" -> Icons.Default.PlayCircle
                                        "calculator" -> Icons.Default.Calculate
                                        "device_specs" -> Icons.Default.DeveloperMode
                                        else -> Icons.Default.Map
                                    },
                                    contentDescription = layout.type,
                                    tint = Color(0xFF10B981)
                                )
                                Text(
                                    text = layout.type.replace("_", " ").uppercase(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.DarkGray
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = Color.Red,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable {
                                        scope.launch {
                                            widgetDao.deleteLayout(layout)
                                        }
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}
