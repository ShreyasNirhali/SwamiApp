package com.example.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.DailyThoughts
import com.example.reminders.ReminderStore
import com.example.ui.Screen
import com.example.utils.Days

/** Shows the same verse as the home screen, once a day. */
class DailyQuoteWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        if (ReminderStore.getInstance(applicationContext).settings.value.thought) showNotification()
        return Result.success()
    }

    private fun showNotification() {
        val thought = DailyThoughts.of(applicationContext, Days.of())
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "daily_quote_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "रोजचा सुविचार",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "रोज सकाळी सारामृतातील एक ओवी"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            MainActivity.intent(applicationContext, Screen.Home),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("आजचा विचार")
            .setContentText(thought.lines.joinToString(" । "))
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(thought.lines.joinToString("\n") + "\n(${thought.source})")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        notificationManager.notify(1001, builder.build())
    }
}
