package com.example.expensetracker.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.expensetracker.R
import com.example.expensetracker.activities.DashboardActivity

class NotificationHelper(private val context: Context) {

    private val notificationManager: NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            // Budget Channel
            val budgetChannel = NotificationChannel(
                Constants.CHANNEL_ID_BUDGET,
                Constants.CHANNEL_ID_BUDGET,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Budget alerts and warnings"
                enableLights(true)
                enableVibration(true)
            }

            // Tips Channel
            val tipsChannel = NotificationChannel(
                Constants.CHANNEL_ID_TIPS,
                Constants.CHANNEL_ID_TIPS,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "AI financial tips and insights"
            }

            // Reminder Channel
            val reminderChannel = NotificationChannel(
                Constants.CHANNEL_ID_REMINDER,
                Constants.CHANNEL_ID_REMINDER,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Expense reminders"
            }

            notificationManager.createNotificationChannels(
                listOf(budgetChannel, tipsChannel, reminderChannel)
            )
        }
    }

    fun sendBudgetAlert(category: String, percentage: Int, remaining: Double) {
        val intent = Intent(context, DashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_ID_BUDGET)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Budget Alert: $category")
            .setContentText("You've used $percentage% of your $category budget. $$remaining remaining.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(Constants.NOTIFICATION_ID_BUDGET, notification)
    }

    fun sendAITip(tip: String) {
        val intent = Intent(context, DashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_ID_TIPS)
            .setSmallIcon(R.drawable.ic_ai)
            .setContentTitle("💰 Financial Tip")
            .setContentText(tip)
            .setStyle(NotificationCompat.BigTextStyle().bigText(tip))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(Constants.NOTIFICATION_ID_TIPS, notification)
    }

    fun sendExpenseReminder() {
        val intent = Intent(context, DashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 2, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_ID_REMINDER)
            .setSmallIcon(R.drawable.ic_add)
            .setContentTitle("📝 Did you spend today?")
            .setContentText("Add today's expenses to stay on track with your budget!")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(Constants.NOTIFICATION_ID_REMINDER, notification)
    }
}