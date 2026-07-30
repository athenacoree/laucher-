package com.cuban.sirilauncher

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuban.sirilauncher.repository.LauncherPreferencesRepository
import com.cuban.sirilauncher.repository.SecureSettingsRepository
import com.cuban.sirilauncher.ui.*
import com.cuban.sirilauncher.ui.components.MapWidget
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Suppress native system notification bar to let our beautiful clock and notifications shine!
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        )
        window.statusBarColor = android.graphics.Color.TRANSPARENT

        val prefsRepository = LauncherPreferencesRepository(applicationContext)
        val securePrefs = SecureSettingsRepository(applicationContext)

        setContent {
            val isDarkMode by prefsRepository.isDarkModeFlow.collectAsState(initial = false)

            MaterialTheme(
                colorScheme = if (isDarkMode) darkColorScheme() else lightColorScheme()
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LauncherMainHub(
                        prefsRepository = prefsRepository,
                        securePrefs = securePrefs
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherMainHub(
    prefsRepository: LauncherPreferencesRepository,
    securePrefs: SecureSettingsRepository
) {
    val coroutineScope = rememberCoroutineScope()

    // Page selection state
    val pagerState = rememberPagerState(pageCount = { 2 })

    // Active overlays/dialogs
    var isDrawerOpen by remember { mutableStateOf(false) }
    var isEditingMode by remember { mutableStateOf(false) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    var isLyricsPanelOpen by remember { mutableStateOf(false) }

    // Media Viewer state
    var mediaViewerUri by remember { mutableStateOf<String?>(null) }
    var mediaViewerType by remember { mutableStateOf<String?>(null) }

    // System clock display
    var topClockTime by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            topClockTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            kotlinx.coroutines.delay(1000)
        }
    }

    // Default Cuban light blue gradient background
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFD0E8FF), // elegant soft light-blue
            Color(0xFFE8F4FF),
            Color(0xFFFFFFFF)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .combinedClickable(
                onLongClick = { isEditingMode = true },
                onClick = {}
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Top-middle small clock bar (tapping it opens lyrics overlay)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 36.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.4f))
                        .clickable { isLyricsPanelOpen = true }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = topClockTime,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E3A8A)
                    )
                }
            }

            // Main sliding pages
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> Page1Screen(
                        onOpenDrawer = { isDrawerOpen = true },
                        onOpenLyricsPanel = { isLyricsPanelOpen = true }
                    )
                    1 -> Page2Screen(
                        prefsRepository = prefsRepository,
                        securePrefs = securePrefs,
                        onOpenMedia = { uri, type ->
                            mediaViewerUri = uri
                            mediaViewerType = type
                        }
                    )
                }
            }

            // Bottom subtle page indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(if (pagerState.currentPage == 0) 10.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (pagerState.currentPage == 0) Color(0xFF3D85C6) else Color.LightGray)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(if (pagerState.currentPage == 1) 10.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (pagerState.currentPage == 1) Color(0xFF3D85C6) else Color.LightGray)
                )
            }
        }

        // Settings launcher shortcut icon (floating bottom right)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 16.dp)
        ) {
            IconButton(
                onClick = { isSettingsOpen = true },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Settings, "Ajustes", tint = Color(0xFF3D85C6))
            }
        }

        // --- OVERLAY: APP DRAWER ---
        AnimatedVisibility(
            visible = isDrawerOpen,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(500)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(500))
        ) {
            AppDrawer(onDismiss = { isDrawerOpen = false })
        }

        // --- OVERLAY: LYRIC STYLE NOTIFICATIONS PANEL ---
        AnimatedVisibility(
            visible = isLyricsPanelOpen,
            enter = fadeIn(animationSpec = tween(400)),
            exit = fadeOut(animationSpec = tween(400))
        ) {
            // Reusing Page1's Notification View with full screen styling
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f))
                    .clickable { isLyricsPanelOpen = false }
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Historial de Notificaciones (Letra Spotify)",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Box(modifier = Modifier.height(300.dp)) {
                        LyricNotificationsBox(onOpenLyricsPanel = {})
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Toca en cualquier parte vacía para cerrar", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }

        // --- OVERLAY: MEDIA VIEWER (ExoPlayer & full screen Zoom image) ---
        AnimatedVisibility(
            visible = mediaViewerUri != null,
            enter = fadeIn(animationSpec = tween(400)),
            exit = fadeOut(animationSpec = tween(400))
        ) {
            mediaViewerUri?.let { uri ->
                MediaViewer(
                    uri = uri,
                    type = mediaViewerType ?: "image",
                    onDismiss = {
                        mediaViewerUri = null
                        mediaViewerType = null
                    }
                )
            }
        }

        // --- OVERLAY: GRID EDITING PANEL ---
        AnimatedVisibility(
            visible = isEditingMode,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.BottomCenter
            ) {
                GridEditorView(onDismiss = { isEditingMode = false })
            }
        }

        // --- OVERLAY: SYSTEM AND AI SETTINGS DRAWER ---
        AnimatedVisibility(
            visible = isSettingsOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            SettingsDrawer(
                prefsRepository = prefsRepository,
                securePrefs = securePrefs,
                onDismiss = { isSettingsOpen = false }
            )
        }
    }
}

@Composable
fun SettingsDrawer(
    prefsRepository: LauncherPreferencesRepository,
    securePrefs: SecureSettingsRepository,
    onDismiss: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var currentApiKey by remember { mutableStateOf(securePrefs.getApiKey()) }
    val systemPrompt by prefsRepository.aiSystemPromptFlow.collectAsState(initial = "")
    val onlyAiUsesMobileData by prefsRepository.onlyAiUsesMobileDataFlow.collectAsState(initial = false)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        elevation = CardDefaults.cardElevation(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ajustes del Launcher", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, "Cerrar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI Key customization
            Text("IA en la Nube (OpenRouter Key)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = currentApiKey,
                onValueChange = {
                    currentApiKey = it
                    securePrefs.saveApiKey(it)
                },
                placeholder = { Text("Pega tu API Key de OpenRouter...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text("Guardada de forma segura usando EncryptedSharedPreferences.", fontSize = 10.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(16.dp))

            // Custom prompt personalization
            Text("Personalidad de la IA Cubana", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = systemPrompt,
                onValueChange = {
                    coroutineScope.launch {
                        prefsRepository.setAiSystemPrompt(it)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(16.dp))

            // "Solo la IA usa datos móviles" toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Solo la IA usa datos móviles", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Restringe el tráfico de red de fondo en datos móviles.", fontSize = 11.sp, color = Color.Gray)
                }
                Switch(
                    checked = onlyAiUsesMobileData,
                    onCheckedChange = {
                        coroutineScope.launch {
                            prefsRepository.setOnlyAiUsesMobileData(it)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Map trigger helper
            Text("Mapa de Cuba Interactivo", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(6.dp))
            MapWidget()
        }
    }
}
