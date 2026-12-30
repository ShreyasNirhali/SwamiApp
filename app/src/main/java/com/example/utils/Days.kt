package com.example.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Calendar days as whole numbers counted from 1 January 1970, so that they can be added and compared. */
object Days {
    private const val MILLIS = 86_400_000L
    private val utc = TimeZone.getTimeZone("UTC")

    /** The day that [time] falls on where the phone is. */
    fun of(time: Date = Date()): Long =
        Math.floorDiv(time.time + TimeZone.getDefault().getOffset(time.time), MILLIS)

    /** Reads a date such as 2027-04-08. */
    fun parse(date: String): Long = Math.floorDiv(format("yyyy-MM-dd").parse(date)!!.time, MILLIS)

    /** The moment when the clock of the phone shows [minutes] after midnight on [day]. */
    fun moment(day: Long, minutes: Int): Long {
        val date = calendar(day)
        return Calendar.getInstance().apply {
            clear()
            set(date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH), minutes / 60, minutes % 60)
        }.timeInMillis
    }

    /** From 0 for Sunday to 6 for Saturday. */
    fun weekday(day: Long): Int = calendar(day).get(Calendar.DAY_OF_WEEK) - 1

    fun dayOfMonth(day: Long): Int = calendar(day).get(Calendar.DAY_OF_MONTH)

    fun year(day: Long): Int = calendar(day).get(Calendar.YEAR)

    fun firstOfMonth(day: Long): Long = day - dayOfMonth(day) + 1

    fun daysInMonth(day: Long): Int = calendar(day).getActualMaximum(Calendar.DAY_OF_MONTH)

    /** Such as "गुरुवार, ८ एप्रिल". */
    fun dayAndMonth(day: Long): String = marathi(day, "EEEE, d MMMM")

    /** Such as "एप्रिल २०२७". */
    fun monthAndYear(day: Long): String = marathi(day, "MMMM yyyy")

    /** Such as "२१ जानेवारी". */
    fun shortDate(day: Long): String = marathi(day, "d MMMM")

    /** Such as "01-21", the same in every year. */
    fun monthDay(day: Long): String = format("MM-dd").format(Date(day * MILLIS))

    private fun marathi(day: Long, pattern: String): String =
        format(pattern, Locale.Builder().setLanguage("mr").setRegion("IN").build())
            .format(Date(day * MILLIS)).toMarathiDigits()

    private fun calendar(day: Long): Calendar = Calendar.getInstance(utc).apply { timeInMillis = day * MILLIS }

    private fun format(pattern: String, locale: Locale = Locale.US) =
        SimpleDateFormat(pattern, locale).apply { timeZone = utc }
}

fun String.toMarathiDigits(): String = map { if (it in '0'..'9') '०' + (it - '0') else it }.joinToString("")

/** A time of day such as "सकाळी ६:३०", from the minutes after midnight. */
fun marathiTime(minutes: Int): String {
    val hour = minutes / 60
    val part = when (hour) {
        in 0..3 -> "मध्यरात्री"
        in 4..5 -> "पहाटे"
        in 6..11 -> "सकाळी"
        in 12..15 -> "दुपारी"
        in 16..19 -> "संध्याकाळी"
        else -> "रात्री"
    }
    return "$part ${clockTime(minutes)}"
}

/** The same time without the part of the day, such as "६:३०". */
fun clockTime(minutes: Int): String {
    val hour = (minutes / 60 + 11) % 12 + 1
    return "$hour:${(minutes % 60).toString().padStart(2, '0')}".toMarathiDigits()
}
