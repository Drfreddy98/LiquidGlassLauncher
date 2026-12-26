package com.liquidglass.launcher.data

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.liquidglass.launcher.model.GlassNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GlassNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        refreshNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        instance = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshNotifications()
    }

    private fun refreshNotifications() {
        val list = runCatching {
            val pm = packageManager
            val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
            activeNotifications
                ?.asSequence()
                ?.filter { it.packageName != packageName && !it.isOngoing }
                ?.take(12)
                ?.mapNotNull { sbn ->
                    val extras = sbn.notification.extras
                    val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                    val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
                    if (title.isEmpty() && text.isEmpty()) return@mapNotNull null
                    val appLabel = runCatching {
                        val ai = pm.getApplicationInfo(sbn.packageName, 0)
                        pm.getApplicationLabel(ai).toString()
                    }.getOrDefault(sbn.packageName.substringAfterLast("."))
                    GlassNotification(
                        id = sbn.key,
                        appName = appLabel,
                        packageName = sbn.packageName,
                        title = title.ifEmpty { appLabel },
                        text = text,
                        timeLabel = timeFmt.format(Date(sbn.postTime)),
                        isReal = true
                    )
                }
                ?.toList()
                ?: emptyList()
        }.getOrDefault(emptyList())
        _notifications.value = list
    }

    companion object {
        private val _notifications = MutableStateFlow<List<GlassNotification>>(emptyList())
        val notifications: StateFlow<List<GlassNotification>> = _notifications.asStateFlow()

        @Volatile
        private var instance: GlassNotificationListener? = null

        fun isAccessGranted(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ).orEmpty()
            val expected = ComponentName(context, GlassNotificationListener::class.java).flattenToString()
            return enabled.contains(expected) || enabled.contains(context.packageName)
        }

        fun dismiss(key: String) {
            runCatching { instance?.cancelNotification(key) }
            _notifications.value = _notifications.value.filterNot { it.id == key }
        }

        fun dismissAll() {
            runCatching { instance?.cancelAllNotifications() }
            _notifications.value = emptyList()
        }
    }
}
