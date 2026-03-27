package com.example.mrdverkin.utils

import com.example.mrdverkin.dto.AvailabilityDate
import kotlinx.datetime.*
import java.time.YearMonth

data class CalendarDay(
    val date: LocalDate,
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val availability: AvailabilityDate?
) {
    val dateStr: String get() = date.toString()
    val isAvailable: Boolean get() = availability?.available == true
}

object CalendarHelper {

    fun getDaysInMonth(yearMonth: YearMonth, today: LocalDate): List<CalendarDay> {
        val daysInMonth = yearMonth.lengthOfMonth()
        val firstDayOfMonth = LocalDate(yearMonth.year, yearMonth.month, 1)
        val firstDayOffset = (firstDayOfMonth.dayOfWeek.ordinal + 6) % 7 // Пн=0

        return buildList {
            // Пустые ячейки до первого дня месяца
            repeat(firstDayOffset) { offset ->
                val daysToSubtract = (firstDayOffset - offset).toLong()
                add(
                    CalendarDay(
                        date = firstDayOfMonth.minus(daysToSubtract, DateTimeUnit.DAY),
                        dayOfMonth = 0,
                        isCurrentMonth = false,
                        isToday = false,
                        availability = null
                    )
                )
            }

            // Дни текущего месяца
            for (day in 1..daysInMonth) {
                val date = LocalDate(yearMonth.year, yearMonth.month, day)
                add(
                    CalendarDay(
                        date = date,
                        dayOfMonth = day,
                        isCurrentMonth = true,
                        isToday = date == Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
                        availability = null // Заполняется извне
                    )
                )
            }

            // 🔽 Пустые ячейки после последнего дня месяца (конец)
            val totalDays = size // Уже добавленные дни (пустые + текущий месяц)
            val remainder = totalDays % 7
            if (remainder != 0) {
                val emptyCellsAtEnd = 7 - remainder
                val lastDayOfMonth = LocalDate(yearMonth.year, yearMonth.month, daysInMonth)

                repeat(emptyCellsAtEnd) { offset ->
                    add(
                        CalendarDay(
                            date = lastDayOfMonth.plus((offset + 1).toLong(), DateTimeUnit.DAY),
                            dayOfMonth = 0,
                            isCurrentMonth = false,
                            isToday = false,
                            availability = null
                        )
                    )
                }
            }
        }
    }

    val WEEK_DAY_NAMES = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
    val RUSSIAN_MONTHS = listOf(
        "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
        "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    )
}