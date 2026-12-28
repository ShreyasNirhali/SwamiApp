package com.example.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import java.util.Calendar

class DailyQuoteWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        showNotification()
        return Result.success()
    }

    private fun showNotification() {
        val quotes = listOf(
            "भिऊ नकोस, मी तुझ्या पाठीशी आहे.",
            "अशक्यही शक्य करतील स्वामी.",
            "जिथे स्वामिपाय तिथे न्यून काय.",
            "श्री स्वामी समर्थ जय जय स्वामी समर्थ.",
            "कल्याणा करिती स्वामी, चिंता कशाला?",
            "तुझे प्रारब्ध मी घडवीन, तू फक्त विश्वास ठेव."
        )
        
        // Pick a quote based on the current day of the year to cycle through them
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val quote = quotes[dayOfYear % quotes.size]

        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "daily_quote_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Daily Swami Quote",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily inspirational quotes from Swami Samarth"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            applicationContext, 
            0, 
            intent, 
            PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.mipmap.ic_launcher) // Fallback to launcher icon, preferably should be a simple transparent icon
            .setContentTitle("श्री स्वामी समर्थ")
            .setContentText(quote)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        notificationManager.notify(1001, builder.build())
    }
}
