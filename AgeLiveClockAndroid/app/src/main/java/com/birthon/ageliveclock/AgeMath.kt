package com.birthon.ageliveclock

import java.time.LocalDate
import java.time.ZoneId

object AgeMath {
    private const val MS_PER_YEAR: Double = 1000.0 * 60.0 * 60.0 * 24.0 * 365.2425

    fun birthMsFromLocalDateOnly(dob: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Double {
        val birthInstant = dob.atStartOfDay(zoneId).toInstant()
        return birthInstant.toEpochMilli().toDouble()
    }

    fun decimalAge(nowMs: Double, birthMs: Double): Double {
        return (nowMs - birthMs) / MS_PER_YEAR
    }

    fun formatDecimalAge(age: Double, digits: Int): String {
        val clamped = digits.coerceIn(0, 12)
        return "%.${clamped}f".format(age)
    }
}

