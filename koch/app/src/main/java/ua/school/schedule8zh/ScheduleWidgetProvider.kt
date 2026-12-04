package ua.school.schedule8zh

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews

class ScheduleWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
        scheduleNextUpdate(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, ScheduleWidgetProvider::class.java))
        for (id in ids) {
            updateAppWidget(context, manager, id)
        }
        scheduleNextUpdate(context)
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val state = ScheduleData.getCurrentState()
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)

            // Open full app on click
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            // Main left column
            views.setTextViewText(R.id.tv_status, state.statusLabel)
            views.setTextViewText(R.id.tv_main_icon, state.mainLesson.icon)
            views.setTextViewText(R.id.tv_main_subject, state.mainLesson.subject)
            views.setTextViewText(R.id.tv_main_room, "каб. ${state.mainLesson.room}")
            views.setTextViewText(R.id.tv_main_time, state.mainLesson.timeRange())
            views.setTextViewText(R.id.tv_subtitle, state.subtitle)

            // Right column ("ДАЛІ")
            val next = state.nextLessons
            if (next.isNotEmpty()) {
                views.setViewVisibility(R.id.next_item_1, View.VISIBLE)
                views.setTextViewText(R.id.tv_next_1_title, "${next[0].icon} ${next[0].subject}")
                views.setTextViewText(R.id.tv_next_1_meta, "${next[0].startFormatted()} · каб. ${next[0].room}")
            } else {
                views.setViewVisibility(R.id.next_item_1, View.GONE)
            }

            if (next.size >= 2) {
                views.setViewVisibility(R.id.next_item_2, View.VISIBLE)
                views.setTextViewText(R.id.tv_next_2_title, "${next[1].icon} ${next[1].subject}")
                views.setTextViewText(R.id.tv_next_2_meta, "${next[1].startFormatted()} · каб. ${next[1].room}")
            } else {
                views.setViewVisibility(R.id.next_item_2, View.GONE)
            }

            if (next.size >= 3) {
                views.setViewVisibility(R.id.next_item_3, View.VISIBLE)
                views.setTextViewText(R.id.tv_next_3_title, "${next[2].icon} ${next[2].subject}")
                views.setTextViewText(R.id.tv_next_3_meta, "${next[2].startFormatted()} · каб. ${next[2].room}")
            } else {
                views.setViewVisibility(R.id.next_item_3, View.GONE)
            }

            // Progress dots string
            val dots = buildString {
                for (i in 0 until state.totalLessons) {
                    append(if (i == state.activeIndex) "● " else "○ ")
                }
            }.trim()
            views.setTextViewText(R.id.tv_dots, dots)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun scheduleNextUpdate(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, ScheduleWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context, 1, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            // Refresh every 60 seconds
            val triggerAt = System.currentTimeMillis() + 60_000L
            alarmManager.set(AlarmManager.RTC, triggerAt, pendingIntent)
        }
    }
}
