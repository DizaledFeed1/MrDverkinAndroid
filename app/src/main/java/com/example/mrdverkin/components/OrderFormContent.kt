package com.example.mrdverkin.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mrdverkin.ui.seller.HeaderColor
import com.example.mrdverkin.ui.seller.backgroundColor
import com.example.mrdverkin.ui.theme.*
import com.example.mrdverkin.viewmodel.OrderCreateEvent
import com.example.mrdverkin.viewmodel.OrderCreateState

@Composable
fun OrderFormContent(
    state: OrderCreateState,
    onEvent: (OrderCreateEvent) -> Unit,
    onCalendarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = HeaderColor, shape = RoundedCornerShape(20.dp))
            .padding(13.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Заполните данные о заказе",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = backgroundColor,
            modifier = Modifier.padding(bottom = 22.dp)
        )

        SectionTitles("Данные заказчика")

        InputField(
            value = state.fullName,
            onValueChange = { onEvent(OrderCreateEvent.OnFullNameChanged(it)) },
            label = "ФИО",
            fontSize = 13.sp,
            modifier = Modifier
                .fillMaxWidth(1f)
                .padding(bottom = 8.dp)
        )

        InputField(
            value = state.address,
            onValueChange = { onEvent(OrderCreateEvent.OnAddressChanged(it)) },
            label = "Адрес",
            fontSize = 13.sp,
            modifier = Modifier
                .fillMaxWidth(1f)
                .padding(bottom = 8.dp)
        )

        InputField(
            value = state.phone,
            onValueChange = { onEvent(OrderCreateEvent.OnPhoneChanged(it)) },
            label = "Номер телефона",
            fontSize = 13.sp,
            keyboardType = KeyboardType.Phone,
            modifier = Modifier
                .fillMaxWidth(1f)
                .padding(bottom = 8.dp)
        )

        InputField(
            value = state.comment,
            onValueChange = { onEvent(OrderCreateEvent.OnCommentChanged(it)) },
            label = "Комментарий",
            fontSize = 13.sp,
            modifier = Modifier
                .fillMaxWidth(1f)
                .padding(bottom = 16.dp)
        )

        SectionTitles("Прочие данные")

        InputField(
            value = state.dateOrder,
            onValueChange = { },
            label = "Дата доставки",
            fontSize = 13.sp,
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth(1f)
                .padding(bottom = 16.dp),
            trailingIcon = {
                IconButton(onClick = onCalendarClick) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.mrdverkin.R.drawable.ic_calendar),
                        contentDescription = "Выбрать дату",
                        tint = BrownPrimary
                    )
                }
            }
        )

        SectionTitles("Количество дверей")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp) // ✅ Отступ между полями
        ) {
            // Входные двери
            InputField(
                value = state.frontDoorQuantity,
                onValueChange = { onEvent(OrderCreateEvent.OnFrontDoorChanged(it)) },
                label = "Входные",  // ✅ Укоротили
                fontSize = 13.sp,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f) // ✅ Занимает половину ширины
            )

            // Межкомнатные двери
            InputField(
                value = state.inDoorQuantity,
                onValueChange = { onEvent(OrderCreateEvent.OnInDoorChanged(it)) },
                label = "Межкомнатные",  // ✅ Укоротили
                fontSize = 13.sp,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f) // ✅ Занимает половину ширины
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onEvent(OrderCreateEvent.SubmitOrder) },
            enabled = state.isFormValid && !state.isLoading,
            shape = RoundedCornerShape(30.dp),
            modifier = Modifier
                .fillMaxWidth(1f)
                .navigationBarsPadding()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = backgroundColor,
                disabledContainerColor = backgroundColor.copy(alpha = 0.5f),
                contentColor = BrownPrimary,
                disabledContentColor = BrownPrimary.copy(alpha = 0.5f)
            )
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = BrownPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Подтвердить заказ",
                    fontSize = 16.sp,
                    color = BrownPrimary
                )
            }
        }
    }
}

@Composable
private fun SectionTitles(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp, start = 4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = backgroundColor
        )
    }
}