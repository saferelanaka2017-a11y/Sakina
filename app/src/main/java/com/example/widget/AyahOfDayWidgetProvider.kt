package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.seed.IslamicContentSeed
import java.util.Calendar

/**
 * Native Android home-screen widget displaying "آية اليوم" (Ayah of the Day).
 */
class AyahOfDayWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val cards = IslamicContentSeed.shareCards
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val todayCard = cards[dayOfYear % cards.size]

        val openIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        for (widgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_ayah_of_day).apply {
                setTextViewText(R.id.widget_ayah_text, todayCard.verseText)
                setTextViewText(R.id.widget_ayah_ref, todayCard.surahRef)
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}
