package com.imzeveze.app.engine

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.imzeveze.app.MainActivity
import com.imzeveze.app.R
import com.imzeveze.app.data.ImzevezeRule

object NotificationHelper {
    const val CHANNEL_ID = "planet_express_deliveries_v2"
    const val ENGINE_CHANNEL_ID = "planet_express_engine_service"
    private val mainHandler = Handler(Looper.getMainLooper())

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // High-importance alert channel with default sound + vibration
            val defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val deliveryChannel = NotificationChannel(
                CHANNEL_ID,
                "משלוחי Planet Express (imzeveze)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "התראות כשהטריגרים שלך מתקיימים"
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 220L, 120L, 220L)
                setSound(defaultSound, audioAttrs)
                enableLights(true)
            }
            manager.createNotificationChannel(deliveryChannel)

            // Silent, low-priority channel for the persistent background engine notification
            val engineChannel = NotificationChannel(
                ENGINE_CHANNEL_ID,
                "מנוע הרקע של Planet Express",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "שומר על מעקב אמין אחר טריגרים של בלוטות' וטעינה ברקע"
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
            }
            manager.createNotificationChannel(engineChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        val runtimeGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return runtimeGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun openNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun showToast(context: Context, text: String, longDuration: Boolean = false) {
        val appCtx = context.applicationContext
        mainHandler.post {
            Toast.makeText(
                appCtx,
                text,
                if (longDuration) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun showRuleFiredNotification(context: Context, rule: ImzevezeRule, reason: String): Boolean {
        createChannel(context)

        if (!hasNotificationPermission(context)) {
            showToast(
                context,
                "התראות כבויות! הפעל הרשאת התראות עבור imzeveze כדי לקבל משלוחים.",
                longDuration = true
            )
            openNotificationSettings(context)
            return false
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("fired_rule_id", rule.id)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            rule.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_rocket)
            .setContentTitle("חדשות טובות, כולם! ${rule.title}")
            .setContentText(rule.message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("${rule.message}\n\nטריגר: $reason")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVibrate(longArrayOf(0L, 220L, 120L, 220L))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(rule.id.hashCode(), notification)
            true
        }.getOrElse {
            showToast(context, "שגיאה בשליחת התראה: ${it.localizedMessage}", longDuration = true)
            false
        }
    }

    fun showTestNotification(context: Context): Boolean {
        createChannel(context)

        if (!hasNotificationPermission(context)) {
            showToast(
                context,
                "אין הרשאת התראות — פותח את הגדרות ההתראות להפעלה!",
                longDuration = true
            )
            openNotificationSettings(context)
            return false
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            999001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_rocket)
            .setContentTitle("חדשות טובות, כולם! בדיקת Planet Express")
            .setContentText("מנוע ההתראות של imzeveze פעיל ומוכן למשלוחים!")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("מנוע ההתראות של imzeveze פעיל, עם צליל ורטט — מוכן לטריגרים מהעולם האמיתי!")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVibrate(longArrayOf(0L, 220L, 120L, 220L))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(999001, notification)
            showToast(context, "התראת בדיקה נשלחה בהצלחה! בדוק את וילון ההתראות.")
            true
        }.getOrElse {
            showToast(context, "נכשלה שליחת התראת בדיקה: ${it.localizedMessage}", longDuration = true)
            false
        }
    }
}
