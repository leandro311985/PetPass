package com.leandro.petpass.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.leandro.petpass.domain.model.ExamRecord
import com.leandro.petpass.domain.model.Vaccine
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

internal data class CareNotificationTimes(
    val dayBefore: Long?,
    val dueDay: Long?
)

class CareReminderScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    suspend fun synchronize(
        petNames: Map<String, String>,
        vaccines: List<Vaccine>,
        exams: List<ExamRecord>
    ) {
        val activeTags = mutableSetOf<String>()

        vaccines.forEach { vaccine ->
            val category = if (vaccine.name.contains("vermífugo", ignoreCase = true) ||
                vaccine.name.contains("vermifugo", ignoreCase = true)
            ) {
                "Vermífugo"
            } else {
                "Vacina"
            }
            val reminderTag = reminderTag("vaccine:${vaccine.id}")
            if (!vaccine.nextDueDate.isNullOrBlank()) {
                activeTags += reminderTag
            }
            schedule(
                reminderId = "vaccine:${vaccine.id}",
                reminderTag = reminderTag,
                petName = petNames[vaccine.petId] ?: "seu pet",
                title = vaccine.name,
                category = category,
                dueDate = vaccine.nextDueDate
            )
        }

        exams.forEach { exam ->
            val reminderId = "exam:${exam.id}"
            val reminderTag = reminderTag(reminderId)
            if (!exam.reminderDismissed && !exam.nextDueDate.isNullOrBlank()) {
                activeTags += reminderTag
            }
            schedule(
                reminderId = reminderId,
                reminderTag = reminderTag,
                petName = petNames[exam.petId] ?: "seu pet",
                title = exam.name,
                category = if (exam.name.contains("consulta", ignoreCase = true)) {
                    "Consulta"
                } else {
                    "Exame"
                },
                dueDate = exam.nextDueDate.takeUnless { exam.reminderDismissed }
            )
        }

        val scheduledInfos = workManager.getWorkInfosByTagFlow(CARE_REMINDER_TAG).first()
        scheduledInfos
            .filter { it.state == androidx.work.WorkInfo.State.ENQUEUED }
            .filter { info -> info.tags.none(activeTags::contains) }
            .forEach { info -> workManager.cancelWorkById(info.id) }
    }

    private fun schedule(
        reminderId: String,
        reminderTag: String,
        petName: String,
        title: String,
        category: String,
        dueDate: String?
    ) {
        val times = dueDate?.let { careNotificationTimes(it, System.currentTimeMillis()) }
        val reminders = listOf(
            "before" to times?.dayBefore,
            "due" to times?.dueDay
        )

        reminders.forEach { (period, triggerAt) ->
            val uniqueName = uniqueWorkName(reminderId, period)
            if (triggerAt == null) {
                workManager.cancelUniqueWork(uniqueName)
            } else {
                val data = Data.Builder()
                    .putString(CareReminderWorker.KEY_PET_NAME, petName)
                    .putString(CareReminderWorker.KEY_TITLE, title)
                    .putString(CareReminderWorker.KEY_CATEGORY, category)
                    .putString(CareReminderWorker.KEY_DUE_DATE, dueDate)
                    .putString(CareReminderWorker.KEY_PERIOD, period)
                    .build()
                val request = OneTimeWorkRequestBuilder<CareReminderWorker>()
                    .setInitialDelay(triggerAt - System.currentTimeMillis(), TimeUnit.MILLISECONDS)
                    .setInputData(data)
                    .addTag(CARE_REMINDER_TAG)
                    .addTag(reminderTag)
                    .build()

                workManager.enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, request)
            }
        }
    }

    private fun uniqueWorkName(reminderId: String, period: String): String =
        "care-reminder-$reminderId-$period"

    private fun reminderTag(reminderId: String): String =
        "care-reminder-item-$reminderId"

    private companion object {
        const val CARE_REMINDER_TAG = "care-reminder"
    }
}

internal fun careNotificationTimes(date: String, nowMillis: Long): CareNotificationTimes? {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR")).apply {
        isLenient = false
    }
    val position = ParsePosition(0)
    val parsed = formatter.parse(date, position)
        ?.takeIf { position.index == date.length }
        ?: return null

    val dueDay = Calendar.getInstance().apply {
        time = parsed
        set(Calendar.HOUR_OF_DAY, NOTIFICATION_HOUR)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val dayBefore = Calendar.getInstance().apply {
        timeInMillis = dueDay
        add(Calendar.DAY_OF_YEAR, -1)
    }.timeInMillis

    return CareNotificationTimes(
        dayBefore = dayBefore.takeIf { it > nowMillis },
        dueDay = dueDay.takeIf { it > nowMillis }
    )
}

private const val NOTIFICATION_HOUR = 9
