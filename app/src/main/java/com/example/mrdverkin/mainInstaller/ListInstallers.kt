package com.example.mrdverkin.mainInstaller

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import androidx.compose.material3.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.mrdverkin.ui.theme.Header
import com.example.mrdverkin.ui.theme.HeaderNavItem
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.http.DELETE
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

private val buttonColor = Color(0xFF4E3629)
private val backgroundColor = Color(0xFFE9D6C7)
private val rectangleCollor = Color(0xFFE0E5EC)

data class Installer(
    val id: Int,
    val fullName: String,
    val phone: String
)

data class InstallerResponse(
    val installers: List<Installer>
)

interface InstallerApi {
    @GET("api/listInstallers")
    suspend fun getInstallers(): InstallerResponse

    @POST("/api/listInstallers/create")
    suspend fun createInstaller(
        @Query("fullName") fullName: String,
        @Query("phone") phone: String
    )

    @DELETE("/api/listInstallers/delete/{id}")
    suspend fun deleteInstaller(
        @Path("id") id: Int
    )

    @PATCH("/api/installer/{id}")
    suspend fun editInstaller(
            @Path("id") id: Int,
            @Query("fullName") fullName: String,
            @Query("phone") phone: String
    )
}

fun provideRetrofitWithSession(sessionId: String): Retrofit {
    val client = OkHttpClient.Builder()
        .addInterceptor(Interceptor { chain ->
            val original = chain.request()
            val requestWithCookie = original.newBuilder()
                .addHeader("Cookie", "JSESSIONID=$sessionId")
                .build()
            chain.proceed(requestWithCookie)
        })
        .build()

    return Retrofit.Builder()
        .baseUrl("https://fast-door.ru/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}


@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun ListInstallersPreview() {
    val navController = rememberNavController()
    ListInstallers(navController)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListInstallers(navController: NavController) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    val sessionId = prefs.getString("JSESSIONID", null)
    var installers by remember { mutableStateOf<List<Installer>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val mainInstallerNavItems = listOf(
        HeaderNavItem("Главная", "main_installer_home"),
        HeaderNavItem("Список заказов", "list_orders_main_screen")
    )

    val retrofit = remember { provideRetrofitWithSession(sessionId.toString()) }
    val api = remember { retrofit.create(InstallerApi::class.java) }

    suspend fun loadInstallers() {
        isLoading = true
        try {
            val response = api.getInstallers()
            installers = response.installers
            errorMessage = null
        } catch (e: Exception) {
            errorMessage = "Ошибка загрузки: ${e.localizedMessage}"
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadInstallers()
    }

    Scaffold(
        modifier = Modifier.background(backgroundColor),
        topBar = {
            // Здесь закрепляем Header (не скроллится)
            Header(navController = navController, navItems = mainInstallerNavItems)
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.navigate("add_installer_screen")
            },
                containerColor = buttonColor
            ) {
                Text("+", color = backgroundColor)
            }
        },
        containerColor = backgroundColor
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Заголовок "Установщики" — скроллится вместе со списком
            item {
                Text(
                    text = "Установщики",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }

            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (errorMessage != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(errorMessage ?: "Неизвестная ошибка")
                    }
                }
            } else {
                items(installers) { installer ->
                    InstallerItem(
                        installer = installer,
                        onEdit = { id ->
                            navController.navigate(
                                "edit_installer_screen/$id/${Uri.encode(installer.fullName)}/${Uri.encode(installer.phone)}"
                            )
                        },
                        onDelete = {
                            scope.launch {
                                try {
                                    api.deleteInstaller(installer.id)
                                    Toast.makeText(context, "Установщик удалён", Toast.LENGTH_SHORT).show()
                                    loadInstallers()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun InstallerItem(installer: Installer, onEdit: (Int) -> Unit, onDelete: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = installer.fullName,
                    style = MaterialTheme.typography.titleMedium // заменяем subtitle1 на titleMedium
                )
                Text(
                    text = installer.phone,
                    style = MaterialTheme.typography.bodyMedium // заменяем body2 на bodyMedium
                )
            }
            Row {
                Button(colors = ButtonDefaults.buttonColors(containerColor = buttonColor), onClick = { onEdit(installer.id) }, modifier = Modifier.padding(end = 8.dp)) {
                    Text("Изменить")
                }
                Button(colors = ButtonDefaults.buttonColors(containerColor = buttonColor), onClick = { onDelete(installer.id) }) {
                    Text("Удалить")
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddInstallerScreenPreview() {
    AddInstallerScreen(
        onBack = {
            println("Назад")
        }
    )
}


@Composable
fun AddInstallerScreen(
    onBack: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    val sessionId = prefs.getString("JSESSIONID", null)
    val retrofit = remember {
        provideRetrofitWithSession(sessionId.toString())
    }
    val api = remember { retrofit.create(InstallerApi::class.java) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Добавление установщика",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("ФИО") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                    // Оставляем только цифры из введённого текста
                    val filtered = input.filter { it.isDigit() }
                    phone = filtered
                },
                label = { Text("Номер телефона") },
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row {
                Button(onClick = {
                    scope.launch {
                        try {
                            api.createInstaller(fullName, phone)
                            Toast.makeText(context, "Установщик добавлен", Toast.LENGTH_SHORT).show()
                            onBack()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                },colors = ButtonDefaults.buttonColors(containerColor = buttonColor)) {
                    Text("Сохранить")
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(onClick = onBack,colors = ButtonDefaults.buttonColors(containerColor = buttonColor)) {
                    Text("Отмена")
                }
            }
        }
    }
}


@Composable
fun EditInstallerScreen( id: Int, fullNameOld: String, phoneOld: String,
    onBack: () -> Unit
) {
    var fullName by rememberSaveable { mutableStateOf(fullNameOld) }
    var phone by rememberSaveable { mutableStateOf(phoneOld) }


    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    val sessionId = prefs.getString("JSESSIONID", null)
    val retrofit = remember {
        provideRetrofitWithSession(sessionId.toString())
    }
    val api = remember { retrofit.create(InstallerApi::class.java) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Добавление установщика",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("ФИО") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() }
                    phone = filtered
                },
                label = { Text("Номер телефона") },
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row {
                Button(onClick = {
                    scope.launch {
                        try {
                            api.editInstaller(id,fullName,phone)
                            Toast.makeText(context, "Данные обновлены", Toast.LENGTH_SHORT).show()
                            onBack()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = buttonColor)) {
                    Text("Сохранить", color = backgroundColor)
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = buttonColor)) {
                    Text("Отмена", color = backgroundColor)
                }
            }
        }
    }
}