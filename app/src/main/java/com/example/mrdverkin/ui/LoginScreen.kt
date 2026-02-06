package com.example.mrdverkin.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.ripple
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.example.mrdverkin.R

import com.example.mrdverkin.viewmodel.LoginViewModel


private val backgroundColor = Color(0xFFE9E9E9)
private val txtColor = Color(0xFFE7E6E6)
private val boxColor = Color(0xFF8B6649)
private val fieldColor = Color(0xFFE8E7E7)

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel
) {
    val state by viewModel.state.collectAsState()

    LoginScreenContent(
        state = state,
        onEvent = {
            viewModel.onEvent(it, navController)
        }
    )
}


@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun LoginScreenContent(
    state: LoginUiState,
    onEvent: (LoginEvent) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                snackbar = { snackbarData ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Snackbar(
                            snackbarData = snackbarData,
                            containerColor = Color(0xFFB00020),
                            contentColor = Color.White,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            )
        }
    ) { padding ->

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor),
            contentAlignment = Alignment.TopCenter
        ) {
            val logoSize = (maxWidth * 0.5f).coerceIn(100.dp, 200.dp)

            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = null,
                modifier = Modifier
                    .size(logoSize)
                    .padding(top = 20.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = boxColor,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(22.dp)
                ) {
                    val currentMaxWidth = maxWidth
                    val formWidth = currentMaxWidth.coerceAtMost(400.dp)

                    Column(
                        modifier = Modifier
                            .width(formWidth)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val titleFontSize = (formWidth.value * 0.2f).coerceIn(20f, 32f).sp

                        Text(
                            text = "Вход",
                            color = txtColor,
                            fontSize = titleFontSize,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(24.dp))

                        // Логин
                        CustomLoginField(
                            value = state.username,
                            onValueChange = { onEvent(LoginEvent.UsernameChanged(it)) },
                            placeholder = "Логин",
                            iconRes = R.drawable.login,
                            isError = state.usernameError
                        )

                        Spacer(Modifier.height(17.dp))

                        // Пароль
                        CustomPasswordField(
                            value = state.password,
                            onValueChange = { onEvent(LoginEvent.PasswordChanged(it)) },
                            placeholder = "Пароль",
                            leftIcon = R.drawable.password,
                            rightIconVisible = R.drawable.eye,
                            rightIconInvisible = R.drawable.open_eye,
                            isError = state.passwordError
                        )

                        Spacer(Modifier.height(24.dp))

                        RememberMeAndForgot(
                            checked = state.rememberMe,
                            onCheckedChange = { onEvent(LoginEvent.RememberMeChanged(it)) },
                            onForgotClick = {
                                // Действие при клике на "Забыли пароль?"
                                // Например: navController.navigate("forgot_password")
                            }
                        )

                        Spacer(Modifier.height(24.dp))

                        val buttonWidth = (formWidth.value * 0.7f).dp.coerceIn(120.dp, 180.dp)

                        Button(
                            onClick = { onEvent(LoginEvent.LoginClicked) },
                            enabled = !state.isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = fieldColor,
                                contentColor = boxColor
                            ),
                            modifier = Modifier
                                .width(buttonWidth)
                                .height(50.dp)
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "Войти",
                                    fontSize = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Phone", widthDp = 360, heightDp = 640)
@Preview(name = "Fold", widthDp = 280, heightDp = 600)
@Preview(name = "Tablet", widthDp = 800, heightDp = 600)
@Composable
fun LoginScreenPreview() {
    LoginScreenContent(
        state = LoginUiState(
            username = "",
            password = "",
            isLoading = false
        ),
        onEvent = {}
    )
}

@Composable
fun RememberMeAndForgot(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onForgotClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // ← Левая часть: чекбокс + текст (до 2 строк)
        val interactionSource = remember { MutableInteractionSource() }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clickable (interactionSource = interactionSource,
                    indication = ripple(color = txtColor.copy(alpha = 0.3f)),
                    onClick = { onCheckedChange(!checked) }
                )
        ) {
            SquareRadioButton(
                selected = checked,
                size = 18,
                cornerRadius = 15f
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Запомнить меня",
                color = txtColor,
                maxLines = 2, // ← разрешаем 2 строки
                overflow = TextOverflow.Visible, // ← не обрезать, а переносить
//                fontFamily = Montserrat, //todo Нужно добавить шрифт
                softWrap = true
            )
        }

        // ← Правая часть: "Забыли пароль?" — остаётся одной строкой (всегда короткий)
        Text(
            text = "Забыли пароль?",
            color = txtColor,
            textDecoration = TextDecoration.Underline,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
//            fontFamily = Montserrat, //todo Нужно добавить шрифт
            modifier = Modifier.clickable { onForgotClick() }
        )
    }
}

@Composable
fun SquareRadioButton(
    selected: Boolean,
    size: Int = 20,
    cornerRadius: Float = 8f,
    borderColor: Color = txtColor,
    borderWidth: Dp = 2.dp,
    checkmarkColor: Color = txtColor
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .border(
                width = borderWidth,
                color = borderColor,
                shape = RoundedCornerShape(cornerRadius.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = checkmarkColor,
                modifier = Modifier.size((size * 0.6f).dp)
            )
        }
    }
}


@Composable
fun CustomLoginField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    iconRes: Int,
    isError: Boolean = false
) {
    val borderColor = if (isError) Color.Red else Color.Transparent

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(
                color = fieldColor,
                shape = RoundedCornerShape(20.dp)
            )
            .border(2.dp, borderColor, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier
                    .size(25.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                visualTransformation = VisualTransformation.None,
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 16.sp,
                    color = boxColor
                ),
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = boxColor,
                            fontSize = 16.sp
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}

@Composable
fun CustomPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leftIcon: Int,
    rightIconVisible: Int,
    rightIconInvisible: Int,
    isError: Boolean = false
) {
    val borderColor = if (isError) Color.Red else Color.Transparent
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(
                color = fieldColor,
                shape = RoundedCornerShape(20.dp)
            )
            .border(2.dp, borderColor, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = leftIcon),
                contentDescription = null,
                modifier = Modifier
                    .size(25.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Box(modifier = Modifier.weight(1f)) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 16.sp,
                        color = boxColor
                    ),
                    decorationBox = { innerTextField ->
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = boxColor,
                                fontSize = 16.sp
                            )
                        }
                        innerTextField()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            val currentRightIcon = if (passwordVisible) rightIconInvisible else rightIconVisible

            Image(
                painter = painterResource(id = currentRightIcon),
                contentDescription = "Toggle Password Visibility",
                modifier = Modifier
                    .size(25.dp)
                    .clickable { passwordVisible = !passwordVisible }
            )
        }
    }
}