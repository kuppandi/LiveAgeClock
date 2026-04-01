package com.birthon.ageliveclock.ticker

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.birthon.ageliveclock.AgeMath
import com.birthon.ageliveclock.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.ZoneId

class AgeTickerService : Service() {
    private val scope = CoroutineScope(Dispatchers.Default)
    private var job: Job? = null

    override fun onCreate() {
        super.onCreate()
        NotificationUtil.ensureChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NotificationUtil.NOTIF_ID, NotificationUtil.buildOngoing(this, "Age Live Clock", "Starting…"))
        job?.cancel()
        job = scope.launch {
            val prefs = Prefs(this@AgeTickerService)
            while (isActive) {
                val dob = prefs.dobLocalDate()
                val digits = prefs.precisionDigits
                val hz = prefs.updateHz.coerceIn(1, 30)

                val text = if (dob == null) {
                    "Open app to set DOB"
                } else {
                    val birthMs = AgeMath.birthMsFromLocalDateOnly(dob, ZoneId.systemDefault())
                    val nowMs = System.currentTimeMillis().toDouble()
                    val age = AgeMath.decimalAge(nowMs, birthMs)
                    AgeMath.formatDecimalAge(age, digits)
                }

                val notif = NotificationUtil.buildOngoing(
                    this@AgeTickerService,
                    "Live age",
                    text
                )
                startForeground(NotificationUtil.NOTIF_ID, notif)

                delay((1000L / hz.toLong()).coerceAtLeast(50L))
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        job?.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

