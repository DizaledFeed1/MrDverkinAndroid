package com.example.mrdverkin.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mrdverkin.ui.theme.BrownPrimary

@Composable
fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    readOnly: Boolean = false,
    fontSize: TextUnit = 16.sp,
    trailingIcon: @Composable (() -> Unit)? = null,
    containerColor: Color = Color.White,
    textColor: Color = Color(0xFF2C2C2C)
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = label,
                color = BrownPrimary.copy(alpha = 0.6f),
                fontSize = fontSize * 0.9f,
                fontWeight = FontWeight.ExtraBold
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        readOnly = readOnly,
        shape = RoundedCornerShape(30.dp),
        modifier = modifier,
        trailingIcon = trailingIcon,
        textStyle = TextStyle(
            fontSize = fontSize,
            color = textColor
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedTextColor = textColor,
            unfocusedTextColor = textColor,
            focusedLabelColor = BrownPrimary,
            unfocusedLabelColor = BrownPrimary.copy(alpha = 0.6f),
            focusedBorderColor = BrownPrimary,
            unfocusedBorderColor =  Color.Transparent,
            cursorColor = BrownPrimary
        ),
        singleLine = true
    )
}