package com.example.mrdverkin.ui.components.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mrdverkin.dto.AvailabilityDate
import com.example.mrdverkin.ui.theme.CalendarColors
import com.example.mrdverkin.utils.CalendarHelper
import com.example.mrdverkin.utils.CalendarDay
import kotlinx.datetime.*
import java.time.YearMonth
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow


@Composable
fun CustomCalendar(
    availabilityList: List<AvailabilityDate>,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialDate: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
) {
    val today = initialDate
    var currentYearMonth by remember { mutableStateOf(YearMonth.of(today.year, today.monthNumber)) }
    var selectedDate by remember { mutableStateOf<String?>(null) }

    // Маппинг доступности для быстрого поиска
    val availabilityMap = remember(availabilityList) {
        availabilityList.associateBy { it.date }
    }

    // Генерируем дни месяца
    val calendarDays = remember(currentYearMonth, today, availabilityMap) {
        CalendarHelper.getDaysInMonth(currentYearMonth, today)
            .map { it.copy(availability = availabilityMap[it.dateStr]) }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // 🔽 Заголовок с переключением месяцев
            CalendarHeader(
                yearMonth = currentYearMonth,
                onPreviousMonth = { currentYearMonth = currentYearMonth.minusMonths(1) },
                onNextMonth = { currentYearMonth = currentYearMonth.plusMonths(1) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 🔽 Названия дней недели
            WeekDayRow()

            Spacer(modifier = Modifier.height(4.dp))

            // 🔽 Сетка дней
            CalendarGrid(
                days = calendarDays,
                selectedDate = selectedDate,
                today = today,
                onDateClick = { date ->
                    selectedDate = date
                    onDateSelected(date)
                }
            )
        }
    }
}

@Composable
private fun CalendarHeader(
    yearMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CalendarColors.headerBackground, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Кнопка "Назад"
        IconButton(
            onClick = onPreviousMonth,
            modifier = Modifier.size(32.dp)
        ) {
            Text(
                text = "‹",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Название месяца
        AnimatedContent(
            targetState = "${CalendarHelper.RUSSIAN_MONTHS[yearMonth.monthValue - 1]} ${yearMonth.year}",
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "MonthYear"
        ) { monthYear ->
            Text(
                text = monthYear,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Кнопка "Вперёд"
        IconButton(
            onClick = onNextMonth,
            modifier = Modifier.size(32.dp)
        ) {
            Text(
                text = "›",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun WeekDayRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        CalendarHelper.WEEK_DAY_NAMES.forEach { dayName ->
            Text(
                text = dayName,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun CalendarGrid(
    days: List<CalendarDay>,
    selectedDate: String?,
    today: LocalDate,
    onDateClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Получаем ширину экрана для адаптивных расчетов
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val cellSize = (screenWidth - 40.dp) / 7f // Вычитаем padding и делим на 7 дней

    // Адаптивная высота ячейки в зависимости от ширины
    val cellHeight = if (cellSize < 40.dp) {
        (cellSize * 1.2f).coerceAtLeast(45.dp) // Для очень маленьких экранов
    } else {
        cellSize * 1.3f
    }

    // Адаптивные отступы
    val cellPadding = if (cellSize < 40.dp) 2.dp else 4.dp
    val innerPadding = if (cellSize < 40.dp) 4.dp else 6.dp

    Column(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                RoundedCornerShape(12.dp)
            )
            .padding(cellPadding)
    ) {
        days.chunked(7).forEach { week ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cellHeight),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                week.forEach { day ->
                    CalendarDayCell(
                        day = day,
                        isSelected = day.dateStr == selectedDate,
                        today = today,
                        onClick = { onDateClick(day.dateStr) },
                        cellSize = cellSize,
                        isSmallScreen = cellSize < 40.dp,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: CalendarDay,
    isSelected: Boolean,
    today: LocalDate,
    onClick: () -> Unit,
    cellSize: Dp,
    isSmallScreen: Boolean,
    modifier: Modifier = Modifier
) {
    val isPastOrToday = day.date <= today

    val backgroundColor = when {
        isSelected -> CalendarColors.selectedDateBackground
        !day.isCurrentMonth -> Color.Transparent
        isPastOrToday || !day.isAvailable -> CalendarColors.unavailableDateBackground
        else -> MaterialTheme.colorScheme.surface
    }

    val textColor = when {
        !day.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        isPastOrToday || !day.isAvailable -> CalendarColors.unavailableDateText
        day.date.dayOfWeek.ordinal >= 5 -> CalendarColors.weekendText
        else -> MaterialTheme.colorScheme.onSurface
    }

    val borderColor = when {
        isSelected -> CalendarColors.cellBorderSelected
        else -> CalendarColors.cellBorder
    }

    // 🔽 Ещё более агрессивная адаптация для очень маленьких экранов
    val isVerySmallScreen = cellSize < 35.dp

    val dayTextSize = when {
        isVerySmallScreen -> 11.sp
        isSmallScreen -> 12.sp
        else -> 14.sp
    }

    val infoTextSize = when {
        isVerySmallScreen -> 7.sp  // ✅ Ещё меньше
        isSmallScreen -> 9.sp
        else -> 10.sp
    }

    val cellPadding = when {
        isVerySmallScreen -> 1.dp  // ✅ Минимальные отступы
        isSmallScreen -> 2.dp
        else -> 6.dp
    }

    val cornerRadius = when {
        isVerySmallScreen -> 4.dp
        isSmallScreen -> 6.dp
        else -> 8.dp
    }

    val borderWidth = if (isSelected) 2.dp else 1.dp

    Box(
        modifier = modifier
            .padding(1.dp) // ✅ Глобальный отступ между ячейками
            .clip(RoundedCornerShape(cornerRadius))
            .border(
                width = borderWidth,
                color = borderColor,
                shape = RoundedCornerShape(cornerRadius)
            )
            .background(backgroundColor, RoundedCornerShape(cornerRadius))
            .then(
                if (day.isCurrentMonth && day.isAvailable && !isPastOrToday) {
                    Modifier
                        .clickable(
                            onClick = onClick,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true)
                        )
                } else Modifier
            )
            .padding(cellPadding),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .heightIn(min = if (isVerySmallScreen) 40.dp else 45.dp) // ✅ Минимальная высота
        ) {
            // Номер дня
            Text(
                text = if (day.dayOfMonth > 0) day.dayOfMonth.toString() else "",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = dayTextSize,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = textColor,
                    lineHeight = dayTextSize * 1.2f // ✅ Компактный межстрочный интервал
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis // ✅ Обрезаем если не помещается
            )

            // Информация о доступности — только для будущих доступных дат
            if (day.isCurrentMonth && day.availability != null && !isPastOrToday && day.isAvailable) {
                if (isVerySmallScreen) {
                    // ✅ На очень маленьких экранах показываем в одну строку
                    Text(
                        text = "В:${day.availability.frontDoorQuantity} М:${day.availability.inDoorQuantity}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = infoTextSize,
                            color = textColor.copy(alpha = 0.8f),
                            lineHeight = infoTextSize * 1.1f
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                } else {
                    // ✅ На нормальных экранах — две строки
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = if (isSmallScreen) 1.dp else 2.dp)
                    ) {
                        Text(
                            text = "В: ${day.availability.frontDoorQuantity}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = infoTextSize,
                                color = textColor.copy(alpha = 0.8f),
                                lineHeight = infoTextSize * 1.1f
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "М: ${day.availability.inDoorQuantity}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = infoTextSize,
                                color = textColor.copy(alpha = 0.8f),
                                lineHeight = infoTextSize * 1.1f
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}