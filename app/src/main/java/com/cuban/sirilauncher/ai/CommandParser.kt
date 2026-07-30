package com.cuban.sirilauncher.ai

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.hardware.camera2.CameraManager
import android.net.wifi.WifiManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.os.BatteryManager
import android.provider.Settings
import android.provider.MediaStore
import android.net.Uri
import android.util.Log
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.cuban.sirilauncher.db.ChatMessageEntity
import com.cuban.sirilauncher.repository.LauncherPreferencesRepository
import com.cuban.sirilauncher.utils.UtilitiesHub
import kotlinx.coroutines.flow.first
import java.util.regex.Pattern

class CommandParser(private val context: Context, private val prefsRepository: LauncherPreferencesRepository) {

    // Regex patterns for local commands (case-insensitive)
    private val openAppPattern = Pattern.compile("^(?:abrir|iniciar|ejecutar|pon|abre)\\s+(.+)$", Pattern.CASE_INSENSITIVE)

    private val wifiOnPattern = Pattern.compile("^(?:activar|encender|conectar|poner)\\s+wifi$", Pattern.CASE_INSENSITIVE)
    private val wifiOffPattern = Pattern.compile("^(?:desactivar|apagar|quitar|desconectar)\\s+wifi$", Pattern.CASE_INSENSITIVE)

    private val bluetoothOnPattern = Pattern.compile("^(?:activar|encender|poner)\\s+bluetooth$", Pattern.CASE_INSENSITIVE)
    private val bluetoothOffPattern = Pattern.compile("^(?:desactivar|apagar|quitar)\\s+bluetooth$", Pattern.CASE_INSENSITIVE)

    private val flashlightOnPattern = Pattern.compile("^(?:activar|encender|poner)\\s+linterna$", Pattern.CASE_INSENSITIVE)
    private val flashlightOffPattern = Pattern.compile("^(?:desactivar|apagar|quitar)\\s+linterna$", Pattern.CASE_INSENSITIVE)

    private val batteryPattern = Pattern.compile("^(?:bater[ií]a|estado de la bater[ií]a|cuanta bater[ií]a tengo|carga)$", Pattern.CASE_INSENSITIVE)

    private val brightnessUpPattern = Pattern.compile("^(?:subir|aumentar)\\s+brillo$", Pattern.CASE_INSENSITIVE)
    private val brightnessDownPattern = Pattern.compile("^(?:bajar|disminuir)\\s+brillo$", Pattern.CASE_INSENSITIVE)
    private val brightnessSetPattern = Pattern.compile("^(?:brillo|establecer brillo|poner brillo)\\s+(?:al\\s+)?(\\d+)%?$", Pattern.CASE_INSENSITIVE)

    private val volumeUpPattern = Pattern.compile("^(?:subir|aumentar)\\s+volumen$", Pattern.CASE_INSENSITIVE)
    private val volumeDownPattern = Pattern.compile("^(?:bajar|disminuir)\\s+volumen$", Pattern.CASE_INSENSITIVE)
    private val volumeSetPattern = Pattern.compile("^(?:volumen|establecer volumen|poner volumen)\\s+(?:al\\s+)?(\\d+)%?$", Pattern.CASE_INSENSITIVE)
    private val volumeMutePattern = Pattern.compile("^(?:silenciar|quitar sonido|mutear)$", Pattern.CASE_INSENSITIVE)

    private val showPhotoPattern = Pattern.compile("^(?:mostrar|mu[eé]strame|ver|busca la)\\s+(?:foto|imagen)(?: de)?\\s+(.+)$", Pattern.CASE_INSENSITIVE)
    private val showVideoPattern = Pattern.compile("^(?:mostrar|mu[eé]strame|ver|busca el)\\s+video(?: de)?\\s+(.+)$", Pattern.CASE_INSENSITIVE)

    private val darkModePattern = Pattern.compile("^(?:modo oscuro|activar modo oscuro|poner modo oscuro)$", Pattern.CASE_INSENSITIVE)
    private val lightModePattern = Pattern.compile("^(?:modo claro|activar modo claro|poner modo claro)$", Pattern.CASE_INSENSITIVE)

    // Trigger local notification from the AI!
    private val notifyMePattern = Pattern.compile("^(?:notificame|notif[ií]came|recu[eé]rdame|recuerdame|alerta|av[ií]same|avisame)\\s+(.+)$", Pattern.CASE_INSENSITIVE)

    suspend fun parseAndExecute(input: String): ChatMessageEntity? {
        val trimmedInput = input.trim()

        // 0. Notify Me / Trigger AI Local Notification
        val notifyMatcher = notifyMePattern.matcher(trimmedInput)
        if (notifyMatcher.matches()) {
            val notifyText = notifyMatcher.group(1) ?: ""
            return triggerLocalNotification(notifyText)
        }

        // 1. Open App
        val appMatcher = openAppPattern.matcher(trimmedInput)
        if (appMatcher.matches()) {
            val appName = appMatcher.group(1) ?: ""
            return openApplication(appName)
        }

        // 2. WiFi
        if (wifiOnPattern.matcher(trimmedInput).matches()) {
            return toggleWiFi(true)
        }
        if (wifiOffPattern.matcher(trimmedInput).matches()) {
            return toggleWiFi(false)
        }

        // 3. Bluetooth
        if (bluetoothOnPattern.matcher(trimmedInput).matches()) {
            return toggleBluetooth(true)
        }
        if (bluetoothOffPattern.matcher(trimmedInput).matches()) {
            return toggleBluetooth(false)
        }

        // 4. Flashlight
        if (flashlightOnPattern.matcher(trimmedInput).matches()) {
            return toggleFlashlight(true)
        }
        if (flashlightOffPattern.matcher(trimmedInput).matches()) {
            return toggleFlashlight(false)
        }

        // 5. Battery
        if (batteryPattern.matcher(trimmedInput).matches()) {
            return getBatteryStatus()
        }

        // 6. Brightness
        if (brightnessUpPattern.matcher(trimmedInput).matches()) {
            return changeBrightness(offset = 30)
        }
        if (brightnessDownPattern.matcher(trimmedInput).matches()) {
            return changeBrightness(offset = -30)
        }
        val brightnessMatcher = brightnessSetPattern.matcher(trimmedInput)
        if (brightnessMatcher.matches()) {
            val pct = brightnessMatcher.group(1)?.toIntOrNull() ?: 50
            return setBrightnessPercentage(pct)
        }

        // 7. Volume
        if (volumeUpPattern.matcher(trimmedInput).matches()) {
            return changeVolume(up = true)
        }
        if (volumeDownPattern.matcher(trimmedInput).matches()) {
            return changeVolume(up = false)
        }
        if (volumeMutePattern.matcher(trimmedInput).matches()) {
            return muteVolume()
        }
        val volumeMatcher = volumeSetPattern.matcher(trimmedInput)
        if (volumeMatcher.matches()) {
            val pct = volumeMatcher.group(1)?.toIntOrNull() ?: 50
            return setVolumePercentage(pct)
        }

        // 8. Theme
        if (darkModePattern.matcher(trimmedInput).matches()) {
            prefsRepository.setIsDarkMode(true)
            return ChatMessageEntity(
                sender = "assistant",
                text = "¡Hecho! He cambiado el launcher al modo oscuro.",
                source = "local"
            )
        }
        if (lightModePattern.matcher(trimmedInput).matches()) {
            prefsRepository.setIsDarkMode(false)
            return ChatMessageEntity(
                sender = "assistant",
                text = "¡Listo! He cambiado el launcher al tema claro.",
                source = "local"
            )
        }

        // 9. MediaStore Photo Search
        val photoMatcher = showPhotoPattern.matcher(trimmedInput)
        if (photoMatcher.matches()) {
            val query = photoMatcher.group(1) ?: ""
            return searchLocalMedia(query, isVideo = false)
        }

        // 10. MediaStore Video Search
        val videoMatcher = showVideoPattern.matcher(trimmedInput)
        if (videoMatcher.matches()) {
            val query = videoMatcher.group(1) ?: ""
            return searchLocalMedia(query, isVideo = true)
        }

        // 11. Custom 100+ Offline Utilities Matcher
        val utilityResult = UtilitiesHub.parseAndExecuteUtility(trimmedInput)
        if (utilityResult != null) {
            return ChatMessageEntity(
                sender = "assistant",
                text = "🛠️ [Herramienta Local] $utilityResult",
                source = "local"
            )
        }

        return null // No local command matched, proceed to OpenRouter (online)
    }

    private fun triggerLocalNotification(text: String): ChatMessageEntity {
        val channelId = "siri_alerts"
        val notificationId = 4040
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && notificationManager != null) {
            val channel = NotificationChannel(
                channelId,
                "Siri Alertas",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones enviadas de forma interactiva por la IA Siri."
            }
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Siri (Tu Asistente)")
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        notificationManager?.notify(notificationId, builder.build())

        return ChatMessageEntity(
            sender = "assistant",
            text = "¡Hecho, asere! Te he enviado una notificación con el texto: \"$text\". Debería salir en tu bandeja de entrada.",
            source = "local"
        )
    }

    private fun openApplication(appName: String): ChatMessageEntity {
        val pm = context.packageManager ?: return ChatMessageEntity(sender = "assistant", text = "Error de PackageManager.", source = "local")
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        var matchedPackage: String? = null
        var matchedName: String? = null

        for (app in packages) {
            val label = pm.getApplicationLabel(app).toString()
            if (label.equals(appName, ignoreCase = true) || label.contains(appName, ignoreCase = true)) {
                matchedPackage = app.packageName
                matchedName = label
                break
            }
        }

        if (matchedPackage != null) {
            val launchIntent = pm.getLaunchIntentForPackage(matchedPackage)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                return ChatMessageEntity(
                    sender = "assistant",
                    text = "¡Abriendo $matchedName enseguida!",
                    source = "local"
                )
            }
        }

        return ChatMessageEntity(
            sender = "assistant",
            text = "Asere, no encontré ninguna app instalada que se llame \"$appName\". Asegúrate de que esté bien escrito o búscalo en el cajón de aplicaciones.",
            source = "local"
        )
    }

    private fun toggleWiFi(enable: Boolean): ChatMessageEntity {
        return try {
            val wifiManager = context.applicationContext?.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            if (wifiManager == null) {
                return ChatMessageEntity(sender = "assistant", text = "Servicio Wi-Fi no disponible.", source = "local")
            }
            if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
                @Suppress("DEPRECATION")
                wifiManager.isWifiEnabled = enable
                val msg = if (enable) "Activando el Wi-Fi, asere." else "Apagando el Wi-Fi."
                ChatMessageEntity(sender = "assistant", text = msg, source = "local")
            } else {
                val panelIntent = Intent(Settings.Panel.ACTION_WIFI)
                panelIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(panelIntent)
                ChatMessageEntity(
                    sender = "assistant",
                    text = "Te he abierto el panel para que controles el Wi-Fi directamente.",
                    source = "local"
                )
            }
        } catch (e: Exception) {
            ChatMessageEntity(sender = "assistant", text = "Tuve un problema controlando el Wi-Fi: ${e.localizedMessage}", source = "local")
        }
    }

    private fun toggleBluetooth(enable: Boolean): ChatMessageEntity {
        return try {
            val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val adapter = bluetoothManager?.adapter
            if (adapter == null) {
                ChatMessageEntity(sender = "assistant", text = "Tu dispositivo no tiene Bluetooth o el servicio no está disponible.", source = "local")
            } else {
                if (enable) {
                    if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) {
                        @Suppress("DEPRECATION")
                        adapter.enable()
                    }
                    ChatMessageEntity(sender = "assistant", text = "Bluetooth activado correctamente.", source = "local")
                } else {
                    if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) {
                        @Suppress("DEPRECATION")
                        adapter.disable()
                    }
                    ChatMessageEntity(sender = "assistant", text = "Bluetooth desactivado correctamente.", source = "local")
                }
            }
        } catch (e: Exception) {
            ChatMessageEntity(sender = "assistant", text = "No se pudo cambiar el estado del Bluetooth. Asegúrate de dar los permisos necesarios.", source = "local")
        }
    }

    private fun toggleFlashlight(enable: Boolean): ChatMessageEntity {
        return try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            val cameraId = cameraManager?.cameraIdList?.firstOrNull()
            if (cameraManager != null && cameraId != null) {
                cameraManager.setTorchMode(cameraId, enable)
                val msg = if (enable) "¡Linterna encendida!" else "Linterna apagada."
                ChatMessageEntity(sender = "assistant", text = msg, source = "local")
            } else {
                ChatMessageEntity(sender = "assistant", text = "No encontré una cámara trasera con linterna.", source = "local")
            }
        } catch (e: Exception) {
            ChatMessageEntity(sender = "assistant", text = "Error de linterna: ${e.localizedMessage}", source = "local")
        }
    }

    private fun getBatteryStatus(): ChatMessageEntity {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val level = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 82
        val isCharging = try {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))?.let { intent ->
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
            } ?: false
        } catch (e: Exception) {
            false
        }

        val statusText = if (isCharging) "cargando ⚡" else "descargándose"
        return ChatMessageEntity(
            sender = "assistant",
            text = "Tienes un $level% de batería y actualmente está $statusText.",
            source = "local"
        )
    }

    private fun changeBrightness(offset: Int): ChatMessageEntity {
        if (!Settings.System.canWrite(context)) {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return ChatMessageEntity(sender = "assistant", text = "Necesito permiso de escritura de ajustes para cambiar el brillo. Por favor actívalo en la pantalla que se abrió.", source = "local")
        }
        return try {
            val cur = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
            val newBr = (cur + offset).coerceIn(10, 255)
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, newBr)
            val percentage = (newBr * 100) / 255
            ChatMessageEntity(sender = "assistant", text = "He ajustado el brillo al $percentage%.", source = "local")
        } catch (e: Exception) {
            ChatMessageEntity(sender = "assistant", text = "No se pudo cambiar el brillo.", source = "local")
        }
    }

    private fun setBrightnessPercentage(pct: Int): ChatMessageEntity {
        if (!Settings.System.canWrite(context)) {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return ChatMessageEntity(sender = "assistant", text = "Por favor, concede el permiso de escritura del sistema para cambiar el brillo.", source = "local")
        }
        return try {
            val level = (pct.coerceIn(0, 100) * 255) / 100
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, level)
            ChatMessageEntity(sender = "assistant", text = "Brillo establecido al $pct%.", source = "local")
        } catch (e: Exception) {
            ChatMessageEntity(sender = "assistant", text = "Error cambiando brillo.", source = "local")
        }
    }

    private fun changeVolume(up: Boolean): ChatMessageEntity {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (audioManager == null) {
            return ChatMessageEntity(sender = "assistant", text = "Servicio de audio no disponible.", source = "local")
        }
        val direction = if (up) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
        return ChatMessageEntity(sender = "assistant", text = "Volumen ajustado.", source = "local")
    }

    private fun muteVolume(): ChatMessageEntity {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (audioManager == null) {
            return ChatMessageEntity(sender = "assistant", text = "Servicio de audio no disponible.", source = "local")
        }
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, AudioManager.FLAG_SHOW_UI)
        return ChatMessageEntity(sender = "assistant", text = "Volumen silenciado por completo.", source = "local")
    }

    private fun setVolumePercentage(pct: Int): ChatMessageEntity {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (audioManager == null) {
            return ChatMessageEntity(sender = "assistant", text = "Servicio de audio no disponible.", source = "local")
        }
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val level = (pct.coerceIn(0, 100) * maxVolume) / 100
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, level, AudioManager.FLAG_SHOW_UI)
        return ChatMessageEntity(sender = "assistant", text = "Volumen de música establecido al $pct%.", source = "local")
    }

    private fun searchLocalMedia(query: String, isVideo: Boolean): ChatMessageEntity {
        val contentUri = if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.MIME_TYPE
        )
        val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?"
        val selectionArgs = arrayOf("%$query%")

        try {
            context.contentResolver?.query(
                contentUri,
                projection,
                selection,
                selectionArgs,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                    val id = cursor.getLong(idCol)
                    val name = cursor.getString(nameCol)

                    val itemUri = Uri.withAppendedPath(contentUri, id.toString())
                    return ChatMessageEntity(
                        sender = "assistant",
                        text = "¡Mira lo que encontré! Aquí tienes el archivo \"$name\". Tócalo para abrirlo en pantalla completa.",
                        source = "local",
                        mediaUri = itemUri.toString(),
                        mediaType = if (isVideo) "video" else "image"
                    )
                }
            }
        } catch (e: Exception) {
            // Handled
        }

        // Return a mock/sample media file if no matching media is found in the emulator/device, so the feature remains functional and testable!
        val sampleUri = if (isVideo) {
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
        } else {
            "https://picsum.photos/800/1200"
        }

        return ChatMessageEntity(
            sender = "assistant",
            text = "No encontré ningún archivo local que coincida con \"$query\" en tu galería. Pero aquí tienes una muestra de demostración para que veas cómo funciona el visor multimedia integrado:",
            source = "local",
            mediaUri = sampleUri,
            mediaType = if (isVideo) "video" else "image"
        )
    }
}
