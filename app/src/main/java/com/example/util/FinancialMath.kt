package com.example.util

import java.text.DecimalFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToLong

object FinancialMath {
    val KOLKATA_ZONE: ZoneId = ZoneId.of("Asia/Kolkata")
    private val DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val PERIOD_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM")

    fun getTodayDateStr(): String {
        return LocalDate.now(KOLKATA_ZONE).format(DATE_FORMATTER)
    }

    fun getCurrentPeriodStr(): String {
        return LocalDate.now(KOLKATA_ZONE).format(PERIOD_FORMATTER)
    }

    fun getDaysInMonth(year: Int, month: Int): Int {
        return YearMonth.of(year, month).lengthOfMonth()
    }

    fun getDaysInPeriod(period: String): Int {
        val parts = period.split("-")
        if (parts.size == 2) {
            val y = parts[0].toIntOrNull() ?: 2026
            val m = parts[1].toIntOrNull() ?: 10
            return getDaysInMonth(y, m)
        }
        return 30
    }

    fun getPreviousMonthPeriodStr(): String {
        return LocalDate.now(KOLKATA_ZONE).minusMonths(1).format(PERIOD_FORMATTER)
    }

    fun calculateNextPaymentDate(dayOfMonth: Int): LocalDate {
        val today = LocalDate.now(KOLKATA_ZONE)
        val clampedDay = dayOfMonth.coerceIn(1, 31)
        val currentMonthMax = today.lengthOfMonth()
        val targetDayThisMonth = minOf(clampedDay, currentMonthMax)
        val thisMonthDue = today.withDayOfMonth(targetDayThisMonth)

        return if (today.isBefore(thisMonthDue) || today.isEqual(thisMonthDue)) {
            thisMonthDue
        } else {
            val nextMonth = today.plusMonths(1)
            val nextMonthMax = nextMonth.lengthOfMonth()
            nextMonth.withDayOfMonth(minOf(clampedDay, nextMonthMax))
        }
    }

    fun formatFriendlyDate(localDate: LocalDate): String {
        val formatter = DateTimeFormatter.ofPattern("d MMM yyyy")
        return localDate.format(formatter)
    }

    fun formatFriendlyDateStr(dateStr: String): String {
        return try {
            val parsed = LocalDate.parse(dateStr, DATE_FORMATTER)
            formatFriendlyDate(parsed)
        } catch (e: Exception) {
            dateStr
        }
    }

    /**
     * Unpaid leave deduction using calendar days pro-rata math:
     * round((unpaidDays * monthlySalaryPaise) / daysInMonth)
     */
    fun calculateUnpaidLeaveDeduction(baseSalaryPaise: Long, unpaidDays: Int, daysInMonth: Int): Long {
        if (unpaidDays <= 0 || daysInMonth <= 0) return 0L
        val numerator = unpaidDays.toLong() * baseSalaryPaise
        return ((numerator.toDouble() / daysInMonth.toDouble()).roundToLong())
    }

    /**
     * Integer-only fixed-point quantity amount calculation:
     * (qtyMilli * ratePaise + 500) / 1000
     */
    fun calculateQuantityAmount(qtyMilli: Long, ratePaise: Long): Long {
        if (qtyMilli <= 0L || ratePaise <= 0L) return 0L
        return (qtyMilli * ratePaise + 500L) / 1000L
    }

    fun parseQuantityToMilli(input: String): Long {
        val cleaned = input.trim()
        val d = cleaned.toDoubleOrNull() ?: return 0L
        if (d < 0.0) return 0L
        return (d * 1000.0).roundToLong()
    }

    fun formatMilliQuantity(qtyMilli: Long): String {
        val d = qtyMilli / 1000.0
        val df = DecimalFormat("#.###")
        return df.format(d)
    }

    fun formatRupees(paise: Long, currency: String = "₹", showDecimal: Boolean = false): String {
        val isNegative = paise < 0
        val absPaise = kotlin.math.abs(paise)
        val rupees = absPaise / 100
        val cents = absPaise % 100

        val formattedRupees = formatIndianNumber(rupees)
        val prefix = if (isNegative) "- $currency " else "$currency "

        return if (showDecimal || cents > 0) {
            "$prefix$formattedRupees.${String.format("%02d", cents)}"
        } else {
            "$prefix$formattedRupees"
        }
    }

    fun parseRupeesToPaise(input: String): Long {
        val cleaned = input.replace(",", "").replace("₹", "").trim()
        val d = cleaned.toDoubleOrNull() ?: return 0L
        if (d < 0.0) return 0L
        return (d * 100.0).roundToLong()
    }

    private fun formatIndianNumber(number: Long): String {
        val s = number.toString()
        if (s.length <= 3) return s
        val last3 = s.takeLast(3)
        val rest = s.dropLast(3)
        val parts = mutableListOf<String>()
        var i = rest.length
        while (i > 0) {
            val start = kotlin.math.max(0, i - 2)
            parts.add(0, rest.substring(start, i))
            i -= 2
        }
        return parts.joinToString(",") + "," + last3
    }
}
