package com.example.mlbbwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class MLBBWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        val prefs = context.getSharedPreferences("mlbb", 0)
        var w = prefs.getInt("win", 1)
        var l = prefs.getInt("lose", 0)
        var stars = prefs.getInt("stars", 4)

        when (intent.action) {
            "MLBB_WIN" -> {
                w++
                stars++
            }
            "MLBB_LOSE" -> {
                l++
            }
        }

        prefs.edit()
            .putInt("win", w)
            .putInt("lose", l)
            .putInt("stars", stars)
            .apply()

        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            android.content.ComponentName(
                context, MLBBWidgetProvider::class.java
            )
        )

        for (id in ids) {
            updateWidget(context, manager, id)
        }
    }

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        for (id in ids) updateWidget(context, manager, id)
    }

    private fun updateWidget(
        context: Context,
        manager: AppWidgetManager,
        id: Int
    ) {
        val p = context.getSharedPreferences("mlbb", 0)
        val w = p.getInt("win", 1)
        val l = p.getInt("lose", 0)
        val stars = p.getInt("stars", 4)
        val wr = if (w + l == 0) 0 else w * 100 / (w + l)

        val views = RemoteViews(
            context.packageName,
            R.layout.widget_mlbb
        )

        views.setTextViewText(
            R.id.widget_stats,
            "LEGEND III\n⭐ $stars BINTANG\nW: $w | L: $l\nWR: $wr%"
        )

        setButton(context, views, R.id.widget_win, "MLBB_WIN")
        setButton(context, views, R.id.widget_lose, "MLBB_LOSE")

        manager.updateAppWidget(id, views)
    }

    private fun setButton(
        context: Context,
        views: RemoteViews,
        viewId: Int,
        action: String
    ) {
        val intent = Intent(context, MLBBWidgetProvider::class.java)
        intent.action = action

        val pending = PendingIntent.getBroadcast(
            context,
            if (action == "MLBB_WIN") 1 else 2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        views.setOnClickPendingIntent(viewId, pending)
    }
}
