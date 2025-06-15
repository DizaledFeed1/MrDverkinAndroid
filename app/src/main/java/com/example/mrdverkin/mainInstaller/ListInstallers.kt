package com.example.mrdverkin.mainInstaller

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import androidx.compose.material3.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import okhttp3.Interceptor
import okhttp3.OkHttpClient

// --- Data classes
data class Installer(
    val id: Int,
    val fullName: String,
    val phone: String
)

data class InstallerResponse(
    val installers: List<Installer>
)

// --- Retrofit API
interface InstallerApi {
    @GET("api/listInstallers")
    suspend fun getInstallers(): InstallerResponse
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
        .baseUrl("http://fast-door.ru/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}


@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun ListInstallersPreview() {
    // Чтобы превью работало без загрузки из сети, передадим заглушку.
    val sampleInstallers = listOf(
        Installer(1, "Иван Zolo", "799912345679"),
        Installer(2, "Kirill", "1237"),
        Installer(3, "Павел Воля12345", "79137439007")
    )

    // В реальной функции ListInstallers загрузка из API,
    // для превью сделаем локальный вызов InstallerList с данными
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Установщики") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* пусто */ }) {
                Text("+")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(sampleInstallers) { installer ->
                InstallerItem(
                    installer = installer,
                    onEdit = {},
                    onDelete = {}
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListInstallers() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    val sessionId = prefs.getString("JSESSIONID", null)
    var installers by remember { mutableStateOf<List<Installer>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Создаем Retrofit и API
    val retrofit = remember {
        provideRetrofitWithSession(sessionId.toString())
    }
    val api = remember { retrofit.create(InstallerApi::class.java) }

    // Выполняем запрос один раз при первом отображении
    LaunchedEffect(Unit) {
        try {
            isLoading = true
            val response = api.getInstallers()
            installers = response.installers
            errorMessage = null
        } catch (e: Exception) {
            errorMessage = "Ошибка загрузки: ${e.localizedMessage}"
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Установщики") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                // TODO: Открыть экран добавления установщика
            }) {
                Text("+")
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (errorMessage != null) {
            Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text(errorMessage ?: "Неизвестная ошибка")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(installers) { installer ->
                    InstallerItem(installer = installer,
                        onEdit = { /* TODO: Логика изменения */ },
                        onDelete = { /* TODO: Логика удаления */ })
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
        // elevation у Card в material3 - задается через параметр `CardDefaults.cardElevation()`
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
                Button(onClick = { onEdit(installer.id) }, modifier = Modifier.padding(end = 8.dp)) {
                    Text("Изменить")
                }
                Button(onClick = { onDelete(installer.id) }) {
                    Text("Удалить")
                }
            }
        }
    }
}

