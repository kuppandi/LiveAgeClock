package com.birthon.ageliveclock

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.appwidget.AppWidgetManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.birthon.ageliveclock.ticker.AgeTickerService
import com.birthon.ageliveclock.widget.AgeWidgetProvider
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private val notifPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* no-op */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)

        if (Build.VERSION.SDK_INT >= 33) {
            notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            MaterialTheme {
                var dobText by remember { mutableStateOf(prefs.dobIso ?: "") }
                var digitsText by remember { mutableStateOf(prefs.precisionDigits.toString()) }
                var hzText by remember { mutableStateOf(prefs.updateHz.toString()) }
                var error by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    // Ensure service is running so notification shows.
                    ContextCompat.startForegroundService(this@MainActivity, Intent(this@MainActivity, AgeTickerService::class.java))
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Age Live Clock", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Set your DOB and keep the ongoing notification enabled to see your live age on the lock screen (when allowed by system settings).",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    OutlinedTextField(
                        value = dobText,
                        onValueChange = { dobText = it },
                        label = { Text("DOB (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = digitsText,
                            onValueChange = { digitsText = it },
                            label = { Text("Digits (0-12)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = hzText,
                            onValueChange = { hzText = it },
                            label = { Text("Hz (1-30)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = {
                            error = null
                            val dob = runCatching { LocalDate.parse(dobText.trim()) }.getOrNull()
                            if (dob == null) {
                                error = "DOB must be in YYYY-MM-DD"
                                return@Button
                            }
                            val digits = digitsText.toIntOrNull()
                            val hz = hzText.toIntOrNull()
                            if (digits == null || digits !in 0..12) {
                                error = "Digits must be 0..12"
                                return@Button
                            }
                            if (hz == null || hz !in 1..30) {
                                error = "Hz must be 1..30"
                                return@Button
                            }

                            prefs.dobIso = dob.toString()
                            prefs.precisionDigits = digits
                            prefs.updateHz = hz

                            // Restart service so notification reflects new prefs immediately.
                            ContextCompat.startForegroundService(
                                this@MainActivity,
                                Intent(this@MainActivity, AgeTickerService::class.java)
                            )

                            // Nudge widget update.
                            sendBroadcast(
                                Intent(this@MainActivity, AgeWidgetProvider::class.java).apply {
                                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                                }
                            )
                        }) {
                            Text("Save + Start")
                        }

                        OutlinedButton(onClick = {
                            prefs.dobIso = null
                            prefs.precisionDigits = 9
                            prefs.updateHz = 5
                            dobText = ""
                            digitsText = "9"
                            hzText = "5"
                            ContextCompat.startForegroundService(
                                this@MainActivity,
                                Intent(this@MainActivity, AgeTickerService::class.java)
                            )

                            sendBroadcast(
                                Intent(this@MainActivity, AgeWidgetProvider::class.java).apply {
                                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                                }
                            )
                        }) {
                            Text("Reset")
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("Tip: enable ‘Show notifications on lock screen’ for this app in Android settings.")
                }
            }
        }
    }
}

