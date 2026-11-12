package de.nikki.mymealapp.reminders

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import de.nikki.mymealapp.MainActivity
import de.nikki.mymealapp.R

// Darf die App Benachrichtigungen schicken? Vor Android 13 immer ja.
fun hasNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

object Notifications {
    private const val CHANNEL_ID = "reminders"

    // Ein "Kanal" ist die Kategorie, die Nutzer in den Android-Einstellungen sehen
    private fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission")  // wird direkt darüber geprüft
    fun show(context: Context, type: ReminderType) {
        if (!hasNotificationPermission(context)) return
        createChannel(context)

        // Antippen öffnet die App
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            type.notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder) // eigenes Icon kommt beim Design
            .setContentTitle(context.getString(type.notificationTitleRes))
            .setContentText(context.getString(type.notificationTextRes))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)    // verschwindet nach dem Antippen
            .build()

        NotificationManagerCompat.from(context).notify(type.notificationId, notification)
    }
}