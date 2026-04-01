package com.birthon.ageliveclock

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate

class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.getSharedPreferences("age_live_clock", Context.MODE_PRIVATE)

    var dobIso: String?
        get() = sp.getString(KEY_DOB_ISO, null)
        set(value) = sp.edit().putString(KEY_DOB_ISO, value).apply()

    var precisionDigits: Int
        get() = sp.getInt(KEY_DIGITS, 9)
        set(value) = sp.edit().putInt(KEY_DIGITS, value.coerceIn(0, 12)).apply()

    var updateHz: Int
        get() = sp.getInt(KEY_HZ, 1)
        set(value) = sp.edit().putInt(KEY_HZ, value.coerceIn(1, 30)).apply()

    fun dobLocalDate(): LocalDate? {
        val iso = dobIso ?: return null
        return runCatching { LocalDate.parse(iso) }.getOrNull()
    }

    companion object {
        private const val KEY_DOB_ISO = "dob_iso"
        private const val KEY_DIGITS = "digits"
        private const val KEY_HZ = "hz"
    }
}

