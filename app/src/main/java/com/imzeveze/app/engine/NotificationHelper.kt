package com.imzeveze.app.engine

import android.Manifest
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
import com.imzeveze.app.MainActivity
import com.imzeveze.app.R
import com.imzeveze.app.data.ImzevezeRule

object NotificationHelper {
    const val CHANNEL_ID = "planet_express_deliveries"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "משלוחי Planet Express (imzeveze)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "התראות כשהטריגרים שלך מתקיימים"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showRuleFiredNotification(context: Context, rule: ImzevezeRule, reason: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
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
            .setContentTitle("חדשות טובות, כולם! 🚀 ${rule.title}")
            .setContentText(rule.message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("${rule.message}\n\nטריגר: $reason")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(rule.id.hashCode(), notification)
    }
}
