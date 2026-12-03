package com.leandro.petpass.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.leandro.petpass.MainActivity
import com.leandro.petpass.R

class CareReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val petName = inputData.getString(KEY_PET_NAME) ?: return Result.failure()
        val title = inputData.getString(KEY_TITLE) ?: return Result.failure()
        val category = inputData.getString(KEY_CATEGORY) ?: return Result.failure()
        val dueDate = inputData.getString(KEY_DUE_DATE) ?: return Result.failure()
        val period = inputData.getString(KEY_PERIOD) ?: return Result.failure()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }
        if (!NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
            return Result.success()
        }

        createNotificationChannel()
        val notificationId = "$title:$dueDate:$period".hashCode()
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            notificationId,
            Intent(applicationContext, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val message = when (period) {
            PERIOD_BEFORE -> "$category de $petName: $title vence amanhã ($dueDate)."
            else -> "$category de $petName: $title vence hoje ($dueDate)."
        }
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Lembrete de cuidado")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(notificationId, notification)
        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Próximos cuidados",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Lembretes de vacinas, vermífugos, exames e consultas."
            }
            applicationContext
                .getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    companion object {
        const val KEY_PET_NAME = "pet_name"
        const val KEY_TITLE = "title"
        const val KEY_CATEGORY = "category"
        const val KEY_DUE_DATE = "due_date"
        const val KEY_PERIOD = "period"
        const val PERIOD_BEFORE = "before"
        const val PERIOD_DUE = "due"
        const val CHANNEL_ID = "pet_care_reminders"
    }
}
