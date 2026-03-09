package com.example.expensetracker.utils

import java.text.SimpleDateFormat
import java.util.*

object DateHelper {

    private val displayFormat = SimpleDateFormat(Constants.DATE_FORMAT_DISPLAY, Locale.getDefault())
    private val dbFormat = SimpleDateFormat(Constants.DATE_FORMAT_DB, Locale.getDefault())
    private val monthFormat = SimpleDateFormat(Constants.DATE_FORMAT_MONTH, Locale.getDefault())
    private val monthDbFormat = SimpleDateFormat(Constants.DATE_FORMAT_MONTH_DB, Locale.getDefault())

    fun getCurrentDate(): String {
        return dbFormat.format(Date())
    }

    fun getCurrentMonth(): String {
        return monthDbFormat.format(Date())
    }

    fun formatDisplayDate(dateStr: String): String {
        return try {
            val date = dbFormat.parse(dateStr)
            displayFormat.format(date)
        } catch (e: Exception) {
            dateStr
        }
    }

    fun formatMonthDisplay(monthStr: String): String {
        return try {
            val date = monthDbFormat.parse(monthStr)
            monthFormat.format(date)
        } catch (e: Exception) {
            monthStr
        }
    }

    fun getDaysInMonth(): Int {
        val calendar = Calendar.getInstance()
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun getCurrentDayOfMonth(): Int {
        return Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
    }

    fun isSameMonth(dateStr: String): Boolean {
        return try {
            val dateMonth = dateStr.substring(3) // dd-MM-yyyy -> MM-yyyy
            dateMonth == getCurrentMonth()
        } catch (e: Exception) {
            false
        }
    }

    fun getPreviousMonth(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, -1)
        return monthDbFormat.format(calendar.time)
    }

    fun getNextMonth(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, 1)
        return monthDbFormat.format(calendar.time)
    }

    fun compareDates(date1: String, date2: String): Int {
        return try {
            val d1 = dbFormat.parse(date1)
            val d2 = dbFormat.parse(date2)
            d1.compareTo(d2)
        } catch (e: Exception) {
            0
        }
    }
}