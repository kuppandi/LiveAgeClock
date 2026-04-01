package com.birthon.ageliveclock.ticker

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.birthon.ageliveclock.R

object NotificationUtil {
    const val CHANNEL_ID = "age_live_clock_channel"
    const val NOTIF_ID = 1001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Age Live Clock",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows your live age as an ongoing notification"
            setShowBadge(false)
        }
        mgr.createNotificationChannel(channel)
    }

    fun buildOngoing(context: Context, title: String, text: String): Notification {
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_today)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()
    }
}

