package com.example.mrdverkin.dto

import android.R
import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.*
import java.time.YearMonth

data class AvailabilityDate(
    val date: String, // формат "yyyy-MM-dd"
    val frontDoorQuantity: Int,
    val inDoorQuantity: Int,
    val available: Boolean
)

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun CustomCalendar(
    availabilityList: List<AvailabilityDate>,
    onDateSelected: (String) -> Unit
) {
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

    var currentYearMonth by remember { mutableStateOf(YearMonth.of(today.year, today.monthNumber)) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    val year = currentYearMonth.year
    val month = currentYearMonth.month
    val daysInMonth = currentYearMonth.lengthOfMonth()
    val firstDayOfWeek = LocalDate(year, month, 1).dayOfWeek.isoDayNumber - 1 // 0 = Sunday


    val russianMonthNames = listOf(
        "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
        "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    )
    val monthName = russianMonthNames[month.value - 1]


    val availabilityMap = availabilityList.associateBy { it.date }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val weeks = (firstDayOfWeek + daysInMonth + 6) / 7
        val cellHeight = maxHeight / (weeks + 1) // +1 строка для названия дней недели
        val cellWidth = maxWidth / 7


        Column {
            // 🔽 Переключение месяцев
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "<",
                    modifier = Modifier
                        .clickable {
                            currentYearMonth = currentYearMonth.minusMonths(1)
                        }
                        .padding(4.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)
                )

                Text(
                    text = "$monthName $year",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp)
                )

                Text(
                    text = ">",
                    modifier = Modifier
                        .clickable {
                            currentYearMonth = currentYearMonth.plusMonths(1)
                        }
                        .padding(4.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)
                )
            }

            // 🔽 Названия дней недели
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach {
                    Text(
                        text = it,
                        modifier = Modifier.width(cellWidth),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp
                    )
                }
            }

            // 🔽 Сетка дней
            val weeks = (firstDayOfWeek + daysInMonth + 6) / 7
            var day = 1

            for (week in 0 until weeks) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (dow in 0..6) {
                        val index = week * 7 + dow
                        if (index < firstDayOfWeek || day > daysInMonth) {
                            Box(modifier = Modifier.width(cellWidth).height(cellHeight)) {}
                        } else {
                            val currentDate = LocalDate(year, month, day)
                            val dateStr = currentDate.toString()
                            val isSelected = selectedDate == currentDate
                            val availability = availabilityMap[dateStr]
                            val isAvailable = availability?.available ?: false

                            val backgroundColor = when {
                                isSelected -> Color(0xFFB5A88F) // выделенная дата
                                !isAvailable -> Color(0xFFE0E0E0) // недоступная дата — светло-серый фон
                                else -> Color.Transparent
                            }

                            val textColor = when {
                                !isAvailable -> Color.Gray // недоступная дата — серый текст
                                else -> Color.Unspecified
                            }


                            Box(
                                modifier = Modifier
                                    .width(cellWidth)
                                    .height(cellHeight)
                                    .padding(1.dp)
                                    .border(
                                        width = 1.dp,              // Толщина границы
                                        color = Color.Black,   // Цвет границы (можно поменять)
                                        shape = RoundedCornerShape(6.dp)  // Форма границы, чтобы совпадала с фоном
                                    )
                                    .then(
                                        if (isAvailable) Modifier.clickable {
                                            selectedDate = currentDate
                                            onDateSelected(dateStr)
                                        } else Modifier
                                    )
                                    .background(
                                        color = backgroundColor,
                                        shape = RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 2.dp)
                                ) {
                                    Text(
                                        text = "$day",
                                        fontSize = (cellHeight.value * 0.2).sp,
                                        maxLines = 1,
                                        textAlign = TextAlign.Center
                                    )
                                    if (availability != null) {
                                        Text(
                                            text = "В:${availability.frontDoorQuantity}, М:${availability.inDoorQuantity}",
                                            fontSize = (cellHeight.value * 0.15).sp,
                                            color = Color.DarkGray,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                            day++
                        }
                    }
                }
            }
        }
    }
}



