package com.example.mrdverkin.dto

import android.annotation.SuppressLint
import androidx.compose.foundation.background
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
    val inDoorQuantity: Int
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
    val firstDayOfWeek = LocalDate(year, month, 1).dayOfWeek.isoDayNumber % 7 // 0 = Sunday

    val availabilityMap = availabilityList.associateBy { it.date }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cellHeight = maxHeight / 6  // 6 строк максимум (названия дней + 5 недель)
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
                    text = "${month.name.lowercase().replaceFirstChar { it.uppercase() }} $year",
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

                            Box(
                                modifier = Modifier
                                    .width(cellWidth)
                                    .height(cellHeight)
                                    .padding(1.dp)
                                    .clickable {
                                        selectedDate = currentDate
                                        onDateSelected(dateStr)
                                    }
                                    .background(
                                        color = if (isSelected) Color(0xFFB5A88F) else Color.Transparent,
                                        shape = RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$day",
                                        fontSize = 12.sp
                                    )
                                    if (availability != null) {
                                        Text(
                                            text = "В:${availability.frontDoorQuantity}, М:${availability.inDoorQuantity}",
                                            fontSize = 10.sp,
                                            color = Color.DarkGray,
                                            textAlign = TextAlign.Center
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



