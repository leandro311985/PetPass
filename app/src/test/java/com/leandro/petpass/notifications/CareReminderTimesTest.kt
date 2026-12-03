package com.leandro.petpass.notifications

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class CareReminderTimesTest {
    @Test
    fun `schedules reminders at nine on the preceding day and due date`() {
        val dueDate = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 10)
        }.time
        val dateString = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT).format(dueDate)
        val times = requireNotNull(careNotificationTimes(dateString, System.currentTimeMillis()))

        assertEquals(9, Calendar.getInstance().apply {
            timeInMillis = requireNotNull(times.dayBefore)
        }.get(Calendar.HOUR_OF_DAY))
        assertEquals(9, Calendar.getInstance().apply {
            timeInMillis = requireNotNull(times.dueDay)
        }.get(Calendar.HOUR_OF_DAY))

        val dayBefore = Calendar.getInstance().apply {
            timeInMillis = requireNotNull(times.dayBefore)
        }
        val dueDay = Calendar.getInstance().apply {
            timeInMillis = requireNotNull(times.dueDay)
        }
        dayBefore.add(Calendar.DAY_OF_YEAR, 1)
        assertEquals(dueDay.get(Calendar.DAY_OF_YEAR), dayBefore.get(Calendar.DAY_OF_YEAR))
        assertEquals(dueDay.get(Calendar.YEAR), dayBefore.get(Calendar.YEAR))
    }

    @Test
    fun `does not schedule a reminder whose trigger time has passed`() {
        val now = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dueDate = now.clone() as Calendar
        dueDate.add(Calendar.DAY_OF_YEAR, 1)
        val dateString = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT)
            .format(Date(dueDate.timeInMillis))
        val times = requireNotNull(careNotificationTimes(dateString, now.timeInMillis))

        assertNull(times.dayBefore)
        assertNotNull(times.dueDay)
    }

    @Test
    fun `ignores invalid due dates`() {
        assertNull(careNotificationTimes("31/02/2026", System.currentTimeMillis()))
        assertNull(careNotificationTimes("not a date", System.currentTimeMillis()))
    }
}
