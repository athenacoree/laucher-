package com.cuban.sirilauncher.services

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.app.Notification
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class LauncherNotification(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val appName: String,
    val postTime: Long
)

class LauncherNotificationListener : NotificationListenerService() {

    companion object {
        private val _notifications = MutableStateFlow<List<LauncherNotification>>(emptyList())
        val notifications: StateFlow<List<LauncherNotification>> = _notifications

        // Simple default package whitelist including this launcher for custom AI siri notices!
        val whitelistPackages = setOf(
            "com.whatsapp",
            "com.facebook.orca",
            "com.instagram.android",
            "com.twitter.android",
            "com.google.android.talk",
            "com.android.phone",
            "com.android.server.telecom",
            "com.android.mms",
            "com.cuban.sirilauncher" // pre-whitelisted so AI notices display beautifully
        )

        var isConnected = false
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        isConnected = true
        updateNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        isConnected = false
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        updateNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        updateNotifications()
    }

    private fun updateNotifications() {
        try {
            val activeSbns = activeNotifications
            if (activeSbns != null) {
                val mapped = activeSbns.filter { sbn ->
                    whitelistPackages.contains(sbn.packageName) || whitelistPackages.isEmpty()
                }.map { sbn ->
                    val extras = sbn.notification.extras
                    val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
                    val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
                    val pm = packageManager
                    val appLabel = try {
                        val ai = pm.getApplicationInfo(sbn.packageName, 0)
                        pm.getApplicationLabel(ai).toString()
                    } catch (e: Exception) {
                        sbn.packageName
                    }
                    LauncherNotification(
                        key = sbn.key,
                        packageName = sbn.packageName,
                        title = title,
                        text = text,
                        appName = appLabel,
                        postTime = sbn.postTime
                    )
                }
                _notifications.value = mapped
            }
        } catch (e: Exception) {
            // Handled
        }
    }

    fun dismissNotification(key: String) {
        try {
            cancelNotification(key)
        } catch (e: Exception) {
            // Log or handle
        }
    }
}
