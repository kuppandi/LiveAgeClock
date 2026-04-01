package com.birthon.ageliveclock.ticker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        // We start the service on boot; user can disable notification visibility via system settings.
        ContextCompat.startForegroundService(context, Intent(context, AgeTickerService::class.java))
    }
}

