package com.example.booklibrary.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object LoanRules {

    const val LOAN_DAYS = 7
    const val FINE_PER_DAY = 2_000L

    private const val DAY_MILLIS = 86_400_000L

    fun dueDateFor(borrowedAt: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = borrowedAt
        calendar.add(Calendar.DAY_OF_YEAR, LOAN_DAYS)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }

    fun daysUntilDue(dueAt: Long, now: Long): Int =
        (dayNumber(dueAt) - dayNumber(now)).toInt()

    fun lateDays(dueAt: Long, now: Long): Int =
        maxOf(0, -daysUntilDue(dueAt, now))

    fun fineFor(lateDays: Int): Long = lateDays * FINE_PER_DAY

    fun formatRupiah(amount: Long): String =
        "Rp" + String.format(Locale("id", "ID"), "%,d", amount)

    fun formatDate(millis: Long): String =
        SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(millis))

    fun formatDateTime(millis: Long): String =
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(millis))

    private fun dayNumber(millis: Long): Long {
        val offset = TimeZone.getDefault().getOffset(millis)
        return Math.floorDiv(millis + offset, DAY_MILLIS)
    }
}