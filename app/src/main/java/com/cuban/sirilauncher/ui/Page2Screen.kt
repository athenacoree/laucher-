package com.cuban.sirilauncher.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cuban.sirilauncher.ai.CommandParser
import com.cuban.sirilauncher.api.Message
import com.cuban.sirilauncher.api.OpenRouterRequest
import com.cuban.sirilauncher.api.RetrofitClient
import com.cuban.sirilauncher.db.ChatMessageEntity
import com.cuban.sirilauncher.db.LauncherDatabase
import com.cuban.sirilauncher.repository.LauncherPreferencesRepository
import com.cuban.sirilauncher.repository.SecureSettingsRepository
import com.cuban.sirilauncher.ui.components.GlassBox
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun Page2Screen(
    modifier: Modifier = Modifier,
    prefsRepository: LauncherPreferencesRepository,
    securePrefs: SecureSettingsRepository,
    onOpenMedia: (String, String) -> Unit // (uri, type)
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Mosaic Control Center
        ControlCenterMosaic()

        // Rest of space: Beautiful Siri AI Chat
        Box(modifier = Modifier.weight(1f)) {
            SiriChatView(
                prefsRepository = prefsRepository,
                securePrefs = securePrefs,
                onOpenMedia = onOpenMedia
            )
        }
    }
}

@Composable
fun ControlCenterMosaic() {
    val context = LocalContext.current

    // Local state for active states of Control Center
    var wifiOn by remember { mutableStateOf(true) }
    var bluetoothOn by remember { mutableStateOf(false) }
    var flashlightOn by remember { mutableStateOf(false) }
    var rotationLocked by remember { mutableStateOf(false) }
    var airplaneModeOn by remember { mutableStateOf(false) }

    GlassBox(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Centro de Control",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )

            // Mosaic grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Column 1 (Large Wi-Fi / Bluetooth widget)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.25f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                wifiOn = !wifiOn
                                Toast.makeText(context, "Wi-Fi: " + (if(wifiOn) "Activado" else "Desactivado"), Toast.LENGTH_SHORT).show()
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (wifiOn) Color(0xFF3B82F6) else Color.DarkGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Wifi, "Wi-Fi", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text("Wi-Fi", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                            Text(if (wifiOn) "Conectado" else "Desactivado", fontSize = 10.sp, color = Color.Gray)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                bluetoothOn = !bluetoothOn
                                Toast.makeText(context, "Bluetooth: " + (if(bluetoothOn) "Activado" else "Desactivado"), Toast.LENGTH_SHORT).show()
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (bluetoothOn) Color(0xFF3B82F6) else Color.DarkGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Bluetooth, "Bluetooth", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text("Bluetooth", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                            Text(if (bluetoothOn) "Activado" else "Desactivado", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }

                // Column 2 (Toggles grid of small squares)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Linterna
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (flashlightOn) Color(0xFFEAB308) else Color.White.copy(alpha = 0.25f))
                                .clickable { flashlightOn = !flashlightOn },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.FlashlightOn,
                                "Linterna",
                                tint = if (flashlightOn) Color.White else Color.DarkGray,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Rotación
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (rotationLocked) Color(0xFFEC4899) else Color.White.copy(alpha = 0.25f))
                                .clickable { rotationLocked = !rotationLocked },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.ScreenRotation,
                                "Rotación",
                                tint = if (rotationLocked) Color.White else Color.DarkGray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Modo Avión
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (airplaneModeOn) Color(0xFFF97316) else Color.White.copy(alpha = 0.25f))
                                .clickable { airplaneModeOn = !airplaneModeOn },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AirplanemodeActive,
                                "Modo Avión",
                                tint = if (airplaneModeOn) Color.White else Color.DarkGray,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Brillo
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.25f))
                                .clickable {
                                    Toast.makeText(context, "Ajuste brillo manual", Toast.LENGTH_SHORT).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.LightMode,
                                "Brillo",
                                tint = Color.DarkGray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SiriChatView(
    prefsRepository: LauncherPreferencesRepository,
    securePrefs: SecureSettingsRepository,
    onOpenMedia: (String, String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val db = remember { LauncherDatabase.getDatabase(context) }
    val chatDao = db.chatDao()

    val messages by chatDao.getAllMessagesFlow().collectAsState(initial = emptyList())
    var inputMessage by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    val commandParser = remember { CommandParser(context, prefsRepository) }

    // On start, add greeting if history is empty
    LaunchedEffect(messages) {
        if (messages.isEmpty()) {
            chatDao.insertMessage(
                ChatMessageEntity(
                    sender = "assistant",
                    text = "¡Hola! Soy Siri, tu asistente inteligente cubana. Pregúntame lo que quieras, pídeme abrir aplicaciones, activar el Wi-Fi, buscar fotos locales, o usemos la IA de OpenRouter. ¿Qué hacemos hoy, asere?",
                    source = "local"
                )
            )
        }
    }

    GlassBox(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Chat header with clear button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Siri Chat", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.DarkGray)
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Limpiar historial",
                    tint = Color.Gray,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable {
                            coroutineScope.launch {
                                chatDao.clearHistory()
                            }
                        }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Messages List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(messages) { msg ->
                    ChatBubbleItem(msg = msg, onOpenMedia = onOpenMedia)
                }
            }

            if (isSending) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.CenterHorizontally),
                    strokeWidth = 2.dp,
                    color = Color(0xFF3B82F6)
                )
            }

            // Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = inputMessage,
                    onValueChange = { inputMessage = it },
                    placeholder = { Text("Escribe o pide un comando local...", fontSize = 13.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp)),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.4f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.2f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    maxLines = 2
                )

                IconButton(
                    onClick = {
                        val userText = inputMessage.trim()
                        if (userText.isNotEmpty()) {
                            inputMessage = ""
                            isSending = true
                            coroutineScope.launch {
                                // 1. Insert user message in DB
                                chatDao.insertMessage(
                                    ChatMessageEntity(sender = "user", text = userText, source = "local")
                                )

                                // 2. Parse and try to run local/offline CommandParser
                                val localResponse = commandParser.parseAndExecute(userText)
                                if (localResponse != null) {
                                    chatDao.insertMessage(localResponse)
                                    isSending = false
                                } else {
                                    // 3. Fallback to OpenRouter (online)
                                    val apiKey = securePrefs.getApiKey()
                                    val systemPrompt = prefsRepository.aiSystemPromptFlow.first()
                                    val isOnlyAiMobile = prefsRepository.onlyAiUsesMobileDataFlow.first()

                                    if (isOnlyAiMobile && isNetworkCellular(context)) {
                                        // Mobile data allowed for OpenRouter as exception, continue!
                                    }

                                    if (!isNetworkConnected(context)) {
                                        chatDao.insertMessage(
                                            ChatMessageEntity(
                                                sender = "assistant",
                                                text = "No tienes conexión a internet, asere. Conéctate a Wi-Fi o datos móviles para poder usar la IA en la nube.",
                                                source = "local"
                                            )
                                        )
                                        isSending = false
                                        return@launch
                                    }

                                    try {
                                        val api = RetrofitClient.getClient(context, prefsRepository)
                                        val payload = OpenRouterRequest(
                                            messages = listOf(
                                                Message("system", systemPrompt),
                                                Message("user", userText)
                                            )
                                        )

                                        val response = api.getChatCompletion(
                                            authHeader = "Bearer $apiKey",
                                            request = payload
                                        )

                                        val replyText = response.choices?.firstOrNull()?.message?.content
                                            ?: "Disculpa asere, recibí una respuesta vacía de OpenRouter."

                                        val usage = response.usage
                                        chatDao.insertMessage(
                                            ChatMessageEntity(
                                                sender = "assistant",
                                                text = replyText,
                                                promptTokens = usage?.prompt_tokens ?: 0,
                                                completionTokens = usage?.completion_tokens ?: 0,
                                                source = "openrouter"
                                            )
                                        )
                                    } catch (e: Exception) {
                                        chatDao.insertMessage(
                                            ChatMessageEntity(
                                                sender = "assistant",
                                                text = "Error de red con OpenRouter: ${e.localizedMessage}. Verifica tu API key.",
                                                source = "local"
                                            )
                                        )
                                    } finally {
                                        isSending = false
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3B82F6))
                ) {
                    Icon(Icons.Default.Send, "Enviar", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun ChatBubbleItem(msg: ChatMessageEntity, onOpenMedia: (String, String) -> Unit) {
    val isUser = msg.sender == "user"

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        // Bubble body
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                )
                .background(
                    if (isUser) Color(0xFF3B82F6) else Color.White.copy(alpha = 0.35f)
                )
                .padding(10.dp)
        ) {
            Column {
                // Notice: Assistant/AI names/labels are completely HIDDEN per request!

                Text(
                    text = msg.text,
                    fontSize = 13.sp,
                    color = if (isUser) Color.White else Color(0xFF1E293B)
                )

                // Inline media attachments requested by natural language queries
                if (!msg.mediaUri.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.1f))
                            .clickable { onOpenMedia(msg.mediaUri, msg.mediaType ?: "image") }
                    ) {
                        if (msg.mediaType == "video") {
                            // Render video placeholder with a play button icon!
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircleFilled,
                                    contentDescription = "Reproducir Video",
                                    tint = Color.White,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        } else {
                            AsyncImage(
                                model = msg.mediaUri,
                                contentDescription = "Previsualización",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        }

        // Subtext / Badge (Tokens, Sources, or origin)
        if (!isUser) {
            val badgeText = if (msg.source == "openrouter") {
                "Siri (OpenRouter) • In: ${msg.promptTokens} tkn | Out: ${msg.completionTokens} tkn"
            } else {
                "Siri (Offline)"
            }
            Text(
                text = badgeText,
                fontSize = 9.sp,
                color = Color.Gray,
                modifier = Modifier.padding(start = 6.dp, top = 2.dp)
            )
        }
    }
}

private fun isNetworkConnected(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val activeNetwork = cm.activeNetwork ?: return false
    val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

private fun isNetworkCellular(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val activeNetwork = cm.activeNetwork ?: return false
    val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
    return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
}
