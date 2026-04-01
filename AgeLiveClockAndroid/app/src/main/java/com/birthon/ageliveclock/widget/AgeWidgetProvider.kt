package com.birthon.ageliveclock.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.birthon.ageliveclock.AgeMath
import com.birthon.ageliveclock.Prefs
import com.birthon.ageliveclock.R
import java.time.ZoneId

class AgeWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val prefs = Prefs(context)
        val dob = prefs.dobLocalDate()
        val digits = prefs.precisionDigits

        val text = if (dob == null) {
            "Set DOB in app"
        } else {
            val birthMs = AgeMath.birthMsFromLocalDateOnly(dob, ZoneId.systemDefault())
            val nowMs = System.currentTimeMillis().toDouble()
            val age = AgeMath.decimalAge(nowMs, birthMs)
            AgeMath.formatDecimalAge(age, digits)
        }

        for (id in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_age)
            views.setTextViewText(R.id.widget_text, text)
            appWidgetManager.updateAppWidget(id, views)
        }
    }
}

