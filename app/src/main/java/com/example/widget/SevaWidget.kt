package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.DailyThoughts
import com.example.reminders.Reminders
import com.example.ui.Screen
import com.example.utils.Days
import com.example.utils.JapaHistory
import com.example.utils.JapaManager
import com.example.utils.toMarathiDigits

/** Swami's picture on the home screen of the phone, with the thought of the day and today's malas. */
class SevaWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { manager.updateAppWidget(it, views(context, manager.getAppWidgetOptions(it))) }
        Reminders.schedule(context) // changes the thought at midnight
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) =
        manager.updateAppWidget(id, views(context, options))

    companion object {
        private const val WIDE = 220 // dp

        fun update(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            ids(context).forEach { manager.updateAppWidget(it, views(context, manager.getAppWidgetOptions(it))) }
        }

        fun isPlaced(context: Context): Boolean = ids(context).isNotEmpty()

        fun canBePlaced(context: Context): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            AppWidgetManager.getInstance(context)?.isRequestPinAppWidgetSupported == true

        fun askToPlace(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            AppWidgetManager.getInstance(context)?.requestPinAppWidget(name(context), null, null)
        }

        fun views(context: Context, options: Bundle): RemoteViews {
            // The first size is not always given; the widget is then as wide as it was made to be.
            val width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, WIDE)
            val wide = width == 0 || width >= WIDE
            val today = Days.of()
            val goal = JapaManager.getInstance(context).settings.value.targetMalas
            val malas = JapaHistory.getInstance(context).days.value[today]?.malas ?: 0
            return RemoteViews(context.packageName, if (wide) R.layout.widget_seva else R.layout.widget_seva_small).apply {
                if (wide) setTextViewText(R.id.widget_thought, DailyThoughts.of(context, today).lines.joinToString("\n"))
                setTextViewText(R.id.widget_japa, ((if (wide) "आजचा जप: " else "आजचा जप\n") + "$malas / $goal माळा").toMarathiDigits())
                setOnClickPendingIntent(
                    android.R.id.background,
                    PendingIntent.getActivity(
                        context, 200, MainActivity.intent(context, Screen.Home),
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )
                )
            }
        }

        private fun name(context: Context) = ComponentName(context, SevaWidget::class.java)

        private fun ids(context: Context): IntArray =
            AppWidgetManager.getInstance(context)?.getAppWidgetIds(name(context)) ?: IntArray(0)
    }
}
