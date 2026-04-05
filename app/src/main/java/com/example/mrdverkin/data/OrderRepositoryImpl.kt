package com.example.mrdverkin.data

import android.content.Context
import com.example.mrdverkin.dto.AvailabilityDate
import com.example.mrdverkin.dto.AvailabilityPage
import com.example.mrdverkin.dto.OrderCreateRequest
import com.example.mrdverkin.dto.OrderItem
import com.example.mrdverkin.security.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import com.example.mrdverkin.BuildConfig
import com.example.mrdverkin.dto.InstallersDto


class OrderRepositoryImpl(
    private val context: Context,
    private val sessionPrefs: SessionPrefs,
) : OrderRepository {

    private val baseUrl = BuildConfig.BASE_URL

    override suspend fun getOrders(page: Int): Result<OrderPage> =
        withContext(Dispatchers.IO) {
            try {
                val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
                val sessionId = prefs.getString("JSESSIONID", null)

                val request = Request.Builder()
                    .url("${baseUrl}list/sellerList?page=$page&size=10")
                    .addHeader("Cookie", "JSESSIONID=$sessionId")
                    .get()
                    .build()

                val response = NetworkClient.client.newCall(request).execute()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("Ошибка ${response.code}"))
                }

                val json = JSONObject(response.body!!.string())
                val arr = json.getJSONArray("orders")

                val orders = List(arr.length()) {
                    val o = arr.getJSONObject(it)
                    OrderItem(
                        id = o.getInt("id"),
                        fullName = o.getString("fullName"),
                        address = o.getString("address"),
                        phone = o.getString("phone"),
                        dateOrder = o.optString("dateOrder", null),
                        frontDoorQuantity = o.getInt("frontDoorQuantity"),
                        inDoorQuantity = o.getInt("inDoorQuantity"),
                        installerName = o.optString("installerName", null),
                        messageSeller = o.getString("messageSeller"),
                        nickname = o.getString("nickname")
                    )
                }

                Result.success(
                    OrderPage(
                        orders = orders,
                        totalPages = json.getInt("totalPages")
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun deleteOrder(orderId: Int): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
                val sessionId = prefs.getString("JSESSIONID", null)

                val request = Request.Builder()
                    .url("${baseUrl}delete?id=$orderId")
                    .addHeader("Cookie", "JSESSIONID=$sessionId")
                    .delete()
                    .build()

                val response = NetworkClient.client.newCall(request).execute()
                if (response.isSuccessful) Result.success(Unit)
                else Result.failure(Exception("Ошибка ${response.code}"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun getAvailabilityDates(
        page: Int,
        size: Int
    ): Result<AvailabilityPage> = withContext(Dispatchers.IO) {
        try {
            val sessionId = sessionPrefs.getSessionId()

            val url = "${baseUrl}orders/allDays?page=$page&size=$size&sort=limitDate,DESC"

            val request = Request.Builder()
                .url(url)
                .addHeader("Cookie", "JSESSIONID=$sessionId")
                .get()
                .build()

            val response = NetworkClient.client.newCall(request).execute()
            response.use {
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${response.code}"))
                }

                val body = response.body?.string()
                    ?: return@withContext Result.failure(Exception("Empty response"))
                val json = JSONObject(body)

                val list = json.getJSONArray("content")

                val availabilityDates = mutableListOf<AvailabilityDate>()
                for (i in 0 until list.length()) {
                    val item = list.getJSONObject(i)
                    availabilityDates.add(
                        AvailabilityDate(
                            date = item.getString("date"),
                            frontDoorQuantity = item.getInt("frontDoorQuantity"),
                            inDoorQuantity = item.getInt("inDoorQuantity"),
                            available = item.getBoolean("available")
                        )
                    )
                }

                Result.success(
                    AvailabilityPage(
                        content = availabilityDates,
                        totalPages = json.getInt("totalPages"),
                        totalElements = json.getLong("totalElements"),
                        currentPage = json.getInt("number"),
                        pageSize = json.getInt("size")
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createOrder(request: OrderCreateRequest): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val sessionId = sessionPrefs.getSessionId()
            val json = JSONObject().apply {
                put("fullName", request.fullName)
                put("address", request.address)
                put("phone", request.phone)
                put("messageSeller", request.messageSeller)
                put("dateOrder", request.dateOrder)
                put("doorLimits", JSONObject().apply {
                    put("limitDate", request.dateOrder)
                })
                put("frontDoorQuantity", request.frontDoorQuantity)
                put("inDoorQuantity", request.inDoorQuantity)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = json.toString().toRequestBody(mediaType)

            val apiRequest = Request.Builder()
                .url("${baseUrl}orders/create")
                .addHeader("Cookie", "JSESSIONID=$sessionId")
                .post(body)
                .build()

            val response = NetworkClient.client.newCall(apiRequest).execute()

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorBody = response.body?.string() ?: "Unknown error"
                val errorMessage = try {
                    JSONObject(errorBody).getString("message")
                } catch (e: Exception) {
                    errorBody
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getOrderById(orderId: Int, session: String): Result<OrderItem> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("${baseUrl}edit/$orderId")
                .addHeader("Cookie", session)
                .get()
                .build()

            val response = NetworkClient.client.newCall(request).execute()
            val body = response.body?.string()

            if (response.isSuccessful && body != null) {
                val json = JSONObject(body)
                val orderAttr = json.getJSONObject("orderAttribute")
                Result.success(
                    OrderItem(
                        id = orderAttr.getInt("id"),
                        fullName = orderAttr.getString("fullName"),
                        phone = orderAttr.getString("phone"),
                        address = orderAttr.getString("address"),
                        dateOrder = orderAttr.getString("dateOrder"),
                        frontDoorQuantity = orderAttr.getInt("frontDoorQuantity"),
                        inDoorQuantity = orderAttr.getInt("inDoorQuantity"),
                        messageSeller = orderAttr.getString("messageSeller"),
                        installerName = orderAttr.optString("installerName"),
                        messageMainInstaller = orderAttr.optString("messageMainInstaller"),
                        nickname = orderAttr.optString("nickname")
                    )
                )
            } else {
                Result.failure(Exception("Ошибка: ${response.code}"))            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateOrder(orderId: Int, order: OrderItem, session: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("fullName", order.fullName)
                put("phone", order.phone)
                put("address", order.address)
                put("dateOrder", order.dateOrder)
                put("frontDoorQuantity", order.frontDoorQuantity)
                put("inDoorQuantity", order.inDoorQuantity)
                put("messageSeller", order.messageSeller)
                put("installerName", order.installerName ?: "")
                put("messageMainInstaller", order.messageMainInstaller ?: "")
            }

            val request = Request.Builder()
                .url("${baseUrl}edit/$orderId")
                .addHeader("Cookie", session)
                .patch(
                    json.toString()
                        .toRequestBody("application/json; charset=utf-8".toMediaType())
                )
                .build()

            val response = NetworkClient.client.newCall(request).execute()
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Ошибка: ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getInstallers(session: String): Result<List<InstallersDto>> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("${baseUrl}listInstallers")
                .addHeader("Cookie", session)
                .get()
                .build()

            val response = NetworkClient.client.newCall(request).execute()
            val body = response.body?.string()

            if (response.isSuccessful && body != null) {
                val json = JSONObject(body)
                val list = json.getJSONArray("installers")
                val result = mutableListOf<InstallersDto>()
                for (i in 0 until list.length()) {
                    val item = list.getJSONObject(i)
                    result.add(
                        InstallersDto(
                            id = item.getInt("id"),
                            fullName = item.getString("fullName"),
                            phone = item.getString("phone")
                        )
                    )
                }
                Result.success(result)
            } else {
                Result.failure(Exception("Ошибка: ${response.code}"))            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}
